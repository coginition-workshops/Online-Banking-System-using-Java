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
public class PurchasesController : ControllerBase
{
    private readonly IPurchaseService _purchaseService;

    public PurchasesController(IPurchaseService purchaseService)
    {
        _purchaseService = purchaseService;
    }

    [HttpGet]
    public async Task<ActionResult<ApiResponse<IEnumerable<Purchase>>>> GetAll()
    {
        var data = await _purchaseService.GetAllAsync();
        return Ok(ApiResponse<IEnumerable<Purchase>>.Ok(data));
    }

    [HttpGet("{id}")]
    public async Task<ActionResult<ApiResponse<Purchase>>> GetById(int id)
    {
        var data = await _purchaseService.GetByIdAsync(id);
        if (data == null) return NotFound(ApiResponse<Purchase>.Fail("Purchase not found"));
        return Ok(ApiResponse<Purchase>.Ok(data));
    }

    [HttpPost]
    public async Task<ActionResult<ApiResponse<Purchase>>> Create([FromBody] CreatePurchaseRequest request)
    {
        var username = User.FindFirst(ClaimTypes.Name)?.Value ?? "system";
        var purchase = await _purchaseService.CreateAsync(request, username);
        return Ok(ApiResponse<Purchase>.Ok(purchase, "Purchase created successfully"));
    }
}
