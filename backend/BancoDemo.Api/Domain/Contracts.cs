namespace BancoDemo.Api.Domain;

public sealed record AccountSummaryDto(
    string AccountId,
    string AccountAlias,
    string Currency,
    string AvailableBalance,
    string LastUpdatedUtc);

public sealed record MovementDto(
    string Id,
    string Title,
    string? Merchant,
    string Amount,
    string Currency,
    string Kind,
    string OccurredAtUtc,
    string Status,
    string Description);

public sealed record ScheduledTransferDto(
    string Id,
    string DestinationAlias,
    string Amount,
    string Currency,
    string ScheduledForUtc,
    string? Note,
    string Status);

public sealed record CreateScheduledTransferRequest(
    string? DestinationAlias,
    string? Amount,
    string? Currency,
    string? ScheduledForUtc,
    string? Note);

public sealed record PagedResponse<T>(
    IReadOnlyList<T> Items,
    int Page,
    int PageSize,
    int TotalItems,
    bool HasNextPage)
{
    public static PagedResponse<T> Empty(int page, int pageSize) => new([], page, pageSize, 0, false);
}

public sealed record ApiError(string Code, string Message, string TraceId);

public sealed record LoginRequest(string? Username, string? Password);

public sealed record DemoUserDto(string Id, string DisplayName);

public sealed record LoginResponse(string AccessToken, DemoUserDto User);

public sealed record HomeOverviewDto(string Greeting, string AvailableBalance, string Currency, int RecentCount);

public sealed record ItemsResponse<T>(IReadOnlyList<T> Items);

public sealed record OfferDto(string Id, string Title, string Description);

public sealed record NotificationDto(string Id, string Title, bool Read);

public sealed record InsightDto(string Category, string MonthlyAmount);

public sealed record PreferencesDto(string Theme, bool ShowAmounts);
