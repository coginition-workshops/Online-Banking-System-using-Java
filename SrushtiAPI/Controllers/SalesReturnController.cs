using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using SrushtiAPI.Models;
using SrushtiAPI.Repositories.Interfaces;

namespace SrushtiAPI.Controllers;

[ApiController]
[Route("api/[controller]")]
[Authorize]
public class SalesReturnController : ControllerBase
{
    private readonly ISalesReturnRepository _salesReturnRepository;

    public SalesReturnController(ISalesReturnRepository salesReturnRepository)
    {
        _salesReturnRepository = salesReturnRepository;
    }

    [HttpGet]
    public async Task<IActionResult> GetAll()
    {
        var returns = await _salesReturnRepository.GetAllAsync();
        return Ok(returns);
    }

    [HttpGet("{id}")]
    public async Task<IActionResult> GetById(int id)
    {
        var salesReturn = await _salesReturnRepository.GetByIdAsync(id);
        if (salesReturn == null) return NotFound(new { message = "Sales return not found" });
        return Ok(salesReturn);
    }

    [HttpPost]
    public async Task<IActionResult> Add([FromBody] SalesReturn salesReturn)
    {
        salesReturn.TotalAmount = salesReturn.Quantity * salesReturn.UnitPrice;
        var id = await _salesReturnRepository.AddAsync(salesReturn);
        return CreatedAtAction(nameof(GetById), new { id }, new { message = "Sales return added successfully", id });
    }

    [HttpPut("{id}")]
    public async Task<IActionResult> Update(int id, [FromBody] SalesReturn salesReturn)
    {
        salesReturn.Id = id;
        salesReturn.TotalAmount = salesReturn.Quantity * salesReturn.UnitPrice;
        var result = await _salesReturnRepository.UpdateAsync(salesReturn);
        if (!result) return NotFound(new { message = "Sales return not found" });
        return Ok(new { message = "Sales return updated successfully" });
    }

    [HttpDelete("{id}")]
    public async Task<IActionResult> Delete(int id)
    {
        var result = await _salesReturnRepository.DeleteAsync(id);
        if (!result) return NotFound(new { message = "Sales return not found" });
        return Ok(new { message = "Sales return deleted successfully" });
    }

    [HttpGet("report")]
    public async Task<IActionResult> GetReport()
    {
        var report = await _salesReturnRepository.GetReportAsync();
        return Ok(report);
    }
}
