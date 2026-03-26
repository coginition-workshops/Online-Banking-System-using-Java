using Dapper;
using Microsoft.Data.Sqlite;
using SrushtiAPI.DTOs;
using SrushtiAPI.Models;
using SrushtiAPI.Repositories.Interfaces;

namespace SrushtiAPI.Repositories;

public class PayrollRepository : IPayrollRepository
{
    private readonly string _connectionString;

    public PayrollRepository(string connectionString)
    {
        _connectionString = connectionString;
    }

    private SqliteConnection GetConnection() => new(_connectionString);

    public async Task<IEnumerable<Payroll>> GetAllAsync()
    {
        using var connection = GetConnection();
        return await connection.QueryAsync<Payroll>("SELECT * FROM Payrolls ORDER BY Id DESC");
    }

    public async Task<Payroll?> GetByIdAsync(int id)
    {
        using var connection = GetConnection();
        return await connection.QueryFirstOrDefaultAsync<Payroll>("SELECT * FROM Payrolls WHERE Id = @Id", new { Id = id });
    }

    public async Task<int> AddAsync(Payroll entity)
    {
        entity.GrossSalary = entity.BasicSalary + entity.Hra + entity.Da + entity.OtherAllowances;
        entity.TotalDeductions = entity.Pf + entity.Tax + entity.OtherDeductions;
        entity.NetSalary = entity.GrossSalary - entity.TotalDeductions;

        using var connection = GetConnection();
        return await connection.ExecuteScalarAsync<int>(@"
            INSERT INTO Payrolls (EmployeeName, EmployeeId, Department, Month, Year, BasicSalary, Hra, Da, OtherAllowances, GrossSalary, Pf, Tax, OtherDeductions, TotalDeductions, NetSalary, PaymentDate, PaymentMethod, Status, Remarks)
            VALUES (@EmployeeName, @EmployeeId, @Department, @Month, @Year, @BasicSalary, @Hra, @Da, @OtherAllowances, @GrossSalary, @Pf, @Tax, @OtherDeductions, @TotalDeductions, @NetSalary, @PaymentDate, @PaymentMethod, @Status, @Remarks);
            SELECT last_insert_rowid();", entity);
    }

    public async Task<bool> UpdateAsync(Payroll entity)
    {
        entity.GrossSalary = entity.BasicSalary + entity.Hra + entity.Da + entity.OtherAllowances;
        entity.TotalDeductions = entity.Pf + entity.Tax + entity.OtherDeductions;
        entity.NetSalary = entity.GrossSalary - entity.TotalDeductions;

        using var connection = GetConnection();
        var rows = await connection.ExecuteAsync(@"
            UPDATE Payrolls SET EmployeeName = @EmployeeName, EmployeeId = @EmployeeId, Department = @Department,
            Month = @Month, Year = @Year, BasicSalary = @BasicSalary, Hra = @Hra, Da = @Da,
            OtherAllowances = @OtherAllowances, GrossSalary = @GrossSalary, Pf = @Pf, Tax = @Tax,
            OtherDeductions = @OtherDeductions, TotalDeductions = @TotalDeductions, NetSalary = @NetSalary,
            PaymentDate = @PaymentDate, PaymentMethod = @PaymentMethod, Status = @Status, Remarks = @Remarks
            WHERE Id = @Id", entity);
        return rows > 0;
    }

    public async Task<bool> DeleteAsync(int id)
    {
        using var connection = GetConnection();
        var rows = await connection.ExecuteAsync("DELETE FROM Payrolls WHERE Id = @Id", new { Id = id });
        return rows > 0;
    }

    public async Task<PayrollReportDto> GetReportAsync()
    {
        using var connection = GetConnection();
        var payrolls = (await connection.QueryAsync<Payroll>("SELECT * FROM Payrolls")).ToList();

        return new PayrollReportDto
        {
            TotalPayrolls = payrolls.Count,
            TotalGrossSalary = payrolls.Sum(p => p.GrossSalary),
            TotalDeductions = payrolls.Sum(p => p.TotalDeductions),
            TotalNetSalary = payrolls.Sum(p => p.NetSalary),
            DepartmentBreakdown = payrolls.GroupBy(p => p.Department).Select(g => new DepartmentBreakdown
            {
                Department = g.Key,
                Count = g.Count(),
                Total = g.Sum(p => p.NetSalary)
            }).ToList(),
            MonthlyBreakdown = payrolls.GroupBy(p => p.Month).Select(g => new MonthlyBreakdown
            {
                Month = g.Key,
                Count = g.Count(),
                Total = g.Sum(p => p.NetSalary)
            }).ToList(),
            PaymentMethodBreakdown = payrolls.GroupBy(p => p.PaymentMethod).Select(g => new MethodBreakdown
            {
                Method = g.Key,
                Count = g.Count(),
                Total = g.Sum(p => p.NetSalary)
            }).ToList()
        };
    }
}
