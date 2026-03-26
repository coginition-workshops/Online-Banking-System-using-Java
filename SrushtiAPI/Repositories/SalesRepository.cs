using Dapper;
using Microsoft.Data.Sqlite;
using SrushtiAPI.DTOs;
using SrushtiAPI.Models;
using SrushtiAPI.Repositories.Interfaces;

namespace SrushtiAPI.Repositories;

public class SalesRepository : ISalesRepository
{
    private readonly string _connectionString;

    public SalesRepository(string connectionString)
    {
        _connectionString = connectionString;
    }

    private SqliteConnection GetConnection() => new(_connectionString);

    public async Task<IEnumerable<Sales>> GetAllAsync()
    {
        using var connection = GetConnection();
        return await connection.QueryAsync<Sales>("SELECT * FROM Sales ORDER BY Id DESC");
    }

    public async Task<Sales?> GetByIdAsync(int id)
    {
        using var connection = GetConnection();
        return await connection.QueryFirstOrDefaultAsync<Sales>("SELECT * FROM Sales WHERE Id = @Id", new { Id = id });
    }

    public async Task<int> AddAsync(Sales entity)
    {
        using var connection = GetConnection();
        return await connection.ExecuteScalarAsync<int>(@"
            INSERT INTO Sales (ProductName, Category, Quantity, UnitPrice, TotalAmount, CustomerName, PaymentMethod, SalesDate, Remarks)
            VALUES (@ProductName, @Category, @Quantity, @UnitPrice, @TotalAmount, @CustomerName, @PaymentMethod, @SalesDate, @Remarks);
            SELECT last_insert_rowid();", entity);
    }

    public async Task<bool> UpdateAsync(Sales entity)
    {
        using var connection = GetConnection();
        var rows = await connection.ExecuteAsync(@"
            UPDATE Sales SET ProductName = @ProductName, Category = @Category, Quantity = @Quantity,
            UnitPrice = @UnitPrice, TotalAmount = @TotalAmount, CustomerName = @CustomerName,
            PaymentMethod = @PaymentMethod, SalesDate = @SalesDate, Remarks = @Remarks WHERE Id = @Id", entity);
        return rows > 0;
    }

    public async Task<bool> DeleteAsync(int id)
    {
        using var connection = GetConnection();
        var rows = await connection.ExecuteAsync("DELETE FROM Sales WHERE Id = @Id", new { Id = id });
        return rows > 0;
    }

    public async Task<SalesReportDto> GetReportAsync()
    {
        using var connection = GetConnection();
        var sales = (await connection.QueryAsync<Sales>("SELECT * FROM Sales")).ToList();

        return new SalesReportDto
        {
            TotalSales = sales.Count,
            TotalRevenue = sales.Sum(s => s.TotalAmount),
            AverageOrderValue = sales.Count > 0 ? sales.Average(s => s.TotalAmount) : 0,
            CategoryBreakdown = sales.GroupBy(s => s.Category).Select(g => new CategoryBreakdown
            {
                Category = g.Key,
                Count = g.Count(),
                Total = g.Sum(s => s.TotalAmount)
            }).ToList(),
            PaymentMethodBreakdown = sales.GroupBy(s => s.PaymentMethod).Select(g => new MethodBreakdown
            {
                Method = g.Key,
                Count = g.Count(),
                Total = g.Sum(s => s.TotalAmount)
            }).ToList()
        };
    }
}
