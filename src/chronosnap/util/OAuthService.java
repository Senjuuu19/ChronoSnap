package chronosnap.util;

import com.sun.net.httpserver.HttpServer;
import java.awt.Desktop;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class OAuthService {
    public enum Provider { GOOGLE, FACEBOOK }

    public static final class Profile {
        public final Provider provider;
        public final String id;
        public final String email;
        public final String name;

        Profile(Provider provider, String id, String email, String name) {
            this.provider = provider;
            this.id = id;
            this.email = email;
            this.name = name;
        }
    }

    private static final String CLIENT_ID = System.getenv("GOOGLE_CLIENT_ID");
    private static final String CLIENT_SECRET = System.getenv("GOOGLE_CLIENT_SECRET");
    private static final String FACEBOOK_APP_ID = "1821640255706444";
    private static final String FACEBOOK_APP_SECRET = "8030d01dcd548c1a16461f3edc7f495b";

    private static final int PORT = 8765;
    private static final String REDIRECT = "http://localhost:" + PORT + "/callback";
    private static final HttpClient HTTP = HttpClient.newHttpClient();
    private static final SecureRandom RANDOM = new SecureRandom();

    private OAuthService() {}

    public static boolean isConfigured(Provider p) {
        return p == Provider.GOOGLE
                ? !CLIENT_ID.startsWith("PASTE") && !CLIENT_SECRET.startsWith("PASTE")
                : !FACEBOOK_APP_ID.startsWith("PASTE") && !FACEBOOK_APP_SECRET.startsWith("PASTE");
    }

    public static Profile signIn(Provider p) throws Exception {
        if (!isConfigured(p))
            throw new IllegalStateException(p + " sign-in is not set up yet. Add your credentials in OAuthService.java.");
        if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.BROWSE))
            throw new IllegalStateException("Cannot open a web browser on this computer.");

        String state = random(24);
        String verifier = random(48);
        String challenge = base64Url(sha256(verifier));
        CompletableFuture<String> codeFuture = new CompletableFuture<>();

        HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), PORT), 0);
        server.createContext("/callback", ex -> {
            Map<String, String> q = query(ex.getRequestURI().getRawQuery());
            Exception failure = null;
            String code = null;
            if (q.get("error") != null) failure = new Exception("Sign-in was cancelled or denied.");
            else if (!state.equals(q.get("state"))) failure = new Exception("Sign-in failed (security check did not match). Please try again.");
            else if (q.get("code") == null) failure = new Exception("No authorization code was returned.");
            else code = q.get("code");

            String html = "<html><head><meta charset='utf-8'><title>ChronoSnap</title></head>"
                    + "<body style='font-family:sans-serif;text-align:center;margin-top:80px'>"
                    + "<h2>" + (failure == null ? "You're signed in" : "Sign-in failed") + "</h2>"
                    + "<p>You can close this tab and return to ChronoSnap.</p></body></html>";
            byte[] body = html.getBytes(StandardCharsets.UTF_8);
            ex.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
            ex.sendResponseHeaders(200, body.length);
            try (OutputStream os = ex.getResponseBody()) { os.write(body); }

            if (failure != null) codeFuture.completeExceptionally(failure);
            else codeFuture.complete(code);
        });
        server.start();

        try {
            Desktop.getDesktop().browse(URI.create(authUrl(p, state, challenge)));
            String code = codeFuture.get(3, TimeUnit.MINUTES);
            return p == Provider.GOOGLE ? google(code, verifier) : facebook(code);
        } catch (ExecutionException e) {
            Throwable c = e.getCause() != null ? e.getCause() : e;
            throw new Exception(c.getMessage() == null ? c.toString() : c.getMessage());
        } catch (TimeoutException e) {
            throw new Exception("Sign-in timed out. Please try again.");
        } finally {
            server.stop(1);
        }
    }

    private static String authUrl(Provider p, String state, String challenge) {
        if (p == Provider.GOOGLE) {
            return "https://accounts.google.com/o/oauth2/v2/auth"
                    + "?client_id=" + enc(CLIENT_ID)
                    + "&redirect_uri=" + enc(REDIRECT)
                    + "&response_type=code"
                    + "&scope=" + enc("openid email profile")
                    + "&state=" + enc(state)
                    + "&code_challenge=" + enc(challenge)
                    + "&code_challenge_method=S256"
                    + "&prompt=select_account";
        }
        return "https://www.facebook.com/dialog/oauth"
                + "?client_id=" + enc(FACEBOOK_APP_ID)
                + "&redirect_uri=" + enc(REDIRECT)
                + "&response_type=code"
                + "&scope=" + enc("public_profile,email")
                + "&state=" + enc(state);
    }

    private static Profile google(String code, String verifier) throws Exception {
        String form = "code=" + enc(code)
                + "&client_id=" + enc(CLIENT_ID)
                + "&client_secret=" + enc(CLIENT_SECRET)
                + "&redirect_uri=" + enc(REDIRECT)
                + "&grant_type=authorization_code"
                + "&code_verifier=" + enc(verifier);
        String token = send(HttpRequest.newBuilder(URI.create("https://oauth2.googleapis.com/token"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(form)).build());
        String access = json(token, "access_token");
        if (access == null) throw new Exception("Google did not return an access token.");
        String info = send(HttpRequest.newBuilder(URI.create("https://openidconnect.googleapis.com/v1/userinfo"))
                .header("Authorization", "Bearer " + access).GET().build());
        return new Profile(Provider.GOOGLE, json(info, "sub"), json(info, "email"), json(info, "name"));
    }

    private static Profile facebook(String code) throws Exception {
        String tokenUrl = "https://graph.facebook.com/oauth/access_token"
                + "?client_id=" + enc(FACEBOOK_APP_ID)
                + "&redirect_uri=" + enc(REDIRECT)
                + "&client_secret=" + enc(FACEBOOK_APP_SECRET)
                + "&code=" + enc(code);
        String token = send(HttpRequest.newBuilder(URI.create(tokenUrl)).GET().build());
        String access = json(token, "access_token");
        if (access == null) throw new Exception("Facebook did not return an access token.");
        String infoUrl = "https://graph.facebook.com/me?fields=id,name,email&access_token=" + enc(access);
        String info = send(HttpRequest.newBuilder(URI.create(infoUrl)).GET().build());
        return new Profile(Provider.FACEBOOK, json(info, "id"), json(info, "email"), json(info, "name"));
    }

    private static String send(HttpRequest req) throws Exception {
        HttpResponse<String> r = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
        if (r.statusCode() / 100 != 2) throw new Exception("Sign-in failed (HTTP " + r.statusCode() + "): " + r.body());
        return r.body();
    }

    private static String enc(String s) { return URLEncoder.encode(s, StandardCharsets.UTF_8); }

    private static String random(int bytes) {
        byte[] b = new byte[bytes];
        RANDOM.nextBytes(b);
        return base64Url(b);
    }

    private static byte[] sha256(String s) throws Exception {
        return MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.US_ASCII));
    }

    private static String base64Url(byte[] b) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(b);
    }

    private static Map<String, String> query(String raw) {
        Map<String, String> m = new HashMap<>();
        if (raw == null) return m;
        for (String kv : raw.split("&")) {
            int i = kv.indexOf('=');
            String k = i < 0 ? kv : kv.substring(0, i);
            String v = i < 0 ? "" : kv.substring(i + 1);
            m.put(URLDecoder.decode(k, StandardCharsets.UTF_8), URLDecoder.decode(v, StandardCharsets.UTF_8));
        }
        return m;
    }

    private static String json(String body, String key) {
        Matcher m = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"").matcher(body);
        return m.find() ? unescape(m.group(1)) : null;
    }

    private static String unescape(String s) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c != '\\' || i + 1 >= s.length()) { out.append(c); continue; }
            char n = s.charAt(++i);
            switch (n) {
                case 'n': out.append('\n'); break;
                case 't': out.append('\t'); break;
                case 'u':
                    if (i + 4 < s.length()) {
                        out.append((char) Integer.parseInt(s.substring(i + 1, i + 5), 16));
                        i += 4;
                    }
                    break;
                default: out.append(n);
            }
        }
        return out.toString();
    }
}