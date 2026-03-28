using IkkulathFashions.API.DTOs;
using IkkulathFashions.API.Models;
using IkkulathFashions.API.Repositories.Interfaces;
using IkkulathFashions.API.Services.Interfaces;

namespace IkkulathFashions.API.Services.Implementations;

public class SaleService : ISaleService
{
    private readonly ISaleRepository _saleRepository;
    private readonly IStockRepository _stockRepository;
    private readonly IProductRepository _productRepository;

    public SaleService(ISaleRepository saleRepository, IStockRepository stockRepository, IProductRepository productRepository)
    {
        _saleRepository = saleRepository;
        _stockRepository = stockRepository;
        _productRepository = productRepository;
    }

    public async Task<IEnumerable<Sale>> GetAllAsync() => await _saleRepository.GetAllAsync();

    public async Task<Sale?> GetByIdAsync(int id) => await _saleRepository.GetByIdAsync(id);

    public async Task<Sale> CreateAsync(CreateSaleRequest request, string createdBy)
    {
        var invoiceNumber = $"INV-{DateTime.UtcNow:yyyyMMdd}-{DateTime.UtcNow.Ticks % 10000:D4}";

        var sale = new Sale
        {
            InvoiceNumber = invoiceNumber,
            CustomerId = request.CustomerId,
            SaleDate = DateTime.UtcNow,
            DiscountAmount = request.DiscountAmount,
            TaxAmount = request.TaxAmount,
            Notes = request.Notes,
            CreatedBy = createdBy
        };

        decimal subTotal = 0;
        foreach (var itemReq in request.Items)
        {
            var itemTotal = (itemReq.UnitPrice * itemReq.Quantity) - itemReq.Discount;
            sale.Items.Add(new SaleItem
            {
                ProductId = itemReq.ProductId,
                Quantity = itemReq.Quantity,
                UnitPrice = itemReq.UnitPrice,
                Discount = itemReq.Discount,
                Total = itemTotal
            });
            subTotal += itemTotal;
        }

        sale.SubTotal = subTotal;
        sale.TotalAmount = subTotal + request.TaxAmount - request.DiscountAmount;

        var saleId = await _saleRepository.CreateAsync(sale);

        foreach (var item in sale.Items)
        {
            await _stockRepository.UpdateQuantityAsync(item.ProductId, -item.Quantity);

            var stock = await _stockRepository.GetByProductIdAsync(item.ProductId);
            await _stockRepository.AddMovementAsync(new StockMovement
            {
                ProductId = item.ProductId,
                MovementType = "Sale",
                ReferenceId = saleId,
                ReferenceNumber = invoiceNumber,
                QuantityChange = -item.Quantity,
                BalanceAfter = stock?.Quantity ?? 0,
                MovementDate = DateTime.UtcNow
            });
        }

        return (await _saleRepository.GetByIdAsync(saleId))!;
    }
}
