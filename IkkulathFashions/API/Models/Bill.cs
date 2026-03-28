namespace IkkulathFashions.API.Models;

public class Bill
{
    public int Id { get; set; }
    public string BillNumber { get; set; } = string.Empty;
    public int SaleId { get; set; }
    public string? InvoiceNumber { get; set; }
    public int CustomerId { get; set; }
    public string? CustomerName { get; set; }
    public DateTime BillDate { get; set; } = DateTime.UtcNow;
    public decimal SubTotal { get; set; }
    public decimal TaxPercent { get; set; }
    public decimal TaxAmount { get; set; }
    public decimal DiscountAmount { get; set; }
    public decimal TotalAmount { get; set; }
    public string PaymentMethod { get; set; } = "Cash"; // Cash, Card, UPI
    public string? Notes { get; set; }
    public List<BillItem> Items { get; set; } = new();
}

public class BillItem
{
    public int Id { get; set; }
    public int BillId { get; set; }
    public int ProductId { get; set; }
    public string? ProductName { get; set; }
    public int Quantity { get; set; }
    public decimal UnitPrice { get; set; }
    public decimal Discount { get; set; }
    public decimal Total { get; set; }
}
