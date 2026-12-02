using BancoDemo.Api.Domain;

namespace BancoDemo.Api.Data;

/// <summary>Movimientos de solo lectura, agrupados por fuente (débitos y créditos).</summary>
public sealed class MovementStore
{
    private readonly IReadOnlyList<Movement>[] _sources;
    private readonly Dictionary<string, Movement> _byId;
    private int _reads;

    public MovementStore()
    {
        var ledger = SeedData.CreateLedger();
        _sources =
        [
            ledger.Where(m => m.Kind == MovementKind.Debit).ToList(),
            ledger.Where(m => m.Kind == MovementKind.Credit).ToList()
        ];
        _byId = ledger.ToDictionary(m => m.Id, StringComparer.Ordinal);
        LatestOccurredAtUtc = ledger.Max(m => m.OccurredAtUtc);
    }

    public DateTimeOffset LatestOccurredAtUtc { get; }

    public IReadOnlyList<Movement> Read()
    {
        var first = Interlocked.Increment(ref _reads) % _sources.Length;
        var result = new List<Movement>(_byId.Count);
        for (var i = 0; i < _sources.Length; i++)
        {
            result.AddRange(_sources[(first + i) % _sources.Length]);
        }

        return result;
    }

    public IEnumerable<Movement> Since(DateTimeOffset fromUtc) =>
        _byId.Values.Where(m => m.OccurredAtUtc >= fromUtc);

    public Movement? Find(string id) => _byId.GetValueOrDefault(id);
}
