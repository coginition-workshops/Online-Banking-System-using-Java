using ExcelValidationAgent.Plugins;
using ExcelValidationAgent.Services;
using Microsoft.SemanticKernel;

var builder = WebApplication.CreateBuilder(args);

// ---------------------------------------------------------------------------
// Swagger / OpenAPI
// ---------------------------------------------------------------------------
builder.Services.AddEndpointsApiExplorer();
builder.Services.AddSwaggerGen(options =>
{
    options.SwaggerDoc("v1", new Microsoft.OpenApi.Models.OpenApiInfo
    {
        Title = "Excel Validation Agent API",
        Version = "v1",
        Description = "A .NET Core API that uses a Microsoft Semantic Kernel AI agent " +
                      "to validate uploaded Excel files — checking for null/empty values " +
                      "and verifying column data types."
    });
});

// ---------------------------------------------------------------------------
// Controllers
// ---------------------------------------------------------------------------
builder.Services.AddControllers();

// ---------------------------------------------------------------------------
// Application services
// ---------------------------------------------------------------------------
builder.Services.AddSingleton<ExcelParserService>();
builder.Services.AddSingleton<SchemaInferenceService>();

// ---------------------------------------------------------------------------
// Semantic Kernel setup
// ---------------------------------------------------------------------------
builder.Services.AddSingleton<Kernel>(sp =>
{
    var config = sp.GetRequiredService<IConfiguration>();
    var kernelBuilder = Kernel.CreateBuilder();

    // Register the Excel validation plugin
    kernelBuilder.Plugins.AddFromType<ExcelValidationPlugin>("ExcelValidation");

    // Optionally wire up an OpenAI / Azure OpenAI chat completion backend.
    // When keys are not configured the agent still works using the
    // deterministic plugin functions; the AI summary falls back gracefully.
    var openAiKey = config["OpenAI:ApiKey"];
    var openAiModel = config["OpenAI:ModelId"] ?? "gpt-4o-mini";

    if (!string.IsNullOrWhiteSpace(openAiKey))
    {
        kernelBuilder.AddOpenAIChatCompletion(openAiModel, openAiKey);
    }
    else
    {
        var azureEndpoint = config["AzureOpenAI:Endpoint"];
        var azureKey = config["AzureOpenAI:ApiKey"];
        var azureDeployment = config["AzureOpenAI:DeploymentName"] ?? "gpt-4o-mini";

        if (!string.IsNullOrWhiteSpace(azureEndpoint) && !string.IsNullOrWhiteSpace(azureKey))
        {
            kernelBuilder.AddAzureOpenAIChatCompletion(azureDeployment, azureEndpoint, azureKey);
        }
    }

    return kernelBuilder.Build();
});

builder.Services.AddScoped<ValidationAgentService>();

// ---------------------------------------------------------------------------
// Build & configure middleware
// ---------------------------------------------------------------------------
var app = builder.Build();

app.UseSwagger();
app.UseSwaggerUI(c =>
{
    c.SwaggerEndpoint("/swagger/v1/swagger.json", "Excel Validation Agent API v1");
    c.RoutePrefix = string.Empty; // Serve Swagger UI at the root
});

app.MapControllers();

app.Run();
