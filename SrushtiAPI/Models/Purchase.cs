namespace SrushtiAPI.Models;

public class Purchase
{
    public int Id { get; set; }
    public string ProductName { get; set; } = string.Empty;
    public string Category { get; set; } = string.Empty;
    public int Quantity { get; set; }
    public decimal UnitPrice { get; set; }
    public decimal TotalAmount { get; set; }
    public string SupplierName { get; set; } = string.Empty;
    public string PaymentMethod { get; set; } = string.Empty;
    public string PurchaseDate { get; set; } = string.Empty;
    public string Remarks { get; set; } = string.Empty;
}
