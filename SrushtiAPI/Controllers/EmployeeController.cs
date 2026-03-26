using Microsoft.AspNetCore.Mvc;
using SrushtiAPI.Models;
using SrushtiAPI.Repositories.Interfaces;

namespace SrushtiAPI.Controllers;

[ApiController]
[Route("api/[controller]")]
public class EmployeeController : ControllerBase
{
    private readonly IEmployeeRepository _employeeRepository;

    public EmployeeController(IEmployeeRepository employeeRepository)
    {
        _employeeRepository = employeeRepository;
    }

    [HttpGet]
    public async Task<IActionResult> GetAll()
    {
        var employees = await _employeeRepository.GetAllAsync();
        return Ok(employees);
    }

    [HttpGet("{id}")]
    public async Task<IActionResult> GetById(int id)
    {
        var employee = await _employeeRepository.GetByIdAsync(id);
        if (employee is null)
            return NotFound(new { Message = $"Employee with Id {id} not found." });

        return Ok(employee);
    }

    [HttpPost]
    public async Task<IActionResult> Create([FromBody] Employee employee)
    {
        var created = await _employeeRepository.CreateAsync(employee);
        return CreatedAtAction(nameof(GetById), new { id = created.Id }, created);
    }

    [HttpPut("{id}")]
    public async Task<IActionResult> Update(int id, [FromBody] Employee employee)
    {
        var existing = await _employeeRepository.GetByIdAsync(id);
        if (existing is null)
            return NotFound(new { Message = $"Employee with Id {id} not found." });

        employee.Id = id;
        var updated = await _employeeRepository.UpdateAsync(employee);
        if (!updated)
            return StatusCode(500, new { Message = "Failed to update the employee record." });

        return NoContent();
    }

    [HttpDelete("{id}")]
    public async Task<IActionResult> Delete(int id)
    {
        var existing = await _employeeRepository.GetByIdAsync(id);
        if (existing is null)
            return NotFound(new { Message = $"Employee with Id {id} not found." });

        var deleted = await _employeeRepository.DeleteAsync(id);
        if (!deleted)
            return StatusCode(500, new { Message = "Failed to delete the employee record." });

        return NoContent();
    }
}
