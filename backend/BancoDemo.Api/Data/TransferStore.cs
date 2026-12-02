using BancoDemo.Api.Domain;

namespace BancoDemo.Api.Data;

/// <summary>Almacenamiento en memoria por instancia del servicio.</summary>
public sealed class TransferStore
{
    private readonly Lock _gate = new();
    private readonly Dictionary<string, ScheduledTransfer> _items;
    private int _sequence;

    public TransferStore(TimeProvider timeProvider)
    {
        var seed = SeedData.CreateTransfers(timeProvider.GetUtcNow());
        _items = seed.ToDictionary(t => t.Id, StringComparer.Ordinal);
        _sequence = seed.Count;
    }

    public IReadOnlyList<ScheduledTransfer> Snapshot()
    {
        lock (_gate)
        {
            return _items.Values.ToList();
        }
    }

    public ScheduledTransfer? Find(string id)
    {
        lock (_gate)
        {
            return _items.GetValueOrDefault(id);
        }
    }

    public ScheduledTransfer Add(NewScheduledTransfer draft)
    {
        lock (_gate)
        {
            _sequence++;
            var created = new ScheduledTransfer(
                $"trf-{_sequence:0000}",
                draft.DestinationAlias,
                draft.Amount,
                draft.Currency,
                draft.ScheduledForUtc,
                draft.Note,
                TransferStatus.Pending);
            _items[created.Id] = created;
            return created;
        }
    }

    public void Save(ScheduledTransfer transfer)
    {
        lock (_gate)
        {
            _items[transfer.Id] = transfer;
        }
    }
}
