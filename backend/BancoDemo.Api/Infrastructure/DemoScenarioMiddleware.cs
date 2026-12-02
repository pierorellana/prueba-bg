using System.Globalization;

namespace BancoDemo.Api.Infrastructure;

/// <summary>
/// Escenarios de demostración activados por cabecera (solo entorno Development). Aplican a los GET de
/// listados y del resumen de inicio; el retraso adicional aplica a cualquier ruta /api.
/// </summary>
public sealed class DemoScenarioMiddleware(RequestDelegate next, IHostEnvironment environment)
{
    public const string ScenarioHeader = "X-Demo-Scenario";
    public const string DelayHeader = "X-Demo-Delay-Ms";
    public const int MaxDelayMs = 3000;
    private const string EmptyKey = "demo.scenario.empty";

    private static readonly HashSet<string> ScenarioPaths = new(StringComparer.OrdinalIgnoreCase)
    {
        "/api/accounts/demo/movements",
        "/api/scheduled-transfers",
        "/api/home/overview"
    };

    public static bool IsEmpty(HttpContext context) => context.Items.ContainsKey(EmptyKey);

    public async Task InvokeAsync(HttpContext context)
    {
        if (!environment.IsDevelopment() || !context.Request.Path.StartsWithSegments("/api"))
        {
            await next(context);
            return;
        }

        var aborted = context.RequestAborted;
        try
        {
            var delayRaw = context.Request.Headers[DelayHeader].ToString();
            if (!string.IsNullOrWhiteSpace(delayRaw))
            {
                if (!int.TryParse(delayRaw, NumberStyles.None, CultureInfo.InvariantCulture, out var delayMs)
                    || delayMs > MaxDelayMs)
                {
                    await ApiResults.WriteAsync(context, StatusCodes.Status400BadRequest, ErrorCodes.Validation,
                        $"{DelayHeader} debe ser un entero entre 0 y {MaxDelayMs}.");
                    return;
                }

                if (delayMs > 0)
                {
                    await Task.Delay(delayMs, aborted);
                }
            }

            var path = context.Request.Path.Value?.TrimEnd('/') ?? string.Empty;
            var scenario = HttpMethods.IsGet(context.Request.Method) && ScenarioPaths.Contains(path)
                ? context.Request.Headers[ScenarioHeader].ToString().Trim().ToLowerInvariant()
                : string.Empty;
            switch (scenario)
            {
                case "" or "normal":
                    break;
                case "slow-1200":
                    await Task.Delay(1200, aborted);
                    break;
                case "fail-500":
                    await ApiResults.WriteAsync(context, StatusCodes.Status500InternalServerError,
                        ErrorCodes.SimulatedFailure, "Falla simulada del servidor (escenario de demostración).");
                    return;
                case "fail-401":
                    await ApiResults.WriteAsync(context, StatusCodes.Status401Unauthorized,
                        ErrorCodes.SimulatedUnauthorized, "No autorizado (escenario de demostración).");
                    return;
                case "empty":
                    context.Items[EmptyKey] = true;
                    break;
                default:
                    await ApiResults.WriteAsync(context, StatusCodes.Status400BadRequest, ErrorCodes.Validation,
                        $"{ScenarioHeader} desconocido. Valores: normal, slow-1200, fail-500, fail-401, empty.");
                    return;
            }
        }
        catch (OperationCanceledException) when (aborted.IsCancellationRequested)
        {
            // El cliente abandonó la solicitud durante el retraso simulado.
            return;
        }

        await next(context);
    }
}
