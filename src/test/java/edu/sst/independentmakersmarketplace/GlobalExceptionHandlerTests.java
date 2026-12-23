package edu.sst.independentmakersmarketplace;

import edu.sst.independentmakersmarketplace.dto.SellerProfileResponse;
import edu.sst.independentmakersmarketplace.service.ProductService;
import edu.sst.independentmakersmarketplace.service.SellerProfileService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest
class GlobalExceptionHandlerTests {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    ProductService productService;

    @MockitoBean
    SellerProfileService sellerProfileService;

    @Test
    void unexpectedErrorIsSafe500() throws Exception {
        when(sellerProfileService.findById(1L)).thenThrow(new IllegalStateException("secret detail"));

        mvc.perform(get("/api/profiles/1"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().json("""
                        {"status": 500, "message": "Internal server error", "path": "/api/profiles/1", "errors": {}}
                        """));
    }

    @Test
    void frameworkErrorsKeepTheirStatus() throws Exception {
        when(sellerProfileService.findById(1L)).thenReturn(
                new SellerProfileResponse(1L, "Clay Studio", "clay@example.test", "Pottery", List.of(), null, null));

        mvc.perform(delete("/api/profiles"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().exists("Allow"))
                .andExpect(jsonPath("$.status").value(405));
        mvc.perform(post("/api/profiles").contentType(MediaType.TEXT_PLAIN).content("x"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.status").value(415));
        mvc.perform(get("/api/profiles/1").accept(MediaType.APPLICATION_PDF))
                .andExpect(status().isNotAcceptable())
                .andExpect(jsonPath("$.status").value(406));
        mvc.perform(get("/api/nothing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.path").value("/api/nothing"));
    }
}
