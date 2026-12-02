using BancoDemo.Api.Data;
using BancoDemo.Api.Domain;
using BancoDemo.Api.Infrastructure;

namespace BancoDemo.Api.Endpoints;

public static class ScheduledTransferEndpoints
{
    private const string LogCategory = "BancoDemo.Api.ScheduledTransfers";

    public static IEndpointRouteBuilder MapScheduledTransferEndpoints(this IEndpointRouteBuilder app)
    {
        var group = app.MapGroup("/api/scheduled-transfers");
        group.MapGet("/", List);
        group.MapGet("/{id}", Get);
        group.MapPost("/", Create);
        group.MapPost("/{id}/cancel", CancelAsync);
        return app;
    }

    private static IResult List(
        HttpContext http,
        TransferStore store,
        int page = Paging.DefaultPage,
        int pageSize = Paging.DefaultPageSize,
        string status = "all")
    {
        var pagingError = Paging.Validate(page, pageSize);
        if (pagingError is not null)
        {
            return ApiResults.Validation(http, pagingError);
        }

        if (!TryParseStatus(status, out var filter))
        {
            return ApiResults.Validation(http, "El parámetro 'status' debe ser all, pending o canceled.");
        }

        if (DemoScenarioMiddleware.IsEmpty(http))
        {
            return Results.Ok(PagedResponse<ScheduledTransferDto>.Empty(page, pageSize));
        }

        var ordered = store.Snapshot()
            .Where(t => filter is null || t.Status == filter)
            .OrderBy(t => t.ScheduledForUtc)
            .ThenBy(t => t.Id, StringComparer.Ordinal)
            .ToList();

        var items = ordered
            .Skip(Paging.Offset(page, pageSize))
            .Take(pageSize)
            .Select(t => t.ToDto())
            .ToList();

        return Results.Ok(new PagedResponse<ScheduledTransferDto>(
            items, page, pageSize, ordered.Count, Paging.HasNext(page, pageSize, ordered.Count)));
    }

    private static IResult Get(string id, HttpContext http, TransferStore store)
    {
        var transfer = store.Find(id);
        return transfer is null
            ? ApiResults.NotFound(http, $"No existe la transferencia '{id}'.")
            : Results.Ok(transfer.ToDto());
    }

    private static IResult Create(
        CreateScheduledTransferRequest request,
        HttpContext http,
        TransferStore store,
        TimeProvider timeProvider,
        ILoggerFactory loggerFactory)
    {
        var logger = loggerFactory.CreateLogger(LogCategory);
        logger.LogInformation("Solicitud de transferencia programada recibida: {Request}", request);

        var errors = TransferValidator.Validate(request, timeProvider.GetUtcNow(), out var draft);
        if (errors.Count > 0 || draft is null)
        {
            return ApiResults.Validation(http, string.Join(" ", errors));
        }

        var created = store.Add(draft);
        logger.LogInformation("Transferencia programada creada {TransferId}", created.Id);
        return Results.Created($"/api/scheduled-transfers/{created.Id}", created.ToDto());
    }

    private static async Task<IResult> CancelAsync(
        string id,
        HttpContext http,
        TransferStore store,
        ITransferLifecycleHooks hooks,
        CancellationToken cancellationToken)
    {
        var current = store.Find(id);
        if (current is null)
        {
            return ApiResults.NotFound(http, $"No existe la transferencia '{id}'.");
        }

        if (current.Status == TransferStatus.Canceled)
        {
            return ApiResults.Conflict(http, ErrorCodes.AlreadyCanceled, "La transferencia ya está cancelada.");
        }

        await hooks.BeforeCancelAsync(current, cancellationToken);

        var canceled = current with { Status = TransferStatus.Canceled };
        store.Save(canceled);
        return Results.Ok(canceled.ToDto());
    }

    private static bool TryParseStatus(string? raw, out TransferStatus? status)
    {
        switch (raw?.Trim().ToLowerInvariant())
        {
            case "all":
                status = null;
                return true;
            case "pending":
                status = TransferStatus.Pending;
                return true;
            case "canceled":
                status = TransferStatus.Canceled;
                return true;
            default:
                status = null;
                return false;
        }
    }
}
