using BancoDemo.Api.Endpoints;

namespace BancoDemo.Api.Infrastructure;

/// <summary>
/// Sesión ficticia: el token de demostración es opcional, pero si se envía una cabecera
/// Authorization distinta de "Bearer demo-token" la solicitud se rechaza con 401.
/// </summary>
public sealed class DemoSessionMiddleware(RequestDelegate next)
{
    public async Task InvokeAsync(HttpContext context)
    {
        var path = context.Request.Path;
        var authorization = context.Request.Headers.Authorization.ToString();

        if (path.StartsWithSegments("/api")
            && !path.StartsWithSegments("/api/session")
            && !string.IsNullOrEmpty(authorization)
            && authorization != $"Bearer {SessionEndpoints.DemoToken}")
        {
            await ApiResults.WriteAsync(context, StatusCodes.Status401Unauthorized, ErrorCodes.Unauthorized,
                "Token de demostración inválido.");
            return;
        }

        await next(context);
    }
}
