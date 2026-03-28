using IkkulathFashions.API.DTOs;
using IkkulathFashions.API.Models;
using IkkulathFashions.API.Repositories.Interfaces;
using IkkulathFashions.API.Services.Interfaces;

namespace IkkulathFashions.API.Services.Implementations;

public class PurchaseReturnService : IPurchaseReturnService
{
    private readonly IPurchaseReturnRepository _purchaseReturnRepository;
    private readonly IPurchaseRepository _purchaseRepository;
    private readonly IStockRepository _stockRepository;

    public PurchaseReturnService(IPurchaseReturnRepository purchaseReturnRepository, IPurchaseRepository purchaseRepository, IStockRepository stockRepository)
    {
        _purchaseReturnRepository = purchaseReturnRepository;
        _purchaseRepository = purchaseRepository;
        _stockRepository = stockRepository;
    }

    public async Task<IEnumerable<PurchaseReturn>> GetAllAsync() => await _purchaseReturnRepository.GetAllAsync();

    public async Task<PurchaseReturn?> GetByIdAsync(int id) => await _purchaseReturnRepository.GetByIdAsync(id);

    public async Task<PurchaseReturn> CreateAsync(CreatePurchaseReturnRequest request, string createdBy)
    {
        var purchase = await _purchaseRepository.GetByIdAsync(request.PurchaseId)
            ?? throw new Exception("Purchase not found");

        var returnNumber = $"PR-{DateTime.UtcNow:yyyyMMdd}-{DateTime.UtcNow.Ticks % 10000:D4}";

        var purchaseReturn = new PurchaseReturn
        {
            ReturnNumber = returnNumber,
            PurchaseId = request.PurchaseId,
            SupplierId = purchase.SupplierId,
            ReturnDate = DateTime.UtcNow,
            Reason = request.Reason,
            CreatedBy = createdBy
        };

        decimal total = 0;
        foreach (var itemReq in request.Items)
        {
            var itemTotal = itemReq.CostPrice * itemReq.Quantity;
            purchaseReturn.Items.Add(new PurchaseReturnItem
            {
                ProductId = itemReq.ProductId,
                Quantity = itemReq.Quantity,
                CostPrice = itemReq.CostPrice,
                Total = itemTotal
            });
            total += itemTotal;
        }
        purchaseReturn.TotalAmount = total;

        var returnId = await _purchaseReturnRepository.CreateAsync(purchaseReturn);

        foreach (var item in purchaseReturn.Items)
        {
            await _stockRepository.UpdateQuantityAsync(item.ProductId, -item.Quantity);

            var stock = await _stockRepository.GetByProductIdAsync(item.ProductId);
            await _stockRepository.AddMovementAsync(new StockMovement
            {
                ProductId = item.ProductId,
                MovementType = "PurchaseReturn",
                ReferenceId = returnId,
                ReferenceNumber = returnNumber,
                QuantityChange = -item.Quantity,
                BalanceAfter = stock?.Quantity ?? 0,
                MovementDate = DateTime.UtcNow
            });
        }

        return (await _purchaseReturnRepository.GetByIdAsync(returnId))!;
    }
}
