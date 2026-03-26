namespace SrushtiAPI.DTOs;

public class SalesReportDto
{
    public int TotalSales { get; set; }
    public decimal TotalRevenue { get; set; }
    public decimal AverageOrderValue { get; set; }
    public List<CategoryBreakdown> CategoryBreakdown { get; set; } = new();
    public List<MethodBreakdown> PaymentMethodBreakdown { get; set; } = new();
}

public class PurchaseReportDto
{
    public int TotalPurchases { get; set; }
    public decimal TotalExpenditure { get; set; }
    public decimal AverageOrderValue { get; set; }
    public List<CategoryBreakdown> CategoryBreakdown { get; set; } = new();
    public List<MethodBreakdown> PaymentMethodBreakdown { get; set; } = new();
}

public class SalesReturnReportDto
{
    public int TotalReturns { get; set; }
    public decimal TotalRefunds { get; set; }
    public decimal AverageRefundValue { get; set; }
    public List<CategoryBreakdown> CategoryBreakdown { get; set; } = new();
    public List<MethodBreakdown> RefundMethodBreakdown { get; set; } = new();
}

public class PurchaseReturnReportDto
{
    public int TotalReturns { get; set; }
    public decimal TotalRefunds { get; set; }
    public decimal AverageRefundValue { get; set; }
    public List<CategoryBreakdown> CategoryBreakdown { get; set; } = new();
    public List<MethodBreakdown> RefundMethodBreakdown { get; set; } = new();
}

public class StockReportDto
{
    public int TotalItems { get; set; }
    public decimal TotalValue { get; set; }
    public int TotalQuantity { get; set; }
    public decimal AverageValue { get; set; }
    public List<CategoryBreakdown> CategoryBreakdown { get; set; } = new();
    public List<LocationBreakdown> LocationBreakdown { get; set; } = new();
    public List<StatusBreakdown> StatusBreakdown { get; set; } = new();
}

public class EmployeeReportDto
{
    public int TotalEmployees { get; set; }
    public decimal TotalSalary { get; set; }
    public int ActiveCount { get; set; }
    public List<DepartmentBreakdown> DepartmentBreakdown { get; set; } = new();
    public List<StatusBreakdown> StatusBreakdown { get; set; } = new();
}

public class PayrollReportDto
{
    public int TotalPayrolls { get; set; }
    public decimal TotalGrossSalary { get; set; }
    public decimal TotalDeductions { get; set; }
    public decimal TotalNetSalary { get; set; }
    public List<DepartmentBreakdown> DepartmentBreakdown { get; set; } = new();
    public List<MonthlyBreakdown> MonthlyBreakdown { get; set; } = new();
    public List<MethodBreakdown> PaymentMethodBreakdown { get; set; } = new();
}

public class CategoryBreakdown
{
    public string Category { get; set; } = string.Empty;
    public int Count { get; set; }
    public decimal Total { get; set; }
}

public class MethodBreakdown
{
    public string Method { get; set; } = string.Empty;
    public int Count { get; set; }
    public decimal Total { get; set; }
}

public class LocationBreakdown
{
    public string Location { get; set; } = string.Empty;
    public int Count { get; set; }
    public decimal Total { get; set; }
}

public class StatusBreakdown
{
    public string Status { get; set; } = string.Empty;
    public int Count { get; set; }
    public decimal Total { get; set; }
}

public class DepartmentBreakdown
{
    public string Department { get; set; } = string.Empty;
    public int Count { get; set; }
    public decimal Total { get; set; }
}

public class MonthlyBreakdown
{
    public string Month { get; set; } = string.Empty;
    public int Count { get; set; }
    public decimal Total { get; set; }
}

public class DashboardDto
{
    public int TotalEmployees { get; set; }
    public decimal TotalSalaryExpense { get; set; }
    public int TotalPayrolls { get; set; }
    public decimal TotalNetSalary { get; set; }
    public int TotalSales { get; set; }
    public decimal TotalRevenue { get; set; }
    public int TotalPurchases { get; set; }
    public decimal TotalExpenditure { get; set; }
    public int TotalSalesReturns { get; set; }
    public decimal TotalSalesRefunds { get; set; }
    public int TotalPurchaseReturns { get; set; }
    public decimal TotalPurchaseRefunds { get; set; }
    public int TotalStockItems { get; set; }
    public decimal TotalStockValue { get; set; }
}
