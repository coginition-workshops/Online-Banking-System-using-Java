using IkkulathFashions.API.Models;

namespace IkkulathFashions.API.Repositories.Interfaces;

public interface ISaleRepository
{
    Task<IEnumerable<Sale>> GetAllAsync();
    Task<Sale?> GetByIdAsync(int id);
    Task<int> CreateAsync(Sale sale);
    Task<IEnumerable<SaleItem>> GetItemsBySaleIdAsync(int saleId);
}
