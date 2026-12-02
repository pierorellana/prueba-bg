using System.Globalization;

namespace BancoDemo.Api.Domain;

public static class Formats
{
    public static string Money(decimal value) => value.ToString("0.00", CultureInfo.InvariantCulture);

    public static string Utc(DateTimeOffset value) =>
        value.UtcDateTime.ToString("yyyy-MM-dd'T'HH:mm:ss'Z'", CultureInfo.InvariantCulture);

    public static string ToApi(this MovementKind kind) => kind switch
    {
        MovementKind.Credit => "credit",
        MovementKind.Debit => "debit",
        _ => throw new ArgumentOutOfRangeException(nameof(kind))
    };

    public static string ToApi(this TransferStatus status) => status switch
    {
        TransferStatus.Pending => "pending",
        TransferStatus.Canceled => "canceled",
        _ => throw new ArgumentOutOfRangeException(nameof(status))
    };
}

public static class Mapping
{
    public static MovementDto ToDto(this Movement m) => new(
        m.Id,
        m.Title,
        m.Merchant,
        Formats.Money(m.Amount),
        m.Currency,
        m.Kind.ToApi(),
        Formats.Utc(m.OccurredAtUtc),
        m.Status,
        m.Description);

    public static ScheduledTransferDto ToDto(this ScheduledTransfer t) => new(
        t.Id,
        t.DestinationAlias,
        Formats.Money(t.Amount),
        t.Currency,
        Formats.Utc(t.ScheduledForUtc),
        t.Note,
        t.Status.ToApi());
}
