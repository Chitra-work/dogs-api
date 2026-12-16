package com.example.dogs;

import com.example.dogs.common.ApiError;
import com.example.dogs.reference.dto.DogStatusDto;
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

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@MicronautTest
class DogStatusApiTest {

    private static final String STATUSES = "/api/dogs/statuses";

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
        HttpResponse<DogStatusDto> response = client.exchange(
                HttpRequest.POST(STATUSES, new DogStatusDto(null, "Status " + token())),
                DogStatusDto.class);

        assertEquals(HttpStatus.CREATED, response.getStatus());
        assertEquals(STATUSES + "/" + response.body().id(),
                response.getHeaders().get("Location"));
    }

    @Test
    void blankNameReturns400() {
        assertEquals(HttpStatus.BAD_REQUEST,
                statusOf(HttpRequest.POST(STATUSES, new DogStatusDto(null, ""))));
    }

    @Test
    void validationErrorsUseApiErrorFormat() {
        HttpClientResponseException exception = assertThrows(
                HttpClientResponseException.class,
                () -> client.exchange(
                        HttpRequest.POST(STATUSES, new DogStatusDto(null, ""))));
        ApiError error = exception.getResponse().getBody(ApiError.class).orElseThrow();

        assertEquals(400, error.status());
        assertEquals("Bad Request", error.error());
        assertTrue(error.message().contains("name"));
    }

    @Test
    void unknownStatusReturns404() {
        assertEquals(HttpStatus.NOT_FOUND,
                statusOf(HttpRequest.GET(STATUSES + "/" + UUID.randomUUID())));
    }

    @Test
    void updateChangesName() {
        DogStatusDto created = client.retrieve(
                HttpRequest.POST(STATUSES, new DogStatusDto(null, "Old " + token())),
                DogStatusDto.class);

        String newName = "New " + token();
        DogStatusDto updated = client.retrieve(
                HttpRequest.PUT(STATUSES + "/" + created.id(),
                        new DogStatusDto(null, newName)),
                DogStatusDto.class);

        assertEquals(newName, updated.name());
    }

    @Test
    @SuppressWarnings("unchecked")
    void softDeleteHidesStatus() {
        DogStatusDto created = client.retrieve(
                HttpRequest.POST(STATUSES, new DogStatusDto(null, "Temp " + token())),
                DogStatusDto.class);
        String path = STATUSES + "/" + created.id();

        assertEquals(HttpStatus.NO_CONTENT,
                client.exchange(HttpRequest.DELETE(path)).getStatus());
        assertEquals(HttpStatus.NOT_FOUND, statusOf(HttpRequest.GET(path)));

        Map<String, Object> page = client.retrieve(
                HttpRequest.GET(STATUSES), Map.class);
        List<Map<String, Object>> statuses =
                (List<Map<String, Object>>) page.get("content");
        assertFalse(statuses.stream()
                .anyMatch(status -> created.id().toString().equals(status.get("id").toString())));
    }

    @Test
    void duplicateNameReturns409() {
        String name = "Status " + token();

        client.retrieve(
                HttpRequest.POST(STATUSES, new DogStatusDto(null, name)),
                DogStatusDto.class);

        assertEquals(HttpStatus.CONFLICT,
                statusOf(HttpRequest.POST(
                        STATUSES, new DogStatusDto(null, name))));
    }

    @Test
    void updateToAnotherStatusNameReturns409() {
        DogStatusDto first = client.retrieve(
                HttpRequest.POST(STATUSES,
                        new DogStatusDto(null, "First " + token())),
                DogStatusDto.class);

        DogStatusDto second = client.retrieve(
                HttpRequest.POST(STATUSES,
                        new DogStatusDto(null, "Second " + token())),
                DogStatusDto.class);

        assertEquals(HttpStatus.CONFLICT,
                statusOf(HttpRequest.PUT(
                        STATUSES + "/" + second.id(),
                        new DogStatusDto(null, first.name()))));
    }

    @Test
    void updateKeepingOwnNameSucceeds() {
        DogStatusDto created = client.retrieve(
                HttpRequest.POST(STATUSES,
                        new DogStatusDto(null, "Own " + token())),
                DogStatusDto.class);

        DogStatusDto updated = client.retrieve(
                HttpRequest.PUT(
                        STATUSES + "/" + created.id(),
                        new DogStatusDto(null, created.name())),
                DogStatusDto.class);

        assertEquals(created.name(), updated.name());
    }

    private HttpStatus statusOf(HttpRequest<?> request) {
        try {
            return client.exchange(request).getStatus();
        } catch (HttpClientResponseException e) {
            return e.getStatus();
        }
    }

    private static String token() {
        return "zs" + UUID.randomUUID().toString().replace("-", "").substring(0, 10);
    }
}
