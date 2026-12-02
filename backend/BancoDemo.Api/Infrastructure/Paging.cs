namespace BancoDemo.Api.Infrastructure;

public static class Paging
{
    public const int DefaultPage = 1;
    public const int DefaultPageSize = 20;
    public const int MaxPageSize = 50;

    /// <returns>Mensaje de error o <c>null</c> si los parámetros son válidos.</returns>
    public static string? Validate(int page, int pageSize)
    {
        if (page < 1)
        {
            return "El parámetro 'page' debe ser mayor o igual a 1.";
        }

        if (pageSize < 1 || pageSize > MaxPageSize)
        {
            return $"El parámetro 'pageSize' debe estar entre 1 y {MaxPageSize}.";
        }

        return null;
    }

    public static int Offset(int page, int pageSize) =>
        (int)Math.Clamp((long)(page - 1) * pageSize, 0, int.MaxValue);

    public static bool HasNext(int page, int pageSize, int filteredCount) =>
        (long)page * pageSize < filteredCount;
}
