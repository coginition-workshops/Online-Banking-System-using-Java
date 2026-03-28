using IkkulathFashions.API.DTOs;
using IkkulathFashions.API.Models;

namespace IkkulathFashions.API.Services.Interfaces;

public interface IBillService
{
    Task<IEnumerable<Bill>> GetAllAsync();
    Task<Bill?> GetByIdAsync(int id);
    Task<Bill> CreateFromSaleAsync(CreateBillRequest request);
}
