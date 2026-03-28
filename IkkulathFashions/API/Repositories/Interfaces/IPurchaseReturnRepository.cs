using IkkulathFashions.API.Models;

namespace IkkulathFashions.API.Repositories.Interfaces;

public interface IPurchaseReturnRepository
{
    Task<IEnumerable<PurchaseReturn>> GetAllAsync();
    Task<PurchaseReturn?> GetByIdAsync(int id);
    Task<int> CreateAsync(PurchaseReturn purchaseReturn);
}
