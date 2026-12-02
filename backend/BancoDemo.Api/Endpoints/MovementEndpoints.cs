using BancoDemo.Api.Data;
using BancoDemo.Api.Domain;
using BancoDemo.Api.Infrastructure;

namespace BancoDemo.Api.Endpoints;

public static class MovementEndpoints
{
    public static IEndpointRouteBuilder MapMovementEndpoints(this IEndpointRouteBuilder app)
    {
        app.MapGet("/api/accounts/demo/movements", GetMovements);
        app.MapGet("/api/movements/{id}", GetMovement);
        return app;
    }

    private static IResult GetMovements(
        HttpContext http,
        MovementStore store,
        int page = Paging.DefaultPage,
        int pageSize = Paging.DefaultPageSize,
        string kind = "all")
    {
        var pagingError = Paging.Validate(page, pageSize);
        if (pagingError is not null)
        {
            return ApiResults.Validation(http, pagingError);
        }

        if (!TryParseKind(kind, out var filter))
        {
            return ApiResults.Validation(http, "El parámetro 'kind' debe ser all, credit o debit.");
        }

        if (DemoScenarioMiddleware.IsEmpty(http))
        {
            return Results.Ok(PagedResponse<MovementDto>.Empty(page, pageSize));
        }

        // Desempate por Id: varios movimientos comparten exactamente la misma marca de tiempo y, sin un orden
        // total, su posición cambiaba entre llamadas (duplicados y pérdidas al paginar).
        var ordered = store.Read()
            .Where(m => filter is null || m.Kind == filter)
            .OrderByDescending(m => m.OccurredAtUtc)
            .ThenBy(m => m.Id, StringComparer.Ordinal)
            .ToList();

        var items = ordered
            .Skip(Paging.Offset(page, pageSize))
            .Take(pageSize)
            .Select(m => m.ToDto())
            .ToList();

        return Results.Ok(new PagedResponse<MovementDto>(
            items, page, pageSize, ordered.Count, Paging.HasNext(page, pageSize, ordered.Count)));
    }

    private static IResult GetMovement(string id, HttpContext http, MovementStore store)
    {
        var movement = store.Find(id);
        return movement is null
            ? ApiResults.NotFound(http, $"No existe el movimiento '{id}'.")
            : Results.Ok(movement.ToDto());
    }

    private static bool TryParseKind(string? raw, out MovementKind? kind)
    {
        switch (raw?.Trim().ToLowerInvariant())
        {
            case "all":
                kind = null;
                return true;
            case "credit":
                kind = MovementKind.Credit;
                return true;
            case "debit":
                kind = MovementKind.Debit;
                return true;
            default:
                kind = null;
                return false;
        }
    }
}
