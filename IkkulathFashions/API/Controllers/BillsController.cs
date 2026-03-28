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
public class BillsController : ControllerBase
{
    private readonly IBillService _billService;

    public BillsController(IBillService billService)
    {
        _billService = billService;
    }

    [HttpGet]
    public async Task<ActionResult<ApiResponse<IEnumerable<Bill>>>> GetAll()
    {
        var data = await _billService.GetAllAsync();
        return Ok(ApiResponse<IEnumerable<Bill>>.Ok(data));
    }

    [HttpGet("{id}")]
    public async Task<ActionResult<ApiResponse<Bill>>> GetById(int id)
    {
        var data = await _billService.GetByIdAsync(id);
        if (data == null) return NotFound(ApiResponse<Bill>.Fail("Bill not found"));
        return Ok(ApiResponse<Bill>.Ok(data));
    }

    [HttpPost]
    public async Task<ActionResult<ApiResponse<Bill>>> Create([FromBody] CreateBillRequest request)
    {
        var bill = await _billService.CreateFromSaleAsync(request);
        return Ok(ApiResponse<Bill>.Ok(bill, "Bill generated successfully"));
    }
}
