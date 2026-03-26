using Dapper;
using Microsoft.Data.Sqlite;
using SrushtiAPI.Models;
using SrushtiAPI.Repositories.Interfaces;

namespace SrushtiAPI.Repositories;

public class UserRepository : IUserRepository
{
    private readonly string _connectionString;

    public UserRepository(string connectionString)
    {
        _connectionString = connectionString;
    }

    private SqliteConnection GetConnection() => new(_connectionString);

    public async Task<IEnumerable<User>> GetAllAsync()
    {
        using var connection = GetConnection();
        return await connection.QueryAsync<User>("SELECT * FROM Users");
    }

    public async Task<User?> GetByIdAsync(int id)
    {
        using var connection = GetConnection();
        return await connection.QueryFirstOrDefaultAsync<User>("SELECT * FROM Users WHERE Id = @Id", new { Id = id });
    }

    public async Task<User?> GetByUsernameAsync(string username)
    {
        using var connection = GetConnection();
        return await connection.QueryFirstOrDefaultAsync<User>(
            "SELECT * FROM Users WHERE Username = @Username", new { Username = username });
    }

    public async Task<bool> UsernameExistsAsync(string username)
    {
        using var connection = GetConnection();
        var count = await connection.ExecuteScalarAsync<int>(
            "SELECT COUNT(*) FROM Users WHERE Username = @Username", new { Username = username });
        return count > 0;
    }

    public async Task<int> AddAsync(User entity)
    {
        using var connection = GetConnection();
        return await connection.ExecuteScalarAsync<int>(@"
            INSERT INTO Users (Username, Password, Role, FullName, Email)
            VALUES (@Username, @Password, @Role, @FullName, @Email);
            SELECT last_insert_rowid();", entity);
    }

    public async Task<bool> UpdateAsync(User entity)
    {
        using var connection = GetConnection();
        var rows = await connection.ExecuteAsync(@"
            UPDATE Users SET Username = @Username, Password = @Password, Role = @Role,
            FullName = @FullName, Email = @Email WHERE Id = @Id", entity);
        return rows > 0;
    }

    public async Task<bool> DeleteAsync(int id)
    {
        using var connection = GetConnection();
        var rows = await connection.ExecuteAsync("DELETE FROM Users WHERE Id = @Id", new { Id = id });
        return rows > 0;
    }
}
