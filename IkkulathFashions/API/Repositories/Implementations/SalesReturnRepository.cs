using Dapper;
using IkkulathFashions.API.Helpers;
using IkkulathFashions.API.Models;
using IkkulathFashions.API.Repositories.Interfaces;

namespace IkkulathFashions.API.Repositories.Implementations;

public class SalesReturnRepository : ISalesReturnRepository
{
    private readonly IDbContext _dbContext;

    public SalesReturnRepository(IDbContext dbContext)
    {
        _dbContext = dbContext;
    }

    public async Task<IEnumerable<SalesReturn>> GetAllAsync()
    {
        using var connection = _dbContext.CreateConnection();
        return await connection.QueryAsync<SalesReturn>(
            @"SELECT sr.*, s.InvoiceNumber, c.Name as CustomerName FROM SalesReturns sr
              LEFT JOIN Sales s ON sr.SaleId = s.Id
              LEFT JOIN Customers c ON sr.CustomerId = c.Id
              ORDER BY sr.ReturnDate DESC");
    }

    public async Task<SalesReturn?> GetByIdAsync(int id)
    {
        using var connection = _dbContext.CreateConnection();
        var ret = await connection.QueryFirstOrDefaultAsync<SalesReturn>(
            @"SELECT sr.*, s.InvoiceNumber, c.Name as CustomerName FROM SalesReturns sr
              LEFT JOIN Sales s ON sr.SaleId = s.Id
              LEFT JOIN Customers c ON sr.CustomerId = c.Id
              WHERE sr.Id = @Id", new { Id = id });

        if (ret != null)
        {
            ret.Items = (await connection.QueryAsync<SalesReturnItem>(
                @"SELECT sri.*, p.Name as ProductName FROM SalesReturnItems sri
                  LEFT JOIN Products p ON sri.ProductId = p.Id
                  WHERE sri.SalesReturnId = @Id", new { Id = id })).ToList();
        }
        return ret;
    }

    public async Task<int> CreateAsync(SalesReturn salesReturn)
    {
        using var connection = _dbContext.CreateConnection();
        connection.Open();
        using var transaction = connection.BeginTransaction();

        try
        {
            var returnId = await connection.ExecuteScalarAsync<int>(
                @"INSERT INTO SalesReturns (ReturnNumber, SaleId, CustomerId, ReturnDate, TotalAmount, Reason, CreatedBy)
                  VALUES (@ReturnNumber, @SaleId, @CustomerId, @ReturnDate, @TotalAmount, @Reason, @CreatedBy);
                  SELECT last_insert_rowid();", salesReturn, transaction);

            foreach (var item in salesReturn.Items)
            {
                item.SalesReturnId = returnId;
                await connection.ExecuteAsync(
                    @"INSERT INTO SalesReturnItems (SalesReturnId, ProductId, Quantity, UnitPrice, Total)
                      VALUES (@SalesReturnId, @ProductId, @Quantity, @UnitPrice, @Total)", item, transaction);
            }

            transaction.Commit();
            return returnId;
        }
        catch
        {
            transaction.Rollback();
            throw;
        }
    }
}
