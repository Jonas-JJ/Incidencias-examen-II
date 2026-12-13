using IncidenciasApi.Application.DTOs;
using IncidenciasApi.Domain.Entities;

namespace IncidenciasApi.Application.Interfaces;

public interface IIncidenciaRepository
{
    Task<List<Incidencia>> GetAllAsync(CancellationToken ct = default);
    Task<Incidencia?> GetByIdAsync(int id, CancellationToken ct = default);
    Task<Incidencia> AddAsync(Incidencia entity, CancellationToken ct = default);
    Task UpdateAsync(Incidencia entity, CancellationToken ct = default);
    Task DeleteAsync(Incidencia entity, CancellationToken ct = default);
}

public interface IUsuarioRepository
{
    Task<UsuarioDemo?> GetByEmailAsync(string email, CancellationToken ct = default);
    Task AddAsync(UsuarioDemo user, CancellationToken ct = default);
    Task<bool> AnyAsync(CancellationToken ct = default);
}

public interface IJwtTokenService
{
    (string Token, DateTime ExpiresAtUtc) GenerateToken(UsuarioDemo user);
}

public interface IIncidenciaService
{
    Task<List<IncidenciaResponse>> ListarAsync(CancellationToken ct = default);
    Task<IncidenciaResponse?> ObtenerPorIdAsync(int id, CancellationToken ct = default);
    Task<(bool IsValid, string? Error, IncidenciaResponse? Data)> CrearAsync(
        CreateIncidenciaRequest request,
        CancellationToken ct = default
    );
    Task<(bool NotFound, bool IsValid, string? Error)> ActualizarAsync(
        int id,
        UpdateIncidenciaRequest request,
        CancellationToken ct = default
    );
    Task<(bool NotFound, bool IsValid, string? Error)> CambiarEstadoAsync(
        int id,
        string estado,
        CancellationToken ct = default
    );
    Task<bool> EliminarAsync(int id, CancellationToken ct = default);
}
