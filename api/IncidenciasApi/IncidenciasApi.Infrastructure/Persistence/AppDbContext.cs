using IncidenciasApi.Domain.Entities;
using Microsoft.EntityFrameworkCore;

namespace IncidenciasApi.Infrastructure.Persistence;

public class AppDbContext : DbContext
{
    public AppDbContext(DbContextOptions<AppDbContext> options) : base(options) { }

    public DbSet<Incidencia> Incidencias => Set<Incidencia>();
    public DbSet<UsuarioDemo> Usuarios => Set<UsuarioDemo>();
}
