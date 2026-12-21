import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;

public class Main {

    static File DB = new File("users.txt");

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/", ex -> sendFile(ex));
        server.createContext("/api/key", ex -> sendText(ex, TwoFA.newKey()));
        server.createContext("/api/register", ex -> register(ex));
        server.createContext("/api/login", ex -> login(ex));
        server.createContext("/api/users", ex -> listUsers(ex));

        server.start();
        System.out.println("Running at http://localhost:8080");
    }

    // ─── REGISTER ───
    static void register(HttpExchange ex) throws IOException {
        Map<String, String> f = readForm(ex);
        String email = f.getOrDefault("email", "").trim().toLowerCase();
        String pass  = f.getOrDefault("pass", "");
        String key   = f.getOrDefault("key", "").trim();
        String code  = f.getOrDefault("code", "").trim();

        if (!email.contains("@"))     { sendText(ex, "ERR:Invalid email"); return; }
        if (pass.length() < 6)        { sendText(ex, "ERR:Password min 6 chars"); return; }
        if (findUser(email) != null)  { sendText(ex, "ERR:Email already exists"); return; }
        if (!TwoFA.verify(key, code)) { sendText(ex, "ERR:Wrong 2FA code"); return; }

        FileWriter fw = new FileWriter(DB, true);
        fw.write(email + "|" + hash(email + pass) + "|" + key + "\n");
        fw.close();
        sendText(ex, "OK");
    }

    // ─── LOGIN ───
    static void login(HttpExchange ex) throws IOException {
        Map<String, String> f = readForm(ex);
        String email = f.getOrDefault("email", "").trim().toLowerCase();
        String pass  = f.getOrDefault("pass", "");
        String code  = f.getOrDefault("code", "").trim();

        String[] user = findUser(email);
        if (user == null || !user[1].equals(hash(email + pass))) {
            sendText(ex, "ERR:Wrong email or password");
            return;
        }
        if (!TwoFA.verify(user[2], code)) {
            sendText(ex, "ERR:Wrong 2FA code");
            return;
        }
        sendText(ex, "OK");
    }

    // ─── LIST USERS ───
    static void listUsers(HttpExchange ex) throws IOException {
        if (!DB.exists()) { sendText(ex, ""); return; }
        String result = "";
        for (String line : Files.readAllLines(DB.toPath())) {
            if (!line.isEmpty()) result = result + line.split("\\|")[0] + "\n";
        }
        sendText(ex, result.trim());
    }

    // ─── HELPERS ───
    static String[] findUser(String email) throws IOException {
        if (!DB.exists()) return null;
        for (String line : Files.readAllLines(DB.toPath())) {
            String[] p = line.split("\\|");
            if (p.length == 3 && p[0].equals(email)) return p;
        }
        return null;
    }

    static String hash(String text) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(text.getBytes("UTF-8"));
            return Base64.getEncoder().encodeToString(bytes);
        } catch (Exception e) {
            return "";
        }
    }

    static Map<String, String> readForm(HttpExchange ex) throws IOException {
        Map<String, String> map = new HashMap<>();
        String body = new String(ex.getRequestBody().readAllBytes(), "UTF-8");
        for (String pair : body.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                map.put(URLDecoder.decode(kv[0], "UTF-8"), URLDecoder.decode(kv[1], "UTF-8"));
            }
        }
        return map;
    }

    static void sendFile(HttpExchange ex) throws IOException {
        String p = ex.getRequestURI().getPath();
        String file = p.equals("/style.css") ? "web/style.css"
                    : p.equals("/script.js") ? "web/script.js" : "web/index.html";
        String type = p.endsWith(".css") ? "text/css"
                    : p.endsWith(".js")  ? "application/javascript" : "text/html";

        byte[] data = Files.readAllBytes(Path.of(file));
        ex.getResponseHeaders().set("Content-Type", type + "; charset=UTF-8");
        ex.sendResponseHeaders(200, data.length);
        ex.getResponseBody().write(data);
        ex.close();
    }

    static void sendText(HttpExchange ex, String text) throws IOException {
        byte[] data = text.getBytes("UTF-8");
        ex.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
        ex.sendResponseHeaders(200, data.length);
        ex.getResponseBody().write(data);
        ex.close();
    }
}