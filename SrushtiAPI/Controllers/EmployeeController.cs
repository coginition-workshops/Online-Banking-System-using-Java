using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using SrushtiAPI.Models;
using SrushtiAPI.Repositories.Interfaces;

namespace SrushtiAPI.Controllers;

[ApiController]
[Route("api/[controller]")]
[Authorize]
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
        if (employee == null) return NotFound(new { message = "Employee not found" });
        return Ok(employee);
    }

    [HttpGet("names")]
    public async Task<IActionResult> GetNames()
    {
        var names = await _employeeRepository.GetEmployeeNamesAsync();
        return Ok(names);
    }

    [HttpGet("by-name/{name}")]
    public async Task<IActionResult> GetByName(string name)
    {
        var employee = await _employeeRepository.GetByEmployeeNameAsync(name);
        if (employee == null) return NotFound(new { message = "Employee not found" });
        return Ok(employee);
    }

    [HttpPost]
    public async Task<IActionResult> Add([FromBody] Employee employee)
    {
        var id = await _employeeRepository.AddAsync(employee);
        return CreatedAtAction(nameof(GetById), new { id }, new { message = "Employee added successfully", id });
    }

    [HttpPut("{id}")]
    public async Task<IActionResult> Update(int id, [FromBody] Employee employee)
    {
        employee.Id = id;
        var result = await _employeeRepository.UpdateAsync(employee);
        if (!result) return NotFound(new { message = "Employee not found" });
        return Ok(new { message = "Employee updated successfully" });
    }

    [HttpDelete("{id}")]
    public async Task<IActionResult> Delete(int id)
    {
        var result = await _employeeRepository.DeleteAsync(id);
        if (!result) return NotFound(new { message = "Employee not found" });
        return Ok(new { message = "Employee deleted successfully" });
    }

    [HttpGet("report")]
    public async Task<IActionResult> GetReport()
    {
        var report = await _employeeRepository.GetReportAsync();
        return Ok(report);
    }
}
