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
public class SalesController : ControllerBase
{
    private readonly ISaleService _saleService;

    public SalesController(ISaleService saleService)
    {
        _saleService = saleService;
    }

    [HttpGet]
    public async Task<ActionResult<ApiResponse<IEnumerable<Sale>>>> GetAll()
    {
        var data = await _saleService.GetAllAsync();
        return Ok(ApiResponse<IEnumerable<Sale>>.Ok(data));
    }

    [HttpGet("{id}")]
    public async Task<ActionResult<ApiResponse<Sale>>> GetById(int id)
    {
        var data = await _saleService.GetByIdAsync(id);
        if (data == null) return NotFound(ApiResponse<Sale>.Fail("Sale not found"));
        return Ok(ApiResponse<Sale>.Ok(data));
    }

    [HttpPost]
    public async Task<ActionResult<ApiResponse<Sale>>> Create([FromBody] CreateSaleRequest request)
    {
        var username = User.FindFirst(ClaimTypes.Name)?.Value ?? "system";
        var sale = await _saleService.CreateAsync(request, username);
        return Ok(ApiResponse<Sale>.Ok(sale, "Sale created successfully"));
    }
}
