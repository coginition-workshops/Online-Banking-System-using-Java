using IkkulathFashions.API.DTOs;
using IkkulathFashions.API.Models;
using IkkulathFashions.API.Repositories.Interfaces;
using IkkulathFashions.API.Services.Interfaces;

namespace IkkulathFashions.API.Services.Implementations;

public class PurchaseService : IPurchaseService
{
    private readonly IPurchaseRepository _purchaseRepository;
    private readonly IStockRepository _stockRepository;

    public PurchaseService(IPurchaseRepository purchaseRepository, IStockRepository stockRepository)
    {
        _purchaseRepository = purchaseRepository;
        _stockRepository = stockRepository;
    }

    public async Task<IEnumerable<Purchase>> GetAllAsync() => await _purchaseRepository.GetAllAsync();

    public async Task<Purchase?> GetByIdAsync(int id) => await _purchaseRepository.GetByIdAsync(id);

    public async Task<Purchase> CreateAsync(CreatePurchaseRequest request, string createdBy)
    {
        var purchaseNumber = $"PO-{DateTime.UtcNow:yyyyMMdd}-{DateTime.UtcNow.Ticks % 10000:D4}";

        var purchase = new Purchase
        {
            PurchaseNumber = purchaseNumber,
            SupplierId = request.SupplierId,
            PurchaseDate = DateTime.UtcNow,
            TaxAmount = request.TaxAmount,
            Notes = request.Notes,
            CreatedBy = createdBy
        };

        decimal subTotal = 0;
        foreach (var itemReq in request.Items)
        {
            var itemTotal = itemReq.CostPrice * itemReq.Quantity;
            purchase.Items.Add(new PurchaseItem
            {
                ProductId = itemReq.ProductId,
                Quantity = itemReq.Quantity,
                CostPrice = itemReq.CostPrice,
                Total = itemTotal
            });
            subTotal += itemTotal;
        }

        purchase.SubTotal = subTotal;
        purchase.TotalAmount = subTotal + request.TaxAmount;

        var purchaseId = await _purchaseRepository.CreateAsync(purchase);

        foreach (var item in purchase.Items)
        {
            await _stockRepository.EnsureStockRecordAsync(item.ProductId);
            await _stockRepository.UpdateQuantityAsync(item.ProductId, item.Quantity);

            var stock = await _stockRepository.GetByProductIdAsync(item.ProductId);
            await _stockRepository.AddMovementAsync(new StockMovement
            {
                ProductId = item.ProductId,
                MovementType = "Purchase",
                ReferenceId = purchaseId,
                ReferenceNumber = purchaseNumber,
                QuantityChange = item.Quantity,
                BalanceAfter = stock?.Quantity ?? 0,
                MovementDate = DateTime.UtcNow
            });
        }

        return (await _purchaseRepository.GetByIdAsync(purchaseId))!;
    }
}
