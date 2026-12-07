package com.example.backend;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/** Uses the demo users from db/dev/R__dev_seed.sql. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
class AuthAndTenantTest {

    private static final String PASSWORD = "ChangeMe@123";
    private static final Pattern TOKEN = Pattern.compile("\"token\"\\s*:\\s*\"([^\"]+)\"");

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JdbcTemplate jdbc;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @AfterEach
    void cleanUp() {
        jdbc.update("delete from claims where claim_number like 'TEST/%'");
    }

    private String loginBody(String username, String password) {
        return "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}";
    }

    private String loginAndGetToken(String username) throws Exception {
        String body = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody(username, PASSWORD)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Matcher m = TOKEN.matcher(body);
        if (!m.find()) {
            throw new AssertionError("No token in login response");
        }
        return m.group(1);
    }

    @Test
    void loginWithCorrectPasswordReturnsTokenAndCompany() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody("desk1.amt", PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.companyName").value("Arogya Mitra TPA Services Private Limited"))
                .andExpect(jsonPath("$.role").value("DESK_EXECUTIVE"));
    }

    @Test
    void loginWithWrongPasswordIsRejected() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody("desk1.amt", "wrong-password")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginWithUnknownUserIsRejected() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody("nobody", PASSWORD)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void claimsWithoutTokenIsRejected() throws Exception {
        mvc.perform(get("/api/claims")).andExpect(status().isUnauthorized());
    }

    @Test
    void claimsWithGarbageTokenIsRejected() throws Exception {
        mvc.perform(get("/api/claims").header(HttpHeaders.AUTHORIZATION, "Bearer not.a.token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void claimsListIsEmptyForTheCompany() throws Exception {
        String token = loginAndGetToken("desk1.amt");
        mvc.perform(get("/api/claims").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(0))
                .andExpect(jsonPath("$.items").isEmpty())
                .andExpect(jsonPath("$.companyName").value("Arogya Mitra TPA Services Private Limited"));
    }

    @Test
    void userOfOneCompanyCannotReadAnotherCompaniesClaims() throws Exception {
        jdbc.update("""
                insert into claims (company_id, branch_id, claim_number)
                select c.id, b.id, 'TEST/DEMO/0001'
                from companies c join branches b on b.company_id = c.id
                where c.code = 'DEMO' limit 1
                """);
        Long demoClaimId = jdbc.queryForObject(
                "select id from claims where claim_number = 'TEST/DEMO/0001'", Long.class);

        String amtToken = loginAndGetToken("desk1.amt");
        String demoToken = loginAndGetToken("admin.demo");

        // Other company: not found, and absent from the list
        mvc.perform(get("/api/claims/" + demoClaimId).header(HttpHeaders.AUTHORIZATION, "Bearer " + amtToken))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/claims").header(HttpHeaders.AUTHORIZATION, "Bearer " + amtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(0));

        // Own company: visible
        mvc.perform(get("/api/claims/" + demoClaimId).header(HttpHeaders.AUTHORIZATION, "Bearer " + demoToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.claimNumber").value("TEST/DEMO/0001"));
    }
}