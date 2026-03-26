namespace SrushtiAPI.Models;

public class PurchaseReturn
{
    public int Id { get; set; }
    public string ProductName { get; set; } = string.Empty;
    public string Category { get; set; } = string.Empty;
    public int Quantity { get; set; }
    public decimal UnitPrice { get; set; }
    public decimal TotalAmount { get; set; }
    public string SupplierName { get; set; } = string.Empty;
    public string Reason { get; set; } = string.Empty;
    public string RefundMethod { get; set; } = string.Empty;
    public string ReturnDate { get; set; } = string.Empty;
    public string Remarks { get; set; } = string.Empty;
}
