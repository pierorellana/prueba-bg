using BancoDemo.Api.Domain;
using BancoDemo.Api.Infrastructure;

namespace BancoDemo.Api.Endpoints;

/// <summary>Sesión ficticia de demostración. No es un mecanismo de seguridad.</summary>
public static class SessionEndpoints
{
    public const string DemoToken = "demo-token";
    private const string DemoUsername = "demo";
    private const string DemoPassword = "demo123";

    public static IEndpointRouteBuilder MapSessionEndpoints(this IEndpointRouteBuilder app)
    {
        app.MapPost("/api/session/login", (LoginRequest request, HttpContext http) =>
        {
            if (string.IsNullOrWhiteSpace(request.Username) || string.IsNullOrWhiteSpace(request.Password))
            {
                return ApiResults.Validation(http, "Usuario y contraseña son obligatorios.");
            }

            if (request.Username != DemoUsername || request.Password != DemoPassword)
            {
                return ApiResults.Error(http, StatusCodes.Status401Unauthorized, ErrorCodes.InvalidCredentials,
                    "Usuario o contraseña incorrectos.");
            }

            return Results.Ok(new LoginResponse(DemoToken, new DemoUserDto("demo-user", "Usuario Demo")));
        });

        return app;
    }
}
