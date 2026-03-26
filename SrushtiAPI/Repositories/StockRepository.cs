using Dapper;
using Microsoft.Data.Sqlite;
using SrushtiAPI.DTOs;
using SrushtiAPI.Models;
using SrushtiAPI.Repositories.Interfaces;

namespace SrushtiAPI.Repositories;

public class StockRepository : IStockRepository
{
    private readonly string _connectionString;

    public StockRepository(string connectionString)
    {
        _connectionString = connectionString;
    }

    private SqliteConnection GetConnection() => new(_connectionString);

    public async Task<IEnumerable<Stock>> GetAllAsync()
    {
        using var connection = GetConnection();
        return await connection.QueryAsync<Stock>("SELECT * FROM Stocks ORDER BY Id DESC");
    }

    public async Task<Stock?> GetByIdAsync(int id)
    {
        using var connection = GetConnection();
        return await connection.QueryFirstOrDefaultAsync<Stock>("SELECT * FROM Stocks WHERE Id = @Id", new { Id = id });
    }

    public async Task<int> AddAsync(Stock entity)
    {
        using var connection = GetConnection();
        return await connection.ExecuteScalarAsync<int>(@"
            INSERT INTO Stocks (ProductName, Category, Quantity, UnitPrice, TotalValue, SupplierName, Location, StockDate, Status, Remarks)
            VALUES (@ProductName, @Category, @Quantity, @UnitPrice, @TotalValue, @SupplierName, @Location, @StockDate, @Status, @Remarks);
            SELECT last_insert_rowid();", entity);
    }

    public async Task<bool> UpdateAsync(Stock entity)
    {
        using var connection = GetConnection();
        var rows = await connection.ExecuteAsync(@"
            UPDATE Stocks SET ProductName = @ProductName, Category = @Category, Quantity = @Quantity,
            UnitPrice = @UnitPrice, TotalValue = @TotalValue, SupplierName = @SupplierName,
            Location = @Location, StockDate = @StockDate, Status = @Status, Remarks = @Remarks WHERE Id = @Id", entity);
        return rows > 0;
    }

    public async Task<bool> DeleteAsync(int id)
    {
        using var connection = GetConnection();
        var rows = await connection.ExecuteAsync("DELETE FROM Stocks WHERE Id = @Id", new { Id = id });
        return rows > 0;
    }

    public async Task<StockReportDto> GetReportAsync()
    {
        using var connection = GetConnection();
        var stocks = (await connection.QueryAsync<Stock>("SELECT * FROM Stocks")).ToList();

        return new StockReportDto
        {
            TotalItems = stocks.Count,
            TotalValue = stocks.Sum(s => s.TotalValue),
            TotalQuantity = stocks.Sum(s => s.Quantity),
            AverageValue = stocks.Count > 0 ? stocks.Average(s => s.TotalValue) : 0,
            CategoryBreakdown = stocks.GroupBy(s => s.Category).Select(g => new CategoryBreakdown
            {
                Category = g.Key,
                Count = g.Count(),
                Total = g.Sum(s => s.TotalValue)
            }).ToList(),
            LocationBreakdown = stocks.GroupBy(s => s.Location).Select(g => new LocationBreakdown
            {
                Location = g.Key,
                Count = g.Count(),
                Total = g.Sum(s => s.TotalValue)
            }).ToList(),
            StatusBreakdown = stocks.GroupBy(s => s.Status).Select(g => new StatusBreakdown
            {
                Status = g.Key,
                Count = g.Count(),
                Total = g.Sum(s => s.TotalValue)
            }).ToList()
        };
    }
}
