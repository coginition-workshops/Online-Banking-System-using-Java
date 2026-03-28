using IkkulathFashions.API.Models;

namespace IkkulathFashions.API.Repositories.Interfaces;

public interface IPurchaseRepository
{
    Task<IEnumerable<Purchase>> GetAllAsync();
    Task<Purchase?> GetByIdAsync(int id);
    Task<int> CreateAsync(Purchase purchase);
    Task<IEnumerable<PurchaseItem>> GetItemsByPurchaseIdAsync(int purchaseId);
}
