using SrushtiAPI.Models;

namespace SrushtiAPI.Repositories.Interfaces;

public interface IPurchaseRepository
{
    Task<IEnumerable<Purchase>> GetAllAsync();
    Task<Purchase?> GetByIdAsync(int id);
    Task<Purchase> CreateAsync(Purchase purchase);
    Task<bool> UpdateAsync(Purchase purchase);
    Task<bool> DeleteAsync(int id);
}
