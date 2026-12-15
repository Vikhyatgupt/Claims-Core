package com.example.backend;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class CrossCompanyClaimIsolationTest {

    private static final String PASSWORD = "Test@12345";
    private static final Pattern TOKEN = Pattern.compile("\"token\"\\s*:\\s*\"([^\"]+)\"");

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private MockMvc mvc;

    private Long companyAId;
    private Long companyBId;
    private Long claimAId;
    private Long claimBId;
    private String claimANumber;
    private String claimBNumber;
    private String tokenA;
    private String tokenB;

    @BeforeEach
    void setUp() throws Exception {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();

        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String hash = passwordEncoder.encode(PASSWORD);
        claimANumber = "XC-A-" + suffix + "-0001";
        claimBNumber = "XC-B-" + suffix + "-0001";

        companyAId = insertCompany("TA-" + suffix, "Test Company A " + suffix);
        companyBId = insertCompany("TB-" + suffix, "Test Company B " + suffix);

        Long branchAId = insertBranch(companyAId, "Test Branch A");
        Long branchBId = insertBranch(companyBId, "Test Branch B");

        Long userAId = insertUser(companyAId, "user.a." + suffix, "Test User A", hash);
        Long userBId = insertUser(companyBId, "user.b." + suffix, "Test User B", hash);
        jdbc.update("insert into user_branches (user_id, branch_id) values (?, ?)", userAId, branchAId);
        jdbc.update("insert into user_branches (user_id, branch_id) values (?, ?)", userBId, branchBId);

        claimAId = insertClaim(companyAId, branchAId, claimANumber);
        claimBId = insertClaim(companyBId, branchBId, claimBNumber);

        tokenA = loginAndGetToken("user.a." + suffix);
        tokenB = loginAndGetToken("user.b." + suffix);
    }

    @AfterEach
    void cleanUp() {
        
        jdbc.update("delete from stage_history where company_id in (?, ?)", companyAId, companyBId);
        jdbc.update("delete from claims where company_id in (?, ?)", companyAId, companyBId);
        jdbc.update("delete from user_branches where user_id in "
                + "(select id from users where company_id in (?, ?))", companyAId, companyBId);
        jdbc.update("delete from users where company_id in (?, ?)", companyAId, companyBId);
        jdbc.update("delete from branches where company_id in (?, ?)", companyAId, companyBId);
        jdbc.update("delete from companies where id in (?, ?)", companyAId, companyBId);
    }

    @Test
    void userCanReadTheirOwnCompaniesClaim() throws Exception {
        mvc.perform(get("/api/claims/" + claimAId).header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.claimNumber").value(claimANumber));
        mvc.perform(get("/api/claims/" + claimBId).header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.claimNumber").value(claimBNumber));
    }

    @Test
    void userCannotReadAnotherCompaniesClaimById() throws Exception {
        mvc.perform(get("/api/claims/" + claimBId).header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenA))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/claims/" + claimAId).header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenB))
                .andExpect(status().isNotFound());
    }

    @Test
    void otherCompanyClaimLooksTheSameAsAClaimThatDoesNotExist() throws Exception {
        // Same answer for "not yours" and "not there", so a user cannot learn that another company's id exists.
        mvc.perform(get("/api/claims/999999999").header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenA))
                .andExpect(status().isNotFound());
    }

    @Test
    void claimListShowsOnlyTheUsersOwnCompany() throws Exception {
        mvc.perform(get("/api/claims").header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.companyId").value(companyAId.intValue()))
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.items[0].claimNumber").value(claimANumber));
        mvc.perform(get("/api/claims").header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.companyId").value(companyBId.intValue()))
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.items[0].claimNumber").value(claimBNumber));
    }

    @Test
    void requestWithoutTokenIsRejected() throws Exception {
        mvc.perform(get("/api/claims/" + claimAId)).andExpect(status().isUnauthorized());
    }

    @Test
    void tokenWithSwappedCompanyPayloadIsRejected() throws Exception {
        // header and signature from A's token, payload (with B's companyId) from B's token
        String[] a = tokenA.split("\\.");
        String[] b = tokenB.split("\\.");
        String forged = a[0] + "." + b[1] + "." + a[2];

        mvc.perform(get("/api/claims/" + claimBId).header(HttpHeaders.AUTHORIZATION, "Bearer " + forged))
                .andExpect(status().isUnauthorized());
    }

    
    private Long insertCompany(String code, String name) {
        return jdbc.queryForObject(
                "insert into companies (code, name) values (?, ?) returning id", Long.class, code, name);
    }

    private Long insertBranch(Long companyId, String name) {
        return jdbc.queryForObject(
                "insert into branches (company_id, code, name) values (?, 'MAIN', ?) returning id",
                Long.class, companyId, name);
    }

    private Long insertUser(Long companyId, String username, String fullName, String hash) {
        return jdbc.queryForObject(
                "insert into users (company_id, username, password_hash, full_name, role) "
                        + "values (?, ?, ?, ?, 'DESK_EXECUTIVE') returning id",
                Long.class, companyId, username, hash, fullName);
    }

    private Long insertClaim(Long companyId, Long branchId, String claimNumber) {
        return jdbc.queryForObject(
                "insert into claims (company_id, branch_id, claim_number) values (?, ?, ?) returning id",
                Long.class, companyId, branchId, claimNumber);
    }

    private String loginAndGetToken(String username) throws Exception {
        String body = "{\"username\":\"" + username + "\",\"password\":\"" + PASSWORD + "\"}";
        String response = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Matcher m = TOKEN.matcher(response);
        if (!m.find()) {
            throw new AssertionError("No token in login response");
        }
        return m.group(1);
    }
}