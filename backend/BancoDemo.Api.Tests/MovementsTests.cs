using System.Net;
using System.Net.Http.Headers;

namespace BancoDemo.Api.Tests;

public sealed class MovementsTests
{
    private static HttpClient CreateClient(BancoDemoFactory factory)
    {
        var client = factory.CreateClient();
        client.DefaultRequestHeaders.Authorization = new AuthenticationHeaderValue("Bearer", "demo-token");
        return client;
    }

    [Fact]
    public async Task Paging_through_all_pages_returns_each_movement_exactly_once()
    {
        await using var factory = new BancoDemoFactory();
        var client = CreateClient(factory);

        var ids = new List<string>();
        for (var page = 1; page <= 9; page++)
        {
            var body = await Json.ReadAsync(await client.GetAsync($"/api/accounts/demo/movements?page={page}&pageSize=10"));
            ids.AddRange(body.GetProperty("items").EnumerateArray().Select(i => i.GetProperty("id").GetString()!));
        }

        // 82 movimientos en el libro: sin duplicados ni pérdidas entre páginas, aunque haya empates de fecha.
        Assert.Equal(82, ids.Count);
        Assert.Equal(82, ids.Distinct().Count());
    }

    [Fact]
    public async Task Movements_with_same_timestamp_have_a_stable_order_across_calls()
    {
        await using var factory = new BancoDemoFactory();
        var client = CreateClient(factory);

        var first = await FirstPageIds(client);
        var second = await FirstPageIds(client);
        var third = await FirstPageIds(client);

        Assert.Equal(first, second);
        Assert.Equal(first, third);
    }

    [Theory]
    [InlineData("credit", 27)]
    [InlineData("debit", 55)]
    public async Task TotalItems_reflects_the_filtered_count(string kind, int expectedTotal)
    {
        await using var factory = new BancoDemoFactory();
        var body = await Json.ReadAsync(
            await CreateClient(factory).GetAsync($"/api/accounts/demo/movements?kind={kind}&pageSize=50"));

        Assert.Equal(expectedTotal, body.GetProperty("totalItems").GetInt32());
        Assert.All(body.GetProperty("items").EnumerateArray(), m => Assert.Equal(kind, m.GetProperty("kind").GetString()));
    }

    [Theory]
    [InlineData("pageSize=0")]
    [InlineData("pageSize=-3")]
    [InlineData("pageSize=51")]
    [InlineData("page=0")]
    public async Task Invalid_paging_returns_400(string query)
    {
        await using var factory = new BancoDemoFactory();
        var response = await CreateClient(factory).GetAsync($"/api/accounts/demo/movements?{query}");

        Assert.Equal(HttpStatusCode.BadRequest, response.StatusCode);
        Assert.Equal("VALIDATION_ERROR", (await Json.ReadAsync(response)).GetProperty("code").GetString());
    }

    private static async Task<List<string>> FirstPageIds(HttpClient client)
    {
        var body = await Json.ReadAsync(await client.GetAsync("/api/accounts/demo/movements?page=1&pageSize=20"));
        return body.GetProperty("items").EnumerateArray().Select(i => i.GetProperty("id").GetString()!).ToList();
    }
}
