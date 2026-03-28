using IkkulathFashions.API.Models;

namespace IkkulathFashions.API.Repositories.Interfaces;

public interface ISalaryRepository
{
    Task<IEnumerable<Salary>> GetAllAsync();
    Task<IEnumerable<Salary>> GetByEmployeeIdAsync(int employeeId);
    Task<Salary?> GetByIdAsync(int id);
    Task<int> CreateAsync(Salary salary);
    Task<bool> MarkAsPaidAsync(int id);
    Task<IEnumerable<Salary>> GetPendingAsync();
}
