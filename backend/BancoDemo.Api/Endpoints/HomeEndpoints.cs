using System.Diagnostics;
using BancoDemo.Api.Data;
using BancoDemo.Api.Domain;

namespace BancoDemo.Api.Endpoints;

public static class HomeEndpoints
{
    private const string LogCategory = "BancoDemo.Api.Home";
    private static int _requests;

    public static IEndpointRouteBuilder MapHomeEndpoints(this IEndpointRouteBuilder app)
    {
        var group = app.MapGroup("/api/home").AddEndpointFilter(async (context, next) =>
        {
            var count = Interlocked.Increment(ref _requests);
            var stopwatch = Stopwatch.StartNew();
            var result = await next(context);
            context.HttpContext.RequestServices.GetRequiredService<ILoggerFactory>()
                .CreateLogger(LogCategory)
                .LogInformation("{Path} atendida (#{Count}) en {ElapsedMs} ms",
                    context.HttpContext.Request.Path.Value, count, stopwatch.ElapsedMilliseconds);
            return result;
        });

        group.MapGet("/overview", async (MovementStore movements, CancellationToken ct) =>
        {
            await Task.Delay(90, ct);
            var recent = movements.Since(movements.LatestOccurredAtUtc.AddDays(-7)).Count();
            return Results.Ok(new HomeOverviewDto(
                "Hola, Usuario Demo",
                Formats.Money(SeedData.AvailableBalance),
                SeedData.Currency,
                recent));
        });

        group.MapGet("/offers", async (CancellationToken ct) =>
        {
            await Task.Delay(1000, ct);
            return Results.Ok(new ItemsResponse<OfferDto>(HomeContent.Offers));
        });

        group.MapGet("/notifications", async (CancellationToken ct) =>
        {
            await Task.Delay(700, ct);
            return Results.Ok(new ItemsResponse<NotificationDto>(HomeContent.Notifications));
        });

        group.MapGet("/insights", (InsightsService insights) =>
            Results.Ok(new ItemsResponse<InsightDto>(insights.Calculate())));

        group.MapGet("/preferences", () => Results.Ok(HomeContent.Preferences));

        return app;
    }
}
