using Dapper;
using IkkulathFashions.API.Helpers;
using IkkulathFashions.API.Models;
using IkkulathFashions.API.Repositories.Interfaces;

namespace IkkulathFashions.API.Repositories.Implementations;

public class SaleRepository : ISaleRepository
{
    private readonly IDbContext _dbContext;

    public SaleRepository(IDbContext dbContext)
    {
        _dbContext = dbContext;
    }

    public async Task<IEnumerable<Sale>> GetAllAsync()
    {
        using var connection = _dbContext.CreateConnection();
        return await connection.QueryAsync<Sale>(
            @"SELECT s.*, c.Name as CustomerName FROM Sales s
              LEFT JOIN Customers c ON s.CustomerId = c.Id
              ORDER BY s.SaleDate DESC");
    }

    public async Task<Sale?> GetByIdAsync(int id)
    {
        using var connection = _dbContext.CreateConnection();
        var sale = await connection.QueryFirstOrDefaultAsync<Sale>(
            @"SELECT s.*, c.Name as CustomerName FROM Sales s
              LEFT JOIN Customers c ON s.CustomerId = c.Id
              WHERE s.Id = @Id", new { Id = id });

        if (sale != null)
        {
            sale.Items = (await GetItemsBySaleIdAsync(id)).ToList();
        }
        return sale;
    }

    public async Task<int> CreateAsync(Sale sale)
    {
        using var connection = _dbContext.CreateConnection();
        connection.Open();
        using var transaction = connection.BeginTransaction();

        try
        {
            var saleId = await connection.ExecuteScalarAsync<int>(
                @"INSERT INTO Sales (InvoiceNumber, CustomerId, SaleDate, SubTotal, TaxAmount, DiscountAmount, TotalAmount, Notes, CreatedBy)
                  VALUES (@InvoiceNumber, @CustomerId, @SaleDate, @SubTotal, @TaxAmount, @DiscountAmount, @TotalAmount, @Notes, @CreatedBy);
                  SELECT last_insert_rowid();", sale, transaction);

            foreach (var item in sale.Items)
            {
                item.SaleId = saleId;
                await connection.ExecuteAsync(
                    @"INSERT INTO SaleItems (SaleId, ProductId, Quantity, UnitPrice, Discount, Total)
                      VALUES (@SaleId, @ProductId, @Quantity, @UnitPrice, @Discount, @Total)", item, transaction);
            }

            transaction.Commit();
            return saleId;
        }
        catch
        {
            transaction.Rollback();
            throw;
        }
    }

    public async Task<IEnumerable<SaleItem>> GetItemsBySaleIdAsync(int saleId)
    {
        using var connection = _dbContext.CreateConnection();
        return await connection.QueryAsync<SaleItem>(
            @"SELECT si.*, p.Name as ProductName FROM SaleItems si
              LEFT JOIN Products p ON si.ProductId = p.Id
              WHERE si.SaleId = @SaleId", new { SaleId = saleId });
    }
}
