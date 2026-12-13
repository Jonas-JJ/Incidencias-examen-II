using System.IdentityModel.Tokens.Jwt;
using System.Security.Claims;
using System.Text;
using IncidenciasApi.Application.Interfaces;
using IncidenciasApi.Domain.Entities;
using Microsoft.Extensions.Configuration;
using Microsoft.IdentityModel.Tokens;

namespace IncidenciasApi.Infrastructure.Security;

public class JwtTokenService : IJwtTokenService
{
    private readonly IConfiguration _config;

    public JwtTokenService(IConfiguration config) => _config = config;

    public (string Token, DateTime ExpiresAtUtc) GenerateToken(UsuarioDemo user)
    {
        var key = _config["Jwt:Key"] ?? throw new InvalidOperationException("Falta Jwt:Key");
        var issuer = _config["Jwt:Issuer"] ?? "IncidenciasApi";
        var audience = _config["Jwt:Audience"] ?? "IncidenciasApp";
        var expiresMinutes = int.TryParse(_config["Jwt:ExpiresMinutes"], out var mins) ? mins : 60;

        var expiresAtUtc = DateTime.UtcNow.AddMinutes(expiresMinutes);
        var securityKey = new SymmetricSecurityKey(Encoding.UTF8.GetBytes(key));
        var credentials = new SigningCredentials(securityKey, SecurityAlgorithms.HmacSha256);

        var claims = new[]
        {
            new Claim(JwtRegisteredClaimNames.Sub, user.Id.ToString()),
            new Claim(JwtRegisteredClaimNames.Email, user.Email),
            new Claim(ClaimTypes.Role, user.Rol)
        };

        var tokenDescriptor = new JwtSecurityToken(
            issuer: issuer,
            audience: audience,
            claims: claims,
            expires: expiresAtUtc,
            signingCredentials: credentials
        );

        var token = new JwtSecurityTokenHandler().WriteToken(tokenDescriptor);
        return (token, expiresAtUtc);
    }
}
