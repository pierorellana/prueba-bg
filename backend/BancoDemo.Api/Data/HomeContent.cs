using System.Diagnostics;
using BancoDemo.Api.Domain;

namespace BancoDemo.Api.Data;

/// <summary>Contenido sintético de las secciones del inicio.</summary>
public static class HomeContent
{
    public static readonly IReadOnlyList<OfferDto> Offers = Enumerable.Range(1, 200)
        .Select(i => new OfferDto(
            $"ofe-{i:0000}",
            $"Oferta demo {i}",
            $"Beneficio ficticio número {i} para la cuenta de prueba."))
        .ToList();

    public static readonly IReadOnlyList<NotificationDto> Notifications = Enumerable.Range(1, 100)
        .Select(i => new NotificationDto($"not-{i:0000}", $"Aviso de prueba {i}", Read: i % 3 == 0))
        .ToList();

    public static readonly PreferencesDto Preferences = new("system", ShowAmounts: true);
}

/// <summary>Calcula el gasto mensual promedio por categoría a partir del histórico sintético.</summary>
public sealed class InsightsService(ILogger<InsightsService> logger)
{
    private const int HistoryMonths = 24;
    private const int SamplesPerMonth = 60_000;

    private static readonly string[] Categories =
    [
        "Alimentación", "Transporte", "Servicios", "Entretenimiento", "Salud", "Educación", "Hogar", "Otros"
    ];

    private int _runs;

    public IReadOnlyList<InsightDto> Calculate()
    {
        var run = Interlocked.Increment(ref _runs);
        var stopwatch = Stopwatch.StartNew();

        var history = LoadHistory();
        var insights = history
            .GroupBy(sample => sample.Category)
            .Select(group => new
            {
                Category = group.Key,
                Monthly = group
                    .GroupBy(sample => sample.Month)
                    .Select(month => month.Sum(sample => sample.Amount))
                    .Average()
            })
            .OrderByDescending(item => item.Monthly)
            .Select(item => new InsightDto(item.Category, Formats.Money(decimal.Round(item.Monthly, 2))))
            .ToList();

        logger.LogInformation("Insights calculados (#{Run}) sobre {Samples} registros en {ElapsedMs} ms",
            run, history.Count, stopwatch.ElapsedMilliseconds);
        return insights;
    }

    private static List<HistorySample> LoadHistory()
    {
        var samples = new List<HistorySample>(HistoryMonths * SamplesPerMonth);
        for (var month = 0; month < HistoryMonths; month++)
        {
            for (var i = 0; i < SamplesPerMonth; i++)
            {
                var seed = (long)month * SamplesPerMonth + i;
                samples.Add(new HistorySample(
                    Categories[(int)(seed * 31 % Categories.Length)],
                    month,
                    (seed * 7919 % 9_000) / 100m / SamplesPerMonth * 40));
            }
        }

        return samples;
    }

    private sealed record HistorySample(string Category, int Month, decimal Amount);
}
