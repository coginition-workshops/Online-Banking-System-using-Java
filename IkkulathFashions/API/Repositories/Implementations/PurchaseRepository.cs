using Dapper;
using IkkulathFashions.API.Helpers;
using IkkulathFashions.API.Models;
using IkkulathFashions.API.Repositories.Interfaces;

namespace IkkulathFashions.API.Repositories.Implementations;

public class PurchaseRepository : IPurchaseRepository
{
    private readonly IDbContext _dbContext;

    public PurchaseRepository(IDbContext dbContext)
    {
        _dbContext = dbContext;
    }

    public async Task<IEnumerable<Purchase>> GetAllAsync()
    {
        using var connection = _dbContext.CreateConnection();
        return await connection.QueryAsync<Purchase>(
            @"SELECT p.*, s.Name as SupplierName FROM Purchases p
              LEFT JOIN Suppliers s ON p.SupplierId = s.Id
              ORDER BY p.PurchaseDate DESC");
    }

    public async Task<Purchase?> GetByIdAsync(int id)
    {
        using var connection = _dbContext.CreateConnection();
        var purchase = await connection.QueryFirstOrDefaultAsync<Purchase>(
            @"SELECT p.*, s.Name as SupplierName FROM Purchases p
              LEFT JOIN Suppliers s ON p.SupplierId = s.Id
              WHERE p.Id = @Id", new { Id = id });

        if (purchase != null)
        {
            purchase.Items = (await GetItemsByPurchaseIdAsync(id)).ToList();
        }
        return purchase;
    }

    public async Task<int> CreateAsync(Purchase purchase)
    {
        using var connection = _dbContext.CreateConnection();
        connection.Open();
        using var transaction = connection.BeginTransaction();

        try
        {
            var purchaseId = await connection.ExecuteScalarAsync<int>(
                @"INSERT INTO Purchases (PurchaseNumber, SupplierId, PurchaseDate, SubTotal, TaxAmount, TotalAmount, Notes, CreatedBy)
                  VALUES (@PurchaseNumber, @SupplierId, @PurchaseDate, @SubTotal, @TaxAmount, @TotalAmount, @Notes, @CreatedBy);
                  SELECT last_insert_rowid();", purchase, transaction);

            foreach (var item in purchase.Items)
            {
                item.PurchaseId = purchaseId;
                await connection.ExecuteAsync(
                    @"INSERT INTO PurchaseItems (PurchaseId, ProductId, Quantity, CostPrice, Total)
                      VALUES (@PurchaseId, @ProductId, @Quantity, @CostPrice, @Total)", item, transaction);
            }

            transaction.Commit();
            return purchaseId;
        }
        catch
        {
            transaction.Rollback();
            throw;
        }
    }

    public async Task<IEnumerable<PurchaseItem>> GetItemsByPurchaseIdAsync(int purchaseId)
    {
        using var connection = _dbContext.CreateConnection();
        return await connection.QueryAsync<PurchaseItem>(
            @"SELECT pi.*, p.Name as ProductName FROM PurchaseItems pi
              LEFT JOIN Products p ON pi.ProductId = p.Id
              WHERE pi.PurchaseId = @PurchaseId", new { PurchaseId = purchaseId });
    }
}
