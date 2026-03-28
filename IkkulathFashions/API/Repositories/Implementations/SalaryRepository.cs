using Dapper;
using IkkulathFashions.API.Helpers;
using IkkulathFashions.API.Models;
using IkkulathFashions.API.Repositories.Interfaces;

namespace IkkulathFashions.API.Repositories.Implementations;

public class SalaryRepository : ISalaryRepository
{
    private readonly IDbContext _dbContext;

    public SalaryRepository(IDbContext dbContext)
    {
        _dbContext = dbContext;
    }

    public async Task<IEnumerable<Salary>> GetAllAsync()
    {
        using var connection = _dbContext.CreateConnection();
        return await connection.QueryAsync<Salary>(
            @"SELECT sal.*, e.Name as EmployeeName, e.Designation
              FROM Salaries sal
              LEFT JOIN Employees e ON sal.EmployeeId = e.Id
              ORDER BY sal.Year DESC, sal.Month DESC");
    }

    public async Task<IEnumerable<Salary>> GetByEmployeeIdAsync(int employeeId)
    {
        using var connection = _dbContext.CreateConnection();
        return await connection.QueryAsync<Salary>(
            @"SELECT sal.*, e.Name as EmployeeName, e.Designation
              FROM Salaries sal
              LEFT JOIN Employees e ON sal.EmployeeId = e.Id
              WHERE sal.EmployeeId = @EmployeeId
              ORDER BY sal.Year DESC, sal.Month DESC", new { EmployeeId = employeeId });
    }

    public async Task<Salary?> GetByIdAsync(int id)
    {
        using var connection = _dbContext.CreateConnection();
        return await connection.QueryFirstOrDefaultAsync<Salary>(
            @"SELECT sal.*, e.Name as EmployeeName, e.Designation
              FROM Salaries sal
              LEFT JOIN Employees e ON sal.EmployeeId = e.Id
              WHERE sal.Id = @Id", new { Id = id });
    }

    public async Task<int> CreateAsync(Salary salary)
    {
        using var connection = _dbContext.CreateConnection();
        return await connection.ExecuteScalarAsync<int>(
            @"INSERT INTO Salaries (EmployeeId, Month, Year, BasicSalary, Allowances, Deductions, NetSalary, Status, Notes)
              VALUES (@EmployeeId, @Month, @Year, @BasicSalary, @Allowances, @Deductions, @NetSalary, @Status, @Notes);
              SELECT last_insert_rowid();", salary);
    }

    public async Task<bool> MarkAsPaidAsync(int id)
    {
        using var connection = _dbContext.CreateConnection();
        var affected = await connection.ExecuteAsync(
            "UPDATE Salaries SET Status = 'Paid', PaidDate = datetime('now') WHERE Id = @Id AND Status = 'Pending'",
            new { Id = id });
        return affected > 0;
    }

    public async Task<IEnumerable<Salary>> GetPendingAsync()
    {
        using var connection = _dbContext.CreateConnection();
        return await connection.QueryAsync<Salary>(
            @"SELECT sal.*, e.Name as EmployeeName, e.Designation
              FROM Salaries sal
              LEFT JOIN Employees e ON sal.EmployeeId = e.Id
              WHERE sal.Status = 'Pending'
              ORDER BY sal.Year DESC, sal.Month DESC");
    }
}
