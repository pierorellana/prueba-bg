using System.Globalization;
using BancoDemo.Api.Domain;

namespace BancoDemo.Api.Endpoints;

public static class TransferValidator
{
    public const decimal MaxAmount = 5000m;
    public const int MinAliasLength = 3;
    public const int MaxAliasLength = 60;
    public const int MaxNoteLength = 140;

    public static IReadOnlyList<string> Validate(
        CreateScheduledTransferRequest request,
        DateTimeOffset nowUtc,
        out NewScheduledTransfer? draft)
    {
        var errors = new List<string>();
        draft = null;

        var alias = request.DestinationAlias?.Trim() ?? string.Empty;
        if (alias.Length is < MinAliasLength or > MaxAliasLength)
        {
            errors.Add($"'destinationAlias' debe tener entre {MinAliasLength} y {MaxAliasLength} caracteres.");
        }

        decimal amount = 0;
        if (string.IsNullOrWhiteSpace(request.Amount)
            || !decimal.TryParse(request.Amount, NumberStyles.AllowDecimalPoint | NumberStyles.AllowLeadingSign,
                CultureInfo.InvariantCulture, out amount))
        {
            errors.Add("'amount' debe ser un número decimal en texto, por ejemplo \"15.25\".");
        }
        else if (amount <= 0m)
        {
            errors.Add("'amount' debe ser mayor que 0.");
        }
        else if (amount > MaxAmount)
        {
            errors.Add($"'amount' no puede superar {Formats.Money(MaxAmount)}.");
        }
        else if (decimal.Round(amount, 2) != amount)
        {
            errors.Add("'amount' admite como máximo 2 decimales.");
        }

        if (!string.Equals(request.Currency, "USD", StringComparison.Ordinal))
        {
            errors.Add("'currency' debe ser USD.");
        }

        DateTimeOffset scheduledFor = default;
        if (string.IsNullOrWhiteSpace(request.ScheduledForUtc)
            || !DateTimeOffset.TryParse(request.ScheduledForUtc, CultureInfo.InvariantCulture,
                DateTimeStyles.AdjustToUniversal | DateTimeStyles.AssumeUniversal, out scheduledFor))
        {
            errors.Add("'scheduledForUtc' debe ser una fecha ISO 8601 en UTC, por ejemplo \"2027-01-15T10:00:00Z\".");
        }
        else if (scheduledFor <= nowUtc)
        {
            errors.Add("'scheduledForUtc' debe ser una fecha futura.");
        }

        var note = string.IsNullOrWhiteSpace(request.Note) ? null : request.Note.Trim();
        if (note is { Length: > MaxNoteLength })
        {
            errors.Add($"'note' admite como máximo {MaxNoteLength} caracteres.");
        }

        if (errors.Count == 0)
        {
            draft = new NewScheduledTransfer(alias, amount, "USD", scheduledFor.ToUniversalTime(), note);
        }

        return errors;
    }
}
