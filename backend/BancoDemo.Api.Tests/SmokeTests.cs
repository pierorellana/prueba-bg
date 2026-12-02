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

    [Theory]
    [InlineData("0")]
    [InlineData("0.00")]
    [InlineData("-5.00")]
    public async Task Create_transfer_with_non_positive_amount_returns_400_and_does_not_create(string amount)
    {
        await using var factory = new BancoDemoFactory();
        var client = CreateClient(factory);
        var before = (await Json.ReadAsync(await client.GetAsync("/api/scheduled-transfers")))
            .GetProperty("totalItems").GetInt32();

        var response = await client.PostAsJsonAsync("/api/scheduled-transfers", Json.NewTransfer(amount));

        Assert.Equal(HttpStatusCode.BadRequest, response.StatusCode);
        var error = await Json.ReadAsync(response);
        Assert.Equal("VALIDATION_ERROR", error.GetProperty("code").GetString());
        Assert.Contains("mayor que 0", error.GetProperty("message").GetString());

        var after = (await Json.ReadAsync(await client.GetAsync("/api/scheduled-transfers")))
            .GetProperty("totalItems").GetInt32();
        Assert.Equal(before, after);
    }

    [Fact]
    public async Task Create_transfer_with_minimum_amount_is_accepted()
    {
        await using var factory = new BancoDemoFactory();
        var response = await CreateClient(factory).PostAsJsonAsync("/api/scheduled-transfers", Json.NewTransfer("0.01"));

        Assert.Equal(HttpStatusCode.Created, response.StatusCode);
    }

    [Fact]
    public async Task Unknown_endpoint_returns_404()
    {
        await using var factory = new BancoDemoFactory();
        var response = await CreateClient(factory).GetAsync("/api/does-not-exist");

        Assert.Equal(HttpStatusCode.NotFound, response.StatusCode);
    }
}
