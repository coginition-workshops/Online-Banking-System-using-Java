using Dapper;
using Microsoft.Data.Sqlite;
using SrushtiAPI.DTOs;
using SrushtiAPI.Models;
using SrushtiAPI.Repositories.Interfaces;

namespace SrushtiAPI.Repositories;

public class SalesReturnRepository : ISalesReturnRepository
{
    private readonly string _connectionString;

    public SalesReturnRepository(string connectionString)
    {
        _connectionString = connectionString;
    }

    private SqliteConnection GetConnection() => new(_connectionString);

    public async Task<IEnumerable<SalesReturn>> GetAllAsync()
    {
        using var connection = GetConnection();
        return await connection.QueryAsync<SalesReturn>("SELECT * FROM SalesReturns ORDER BY Id DESC");
    }

    public async Task<SalesReturn?> GetByIdAsync(int id)
    {
        using var connection = GetConnection();
        return await connection.QueryFirstOrDefaultAsync<SalesReturn>("SELECT * FROM SalesReturns WHERE Id = @Id", new { Id = id });
    }

    public async Task<int> AddAsync(SalesReturn entity)
    {
        using var connection = GetConnection();
        return await connection.ExecuteScalarAsync<int>(@"
            INSERT INTO SalesReturns (ProductName, Category, Quantity, UnitPrice, TotalAmount, CustomerName, Reason, RefundMethod, ReturnDate, Remarks)
            VALUES (@ProductName, @Category, @Quantity, @UnitPrice, @TotalAmount, @CustomerName, @Reason, @RefundMethod, @ReturnDate, @Remarks);
            SELECT last_insert_rowid();", entity);
    }

    public async Task<bool> UpdateAsync(SalesReturn entity)
    {
        using var connection = GetConnection();
        var rows = await connection.ExecuteAsync(@"
            UPDATE SalesReturns SET ProductName = @ProductName, Category = @Category, Quantity = @Quantity,
            UnitPrice = @UnitPrice, TotalAmount = @TotalAmount, CustomerName = @CustomerName,
            Reason = @Reason, RefundMethod = @RefundMethod, ReturnDate = @ReturnDate, Remarks = @Remarks WHERE Id = @Id", entity);
        return rows > 0;
    }

    public async Task<bool> DeleteAsync(int id)
    {
        using var connection = GetConnection();
        var rows = await connection.ExecuteAsync("DELETE FROM SalesReturns WHERE Id = @Id", new { Id = id });
        return rows > 0;
    }

    public async Task<SalesReturnReportDto> GetReportAsync()
    {
        using var connection = GetConnection();
        var returns = (await connection.QueryAsync<SalesReturn>("SELECT * FROM SalesReturns")).ToList();

        return new SalesReturnReportDto
        {
            TotalReturns = returns.Count,
            TotalRefunds = returns.Sum(r => r.TotalAmount),
            AverageRefundValue = returns.Count > 0 ? returns.Average(r => r.TotalAmount) : 0,
            CategoryBreakdown = returns.GroupBy(r => r.Category).Select(g => new CategoryBreakdown
            {
                Category = g.Key,
                Count = g.Count(),
                Total = g.Sum(r => r.TotalAmount)
            }).ToList(),
            RefundMethodBreakdown = returns.GroupBy(r => r.RefundMethod).Select(g => new MethodBreakdown
            {
                Method = g.Key,
                Count = g.Count(),
                Total = g.Sum(r => r.TotalAmount)
            }).ToList()
        };
    }
}
