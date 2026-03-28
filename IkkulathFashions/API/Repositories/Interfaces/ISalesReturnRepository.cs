using IkkulathFashions.API.Models;

namespace IkkulathFashions.API.Repositories.Interfaces;

public interface ISalesReturnRepository
{
    Task<IEnumerable<SalesReturn>> GetAllAsync();
    Task<SalesReturn?> GetByIdAsync(int id);
    Task<int> CreateAsync(SalesReturn salesReturn);
}
