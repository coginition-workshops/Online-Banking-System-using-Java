using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using SrushtiAPI.Models;
using SrushtiAPI.Repositories.Interfaces;

namespace SrushtiAPI.Controllers;

[ApiController]
[Route("api/[controller]")]
[Authorize]
public class PurchaseReturnController : ControllerBase
{
    private readonly IPurchaseReturnRepository _purchaseReturnRepository;

    public PurchaseReturnController(IPurchaseReturnRepository purchaseReturnRepository)
    {
        _purchaseReturnRepository = purchaseReturnRepository;
    }

    [HttpGet]
    public async Task<IActionResult> GetAll()
    {
        var returns = await _purchaseReturnRepository.GetAllAsync();
        return Ok(returns);
    }

    [HttpGet("{id}")]
    public async Task<IActionResult> GetById(int id)
    {
        var purchaseReturn = await _purchaseReturnRepository.GetByIdAsync(id);
        if (purchaseReturn == null) return NotFound(new { message = "Purchase return not found" });
        return Ok(purchaseReturn);
    }

    [HttpPost]
    public async Task<IActionResult> Add([FromBody] PurchaseReturn purchaseReturn)
    {
        purchaseReturn.TotalAmount = purchaseReturn.Quantity * purchaseReturn.UnitPrice;
        var id = await _purchaseReturnRepository.AddAsync(purchaseReturn);
        return CreatedAtAction(nameof(GetById), new { id }, new { message = "Purchase return added successfully", id });
    }

    [HttpPut("{id}")]
    public async Task<IActionResult> Update(int id, [FromBody] PurchaseReturn purchaseReturn)
    {
        purchaseReturn.Id = id;
        purchaseReturn.TotalAmount = purchaseReturn.Quantity * purchaseReturn.UnitPrice;
        var result = await _purchaseReturnRepository.UpdateAsync(purchaseReturn);
        if (!result) return NotFound(new { message = "Purchase return not found" });
        return Ok(new { message = "Purchase return updated successfully" });
    }

    [HttpDelete("{id}")]
    public async Task<IActionResult> Delete(int id)
    {
        var result = await _purchaseReturnRepository.DeleteAsync(id);
        if (!result) return NotFound(new { message = "Purchase return not found" });
        return Ok(new { message = "Purchase return deleted successfully" });
    }

    [HttpGet("report")]
    public async Task<IActionResult> GetReport()
    {
        var report = await _purchaseReturnRepository.GetReportAsync();
        return Ok(report);
    }
}
