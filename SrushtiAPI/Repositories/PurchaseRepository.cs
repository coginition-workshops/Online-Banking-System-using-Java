using Dapper;
using SrushtiAPI.Data;
using SrushtiAPI.Models;
using SrushtiAPI.Repositories.Interfaces;

namespace SrushtiAPI.Repositories;

public class PurchaseRepository : IPurchaseRepository
{
    private readonly DapperContext _context;

    public PurchaseRepository(DapperContext context)
    {
        _context = context;
    }

    public async Task<IEnumerable<Purchase>> GetAllAsync()
    {
        const string query = "SELECT * FROM Purchases";
        using var connection = _context.CreateConnection();
        return await connection.QueryAsync<Purchase>(query);
    }

    public async Task<Purchase?> GetByIdAsync(int id)
    {
        const string query = "SELECT * FROM Purchases WHERE Id = @Id";
        using var connection = _context.CreateConnection();
        return await connection.QuerySingleOrDefaultAsync<Purchase>(query, new { Id = id });
    }

    public async Task<Purchase> CreateAsync(Purchase purchase)
    {
        const string query = @"
            INSERT INTO Purchases (ProductName, Quantity, UnitPrice, TotalAmount, SupplierName, PurchaseDate)
            VALUES (@ProductName, @Quantity, @UnitPrice, @TotalAmount, @SupplierName, @PurchaseDate);
            SELECT CAST(SCOPE_IDENTITY() AS INT)";

        using var connection = _context.CreateConnection();
        var id = await connection.QuerySingleAsync<int>(query, new
        {
            purchase.ProductName,
            purchase.Quantity,
            purchase.UnitPrice,
            purchase.TotalAmount,
            purchase.SupplierName,
            purchase.PurchaseDate
        });

        purchase.Id = id;
        return purchase;
    }

    public async Task<bool> UpdateAsync(Purchase purchase)
    {
        const string query = @"
            UPDATE Purchases 
            SET ProductName = @ProductName, 
                Quantity = @Quantity, 
                UnitPrice = @UnitPrice, 
                TotalAmount = @TotalAmount, 
                SupplierName = @SupplierName, 
                PurchaseDate = @PurchaseDate
            WHERE Id = @Id";

        using var connection = _context.CreateConnection();
        var affected = await connection.ExecuteAsync(query, purchase);
        return affected > 0;
    }

    public async Task<bool> DeleteAsync(int id)
    {
        const string query = "DELETE FROM Purchases WHERE Id = @Id";
        using var connection = _context.CreateConnection();
        var affected = await connection.ExecuteAsync(query, new { Id = id });
        return affected > 0;
    }
}
