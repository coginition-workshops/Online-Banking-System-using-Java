using Dapper;
using SrushtiAPI.Data;
using SrushtiAPI.Models;
using SrushtiAPI.Repositories.Interfaces;

namespace SrushtiAPI.Repositories;

public class SalesRepository : ISalesRepository
{
    private readonly DapperContext _context;

    public SalesRepository(DapperContext context)
    {
        _context = context;
    }

    public async Task<IEnumerable<Sales>> GetAllAsync()
    {
        const string query = "SELECT * FROM Sales";
        using var connection = _context.CreateConnection();
        return await connection.QueryAsync<Sales>(query);
    }

    public async Task<Sales?> GetByIdAsync(int id)
    {
        const string query = "SELECT * FROM Sales WHERE Id = @Id";
        using var connection = _context.CreateConnection();
        return await connection.QuerySingleOrDefaultAsync<Sales>(query, new { Id = id });
    }

    public async Task<Sales> CreateAsync(Sales sales)
    {
        const string query = @"
            INSERT INTO Sales (ProductName, Quantity, UnitPrice, TotalAmount, CustomerName, SaleDate)
            VALUES (@ProductName, @Quantity, @UnitPrice, @TotalAmount, @CustomerName, @SaleDate);
            SELECT CAST(SCOPE_IDENTITY() AS INT)";

        using var connection = _context.CreateConnection();
        var id = await connection.QuerySingleAsync<int>(query, new
        {
            sales.ProductName,
            sales.Quantity,
            sales.UnitPrice,
            sales.TotalAmount,
            sales.CustomerName,
            sales.SaleDate
        });

        sales.Id = id;
        return sales;
    }

    public async Task<bool> UpdateAsync(Sales sales)
    {
        const string query = @"
            UPDATE Sales 
            SET ProductName = @ProductName, 
                Quantity = @Quantity, 
                UnitPrice = @UnitPrice, 
                TotalAmount = @TotalAmount, 
                CustomerName = @CustomerName, 
                SaleDate = @SaleDate
            WHERE Id = @Id";

        using var connection = _context.CreateConnection();
        var affected = await connection.ExecuteAsync(query, sales);
        return affected > 0;
    }

    public async Task<bool> DeleteAsync(int id)
    {
        const string query = "DELETE FROM Sales WHERE Id = @Id";
        using var connection = _context.CreateConnection();
        var affected = await connection.ExecuteAsync(query, new { Id = id });
        return affected > 0;
    }
}
