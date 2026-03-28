using Dapper;
using IkkulathFashions.API.Helpers;
using IkkulathFashions.API.Models;
using IkkulathFashions.API.Repositories.Interfaces;

namespace IkkulathFashions.API.Repositories.Implementations;

public class PurchaseReturnRepository : IPurchaseReturnRepository
{
    private readonly IDbContext _dbContext;

    public PurchaseReturnRepository(IDbContext dbContext)
    {
        _dbContext = dbContext;
    }

    public async Task<IEnumerable<PurchaseReturn>> GetAllAsync()
    {
        using var connection = _dbContext.CreateConnection();
        return await connection.QueryAsync<PurchaseReturn>(
            @"SELECT pr.*, p.PurchaseNumber, s.Name as SupplierName FROM PurchaseReturns pr
              LEFT JOIN Purchases p ON pr.PurchaseId = p.Id
              LEFT JOIN Suppliers s ON pr.SupplierId = s.Id
              ORDER BY pr.ReturnDate DESC");
    }

    public async Task<PurchaseReturn?> GetByIdAsync(int id)
    {
        using var connection = _dbContext.CreateConnection();
        var ret = await connection.QueryFirstOrDefaultAsync<PurchaseReturn>(
            @"SELECT pr.*, p.PurchaseNumber, s.Name as SupplierName FROM PurchaseReturns pr
              LEFT JOIN Purchases p ON pr.PurchaseId = p.Id
              LEFT JOIN Suppliers s ON pr.SupplierId = s.Id
              WHERE pr.Id = @Id", new { Id = id });

        if (ret != null)
        {
            ret.Items = (await connection.QueryAsync<PurchaseReturnItem>(
                @"SELECT pri.*, p.Name as ProductName FROM PurchaseReturnItems pri
                  LEFT JOIN Products p ON pri.ProductId = p.Id
                  WHERE pri.PurchaseReturnId = @Id", new { Id = id })).ToList();
        }
        return ret;
    }

    public async Task<int> CreateAsync(PurchaseReturn purchaseReturn)
    {
        using var connection = _dbContext.CreateConnection();
        connection.Open();
        using var transaction = connection.BeginTransaction();

        try
        {
            var returnId = await connection.ExecuteScalarAsync<int>(
                @"INSERT INTO PurchaseReturns (ReturnNumber, PurchaseId, SupplierId, ReturnDate, TotalAmount, Reason, CreatedBy)
                  VALUES (@ReturnNumber, @PurchaseId, @SupplierId, @ReturnDate, @TotalAmount, @Reason, @CreatedBy);
                  SELECT last_insert_rowid();", purchaseReturn, transaction);

            foreach (var item in purchaseReturn.Items)
            {
                item.PurchaseReturnId = returnId;
                await connection.ExecuteAsync(
                    @"INSERT INTO PurchaseReturnItems (PurchaseReturnId, ProductId, Quantity, CostPrice, Total)
                      VALUES (@PurchaseReturnId, @ProductId, @Quantity, @CostPrice, @Total)", item, transaction);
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
