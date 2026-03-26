using Dapper;
using SrushtiAPI.Data;
using SrushtiAPI.Models;
using SrushtiAPI.Repositories.Interfaces;

namespace SrushtiAPI.Repositories;

public class EmployeeRepository : IEmployeeRepository
{
    private readonly DapperContext _context;

    public EmployeeRepository(DapperContext context)
    {
        _context = context;
    }

    public async Task<IEnumerable<Employee>> GetAllAsync()
    {
        const string query = "SELECT * FROM Employees";
        using var connection = _context.CreateConnection();
        return await connection.QueryAsync<Employee>(query);
    }

    public async Task<Employee?> GetByIdAsync(int id)
    {
        const string query = "SELECT * FROM Employees WHERE Id = @Id";
        using var connection = _context.CreateConnection();
        return await connection.QuerySingleOrDefaultAsync<Employee>(query, new { Id = id });
    }

    public async Task<Employee> CreateAsync(Employee employee)
    {
        const string query = @"
            INSERT INTO Employees (FirstName, LastName, Email, Phone, Department, Designation, Salary, DateOfJoining)
            VALUES (@FirstName, @LastName, @Email, @Phone, @Department, @Designation, @Salary, @DateOfJoining);
            SELECT CAST(SCOPE_IDENTITY() AS INT)";

        using var connection = _context.CreateConnection();
        var id = await connection.QuerySingleAsync<int>(query, new
        {
            employee.FirstName,
            employee.LastName,
            employee.Email,
            employee.Phone,
            employee.Department,
            employee.Designation,
            employee.Salary,
            employee.DateOfJoining
        });

        employee.Id = id;
        return employee;
    }

    public async Task<bool> UpdateAsync(Employee employee)
    {
        const string query = @"
            UPDATE Employees 
            SET FirstName = @FirstName, 
                LastName = @LastName, 
                Email = @Email, 
                Phone = @Phone, 
                Department = @Department, 
                Designation = @Designation, 
                Salary = @Salary, 
                DateOfJoining = @DateOfJoining
            WHERE Id = @Id";

        using var connection = _context.CreateConnection();
        var affected = await connection.ExecuteAsync(query, employee);
        return affected > 0;
    }

    public async Task<bool> DeleteAsync(int id)
    {
        const string query = "DELETE FROM Employees WHERE Id = @Id";
        using var connection = _context.CreateConnection();
        var affected = await connection.ExecuteAsync(query, new { Id = id });
        return affected > 0;
    }
}
