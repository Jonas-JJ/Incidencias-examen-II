using System.Text;
using IncidenciasApi.Application.Interfaces;
using IncidenciasApi.Application.Services;
using IncidenciasApi.Domain.Entities;
using IncidenciasApi.Infrastructure.Persistence;
using IncidenciasApi.Infrastructure.Repositories;
using IncidenciasApi.Infrastructure.Security;
using Microsoft.AspNetCore.Authentication.JwtBearer;
using Microsoft.EntityFrameworkCore;
using Microsoft.IdentityModel.Tokens;

var builder = WebApplication.CreateBuilder(args);

builder.Services.AddControllers();
builder.Services.AddEndpointsApiExplorer();
builder.Services.AddSwaggerGen();

var connStr = builder.Configuration.GetConnectionString("DefaultConnection") ?? "Data Source=incidencias.db";
builder.Services.AddDbContext<AppDbContext>(opt => opt.UseSqlite(connStr));

builder.Services.AddScoped<IIncidenciaRepository, IncidenciaRepository>();
builder.Services.AddScoped<IUsuarioRepository, UsuarioRepository>();
builder.Services.AddScoped<IIncidenciaService, IncidenciaService>();
builder.Services.AddScoped<IJwtTokenService, JwtTokenService>();

var jwtKey = builder.Configuration["Jwt:Key"] ?? "CAMBIA_ESTA_CLAVE_EN_VARIABLES_DE_ENTORNO_MIN_32_CHARS";
var jwtIssuer = builder.Configuration["Jwt:Issuer"] ?? "IncidenciasApi";
var jwtAudience = builder.Configuration["Jwt:Audience"] ?? "IncidenciasApp";

builder.Services.AddAuthentication(JwtBearerDefaults.AuthenticationScheme)
    .AddJwtBearer(options =>
    {
        options.TokenValidationParameters = new TokenValidationParameters
        {
            ValidateIssuer = true,
            ValidateAudience = true,
            ValidateLifetime = true,
            ValidateIssuerSigningKey = true,
            ValidIssuer = jwtIssuer,
            ValidAudience = jwtAudience,
            IssuerSigningKey = new SymmetricSecurityKey(Encoding.UTF8.GetBytes(jwtKey)),
            ClockSkew = TimeSpan.FromSeconds(15)
        };
    });

builder.Services.AddAuthorization();

var app = builder.Build();

using (var scope = app.Services.CreateScope())
{
    var db = scope.ServiceProvider.GetRequiredService<AppDbContext>();
    db.Database.EnsureCreated();

    var userRepo = scope.ServiceProvider.GetRequiredService<IUsuarioRepository>();
    if (!await userRepo.AnyAsync())
    {
        var demoEmail = builder.Configuration["SeedUser:Email"] ?? "demo@incidencias.local";
        var demoPass = builder.Configuration["SeedUser:Password"] ?? "Demo1234!";
        await userRepo.AddAsync(new UsuarioDemo
        {
            Email = demoEmail,
            PasswordHash = BCrypt.Net.BCrypt.HashPassword(demoPass),
            Rol = "Usuario"
        });
    }
}

if (app.Environment.IsDevelopment())
{
    app.UseSwagger();
    app.UseSwaggerUI();
}

app.UseAuthentication();
app.UseAuthorization();
app.MapControllers();

app.Run();
