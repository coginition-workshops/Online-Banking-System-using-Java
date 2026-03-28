using IkkulathFashions.API.Models;

namespace IkkulathFashions.API.Repositories.Interfaces;

public interface IBillRepository
{
    Task<IEnumerable<Bill>> GetAllAsync();
    Task<Bill?> GetByIdAsync(int id);
    Task<int> CreateAsync(Bill bill);
    Task<IEnumerable<BillItem>> GetItemsByBillIdAsync(int billId);
}
