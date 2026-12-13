using IncidenciasApi.Application.DTOs;
using IncidenciasApi.Application.Interfaces;
using Microsoft.AspNetCore.Mvc;

namespace IncidenciasApi.Presentation.Controllers;

[ApiController]
[Route("api/auth")]
public class AuthController : ControllerBase
{
    private readonly IUsuarioRepository _usuarios;
    private readonly IJwtTokenService _jwtService;

    public AuthController(IUsuarioRepository usuarios, IJwtTokenService jwtService)
    {
        _usuarios = usuarios;
        _jwtService = jwtService;
    }

    [HttpPost("login")]
    public async Task<IActionResult> Login([FromBody] LoginRequest request, CancellationToken ct)
    {
        if (string.IsNullOrWhiteSpace(request.Email) || string.IsNullOrWhiteSpace(request.Password))
            return BadRequest(new { message = "Debe enviar email y password." });

        var user = await _usuarios.GetByEmailAsync(request.Email, ct);
        if (user is null || !BCrypt.Net.BCrypt.Verify(request.Password, user.PasswordHash))
            return Unauthorized(new { message = "Credenciales inválidas." });

        var (token, expiresAtUtc) = _jwtService.GenerateToken(user);
        return Ok(new LoginResponse(token, expiresAtUtc, user.Email));
    }
}
