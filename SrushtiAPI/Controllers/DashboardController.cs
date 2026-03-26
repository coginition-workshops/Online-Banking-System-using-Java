using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using SrushtiAPI.DTOs;
using SrushtiAPI.Repositories.Interfaces;

namespace SrushtiAPI.Controllers;

[ApiController]
[Route("api/[controller]")]
[Authorize]
public class DashboardController : ControllerBase
{
    private readonly IEmployeeRepository _employeeRepository;
    private readonly IPayrollRepository _payrollRepository;
    private readonly ISalesRepository _salesRepository;
    private readonly IPurchaseRepository _purchaseRepository;
    private readonly ISalesReturnRepository _salesReturnRepository;
    private readonly IPurchaseReturnRepository _purchaseReturnRepository;
    private readonly IStockRepository _stockRepository;

    public DashboardController(
        IEmployeeRepository employeeRepository,
        IPayrollRepository payrollRepository,
        ISalesRepository salesRepository,
        IPurchaseRepository purchaseRepository,
        ISalesReturnRepository salesReturnRepository,
        IPurchaseReturnRepository purchaseReturnRepository,
        IStockRepository stockRepository)
    {
        _employeeRepository = employeeRepository;
        _payrollRepository = payrollRepository;
        _salesRepository = salesRepository;
        _purchaseRepository = purchaseRepository;
        _salesReturnRepository = salesReturnRepository;
        _purchaseReturnRepository = purchaseReturnRepository;
        _stockRepository = stockRepository;
    }

    [HttpGet]
    public async Task<IActionResult> GetDashboard()
    {
        var employees = (await _employeeRepository.GetAllAsync()).ToList();
        var payrolls = (await _payrollRepository.GetAllAsync()).ToList();
        var sales = (await _salesRepository.GetAllAsync()).ToList();
        var purchases = (await _purchaseRepository.GetAllAsync()).ToList();
        var salesReturns = (await _salesReturnRepository.GetAllAsync()).ToList();
        var purchaseReturns = (await _purchaseReturnRepository.GetAllAsync()).ToList();
        var stocks = (await _stockRepository.GetAllAsync()).ToList();

        return Ok(new DashboardDto
        {
            TotalEmployees = employees.Count,
            TotalSalaryExpense = employees.Sum(e => e.Salary),
            TotalPayrolls = payrolls.Count,
            TotalNetSalary = payrolls.Sum(p => p.NetSalary),
            TotalSales = sales.Count,
            TotalRevenue = sales.Sum(s => s.TotalAmount),
            TotalPurchases = purchases.Count,
            TotalExpenditure = purchases.Sum(p => p.TotalAmount),
            TotalSalesReturns = salesReturns.Count,
            TotalSalesRefunds = salesReturns.Sum(r => r.TotalAmount),
            TotalPurchaseReturns = purchaseReturns.Count,
            TotalPurchaseRefunds = purchaseReturns.Sum(r => r.TotalAmount),
            TotalStockItems = stocks.Count,
            TotalStockValue = stocks.Sum(s => s.TotalValue)
        });
    }
}
