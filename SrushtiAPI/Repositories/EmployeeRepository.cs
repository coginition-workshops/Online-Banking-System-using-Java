using Dapper;
using Microsoft.Data.Sqlite;
using SrushtiAPI.DTOs;
using SrushtiAPI.Models;
using SrushtiAPI.Repositories.Interfaces;

namespace SrushtiAPI.Repositories;

public class EmployeeRepository : IEmployeeRepository
{
    private readonly string _connectionString;

    public EmployeeRepository(string connectionString)
    {
        _connectionString = connectionString;
    }

    private SqliteConnection GetConnection() => new(_connectionString);

    public async Task<IEnumerable<Employee>> GetAllAsync()
    {
        using var connection = GetConnection();
        return await connection.QueryAsync<Employee>("SELECT * FROM Employees ORDER BY Id DESC");
    }

    public async Task<Employee?> GetByIdAsync(int id)
    {
        using var connection = GetConnection();
        return await connection.QueryFirstOrDefaultAsync<Employee>("SELECT * FROM Employees WHERE Id = @Id", new { Id = id });
    }

    public async Task<int> AddAsync(Employee entity)
    {
        using var connection = GetConnection();
        return await connection.ExecuteScalarAsync<int>(@"
            INSERT INTO Employees (EmployeeName, EmployeeId, Department, Designation, Email, Phone, JoiningDate, Salary, Status, Remarks)
            VALUES (@EmployeeName, @EmployeeId, @Department, @Designation, @Email, @Phone, @JoiningDate, @Salary, @Status, @Remarks);
            SELECT last_insert_rowid();", entity);
    }

    public async Task<bool> UpdateAsync(Employee entity)
    {
        using var connection = GetConnection();
        var rows = await connection.ExecuteAsync(@"
            UPDATE Employees SET EmployeeName = @EmployeeName, EmployeeId = @EmployeeId, Department = @Department,
            Designation = @Designation, Email = @Email, Phone = @Phone, JoiningDate = @JoiningDate,
            Salary = @Salary, Status = @Status, Remarks = @Remarks WHERE Id = @Id", entity);
        return rows > 0;
    }

    public async Task<bool> DeleteAsync(int id)
    {
        using var connection = GetConnection();
        var rows = await connection.ExecuteAsync("DELETE FROM Employees WHERE Id = @Id", new { Id = id });
        return rows > 0;
    }

    public async Task<EmployeeReportDto> GetReportAsync()
    {
        using var connection = GetConnection();
        var employees = (await connection.QueryAsync<Employee>("SELECT * FROM Employees")).ToList();

        return new EmployeeReportDto
        {
            TotalEmployees = employees.Count,
            TotalSalary = employees.Sum(e => e.Salary),
            ActiveCount = employees.Count(e => e.Status == "Active"),
            DepartmentBreakdown = employees.GroupBy(e => e.Department).Select(g => new DepartmentBreakdown
            {
                Department = g.Key,
                Count = g.Count(),
                Total = g.Sum(e => e.Salary)
            }).ToList(),
            StatusBreakdown = employees.GroupBy(e => e.Status).Select(g => new StatusBreakdown
            {
                Status = g.Key,
                Count = g.Count(),
                Total = g.Sum(e => e.Salary)
            }).ToList()
        };
    }

    public async Task<IEnumerable<string>> GetEmployeeNamesAsync()
    {
        using var connection = GetConnection();
        return await connection.QueryAsync<string>("SELECT EmployeeName FROM Employees ORDER BY EmployeeName");
    }

    public async Task<Employee?> GetByEmployeeNameAsync(string name)
    {
        using var connection = GetConnection();
        return await connection.QueryFirstOrDefaultAsync<Employee>(
            "SELECT * FROM Employees WHERE EmployeeName = @Name", new { Name = name });
    }
}
