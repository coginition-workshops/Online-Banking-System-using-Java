using Dapper;
using IkkulathFashions.API.Helpers;
using IkkulathFashions.API.Models;
using IkkulathFashions.API.Repositories.Interfaces;

namespace IkkulathFashions.API.Repositories.Implementations;

public class CustomerRepository : ICustomerRepository
{
    private readonly IDbContext _dbContext;

    public CustomerRepository(IDbContext dbContext)
    {
        _dbContext = dbContext;
    }

    public async Task<IEnumerable<Customer>> GetAllAsync()
    {
        using var connection = _dbContext.CreateConnection();
        return await connection.QueryAsync<Customer>("SELECT * FROM Customers ORDER BY Name");
    }

    public async Task<Customer?> GetByIdAsync(int id)
    {
        using var connection = _dbContext.CreateConnection();
        return await connection.QueryFirstOrDefaultAsync<Customer>(
            "SELECT * FROM Customers WHERE Id = @Id", new { Id = id });
    }

    public async Task<int> CreateAsync(Customer customer)
    {
        using var connection = _dbContext.CreateConnection();
        return await connection.ExecuteScalarAsync<int>(
            @"INSERT INTO Customers (Name, Phone, Email, Address) VALUES (@Name, @Phone, @Email, @Address);
              SELECT last_insert_rowid();", customer);
    }

    public async Task<bool> UpdateAsync(Customer customer)
    {
        using var connection = _dbContext.CreateConnection();
        var affected = await connection.ExecuteAsync(
            "UPDATE Customers SET Name = @Name, Phone = @Phone, Email = @Email, Address = @Address WHERE Id = @Id",
            customer);
        return affected > 0;
    }
}
