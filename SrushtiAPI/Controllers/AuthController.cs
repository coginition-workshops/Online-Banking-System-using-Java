using Microsoft.AspNetCore.Mvc;
using SrushtiAPI.DTOs;
using SrushtiAPI.Helpers;
using SrushtiAPI.Models;
using SrushtiAPI.Repositories.Interfaces;

namespace SrushtiAPI.Controllers;

[ApiController]
[Route("api/[controller]")]
public class AuthController : ControllerBase
{
    private readonly IUserRepository _userRepository;
    private readonly JwtHelper _jwtHelper;

    public AuthController(IUserRepository userRepository, JwtHelper jwtHelper)
    {
        _userRepository = userRepository;
        _jwtHelper = jwtHelper;
    }

    [HttpPost("login")]
    public async Task<IActionResult> Login([FromBody] LoginDto loginDto)
    {
        var user = await _userRepository.GetByUsernameAsync(loginDto.Username);
        if (user == null || user.Password != loginDto.Password)
            return Unauthorized(new { message = "Invalid username or password" });

        var token = _jwtHelper.GenerateToken(user);
        return Ok(new LoginResponseDto
        {
            Token = token,
            Username = user.Username,
            Role = user.Role,
            FullName = user.FullName
        });
    }

    [HttpGet("users")]
    public async Task<IActionResult> GetUsers()
    {
        var users = await _userRepository.GetAllAsync();
        return Ok(users.Select(u => new { u.Id, u.Username, u.FullName, u.Email, u.Role }));
    }

    [HttpPost("register")]
    public async Task<IActionResult> Register([FromBody] RegisterDto registerDto)
    {
        if (await _userRepository.UsernameExistsAsync(registerDto.Username))
            return BadRequest(new { message = "Username already exists" });

        var user = new User
        {
            Username = registerDto.Username,
            Password = registerDto.Password,
            Role = registerDto.Role,
            FullName = registerDto.FullName,
            Email = registerDto.Email
        };

        var id = await _userRepository.AddAsync(user);
        return CreatedAtAction(nameof(Login), new { id }, new { message = "User registered successfully", id });
    }
}
