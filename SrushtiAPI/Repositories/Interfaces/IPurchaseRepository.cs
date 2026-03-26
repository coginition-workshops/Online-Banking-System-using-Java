using SrushtiAPI.DTOs;
using SrushtiAPI.Models;

namespace SrushtiAPI.Repositories.Interfaces;

public interface IPurchaseRepository : IRepository<Purchase>
{
    Task<PurchaseReportDto> GetReportAsync();
}
