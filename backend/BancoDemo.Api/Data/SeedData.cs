using BancoDemo.Api.Domain;

namespace BancoDemo.Api.Data;

/// <summary>
/// Datos sintéticos y deterministas. No representan clientes, cuentas ni comercios reales.
/// </summary>
public static class SeedData
{
    public const string AccountId = "demo";
    public const string AccountAlias = "Cuenta de prueba";
    public const string Currency = "USD";
    public const decimal AvailableBalance = 1520.40m;
    public const int MovementCount = 82;
    public const int TransferCount = 15;

    public static readonly DateTimeOffset LatestMovementUtc = new(2026, 11, 15, 14, 35, 0, TimeSpan.Zero);

    private static readonly string[] Merchants =
    [
        "Supermercado Ficticio",
        "Farmacia Demo",
        "Cafetería Ejemplo",
        "Librería Prueba",
        "Gasolinera Simulada",
        "Tienda en Línea Demo",
        "Restaurante Sintético",
        "Streaming Demo"
    ];

    private static readonly string[] CreditTitles =
    [
        "Depósito de prueba",
        "Transferencia recibida",
        "Abono de nómina demo",
        "Reembolso de prueba"
    ];

    private static readonly string[] DebitTitles =
    [
        "Compra de prueba",
        "Pago de servicio demo",
        "Retiro simulado",
        "Suscripción de prueba"
    ];

    private static readonly string[] DestinationAliases =
    [
        "Cuenta simulada",
        "Ahorros de prueba",
        "Proveedor ficticio",
        "Cuenta demo externa",
        "Fondo de ejemplo"
    ];

    // Movimientos registrados sin comercio asociado (p. ej. operaciones internas).
    private static readonly HashSet<int> WithoutMerchant = [63, 67, 74, 78, 82];

    // Movimientos que comparten exactamente la misma marca de tiempo.
    private static readonly int[][] SameInstantGroups = [[10, 11, 12], [25, 26], [40, 41, 42], [70, 71]];

    /// <summary>
    /// Libro de movimientos en orden cronológico de registro (el más antiguo primero).
    /// mov-0001 es el movimiento más reciente.
    /// </summary>
    public static IReadOnlyList<Movement> CreateLedger()
    {
        var ledger = new List<Movement>(MovementCount);
        for (var n = MovementCount; n >= 1; n--)
        {
            ledger.Add(CreateMovement(n));
        }

        return ledger;
    }

    public static IReadOnlyList<ScheduledTransfer> CreateTransfers(DateTimeOffset nowUtc)
    {
        var tomorrow = new DateTimeOffset(nowUtc.UtcDateTime.Date, TimeSpan.Zero).AddDays(1);
        var transfers = new List<ScheduledTransfer>(TransferCount);
        for (var i = 1; i <= TransferCount; i++)
        {
            transfers.Add(new ScheduledTransfer(
                Id: $"trf-{i:0000}",
                DestinationAlias: DestinationAliases[i % DestinationAliases.Length],
                Amount: 10.00m + i * 12.25m,
                Currency: Currency,
                ScheduledForUtc: tomorrow.AddDays(i * 2).AddHours(9 + i % 6),
                Note: i % 3 == 0 ? null : $"Nota de prueba {i}",
                Status: i % 4 == 0 ? TransferStatus.Canceled : TransferStatus.Pending));
        }

        return transfers;
    }

    private static Movement CreateMovement(int n)
    {
        var kind = n % 3 == 0 ? MovementKind.Credit : MovementKind.Debit;
        var anchor = SameInstantGroups.FirstOrDefault(group => group.Contains(n))?[0] ?? n;
        var occurredAt = LatestMovementUtc.AddMinutes(-(anchor - 1) * 437);
        var magnitude = (100 + n * 7919 % 25000) / 100m;

        return new Movement(
            Id: $"mov-{n:0000}",
            Title: kind == MovementKind.Credit
                ? CreditTitles[n % CreditTitles.Length]
                : DebitTitles[n % DebitTitles.Length],
            Merchant: WithoutMerchant.Contains(n) ? null : Merchants[n % Merchants.Length],
            Amount: kind == MovementKind.Credit ? magnitude : -magnitude,
            Currency: Currency,
            Kind: kind,
            OccurredAtUtc: occurredAt,
            Status: "posted",
            Description: "Transacción sintética de demostración");
    }
}
