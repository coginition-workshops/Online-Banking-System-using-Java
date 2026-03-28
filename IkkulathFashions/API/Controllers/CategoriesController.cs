using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using IkkulathFashions.API.Helpers;
using IkkulathFashions.API.Models;
using IkkulathFashions.API.Repositories.Interfaces;

namespace IkkulathFashions.API.Controllers;

[ApiController]
[Route("api/[controller]")]
[Authorize]
public class CategoriesController : ControllerBase
{
    private readonly ICategoryRepository _categoryRepository;

    public CategoriesController(ICategoryRepository categoryRepository)
    {
        _categoryRepository = categoryRepository;
    }

    [HttpGet]
    public async Task<ActionResult<ApiResponse<IEnumerable<Category>>>> GetAll()
    {
        var data = await _categoryRepository.GetAllAsync();
        return Ok(ApiResponse<IEnumerable<Category>>.Ok(data));
    }

    [HttpGet("{id}")]
    public async Task<ActionResult<ApiResponse<Category>>> GetById(int id)
    {
        var data = await _categoryRepository.GetByIdAsync(id);
        if (data == null) return NotFound(ApiResponse<Category>.Fail("Category not found"));
        return Ok(ApiResponse<Category>.Ok(data));
    }

    [HttpPost]
    public async Task<ActionResult<ApiResponse<int>>> Create([FromBody] Category category)
    {
        var id = await _categoryRepository.CreateAsync(category);
        return Ok(ApiResponse<int>.Ok(id, "Category created"));
    }

    [HttpPut("{id}")]
    public async Task<ActionResult<ApiResponse<bool>>> Update(int id, [FromBody] Category category)
    {
        category.Id = id;
        var result = await _categoryRepository.UpdateAsync(category);
        if (!result) return NotFound(ApiResponse<bool>.Fail("Category not found"));
        return Ok(ApiResponse<bool>.Ok(true, "Category updated"));
    }

    [HttpDelete("{id}")]
    public async Task<ActionResult<ApiResponse<bool>>> Delete(int id)
    {
        var result = await _categoryRepository.DeleteAsync(id);
        if (!result) return NotFound(ApiResponse<bool>.Fail("Category not found"));
        return Ok(ApiResponse<bool>.Ok(true, "Category deleted"));
    }
}
