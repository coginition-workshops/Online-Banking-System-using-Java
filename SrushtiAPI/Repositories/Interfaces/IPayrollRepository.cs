using SrushtiAPI.DTOs;
using SrushtiAPI.Models;

namespace SrushtiAPI.Repositories.Interfaces;

public interface IPayrollRepository : IRepository<Payroll>
{
    Task<PayrollReportDto> GetReportAsync();
}
