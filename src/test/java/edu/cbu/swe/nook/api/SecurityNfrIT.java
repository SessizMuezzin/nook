package edu.cbu.swe.nook.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

import edu.cbu.swe.nook.persistence.UserRepository;
import edu.cbu.swe.nook.support.IntegrationTestBase;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpMethod;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

/**
 * NFR-03 (security): 100% of the registered /api endpoints refuse anonymous requests with 401,
 * 100% of the staff endpoints refuse students with 403, and 100% of stored passwords are bcrypt hashes.
 * The endpoint list is read from Spring at test time, so a new unprotected endpoint fails this test.
 */
class SecurityNfrIT extends IntegrationTestBase {

    @Autowired
    @Qualifier("requestMappingHandlerMapping")
    RequestMappingHandlerMapping mappings;

    @Autowired
    UserRepository users;

    record Endpoint(HttpMethod method, String path) {
    }

    List<Endpoint> apiEndpoints() {
        List<Endpoint> result = new ArrayList<>();
        for (RequestMappingInfo info : mappings.getHandlerMethods().keySet()) {
            for (String pattern : info.getPatternValues()) {
                if (!pattern.startsWith("/api/")) {
                    continue;
                }
                String path = pattern.replaceAll("\\{[^}]+}", "1");
                for (RequestMethod m : info.getMethodsCondition().getMethods()) {
                    result.add(new Endpoint(HttpMethod.valueOf(m.name()), path));
                }
            }
        }
        return result;
    }

    @Test
    void everyApiEndpointRefusesAnonymousRequests() throws Exception {
        List<Endpoint> endpoints = apiEndpoints();
        assertThat(endpoints).hasSizeGreaterThanOrEqualTo(9)
                .contains(new Endpoint(HttpMethod.POST, "/api/reservations"));
        List<String> unprotected = new ArrayList<>();
        for (Endpoint e : endpoints) {
            int status = mvc.perform(request(e.method(), e.path())).andReturn().getResponse().getStatus();
            if (status != 401) {
                unprotected.add(e + " -> " + status);
            }
        }
        assertThat(unprotected).as("endpoints reachable without sign-in").isEmpty();
    }

    @Test
    void everyStaffEndpointRefusesStudents() throws Exception {
        List<Endpoint> staffOnly = apiEndpoints().stream().filter(e -> e.path().startsWith("/api/admin/")).toList();
        assertThat(staffOnly).hasSizeGreaterThanOrEqualTo(3);
        for (Endpoint e : staffOnly) {
            int status = mvc.perform(request(e.method(), e.path())
                            .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors
                                    .httpBasic("ayse", "nook-demo")))
                    .andReturn().getResponse().getStatus();
            assertThat(status).as(e.toString()).isEqualTo(403);
        }
    }

    @Test
    void everyStoredPasswordIsABcryptHash() {
        Pattern bcrypt = Pattern.compile("^\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}$");
        assertThat(users.findAll()).isNotEmpty()
                .allSatisfy(u -> assertThat(u.getPasswordHash()).matches(bcrypt));
    }
}
