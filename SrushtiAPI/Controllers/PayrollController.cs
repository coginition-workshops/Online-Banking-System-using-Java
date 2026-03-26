using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using SrushtiAPI.Models;
using SrushtiAPI.Repositories.Interfaces;

namespace SrushtiAPI.Controllers;

[ApiController]
[Route("api/[controller]")]
[Authorize]
public class PayrollController : ControllerBase
{
    private readonly IPayrollRepository _payrollRepository;

    public PayrollController(IPayrollRepository payrollRepository)
    {
        _payrollRepository = payrollRepository;
    }

    [HttpGet]
    public async Task<IActionResult> GetAll()
    {
        var payrolls = await _payrollRepository.GetAllAsync();
        return Ok(payrolls);
    }

    [HttpGet("{id}")]
    public async Task<IActionResult> GetById(int id)
    {
        var payroll = await _payrollRepository.GetByIdAsync(id);
        if (payroll == null) return NotFound(new { message = "Payroll not found" });
        return Ok(payroll);
    }

    [HttpPost]
    public async Task<IActionResult> Add([FromBody] Payroll payroll)
    {
        var id = await _payrollRepository.AddAsync(payroll);
        return CreatedAtAction(nameof(GetById), new { id }, new { message = "Payroll added successfully", id });
    }

    [HttpPut("{id}")]
    public async Task<IActionResult> Update(int id, [FromBody] Payroll payroll)
    {
        payroll.Id = id;
        var result = await _payrollRepository.UpdateAsync(payroll);
        if (!result) return NotFound(new { message = "Payroll not found" });
        return Ok(new { message = "Payroll updated successfully" });
    }

    [HttpDelete("{id}")]
    public async Task<IActionResult> Delete(int id)
    {
        var result = await _payrollRepository.DeleteAsync(id);
        if (!result) return NotFound(new { message = "Payroll not found" });
        return Ok(new { message = "Payroll deleted successfully" });
    }

    [HttpGet("report")]
    public async Task<IActionResult> GetReport()
    {
        var report = await _payrollRepository.GetReportAsync();
        return Ok(report);
    }
}
