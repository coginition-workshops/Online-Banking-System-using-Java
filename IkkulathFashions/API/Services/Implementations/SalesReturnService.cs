using IkkulathFashions.API.DTOs;
using IkkulathFashions.API.Models;
using IkkulathFashions.API.Repositories.Interfaces;
using IkkulathFashions.API.Services.Interfaces;

namespace IkkulathFashions.API.Services.Implementations;

public class SalesReturnService : ISalesReturnService
{
    private readonly ISalesReturnRepository _salesReturnRepository;
    private readonly ISaleRepository _saleRepository;
    private readonly IStockRepository _stockRepository;

    public SalesReturnService(ISalesReturnRepository salesReturnRepository, ISaleRepository saleRepository, IStockRepository stockRepository)
    {
        _salesReturnRepository = salesReturnRepository;
        _saleRepository = saleRepository;
        _stockRepository = stockRepository;
    }

    public async Task<IEnumerable<SalesReturn>> GetAllAsync() => await _salesReturnRepository.GetAllAsync();

    public async Task<SalesReturn?> GetByIdAsync(int id) => await _salesReturnRepository.GetByIdAsync(id);

    public async Task<SalesReturn> CreateAsync(CreateSalesReturnRequest request, string createdBy)
    {
        var sale = await _saleRepository.GetByIdAsync(request.SaleId)
            ?? throw new Exception("Sale not found");

        var returnNumber = $"SR-{DateTime.UtcNow:yyyyMMdd}-{DateTime.UtcNow.Ticks % 10000:D4}";

        var salesReturn = new SalesReturn
        {
            ReturnNumber = returnNumber,
            SaleId = request.SaleId,
            CustomerId = sale.CustomerId,
            ReturnDate = DateTime.UtcNow,
            Reason = request.Reason,
            CreatedBy = createdBy
        };

        decimal total = 0;
        foreach (var itemReq in request.Items)
        {
            var itemTotal = itemReq.UnitPrice * itemReq.Quantity;
            salesReturn.Items.Add(new SalesReturnItem
            {
                ProductId = itemReq.ProductId,
                Quantity = itemReq.Quantity,
                UnitPrice = itemReq.UnitPrice,
                Total = itemTotal
            });
            total += itemTotal;
        }
        salesReturn.TotalAmount = total;

        var returnId = await _salesReturnRepository.CreateAsync(salesReturn);

        foreach (var item in salesReturn.Items)
        {
            await _stockRepository.UpdateQuantityAsync(item.ProductId, item.Quantity);

            var stock = await _stockRepository.GetByProductIdAsync(item.ProductId);
            await _stockRepository.AddMovementAsync(new StockMovement
            {
                ProductId = item.ProductId,
                MovementType = "SaleReturn",
                ReferenceId = returnId,
                ReferenceNumber = returnNumber,
                QuantityChange = item.Quantity,
                BalanceAfter = stock?.Quantity ?? 0,
                MovementDate = DateTime.UtcNow
            });
        }

        return (await _salesReturnRepository.GetByIdAsync(returnId))!;
    }
}
