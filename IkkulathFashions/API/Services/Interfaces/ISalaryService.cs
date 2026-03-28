using IkkulathFashions.API.DTOs;
using IkkulathFashions.API.Models;

namespace IkkulathFashions.API.Services.Interfaces;

public interface ISalaryService
{
    Task<IEnumerable<Salary>> GetAllAsync();
    Task<IEnumerable<Salary>> GetByEmployeeIdAsync(int employeeId);
    Task<Salary?> GetByIdAsync(int id);
    Task<Salary> CreateAsync(CreateSalaryRequest request);
    Task<bool> ProcessSalaryAsync(int salaryId);
    Task<IEnumerable<Salary>> GetPendingAsync();
}
