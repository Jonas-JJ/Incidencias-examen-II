using IncidenciasApi.Application.Interfaces;
using IncidenciasApi.Domain.Entities;
using IncidenciasApi.Infrastructure.Persistence;
using Microsoft.EntityFrameworkCore;

namespace IncidenciasApi.Infrastructure.Repositories;

public class IncidenciaRepository : IIncidenciaRepository
{
    private readonly AppDbContext _db;

    public IncidenciaRepository(AppDbContext db) => _db = db;

    public Task<List<Incidencia>> GetAllAsync(CancellationToken ct = default) =>
        _db.Incidencias.OrderByDescending(i => i.Id).ToListAsync(ct);

    public Task<Incidencia?> GetByIdAsync(int id, CancellationToken ct = default) =>
        _db.Incidencias.FirstOrDefaultAsync(i => i.Id == id, ct);

    public async Task<Incidencia> AddAsync(Incidencia entity, CancellationToken ct = default)
    {
        _db.Incidencias.Add(entity);
        await _db.SaveChangesAsync(ct);
        return entity;
    }

    public async Task UpdateAsync(Incidencia entity, CancellationToken ct = default)
    {
        _db.Incidencias.Update(entity);
        await _db.SaveChangesAsync(ct);
    }

    public async Task DeleteAsync(Incidencia entity, CancellationToken ct = default)
    {
        _db.Incidencias.Remove(entity);
        await _db.SaveChangesAsync(ct);
    }
}

public class UsuarioRepository : IUsuarioRepository
{
    private readonly AppDbContext _db;

    public UsuarioRepository(AppDbContext db) => _db = db;

    public Task<UsuarioDemo?> GetByEmailAsync(string email, CancellationToken ct = default) =>
        _db.Usuarios.FirstOrDefaultAsync(u => u.Email == email.ToLower().Trim(), ct);

    public async Task AddAsync(UsuarioDemo user, CancellationToken ct = default)
    {
        user.Email = user.Email.ToLower().Trim();
        _db.Usuarios.Add(user);
        await _db.SaveChangesAsync(ct);
    }

    public Task<bool> AnyAsync(CancellationToken ct = default) =>
        _db.Usuarios.AnyAsync(ct);
}
