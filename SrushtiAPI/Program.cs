using System.Text;
using Microsoft.AspNetCore.Authentication.JwtBearer;
using Microsoft.IdentityModel.Tokens;
using Microsoft.OpenApi.Models;
using SrushtiAPI.Data;
using SrushtiAPI.Helpers;
using SrushtiAPI.Repositories;
using SrushtiAPI.Repositories.Interfaces;

var builder = WebApplication.CreateBuilder(args);

// Configuration
var connectionString = builder.Configuration.GetConnectionString("DefaultConnection")
    ?? "Data Source=srushti.db";
var jwtSecret = builder.Configuration["Jwt:Secret"]
    ?? "SrushtiAPI_SuperSecretKey_2024_MinLength32Chars!";
var jwtIssuer = builder.Configuration["Jwt:Issuer"] ?? "SrushtiAPI";
var jwtAudience = builder.Configuration["Jwt:Audience"] ?? "SrushtiUI";

// Initialize database
var dbInitializer = new DatabaseInitializer(connectionString);
dbInitializer.Initialize();

// Add controllers
builder.Services.AddControllers();

// Add Swagger
builder.Services.AddEndpointsApiExplorer();
builder.Services.AddSwaggerGen(options =>
{
    options.SwaggerDoc("v1", new OpenApiInfo
    {
        Title = "SrushtiAPI",
        Version = "v1",
        Description = ".NET Core API for srushtiUI with Repository Pattern and Dapper"
    });

    options.AddSecurityDefinition("Bearer", new OpenApiSecurityScheme
    {
        Name = "Authorization",
        Type = SecuritySchemeType.ApiKey,
        Scheme = "Bearer",
        BearerFormat = "JWT",
        In = ParameterLocation.Header,
        Description = "Enter 'Bearer' followed by a space and the JWT token"
    });

    options.AddSecurityRequirement(new OpenApiSecurityRequirement
    {
        {
            new OpenApiSecurityScheme
            {
                Reference = new OpenApiReference
                {
                    Type = ReferenceType.SecurityScheme,
                    Id = "Bearer"
                }
            },
            Array.Empty<string>()
        }
    });
});

// Add JWT Authentication
builder.Services.AddAuthentication(options =>
{
    options.DefaultAuthenticateScheme = JwtBearerDefaults.AuthenticationScheme;
    options.DefaultChallengeScheme = JwtBearerDefaults.AuthenticationScheme;
})
.AddJwtBearer(options =>
{
    options.TokenValidationParameters = new TokenValidationParameters
    {
        ValidateIssuer = true,
        ValidateAudience = true,
        ValidateLifetime = true,
        ValidateIssuerSigningKey = true,
        ValidIssuer = jwtIssuer,
        ValidAudience = jwtAudience,
        IssuerSigningKey = new SymmetricSecurityKey(Encoding.ASCII.GetBytes(jwtSecret))
    };
});

builder.Services.AddAuthorization();

// Add CORS
builder.Services.AddCors(options =>
{
    options.AddPolicy("AllowAll", policy =>
    {
        policy.AllowAnyOrigin()
              .AllowAnyMethod()
              .AllowAnyHeader();
    });
});

// Register repositories (Repository Pattern with Dapper)
builder.Services.AddSingleton(connectionString);
builder.Services.AddScoped<IUserRepository>(_ => new UserRepository(connectionString));
builder.Services.AddScoped<ISalesRepository>(_ => new SalesRepository(connectionString));
builder.Services.AddScoped<IPurchaseRepository>(_ => new PurchaseRepository(connectionString));
builder.Services.AddScoped<ISalesReturnRepository>(_ => new SalesReturnRepository(connectionString));
builder.Services.AddScoped<IPurchaseReturnRepository>(_ => new PurchaseReturnRepository(connectionString));
builder.Services.AddScoped<IStockRepository>(_ => new StockRepository(connectionString));
builder.Services.AddScoped<IEmployeeRepository>(_ => new EmployeeRepository(connectionString));
builder.Services.AddScoped<IPayrollRepository>(_ => new PayrollRepository(connectionString));

// Register helpers
builder.Services.AddSingleton<JwtHelper>();

var app = builder.Build();

// Configure the HTTP request pipeline
app.UseCors("AllowAll");

app.UseSwagger();
app.UseSwaggerUI(options =>
{
    options.SwaggerEndpoint("/swagger/v1/swagger.json", "SrushtiAPI v1");
    options.RoutePrefix = "swagger";
});

app.UseAuthentication();
app.UseAuthorization();

app.MapControllers();

// Root endpoint
app.MapGet("/", () => Results.Ok(new
{
    name = "SrushtiAPI",
    version = "1.0.0",
    description = ".NET Core API for srushtiUI with Repository Pattern and Dapper",
    swagger = "/swagger",
    endpoints = new[]
    {
        "POST /api/auth/login",
        "POST /api/auth/register",
        "GET/POST/PUT/DELETE /api/sales",
        "GET /api/sales/report",
        "GET/POST/PUT/DELETE /api/purchase",
        "GET /api/purchase/report",
        "GET/POST/PUT/DELETE /api/salesreturn",
        "GET /api/salesreturn/report",
        "GET/POST/PUT/DELETE /api/purchasereturn",
        "GET /api/purchasereturn/report",
        "GET/POST/PUT/DELETE /api/stock",
        "GET /api/stock/report",
        "GET/POST/PUT/DELETE /api/employee",
        "GET /api/employee/report",
        "GET /api/employee/names",
        "GET /api/employee/by-name/{name}",
        "GET/POST/PUT/DELETE /api/payroll",
        "GET /api/payroll/report",
        "GET /api/dashboard"
    }
}));

app.Run();
