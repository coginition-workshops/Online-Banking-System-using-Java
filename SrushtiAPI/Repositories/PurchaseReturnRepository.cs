using Dapper;
using Microsoft.Data.Sqlite;
using SrushtiAPI.DTOs;
using SrushtiAPI.Models;
using SrushtiAPI.Repositories.Interfaces;

namespace SrushtiAPI.Repositories;

public class PurchaseReturnRepository : IPurchaseReturnRepository
{
    private readonly string _connectionString;

    public PurchaseReturnRepository(string connectionString)
    {
        _connectionString = connectionString;
    }

    private SqliteConnection GetConnection() => new(_connectionString);

    public async Task<IEnumerable<PurchaseReturn>> GetAllAsync()
    {
        using var connection = GetConnection();
        return await connection.QueryAsync<PurchaseReturn>("SELECT * FROM PurchaseReturns ORDER BY Id DESC");
    }

    public async Task<PurchaseReturn?> GetByIdAsync(int id)
    {
        using var connection = GetConnection();
        return await connection.QueryFirstOrDefaultAsync<PurchaseReturn>("SELECT * FROM PurchaseReturns WHERE Id = @Id", new { Id = id });
    }

    public async Task<int> AddAsync(PurchaseReturn entity)
    {
        using var connection = GetConnection();
        return await connection.ExecuteScalarAsync<int>(@"
            INSERT INTO PurchaseReturns (ProductName, Category, Quantity, UnitPrice, TotalAmount, SupplierName, Reason, RefundMethod, ReturnDate, Remarks)
            VALUES (@ProductName, @Category, @Quantity, @UnitPrice, @TotalAmount, @SupplierName, @Reason, @RefundMethod, @ReturnDate, @Remarks);
            SELECT last_insert_rowid();", entity);
    }

    public async Task<bool> UpdateAsync(PurchaseReturn entity)
    {
        using var connection = GetConnection();
        var rows = await connection.ExecuteAsync(@"
            UPDATE PurchaseReturns SET ProductName = @ProductName, Category = @Category, Quantity = @Quantity,
            UnitPrice = @UnitPrice, TotalAmount = @TotalAmount, SupplierName = @SupplierName,
            Reason = @Reason, RefundMethod = @RefundMethod, ReturnDate = @ReturnDate, Remarks = @Remarks WHERE Id = @Id", entity);
        return rows > 0;
    }

    public async Task<bool> DeleteAsync(int id)
    {
        using var connection = GetConnection();
        var rows = await connection.ExecuteAsync("DELETE FROM PurchaseReturns WHERE Id = @Id", new { Id = id });
        return rows > 0;
    }

    public async Task<PurchaseReturnReportDto> GetReportAsync()
    {
        using var connection = GetConnection();
        var returns = (await connection.QueryAsync<PurchaseReturn>("SELECT * FROM PurchaseReturns")).ToList();

        return new PurchaseReturnReportDto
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
