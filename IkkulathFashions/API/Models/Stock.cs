namespace IkkulathFashions.API.Models;

public class Stock
{
    public int Id { get; set; }
    public int ProductId { get; set; }
    public string? ProductName { get; set; }
    public string? CategoryName { get; set; }
    public string? SKU { get; set; }
    public int Quantity { get; set; }
    public decimal UnitPrice { get; set; }
    public int ReorderLevel { get; set; }
    public DateTime LastUpdated { get; set; }
}

public class StockMovement
{
    public int Id { get; set; }
    public int ProductId { get; set; }
    public string? ProductName { get; set; }
    public string MovementType { get; set; } = string.Empty; // Sale, SaleReturn, Purchase, PurchaseReturn
    public int ReferenceId { get; set; }
    public string? ReferenceNumber { get; set; }
    public int QuantityChange { get; set; }
    public int BalanceAfter { get; set; }
    public DateTime MovementDate { get; set; }
}
