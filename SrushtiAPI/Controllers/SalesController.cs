using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using SrushtiAPI.Models;
using SrushtiAPI.Repositories.Interfaces;

namespace SrushtiAPI.Controllers;

[ApiController]
[Route("api/[controller]")]
[Authorize]
public class SalesController : ControllerBase
{
    private readonly ISalesRepository _salesRepository;

    public SalesController(ISalesRepository salesRepository)
    {
        _salesRepository = salesRepository;
    }

    [HttpGet]
    public async Task<IActionResult> GetAll()
    {
        var sales = await _salesRepository.GetAllAsync();
        return Ok(sales);
    }

    [HttpGet("{id}")]
    public async Task<IActionResult> GetById(int id)
    {
        var sale = await _salesRepository.GetByIdAsync(id);
        if (sale == null) return NotFound(new { message = "Sale not found" });
        return Ok(sale);
    }

    [HttpPost]
    public async Task<IActionResult> Add([FromBody] Sales sales)
    {
        sales.TotalAmount = sales.Quantity * sales.UnitPrice;
        var id = await _salesRepository.AddAsync(sales);
        return CreatedAtAction(nameof(GetById), new { id }, new { message = "Sale added successfully", id });
    }

    [HttpPut("{id}")]
    public async Task<IActionResult> Update(int id, [FromBody] Sales sales)
    {
        sales.Id = id;
        sales.TotalAmount = sales.Quantity * sales.UnitPrice;
        var result = await _salesRepository.UpdateAsync(sales);
        if (!result) return NotFound(new { message = "Sale not found" });
        return Ok(new { message = "Sale updated successfully" });
    }

    [HttpDelete("{id}")]
    public async Task<IActionResult> Delete(int id)
    {
        var result = await _salesRepository.DeleteAsync(id);
        if (!result) return NotFound(new { message = "Sale not found" });
        return Ok(new { message = "Sale deleted successfully" });
    }

    [HttpGet("report")]
    public async Task<IActionResult> GetReport()
    {
        var report = await _salesRepository.GetReportAsync();
        return Ok(report);
    }
}
