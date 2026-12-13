using IncidenciasApi.Application.DTOs;
using IncidenciasApi.Application.Interfaces;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace IncidenciasApi.Presentation.Controllers;

[ApiController]
[Route("api/incidencias")]
[Authorize]
public class IncidenciasController : ControllerBase
{
    private readonly IIncidenciaService _service;

    public IncidenciasController(IIncidenciaService service) => _service = service;

    [HttpGet]
    public async Task<IActionResult> GetAll(CancellationToken ct)
    {
        var data = await _service.ListarAsync(ct);
        return Ok(data);
    }

    [HttpGet("{id:int}")]
    public async Task<IActionResult> GetById(int id, CancellationToken ct)
    {
        var item = await _service.ObtenerPorIdAsync(id, ct);
        return item is null ? NotFound(new { message = "Incidencia no encontrada." }) : Ok(item);
    }

    [HttpPost]
    public async Task<IActionResult> Create([FromBody] CreateIncidenciaRequest request, CancellationToken ct)
    {
        var (isValid, error, created) = await _service.CrearAsync(request, ct);
        if (!isValid)
            return BadRequest(new { message = error });

        return CreatedAtAction(nameof(GetById), new { id = created!.Id }, created);
    }

    [HttpPut("{id:int}")]
    public async Task<IActionResult> Update(int id, [FromBody] UpdateIncidenciaRequest request, CancellationToken ct)
    {
        var (notFound, isValid, error) = await _service.ActualizarAsync(id, request, ct);
        if (notFound)
            return NotFound(new { message = "Incidencia no encontrada." });
        if (!isValid)
            return BadRequest(new { message = error });

        return NoContent();
    }

    [HttpPatch("{id:int}/estado")]
    public async Task<IActionResult> ChangeEstado(int id, [FromBody] UpdateEstadoRequest request, CancellationToken ct)
    {
        var (notFound, isValid, error) = await _service.CambiarEstadoAsync(id, request.Estado, ct);
        if (notFound)
            return NotFound(new { message = "Incidencia no encontrada." });
        if (!isValid)
            return BadRequest(new { message = error });

        return NoContent();
    }

    [HttpDelete("{id:int}")]
    public async Task<IActionResult> Delete(int id, CancellationToken ct)
    {
        var deleted = await _service.EliminarAsync(id, ct);
        return deleted ? NoContent() : NotFound(new { message = "Incidencia no encontrada." });
    }
}
