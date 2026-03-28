namespace IkkulathFashions.API.DTOs;

public class CreatePurchaseRequest
{
    public int SupplierId { get; set; }
    public decimal TaxAmount { get; set; }
    public string? Notes { get; set; }
    public List<CreatePurchaseItemRequest> Items { get; set; } = new();
}

public class CreatePurchaseItemRequest
{
    public int ProductId { get; set; }
    public int Quantity { get; set; }
    public decimal CostPrice { get; set; }
}

public class CreatePurchaseReturnRequest
{
    public int PurchaseId { get; set; }
    public string? Reason { get; set; }
    public List<CreatePurchaseReturnItemRequest> Items { get; set; } = new();
}

public class CreatePurchaseReturnItemRequest
{
    public int ProductId { get; set; }
    public int Quantity { get; set; }
    public decimal CostPrice { get; set; }
}
