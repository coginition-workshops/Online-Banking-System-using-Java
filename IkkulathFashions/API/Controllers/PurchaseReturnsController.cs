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
public class PurchaseReturnsController : ControllerBase
{
    private readonly IPurchaseReturnService _purchaseReturnService;

    public PurchaseReturnsController(IPurchaseReturnService purchaseReturnService)
    {
        _purchaseReturnService = purchaseReturnService;
    }

    [HttpGet]
    public async Task<ActionResult<ApiResponse<IEnumerable<PurchaseReturn>>>> GetAll()
    {
        var data = await _purchaseReturnService.GetAllAsync();
        return Ok(ApiResponse<IEnumerable<PurchaseReturn>>.Ok(data));
    }

    [HttpGet("{id}")]
    public async Task<ActionResult<ApiResponse<PurchaseReturn>>> GetById(int id)
    {
        var data = await _purchaseReturnService.GetByIdAsync(id);
        if (data == null) return NotFound(ApiResponse<PurchaseReturn>.Fail("Purchase return not found"));
        return Ok(ApiResponse<PurchaseReturn>.Ok(data));
    }

    [HttpPost]
    public async Task<ActionResult<ApiResponse<PurchaseReturn>>> Create([FromBody] CreatePurchaseReturnRequest request)
    {
        var username = User.FindFirst(ClaimTypes.Name)?.Value ?? "system";
        var result = await _purchaseReturnService.CreateAsync(request, username);
        return Ok(ApiResponse<PurchaseReturn>.Ok(result, "Purchase return created successfully"));
    }
}
