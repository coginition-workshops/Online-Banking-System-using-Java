namespace IkkulathFashions.API.DTOs;

public class DashboardDTO
{
    public decimal TotalSales { get; set; }
    public decimal TotalPurchases { get; set; }
    public int TotalProducts { get; set; }
    public int LowStockCount { get; set; }
    public int TotalEmployees { get; set; }
    public decimal TotalSalaryPending { get; set; }
    public List<RecentSaleDTO> RecentSales { get; set; } = new();
    public List<RecentPurchaseDTO> RecentPurchases { get; set; } = new();
}

public class RecentSaleDTO
{
    public string InvoiceNumber { get; set; } = string.Empty;
    public string? CustomerName { get; set; }
    public decimal TotalAmount { get; set; }
    public DateTime SaleDate { get; set; }
}

public class RecentPurchaseDTO
{
    public string PurchaseNumber { get; set; } = string.Empty;
    public string? SupplierName { get; set; }
    public decimal TotalAmount { get; set; }
    public DateTime PurchaseDate { get; set; }
}
