using Dapper;
using IkkulathFashions.API.Helpers;
using IkkulathFashions.API.Models;
using IkkulathFashions.API.Repositories.Interfaces;

namespace IkkulathFashions.API.Repositories.Implementations;

public class EmployeeRepository : IEmployeeRepository
{
    private readonly IDbContext _dbContext;

    public EmployeeRepository(IDbContext dbContext)
    {
        _dbContext = dbContext;
    }

    public async Task<IEnumerable<Employee>> GetAllAsync()
    {
        using var connection = _dbContext.CreateConnection();
        return await connection.QueryAsync<Employee>("SELECT * FROM Employees WHERE IsActive = 1 ORDER BY Name");
    }

    public async Task<Employee?> GetByIdAsync(int id)
    {
        using var connection = _dbContext.CreateConnection();
        return await connection.QueryFirstOrDefaultAsync<Employee>(
            "SELECT * FROM Employees WHERE Id = @Id", new { Id = id });
    }

    public async Task<int> CreateAsync(Employee employee)
    {
        using var connection = _dbContext.CreateConnection();
        return await connection.ExecuteScalarAsync<int>(
            @"INSERT INTO Employees (Name, Phone, Email, Address, Designation, BasicSalary, JoinDate, IsActive)
              VALUES (@Name, @Phone, @Email, @Address, @Designation, @BasicSalary, @JoinDate, @IsActive);
              SELECT last_insert_rowid();", employee);
    }

    public async Task<bool> UpdateAsync(Employee employee)
    {
        using var connection = _dbContext.CreateConnection();
        var affected = await connection.ExecuteAsync(
            @"UPDATE Employees SET Name = @Name, Phone = @Phone, Email = @Email, Address = @Address,
              Designation = @Designation, BasicSalary = @BasicSalary, IsActive = @IsActive WHERE Id = @Id",
            employee);
        return affected > 0;
    }
}
