using Microsoft.AspNetCore.Mvc;
using SrushtiAPI.Models;
using SrushtiAPI.Repositories.Interfaces;

namespace SrushtiAPI.Controllers;

[ApiController]
[Route("api/[controller]")]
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
        if (purchase is null)
            return NotFound(new { Message = $"Purchase with Id {id} not found." });

        return Ok(purchase);
    }

    [HttpPost]
    public async Task<IActionResult> Create([FromBody] Purchase purchase)
    {
        var created = await _purchaseRepository.CreateAsync(purchase);
        return CreatedAtAction(nameof(GetById), new { id = created.Id }, created);
    }

    [HttpPut("{id}")]
    public async Task<IActionResult> Update(int id, [FromBody] Purchase purchase)
    {
        var existing = await _purchaseRepository.GetByIdAsync(id);
        if (existing is null)
            return NotFound(new { Message = $"Purchase with Id {id} not found." });

        purchase.Id = id;
        var updated = await _purchaseRepository.UpdateAsync(purchase);
        if (!updated)
            return StatusCode(500, new { Message = "Failed to update the purchase record." });

        return NoContent();
    }

    [HttpDelete("{id}")]
    public async Task<IActionResult> Delete(int id)
    {
        var existing = await _purchaseRepository.GetByIdAsync(id);
        if (existing is null)
            return NotFound(new { Message = $"Purchase with Id {id} not found." });

        var deleted = await _purchaseRepository.DeleteAsync(id);
        if (!deleted)
            return StatusCode(500, new { Message = "Failed to delete the purchase record." });

        return NoContent();
    }
}
