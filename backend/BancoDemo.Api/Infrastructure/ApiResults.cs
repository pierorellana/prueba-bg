using System.Diagnostics;
using BancoDemo.Api.Domain;

namespace BancoDemo.Api.Infrastructure;

public static class ErrorCodes
{
    public const string Validation = "VALIDATION_ERROR";
    public const string NotFound = "NOT_FOUND";
    public const string AlreadyCanceled = "TRANSFER_ALREADY_CANCELED";
    public const string Internal = "INTERNAL_ERROR";
    public const string InvalidCredentials = "INVALID_CREDENTIALS";
    public const string Unauthorized = "UNAUTHORIZED";
    public const string SimulatedFailure = "SIMULATED_FAILURE";
    public const string SimulatedUnauthorized = "SIMULATED_UNAUTHORIZED";
}

public static class ApiResults
{
    public static string TraceId(HttpContext context) =>
        Activity.Current?.TraceId.ToString() ?? context.TraceIdentifier;

    public static ApiError Body(HttpContext context, string code, string message) =>
        new(code, message, TraceId(context));

    public static IResult Error(HttpContext context, int statusCode, string code, string message) =>
        Results.Json(Body(context, code, message), statusCode: statusCode);

    public static IResult Validation(HttpContext context, string message) =>
        Error(context, StatusCodes.Status400BadRequest, ErrorCodes.Validation, message);

    public static IResult NotFound(HttpContext context, string message) =>
        Error(context, StatusCodes.Status404NotFound, ErrorCodes.NotFound, message);

    public static IResult Conflict(HttpContext context, string code, string message) =>
        Error(context, StatusCodes.Status409Conflict, code, message);

    public static Task WriteAsync(HttpContext context, int statusCode, string code, string message)
    {
        context.Response.StatusCode = statusCode;
        return context.Response.WriteAsJsonAsync(Body(context, code, message), context.RequestAborted);
    }
}
