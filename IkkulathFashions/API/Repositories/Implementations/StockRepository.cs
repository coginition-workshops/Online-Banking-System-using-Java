using Dapper;
using IkkulathFashions.API.Helpers;
using IkkulathFashions.API.Models;
using IkkulathFashions.API.Repositories.Interfaces;

namespace IkkulathFashions.API.Repositories.Implementations;

public class StockRepository : IStockRepository
{
    private readonly IDbContext _dbContext;

    public StockRepository(IDbContext dbContext)
    {
        _dbContext = dbContext;
    }

    public async Task<IEnumerable<Stock>> GetAllAsync()
    {
        using var connection = _dbContext.CreateConnection();
        return await connection.QueryAsync<Stock>(
            @"SELECT st.Id, st.ProductId, p.Name as ProductName, c.Name as CategoryName,
              p.SKU, st.Quantity, p.UnitPrice, p.ReorderLevel, st.LastUpdated
              FROM Stock st
              LEFT JOIN Products p ON st.ProductId = p.Id
              LEFT JOIN Categories c ON p.CategoryId = c.Id
              WHERE p.IsActive = 1
              ORDER BY p.Name");
    }

    public async Task<Stock?> GetByProductIdAsync(int productId)
    {
        using var connection = _dbContext.CreateConnection();
        return await connection.QueryFirstOrDefaultAsync<Stock>(
            @"SELECT st.Id, st.ProductId, p.Name as ProductName, c.Name as CategoryName,
              p.SKU, st.Quantity, p.UnitPrice, p.ReorderLevel, st.LastUpdated
              FROM Stock st
              LEFT JOIN Products p ON st.ProductId = p.Id
              LEFT JOIN Categories c ON p.CategoryId = c.Id
              WHERE st.ProductId = @ProductId", new { ProductId = productId });
    }

    public async Task<IEnumerable<Stock>> GetLowStockAsync()
    {
        using var connection = _dbContext.CreateConnection();
        return await connection.QueryAsync<Stock>(
            @"SELECT st.Id, st.ProductId, p.Name as ProductName, c.Name as CategoryName,
              p.SKU, st.Quantity, p.UnitPrice, p.ReorderLevel, st.LastUpdated
              FROM Stock st
              LEFT JOIN Products p ON st.ProductId = p.Id
              LEFT JOIN Categories c ON p.CategoryId = c.Id
              WHERE p.IsActive = 1 AND st.Quantity <= p.ReorderLevel
              ORDER BY st.Quantity ASC");
    }

    public async Task<bool> UpdateQuantityAsync(int productId, int quantityChange)
    {
        using var connection = _dbContext.CreateConnection();
        var affected = await connection.ExecuteAsync(
            @"UPDATE Stock SET Quantity = Quantity + @QuantityChange, LastUpdated = datetime('now')
              WHERE ProductId = @ProductId",
            new { ProductId = productId, QuantityChange = quantityChange });
        return affected > 0;
    }

    public async Task<IEnumerable<StockMovement>> GetMovementsByProductIdAsync(int productId)
    {
        using var connection = _dbContext.CreateConnection();
        return await connection.QueryAsync<StockMovement>(
            @"SELECT sm.*, p.Name as ProductName FROM StockMovements sm
              LEFT JOIN Products p ON sm.ProductId = p.Id
              WHERE sm.ProductId = @ProductId
              ORDER BY sm.MovementDate DESC", new { ProductId = productId });
    }

    public async Task<IEnumerable<StockMovement>> GetRecentMovementsAsync(int count = 50)
    {
        using var connection = _dbContext.CreateConnection();
        return await connection.QueryAsync<StockMovement>(
            @"SELECT sm.*, p.Name as ProductName FROM StockMovements sm
              LEFT JOIN Products p ON sm.ProductId = p.Id
              ORDER BY sm.MovementDate DESC LIMIT @Count", new { Count = count });
    }

    public async Task AddMovementAsync(StockMovement movement)
    {
        using var connection = _dbContext.CreateConnection();
        await connection.ExecuteAsync(
            @"INSERT INTO StockMovements (ProductId, MovementType, ReferenceId, ReferenceNumber, QuantityChange, BalanceAfter, MovementDate)
              VALUES (@ProductId, @MovementType, @ReferenceId, @ReferenceNumber, @QuantityChange, @BalanceAfter, @MovementDate)",
            movement);
    }

    public async Task EnsureStockRecordAsync(int productId)
    {
        using var connection = _dbContext.CreateConnection();
        var exists = await connection.ExecuteScalarAsync<int>(
            "SELECT COUNT(*) FROM Stock WHERE ProductId = @ProductId", new { ProductId = productId });
        if (exists == 0)
        {
            await connection.ExecuteAsync(
                "INSERT INTO Stock (ProductId, Quantity) VALUES (@ProductId, 0)", new { ProductId = productId });
        }
    }
}
