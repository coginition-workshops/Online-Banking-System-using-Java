using Microsoft.AspNetCore.Mvc;
using IkkulathFashions.API.DTOs;
using IkkulathFashions.API.Helpers;
using IkkulathFashions.API.Services.Interfaces;

namespace IkkulathFashions.API.Controllers;

[ApiController]
[Route("api/[controller]")]
public class AuthController : ControllerBase
{
    private readonly IAuthService _authService;

    public AuthController(IAuthService authService)
    {
        _authService = authService;
    }

    [HttpPost("login")]
    public async Task<ActionResult<ApiResponse<LoginResponse>>> Login([FromBody] LoginRequest request)
    {
        var result = await _authService.LoginAsync(request);
        if (result == null)
            return Unauthorized(ApiResponse<LoginResponse>.Fail("Invalid username or password"));

        return Ok(ApiResponse<LoginResponse>.Ok(result, "Login successful"));
    }

    [HttpPost("register")]
    public async Task<ActionResult<ApiResponse<bool>>> Register([FromBody] RegisterRequest request)
    {
        var result = await _authService.RegisterAsync(request);
        if (!result)
            return BadRequest(ApiResponse<bool>.Fail("Username already exists"));

        return Ok(ApiResponse<bool>.Ok(true, "User registered successfully"));
    }
}
