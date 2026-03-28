using IkkulathFashions.API.DTOs;
using IkkulathFashions.API.Models;
using IkkulathFashions.API.Repositories.Interfaces;
using IkkulathFashions.API.Services.Interfaces;

namespace IkkulathFashions.API.Services.Implementations;

public class SalaryService : ISalaryService
{
    private readonly ISalaryRepository _salaryRepository;
    private readonly IEmployeeRepository _employeeRepository;

    public SalaryService(ISalaryRepository salaryRepository, IEmployeeRepository employeeRepository)
    {
        _salaryRepository = salaryRepository;
        _employeeRepository = employeeRepository;
    }

    public async Task<IEnumerable<Salary>> GetAllAsync() => await _salaryRepository.GetAllAsync();

    public async Task<IEnumerable<Salary>> GetByEmployeeIdAsync(int employeeId) =>
        await _salaryRepository.GetByEmployeeIdAsync(employeeId);

    public async Task<Salary?> GetByIdAsync(int id) => await _salaryRepository.GetByIdAsync(id);

    public async Task<Salary> CreateAsync(CreateSalaryRequest request)
    {
        var employee = await _employeeRepository.GetByIdAsync(request.EmployeeId)
            ?? throw new Exception("Employee not found");

        var netSalary = employee.BasicSalary + request.Allowances - request.Deductions;

        var salary = new Salary
        {
            EmployeeId = request.EmployeeId,
            Month = request.Month,
            Year = request.Year,
            BasicSalary = employee.BasicSalary,
            Allowances = request.Allowances,
            Deductions = request.Deductions,
            NetSalary = netSalary,
            Status = "Pending",
            Notes = request.Notes
        };

        var id = await _salaryRepository.CreateAsync(salary);
        return (await _salaryRepository.GetByIdAsync(id))!;
    }

    public async Task<bool> ProcessSalaryAsync(int salaryId) =>
        await _salaryRepository.MarkAsPaidAsync(salaryId);

    public async Task<IEnumerable<Salary>> GetPendingAsync() =>
        await _salaryRepository.GetPendingAsync();
}
