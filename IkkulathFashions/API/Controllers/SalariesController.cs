using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using IkkulathFashions.API.DTOs;
using IkkulathFashions.API.Helpers;
using IkkulathFashions.API.Models;
using IkkulathFashions.API.Services.Interfaces;

namespace IkkulathFashions.API.Controllers;

[ApiController]
[Route("api/[controller]")]
[Authorize]
public class SalariesController : ControllerBase
{
    private readonly ISalaryService _salaryService;

    public SalariesController(ISalaryService salaryService)
    {
        _salaryService = salaryService;
    }

    [HttpGet]
    public async Task<ActionResult<ApiResponse<IEnumerable<Salary>>>> GetAll()
    {
        var data = await _salaryService.GetAllAsync();
        return Ok(ApiResponse<IEnumerable<Salary>>.Ok(data));
    }

    [HttpGet("pending")]
    public async Task<ActionResult<ApiResponse<IEnumerable<Salary>>>> GetPending()
    {
        var data = await _salaryService.GetPendingAsync();
        return Ok(ApiResponse<IEnumerable<Salary>>.Ok(data));
    }

    [HttpGet("employee/{employeeId}")]
    public async Task<ActionResult<ApiResponse<IEnumerable<Salary>>>> GetByEmployee(int employeeId)
    {
        var data = await _salaryService.GetByEmployeeIdAsync(employeeId);
        return Ok(ApiResponse<IEnumerable<Salary>>.Ok(data));
    }

    [HttpGet("{id}")]
    public async Task<ActionResult<ApiResponse<Salary>>> GetById(int id)
    {
        var data = await _salaryService.GetByIdAsync(id);
        if (data == null) return NotFound(ApiResponse<Salary>.Fail("Salary record not found"));
        return Ok(ApiResponse<Salary>.Ok(data));
    }

    [HttpPost]
    public async Task<ActionResult<ApiResponse<Salary>>> Create([FromBody] CreateSalaryRequest request)
    {
        var salary = await _salaryService.CreateAsync(request);
        return Ok(ApiResponse<Salary>.Ok(salary, "Salary record created"));
    }

    [HttpPost("{id}/process")]
    public async Task<ActionResult<ApiResponse<bool>>> Process(int id)
    {
        var result = await _salaryService.ProcessSalaryAsync(id);
        if (!result) return BadRequest(ApiResponse<bool>.Fail("Could not process salary. It may already be paid."));
        return Ok(ApiResponse<bool>.Ok(true, "Salary processed successfully"));
    }
}
