using IkkulathFashions.API.Models;

namespace IkkulathFashions.API.Repositories.Interfaces;

public interface IEmployeeRepository
{
    Task<IEnumerable<Employee>> GetAllAsync();
    Task<Employee?> GetByIdAsync(int id);
    Task<int> CreateAsync(Employee employee);
    Task<bool> UpdateAsync(Employee employee);
}
