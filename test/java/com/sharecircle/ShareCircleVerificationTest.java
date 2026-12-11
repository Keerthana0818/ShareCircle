package com.sharecircle;

import com.sharecircle.config.DBConnection;
import com.sharecircle.util.PasswordUtil;
import com.sharecircle.util.ValidationUtil;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pure Java unit and end-to-end HTTP + JDBC verification suite for ShareCircle.
 * Exercises all 11 testing requirements against a running Tomcat + MySQL instance.
 */
public class ShareCircleVerificationTest {

    private static final Pattern CSRF_PATTERN =
            Pattern.compile("name=\"_csrf\"\\s+value=\"([^\"]+)\"");

    private static int passed = 0;

    public static void main(String[] args) throws Exception {
        String baseUrl = args.length > 0 ? args[0] : "http://localhost:8080/ShareCircle";

        runUnitTests();
        runEndToEndHttpTests(baseUrl);

        System.out.println("\nALL VERIFICATION CHECKS PASSED (" + passed + " assertions).");
    }

    private static void runUnitTests() {
        System.out.println("=== 1. Unit Tests (Security & Validation) ===");
        String hash = PasswordUtil.hashPassword("Secret@2026");
        assertTrue(PasswordUtil.verifyPassword("Secret@2026", hash), "PBKDF2 verifies matching password");
        assertTrue(!PasswordUtil.verifyPassword("Wrong@2026", hash), "PBKDF2 rejects wrong password");

        assertTrue(ValidationUtil.isValidEmail("member@sharecircle.org"), "Valid email accepted");
        assertTrue(!ValidationUtil.isValidEmail("bad-email"), "Invalid email rejected");
        assertTrue(ValidationUtil.isValidPhone("98450-11223"), "Valid phone accepted");
        assertTrue(!ValidationUtil.isValidPhone("123"), "Short phone rejected");
        assertTrue(ValidationUtil.isValidResourceType("LENDING"), "LENDING type valid");
        assertTrue(!ValidationUtil.isValidResourceType("SELLING"), "Commercial SELLING rejected");
    }

