using SrushtiAPI.DTOs;
using SrushtiAPI.Models;

namespace SrushtiAPI.Repositories.Interfaces;

public interface ISalesReturnRepository : IRepository<SalesReturn>
{
    Task<SalesReturnReportDto> GetReportAsync();
}
