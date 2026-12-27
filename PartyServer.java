import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.*;
import java.util.regex.*;

public class PartyServer {
    static final String KEY = System.getenv("FLW_SECRET_KEY");
    static final String BASE_URL = System.getenv().getOrDefault("BASE_URL", "http://localhost:8080");
    static final long MIN = 35_000;
    static final LocalDate DEADLINE = LocalDate.of(2027, 1, 17);
    static final HttpClient HTTP = HttpClient.newHttpClient();

    public static void main(String[] args) throws IOException {
        if (KEY == null) throw new IllegalStateException("Set FLW_SECRET_KEY first");
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer s = HttpServer.create(new InetSocketAddress(port), 0);
        s.createContext("/", PartyServer::home);
        s.createContext("/pay", PartyServer::pay);
        s.createContext("/done", PartyServer::done);
        s.start();
        System.out.println("Running on " + BASE_URL);
    }

    static boolean closed() {
        return LocalDate.now(ZoneId.of("Africa/Kampala")).isAfter(DEADLINE);
    }

    static void home(HttpExchange x) throws IOException {
        if (closed()) { send(x, "<p>Payments are closed.</p>"); return; }
        send(x, """
            <form method="post" action="/pay">
              <label>Full name<input name="name" required maxlength="60"></label>
              <label>Email<input name="email" type="email" required></label>
              <label>Phone<input name="phone" type="tel" required></label>
              <label>Amount (UGX)<input name="amount" type="number" min="35000" value="35000" required></label>
              <button>Pay now</button>
            </form>
            """);
    }

    static void pay(HttpExchange x) throws IOException {
        if (!x.getRequestMethod().equals("POST") || closed()) { home(x); return; }
        Map<String, String> f = params(new String(x.getRequestBody().readNBytes(4096), StandardCharsets.UTF_8));
        long amount;
        try { amount = Long.parseLong(f.getOrDefault("amount", "")); }
        catch (NumberFormatException e) { amount = 0; }
        String name = safe(f.get("name")), email = safe(f.get("email")), phone = safe(f.get("phone"));
        if (amount < MIN || name.isEmpty() || !email.contains("@") || phone.isEmpty()) {
            send(x, "<p>Fill in all fields. Minimum is UGX 35,000.</p><a href='/'>Try again</a>");
            return;
        }
        String ref = "UT-" + UUID.randomUUID().toString().substring(0, 12);
        String json = """
            {"tx_ref":"%s","amount":%d,"currency":"UGX","redirect_url":"%s/done",
             "payment_options":"mobilemoneyuganda,card",
             "customer":{"email":"%s","name":"%s","phonenumber":"%s"},
             "customizations":{"title":"Utron Mega House Party"}}
            """.formatted(ref, amount, BASE_URL, email, name, phone);

        String reply = call(HttpRequest.newBuilder(URI.create("https://api.flutterwave.com/v3/payments"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json)));
        String link = field(reply, "link");
        if (link == null) { send(x, "<p>Payment couldn't start. Please try again.</p>"); return; }
        x.getResponseHeaders().set("Location", link.replace("\\/", "/"));
        x.sendResponseHeaders(303, -1);
        x.close();
    }

    // Asks Flutterwave whether the money was really paid; the browser's word is not trusted
    static void done(HttpExchange x) throws IOException {
        String query = x.getRequestURI().getRawQuery();
        String ref = params(query == null ? "" : query).getOrDefault("tx_ref", "");
        if (!ref.matches("UT-[a-f0-9-]{12}")) { send(x, "<p>Payment not found.</p>"); return; }

        String reply = call(HttpRequest.newBuilder(URI.create(
                "https://api.flutterwave.com/v3/transactions/verify_by_reference?tx_ref=" + ref)).GET());
        String data = reply.substring(Math.max(0, reply.indexOf("\"data\"")));
        String paid = field(data, "amount");
        boolean ok = ref.equals(field(data, "tx_ref"))
                && "successful".equals(field(data, "status"))
                && "UGX".equals(field(data, "currency"))
                && paid != null && Double.parseDouble(paid) >= MIN;

        send(x, ok
                ? "<h2>Paid. Your ticket number is " + ref + "</h2><p>Screenshot this and show it at the door.</p>"
                : "<p>Payment not confirmed yet. If money left your account, refresh in a minute.</p>");
    }

    static String call(HttpRequest.Builder request) {
        try {
            return HTTP.send(request.header("Authorization", "Bearer " + KEY).build(),
                    HttpResponse.BodyHandlers.ofString()).body();
        } catch (IOException e) {
            return "";
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "";
        }
    }

    static String field(String json, String name) {
        Matcher m = Pattern.compile("\"" + name + "\"\\s*:\\s*(\"([^\"]*)\"|[0-9.]+)").matcher(json);
        if (!m.find()) return null;
        return m.group(2) != null ? m.group(2) : m.group(1);
    }

    static Map<String, String> params(String s) {
        Map<String, String> map = new HashMap<>();
        for (String pair : s.split("&")) {
            String[] kv = pair.split("=", 2);
            try {
                if (kv.length == 2) map.put(kv[0], URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
            } catch (IllegalArgumentException ignored) { }
        }
        return map;
    }

    static String safe(String s) {
        return s == null ? "" : s.replaceAll("[\"\\\\<>\\p{Cntrl}]", "").strip();
    }

    static void send(HttpExchange x, String body) throws IOException {
        byte[] out = ("""
            <!doctype html><meta charset="utf-8">
            <meta name="viewport" content="width=device-width,initial-scale=1">
            <title>Utron Mega House Party</title>
            <style>
              body{background:#12051f;color:#fff;font:17px/1.5 system-ui;max-width:420px;margin:auto;padding:24px}
              h1{color:#ffc52e;text-align:center}
              label{display:block;margin:12px 0}
              input,button{box-sizing:border-box;width:100%;padding:12px;font:inherit}
              button{background:#ffc52e;border:0;font-weight:bold}
              a{color:#ffc52e}
            </style>
            <h1>UTRON MEGA HOUSE PARTY</h1>
            <p>16 January 2027, till 3 AM<br>Lavori Residences, Nsambya<br>
            Dress code: black<br>Tel: 0757 076 717</p>
            """ + body).getBytes(StandardCharsets.UTF_8);
        x.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        x.sendResponseHeaders(200, out.length);
        try (OutputStream os = x.getResponseBody()) { os.write(out); }
    }
}
