using Dapper;
using IkkulathFashions.API.Helpers;
using IkkulathFashions.API.Models;
using IkkulathFashions.API.Repositories.Interfaces;

namespace IkkulathFashions.API.Repositories.Implementations;

public class ProductRepository : IProductRepository
{
    private readonly IDbContext _dbContext;

    public ProductRepository(IDbContext dbContext)
    {
        _dbContext = dbContext;
    }

    public async Task<IEnumerable<Product>> GetAllAsync()
    {
        using var connection = _dbContext.CreateConnection();
        return await connection.QueryAsync<Product>(
            @"SELECT p.*, c.Name as CategoryName FROM Products p
              LEFT JOIN Categories c ON p.CategoryId = c.Id
              WHERE p.IsActive = 1 ORDER BY p.Name");
    }

    public async Task<Product?> GetByIdAsync(int id)
    {
        using var connection = _dbContext.CreateConnection();
        return await connection.QueryFirstOrDefaultAsync<Product>(
            @"SELECT p.*, c.Name as CategoryName FROM Products p
              LEFT JOIN Categories c ON p.CategoryId = c.Id
              WHERE p.Id = @Id", new { Id = id });
    }

    public async Task<int> CreateAsync(Product product)
    {
        using var connection = _dbContext.CreateConnection();
        return await connection.ExecuteScalarAsync<int>(
            @"INSERT INTO Products (Name, Description, CategoryId, UnitPrice, SKU, ReorderLevel, IsActive)
              VALUES (@Name, @Description, @CategoryId, @UnitPrice, @SKU, @ReorderLevel, @IsActive);
              SELECT last_insert_rowid();", product);
    }

    public async Task<bool> UpdateAsync(Product product)
    {
        using var connection = _dbContext.CreateConnection();
        var affected = await connection.ExecuteAsync(
            @"UPDATE Products SET Name = @Name, Description = @Description, CategoryId = @CategoryId,
              UnitPrice = @UnitPrice, SKU = @SKU, ReorderLevel = @ReorderLevel, IsActive = @IsActive
              WHERE Id = @Id", product);
        return affected > 0;
    }

    public async Task<bool> DeleteAsync(int id)
    {
        using var connection = _dbContext.CreateConnection();
        var affected = await connection.ExecuteAsync(
            "UPDATE Products SET IsActive = 0 WHERE Id = @Id", new { Id = id });
        return affected > 0;
    }
}
