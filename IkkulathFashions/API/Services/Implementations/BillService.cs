using IkkulathFashions.API.DTOs;
using IkkulathFashions.API.Models;
using IkkulathFashions.API.Repositories.Interfaces;
using IkkulathFashions.API.Services.Interfaces;

namespace IkkulathFashions.API.Services.Implementations;

public class BillService : IBillService
{
    private readonly IBillRepository _billRepository;
    private readonly ISaleRepository _saleRepository;

    public BillService(IBillRepository billRepository, ISaleRepository saleRepository)
    {
        _billRepository = billRepository;
        _saleRepository = saleRepository;
    }

    public async Task<IEnumerable<Bill>> GetAllAsync() => await _billRepository.GetAllAsync();

    public async Task<Bill?> GetByIdAsync(int id) => await _billRepository.GetByIdAsync(id);

    public async Task<Bill> CreateFromSaleAsync(CreateBillRequest request)
    {
        var sale = await _saleRepository.GetByIdAsync(request.SaleId)
            ?? throw new Exception("Sale not found");

        var billNumber = $"BILL-{DateTime.UtcNow:yyyyMMdd}-{DateTime.UtcNow.Ticks % 10000:D4}";

        var subTotal = sale.SubTotal;
        var taxAmount = subTotal * (request.TaxPercent / 100);
        var totalAmount = subTotal + taxAmount - request.DiscountAmount;

        var bill = new Bill
        {
            BillNumber = billNumber,
            SaleId = sale.Id,
            CustomerId = sale.CustomerId,
            BillDate = DateTime.UtcNow,
            SubTotal = subTotal,
            TaxPercent = request.TaxPercent,
            TaxAmount = taxAmount,
            DiscountAmount = request.DiscountAmount,
            TotalAmount = totalAmount,
            PaymentMethod = request.PaymentMethod,
            Notes = request.Notes
        };

        foreach (var saleItem in sale.Items)
        {
            bill.Items.Add(new BillItem
            {
                ProductId = saleItem.ProductId,
                Quantity = saleItem.Quantity,
                UnitPrice = saleItem.UnitPrice,
                Discount = saleItem.Discount,
                Total = saleItem.Total
            });
        }

        var billId = await _billRepository.CreateAsync(bill);
        return (await _billRepository.GetByIdAsync(billId))!;
    }
}
