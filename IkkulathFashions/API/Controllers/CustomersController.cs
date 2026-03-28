using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using IkkulathFashions.API.Helpers;
using IkkulathFashions.API.Models;
using IkkulathFashions.API.Repositories.Interfaces;

namespace IkkulathFashions.API.Controllers;

[ApiController]
[Route("api/[controller]")]
[Authorize]
public class CustomersController : ControllerBase
{
    private readonly ICustomerRepository _customerRepository;

    public CustomersController(ICustomerRepository customerRepository)
    {
        _customerRepository = customerRepository;
    }

    [HttpGet]
    public async Task<ActionResult<ApiResponse<IEnumerable<Customer>>>> GetAll()
    {
        var data = await _customerRepository.GetAllAsync();
        return Ok(ApiResponse<IEnumerable<Customer>>.Ok(data));
    }

    [HttpGet("{id}")]
    public async Task<ActionResult<ApiResponse<Customer>>> GetById(int id)
    {
        var data = await _customerRepository.GetByIdAsync(id);
        if (data == null) return NotFound(ApiResponse<Customer>.Fail("Customer not found"));
        return Ok(ApiResponse<Customer>.Ok(data));
    }

    [HttpPost]
    public async Task<ActionResult<ApiResponse<int>>> Create([FromBody] Customer customer)
    {
        var id = await _customerRepository.CreateAsync(customer);
        return Ok(ApiResponse<int>.Ok(id, "Customer created"));
    }

    [HttpPut("{id}")]
    public async Task<ActionResult<ApiResponse<bool>>> Update(int id, [FromBody] Customer customer)
    {
        customer.Id = id;
        var result = await _customerRepository.UpdateAsync(customer);
        if (!result) return NotFound(ApiResponse<bool>.Fail("Customer not found"));
        return Ok(ApiResponse<bool>.Ok(true, "Customer updated"));
    }
}
