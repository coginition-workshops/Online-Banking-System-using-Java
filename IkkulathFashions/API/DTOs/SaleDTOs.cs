namespace IkkulathFashions.API.DTOs;

public class CreateSaleRequest
{
    public int CustomerId { get; set; }
    public decimal DiscountAmount { get; set; }
    public decimal TaxAmount { get; set; }
    public string? Notes { get; set; }
    public List<CreateSaleItemRequest> Items { get; set; } = new();
}

public class CreateSaleItemRequest
{
    public int ProductId { get; set; }
    public int Quantity { get; set; }
    public decimal UnitPrice { get; set; }
    public decimal Discount { get; set; }
}

public class CreateSalesReturnRequest
{
    public int SaleId { get; set; }
    public string? Reason { get; set; }
    public List<CreateSalesReturnItemRequest> Items { get; set; } = new();
}

public class CreateSalesReturnItemRequest
{
    public int ProductId { get; set; }
    public int Quantity { get; set; }
    public decimal UnitPrice { get; set; }
}
