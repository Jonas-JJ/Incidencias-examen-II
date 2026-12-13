using IncidenciasApi.Application.DTOs;
using IncidenciasApi.Application.Interfaces;
using IncidenciasApi.Domain.Entities;

namespace IncidenciasApi.Application.Services;

public class IncidenciaService : IIncidenciaService
{
    private static readonly HashSet<string> EstadosValidos = new(StringComparer.OrdinalIgnoreCase)
    {
        "Abierta",
        "EnProceso",
        "Resuelta",
        "Cerrada"
    };

    private readonly IIncidenciaRepository _repository;

    public IncidenciaService(IIncidenciaRepository repository)
    {
        _repository = repository;
    }

    public async Task<List<IncidenciaResponse>> ListarAsync(CancellationToken ct = default)
    {
        var items = await _repository.GetAllAsync(ct);
        return items.Select(MapToResponse).ToList();
    }

    public async Task<IncidenciaResponse?> ObtenerPorIdAsync(int id, CancellationToken ct = default)
    {
        var item = await _repository.GetByIdAsync(id, ct);
        return item is null ? null : MapToResponse(item);
    }

    public async Task<(bool IsValid, string? Error, IncidenciaResponse? Data)> CrearAsync(
        CreateIncidenciaRequest request,
        CancellationToken ct = default
    )
    {
        var validationError = ValidarTituloYDescripcion(request.Titulo, request.Descripcion);
        if (validationError is not null)
            return (false, validationError, null);

        var estado = string.IsNullOrWhiteSpace(request.Estado) ? "Abierta" : request.Estado.Trim();
        if (!EstadosValidos.Contains(estado))
            return (false, "Estado inválido. Use: Abierta, EnProceso, Resuelta o Cerrada.", null);

        var entity = new Incidencia
        {
            Titulo = request.Titulo.Trim(),
            Descripcion = request.Descripcion.Trim(),
            Estado = NormalizarEstado(estado),
            FechaCreacion = DateTime.UtcNow
        };

        var created = await _repository.AddAsync(entity, ct);
        return (true, null, MapToResponse(created));
    }

    public async Task<(bool NotFound, bool IsValid, string? Error)> ActualizarAsync(
        int id,
        UpdateIncidenciaRequest request,
        CancellationToken ct = default
    )
    {
        var existing = await _repository.GetByIdAsync(id, ct);
        if (existing is null)
            return (true, false, null);

        var validationError = ValidarTituloYDescripcion(request.Titulo, request.Descripcion);
        if (validationError is not null)
            return (false, false, validationError);

        if (string.IsNullOrWhiteSpace(request.Estado) || !EstadosValidos.Contains(request.Estado.Trim()))
            return (false, false, "Estado inválido. Use: Abierta, EnProceso, Resuelta o Cerrada.");

        existing.Titulo = request.Titulo.Trim();
        existing.Descripcion = request.Descripcion.Trim();
        existing.Estado = NormalizarEstado(request.Estado.Trim());

        await _repository.UpdateAsync(existing, ct);
        return (false, true, null);
    }

    public async Task<(bool NotFound, bool IsValid, string? Error)> CambiarEstadoAsync(
        int id,
        string estado,
        CancellationToken ct = default
    )
    {
        var existing = await _repository.GetByIdAsync(id, ct);
        if (existing is null)
            return (true, false, null);

        if (string.IsNullOrWhiteSpace(estado) || !EstadosValidos.Contains(estado.Trim()))
            return (false, false, "Estado inválido. Use: Abierta, EnProceso, Resuelta o Cerrada.");

        existing.Estado = NormalizarEstado(estado.Trim());
        await _repository.UpdateAsync(existing, ct);
        return (false, true, null);
    }

    public async Task<bool> EliminarAsync(int id, CancellationToken ct = default)
    {
        var existing = await _repository.GetByIdAsync(id, ct);
        if (existing is null)
            return false;

        await _repository.DeleteAsync(existing, ct);
        return true;
    }

    private static string? ValidarTituloYDescripcion(string? titulo, string? descripcion)
    {
        if (string.IsNullOrWhiteSpace(titulo))
            return "El campo 'titulo' es obligatorio.";
        if (string.IsNullOrWhiteSpace(descripcion))
            return "El campo 'descripcion' es obligatorio.";
        return null;
    }

    private static string NormalizarEstado(string estado) => estado.ToLowerInvariant() switch
    {
        "abierta" => "Abierta",
        "enproceso" => "EnProceso",
        "resuelta" => "Resuelta",
        "cerrada" => "Cerrada",
        _ => estado
    };

    private static IncidenciaResponse MapToResponse(Incidencia x) =>
        new(x.Id, x.Titulo, x.Descripcion, x.Estado, x.FechaCreacion);
}