    private static void runEndToEndHttpTests(String baseUrl) throws Exception {
        System.out.println("\n=== 2. Live Database & HTTP End-to-End Tests ===");
        try (Connection conn = DBConnection.getConnection()) {
            assertTrue(conn != null && !conn.isClosed(), "JDBC connects to sharecircle MySQL database");
        }

        HttpClient anon = newClient();
        // Public pages
        HttpResponse<String> homeRes = get(anon, baseUrl + "/home");
        assertEquals(200, homeRes.statusCode(), "Home page returns HTTP 200");
        assertContains(homeRes.body(), "ShareCircle", "Home page renders ShareCircle brand");
        assertTrue(!homeRes.body().toLowerCase().contains("<script"), "Zero <script> tags in rendered HTML");

        assertEquals(200, get(anon, baseUrl + "/about").statusCode(), "About page returns HTTP 200");
        assertEquals(200, get(anon, baseUrl + "/contact").statusCode(), "Contact page returns HTTP 200");
        assertEquals(200, get(anon, baseUrl + "/resources?q=Drill&type=LENDING").statusCode(), "Resource search/filter returns HTTP 200");

        // Auth guard check
        HttpResponse<String> guardRes = get(anon, baseUrl + "/dashboard");
        assertTrue(guardRes.uri().toString().contains("/login"), "Unauthenticated /dashboard redirects to /login");

        // 1. Register new user + duplicate email check
        String uniqueEmail = "tester_" + System.currentTimeMillis() + "@sharecircle.org";
        HttpResponse<String> regPage = get(anon, baseUrl + "/register");
        String csrf = extractCsrf(regPage.body());
        Map<String, String> regForm = new LinkedHashMap<>();
        regForm.put("_csrf", csrf);
        regForm.put("fullName", "Test Member");
        regForm.put("email", uniqueEmail);
        regForm.put("password", "TestPass@123");
        regForm.put("confirmPassword", "TestPass@123");
        regForm.put("phone", "9876543210");
        regForm.put("location", "Indiranagar");
        regForm.put("community", "Greenwood Residency");
        HttpResponse<String> regPost = postForm(anon, baseUrl + "/register", regForm);
        assertTrue(regPost.uri().toString().contains("/login"), "Valid registration redirects to /login");

        // Duplicate registration check
        csrf = extractCsrf(regPost.body());
        regForm.put("_csrf", csrf);
        HttpResponse<String> dupPost = postForm(anon, baseUrl + "/register", regForm);
        assertContains(dupPost.body(), "already exists", "Duplicate email registration is blocked");

        // 2. Login new user & Ananya (existing member)
        HttpClient testerClient = newClient();
        login(testerClient, baseUrl, uniqueEmail, "TestPass@123", "user");

        HttpClient ananyaClient = newClient();
        login(ananyaClient, baseUrl, "ananya@sharecircle.org", "Share@123", "user");

        // 3. Create & edit a listing as Ananya
        HttpResponse<String> addPage = get(ananyaClient, baseUrl + "/resources/add");
        String itemTitle = "Test Bosch Laser Level " + System.currentTimeMillis();
        Map<String, String> resForm = new LinkedHashMap<>();
        resForm.put("_csrf", extractCsrf(addPage.body()));
        resForm.put("title", itemTitle);
        resForm.put("categoryId", "6");
        resForm.put("itemCondition", "LIKE_NEW");
        resForm.put("resourceType", "LENDING");
        resForm.put("returnPeriodDays", "7");
        resForm.put("location", "Indiranagar");
        resForm.put("availability", "AVAILABLE");
        resForm.put("description", "Self-leveling laser alignment tool for shelves and frames.");
        HttpResponse<String> created = postForm(ananyaClient, baseUrl + "/resources/add", resForm);
        assertContains(created.body(), itemTitle, "Created listing appears in My Listings");

        int createdResourceId = findResourceIdByTitle(itemTitle);
        assertTrue(createdResourceId > 0, "Created resource persisted in MySQL");

        // Search & details
        HttpResponse<String> searchRes = get(testerClient, baseUrl + "/resources?q=" + URLEncoder.encode(itemTitle, StandardCharsets.UTF_8));
        assertContains(searchRes.body(), itemTitle, "Search locates newly created resource");
        HttpResponse<String> detailRes = get(testerClient, baseUrl + "/resource?id=" + createdResourceId);
        assertContains(detailRes.body(), "Ananya Sharma", "Resource details shows owner profile");

        // 4. Borrowing request + competing request + atomic reserve + handover + return + review
        Map<String, String> reqForm = new LinkedHashMap<>();
        reqForm.put("_csrf", extractCsrf(detailRes.body()));
        reqForm.put("resourceId", String.valueOf(createdResourceId));
        reqForm.put("message", "Need to align 3 bookshelves in my study this Saturday.");
        HttpResponse<String> reqResp = postForm(testerClient, baseUrl + "/requests/create", reqForm);
        assertContains(reqResp.body(), "You have an active request", "Borrowing request saved and visible");

        // Competing request by Rohan
        HttpClient rohanClient = newClient();
        login(rohanClient, baseUrl, "rohan@sharecircle.org", "Share@123", "user");
        HttpResponse<String> rohanDetail = get(rohanClient, baseUrl + "/resource?id=" + createdResourceId);
        Map<String, String> rohanReq = new LinkedHashMap<>();
        rohanReq.put("_csrf", extractCsrf(rohanDetail.body()));
        rohanReq.put("resourceId", String.valueOf(createdResourceId));
        rohanReq.put("message", "Would also like to borrow for wall frame mounting.");
        postForm(rohanClient, baseUrl + "/requests/create", rohanReq);

        int testerRequestId = findRequestId(createdResourceId, uniqueEmail);
        int rohanRequestId = findRequestId(createdResourceId, "rohan@sharecircle.org");

        // Ananya accepts tester's request
        HttpResponse<String> myResPage = get(ananyaClient, baseUrl + "/my-resources");
        Map<String, String> acceptForm = new LinkedHashMap<>();
        acceptForm.put("_csrf", extractCsrf(myResPage.body()));
        acceptForm.put("requestId", String.valueOf(testerRequestId));
        acceptForm.put("returnTo", "my-resources");
        HttpResponse<String> acceptResp = postForm(ananyaClient, baseUrl + "/requests/accept", acceptForm);
        assertContains(acceptResp.body(), "reserved", "Accepting request reserves resource");
        assertEquals("REJECTED", findRequestStatus(rohanRequestId), "Competing pending request automatically rejected to prevent double reservation");

        // Handover & Return
        int exchangeId = findExchangeIdByRequest(testerRequestId);
        assertTrue(exchangeId > 0, "Exchange record created on acceptance");

        Map<String, String> handoverForm = new LinkedHashMap<>();
        handoverForm.put("_csrf", extractCsrf(acceptResp.body()));
        handoverForm.put("exchangeId", String.valueOf(exchangeId));
        handoverForm.put("returnTo", "my-resources");
        HttpResponse<String> handoverResp = postForm(ananyaClient, baseUrl + "/exchanges/handover", handoverForm);
        assertContains(handoverResp.body(), "handed over", "Handover recorded");

        Map<String, String> returnForm = new LinkedHashMap<>();
        returnForm.put("_csrf", extractCsrf(handoverResp.body()));
        returnForm.put("exchangeId", String.valueOf(exchangeId));
        returnForm.put("returnTo", "my-resources");
        HttpResponse<String> returnResp = postForm(ananyaClient, baseUrl + "/exchanges/return", returnForm);
        assertContains(returnResp.body(), "returned", "Return completed and item available again");

        // Post-exchange review + trust score verification
        HttpResponse<String> testerReqPage = get(testerClient, baseUrl + "/my-requests");
        Map<String, String> reviewForm = new LinkedHashMap<>();
        reviewForm.put("_csrf", extractCsrf(testerReqPage.body()));
        reviewForm.put("exchangeId", String.valueOf(exchangeId));
        reviewForm.put("rating", "5");
        reviewForm.put("comment", "Laser level worked accurately and Ananya was super punctual!");
        reviewForm.put("returnTo", "outgoing");
        HttpResponse<String> reviewResp = postForm(testerClient, baseUrl + "/reviews/submit", reviewForm);
        assertContains(reviewResp.body(), "trust score", "Post-exchange review updates trust score");

        // 5. Community Demand Intelligence & Notifications
        HttpResponse<String> insightsRes = get(testerClient, baseUrl + "/insights");
        assertEquals(200, insightsRes.statusCode(), "Community Insights page returns HTTP 200");
        assertContains(insightsRes.body(), "Most Requested Resources", "Demand Intelligence renders requested resources");
        assertContains(insightsRes.body(), "Insufficient Availability", "Demand Intelligence renders shortage gaps");

        HttpResponse<String> notifRes = get(testerClient, baseUrl + "/notifications");
        assertEquals(200, notifRes.statusCode(), "Notifications page returns HTTP 200");
        assertContains(notifRes.body(), "Request Accepted", "Notifications show acceptance update");

        // 6. Admin Authorization & Admin Operations
        HttpResponse<String> nonAdminAccess = get(testerClient, baseUrl + "/admin/dashboard");
        assertTrue(!nonAdminAccess.uri().toString().contains("/admin/dashboard"), "Non-admin user blocked from Admin Dashboard");

        HttpClient adminClient = newClient();
        login(adminClient, baseUrl, "admin@sharecircle.org", "Admin@123", "admin");
        HttpResponse<String> adminDash = get(adminClient, baseUrl + "/admin/dashboard");
        assertEquals(200, adminDash.statusCode(), "Admin Dashboard loads for ADMIN role");
        assertContains(adminDash.body(), "Administrator Control Center", "Admin Dashboard renders");

        // Broadcast announcement
        Map<String, String> annForm = new LinkedHashMap<>();
        annForm.put("_csrf", extractCsrf(adminDash.body()));
        annForm.put("title", "Test Sustainability Week");
        annForm.put("message", "Share extra textbooks and chargers with neighbors this weekend!");
        HttpResponse<String> annResp = postForm(adminClient, baseUrl + "/admin/announcements", annForm);
        assertContains(annResp.body(), "Community announcement sent", "Admin announcement broadcast works");

        // Suspend test user & verify active session kicked out
        int testerUserId = findUserIdByEmail(uniqueEmail);
        HttpResponse<String> adminUsers = get(adminClient, baseUrl + "/admin/dashboard?section=users");
        Map<String, String> suspendForm = new LinkedHashMap<>();
        suspendForm.put("_csrf", extractCsrf(adminUsers.body()));
        suspendForm.put("userId", String.valueOf(testerUserId));
        HttpResponse<String> suspendResp = postForm(adminClient, baseUrl + "/admin/users/toggle-status", suspendForm);
        assertContains(suspendResp.body(), "SUSPENDED", "Admin can suspend member");

        HttpResponse<String> suspendedCheck = get(testerClient, baseUrl + "/dashboard");
        assertTrue(suspendedCheck.uri().toString().contains("/login"), "Suspended member session invalidated immediately");

        // Cleanup test records created during verification
        cleanupTestRecords(createdResourceId, testerUserId);
    }

