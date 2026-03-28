using System.Globalization;
using ExcelValidationAgent.Models;

namespace ExcelValidationAgent.Services;

/// <summary>
/// Infers column schemas from the actual data when the caller does not supply
/// an explicit schema. Scans a sample of rows to guess the most likely type
/// for each column.
/// </summary>
public class SchemaInferenceService
{
    /// <summary>
    /// Examines the first <paramref name="sampleSize"/> rows of data and infers
    /// a <see cref="ColumnSchema"/> for each header.
    /// </summary>
    public List<ColumnSchema> InferSchema(ExcelData data, int sampleSize = 100)
    {
        var schemas = new List<ColumnSchema>();
        var rowsToSample = data.Rows.Take(sampleSize).ToList();

        foreach (var header in data.Headers)
        {
            var values = rowsToSample
                .Select(r => r.TryGetValue(header, out var v) ? v : null)
                .Where(v => !string.IsNullOrWhiteSpace(v))
                .Select(v => v!)
                .ToList();

            var inferredType = InferType(values);
            var hasEmpty = rowsToSample.Any(r =>
            {
                r.TryGetValue(header, out var v);
                return string.IsNullOrWhiteSpace(v);
            });

            schemas.Add(new ColumnSchema
            {
                ColumnName = header,
                ExpectedType = inferredType,
                IsRequired = !hasEmpty // If all sampled rows have values, mark as required
            });
        }

        return schemas;
    }

    private static string InferType(List<string> values)
    {
        if (values.Count == 0)
            return "String";

        if (values.All(v => int.TryParse(v, NumberStyles.Integer, CultureInfo.InvariantCulture, out _)
                           || long.TryParse(v, NumberStyles.Integer, CultureInfo.InvariantCulture, out _)))
            return "Integer";

        if (values.All(v => decimal.TryParse(v, NumberStyles.Number, CultureInfo.InvariantCulture, out _)))
            return "Decimal";

        if (values.All(v => DateTime.TryParse(v, CultureInfo.InvariantCulture, DateTimeStyles.None, out _)))
            return "DateTime";

        if (values.All(v => bool.TryParse(v, out _) || v == "0" || v == "1"))
            return "Boolean";

        return "String";
    }
}
