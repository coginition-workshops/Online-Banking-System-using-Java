using Dapper;
using IkkulathFashions.API.Helpers;
using IkkulathFashions.API.Models;
using IkkulathFashions.API.Repositories.Interfaces;

namespace IkkulathFashions.API.Repositories.Implementations;

public class BillRepository : IBillRepository
{
    private readonly IDbContext _dbContext;

    public BillRepository(IDbContext dbContext)
    {
        _dbContext = dbContext;
    }

    public async Task<IEnumerable<Bill>> GetAllAsync()
    {
        using var connection = _dbContext.CreateConnection();
        return await connection.QueryAsync<Bill>(
            @"SELECT b.*, s.InvoiceNumber, c.Name as CustomerName FROM Bills b
              LEFT JOIN Sales s ON b.SaleId = s.Id
              LEFT JOIN Customers c ON b.CustomerId = c.Id
              ORDER BY b.BillDate DESC");
    }

    public async Task<Bill?> GetByIdAsync(int id)
    {
        using var connection = _dbContext.CreateConnection();
        var bill = await connection.QueryFirstOrDefaultAsync<Bill>(
            @"SELECT b.*, s.InvoiceNumber, c.Name as CustomerName FROM Bills b
              LEFT JOIN Sales s ON b.SaleId = s.Id
              LEFT JOIN Customers c ON b.CustomerId = c.Id
              WHERE b.Id = @Id", new { Id = id });

        if (bill != null)
        {
            bill.Items = (await GetItemsByBillIdAsync(id)).ToList();
        }
        return bill;
    }

    public async Task<int> CreateAsync(Bill bill)
    {
        using var connection = _dbContext.CreateConnection();
        connection.Open();
        using var transaction = connection.BeginTransaction();

        try
        {
            var billId = await connection.ExecuteScalarAsync<int>(
                @"INSERT INTO Bills (BillNumber, SaleId, CustomerId, BillDate, SubTotal, TaxPercent, TaxAmount, DiscountAmount, TotalAmount, PaymentMethod, Notes)
                  VALUES (@BillNumber, @SaleId, @CustomerId, @BillDate, @SubTotal, @TaxPercent, @TaxAmount, @DiscountAmount, @TotalAmount, @PaymentMethod, @Notes);
                  SELECT last_insert_rowid();", bill, transaction);

            foreach (var item in bill.Items)
            {
                item.BillId = billId;
                await connection.ExecuteAsync(
                    @"INSERT INTO BillItems (BillId, ProductId, Quantity, UnitPrice, Discount, Total)
                      VALUES (@BillId, @ProductId, @Quantity, @UnitPrice, @Discount, @Total)", item, transaction);
            }

            transaction.Commit();
            return billId;
        }
        catch
        {
            transaction.Rollback();
            throw;
        }
    }

    public async Task<IEnumerable<BillItem>> GetItemsByBillIdAsync(int billId)
    {
        using var connection = _dbContext.CreateConnection();
        return await connection.QueryAsync<BillItem>(
            @"SELECT bi.*, p.Name as ProductName FROM BillItems bi
              LEFT JOIN Products p ON bi.ProductId = p.Id
              WHERE bi.BillId = @BillId", new { BillId = billId });
    }
}
