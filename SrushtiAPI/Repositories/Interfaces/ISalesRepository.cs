using SrushtiAPI.Models;

namespace SrushtiAPI.Repositories.Interfaces;

public interface ISalesRepository
{
    Task<IEnumerable<Sales>> GetAllAsync();
    Task<Sales?> GetByIdAsync(int id);
    Task<Sales> CreateAsync(Sales sales);
    Task<bool> UpdateAsync(Sales sales);
    Task<bool> DeleteAsync(int id);
}
