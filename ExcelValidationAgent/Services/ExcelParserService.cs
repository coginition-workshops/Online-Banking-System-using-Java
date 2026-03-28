using ClosedXML.Excel;
using ExcelValidationAgent.Models;

namespace ExcelValidationAgent.Services;

/// <summary>
/// Parses uploaded Excel files into a structured <see cref="ExcelData"/> representation.
/// </summary>
public class ExcelParserService
{
    /// <summary>
    /// Reads the first worksheet from an Excel stream, extracts headers from row 1,
    /// and returns all subsequent rows as dictionaries keyed by header name.
    /// </summary>
    public ExcelData Parse(Stream fileStream)
    {
        using var workbook = new XLWorkbook(fileStream);
        var worksheet = workbook.Worksheets.First();

        var excelData = new ExcelData();
        var lastRowUsed = worksheet.LastRowUsed()?.RowNumber() ?? 0;
        var lastColUsed = worksheet.LastColumnUsed()?.ColumnNumber() ?? 0;

        if (lastRowUsed == 0 || lastColUsed == 0)
            return excelData;

        // Extract headers from the first row
        for (int col = 1; col <= lastColUsed; col++)
        {
            var header = worksheet.Cell(1, col).GetString().Trim();
            excelData.Headers.Add(string.IsNullOrWhiteSpace(header) ? $"Column{col}" : header);
        }

        // Extract data rows
        for (int row = 2; row <= lastRowUsed; row++)
        {
            var rowData = new Dictionary<string, string>();
            for (int col = 1; col <= lastColUsed; col++)
            {
                var cell = worksheet.Cell(row, col);
                var value = cell.GetString().Trim();
                rowData[excelData.Headers[col - 1]] = value;
            }
            excelData.Rows.Add(rowData);
        }

        return excelData;
    }
}
