package com.example.dogs;

import com.example.dogs.reference.dto.LeavingReasonDto;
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

@MicronautTest
class LeavingReasonApiTest {

    private static final String LEAVING_REASONS = "/api/dogs/leaving-reasons";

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
        HttpResponse<LeavingReasonDto> response = client.exchange(
                HttpRequest.POST(LEAVING_REASONS,
                        new LeavingReasonDto(null, "Reason " + token())),
                LeavingReasonDto.class);

        assertEquals(HttpStatus.CREATED, response.getStatus());
        assertEquals(LEAVING_REASONS + "/" + response.body().id(),
                response.getHeaders().get("Location"));
    }

    @Test
    void blankNameReturns400() {
        assertEquals(HttpStatus.BAD_REQUEST,
                statusOf(HttpRequest.POST(LEAVING_REASONS,
                        new LeavingReasonDto(null, ""))));
    }

    @Test
    void unknownLeavingReasonReturns404() {
        assertEquals(HttpStatus.NOT_FOUND,
                statusOf(HttpRequest.GET(
                        LEAVING_REASONS + "/" + UUID.randomUUID())));
    }

    @Test
    void updateChangesName() {
        LeavingReasonDto created = client.retrieve(
                HttpRequest.POST(LEAVING_REASONS,
                        new LeavingReasonDto(null, "Old " + token())),
                LeavingReasonDto.class);

        String newName = "New " + token();
        LeavingReasonDto updated = client.retrieve(
                HttpRequest.PUT(LEAVING_REASONS + "/" + created.id(),
                        new LeavingReasonDto(null, newName)),
                LeavingReasonDto.class);

        assertEquals(newName, updated.name());
    }

    @Test
    @SuppressWarnings("unchecked")
    void softDeleteHidesLeavingReason() {
        LeavingReasonDto created = client.retrieve(
                HttpRequest.POST(LEAVING_REASONS,
                        new LeavingReasonDto(null, "Temp " + token())),
                LeavingReasonDto.class);
        String path = LEAVING_REASONS + "/" + created.id();

        assertEquals(HttpStatus.NO_CONTENT,
                client.exchange(HttpRequest.DELETE(path)).getStatus());
        assertEquals(HttpStatus.NOT_FOUND, statusOf(HttpRequest.GET(path)));

        Map<String, Object> page = client.retrieve(
                HttpRequest.GET(LEAVING_REASONS), Map.class);
        List<Map<String, Object>> leavingReasons =
                (List<Map<String, Object>>) page.get("content");
        assertFalse(leavingReasons.stream()
                .anyMatch(reason -> created.id().toString()
                        .equals(reason.get("id").toString())));
    }

    @Test
    void duplicateNameReturns409() {
        String name = "Reason " + token();

        client.retrieve(
                HttpRequest.POST(LEAVING_REASONS, new LeavingReasonDto(null, name)),
                LeavingReasonDto.class);

        assertEquals(HttpStatus.CONFLICT,
                statusOf(HttpRequest.POST(
                        LEAVING_REASONS, new LeavingReasonDto(null, name))));
    }

    @Test
    void updateToAnotherLeavingReasonNameReturns409() {
        LeavingReasonDto first = client.retrieve(
                HttpRequest.POST(LEAVING_REASONS,
                        new LeavingReasonDto(null, "First " + token())),
                LeavingReasonDto.class);

        LeavingReasonDto second = client.retrieve(
                HttpRequest.POST(LEAVING_REASONS,
                        new LeavingReasonDto(null, "Second " + token())),
                LeavingReasonDto.class);

        assertEquals(HttpStatus.CONFLICT,
                statusOf(HttpRequest.PUT(
                        LEAVING_REASONS + "/" + second.id(),
                        new LeavingReasonDto(null, first.name()))));
    }

    @Test
    void updateKeepingOwnNameSucceeds() {
        LeavingReasonDto created = client.retrieve(
                HttpRequest.POST(LEAVING_REASONS,
                        new LeavingReasonDto(null, "Own " + token())),
                LeavingReasonDto.class);

        LeavingReasonDto updated = client.retrieve(
                HttpRequest.PUT(
                        LEAVING_REASONS + "/" + created.id(),
                        new LeavingReasonDto(null, created.name())),
                LeavingReasonDto.class);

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
