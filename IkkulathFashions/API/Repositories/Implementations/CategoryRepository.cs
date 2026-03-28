using Dapper;
using IkkulathFashions.API.Helpers;
using IkkulathFashions.API.Models;
using IkkulathFashions.API.Repositories.Interfaces;

namespace IkkulathFashions.API.Repositories.Implementations;

public class CategoryRepository : ICategoryRepository
{
    private readonly IDbContext _dbContext;

    public CategoryRepository(IDbContext dbContext)
    {
        _dbContext = dbContext;
    }

    public async Task<IEnumerable<Category>> GetAllAsync()
    {
        using var connection = _dbContext.CreateConnection();
        return await connection.QueryAsync<Category>("SELECT * FROM Categories ORDER BY Name");
    }

    public async Task<Category?> GetByIdAsync(int id)
    {
        using var connection = _dbContext.CreateConnection();
        return await connection.QueryFirstOrDefaultAsync<Category>(
            "SELECT * FROM Categories WHERE Id = @Id", new { Id = id });
    }

    public async Task<int> CreateAsync(Category category)
    {
        using var connection = _dbContext.CreateConnection();
        return await connection.ExecuteScalarAsync<int>(
            @"INSERT INTO Categories (Name, Description) VALUES (@Name, @Description);
              SELECT last_insert_rowid();", category);
    }

    public async Task<bool> UpdateAsync(Category category)
    {
        using var connection = _dbContext.CreateConnection();
        var affected = await connection.ExecuteAsync(
            "UPDATE Categories SET Name = @Name, Description = @Description WHERE Id = @Id", category);
        return affected > 0;
    }

    public async Task<bool> DeleteAsync(int id)
    {
        using var connection = _dbContext.CreateConnection();
        var affected = await connection.ExecuteAsync("DELETE FROM Categories WHERE Id = @Id", new { Id = id });
        return affected > 0;
    }
}
