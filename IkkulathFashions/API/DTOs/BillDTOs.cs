namespace IkkulathFashions.API.DTOs;

public class CreateBillRequest
{
    public int SaleId { get; set; }
    public decimal TaxPercent { get; set; }
    public decimal DiscountAmount { get; set; }
    public string PaymentMethod { get; set; } = "Cash";
    public string? Notes { get; set; }
}
