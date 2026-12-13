package edu.cbu.swe.nook.support;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.jayway.jsonpath.JsonPath;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

/** Small helper so integration tests read like the API calls they make. All users share the demo password. */
public record ApiClient(MockMvc mvc) {

    public static final String PASSWORD = "nook-demo";

    public ResultActions book(String user, String room, String start, String end) throws Exception {
        String body = """
                {"roomCode":"%s","start":"%s","end":"%s"}""".formatted(room, start, end);
        return mvc.perform(post("/api/reservations").with(httpBasic(user, PASSWORD))
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    public long bookId(String user, String room, String start, String end) throws Exception {
        String json = book(user, room, start, end).andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(json, "$.id")).longValue();
    }

    public ResultActions cancel(String user, long id) throws Exception {
        return mvc.perform(post("/api/reservations/{id}/cancel", id).with(httpBasic(user, PASSWORD)));
    }

    public ResultActions cancel(String user, long id, String reason) throws Exception {
        return postJson(user, "/api/reservations/" + id + "/cancel", "{\"reason\":\"" + reason + "\"}");
    }

    public ResultActions endNow(String user, long id) throws Exception {
        return mvc.perform(post("/api/reservations/{id}/end-now", id).with(httpBasic(user, PASSWORD)));
    }

    public ResultActions get(String user, String url, Object... vars) throws Exception {
        return mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get(url, vars)
                .with(httpBasic(user, PASSWORD)));
    }
    public ResultActions delete(String user, String url, Object... vars) throws Exception {
        return mvc.perform(MockMvcRequestBuilders.delete(url, vars)
            .with(SecurityMockMvcRequestPostProcessors.httpBasic(user, PASSWORD)));
}

    public ResultActions postJson(String user, String url, String json) throws Exception {
        return mvc.perform(post(url).with(httpBasic(user, PASSWORD)).contentType(MediaType.APPLICATION_JSON).content(json));
    }
}
