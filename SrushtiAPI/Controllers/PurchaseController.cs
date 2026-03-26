using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using SrushtiAPI.Models;
using SrushtiAPI.Repositories.Interfaces;

namespace SrushtiAPI.Controllers;

[ApiController]
[Route("api/[controller]")]
[Authorize]
public class PurchaseController : ControllerBase
{
    private readonly IPurchaseRepository _purchaseRepository;

    public PurchaseController(IPurchaseRepository purchaseRepository)
    {
        _purchaseRepository = purchaseRepository;
    }

    [HttpGet]
    public async Task<IActionResult> GetAll()
    {
        var purchases = await _purchaseRepository.GetAllAsync();
        return Ok(purchases);
    }

    [HttpGet("{id}")]
    public async Task<IActionResult> GetById(int id)
    {
        var purchase = await _purchaseRepository.GetByIdAsync(id);
        if (purchase == null) return NotFound(new { message = "Purchase not found" });
        return Ok(purchase);
    }

    [HttpPost]
    public async Task<IActionResult> Add([FromBody] Purchase purchase)
    {
        purchase.TotalAmount = purchase.Quantity * purchase.UnitPrice;
        var id = await _purchaseRepository.AddAsync(purchase);
        return CreatedAtAction(nameof(GetById), new { id }, new { message = "Purchase added successfully", id });
    }

    [HttpPut("{id}")]
    public async Task<IActionResult> Update(int id, [FromBody] Purchase purchase)
    {
        purchase.Id = id;
        purchase.TotalAmount = purchase.Quantity * purchase.UnitPrice;
        var result = await _purchaseRepository.UpdateAsync(purchase);
        if (!result) return NotFound(new { message = "Purchase not found" });
        return Ok(new { message = "Purchase updated successfully" });
    }

    [HttpDelete("{id}")]
    public async Task<IActionResult> Delete(int id)
    {
        var result = await _purchaseRepository.DeleteAsync(id);
        if (!result) return NotFound(new { message = "Purchase not found" });
        return Ok(new { message = "Purchase deleted successfully" });
    }

    [HttpGet("report")]
    public async Task<IActionResult> GetReport()
    {
        var report = await _purchaseRepository.GetReportAsync();
        return Ok(report);
    }
}
