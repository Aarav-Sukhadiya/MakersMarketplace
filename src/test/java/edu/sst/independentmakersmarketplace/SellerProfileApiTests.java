package edu.sst.independentmakersmarketplace;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpMethod;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.springframework.http.HttpMethod.PATCH;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.http.HttpMethod.PUT;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SellerProfileApiTests extends ApiTestSupport {

    private static final String PATH = "/api/profiles";

    @Test
    void createsTrimmedProfile() throws Exception {
        send(POST, PATH, profileJson("  Clay Studio ", " Clay@Example.test ", "[\" Ceramics \", \"ceramics\"]"))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.length()").value(7))
                .andExpect(jsonPath("$.shopName").value("Clay Studio"))
                .andExpect(jsonPath("$.email").value("clay@example.test"))
                .andExpect(jsonPath("$.tags.length()").value(1))
                .andExpect(jsonPath("$.tags[0]").value("ceramics"));
    }

    @Test
    void acceptsBoundaryLengths() throws Exception {
        for (int length : new int[]{2, 100}) {
            createProfile("n".repeat(length), "len" + length + "@example.test", "[\"" + "t".repeat(40) + "\"]");
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"POST", "PUT"})
    void createAndReplaceRequireEveryField(String method) throws Exception {
        long id = createProfile("Clay Studio", "clay@example.test", "[]");
        String path = method.equals("POST") ? PATH : PATH + "/" + id;
        HttpMethod http = HttpMethod.valueOf(method);
        String before = body(fetch(PATH));

        expectError(send(http, path, "{}"), 400, path, "shopName", "email", "description", "tags");
        expectError(send(http, path, profileJson(" n ", "nope", "[]")), 400, path, "shopName", "email");
        expectError(send(http, path, profileJson("n".repeat(101), "a@b.test", "[\"ok\", \" \"]")), 400, path,
                "shopName", "tags[1]");
        expectError(send(http, path, profileJson("Shop", "a@b.test", "[null, \"" + "t".repeat(41) + "\"]")), 400, path,
                "tags[0]", "tags[1]");
        expectError(send(http, path, profileJson("Shop", "a@b.test", "[" + "\"t\",".repeat(10) + "\"t\"]")), 400, path,
                "tags");

        assertEquals(before, body(fetch(PATH)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"shopName", "email", "description", "tags"})
    void patchRejectsExplicitNullAndBlank(String field) throws Exception {
        long id = createProfile("Clay Studio", "clay@example.test", "[\"ceramics\"]");
        String path = PATH + "/" + id;
        String before = body(fetch(path));

        expectError(send(PATCH, path, "{\"" + field + "\": null}"), 400, path, field);
        if (field.equals("tags")) {
            expectError(send(PATCH, path, "{\"tags\": [\"ok\", \" \"]}"), 400, path, "tags[1]");
        } else {
            expectError(send(PATCH, path, "{\"" + field + "\": \"  \"}"), 400, path, field);
        }

        assertEquals(before, body(fetch(path)));
    }

    @Test
    void patchPreservesOmittedFieldsAndClearsTags() throws Exception {
        long id = createProfile("Clay Studio", "clay@example.test", "[\"ceramics\"]");
        String path = PATH + "/" + id;
        String before = body(fetch(path));

        send(PATCH, path, "{}").andExpect(status().isOk());
        assertEquals(before, body(fetch(path)));

        send(PATCH, path, "{\"tags\": []}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tags.length()").value(0))
                .andExpect(jsonPath("$.shopName").value("Clay Studio"))
                .andExpect(jsonPath("$.email").value("clay@example.test"))
                .andExpect(jsonPath("$.description").value("Handmade things"));
    }

    @Test
    void replacesProfile() throws Exception {
        long id = createProfile("Clay Studio", "clay@example.test", "[\"ceramics\"]");
        send(PUT, PATH + "/" + id, profileJson("Loom House", "clay@example.test", "[]"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shopName").value("Loom House"))
                .andExpect(jsonPath("$.tags.length()").value(0));
    }

    @Test
    void duplicateEmailIsConflict() throws Exception {
        createProfile("Clay Studio", "clay@example.test", "[]");
        long other = createProfile("Loom House", "loom@example.test", "[]");
        String path = PATH + "/" + other;
        String before = body(fetch(PATH));

        expectError(send(POST, PATH, profileJson("Copy", "CLAY@example.test", "[]")), 409, PATH);
        expectError(send(PUT, path, profileJson("Copy", "clay@example.test", "[]")), 409, path);
        expectError(send(PATCH, path, "{\"email\": \"clay@example.test\"}"), 409, path);

        doReturn(Optional.empty()).when(profiles).findByEmailIgnoreCase(anyString());
        expectError(send(POST, PATH, profileJson("Copy", "clay@example.test", "[]")), 409, PATH);
        expectError(send(PATCH, path, "{\"email\": \"clay@example.test\"}"), 409, path);

        assertEquals(before, body(fetch(PATH)));
    }

    @Test
    void missingProfileIsNotFound() throws Exception {
        String path = PATH + "/999999";
        expectError(fetch(path), 404, path);
        expectError(send(PUT, path, profileJson("Shop", "a@b.test", "[]")), 404, path);
        expectError(send(PATCH, path, "{}"), 404, path);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "abc", "99999999999999999999"})
    void invalidIdIsBadRequest(String id) throws Exception {
        String path = PATH + "/" + id;
        expectError(fetch(path), 400, path, "id");
        expectError(send(PUT, path, profileJson("Shop", "a@b.test", "[]")), 400, path, "id");
        expectError(send(PATCH, path, "{}"), 400, path, "id");
    }

    @ParameterizedTest
    @CsvSource({"page=-1,page", "page=x,page", "size=0,size", "size=101,size", "size=x,size"})
    void invalidPagingIsBadRequest(String query, String field) throws Exception {
        expectError(fetch(PATH + "?" + query), 400, PATH, field);
        expectError(fetch(PATH + "/search?tag=a&" + query), 400, PATH + "/search", field);
    }

    @Test
    void paginatesFindAllAndSearch() throws Exception {
        expectPage(fetch(PATH), 0, 0, 10, 0, 0, true, true);
        expectPage(fetch(PATH + "?page=4"), 0, 4, 10, 0, 0, true, true);

        long first = createProfile("Shop 0", "shop0@example.test", "[\"ceramics\", \"glass\"]");
        for (int i = 1; i < 12; i++) {
            createProfile("Shop " + i, "shop" + i + "@example.test", i < 5 ? "[\"Ceramics\"]" : "[\"wood\"]");
        }

        expectPage(fetch(PATH).andExpect(jsonPath("$.content[0].id").value(first)), 10, 0, 10, 12, 2, true, false);
        expectPage(fetch(PATH + "?page=1"), 2, 1, 10, 12, 2, false, true);
        expectPage(fetch(PATH + "?page=1&size=5"), 5, 1, 5, 12, 3, false, false);
        expectPage(fetch(PATH + "?page=9&size=100"), 0, 9, 100, 12, 1, false, true);
        expectPage(fetch(PATH + "?page=2147483647&size=100"), 0, 2147483647, 100, 12, 1, false, true);

        String search = PATH + "/search?tag=";
        expectPage(fetch(search + "CERAMICS&size=2").andExpect(jsonPath("$.content[0].id").value(first)),
                2, 0, 2, 5, 3, true, false);
        expectPage(fetch(search + "ceramics&size=2&page=2"), 1, 2, 2, 5, 3, false, true);
        expectPage(fetch(search + "ceram"), 0, 0, 10, 0, 0, true, true);
        expectPage(fetch(PATH + "/search?tag={tag}", "  ceramics "), 5, 0, 10, 5, 1, true, true);
    }

    @Test
    void searchRequiresValidTag() throws Exception {
        String path = PATH + "/search";
        expectError(fetch(path), 400, path, "tag");
        expectError(fetch(path + "?tag="), 400, path, "tag");
        expectError(fetch(path + "?tag={tag}", "   "), 400, path, "tag");
        expectError(fetch(path + "?tag=" + "t".repeat(41)), 400, path, "tag");
        fetch(path + "?tag={tag}", " " + "t".repeat(40) + " ").andExpect(status().isOk());
    }

    @Test
    void malformedBodyIsBadRequest() throws Exception {
        expectError(send(POST, PATH, "{\"shopName\": "), 400, PATH);
        expectError(send(POST, PATH, ""), 400, PATH);
        expectError(send(POST, PATH, "null"), 400, PATH);
        expectError(send(POST, PATH, "{\"tags\": \"ceramics\"}"), 400, PATH, "tags");
    }
}
