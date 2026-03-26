using SrushtiAPI.DTOs;
using SrushtiAPI.Models;

namespace SrushtiAPI.Repositories.Interfaces;

public interface ISalesRepository : IRepository<Sales>
{
    Task<SalesReportDto> GetReportAsync();
}
