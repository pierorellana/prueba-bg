using System.Net;
using System.Net.Http.Headers;
using System.Net.Http.Json;

namespace BancoDemo.Api.Tests;

public sealed class SmokeTests
{
    private static HttpClient CreateClient(BancoDemoFactory factory)
    {
        var client = factory.CreateClient();
        client.DefaultRequestHeaders.Authorization = new AuthenticationHeaderValue("Bearer", "demo-token");
        return client;
    }

    [Fact]
    public async Task Health_returns_ok()
    {
        await using var factory = new BancoDemoFactory();
        var response = await factory.CreateClient().GetAsync("/health");

        Assert.Equal(HttpStatusCode.OK, response.StatusCode);
        Assert.Equal("ok", (await Json.ReadAsync(response)).GetProperty("status").GetString());
    }

    [Fact]
    public async Task Login_with_demo_user_returns_token()
    {
        await using var factory = new BancoDemoFactory();
        var response = await factory.CreateClient()
            .PostAsJsonAsync("/api/session/login", new { username = "demo", password = "demo123" });

        Assert.Equal(HttpStatusCode.OK, response.StatusCode);
        var body = await Json.ReadAsync(response);
        Assert.False(string.IsNullOrEmpty(body.GetProperty("accessToken").GetString()));
        Assert.Equal("demo-user", body.GetProperty("user").GetProperty("id").GetString());
    }

    [Fact]
    public async Task Home_overview_returns_summary()
    {
        await using var factory = new BancoDemoFactory();
        var response = await CreateClient(factory).GetAsync("/api/home/overview");

        Assert.Equal(HttpStatusCode.OK, response.StatusCode);
        var body = await Json.ReadAsync(response);
        Assert.Equal("1520.40", body.GetProperty("availableBalance").GetString());
        Assert.Equal("USD", body.GetProperty("currency").GetString());
    }

    [Fact]
    public async Task Movements_with_default_parameters_return_first_page()
    {
        await using var factory = new BancoDemoFactory();
        var response = await CreateClient(factory).GetAsync("/api/accounts/demo/movements");

        Assert.Equal(HttpStatusCode.OK, response.StatusCode);
        var body = await Json.ReadAsync(response);
        Assert.Equal(20, body.GetProperty("items").GetArrayLength());
        Assert.Equal(1, body.GetProperty("page").GetInt32());
        Assert.True(body.GetProperty("hasNextPage").GetBoolean());
        Assert.Equal("mov-0001", body.GetProperty("items")[0].GetProperty("id").GetString());
    }

    [Fact]
    public async Task Scheduled_transfers_list_create_detail_and_cancel()
    {
        await using var factory = new BancoDemoFactory();
        var client = CreateClient(factory);

        var list = await client.GetAsync("/api/scheduled-transfers");
        Assert.Equal(HttpStatusCode.OK, list.StatusCode);
        Assert.True((await Json.ReadAsync(list)).GetProperty("items").GetArrayLength() > 0);

        var created = await client.PostAsJsonAsync("/api/scheduled-transfers", Json.NewTransfer());
        Assert.Equal(HttpStatusCode.Created, created.StatusCode);
        var id = (await Json.ReadAsync(created)).GetProperty("id").GetString();
        Assert.Equal($"/api/scheduled-transfers/{id}", created.Headers.Location?.OriginalString);

        var detail = await client.GetAsync($"/api/scheduled-transfers/{id}");
        Assert.Equal(HttpStatusCode.OK, detail.StatusCode);
        Assert.Equal("pending", (await Json.ReadAsync(detail)).GetProperty("status").GetString());

        var canceled = await client.PostAsync($"/api/scheduled-transfers/{id}/cancel", null);
        Assert.Equal(HttpStatusCode.OK, canceled.StatusCode);
        Assert.Equal("canceled", (await Json.ReadAsync(canceled)).GetProperty("status").GetString());
    }

    [Fact]
    public async Task Unknown_endpoint_returns_404()
    {
        await using var factory = new BancoDemoFactory();
        var response = await CreateClient(factory).GetAsync("/api/does-not-exist");

        Assert.Equal(HttpStatusCode.NotFound, response.StatusCode);
    }
}
