package edu.cbu.swe.nook.api;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import edu.cbu.swe.nook.support.IntegrationTestBase;
import org.junit.jupiter.api.Test;

/** The demo page and the health probe are reachable without signing in; the API is not. */
class StaticPageIT extends IntegrationTestBase {

    @Test
    void demoPageIsPublic() throws Exception {
        mvc.perform(get("/index.html")).andExpect(status().isOk()).andExpect(content().string(containsString("Nook")));
        mvc.perform(get("/app.js")).andExpect(status().isOk());
    }

    @Test
    void healthIsPublicAndUp() throws Exception {
        mvc.perform(get("/actuator/health")).andExpect(status().isOk()).andExpect(content().string(containsString("UP")));
    }

    @Test
    void apiIsNotPublic() throws Exception {
        mvc.perform(get("/api/rooms")).andExpect(status().isUnauthorized());
    }
}
