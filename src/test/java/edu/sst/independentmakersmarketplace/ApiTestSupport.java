package edu.sst.independentmakersmarketplace;

import com.jayway.jsonpath.JsonPath;
import edu.sst.independentmakersmarketplace.repository.ProductRepository;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
abstract class ApiTestSupport {

    @Autowired
    MockMvc mvc;

    @Autowired
    ProductRepository products;

    @MockitoSpyBean
    SellerProfileRepository profiles;

    @BeforeEach
    void emptyDatabase() {
        products.deleteAll();
        profiles.deleteAll();
    }

    ResultActions send(HttpMethod method, String path, String json) throws Exception {
        return mvc.perform(request(method, path).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    ResultActions fetch(String path, Object... variables) throws Exception {
        return mvc.perform(get(path, variables));
    }

    void expectPage(ResultActions result, int count, int page, int size, int total, int pages,
                    boolean first, boolean last) throws Exception {
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(7))
                .andExpect(jsonPath("$.content.length()").value(count))
                .andExpect(jsonPath("$.page").value(page))
                .andExpect(jsonPath("$.size").value(size))
                .andExpect(jsonPath("$.totalElements").value(total))
                .andExpect(jsonPath("$.totalPages").value(pages))
                .andExpect(jsonPath("$.first").value(first))
                .andExpect(jsonPath("$.last").value(last));
    }

    void expectError(ResultActions result, int status, String path, String... fields) throws Exception {
        result.andExpect(status().is(status))
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$.status").value(status))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.path").value(path))
                .andExpect(jsonPath("$.errors.length()").value(fields.length));
        for (String field : fields) {
            result.andExpect(jsonPath("$.errors['" + field + "']").isNotEmpty());
        }
    }

    long createProfile(String shopName, String email, String tags) throws Exception {
        return idOf(send(HttpMethod.POST, "/api/profiles", profileJson(shopName, email, tags)));
    }

    long createListing(String name, String tags, long ownerId) throws Exception {
        return idOf(send(HttpMethod.POST, "/api/listings", listingJson(name, tags, ownerId)));
    }

    static String profileJson(String shopName, String email, String tags) {
        return """
                {"shopName": "%s", "email": "%s", "description": "Handmade things", "tags": %s}
                """.formatted(shopName, email, tags);
    }

    static String listingJson(String name, String tags, Object ownerId) {
        return """
                {"name": "%s", "description": "Handmade item", "tags": %s, "ownerId": %s}
                """.formatted(name, tags, ownerId);
    }

    static String body(ResultActions result) throws Exception {
        return result.andReturn().getResponse().getContentAsString();
    }

    private static long idOf(ResultActions result) throws Exception {
        return ((Number) JsonPath.read(body(result.andExpect(status().isCreated())), "$.id")).longValue();
    }
}
