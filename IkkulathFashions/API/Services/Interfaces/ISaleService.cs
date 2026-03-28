using IkkulathFashions.API.DTOs;
using IkkulathFashions.API.Models;

namespace IkkulathFashions.API.Services.Interfaces;

public interface ISaleService
{
    Task<IEnumerable<Sale>> GetAllAsync();
    Task<Sale?> GetByIdAsync(int id);
    Task<Sale> CreateAsync(CreateSaleRequest request, string createdBy);
}

public interface ISalesReturnService
{
    Task<IEnumerable<SalesReturn>> GetAllAsync();
    Task<SalesReturn?> GetByIdAsync(int id);
    Task<SalesReturn> CreateAsync(CreateSalesReturnRequest request, string createdBy);
}
