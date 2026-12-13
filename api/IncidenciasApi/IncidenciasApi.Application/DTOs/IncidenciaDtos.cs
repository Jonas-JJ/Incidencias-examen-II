namespace IncidenciasApi.Application.DTOs;

public record CreateIncidenciaRequest(string Titulo, string Descripcion, string? Estado);
public record UpdateIncidenciaRequest(string Titulo, string Descripcion, string Estado);
public record UpdateEstadoRequest(string Estado);
public record IncidenciaResponse(
    int Id,
    string Titulo,
    string Descripcion,
    string Estado,
    DateTime FechaCreacion
);
