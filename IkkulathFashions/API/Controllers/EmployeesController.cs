using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using IkkulathFashions.API.Helpers;
using IkkulathFashions.API.Models;
using IkkulathFashions.API.Repositories.Interfaces;

namespace IkkulathFashions.API.Controllers;

[ApiController]
[Route("api/[controller]")]
[Authorize]
public class EmployeesController : ControllerBase
{
    private readonly IEmployeeRepository _employeeRepository;

    public EmployeesController(IEmployeeRepository employeeRepository)
    {
        _employeeRepository = employeeRepository;
    }

    [HttpGet]
    public async Task<ActionResult<ApiResponse<IEnumerable<Employee>>>> GetAll()
    {
        var data = await _employeeRepository.GetAllAsync();
        return Ok(ApiResponse<IEnumerable<Employee>>.Ok(data));
    }

    [HttpGet("{id}")]
    public async Task<ActionResult<ApiResponse<Employee>>> GetById(int id)
    {
        var data = await _employeeRepository.GetByIdAsync(id);
        if (data == null) return NotFound(ApiResponse<Employee>.Fail("Employee not found"));
        return Ok(ApiResponse<Employee>.Ok(data));
    }

    [HttpPost]
    public async Task<ActionResult<ApiResponse<int>>> Create([FromBody] Employee employee)
    {
        var id = await _employeeRepository.CreateAsync(employee);
        return Ok(ApiResponse<int>.Ok(id, "Employee created"));
    }

    [HttpPut("{id}")]
    public async Task<ActionResult<ApiResponse<bool>>> Update(int id, [FromBody] Employee employee)
    {
        employee.Id = id;
        var result = await _employeeRepository.UpdateAsync(employee);
        if (!result) return NotFound(ApiResponse<bool>.Fail("Employee not found"));
        return Ok(ApiResponse<bool>.Ok(true, "Employee updated"));
    }
}
