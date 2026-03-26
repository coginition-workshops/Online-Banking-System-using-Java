using Microsoft.AspNetCore.Mvc;
using SrushtiAPI.Models;
using SrushtiAPI.Repositories.Interfaces;

namespace SrushtiAPI.Controllers;

[ApiController]
[Route("api/[controller]")]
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
        if (sale is null)
            return NotFound(new { Message = $"Sale with Id {id} not found." });

        return Ok(sale);
    }

    [HttpPost]
    public async Task<IActionResult> Create([FromBody] Sales sales)
    {
        var created = await _salesRepository.CreateAsync(sales);
        return CreatedAtAction(nameof(GetById), new { id = created.Id }, created);
    }

    [HttpPut("{id}")]
    public async Task<IActionResult> Update(int id, [FromBody] Sales sales)
    {
        var existing = await _salesRepository.GetByIdAsync(id);
        if (existing is null)
            return NotFound(new { Message = $"Sale with Id {id} not found." });

        sales.Id = id;
        var updated = await _salesRepository.UpdateAsync(sales);
        if (!updated)
            return StatusCode(500, new { Message = "Failed to update the sale record." });

        return NoContent();
    }

    [HttpDelete("{id}")]
    public async Task<IActionResult> Delete(int id)
    {
        var existing = await _salesRepository.GetByIdAsync(id);
        if (existing is null)
            return NotFound(new { Message = $"Sale with Id {id} not found." });

        var deleted = await _salesRepository.DeleteAsync(id);
        if (!deleted)
            return StatusCode(500, new { Message = "Failed to delete the sale record." });

        return NoContent();
    }
}
