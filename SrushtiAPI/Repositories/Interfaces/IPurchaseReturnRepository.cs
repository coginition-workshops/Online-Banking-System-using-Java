using SrushtiAPI.DTOs;
using SrushtiAPI.Models;

namespace SrushtiAPI.Repositories.Interfaces;

public interface IPurchaseReturnRepository : IRepository<PurchaseReturn>
{
    Task<PurchaseReturnReportDto> GetReportAsync();
}
