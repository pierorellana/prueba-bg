using BancoDemo.Api.Domain;

namespace BancoDemo.Api.Data;

/// <summary>
/// Punto de extensión para auditoría o notificaciones del ciclo de vida de una transferencia.
/// </summary>
public interface ITransferLifecycleHooks
{
    ValueTask BeforeCancelAsync(ScheduledTransfer transfer, CancellationToken cancellationToken);
}

public sealed class NoopTransferLifecycleHooks : ITransferLifecycleHooks
{
    public ValueTask BeforeCancelAsync(ScheduledTransfer transfer, CancellationToken cancellationToken) =>
        ValueTask.CompletedTask;
}
