using System.Text.Json;
using ExcelValidationAgent.Models;
using ExcelValidationAgent.Plugins;
using Microsoft.SemanticKernel;
using Microsoft.SemanticKernel.ChatCompletion;
using Microsoft.SemanticKernel.Connectors.OpenAI;

namespace ExcelValidationAgent.Services;

/// <summary>
/// Orchestrates Excel validation using a Semantic Kernel AI agent.
/// The agent uses the <see cref="ExcelValidationPlugin"/> to perform
/// null/empty checks and column-type validation, then generates a summary.
/// </summary>
public class ValidationAgentService
{
    private readonly Kernel _kernel;
    private readonly ILogger<ValidationAgentService> _logger;

    public ValidationAgentService(Kernel kernel, ILogger<ValidationAgentService> logger)
    {
        _kernel = kernel;
        _logger = logger;
    }

    /// <summary>
    /// Validates Excel data by invoking Semantic Kernel plugin functions for
    /// null/empty checks and type validation, then produces an AI-generated summary.
    /// </summary>
    public async Task<ValidationResult> ValidateAsync(ExcelData excelData, List<ColumnSchema> schema)
    {
        var result = new ValidationResult
        {
            TotalRows = excelData.Rows.Count,
            TotalColumns = excelData.Headers.Count
        };

        var rowsJson = JsonSerializer.Serialize(excelData.Rows);
        var schemaJson = JsonSerializer.Serialize(schema);

        // Step 1: Check for null/empty values using the plugin
        _logger.LogInformation("Running null/empty validation via Semantic Kernel agent...");
        var nullCheckResult = await _kernel.InvokeAsync(
            "ExcelValidation",
            "CheckNullOrEmpty",
            new KernelArguments
            {
                ["rowsJson"] = rowsJson,
                ["schemaJson"] = schemaJson
            });

        var nullErrors = JsonSerializer.Deserialize<List<ValidationError>>(
            nullCheckResult.GetValue<string>() ?? "[]") ?? new();

        // Step 2: Validate column types using the plugin
        _logger.LogInformation("Running column type validation via Semantic Kernel agent...");
        var typeCheckResult = await _kernel.InvokeAsync(
            "ExcelValidation",
            "ValidateColumnTypes",
            new KernelArguments
            {
                ["rowsJson"] = rowsJson,
                ["schemaJson"] = schemaJson
            });

        var typeErrors = JsonSerializer.Deserialize<List<ValidationError>>(
            typeCheckResult.GetValue<string>() ?? "[]") ?? new();

        // Combine all errors
        result.Errors.AddRange(nullErrors);
        result.Errors.AddRange(typeErrors);
        result.ErrorCount = result.Errors.Count;
        result.IsValid = result.ErrorCount == 0;

        // Step 3: Generate AI summary
        _logger.LogInformation("Generating AI summary via Semantic Kernel agent...");
        var allErrorsJson = JsonSerializer.Serialize(result.Errors);

        result.AiSummary = await GenerateAiSummaryAsync(allErrorsJson, result.TotalRows, result.TotalColumns);

        return result;
    }

    /// <summary>
    /// Attempts to produce a summary using the LLM chat completion service.
    /// Falls back to the deterministic plugin summary if no LLM is configured.
    /// </summary>
    private async Task<string> GenerateAiSummaryAsync(string errorsJson, int totalRows, int totalColumns)
    {
        try
        {
            var chatService = _kernel.GetRequiredService<IChatCompletionService>();

            var chatHistory = new ChatHistory();
            chatHistory.AddSystemMessage(
                "You are a data quality analyst. Analyze the validation errors from an Excel file " +
                "and provide a concise, actionable summary. Highlight the most critical issues first.");

            chatHistory.AddUserMessage(
                $"The Excel file has {totalRows} data rows and {totalColumns} columns.\n" +
                $"Validation errors found:\n{errorsJson}\n\n" +
                "Please provide a brief summary of the data quality issues and recommendations to fix them.");

            var response = await chatService.GetChatMessageContentAsync(chatHistory);
            return response.Content ?? "No summary available.";
        }
        catch (Exception ex)
        {
            _logger.LogWarning(ex, "AI chat completion unavailable; falling back to deterministic summary.");

            // Fallback to plugin-based summary
            var summaryResult = await _kernel.InvokeAsync(
                "ExcelValidation",
                "SummarizeValidation",
                new KernelArguments
                {
                    ["errorsJson"] = errorsJson,
                    ["totalRows"] = totalRows,
                    ["totalColumns"] = totalColumns
                });

            return summaryResult.GetValue<string>() ?? "Validation complete.";
        }
    }
}
