using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using IkkulathFashions.API.Helpers;
using IkkulathFashions.API.Models;
using IkkulathFashions.API.Repositories.Interfaces;

namespace IkkulathFashions.API.Controllers;

[ApiController]
[Route("api/[controller]")]
[Authorize]
public class StockController : ControllerBase
{
    private readonly IStockRepository _stockRepository;

    public StockController(IStockRepository stockRepository)
    {
        _stockRepository = stockRepository;
    }

    [HttpGet]
    public async Task<ActionResult<ApiResponse<IEnumerable<Stock>>>> GetAll()
    {
        var data = await _stockRepository.GetAllAsync();
        return Ok(ApiResponse<IEnumerable<Stock>>.Ok(data));
    }

    [HttpGet("low-stock")]
    public async Task<ActionResult<ApiResponse<IEnumerable<Stock>>>> GetLowStock()
    {
        var data = await _stockRepository.GetLowStockAsync();
        return Ok(ApiResponse<IEnumerable<Stock>>.Ok(data));
    }

    [HttpGet("{productId}")]
    public async Task<ActionResult<ApiResponse<Stock>>> GetByProductId(int productId)
    {
        var data = await _stockRepository.GetByProductIdAsync(productId);
        if (data == null) return NotFound(ApiResponse<Stock>.Fail("Stock record not found"));
        return Ok(ApiResponse<Stock>.Ok(data));
    }

    [HttpGet("movements")]
    public async Task<ActionResult<ApiResponse<IEnumerable<StockMovement>>>> GetRecentMovements()
    {
        var data = await _stockRepository.GetRecentMovementsAsync();
        return Ok(ApiResponse<IEnumerable<StockMovement>>.Ok(data));
    }

    [HttpGet("movements/{productId}")]
    public async Task<ActionResult<ApiResponse<IEnumerable<StockMovement>>>> GetMovementsByProduct(int productId)
    {
        var data = await _stockRepository.GetMovementsByProductIdAsync(productId);
        return Ok(ApiResponse<IEnumerable<StockMovement>>.Ok(data));
    }
}
