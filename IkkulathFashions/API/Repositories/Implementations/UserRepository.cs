using Dapper;
using IkkulathFashions.API.Helpers;
using IkkulathFashions.API.Models;
using IkkulathFashions.API.Repositories.Interfaces;

namespace IkkulathFashions.API.Repositories.Implementations;

public class UserRepository : IUserRepository
{
    private readonly IDbContext _dbContext;

    public UserRepository(IDbContext dbContext)
    {
        _dbContext = dbContext;
    }

    public async Task<User?> GetByUsernameAsync(string username)
    {
        using var connection = _dbContext.CreateConnection();
        return await connection.QueryFirstOrDefaultAsync<User>(
            "SELECT * FROM Users WHERE Username = @Username", new { Username = username });
    }

    public async Task<User?> GetByIdAsync(int id)
    {
        using var connection = _dbContext.CreateConnection();
        return await connection.QueryFirstOrDefaultAsync<User>(
            "SELECT * FROM Users WHERE Id = @Id", new { Id = id });
    }

    public async Task<IEnumerable<User>> GetAllAsync()
    {
        using var connection = _dbContext.CreateConnection();
        return await connection.QueryAsync<User>("SELECT Id, Username, FullName, Role, IsActive, CreatedAt FROM Users");
    }

    public async Task<int> CreateAsync(User user)
    {
        using var connection = _dbContext.CreateConnection();
        return await connection.ExecuteScalarAsync<int>(
            @"INSERT INTO Users (Username, PasswordHash, FullName, Role, IsActive)
              VALUES (@Username, @PasswordHash, @FullName, @Role, @IsActive);
              SELECT last_insert_rowid();", user);
    }

    public async Task<bool> UpdateAsync(User user)
    {
        using var connection = _dbContext.CreateConnection();
        var affected = await connection.ExecuteAsync(
            @"UPDATE Users SET FullName = @FullName, Role = @Role, IsActive = @IsActive WHERE Id = @Id", user);
        return affected > 0;
    }
}
