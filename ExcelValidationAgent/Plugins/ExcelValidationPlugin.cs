using System.ComponentModel;
using System.Globalization;
using System.Text;
using System.Text.Json;
using Microsoft.SemanticKernel;

namespace ExcelValidationAgent.Plugins;

/// <summary>
/// Semantic Kernel plugin that provides native functions for Excel data validation.
/// The AI agent orchestrates these functions to validate uploaded spreadsheets.
/// </summary>
public class ExcelValidationPlugin
{
    /// <summary>
    /// Checks every cell in the provided data for null or empty values and returns
    /// a JSON array of errors for cells that belong to required columns.
    /// </summary>
    [KernelFunction("CheckNullOrEmpty")]
    [Description("Checks all cells in the Excel data for null or empty values. Returns a JSON array of validation errors.")]
    public string CheckNullOrEmpty(
        [Description("JSON string of the Excel data rows (list of dictionaries)")] string rowsJson,
        [Description("JSON string of column schemas defining which columns are required")] string schemaJson)
    {
        var rows = JsonSerializer.Deserialize<List<Dictionary<string, string>>>(rowsJson) ?? new();
        var schemas = JsonSerializer.Deserialize<List<ColumnSchemaDto>>(schemaJson) ?? new();

        var requiredColumns = schemas
            .Where(s => s.IsRequired)
            .Select(s => s.ColumnName)
            .ToHashSet(StringComparer.OrdinalIgnoreCase);

        var errors = new List<object>();

        for (int i = 0; i < rows.Count; i++)
        {
            var row = rows[i];
            foreach (var col in requiredColumns)
            {
                row.TryGetValue(col, out var value);
                if (string.IsNullOrWhiteSpace(value))
                {
                    errors.Add(new
                    {
                        Row = i + 2, // +2 because row 1 is the header
                        Column = col,
                        CellValue = value ?? "(null)",
                        ErrorType = "NullOrEmpty",
                        Message = $"Value is null or empty in required column '{col}'."
                    });
                }
            }
        }

        return JsonSerializer.Serialize(errors);
    }

    /// <summary>
    /// Validates that every cell value matches the expected data type defined in
    /// the column schema. Returns a JSON array of type-mismatch errors.
    /// </summary>
    [KernelFunction("ValidateColumnTypes")]
    [Description("Validates that cell values match the expected data type for each column. Returns a JSON array of type errors.")]
    public string ValidateColumnTypes(
        [Description("JSON string of the Excel data rows (list of dictionaries)")] string rowsJson,
        [Description("JSON string of column schemas with expected types")] string schemaJson)
    {
        var rows = JsonSerializer.Deserialize<List<Dictionary<string, string>>>(rowsJson) ?? new();
        var schemas = JsonSerializer.Deserialize<List<ColumnSchemaDto>>(schemaJson) ?? new();

        var errors = new List<object>();

        for (int i = 0; i < rows.Count; i++)
        {
            var row = rows[i];
            foreach (var schema in schemas)
            {
                row.TryGetValue(schema.ColumnName, out var value);
                if (string.IsNullOrWhiteSpace(value))
                    continue; // null/empty is handled by CheckNullOrEmpty

                if (!IsValidType(value, schema.ExpectedType))
                {
                    errors.Add(new
                    {
                        Row = i + 2,
                        Column = schema.ColumnName,
                        CellValue = value,
                        ErrorType = "TypeMismatch",
                        Message = $"Value '{value}' is not a valid {schema.ExpectedType} in column '{schema.ColumnName}'."
                    });
                }
            }
        }

        return JsonSerializer.Serialize(errors);
    }

    /// <summary>
    /// Produces a brief, human-readable summary of the validation results suitable
    /// for the end-user.
    /// </summary>
    [KernelFunction("SummarizeValidation")]
    [Description("Generates a human-readable summary of validation results including error counts by type.")]
    public string SummarizeValidation(
        [Description("JSON string of all validation errors found")] string errorsJson,
        [Description("Total number of data rows in the Excel file")] int totalRows,
        [Description("Total number of columns in the Excel file")] int totalColumns)
    {
        var errors = JsonSerializer.Deserialize<List<ValidationErrorDto>>(errorsJson) ?? new();

        if (errors.Count == 0)
        {
            return $"All {totalRows} rows and {totalColumns} columns passed validation. No issues found.";
        }

        var nullErrors = errors.Count(e => e.ErrorType == "NullOrEmpty");
        var typeErrors = errors.Count(e => e.ErrorType == "TypeMismatch");

        var affectedColumns = errors.Select(e => e.Column).Distinct().ToList();
        var affectedRows = errors.Select(e => e.Row).Distinct().Count();

        var sb = new StringBuilder();
        sb.AppendLine($"Validation completed: {errors.Count} error(s) found in {totalRows} rows across {totalColumns} columns.");
        if (nullErrors > 0)
            sb.AppendLine($"  - {nullErrors} null/empty value error(s)");
        if (typeErrors > 0)
            sb.AppendLine($"  - {typeErrors} type mismatch error(s)");
        sb.AppendLine($"Affected columns: {string.Join(", ", affectedColumns)}");
        sb.AppendLine($"Affected rows: {affectedRows}");

        return sb.ToString();
    }

    private static bool IsValidType(string value, string expectedType)
    {
        return expectedType.ToLowerInvariant() switch
        {
            "string" => true,
            "integer" or "int" => int.TryParse(value, NumberStyles.Integer, CultureInfo.InvariantCulture, out _)
                                  || long.TryParse(value, NumberStyles.Integer, CultureInfo.InvariantCulture, out _),
            "decimal" or "double" or "float" or "number" =>
                decimal.TryParse(value, NumberStyles.Number, CultureInfo.InvariantCulture, out _),
            "datetime" or "date" => DateTime.TryParse(value, CultureInfo.InvariantCulture,
                DateTimeStyles.None, out _),
            "boolean" or "bool" => bool.TryParse(value, out _)
                                   || value == "0" || value == "1",
            "email" => IsValidEmail(value),
            _ => true
        };
    }

    private static bool IsValidEmail(string value)
    {
        if (string.IsNullOrWhiteSpace(value))
            return false;

        var trimmed = value.Trim();
        if (trimmed.EndsWith('.'))
            return false;

        try
        {
            var addr = new System.Net.Mail.MailAddress(trimmed);
            return addr.Address == trimmed;
        }
        catch
        {
            return false;
        }
    }

    // Internal DTOs for JSON deserialization inside the plugin
    private class ColumnSchemaDto
    {
        public string ColumnName { get; set; } = string.Empty;
        public string ExpectedType { get; set; } = "String";
        public bool IsRequired { get; set; } = true;
    }

    private class ValidationErrorDto
    {
        public int Row { get; set; }
        public string Column { get; set; } = string.Empty;
        public string CellValue { get; set; } = string.Empty;
        public string ErrorType { get; set; } = string.Empty;
        public string Message { get; set; } = string.Empty;
    }
}
