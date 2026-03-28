using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using IkkulathFashions.API.Helpers;
using IkkulathFashions.API.Models;
using IkkulathFashions.API.Repositories.Interfaces;

namespace IkkulathFashions.API.Controllers;

[ApiController]
[Route("api/[controller]")]
[Authorize]
public class SuppliersController : ControllerBase
{
    private readonly ISupplierRepository _supplierRepository;

    public SuppliersController(ISupplierRepository supplierRepository)
    {
        _supplierRepository = supplierRepository;
    }

    [HttpGet]
    public async Task<ActionResult<ApiResponse<IEnumerable<Supplier>>>> GetAll()
    {
        var data = await _supplierRepository.GetAllAsync();
        return Ok(ApiResponse<IEnumerable<Supplier>>.Ok(data));
    }

    [HttpGet("{id}")]
    public async Task<ActionResult<ApiResponse<Supplier>>> GetById(int id)
    {
        var data = await _supplierRepository.GetByIdAsync(id);
        if (data == null) return NotFound(ApiResponse<Supplier>.Fail("Supplier not found"));
        return Ok(ApiResponse<Supplier>.Ok(data));
    }

    [HttpPost]
    public async Task<ActionResult<ApiResponse<int>>> Create([FromBody] Supplier supplier)
    {
        var id = await _supplierRepository.CreateAsync(supplier);
        return Ok(ApiResponse<int>.Ok(id, "Supplier created"));
    }

    [HttpPut("{id}")]
    public async Task<ActionResult<ApiResponse<bool>>> Update(int id, [FromBody] Supplier supplier)
    {
        supplier.Id = id;
        var result = await _supplierRepository.UpdateAsync(supplier);
        if (!result) return NotFound(ApiResponse<bool>.Fail("Supplier not found"));
        return Ok(ApiResponse<bool>.Ok(true, "Supplier updated"));
    }
}
