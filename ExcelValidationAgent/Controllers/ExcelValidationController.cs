using System.Text.Json;
using ExcelValidationAgent.Models;
using ExcelValidationAgent.Services;
using Microsoft.AspNetCore.Mvc;

namespace ExcelValidationAgent.Controllers;

/// <summary>
/// API controller for uploading and validating Excel files using the
/// Semantic Kernel-powered validation agent.
/// </summary>
[ApiController]
[Route("api/[controller]")]
public class ExcelValidationController : ControllerBase
{
    private readonly ExcelParserService _parserService;
    private readonly ValidationAgentService _agentService;
    private readonly SchemaInferenceService _schemaInferenceService;
    private readonly ILogger<ExcelValidationController> _logger;

    private static readonly string[] AllowedExtensions = { ".xlsx", ".xls" };
    private const long MaxFileSize = 10 * 1024 * 1024; // 10 MB

    public ExcelValidationController(
        ExcelParserService parserService,
        ValidationAgentService agentService,
        SchemaInferenceService schemaInferenceService,
        ILogger<ExcelValidationController> logger)
    {
        _parserService = parserService;
        _agentService = agentService;
        _schemaInferenceService = schemaInferenceService;
        _logger = logger;
    }

    /// <summary>
    /// Validates an uploaded Excel file against an optional column schema.
    /// If no schema is provided, column types are inferred automatically.
    /// </summary>
    /// <param name="file">The Excel file (.xlsx/.xls) to validate.</param>
    /// <param name="schemaJson">
    /// Optional JSON string defining column schemas. Example:
    /// [{"ColumnName":"Name","ExpectedType":"String","IsRequired":true},
    ///  {"ColumnName":"Age","ExpectedType":"Integer","IsRequired":true}]
    /// </param>
    /// <returns>A <see cref="ValidationResult"/> with errors and an AI-generated summary.</returns>
    [HttpPost("validate")]
    [Consumes("multipart/form-data")]
    [ProducesResponseType(typeof(ValidationResult), StatusCodes.Status200OK)]
    [ProducesResponseType(typeof(ProblemDetails), StatusCodes.Status400BadRequest)]
    public async Task<IActionResult> Validate(
        IFormFile file,
        [FromForm] string? schemaJson = null)
    {
        // Validate file presence
        if (file is null || file.Length == 0)
            return BadRequest(new ProblemDetails { Detail = "No file uploaded or file is empty." });

        // Validate file size
        if (file.Length > MaxFileSize)
            return BadRequest(new ProblemDetails { Detail = $"File exceeds maximum allowed size of {MaxFileSize / (1024 * 1024)} MB." });

        // Validate file extension
        var extension = Path.GetExtension(file.FileName)?.ToLowerInvariant();
        if (string.IsNullOrEmpty(extension) || !AllowedExtensions.Contains(extension))
            return BadRequest(new ProblemDetails { Detail = "Only .xlsx and .xls files are accepted." });

        try
        {
            // Parse the Excel file
            _logger.LogInformation("Parsing uploaded Excel file: {FileName} ({Size} bytes)", file.FileName, file.Length);
            ExcelData excelData;
            using (var stream = file.OpenReadStream())
            {
                excelData = _parserService.Parse(stream);
            }

            if (excelData.Headers.Count == 0)
                return BadRequest(new ProblemDetails { Detail = "The uploaded Excel file has no data or headers." });

            // Determine schema: use provided schema or infer from data
            List<ColumnSchema> schema;
            if (!string.IsNullOrWhiteSpace(schemaJson))
            {
                schema = JsonSerializer.Deserialize<List<ColumnSchema>>(schemaJson,
                    new JsonSerializerOptions { PropertyNameCaseInsensitive = true }) ?? new();

                if (schema.Count == 0)
                    return BadRequest(new ProblemDetails { Detail = "Provided schema is empty or could not be parsed." });
            }
            else
            {
                _logger.LogInformation("No schema provided; inferring schema from data...");
                schema = _schemaInferenceService.InferSchema(excelData);
            }

            // Run the AI validation agent
            var result = await _agentService.ValidateAsync(excelData, schema);

            _logger.LogInformation("Validation complete: {ErrorCount} errors found in {Rows} rows",
                result.ErrorCount, result.TotalRows);

            return Ok(result);
        }
        catch (JsonException ex)
        {
            _logger.LogError(ex, "Failed to parse the provided schema JSON.");
            return BadRequest(new ProblemDetails { Detail = "Invalid schema JSON format. " + ex.Message });
        }
        catch (Exception ex)
        {
            _logger.LogError(ex, "Error during Excel validation.");
            return StatusCode(StatusCodes.Status500InternalServerError,
                new ProblemDetails { Detail = "An error occurred while processing the file. " + ex.Message });
        }
    }

    /// <summary>
    /// Returns the list of supported column types for schema definitions.
    /// </summary>
    [HttpGet("supported-types")]
    [ProducesResponseType(typeof(string[]), StatusCodes.Status200OK)]
    public IActionResult GetSupportedTypes()
    {
        var types = new[]
        {
            "String", "Integer", "Decimal", "DateTime", "Boolean", "Email"
        };
        return Ok(types);
    }

    /// <summary>
    /// Health check endpoint for the validation agent.
    /// </summary>
    [HttpGet("health")]
    [ProducesResponseType(typeof(object), StatusCodes.Status200OK)]
    public IActionResult Health()
    {
        return Ok(new { Status = "Healthy", Timestamp = DateTime.UtcNow });
    }
}
