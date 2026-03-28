using Dapper;
using IkkulathFashions.API.Helpers;
using IkkulathFashions.API.Models;
using IkkulathFashions.API.Repositories.Interfaces;

namespace IkkulathFashions.API.Repositories.Implementations;

public class SupplierRepository : ISupplierRepository
{
    private readonly IDbContext _dbContext;

    public SupplierRepository(IDbContext dbContext)
    {
        _dbContext = dbContext;
    }

    public async Task<IEnumerable<Supplier>> GetAllAsync()
    {
        using var connection = _dbContext.CreateConnection();
        return await connection.QueryAsync<Supplier>("SELECT * FROM Suppliers ORDER BY Name");
    }

    public async Task<Supplier?> GetByIdAsync(int id)
    {
        using var connection = _dbContext.CreateConnection();
        return await connection.QueryFirstOrDefaultAsync<Supplier>(
            "SELECT * FROM Suppliers WHERE Id = @Id", new { Id = id });
    }

    public async Task<int> CreateAsync(Supplier supplier)
    {
        using var connection = _dbContext.CreateConnection();
        return await connection.ExecuteScalarAsync<int>(
            @"INSERT INTO Suppliers (Name, Phone, Email, Address, ContactPerson)
              VALUES (@Name, @Phone, @Email, @Address, @ContactPerson);
              SELECT last_insert_rowid();", supplier);
    }

    public async Task<bool> UpdateAsync(Supplier supplier)
    {
        using var connection = _dbContext.CreateConnection();
        var affected = await connection.ExecuteAsync(
            @"UPDATE Suppliers SET Name = @Name, Phone = @Phone, Email = @Email,
              Address = @Address, ContactPerson = @ContactPerson WHERE Id = @Id", supplier);
        return affected > 0;
    }
}
