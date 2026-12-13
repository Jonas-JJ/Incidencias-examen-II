namespace IncidenciasApi.Domain.Entities;

public class Incidencia
{
    public int Id { get; set; }
    public string Titulo { get; set; } = string.Empty;
    public string Descripcion { get; set; } = string.Empty;
    public string Estado { get; set; } = "Abierta";
    public DateTime FechaCreacion { get; set; } = DateTime.UtcNow;
}
