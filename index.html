import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.*;
import java.util.*;

public class PartyServer {
    // ---- Settings ----
    static final String PAY_NUMBER = "+256 757 076 717"; // number on the flyer. CHECK before going live
    static final long MIN_AMOUNT = 35_000;
    static final ZoneId ZONE = ZoneId.of("Africa/Kampala");
    static final LocalDate DEADLINE = LocalDate.of(2027, 1, 17); // open until the end of this day
    static final Path DATA = Path.of("payments.tsv");
    static final String ADMIN_PASSWORD = System.getenv("ADMIN_PASSWORD");
    static final String TOKEN = UUID.randomUUID().toString(); // protects the admin button

    // columns: ticket, name, phone, amount, transaction id, status, time
    static final List<String[]> payments = new ArrayList<>();

    public static void main(String[] args) throws IOException {
        if (Files.exists(DATA))
            for (String line : Files.readAllLines(DATA)) payments.add(line.split("\t"));
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", PartyServer::home);
        server.createContext("/admin", PartyServer::admin);
        server.start();
        System.out.println("Open http://localhost:" + port);
    }

    static boolean closed() { return LocalDate.now(ZONE).isAfter(DEADLINE); }

    static void home(HttpExchange x) throws IOException {
        if (!x.getRequestURI().getPath().equals("/")) { send(x, 404, "<h1>Page not found</h1>"); return; }
        if (!x.getRequestMethod().equals("POST")) { send(x, 200, page("")); return; }
        if (closed()) { send(x, 403, page("<p class=msg>Payments are closed.</p>")); return; }

        Map<String, String> f = form(x);
        String name = clean(f.get("name")), phone = clean(f.get("phone")).replace(" ", "");
        String txn = clean(f.get("txn")).toUpperCase();
        long amount;
        try { amount = Long.parseLong(clean(f.get("amount")).replace(",", "")); }
        catch (NumberFormatException e) { amount = 0; }

        String error = null;
        if (name.length() < 2 || name.length() > 60) error = "Enter your full name.";
        else if (!phone.matches("(\\+256|0)7\\d{8}")) error = "Enter a valid phone number, e.g. 07XXXXXXXX.";
        else if (amount < MIN_AMOUNT) error = "The minimum payment is UGX 35,000.";
        else if (!txn.matches("[A-Z0-9.]{6,30}")) error = "Enter the transaction ID from your payment SMS.";

        String ticket = "UT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        synchronized (payments) {
            if (error == null)
                for (String[] p : payments)
                    if (p[4].equals(txn)) error = "That transaction ID has already been submitted.";
            if (error == null) {
                payments.add(new String[]{ticket, name, phone, "" + amount, txn, "PENDING",
                        LocalDateTime.now(ZONE).toString()});
                save();
            }
        }
        if (error != null) send(x, 400, page("<p class=msg>" + error + "</p>"));
        else send(x, 200, page("<p class=msg>Received. Your reference is <b>" + ticket
                + "</b>. Screenshot this. Your ticket is valid once the organiser confirms the payment.</p>"));
    }

    static void admin(HttpExchange x) throws IOException {
        String expected = "Basic " + Base64.getEncoder()
                .encodeToString(("admin:" + ADMIN_PASSWORD).getBytes(StandardCharsets.UTF_8));
        if (ADMIN_PASSWORD == null || !expected.equals(x.getRequestHeaders().getFirst("Authorization"))) {
            x.getResponseHeaders().set("WWW-Authenticate", "Basic realm=\"admin\"");
            send(x, 401, "<h1>Login required</h1>");
            return;
        }
        StringBuilder rows = new StringBuilder();
        synchronized (payments) {
            if (x.getRequestMethod().equals("POST")) {
                Map<String, String> f = form(x);
                if (TOKEN.equals(f.get("token"))) {
                    for (String[] p : payments) if (p[0].equals(f.get("ticket"))) p[5] = "CONFIRMED";
                    save();
                }
            }
            for (String[] p : payments) {
                rows.append("<tr>");
                for (String cell : p) rows.append("<td>").append(esc(cell)).append("</td>");
                if (p[5].equals("PENDING"))
                    rows.append("<td><form method=post><input type=hidden name=token value=").append(TOKEN)
                        .append("><button name=ticket value=").append(p[0]).append(">Confirm</button></form></td>");
                rows.append("</tr>");
            }
        }
        send(x, 200, "<h1>Payments</h1><p>Confirm only after you see the money in your mobile money statement.</p>"
                + "<table border=1 cellpadding=6><tr><th>Ticket<th>Name<th>Phone<th>UGX<th>Transaction ID"
                + "<th>Status<th>Time</tr>" + rows + "</table>");
    }

    static String page(String message) {
        String formHtml = closed() ? "<p class=msg>Payments closed on 17 January 2027.</p>" : """
            <h2>1. Send the money</h2>
            <p>Send at least <b>UGX 35,000</b> by mobile money to</p>
            <p class=num>%s</p>
            <p>Check the registered name before entering your PIN.</p>
            <h2>2. Register your payment</h2>
            <form method=post>
              <label>Full name<input name=name required maxlength=60></label>
              <label>Your phone number<input name=phone type=tel required></label>
              <label>Amount sent (UGX)<input name=amount type=number min=35000 value=35000 required></label>
              <label>Transaction ID from your SMS<input name=txn required></label>
              <button>Register payment</button>
            </form>
            <p>Pay by 17 January 2027.</p>
            """.formatted(PAY_NUMBER);
        return """
            <style>
              body{margin:0;background:#12051f;color:#fff;font:17px/1.5 system-ui,sans-serif}
              main{max-width:440px;margin:auto;padding:24px}
              h1{font:italic 900 56px/.95 Impact,sans-serif;text-align:center;margin:8px 0}
              h1 span{display:block;color:#ffc52e}
              h2{color:#ffc52e;font-size:20px;margin-top:32px}
              .info{text-align:center}
              .num{font-size:30px;font-weight:800;color:#ffc52e;margin:0}
              label{display:block;margin:12px 0}
              input,button{box-sizing:border-box;width:100%;padding:12px;font:inherit;border-radius:6px;border:2px solid #7b2cbf}
              button{background:#ffc52e;color:#12051f;font-weight:800;cursor:pointer}
              .msg{background:#3c096c;padding:14px;border-left:5px solid #ffc52e}
            </style>
            <main>
              <h1>UTRON <span>MEGA</span> HOUSE PARTY</h1>
              <p class=info><b>Saturday 16 January 2027</b>, till 3 AM<br>
              Lavori Residences, Nsambya<br>Dress code: black<br>Enquiries: 0757 076 717</p>
            """ + message + formHtml + "</main>";
    }

    static Map<String, String> form(HttpExchange x) throws IOException {
        String body = new String(x.getRequestBody().readNBytes(4096), StandardCharsets.UTF_8);
        Map<String, String> map = new HashMap<>();
        for (String pair : body.split("&")) {
            String[] kv = pair.split("=", 2);
            try {
                if (kv.length == 2) map.put(kv[0], URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
            } catch (IllegalArgumentException ignored) { }
        }
        return map;
    }

    // strips tabs/newlines and leading spreadsheet formula characters (keeps a leading + for phones)
    static String clean(String s) {
        return s == null ? "" : s.replaceAll("\\p{Cntrl}", " ").strip().replaceFirst("^[=@-]+", "");
    }

    static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    static void save() throws IOException {
        Files.write(DATA, payments.stream().map(p -> String.join("\t", p)).toList());
    }

    static void send(HttpExchange x, int code, String html) throws IOException {
        byte[] out = ("<!doctype html><meta charset=utf-8><meta name=viewport content=\"width=device-width,initial-scale=1\">"
                + "<title>Utron Mega House Party</title>" + html).getBytes(StandardCharsets.UTF_8);
        x.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        x.sendResponseHeaders(code, out.length);
        try (OutputStream os = x.getResponseBody()) { os.write(out); }
    }
}
