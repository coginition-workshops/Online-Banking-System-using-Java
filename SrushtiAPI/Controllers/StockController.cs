using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using SrushtiAPI.Models;
using SrushtiAPI.Repositories.Interfaces;

namespace SrushtiAPI.Controllers;

[ApiController]
[Route("api/[controller]")]
[Authorize]
public class StockController : ControllerBase
{
    private readonly IStockRepository _stockRepository;

    public StockController(IStockRepository stockRepository)
    {
        _stockRepository = stockRepository;
    }

    [HttpGet]
    public async Task<IActionResult> GetAll()
    {
        var stocks = await _stockRepository.GetAllAsync();
        return Ok(stocks);
    }

    [HttpGet("{id}")]
    public async Task<IActionResult> GetById(int id)
    {
        var stock = await _stockRepository.GetByIdAsync(id);
        if (stock == null) return NotFound(new { message = "Stock not found" });
        return Ok(stock);
    }

    [HttpPost]
    public async Task<IActionResult> Add([FromBody] Stock stock)
    {
        stock.TotalValue = stock.Quantity * stock.UnitPrice;
        var id = await _stockRepository.AddAsync(stock);
        return CreatedAtAction(nameof(GetById), new { id }, new { message = "Stock added successfully", id });
    }

    [HttpPut("{id}")]
    public async Task<IActionResult> Update(int id, [FromBody] Stock stock)
    {
        stock.Id = id;
        stock.TotalValue = stock.Quantity * stock.UnitPrice;
        var result = await _stockRepository.UpdateAsync(stock);
        if (!result) return NotFound(new { message = "Stock not found" });
        return Ok(new { message = "Stock updated successfully" });
    }

    [HttpDelete("{id}")]
    public async Task<IActionResult> Delete(int id)
    {
        var result = await _stockRepository.DeleteAsync(id);
        if (!result) return NotFound(new { message = "Stock not found" });
        return Ok(new { message = "Stock deleted successfully" });
    }

    [HttpGet("report")]
    public async Task<IActionResult> GetReport()
    {
        var report = await _stockRepository.GetReportAsync();
        return Ok(report);
    }
}
