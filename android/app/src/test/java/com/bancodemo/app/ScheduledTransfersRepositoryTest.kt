package com.bancodemo.app

import com.bancodemo.app.data.AppException
import com.bancodemo.app.data.DefaultScheduledTransfersRepository
import com.bancodemo.app.data.remote.NetworkModule
import com.bancodemo.app.domain.NewScheduledTransfer
import com.bancodemo.app.domain.TransferFilter
import com.bancodemo.app.domain.TransferStatus
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.math.BigDecimal
import java.time.Instant

class ScheduledTransfersRepositoryTest {

    private lateinit var server: MockWebServer
    private lateinit var repository: DefaultScheduledTransfersRepository

    private val transferJson = """
        {"id":"trf-0016","destinationAlias":"Cuenta simulada","amount":"15.25","currency":"USD",
        "scheduledForUtc":"2027-01-15T10:00:00Z","note":null,"status":"pending"}
    """.trimIndent()

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        val api = NetworkModule.createApi(server.url("/").toString(), NetworkModule.createOkHttpClient(null))
        repository = DefaultScheduledTransfersRepository(api)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    private fun json(body: String, code: Int = 200) =
        MockResponse().setResponseCode(code).setHeader("Content-Type", "application/json").setBody(body)

    @Test
    fun list_sendsFilterAndParsesPage() = runTest {
        server.enqueue(
            json("""{"items":[$transferJson],"page":1,"pageSize":20,"totalItems":1,"hasNextPage":false}"""),
        )

        val page = repository.list(TransferFilter.PENDING, page = 1)

        assertEquals("/api/scheduled-transfers?page=1&pageSize=20&status=pending", server.takeRequest().path)
        val transfer = page.items.single()
        assertEquals(BigDecimal("15.25"), transfer.amount)
        assertEquals(Instant.parse("2027-01-15T10:00:00Z"), transfer.scheduledFor)
        assertEquals(TransferStatus.PENDING, transfer.status)
        assertEquals(null, transfer.note)
    }

    @Test
    fun create_sendsAmountWithTwoDecimalsAndUtcDate() = runTest {
        server.enqueue(json(transferJson, code = 201))

        repository.create(
            NewScheduledTransfer(
                destinationAlias = "Cuenta simulada",
                amount = BigDecimal("15.2"),
                scheduledFor = Instant.parse("2027-01-15T10:00:00.789Z"),
                note = null,
            ),
        )

        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/api/scheduled-transfers", request.path)
        val body = request.body.readUtf8()
        assertTrue(body, body.contains("\"amount\":\"15.20\""))
        assertTrue(body, body.contains("\"currency\":\"USD\""))
        assertTrue(body, body.contains("\"scheduledForUtc\":\"2027-01-15T10:00:00Z\""))
    }

    @Test
    fun create_validationError_exposesServerMessage() = runTest {
        server.enqueue(
            json("""{"code":"VALIDATION_ERROR","message":"'amount' debe ser mayor que 0.","traceId":"t"}""", 400),
        )

        val error = runCatching {
            repository.create(NewScheduledTransfer("Cuenta", BigDecimal("1.00"), Instant.now(), null))
        }.exceptionOrNull()

        assertTrue(error is AppException.Validation)
        assertEquals("'amount' debe ser mayor que 0.", (error as AppException.Validation).serverMessage)
    }

    @Test
    fun cancel_alreadyCanceled_isConflict() = runTest {
        server.enqueue(
            json("""{"code":"TRANSFER_ALREADY_CANCELED","message":"La transferencia ya está cancelada.","traceId":"t"}""", 409),
        )

        val error = runCatching { repository.cancel("trf-0004") }.exceptionOrNull()

        assertEquals("/api/scheduled-transfers/trf-0004/cancel", server.takeRequest().path)
        assertTrue(error is AppException.Conflict)
        assertEquals("TRANSFER_ALREADY_CANCELED", (error as AppException.Conflict).code)
    }

    @Test
    fun get_missing_isNotFound() = runTest {
        server.enqueue(json("""{"code":"NOT_FOUND","message":"No existe la transferencia 'x'.","traceId":"t"}""", 404))

        val error = runCatching { repository.get("x") }.exceptionOrNull()

        assertTrue(error is AppException.NotFound)
    }

    @Test
    fun malformedDate_isUnexpectedNotCrash() = runTest {
        server.enqueue(json(transferJson.replace("2027-01-15T10:00:00Z", "no-es-fecha")))

        val error = runCatching { repository.get("trf-0016") }.exceptionOrNull()

        assertTrue(error is AppException.Unexpected)
    }
}
