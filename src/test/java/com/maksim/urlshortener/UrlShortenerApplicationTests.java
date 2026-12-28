package com.maksim.urlshortener;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UrlShortenerApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void contextLoads() {}

    private MockHttpSession registerAndLogin(String username, String password) throws Exception {
        MockHttpSession session = new MockHttpSession();

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}")
                        .session(session))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}")
                        .session(session))
                .andExpect(status().isOk());

        return session;
    }

    private MockHttpSession registerAndLogin(String username) throws Exception {
        return registerAndLogin(username, "secret");
    }

    private MockHttpSession login(String username, String password) throws Exception {
        MockHttpSession session = new MockHttpSession();
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}")
                        .session(session))
                .andExpect(status().isOk());
        return session;
    }

    @Test
    void createUrlWithoutAuthReturns401() throws Exception {
        mockMvc.perform(post("/api/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"url\":\"https://example.com\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createUrlWithInvalidSchemeReturns400() throws Exception {
        MockHttpSession userSession = registerAndLogin("invalidurluser");

        mockMvc.perform(post("/api/urls")
                        .session(userSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"url\":\"ftp://example.com\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Допустимы только URL с протоколом http или https"));
    }

    @Test
    void createUrlWithMalformedUrlReturns400() throws Exception {
        MockHttpSession userSession = registerAndLogin("malformedurluser");

        mockMvc.perform(post("/api/urls")
                        .session(userSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"url\":\"https://\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Некорректный URL"));
    }

    @Test
    void createUrlWithoutSchemeReturns400() throws Exception {
        MockHttpSession userSession = registerAndLogin("noschemeuser");

        mockMvc.perform(post("/api/urls")
                        .session(userSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"url\":\"example.com\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Допустимы только URL с протоколом http или https"));
    }

    @Test
    void createUrlWithAuthReturns200AndRedirectWorks() throws Exception {
        MockHttpSession userSession = registerAndLogin("testuser");

        MvcResult createResult = mockMvc.perform(post("/api/urls")
                        .session(userSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"url\":\"https://example.org\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shortUrl").exists())
                .andReturn();

        String shortUrl = JsonPath.read(
                createResult.getResponse().getContentAsString(), "$.shortUrl");

        String shortCode = shortUrl.substring(shortUrl.lastIndexOf('/') + 1);

        mockMvc.perform(get("/r/" + shortCode))
                .andExpect(status().isFound())
                .andExpect(result -> {
                    String location = result.getResponse().getHeader("Location");
                    if (!"https://example.org".equals(location)) {
                        throw new AssertionError("Unexpected redirect: " + location);
                    }
                });
    }

    @Test
    void listUrlsWithoutAuthReturns401() throws Exception {
        mockMvc.perform(get("/api/urls"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void allUrlsPageWithoutAuthRedirectsToLogin() throws Exception {
        mockMvc.perform(get("/all-urls"))
                .andExpect(status().is3xxRedirection())
                .andExpect(result -> {
                    String location = result.getResponse().getHeader("Location");
                    if (location == null || !location.contains("/login")) {
                        throw new AssertionError("Expected redirect to login, got: " + location);
                    }
                });
    }

    @Test
    void anonymousUserCanFollowShortLink() throws Exception {
        MockHttpSession userSession = registerAndLogin("anonredirectuser");

        MvcResult createResult = mockMvc.perform(post("/api/urls")
                        .session(userSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"url\":\"https://anonymous-test.com\"}"))
                .andExpect(status().isOk())
                .andReturn();

        String shortUrl = JsonPath.read(
                createResult.getResponse().getContentAsString(), "$.shortUrl");
        String shortCode = shortUrl.substring(shortUrl.lastIndexOf('/') + 1);

        mockMvc.perform(get("/r/" + shortCode))
                .andExpect(status().isFound())
                .andExpect(result -> {
                    String location = result.getResponse().getHeader("Location");
                    if (!"https://anonymous-test.com".equals(location)) {
                        throw new AssertionError("Unexpected redirect: " + location);
                    }
                });
    }

    @Test
    void listUrlsAfterCreateContainsOwnEntry() throws Exception {
        MockHttpSession userSession = registerAndLogin("listuser");

        mockMvc.perform(post("/api/urls")
                        .session(userSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"url\":\"https://list-test.com\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/urls")
                        .session(userSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].originalUrl").value("https://list-test.com"))
                .andExpect(jsonPath("$[0].ownerUsername").value("listuser"));
    }

    @Test
    void userDoesNotSeeOtherUsersLinks() throws Exception {
        MockHttpSession user1Session = registerAndLogin("userone");

        mockMvc.perform(post("/api/urls")
                        .session(user1Session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"url\":\"https://user-one.com\"}"))
                .andExpect(status().isOk());

        MockHttpSession user2Session = registerAndLogin("usertwo");

        mockMvc.perform(post("/api/urls")
                        .session(user2Session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"url\":\"https://user-two.com\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/urls")
                        .session(user1Session))  // ← Используем user1Session
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].originalUrl").value("https://user-one.com"));
    }

    @Test
    void adminSeesAllLinks() throws Exception {
        MockHttpSession userSession = registerAndLogin("regularuser");

        mockMvc.perform(post("/api/urls")
                        .session(userSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"url\":\"https://regular-user.com\"}"))
                .andExpect(status().isOk());

        MockHttpSession adminSession = login("admin", "admin123");

        mockMvc.perform(get("/api/urls")
                        .session(adminSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.originalUrl == 'https://regular-user.com')]").exists());
    }

    @Test
    void redirectIncrementsStatsForOwner() throws Exception {
        MockHttpSession userSession = registerAndLogin("statsuser");

        MvcResult createResult = mockMvc.perform(post("/api/urls")
                        .session(userSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"url\":\"https://stats-test.com\"}"))
                .andExpect(status().isOk())
                .andReturn();

        String shortUrl = JsonPath.read(
                createResult.getResponse().getContentAsString(), "$.shortUrl");
        String shortCode = shortUrl.substring(shortUrl.lastIndexOf('/') + 1);

        mockMvc.perform(get("/r/" + shortCode))
                .andExpect(status().isFound());
        mockMvc.perform(get("/r/" + shortCode))
                .andExpect(status().isFound());

        mockMvc.perform(get("/api/urls/" + shortCode + "/stats")
                        .session(userSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shortCode").value(shortCode))
                .andExpect(jsonPath("$.clickCount").value(2));
    }

    @Test
    void statsWithoutAuthReturns401() throws Exception {
        mockMvc.perform(get("/api/urls/abcdefg/stats"))
                .andExpect(status().isUnauthorized());
    }
}