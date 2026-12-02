namespace BancoDemo.Api.Domain;

public enum MovementKind
{
    Credit,
    Debit
}

public enum TransferStatus
{
    Pending,
    Canceled
}

public sealed record Movement(
    string Id,
    string Title,
    string? Merchant,
    decimal Amount,
    string Currency,
    MovementKind Kind,
    DateTimeOffset OccurredAtUtc,
    string Status,
    string Description);

public sealed record ScheduledTransfer(
    string Id,
    string DestinationAlias,
    decimal Amount,
    string Currency,
    DateTimeOffset ScheduledForUtc,
    string? Note,
    TransferStatus Status);

public sealed record NewScheduledTransfer(
    string DestinationAlias,
    decimal Amount,
    string Currency,
    DateTimeOffset ScheduledForUtc,
    string? Note);
