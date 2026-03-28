namespace ExcelValidationAgent.Models;

/// <summary>
/// Represents the schema definition for a single column in the Excel file.
/// </summary>
public class ColumnSchema
{
    /// <summary>
    /// The name of the column as it appears in the Excel header row.
    /// </summary>
    public string ColumnName { get; set; } = string.Empty;

    /// <summary>
    /// The expected data type for values in this column.
    /// Supported types: String, Integer, Decimal, DateTime, Boolean, Email
    /// </summary>
    public string ExpectedType { get; set; } = "String";

    /// <summary>
    /// Whether this column is required (must not be null or empty).
    /// </summary>
    public bool IsRequired { get; set; } = true;
}

/// <summary>
/// Represents a single validation error found in the Excel data.
/// </summary>
public class ValidationError
{
    public int Row { get; set; }
    public string Column { get; set; } = string.Empty;
    public string CellValue { get; set; } = string.Empty;
    public string ErrorType { get; set; } = string.Empty;
    public string Message { get; set; } = string.Empty;
}

/// <summary>
/// The result returned by the validation agent after processing the Excel file.
/// </summary>
public class ValidationResult
{
    public bool IsValid { get; set; }
    public int TotalRows { get; set; }
    public int TotalColumns { get; set; }
    public int ErrorCount { get; set; }
    public List<ValidationError> Errors { get; set; } = new();
    public string AiSummary { get; set; } = string.Empty;
}

/// <summary>
/// Internal representation of parsed Excel data passed to the validation pipeline.
/// </summary>
public class ExcelData
{
    public List<string> Headers { get; set; } = new();
    public List<Dictionary<string, string>> Rows { get; set; } = new();
}
