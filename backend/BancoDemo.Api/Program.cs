using BancoDemo.Api.Data;
using BancoDemo.Api.Endpoints;
using BancoDemo.Api.Infrastructure;
using Microsoft.AspNetCore.Diagnostics;
using Microsoft.AspNetCore.Http.Json;

var builder = WebApplication.CreateBuilder(args);

builder.Services.AddSingleton(TimeProvider.System);
builder.Services.AddSingleton<MovementStore>();
builder.Services.AddSingleton<TransferStore>();
builder.Services.AddSingleton<ITransferLifecycleHooks, NoopTransferLifecycleHooks>();
builder.Services.AddSingleton<InsightsService>();
builder.Services.Configure<RouteHandlerOptions>(options => options.ThrowOnBadRequest = true);
builder.Services.Configure<JsonOptions>(options => options.SerializerOptions.PropertyNamingPolicy =
    System.Text.Json.JsonNamingPolicy.CamelCase);

var app = builder.Build();

app.UseExceptionHandler(errorApp => errorApp.Run(async context =>
{
    if (context.RequestAborted.IsCancellationRequested)
    {
        return;
    }

    var error = context.Features.Get<IExceptionHandlerFeature>()?.Error;
    if (error is BadHttpRequestException)
    {
        await ApiResults.WriteAsync(context, StatusCodes.Status400BadRequest, ErrorCodes.Validation,
            "Solicitud inválida: revisa los parámetros y el formato del JSON.");
        return;
    }

    await ApiResults.WriteAsync(context, StatusCodes.Status500InternalServerError, ErrorCodes.Internal,
        "Ocurrió un error interno.");
}));

app.UseMiddleware<DemoSessionMiddleware>();
app.UseMiddleware<DemoScenarioMiddleware>();

app.MapGet("/health", () => Results.Ok(new { status = "ok" }));
app.MapSessionEndpoints();
app.MapHomeEndpoints();
app.MapAccountEndpoints();
app.MapMovementEndpoints();
app.MapScheduledTransferEndpoints();

app.Run();

public partial class Program;
