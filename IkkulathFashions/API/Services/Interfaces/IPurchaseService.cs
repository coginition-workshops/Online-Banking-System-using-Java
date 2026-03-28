using IkkulathFashions.API.DTOs;
using IkkulathFashions.API.Models;

namespace IkkulathFashions.API.Services.Interfaces;

public interface IPurchaseService
{
    Task<IEnumerable<Purchase>> GetAllAsync();
    Task<Purchase?> GetByIdAsync(int id);
    Task<Purchase> CreateAsync(CreatePurchaseRequest request, string createdBy);
}

public interface IPurchaseReturnService
{
    Task<IEnumerable<PurchaseReturn>> GetAllAsync();
    Task<PurchaseReturn?> GetByIdAsync(int id);
    Task<PurchaseReturn> CreateAsync(CreatePurchaseReturnRequest request, string createdBy);
}
