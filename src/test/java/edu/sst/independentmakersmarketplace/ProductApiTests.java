package edu.sst.independentmakersmarketplace;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpMethod;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.http.HttpMethod.PATCH;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.http.HttpMethod.PUT;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ProductApiTests extends ApiTestSupport {

    private static final String PATH = "/api/listings";

    private long owner;

    @BeforeEach
    void createOwner() throws Exception {
        owner = createProfile("Clay Studio", "clay@example.test", "[\"ceramics\"]");
    }

    @Test
    void createsAndReplacesListing() throws Exception {
        send(POST, PATH, listingJson(" Tea mug ", "[\"Drinkware\"]", owner))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.length()").value(8))
                .andExpect(jsonPath("$.name").value("Tea mug"))
                .andExpect(jsonPath("$.tags[0]").value("drinkware"))
                .andExpect(jsonPath("$.ownerId").value(owner))
                .andExpect(jsonPath("$.ownerShopName").value("Clay Studio"));

        long id = createListing("Plate", "[\"tableware\"]", owner);
        long other = createProfile("Loom House", "loom@example.test", "[]");
        send(PUT, PATH + "/" + id, listingJson("Bowl", "[]", other))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Bowl"))
                .andExpect(jsonPath("$.tags.length()").value(0))
                .andExpect(jsonPath("$.ownerId").value(other));
    }

    @ParameterizedTest
    @ValueSource(strings = {"POST", "PUT"})
    void createAndReplaceRequireEveryField(String method) throws Exception {
        long id = createListing("Tea mug", "[]", owner);
        String path = method.equals("POST") ? PATH : PATH + "/" + id;
        HttpMethod http = HttpMethod.valueOf(method);
        String before = body(fetch(PATH));

        expectError(send(http, path, "{}"), 400, path, "name", "description", "tags", "ownerId");
        expectError(send(http, path, listingJson("m", "[\"\"]", 0)), 400, path, "name", "tags[0]", "ownerId");
        for (String ownerId : new String[]{"\"abc\"", "\"1\"", "\"\"", "1.5", "true"}) {
            expectError(send(http, path, listingJson("Mug", "[]", ownerId)), 400, path, "ownerId");
        }
        expectError(send(http, path, listingJson("Mug", "[]", 999999)), 404, path);

        assertEquals(before, body(fetch(PATH)));
    }

    @ParameterizedTest
    @CsvSource({"name,'\"\"'", "description,'\"four\"'", "tags,'\"x\"'", "ownerId,-1", "ownerId,'\"\"'"})
    void patchRejectsNullAndInvalidValues(String field, String invalid) throws Exception {
        long id = createListing("Tea mug", "[\"drinkware\"]", owner);
        String path = PATH + "/" + id;
        String before = body(fetch(path));

        expectError(send(PATCH, path, "{\"" + field + "\": null}"), 400, path, field);
        expectError(send(PATCH, path, "{\"" + field + "\": " + invalid + "}"), 400, path, field);
        expectError(send(PATCH, path, "{\"name\": \"Changed\", \"ownerId\": 999999}"), 404, path);

        assertEquals(before, body(fetch(path)));
    }

    @Test
    void patchPreservesOmittedFieldsAndClearsTags() throws Exception {
        long id = createListing("Tea mug", "[\"drinkware\"]", owner);
        String path = PATH + "/" + id;
        String before = body(fetch(path));

        send(PATCH, path, "{}").andExpect(status().isOk());
        assertEquals(before, body(fetch(path)));

        send(PATCH, path, "{\"tags\": []}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tags.length()").value(0))
                .andExpect(jsonPath("$.name").value("Tea mug"))
                .andExpect(jsonPath("$.description").value("Handmade item"))
                .andExpect(jsonPath("$.ownerId").value(owner));
    }

    @Test
    void missingResourcesAreNotFound() throws Exception {
        String path = PATH + "/999999";
        expectError(fetch(path), 404, path);
        expectError(send(PUT, path, listingJson("Mug", "[]", owner)), 404, path);
        expectError(send(PATCH, path, "{}"), 404, path);
        expectError(fetch(PATH + "/by-owner/999999"), 404, PATH + "/by-owner/999999");
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "abc"})
    void invalidIdIsBadRequest(String id) throws Exception {
        String path = PATH + "/" + id;
        expectError(fetch(path), 400, path, "id");
        expectError(send(PUT, path, listingJson("Mug", "[]", owner)), 400, path, "id");
        expectError(send(PATCH, path, "{}"), 400, path, "id");
        expectError(fetch(PATH + "/by-owner/" + id), 400, PATH + "/by-owner/" + id, "ownerId");
    }

    @ParameterizedTest
    @CsvSource({"page=-1,page", "page=x,page", "size=0,size", "size=101,size"})
    void invalidPagingIsBadRequest(String query, String field) throws Exception {
        String byOwner = PATH + "/by-owner/" + owner;
        expectError(fetch(PATH + "?" + query), 400, PATH, field);
        expectError(fetch(PATH + "/search?tag=a&" + query), 400, PATH + "/search", field);
        expectError(fetch(byOwner + "?" + query), 400, byOwner, field);
    }

    @Test
    void paginatesEveryCollection() throws Exception {
        String search = PATH + "/search?tag=ceramics";
        String byOwner = PATH + "/by-owner/" + owner;
        for (String path : new String[]{PATH, search, byOwner}) {
            expectPage(fetch(path), 0, 0, 10, 0, 0, true, true);
        }

        long other = createProfile("Loom House", "loom@example.test", "[]");
        long first = createListing("Item 0", "[\"ceramics\", \"glass\"]", owner);
        for (int i = 1; i < 12; i++) {
            createListing("Item " + i, i < 5 ? "[\"ceramics\"]" : "[\"wood\"]", i < 7 ? owner : other);
        }

        expectPage(fetch(PATH), 10, 0, 10, 12, 2, true, false);
        expectPage(fetch(PATH + "?page=1"), 2, 1, 10, 12, 2, false, true);
        expectPage(fetch(search + "&size=2").andExpect(jsonPath("$.content[0].id").value(first)),
                2, 0, 2, 5, 3, true, false);
        expectPage(fetch(search + "&size=2&page=7"), 0, 7, 2, 5, 3, false, true);
        expectPage(fetch(byOwner + "?size=3").andExpect(jsonPath("$.content[0].id").value(first)),
                3, 0, 3, 7, 3, true, false);
        expectPage(fetch(byOwner + "?size=3&page=2"), 1, 2, 3, 7, 3, false, true);
        expectPage(fetch(byOwner + "?size=100&page=2147483647"), 0, 2147483647, 100, 7, 1, false, true);
    }

    @Test
    void searchRequiresValidTag() throws Exception {
        String path = PATH + "/search";
        expectError(fetch(path), 400, path, "tag");
        expectError(fetch(path + "?tag={tag}", "  "), 400, path, "tag");
        expectError(fetch(path + "?tag=" + "t".repeat(41)), 400, path, "tag");
    }
}
