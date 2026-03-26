using SrushtiAPI.DTOs;
using SrushtiAPI.Models;

namespace SrushtiAPI.Repositories.Interfaces;

public interface IEmployeeRepository : IRepository<Employee>
{
    Task<EmployeeReportDto> GetReportAsync();
    Task<IEnumerable<string>> GetEmployeeNamesAsync();
    Task<Employee?> GetByEmployeeNameAsync(string name);
}
