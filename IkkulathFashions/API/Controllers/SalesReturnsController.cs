using System.Security.Claims;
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
public class SalesReturnsController : ControllerBase
{
    private readonly ISalesReturnService _salesReturnService;

    public SalesReturnsController(ISalesReturnService salesReturnService)
    {
        _salesReturnService = salesReturnService;
    }

    [HttpGet]
    public async Task<ActionResult<ApiResponse<IEnumerable<SalesReturn>>>> GetAll()
    {
        var data = await _salesReturnService.GetAllAsync();
        return Ok(ApiResponse<IEnumerable<SalesReturn>>.Ok(data));
    }

    [HttpGet("{id}")]
    public async Task<ActionResult<ApiResponse<SalesReturn>>> GetById(int id)
    {
        var data = await _salesReturnService.GetByIdAsync(id);
        if (data == null) return NotFound(ApiResponse<SalesReturn>.Fail("Sales return not found"));
        return Ok(ApiResponse<SalesReturn>.Ok(data));
    }

    [HttpPost]
    public async Task<ActionResult<ApiResponse<SalesReturn>>> Create([FromBody] CreateSalesReturnRequest request)
    {
        var username = User.FindFirst(ClaimTypes.Name)?.Value ?? "system";
        var result = await _salesReturnService.CreateAsync(request, username);
        return Ok(ApiResponse<SalesReturn>.Ok(result, "Sales return created successfully"));
    }
}