    private static void login(HttpClient client, String baseUrl, String email, String password, String mode) throws Exception {
        HttpResponse<String> loginPage = get(client, baseUrl + "/login?mode=" + mode);
        Map<String, String> form = new LinkedHashMap<>();
        form.put("_csrf", extractCsrf(loginPage.body()));
        form.put("loginMode", mode);
        form.put("email", email);
        form.put("password", password);
        HttpResponse<String> res = postForm(client, baseUrl + "/login", form);
        String expectedPath = "admin".equals(mode) ? "/admin/dashboard" : "/dashboard";
        assertTrue(res.uri().toString().contains(expectedPath), "Login succeeds for " + email);
    }

    private static int findResourceIdByTitle(String title) throws Exception {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT resource_id FROM Resources WHERE title = ?")) {
            ps.setString(1, title);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }

    private static int findUserIdByEmail(String email) throws Exception {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT user_id FROM Users WHERE email = ?")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }

    private static int findRequestId(int resourceId, String email) throws Exception {
        String sql = "SELECT br.request_id FROM Borrow_Requests br JOIN Users u ON br.requester_id = u.user_id "
                + "WHERE br.resource_id = ? AND u.email = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, resourceId);
            ps.setString(2, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }

    private static String findRequestStatus(int requestId) throws Exception {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT status FROM Borrow_Requests WHERE request_id = ?")) {
            ps.setInt(1, requestId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : "";
            }
        }
    }

    private static int findExchangeIdByRequest(int requestId) throws Exception {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT exchange_id FROM Exchanges WHERE request_id = ?")) {
            ps.setInt(1, requestId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }

    private static void cleanupTestRecords(int resourceId, int testerUserId) throws Exception {
        try (Connection c = DBConnection.getConnection()) {
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM Notifications WHERE title = 'Test Sustainability Week'")) {
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM Resources WHERE resource_id = ?")) {
                ps.setInt(1, resourceId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM Users WHERE user_id = ?")) {
                ps.setInt(1, testerUserId);
                ps.executeUpdate();
            }
            // Restore Ananya's seeded completed_exchanges count and trust_score
            try (PreparedStatement ps = c.prepareStatement("UPDATE Users SET completed_exchanges = 4, trust_score = 4.90 WHERE email = 'ananya@sharecircle.org'")) {
                ps.executeUpdate();
            }
        }
    }

    private static HttpClient newClient() {
        return HttpClient.newBuilder()
                .cookieHandler(new CookieManager(null, CookiePolicy.ACCEPT_ALL))
                .followRedirects(HttpClient.Redirect.ALWAYS)
                .build();
    }

    private static HttpResponse<String> get(HttpClient client, String url) throws Exception {
        HttpRequest req = HttpRequest.newBuilder(URI.create(url)).GET().build();
        return client.send(req, HttpResponse.BodyHandlers.ofString());
    }

    private static HttpResponse<String> postForm(HttpClient client, String url, Map<String, String> fields) throws Exception {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : fields.entrySet()) {
            if (sb.length() > 0) sb.append('&');
            sb.append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8));
            sb.append('=');
            sb.append(URLEncoder.encode(entry.getValue() == null ? "" : entry.getValue(), StandardCharsets.UTF_8));
        }
        HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(sb.toString()))
                .build();
        return client.send(req, HttpResponse.BodyHandlers.ofString());
    }

    private static String extractCsrf(String html) {
        Matcher m = CSRF_PATTERN.matcher(html);
        if (!m.find()) {
            throw new AssertionError("CSRF token not found in response HTML");
        }
        return m.group(1);
    }

    private static void assertTrue(boolean cond, String label) {
        if (!cond) throw new AssertionError("FAILED: " + label);
        passed++;
        System.out.println("  [PASS] " + label);
    }

    private static void assertEquals(Object expected, Object actual, String label) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError("FAILED: " + label + " (expected=" + expected + ", actual=" + actual + ")");
        }
        passed++;
        System.out.println("  [PASS] " + label);
    }

    private static void assertContains(String text, String needle, String label) {
        if (text == null || !text.contains(needle)) {
            throw new AssertionError("FAILED: " + label + " (missing '" + needle + "')");
        }
        passed++;
        System.out.println("  [PASS] " + label);
    }
}
