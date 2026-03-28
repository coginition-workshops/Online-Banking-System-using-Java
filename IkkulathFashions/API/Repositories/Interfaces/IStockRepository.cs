using IkkulathFashions.API.Models;

namespace IkkulathFashions.API.Repositories.Interfaces;

public interface IStockRepository
{
    Task<IEnumerable<Stock>> GetAllAsync();
    Task<Stock?> GetByProductIdAsync(int productId);
    Task<IEnumerable<Stock>> GetLowStockAsync();
    Task<bool> UpdateQuantityAsync(int productId, int quantityChange);
    Task<IEnumerable<StockMovement>> GetMovementsByProductIdAsync(int productId);
    Task<IEnumerable<StockMovement>> GetRecentMovementsAsync(int count = 50);
    Task AddMovementAsync(StockMovement movement);
    Task EnsureStockRecordAsync(int productId);
}
