using SrushtiAPI.DTOs;
using SrushtiAPI.Models;

namespace SrushtiAPI.Repositories.Interfaces;

public interface IStockRepository : IRepository<Stock>
{
    Task<StockReportDto> GetReportAsync();
}
