package com.example.dogs;

import com.example.dogs.reference.dto.KennellingCharacteristicDto;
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
class KennellingCharacteristicApiTest {

    private static final String CHARACTERISTICS =
            "/api/dogs/kennelling-characteristics";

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
        HttpResponse<KennellingCharacteristicDto> response = client.exchange(
                HttpRequest.POST(CHARACTERISTICS,
                        new KennellingCharacteristicDto(
                                null, "Characteristic " + token())),
                KennellingCharacteristicDto.class);

        assertEquals(HttpStatus.CREATED, response.getStatus());
        assertEquals(CHARACTERISTICS + "/" + response.body().id(),
                response.getHeaders().get("Location"));
    }

    @Test
    void blankDescriptionReturns400() {
        assertEquals(HttpStatus.BAD_REQUEST,
                statusOf(HttpRequest.POST(CHARACTERISTICS,
                        new KennellingCharacteristicDto(null, ""))));
    }

    @Test
    void unknownCharacteristicReturns404() {
        assertEquals(HttpStatus.NOT_FOUND,
                statusOf(HttpRequest.GET(
                        CHARACTERISTICS + "/" + UUID.randomUUID())));
    }

    @Test
    void updateChangesDescription() {
        KennellingCharacteristicDto created = client.retrieve(
                HttpRequest.POST(CHARACTERISTICS,
                        new KennellingCharacteristicDto(
                                null, "Old " + token())),
                KennellingCharacteristicDto.class);

        String newDescription = "New " + token();
        KennellingCharacteristicDto updated = client.retrieve(
                HttpRequest.PUT(CHARACTERISTICS + "/" + created.id(),
                        new KennellingCharacteristicDto(
                                null, newDescription)),
                KennellingCharacteristicDto.class);

        assertEquals(newDescription, updated.description());
    }

    @Test
    @SuppressWarnings("unchecked")
    void softDeleteHidesCharacteristic() {
        KennellingCharacteristicDto created = client.retrieve(
                HttpRequest.POST(CHARACTERISTICS,
                        new KennellingCharacteristicDto(
                                null, "Temp " + token())),
                KennellingCharacteristicDto.class);
        String path = CHARACTERISTICS + "/" + created.id();

        assertEquals(HttpStatus.NO_CONTENT,
                client.exchange(HttpRequest.DELETE(path)).getStatus());
        assertEquals(HttpStatus.NOT_FOUND,
                statusOf(HttpRequest.GET(path)));

        Map<String, Object> page = client.retrieve(
                HttpRequest.GET(CHARACTERISTICS), Map.class);
        List<Map<String, Object>> characteristics =
                (List<Map<String, Object>>) page.get("content");
        assertFalse(characteristics.stream()
                .anyMatch(characteristic -> created.id().toString()
                        .equals(characteristic.get("id").toString())));
    }

    @Test
    void duplicateDescriptionReturns409() {
        String description = "Characteristic " + token();

        client.retrieve(
                HttpRequest.POST(CHARACTERISTICS,
                        new KennellingCharacteristicDto(null, description)),
                KennellingCharacteristicDto.class);

        assertEquals(HttpStatus.CONFLICT,
                statusOf(HttpRequest.POST(
                        CHARACTERISTICS,
                        new KennellingCharacteristicDto(null, description))));
    }

    @Test
    void updateToAnotherDescriptionReturns409() {
        KennellingCharacteristicDto first = client.retrieve(
                HttpRequest.POST(CHARACTERISTICS,
                        new KennellingCharacteristicDto(null, "First " + token())),
                KennellingCharacteristicDto.class);

        KennellingCharacteristicDto second = client.retrieve(
                HttpRequest.POST(CHARACTERISTICS,
                        new KennellingCharacteristicDto(null, "Second " + token())),
                KennellingCharacteristicDto.class);

        assertEquals(HttpStatus.CONFLICT,
                statusOf(HttpRequest.PUT(
                        CHARACTERISTICS + "/" + second.id(),
                        new KennellingCharacteristicDto(
                                null, first.description()))));
    }

    @Test
    void updateKeepingOwnDescriptionSucceeds() {
        KennellingCharacteristicDto created = client.retrieve(
                HttpRequest.POST(CHARACTERISTICS,
                        new KennellingCharacteristicDto(null, "Own " + token())),
                KennellingCharacteristicDto.class);

        KennellingCharacteristicDto updated = client.retrieve(
                HttpRequest.PUT(
                        CHARACTERISTICS + "/" + created.id(),
                        new KennellingCharacteristicDto(
                                null, created.description())),
                KennellingCharacteristicDto.class);

        assertEquals(created.description(), updated.description());
    }

    private HttpStatus statusOf(HttpRequest<?> request) {
        try {
            return client.exchange(request).getStatus();
        } catch (HttpClientResponseException e) {
            return e.getStatus();
        }
    }

    private static String token() {
        return "zk" + UUID.randomUUID().toString()
                .replace("-", "").substring(0, 10);
    }
}
