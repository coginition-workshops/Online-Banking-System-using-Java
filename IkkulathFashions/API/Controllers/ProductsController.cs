using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using IkkulathFashions.API.Helpers;
using IkkulathFashions.API.Models;
using IkkulathFashions.API.Repositories.Interfaces;

namespace IkkulathFashions.API.Controllers;

[ApiController]
[Route("api/[controller]")]
[Authorize]
public class ProductsController : ControllerBase
{
    private readonly IProductRepository _productRepository;

    public ProductsController(IProductRepository productRepository)
    {
        _productRepository = productRepository;
    }

    [HttpGet]
    public async Task<ActionResult<ApiResponse<IEnumerable<Product>>>> GetAll()
    {
        var data = await _productRepository.GetAllAsync();
        return Ok(ApiResponse<IEnumerable<Product>>.Ok(data));
    }

    [HttpGet("{id}")]
    public async Task<ActionResult<ApiResponse<Product>>> GetById(int id)
    {
        var data = await _productRepository.GetByIdAsync(id);
        if (data == null) return NotFound(ApiResponse<Product>.Fail("Product not found"));
        return Ok(ApiResponse<Product>.Ok(data));
    }

    [HttpPost]
    public async Task<ActionResult<ApiResponse<int>>> Create([FromBody] Product product)
    {
        var id = await _productRepository.CreateAsync(product);
        return Ok(ApiResponse<int>.Ok(id, "Product created"));
    }

    [HttpPut("{id}")]
    public async Task<ActionResult<ApiResponse<bool>>> Update(int id, [FromBody] Product product)
    {
        product.Id = id;
        var result = await _productRepository.UpdateAsync(product);
        if (!result) return NotFound(ApiResponse<bool>.Fail("Product not found"));
        return Ok(ApiResponse<bool>.Ok(true, "Product updated"));
    }

    [HttpDelete("{id}")]
    public async Task<ActionResult<ApiResponse<bool>>> Delete(int id)
    {
        var result = await _productRepository.DeleteAsync(id);
        if (!result) return NotFound(ApiResponse<bool>.Fail("Product not found"));
        return Ok(ApiResponse<bool>.Ok(true, "Product deactivated"));
    }
}
