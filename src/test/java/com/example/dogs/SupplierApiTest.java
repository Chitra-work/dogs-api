package com.example.dogs;

import com.example.dogs.supplier.SupplierDto;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.client.BlockingHttpClient;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.http.client.exceptions.HttpClientResponseException;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

@MicronautTest
class SupplierApiTest {

    private static final String SUPPLIERS = "/api/dogs/suppliers";

    @Inject
    @Client("/")
    HttpClient httpClient;

    private BlockingHttpClient client;

    @BeforeEach
    void setUp() {
        client = httpClient.toBlocking();
    }

    @Test
    void createReturns201WithLocation() {
        HttpResponse<SupplierDto> response = client.exchange(
                HttpRequest.POST(SUPPLIERS, new SupplierDto(null, "Sup " + token())), SupplierDto.class);

        assertEquals(HttpStatus.CREATED, response.getStatus());
        assertEquals(SUPPLIERS + "/" + response.body().id(), response.getHeaders().get("Location"));
    }

    @Test
    void blankNameReturns400() {
        assertEquals(HttpStatus.BAD_REQUEST,
                statusOf(HttpRequest.POST(SUPPLIERS, new SupplierDto(null, ""))));
    }

    @Test
    void unknownSupplierReturns404() {
        assertEquals(HttpStatus.NOT_FOUND,
                statusOf(HttpRequest.GET(SUPPLIERS + "/" + UUID.randomUUID())));
    }

    @Test
    void updateChangesName() {
        SupplierDto created = client.retrieve(
                HttpRequest.POST(SUPPLIERS, new SupplierDto(null, "Old " + token())), SupplierDto.class);

        SupplierDto updated = client.retrieve(
                HttpRequest.PUT(SUPPLIERS + "/" + created.id(), new SupplierDto(null, "New")),
                SupplierDto.class);

        assertEquals("New", updated.name());
    }

    @Test
    void softDeleteHidesSupplier() {
        SupplierDto created = client.retrieve(
                HttpRequest.POST(SUPPLIERS, new SupplierDto(null, "Temp " + token())), SupplierDto.class);
        String path = SUPPLIERS + "/" + created.id();

        assertEquals(HttpStatus.NO_CONTENT, client.exchange(HttpRequest.DELETE(path)).getStatus());
        assertEquals(HttpStatus.NOT_FOUND, statusOf(HttpRequest.GET(path)));
    }

    private HttpStatus statusOf(HttpRequest<?> request) {
        try {
            return client.exchange(request).getStatus();
        } catch (HttpClientResponseException e) {
            return e.getStatus();
        }
    }

    private static String token() {
        return "zq" + UUID.randomUUID().toString().replace("-", "").substring(0, 10);
    }
}