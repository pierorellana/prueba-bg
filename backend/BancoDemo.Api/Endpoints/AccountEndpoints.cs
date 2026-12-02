using BancoDemo.Api.Data;
using BancoDemo.Api.Domain;
using BancoDemo.Api.Infrastructure;

namespace BancoDemo.Api.Endpoints;

public static class AccountEndpoints
{
    public static IEndpointRouteBuilder MapAccountEndpoints(this IEndpointRouteBuilder app)
    {
        app.MapGet("/api/accounts/demo/summary", (MovementStore movements) =>
        {
            var lastUpdated = movements.LatestOccurredAtUtc;
            return Results.Ok(new AccountSummaryDto(
                SeedData.AccountId,
                SeedData.AccountAlias,
                SeedData.Currency,
                Formats.Money(SeedData.AvailableBalance),
                Formats.Utc(lastUpdated)));
        });

        return app;
    }
}
