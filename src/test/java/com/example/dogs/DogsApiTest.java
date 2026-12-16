package com.example.dogs;

import com.example.dogs.dog.dto.DogRequest;
import com.example.dogs.dog.dto.DogResponse;
import com.example.dogs.supplier.dto.SupplierRequest;
import com.example.dogs.supplier.dto.SupplierResponse;
import io.micronaut.http.client.BlockingHttpClient;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.http.client.exceptions.HttpClientResponseException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import jakarta.inject.Inject;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@MicronautTest
class DogsApiTest {

    private static final String DOGS = "/api/dogs/dogs";
    private static final String SUPPLIERS = "/api/dogs/suppliers";

    private static final UUID IN_TRAINING = UUID.fromString("11111111-0000-0000-0000-000000000001");
    private static final UUID LEFT = UUID.fromString("11111111-0000-0000-0000-000000000004");
    private static final UUID TRANSFERRED = UUID.fromString("22222222-0000-0000-0000-000000000001");

    @Inject
    @Client("/")
    HttpClient httpClient;

    private BlockingHttpClient client;

    @BeforeEach
    void setUp() {
        client = httpClient.toBlocking();
    }

    @Test
    void createReturns201WithLocationAndResolveNames() {
        String supplierName = "Sup " + token();
        UUID supplierId = createSupplier(supplierName);

        HttpResponse<DogResponse> response = client.exchange(
                HttpRequest.POST(DOGS, dog(supplierId).build()), DogResponse.class);

        assertEquals(HttpStatus.CREATED, response.getStatus());
        DogResponse body = response.body();
        assertEquals(DOGS + "/" + body.id(), response.getHeaders().get("Location"));
        assertEquals(supplierName, body.supplierName());
        assertEquals("In Training", body.statusName());

    }

    @Test
    void blankNameReturns400() {
        UUID supplierId = createSupplier("Sup " + token());
        assertEquals(HttpStatus.BAD_REQUEST, statusOfPost(dog(supplierId).name("").build()));
    }

    @Test
    void duplicateBadgeReturns409() {
        UUID supplierId = createSupplier("Sup " + token());
        String badge = token();
        createDog(dog(supplierId).badgeId(badge).build());

        assertEquals(HttpStatus.CONFLICT, statusOfPost(dog(supplierId).badgeId(badge).build()));
    }

    @Test
    void acquiredBeforeBirthReturns400() {
        UUID supplierId = createSupplier("Sup " +token());
        DogRequest bad = dog(supplierId)
                .birthDate(LocalDate.of(2022, 1,1))
                .dateAcquired(LocalDate.of(2020, 1, 1))
                .build();

        assertEquals(HttpStatus.BAD_REQUEST, statusOfPost(bad));
    }

    @Test
    void leftWithoutLeavingDataReturns400() {
        UUID supplierId = createSupplier("Sup " +token());
        DogRequest bad = dog(supplierId)
                .statusId(LEFT).build();

        assertEquals(HttpStatus.BAD_REQUEST, statusOfPost(bad));
    }

    @Test
    void leavingDataWhenNotLeftReturns400() {
        UUID supplierId = createSupplier("Sup " + token());
        DogRequest bad = dog(supplierId)
                .leavingDate(LocalDate.of(2024, 1, 1))              // status is still In Training
                .build();

        assertEquals(HttpStatus.BAD_REQUEST, statusOfPost(bad));
    }

    @Test
    void leftWithLeavingDataIsAcceptedAndShowsReasonName() {
        UUID supplierId = createSupplier("Sup " + token());
        DogRequest ok = dog(supplierId)
                .statusId(LEFT)
                .leavingDate(LocalDate.of(2024, 5, 30))
                .leavingReasonId(TRANSFERRED)
                .build();

        DogResponse created = createDog(ok);

        assertEquals("Left", created.statusName());
        assertEquals("Transferred", created.leavingReasonName());
    }

    @Test
    void unknownSupplierReturns400() {
        DogRequest bad = dog(UUID.randomUUID()).build();

        assertEquals(HttpStatus.BAD_REQUEST, statusOfPost(bad));
    }

    @Test
    void unknownDogReturns404() {
        assertEquals(HttpStatus.NOT_FOUND,
                statusOf(HttpRequest.GET(DOGS + "/" + UUID.randomUUID())));
    }

    //Update and badge rules

    @Test
    void updateKeepingOwnBadgeSucceeds() {
        UUID supplierId = createSupplier("Sup " + token());
        String badge = token();
        DogResponse created = createDog(dog(supplierId).badgeId(badge).build());

        DogRequest renamed = dog(supplierId).badgeId(badge).name("Rex II").build();
        DogResponse updated = client.retrieve(
                HttpRequest.PUT(DOGS + "/" + created.id(), renamed), DogResponse.class);

        assertEquals("Rex II", updated.name());
    }

