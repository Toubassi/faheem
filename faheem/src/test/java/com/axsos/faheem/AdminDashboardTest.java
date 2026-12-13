package com.axsos.faheem;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import com.axsos.faheem.services.AdminDataService;
import com.axsos.faheem.services.AdminDataService.Dataset;
import com.axsos.faheem.services.AdminErrorService;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:admin_dashboard;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa", "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop", "spring.jpa.show-sql=false",
        "faheem.admin.password=admin123", "faheem.admin.mail-from=sender@example.test",
        "faheem.admin.email=admin@example.test", "spring.mail.password=test"
})
class AdminDashboardTest {
    @LocalServerPort int port;
    @MockitoBean JavaMailSender mail;
    @MockitoSpyBean AdminDataService data;
    @Autowired Clock clock;
    @Autowired AdminErrorService errors;

    @Test
    void verifiesAdminBeforeAllowingRecordsCashAndErrorReview() throws Exception {
        var cookies = new CookieManager();
        try (var browser = HttpClient.newBuilder().cookieHandler(cookies).build();
             var otherBrowser = HttpClient.newBuilder().cookieHandler(new CookieManager()).build()) {
            var anonymousAdmin = get(browser, "/admin/dashboard");
            assertEquals(302, anonymousAdmin.statusCode());
            assertEquals("/admin/login", URI.create(anonymousAdmin.headers().firstValue("Location").orElseThrow()).getPath());
            var anonymousStudent = get(browser, "/student/dashboard");
            assertEquals(302, anonymousStudent.statusCode());
            assertEquals("/login", URI.create(anonymousStudent.headers().firstValue("Location").orElseThrow()).getPath());
            assertEquals(302, get(otherBrowser, "/admin/data?dataset=STUDENTS").statusCode());
            var login = get(browser, "/admin/login");
            assertEquals(200, login.statusCode(), login.body());
            assertEquals(403, post(browser, "/admin/login", Map.of("username", "admin", "password", "admin123")).statusCode());
            assertEquals(302, post(browser, "/admin/login", Map.of("username", "admin", "password", "admin123",
                    "_csrf", field(login.body(), "_csrf"))).statusCode());

            var sent = ArgumentCaptor.forClass(SimpleMailMessage.class);
            verify(mail).send(sent.capture());
            assertEquals("sender@example.test", sent.getValue().getFrom());
            assertEquals("admin@example.test", sent.getValue().getTo()[0]);
            String code = match(sent.getValue().getText(), "\\b([0-9]{6})\\b");
            var verifyPage = get(browser, "/admin/verify");
            assertEquals(200, verifyPage.statusCode(), verifyPage.body());
            assertEquals(302, get(browser, "/admin/dashboard").statusCode());
            var anonymousLogin = get(otherBrowser, "/admin/login");
            assertTrue(post(otherBrowser, "/admin/verify", Map.of("code", code,
                    "_csrf", field(anonymousLogin.body(), "_csrf"))).body().contains("expired"));
            String wrongCode = code.equals("000000") ? "000001" : "000000";
            assertTrue(post(browser, "/admin/verify", Map.of("code", wrongCode,
                    "_csrf", field(verifyPage.body(), "_csrf"))).body().contains("Enter the six-digit code"));
            String preVerificationSession = cookies.getCookieStore().getCookies().getFirst().getValue();
            assertEquals(302, post(browser, "/admin/verify", Map.of("code", code,
                    "_csrf", field(verifyPage.body(), "_csrf"))).statusCode());
            assertTrue(cookies.getCookieStore().getCookies().stream()
                    .noneMatch(cookie -> cookie.getValue().equals(preVerificationSession)));

            var dashboard = get(browser, "/admin/dashboard");
            assertEquals(200, dashboard.statusCode(), dashboard.body());
            assertTrue(dashboard.body().contains("action=\"/admin/theme\""));
            assertEquals("/admin/dashboard", field(dashboard.body(), "back"));
            assertEquals(403, get(browser, "/teacher/dashboard").statusCode());
            for (Dataset dataset : Dataset.values()) {
                var records = get(browser, "/admin/data?dataset=" + dataset.name());
                assertEquals(200, records.statusCode(), dataset.name() + " " + records.body());
            }
            assertEquals(400, get(browser, "/admin/data?dataset=password").statusCode());

            var cash = new HashMap<>(Map.of("id", field(dashboard.body(), "id"), "_csrf", field(dashboard.body(), "_csrf"),
                    "date", LocalDate.now(clock).toString(), "currency", "ILS", "amount", "12.50", "type", "PAYMENT"));
            assertEquals(302, post(browser, "/admin/cash", cash).statusCode());
            assertTrue(get(browser, "/admin/dashboard").body().contains("Cash transaction recorded."));
            assertEquals(302, post(browser, "/admin/cash", cash).statusCode());
            dashboard = get(browser, "/admin/dashboard");
            assertTrue(dashboard.body().contains("This cash form was already submitted."));
            cash.put("id", field(dashboard.body(), "id"));
            cash.put("amount", "2.25");
            cash.put("type", "REFUND");
            assertEquals(302, post(browser, "/admin/cash", cash).statusCode());
            assertTrue(get(browser, "/admin/dashboard").body().contains("10.25"));

            doThrow(new IllegalStateException("private detail")).doCallRealMethod().when(data).overview();
            var errorPage = get(browser, "/admin/dashboard");
            assertEquals(500, errorPage.statusCode());
            var incident = errors.recent().getFirst();
            assertTrue(errorPage.body().contains(incident.reference().toString()));
            assertFalse(errorPage.body().contains("private detail"));
            dashboard = get(browser, "/admin/dashboard");
            assertTrue(dashboard.body().contains(incident.reference().toString()));
            assertFalse(dashboard.body().contains("private detail"));
            assertEquals(302, post(browser, "/admin/errors/" + incident.reference() + "/acknowledge",
                    Map.of("_csrf", field(dashboard.body(), "_csrf"))).statusCode());
            assertTrue(get(browser, "/admin/dashboard").body().contains("Acknowledged"));

            var classroomLogin = get(otherBrowser, "/login");
            assertEquals(302, post(otherBrowser, "/login", Map.of("identifier", "lina", "password", "password123",
                    "_csrf", field(classroomLogin.body(), "_csrf"))).statusCode());
            assertEquals(403, get(otherBrowser, "/admin/dashboard").statusCode());
            var shop = get(otherBrowser, "/student/shop");
            assertEquals(200, shop.statusCode(), shop.body());
            for (String tutor : new String[] {"Kareem", "Maryam", "Sara", "Adam"}) {
                assertEquals(1, Pattern.compile(">" + tutor + "<").matcher(shop.body()).results().count());
            }
            assertTrue(shop.body().contains(">Ninja</h4>"));
            assertFalse(shop.body().contains("Ninja Kareem"));
        }
    }

    private HttpResponse<String> get(HttpClient browser, String path) throws Exception {
        return browser.send(HttpRequest.newBuilder(uri(path)).header("Accept", "text/html").GET().build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> post(HttpClient browser, String path, Map<String, String> form) throws Exception {
        String body = form.entrySet().stream()
                .map(entry -> entry.getKey() + "=" + URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
        var request = HttpRequest.newBuilder(uri(path)).header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body)).build();
        return browser.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private URI uri(String path) {
        return URI.create("http://localhost:" + port + path);
    }

    private String field(String html, String name) {
        return match(html, "name=\"" + name + "\" value=\"([^\"]+)\"");
    }

    private String match(String text, String pattern) {
        var matcher = Pattern.compile(pattern).matcher(text);
        assertTrue(matcher.find(), "Missing expected value for " + pattern);
        return matcher.group(1);
    }
}
