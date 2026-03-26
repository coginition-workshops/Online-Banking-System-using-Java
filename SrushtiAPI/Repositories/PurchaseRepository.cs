using Dapper;
using Microsoft.Data.Sqlite;
using SrushtiAPI.DTOs;
using SrushtiAPI.Models;
using SrushtiAPI.Repositories.Interfaces;

namespace SrushtiAPI.Repositories;

public class PurchaseRepository : IPurchaseRepository
{
    private readonly string _connectionString;

    public PurchaseRepository(string connectionString)
    {
        _connectionString = connectionString;
    }

    private SqliteConnection GetConnection() => new(_connectionString);

    public async Task<IEnumerable<Purchase>> GetAllAsync()
    {
        using var connection = GetConnection();
        return await connection.QueryAsync<Purchase>("SELECT * FROM Purchases ORDER BY Id DESC");
    }

    public async Task<Purchase?> GetByIdAsync(int id)
    {
        using var connection = GetConnection();
        return await connection.QueryFirstOrDefaultAsync<Purchase>("SELECT * FROM Purchases WHERE Id = @Id", new { Id = id });
    }

    public async Task<int> AddAsync(Purchase entity)
    {
        using var connection = GetConnection();
        return await connection.ExecuteScalarAsync<int>(@"
            INSERT INTO Purchases (ProductName, Category, Quantity, UnitPrice, TotalAmount, SupplierName, PaymentMethod, PurchaseDate, Remarks)
            VALUES (@ProductName, @Category, @Quantity, @UnitPrice, @TotalAmount, @SupplierName, @PaymentMethod, @PurchaseDate, @Remarks);
            SELECT last_insert_rowid();", entity);
    }

    public async Task<bool> UpdateAsync(Purchase entity)
    {
        using var connection = GetConnection();
        var rows = await connection.ExecuteAsync(@"
            UPDATE Purchases SET ProductName = @ProductName, Category = @Category, Quantity = @Quantity,
            UnitPrice = @UnitPrice, TotalAmount = @TotalAmount, SupplierName = @SupplierName,
            PaymentMethod = @PaymentMethod, PurchaseDate = @PurchaseDate, Remarks = @Remarks WHERE Id = @Id", entity);
        return rows > 0;
    }

    public async Task<bool> DeleteAsync(int id)
    {
        using var connection = GetConnection();
        var rows = await connection.ExecuteAsync("DELETE FROM Purchases WHERE Id = @Id", new { Id = id });
        return rows > 0;
    }

    public async Task<PurchaseReportDto> GetReportAsync()
    {
        using var connection = GetConnection();
        var purchases = (await connection.QueryAsync<Purchase>("SELECT * FROM Purchases")).ToList();

        return new PurchaseReportDto
        {
            TotalPurchases = purchases.Count,
            TotalExpenditure = purchases.Sum(p => p.TotalAmount),
            AverageOrderValue = purchases.Count > 0 ? purchases.Average(p => p.TotalAmount) : 0,
            CategoryBreakdown = purchases.GroupBy(p => p.Category).Select(g => new CategoryBreakdown
            {
                Category = g.Key,
                Count = g.Count(),
                Total = g.Sum(p => p.TotalAmount)
            }).ToList(),
            PaymentMethodBreakdown = purchases.GroupBy(p => p.PaymentMethod).Select(g => new MethodBreakdown
            {
                Method = g.Key,
                Count = g.Count(),
                Total = g.Sum(p => p.TotalAmount)
            }).ToList()
        };
    }
}