    @Test
    void updateToAnotherDogsBadgeReturns409() {
        UUID supplierId = createSupplier("Sup " + token());
        String firstBadge = token();
        createDog(dog(supplierId).badgeId(firstBadge).build());
        DogResponse second = createDog(dog(supplierId).build());

        DogRequest clash = dog(supplierId).badgeId(firstBadge).build();

        assertEquals(HttpStatus.CONFLICT,
                statusOf(HttpRequest.PUT(DOGS + "/" + second.id(), clash)));
    }

    //Soft delete

    @Test
    void softDeleteHidesDog() {
        UUID supplierId = createSupplier("Sup " + token());
        String nameToken = token();
        DogResponse created = createDog(dog(supplierId).name("Dog " + nameToken).build());
        String path = DOGS + "/" + created.id();

        assertTrue(idsIn(DOGS + "?filter=" + nameToken).contains(created.id().toString()));

        assertEquals(HttpStatus.NO_CONTENT, client.exchange(HttpRequest.DELETE(path)).getStatus());

        assertEquals(HttpStatus.NOT_FOUND, statusOf(HttpRequest.GET(path)));
        assertTrue(idsIn(DOGS + "?filter=" + nameToken).isEmpty());
        assertEquals(HttpStatus.NOT_FOUND, statusOf(HttpRequest.PUT(path, dog(supplierId).build())));
        assertEquals(HttpStatus.NOT_FOUND, statusOf(HttpRequest.DELETE(path)));
    }

    @Test
    void deletedDogsBadgeStaysReserved() {
        UUID supplierId = createSupplier("Sup " + token());
        String badge = token();
        DogResponse created = createDog(dog(supplierId).badgeId(badge).build());
        client.exchange(HttpRequest.DELETE(DOGS + "/" + created.id()));

        // audit rule: the badge of a deleted dog cannot be reused
        assertEquals(HttpStatus.CONFLICT, statusOfPost(dog(supplierId).badgeId(badge).build()));
    }

    //Filter and pagination

    @Test
    void filterMatchesName() {
        UUID supplierId = createSupplier("Sup " + token());
        String nameToken = token();
        DogResponse match = createDog(dog(supplierId).name("Dog " + nameToken).build());
        DogResponse other = createDog(dog(supplierId).name("Other " + token()).build());

        List<String> ids = idsIn(DOGS + "?filter=" + nameToken);

        assertTrue(ids.contains(match.id().toString()));
        assertFalse(ids.contains(other.id().toString()));
    }

    @Test
    void filterMatchesBreedCaseInsensitively() {
        UUID supplierId = createSupplier("Sup " + token());
        String breedToken = token();
        DogResponse match = createDog(dog(supplierId).breed("Breed " + breedToken).build());

        List<String> ids = idsIn(DOGS + "?filter=" + breedToken.toUpperCase());

        assertTrue(ids.contains(match.id().toString()));
    }

    @Test
    void filterMatchesSupplierName() {
        String supplierToken = token();
        UUID matchingSupplier = createSupplier("Kennels " + supplierToken);
        UUID otherSupplier = createSupplier("Sup " + token());
        DogResponse match = createDog(dog(matchingSupplier).build());
        DogResponse other = createDog(dog(otherSupplier).build());

        List<String> ids = idsIn(DOGS + "?filter=" + supplierToken);

        assertTrue(ids.contains(match.id().toString()));
        assertFalse(ids.contains(other.id().toString()));
    }

    @Test
    void filterWithNoMatchReturnsEmptyPage() {
        assertTrue(idsIn(DOGS + "?filter=" + token()).isEmpty());
    }

    @Test
    @SuppressWarnings("unchecked")
    void paginationReturnsRequestedPageSizeAndTotal() {
        UUID supplierId = createSupplier("Sup " + token());
        String breedToken = token();
        for (int i = 0; i < 3; i++) {
            createDog(dog(supplierId).breed("Breed " + breedToken).build());
        }

        Map<String, Object> firstPage = client.retrieve(
                HttpRequest.GET(DOGS + "?filter=" + breedToken + "&page=0&size=2"), Map.class);
        Map<String, Object> secondPage = client.retrieve(
                HttpRequest.GET(DOGS + "?filter=" + breedToken + "&page=1&size=2"), Map.class);

        assertEquals(2, ((List<?>) firstPage.get("content")).size());
        assertEquals(1, ((List<?>) secondPage.get("content")).size());
        assertEquals(3, ((Number) firstPage.get("totalSize")).intValue());
    }

