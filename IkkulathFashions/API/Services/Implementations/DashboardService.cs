using Dapper;
using IkkulathFashions.API.DTOs;
using IkkulathFashions.API.Helpers;
using IkkulathFashions.API.Services.Interfaces;

namespace IkkulathFashions.API.Services.Implementations;

public class DashboardService : IDashboardService
{
    private readonly IDbContext _dbContext;

    public DashboardService(IDbContext dbContext)
    {
        _dbContext = dbContext;
    }

    public async Task<DashboardDTO> GetDashboardAsync()
    {
        using var connection = _dbContext.CreateConnection();

        var dashboard = new DashboardDTO
        {
            TotalSales = await connection.ExecuteScalarAsync<decimal>("SELECT COALESCE(SUM(TotalAmount), 0) FROM Sales"),
            TotalPurchases = await connection.ExecuteScalarAsync<decimal>("SELECT COALESCE(SUM(TotalAmount), 0) FROM Purchases"),
            TotalProducts = await connection.ExecuteScalarAsync<int>("SELECT COUNT(*) FROM Products WHERE IsActive = 1"),
            LowStockCount = await connection.ExecuteScalarAsync<int>(
                @"SELECT COUNT(*) FROM Stock st
                  JOIN Products p ON st.ProductId = p.Id
                  WHERE p.IsActive = 1 AND st.Quantity <= p.ReorderLevel"),
            TotalEmployees = await connection.ExecuteScalarAsync<int>("SELECT COUNT(*) FROM Employees WHERE IsActive = 1"),
            TotalSalaryPending = await connection.ExecuteScalarAsync<decimal>("SELECT COALESCE(SUM(NetSalary), 0) FROM Salaries WHERE Status = 'Pending'"),
        };

        dashboard.RecentSales = (await connection.QueryAsync<RecentSaleDTO>(
            @"SELECT s.InvoiceNumber, c.Name as CustomerName, s.TotalAmount, s.SaleDate
              FROM Sales s LEFT JOIN Customers c ON s.CustomerId = c.Id
              ORDER BY s.SaleDate DESC LIMIT 5")).ToList();

        dashboard.RecentPurchases = (await connection.QueryAsync<RecentPurchaseDTO>(
            @"SELECT p.PurchaseNumber, s.Name as SupplierName, p.TotalAmount, p.PurchaseDate
              FROM Purchases p LEFT JOIN Suppliers s ON p.SupplierId = s.Id
              ORDER BY p.PurchaseDate DESC LIMIT 5")).ToList();

        return dashboard;
    }
}
