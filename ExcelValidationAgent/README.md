# Excel Validation Agent API

A .NET 8 Web API that uses **Microsoft Semantic Kernel** to orchestrate an AI agent for validating uploaded Excel files.

## Features

- **Upload & validate Excel files** (.xlsx / .xls) via a REST endpoint
- **Null / empty value detection** on required columns
- **Column type validation** — verifies that cell values match expected types (String, Integer, Decimal, DateTime, Boolean, Email)
- **Auto-schema inference** — when no schema is provided, the agent infers column types from the data
- **AI-powered summary** — leverages an LLM (OpenAI / Azure OpenAI) to generate actionable data-quality summaries; falls back to a deterministic summary when no LLM key is configured
- **Swagger UI** — interactive API documentation served at the root URL

## Architecture

```
┌─────────────┐     ┌──────────────────┐     ┌──────────────────────────┐
│  Excel File  │────▶│  ExcelParser     │────▶│  Semantic Kernel Agent   │
│  (upload)    │     │  Service         │     │  ┌────────────────────┐  │
└─────────────┘     └──────────────────┘     │  │ CheckNullOrEmpty   │  │
                                              │  │ ValidateColumnTypes│  │
                    ┌──────────────────┐     │  │ SummarizeValidation│  │
                    │  Schema Inference │     │  └────────────────────┘  │
                    │  Service          │     │      (SK Plugins)        │
                    └──────────────────┘     └──────────────────────────┘
```

## Getting Started

### Prerequisites

- [.NET 8 SDK](https://dotnet.microsoft.com/download/dotnet/8.0)
- (Optional) An OpenAI or Azure OpenAI API key for AI-powered summaries

### Run

```bash
cd ExcelValidationAgent
dotnet run
```

The API starts at `http://localhost:5000` with Swagger UI at the root.

### Configuration

Edit `appsettings.json` to add your LLM key:

```json
{
  "OpenAI": {
    "ApiKey": "sk-...",
    "ModelId": "gpt-4o-mini"
  }
}
```

Or for Azure OpenAI:

```json
{
  "AzureOpenAI": {
    "Endpoint": "https://<resource>.openai.azure.com/",
    "ApiKey": "<key>",
    "DeploymentName": "gpt-4o-mini"
  }
}
```

## API Endpoints

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/ExcelValidation/validate` | Upload an Excel file for validation |
| GET | `/api/ExcelValidation/supported-types` | List supported column types |
| GET | `/api/ExcelValidation/health` | Health check |

### POST /api/ExcelValidation/validate

**Form fields:**

- `file` (required) — the Excel file
- `schemaJson` (optional) — JSON array of column schemas:

```json
[
  { "ColumnName": "Name",  "ExpectedType": "String",  "IsRequired": true  },
  { "ColumnName": "Age",   "ExpectedType": "Integer", "IsRequired": true  },
  { "ColumnName": "Email", "ExpectedType": "Email",   "IsRequired": false }
]
```

**Response:**

```json
{
  "isValid": false,
  "totalRows": 100,
  "totalColumns": 3,
  "errorCount": 5,
  "errors": [
    {
      "row": 4,
      "column": "Age",
      "cellValue": "abc",
      "errorType": "TypeMismatch",
      "message": "Value 'abc' is not a valid Integer in column 'Age'."
    }
  ],
  "aiSummary": "..."
}
```

## Technology Stack

- .NET 8 / ASP.NET Core Web API
- Microsoft Semantic Kernel
- ClosedXML (Excel parsing)
- Swashbuckle (Swagger/OpenAPI)