    @Test
    @SuppressWarnings("unchecked")
    void nativeDogSearchUsesStableDefaultOrdering() {
        UUID supplierId = createSupplier("Sup " + token());
        String breedToken = token();
        List<String> expectedNames = List.of(
                "Sort A " + token(),
                "Sort M " + token(),
                "Sort Z " + token());
        for (String name : expectedNames) {
            createDog(dog(supplierId).name(name).breed("Breed " + breedToken).build());
        }

        Map<String, Object> page = client.retrieve(
                HttpRequest.GET(DOGS + "?filter=" + breedToken + "&page=0&size=10"),
                Map.class);
        List<Map<String, Object>> content =
                (List<Map<String, Object>>) page.get("content");
        List<String> actualNames = content.stream()
                .map(item -> item.get("name").toString())
                .filter(expectedNames::contains)
                .toList();

        assertEquals(expectedNames.stream().sorted().toList(), actualNames);
    }

    @Test
    void getReturnsDogWithResolvedNames() {
        String supplierName = "Sup " + token();
        UUID supplierId = createSupplier(supplierName);
        DogResponse created = createDog(dog(supplierId).build());

        DogResponse fetched = client.retrieve(
                HttpRequest.GET(DOGS + "/" + created.id()), DogResponse.class);

        assertEquals(created.id(), fetched.id());
        assertEquals(supplierName, fetched.supplierName());
    }

    @Test
    void unknownStatusReturns400() {
        UUID supplierId = createSupplier("Sup " + token());
        DogRequest bad = dog(supplierId).statusId(UUID.randomUUID()).build();

        assertEquals(HttpStatus.BAD_REQUEST, statusOfPost(bad));
    }

    @Test
    void leavingDateBeforeAcquiredReturns400() {
        UUID supplierId = createSupplier("Sup " + token());
        DogRequest bad = dog(supplierId)
                .statusId(LEFT)
                .leavingDate(LocalDate.of(2019, 1, 1))     // acquired is 2021-01-01
                .leavingReasonId(TRANSFERRED)
                .build();

        assertEquals(HttpStatus.BAD_REQUEST, statusOfPost(bad));
    }

    @Test
    void deletedSupplierCannotBeUsedForNewDog() {
        UUID supplierId = createSupplier("Sup " + token());
        client.exchange(HttpRequest.DELETE(SUPPLIERS + "/" + supplierId));

        assertEquals(HttpStatus.BAD_REQUEST, statusOfPost(dog(supplierId).build()));
    }


    private UUID createSupplier(String name) {
        return client.retrieve(
                HttpRequest.POST(SUPPLIERS, new SupplierRequest(name)),
                SupplierResponse.class).id();
    }

    private DogResponse createDog(DogRequest request) {
        return client.retrieve(HttpRequest.POST(DOGS, request), DogResponse.class);
    }

    private static DogBuilder dog(UUID supplierId) {
        return new DogBuilder(supplierId);
    }

    private HttpStatus statusOfPost(DogRequest request) {
        return statusOf(HttpRequest.POST(DOGS, request));
    }

    private HttpStatus statusOf(HttpRequest<?> request) {
        try {
            return client.exchange(request).getStatus();
        } catch (HttpClientResponseException e) {
            return e.getStatus();
        }
    }

    @SuppressWarnings("unchecked")
    private List<String> idsIn(String url) {
        Map<String, Object> page = client.retrieve(HttpRequest.GET(url), Map.class);
        List<Map<String, Object>> content = (List<Map<String, Object>>) page.get("content");
        return content.stream().map(item -> item.get("id").toString()).toList();
    }

    private static String token() {
        return "zq" + UUID.randomUUID().toString().replace("-", "").substring(0, 10);
    }

    private static class DogBuilder {
        private String name = "Rex";
        private String breed = "German Shepherd";
        private final UUID supplierId;
        private String badgeId = token();          // random, so tests never clash
        private String gender = "Female";
        private LocalDate birthDate = LocalDate.of(2020, 1, 1);
        private LocalDate dateAcquired = LocalDate.of(2021, 1, 1);
        private UUID statusId = IN_TRAINING;
        private LocalDate leavingDate;
        private UUID leavingReasonId;

        DogBuilder(UUID supplierId) { this.supplierId = supplierId; }

        DogBuilder name(String v) { this.name = v; return this; }
        DogBuilder breed(String v) { this.breed = v; return this; }
        DogBuilder badgeId(String v) { this.badgeId = v; return this; }
        DogBuilder birthDate(LocalDate v) { this.birthDate = v; return this; }
        DogBuilder dateAcquired(LocalDate v) { this.dateAcquired = v; return this; }
        DogBuilder statusId(UUID v) { this.statusId = v; return this; }
        DogBuilder leavingDate(LocalDate v) { this.leavingDate = v; return this; }
        DogBuilder leavingReasonId(UUID v) { this.leavingReasonId = v; return this; }

        DogRequest build() {
            return new DogRequest(name, breed, supplierId, badgeId, gender, birthDate,
                    dateAcquired, statusId, leavingDate, leavingReasonId, null);
        }
    }
}
