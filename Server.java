// SOLASTA Streetwear Platform - High Concurrency Java 21 Virtual Thread Server
// Features: Full Auth (Register/Login), HMAC-SHA256 JWT with Secret, Email Verification, Password Reset,
// Atomic Order & Inventory Management, Persistent Seed Products, SimpleJson parser/serializer.
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Server {

    private static final int PORT = System.getenv("PORT") != null ? Integer.parseInt(System.getenv("PORT")) : 3000;
    private static final Path SEED_FILE = Path.of("seed-products.json");
    private static final Path ORDERS_FILE = Path.of("orders.json");
    private static final Path USERS_FILE = Path.of("users.json");
    private static final Path MESSAGES_FILE = Path.of("messages.json");
    private static final Path SUBSCRIBERS_FILE = Path.of("subscribers.json");
    private static final Path SETTINGS_FILE = Path.of("settings.json");
    private static final Path REVIEWS_FILE = Path.of("reviews.json");
    private static final Path PUBLIC_DIR = Files.exists(Path.of("public")) ? Path.of("public") : Path.of(".");
    private static final Object DB_LOCK = new Object();

    private static final String ADMIN_EMAIL = System.getenv("ADMIN_EMAIL") != null && !System.getenv("ADMIN_EMAIL").isBlank()
            ? System.getenv("ADMIN_EMAIL").trim() : "admin@solasta.io";
    private static final String ADMIN_PASSWORD = System.getenv("ADMIN_PASSWORD") != null && !System.getenv("ADMIN_PASSWORD").isBlank()
            ? System.getenv("ADMIN_PASSWORD") : "SOLASTA_ADMIN_2026";
    private static final String JWT_SECRET = System.getenv("JWT_SECRET") != null && !System.getenv("JWT_SECRET").isBlank()
            ? System.getenv("JWT_SECRET") : "SOLASTA_SUPER_SECRET_KEY_2026_VIBE_DROP_STREETWEAR";

    public static void main(String[] args) throws IOException {
        initDataFiles();

        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        server.createContext("/", new CombinedHandler());
        server.start();

        System.out.println("========================================================");
        System.out.println(" [SOLASTA] JAVA 21 BACKEND RUNNING ON VIRTUAL THREADS");
        System.out.println(" Address     : http://localhost:" + PORT);
        System.out.println(" Security    : HMAC-SHA256 JWT & Salted Password Hashing");
        System.out.println(" Storage     : JSON Persistence (products, orders, users, reviews, settings)");
        System.out.println(" Admin Auth  : " + ADMIN_EMAIL + " / [configured]");
        System.out.println("========================================================");
    }

    private static void initDataFiles() {
        synchronized (DB_LOCK) {
            try {
                if (!Files.exists(SEED_FILE)) {
                    Files.writeString(SEED_FILE, SimpleJson.formatJson(defaultCatalog()), StandardCharsets.UTF_8);
                }
                if (!Files.exists(USERS_FILE)) {
                    Files.writeString(USERS_FILE, SimpleJson.formatJson(defaultUsersList()), StandardCharsets.UTF_8);
                }
                if (!Files.exists(ORDERS_FILE)) {
                    Files.writeString(ORDERS_FILE, "[]", StandardCharsets.UTF_8);
                }
                if (!Files.exists(MESSAGES_FILE)) {
                    Files.writeString(MESSAGES_FILE, "[]", StandardCharsets.UTF_8);
                }
                if (!Files.exists(SUBSCRIBERS_FILE)) {
                    Files.writeString(SUBSCRIBERS_FILE, "[]", StandardCharsets.UTF_8);
                }
                if (!Files.exists(SETTINGS_FILE)) {
                    Files.writeString(SETTINGS_FILE, SimpleJson.formatJson(defaultSettings()), StandardCharsets.UTF_8);
                }
                if (!Files.exists(REVIEWS_FILE)) {
                    Files.writeString(REVIEWS_FILE, "[]", StandardCharsets.UTF_8);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private static List<Map<String, Object>> defaultUsersList() {
        List<Map<String, Object>> defaultUsers = new ArrayList<>();
        Map<String, Object> demoUser = new LinkedHashMap<>();
        demoUser.put("id", "USR-101");
        demoUser.put("name", "Demo Member");
        demoUser.put("email", "user@solasta.io");
        String salt = generateSalt();
        demoUser.put("salt", salt);
        demoUser.put("passwordHash", hashPassword("password123", salt));
        demoUser.put("role", "consumer");
        demoUser.put("verified", true);
        demoUser.put("joined", "2026-11-18");
        defaultUsers.add(demoUser);
        return defaultUsers;
    }

    private static Map<String, Object> defaultSettings() {
        Map<String, Object> settings = new LinkedHashMap<>();
        settings.put("ticker", "● LIVE DROP // DROP_35 // URBAN CODE");
        settings.put("headline", "Fresh Cuts And Bold Statement Streetwear Designed For The Ultimate Urban Playground");
        return settings;
    }

    private static List<Map<String, Object>> defaultCatalog() {
        List<Map<String, Object>> list = new ArrayList<>();
        list.add(makeSeedProduct(1, "Forest Bermuda Shorts", 899.0, "Best Seller", "Bottoms", 18,
                "https://images.unsplash.com/photo-1591195853828-11db59a44f6b?auto=format&fit=crop&w=600&q=80",
                "Relaxed heavyweight forest-green cotton fleece shorts with raw hem cut and retro contrast seams."));
        list.add(makeSeedProduct(2, "LOVE ALWAYS WIN Printed Sweatshirt", 1299.0, "Best Seller", "Hoodies", 12,
                "https://images.unsplash.com/photo-1556905055-8f358a7a47b2?auto=format&fit=crop&w=600&q=80",
                "High-density screenprint graphic on heavy 450GSM loopback terry cloth. Oversized drop-shoulder aesthetic."));
        list.add(makeSeedProduct(3, "Camouflage Bandana", 399.0, "Last Chance", "Accessories", 7,
                "https://images.unsplash.com/photo-1608231387042-66d1773070a5?auto=format&fit=crop&w=600&q=80",
                "100% ripstop cotton bandana with custom urban camo print and raw stitched edges."));
        list.add(makeSeedProduct(4, "Sonic Tech Utility Cargo Pant", 1199.0, "Streetwear", "Bottoms", 20,
                "https://images.unsplash.com/photo-1624378439575-d8705ad7ae80?auto=format&fit=crop&w=600&q=80",
                "Heavyweight reinforced ballistic techwear cargo pants with modular magnetic pockets."));
        list.add(makeSeedProduct(5, "Cyberpunk Boxy Graphic Tee", 699.0, "New Arrival", "Tees", 25,
                "https://images.unsplash.com/photo-1521572267360-ee0c2909d518?auto=format&fit=crop&w=600&q=80",
                "280GSM heavy combed cotton with high-density distressed cyberpunk neon screenprint and drop shoulders."));
        list.add(makeSeedProduct(6, "Acid-Wash Oversized Heavyweight Hoodie", 1599.0, "Best Seller", "Hoodies", 15,
                "https://images.unsplash.com/photo-1509631179647-0177331693ae?auto=format&fit=crop&w=600&q=80",
                "Vintage mineral-washed 480GSM French terry with double-layered hood, ribbed cuffs, and raw street drape."));
        list.add(makeSeedProduct(7, "Reflective Tactical Crossbody Bag", 549.0, "Accessories", "Accessories", 14,
                "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?auto=format&fit=crop&w=600&q=80",
                "Weatherproof ballistic Cordura chest rig with Fidlock magnetic closures and 3M reflective accent strips."));
        list.add(makeSeedProduct(8, "Monochrome Skater Wide-Leg Jeans", 1499.0, "Streetwear", "Bottoms", 11,
                "https://images.unsplash.com/photo-1541099649105-f69ad21f3246?auto=format&fit=crop&w=600&q=80",
                "14oz rigid Japanese selvedge denim featuring extreme baggy skater cut, custom rivets, and vintage fade wash."));
        list.add(makeSeedProduct(9, "Velocity Mesh Training Tank", 599.0, "Workout", "Workout", 19,
                "https://images.unsplash.com/photo-1581655353564-df123a1eb820?auto=format&fit=crop&w=600&q=80",
                "Ultra-breathable micro-perforated athletic mesh engineered for gym workouts, moisture wicking, and layering."));
        list.add(makeSeedProduct(10, "Archive Distressed Dad Cap", 449.0, "Accessories", "Accessories", 16,
                "https://images.unsplash.com/photo-1588850561407-ed78c282e89b?auto=format&fit=crop&w=600&q=80",
                "Washed twill 6-panel unstructured dad hat featuring antique brass buckle and tonal SOLASTA urban embroidery."));
        return list;
    }

    private static Map<String, Object> makeSeedProduct(int id, String title, double price, String tag, String category, int stock, String image, String desc) {
        Map<String, Object> p = new LinkedHashMap<>();
        p.put("id", id);
        p.put("title", title);
        p.put("name", title);
        p.put("price", price);
        p.put("tag", tag);
        p.put("category", category);
        p.put("stock", stock);
        p.put("image", image);
        p.put("desc", desc);
        p.put("description", desc);
        return p;
    }

    // ---------- CRYPTO & SECURITY UTILITIES ----------
    public static String generateSalt() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }

    public static String hashPassword(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest((password + ":" + salt).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            return password;
        }
    }

    public static String signJwt(Map<String, Object> claims) {
        try {
            String header = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
            String headerB64 = Base64.getUrlEncoder().withoutPadding().encodeToString(header.getBytes(StandardCharsets.UTF_8));
            String payload = SimpleJson.formatJson(claims);
            String payloadB64 = Base64.getUrlEncoder().withoutPadding().encodeToString(payload.getBytes(StandardCharsets.UTF_8));
            String data = headerB64 + "." + payloadB64;

            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(JWT_SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] sigBytes = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            String sigB64 = Base64.getUrlEncoder().withoutPadding().encodeToString(sigBytes);
            return data + "." + sigB64;
        } catch (Exception e) {
            throw new RuntimeException("JWT signing failed: " + e.getMessage(), e);
        }
    }

    public static Map<String, Object> verifyJwt(String token) {
        if (token == null || token.trim().isEmpty()) return null;
        token = token.trim();
        if (token.startsWith("Bearer ") || token.startsWith("bearer ")) {
            token = token.substring(7).trim();
        }
        String[] parts = token.split("\\.");
        if (parts.length != 3) return null;
        try {
            String data = parts[0] + "." + parts[1];
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(JWT_SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] expectedSig = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            byte[] actualSig = Base64.getUrlDecoder().decode(parts[2]);
            if (!MessageDigest.isEqual(expectedSig, actualSig)) return null;

            String payloadJson = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
            Map<String, Object> claims = SimpleJson.parseObject(payloadJson);
            if (claims.containsKey("exp")) {
                Object expObj = claims.get("exp");
                long exp = 0;
                if (expObj instanceof Number n) exp = n.longValue();
                else exp = Long.parseLong(expObj.toString());
                if (System.currentTimeMillis() / 1000 > exp) return null; // Token Expired
            }
            return claims;
        } catch (Exception e) {
            return null;
        }
    }

    static class CombinedHandler implements HttpHandler {
        private static final Pattern PRODUCT_BY_ID = Pattern.compile("^/api(?:/admin)?/products/(\\d+)$");
        private static final Pattern PRODUCT_REVIEWS_BY_ID = Pattern.compile("^/api/products/(\\d+)/reviews$");
        private static final Pattern ORDER_STATUS_BY_ID = Pattern.compile("^/api/admin/orders/([^/]+)/status$");
        private static final Pattern MESSAGE_STATUS_BY_ID = Pattern.compile("^/api/admin/messages/([^/]+)/status$");

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod().toUpperCase();

            // 1. CORS Preflight
            if ("OPTIONS".equals(method)) {
                sendCorsHeaders(exchange);
                exchange.sendResponseHeaders(204, -1);
                exchange.close();
                return;
            }

            try {
                // 2. API Routes
                if (path.startsWith("/api/")) {
                    handleApi(exchange, path, method);
                    return;
                }

                // 3. Static Files
                handleStatic(exchange, path);
            } catch (Exception e) {
                e.printStackTrace();
                sendJson(exchange, 500, "{\"error\":\"" + escapeJson(e.getMessage() != null ? e.getMessage() : "SERVER ERROR") + "\"}");
            }
        }

        private Map<String, Object> requireAuth(HttpExchange exchange) throws IOException {
            String auth = exchange.getRequestHeaders().getFirst("Authorization");
            Map<String, Object> claims = verifyJwt(auth);
            if (claims == null) {
                sendJson(exchange, 401, "{\"error\":\"UNAUTHORIZED: VALID LOGIN TOKEN REQUIRED\"}");
                return null;
            }
            return claims;
        }

        private boolean requireAdmin(HttpExchange exchange) throws IOException {
            Map<String, Object> claims = requireAuth(exchange);
            if (claims == null) return false;
            if (!"admin".equals(claims.get("role"))) {
                sendJson(exchange, 403, "{\"error\":\"FORBIDDEN: ADMIN CLEARANCE REQUIRED\"}");
                return false;
            }
            return true;
        }

        private void handleApi(HttpExchange exchange, String path, String method) throws IOException {
            // Pattern: /api/products/:id/reviews
            Matcher mRev = PRODUCT_REVIEWS_BY_ID.matcher(path);
            if (mRev.matches()) {
                int prodId = Integer.parseInt(mRev.group(1));
                if ("GET".equals(method)) {
                    handleGetProductReviews(exchange, prodId);
                } else if ("POST".equals(method)) {
                    handlePostProductReview(exchange, prodId);
                } else {
                    sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                }
                return;
            }

            // Pattern: /api/products/:id or /api/admin/products/:id
            Matcher mProd = PRODUCT_BY_ID.matcher(path);
            if (mProd.matches()) {
                int id = Integer.parseInt(mProd.group(1));
                if ("PUT".equals(method) || "PATCH".equals(method)) {
                    if (requireAdmin(exchange)) handleUpdateProduct(exchange, id);
                } else if ("DELETE".equals(method)) {
                    if (requireAdmin(exchange)) handleDeleteProduct(exchange, id);
                } else if ("GET".equals(method)) {
                    handleGetProduct(exchange, id);
                } else {
                    sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                }
                return;
            }

            // Pattern: /api/admin/orders/:id/status
            Matcher mOrd = ORDER_STATUS_BY_ID.matcher(path);
            if (mOrd.matches() && ("POST".equals(method) || "PUT".equals(method) || "PATCH".equals(method))) {
                if (requireAdmin(exchange)) {
                    handleUpdateOrderStatus(exchange, mOrd.group(1));
                }
                return;
            }

            // Pattern: /api/admin/messages/:id/status
            Matcher mMsg = MESSAGE_STATUS_BY_ID.matcher(path);
            if (mMsg.matches() && ("POST".equals(method) || "PUT".equals(method) || "PATCH".equals(method))) {
                if (requireAdmin(exchange)) {
                    handleUpdateMessageStatus(exchange, mMsg.group(1));
                }
                return;
            }

            if ("/api/products".equals(path) || "/api/admin/products".equals(path)) {
                if ("GET".equals(method)) {
                    if (path.startsWith("/api/admin/") && !requireAdmin(exchange)) return;
                    handleGetProducts(exchange);
                } else if ("POST".equals(method)) {
                    if (requireAdmin(exchange)) handlePostProduct(exchange);
                } else {
                    sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                }
                return;
            }

            if ("/api/admin/products/bulk".equals(path)) {
                if ("POST".equals(method)) {
                    if (requireAdmin(exchange)) handleBulkImportProducts(exchange);
                } else {
                    sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                }
                return;
            }

            if ("/api/admin/data".equals(path)) {
                if (requireAdmin(exchange)) handleAdminData(exchange);
                return;
            }

            if ("/api/admin/orders".equals(path)) {
                if ("GET".equals(method)) {
                    if (requireAdmin(exchange)) handleGetOrders(exchange);
                } else {
                    sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                }
                return;
            }

            if ("/api/admin/orders/status".equals(path)) {
                if (requireAdmin(exchange)) handleUpdateOrderStatus(exchange, null);
                return;
            }

            if ("/api/admin/settings".equals(path)) {
                if ("PUT".equals(method) || "POST".equals(method)) {
                    if (requireAdmin(exchange)) handleUpdateSettings(exchange);
                } else if ("GET".equals(method)) {
                    if (requireAdmin(exchange)) handleGetSettings(exchange);
                } else {
                    sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                }
                return;
            }

            if ("/api/admin/reset".equals(path)) {
                if ("POST".equals(method)) {
                    if (requireAdmin(exchange)) handleAdminReset(exchange);
                } else {
                    sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                }
                return;
            }

            switch (path) {
                case "/api/smart-bundle" -> {
                    if ("POST".equals(method)) handleSmartBundle(exchange);
                    else sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                }
                case "/api/orders" -> {
                    if ("POST".equals(method)) handleCreateOrder(exchange);
                    else if ("GET".equals(method)) {
                        if (requireAdmin(exchange)) handleGetOrders(exchange);
                    } else sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                }
                case "/api/my-orders" -> {
                    if ("GET".equals(method)) handleMyOrders(exchange);
                    else sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                }
                case "/api/orders/track" -> handleOrderTrack(exchange);
                case "/api/reviews" -> {
                    if ("GET".equals(method)) handleGetAllReviews(exchange);
                    else sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                }
                case "/api/settings" -> handleGetSettings(exchange);
                // Authentication & Account Routes
                case "/api/auth/admin" -> handleAdminLogin(exchange);
                case "/api/auth/login" -> handleConsumerLogin(exchange);
                case "/api/auth/register" -> handleRegister(exchange);
                case "/api/auth/verify-email" -> handleVerifyEmail(exchange);
                case "/api/auth/resend-code" -> handleResendVerifyCode(exchange);
                case "/api/auth/forgot-password" -> handleForgotPassword(exchange);
                case "/api/auth/reset-password" -> handleResetPassword(exchange);
                case "/api/me" -> handleMe(exchange);

                case "/api/contact" -> handleContact(exchange);
                case "/api/subscribe" -> handleSubscribe(exchange);
                default -> sendJson(exchange, 404, "{\"error\":\"NOT FOUND\"}");
            }
        }

        // ================= PRODUCT CRUD =================
        private void handleGetProducts(HttpExchange exchange) throws IOException {
            synchronized (DB_LOCK) {
                if (!Files.exists(SEED_FILE)) {
                    sendJson(exchange, 200, "[]");
                    return;
                }
                String rawJson = Files.readString(SEED_FILE, StandardCharsets.UTF_8);
                sendJson(exchange, 200, rawJson);
            }
        }

        private void handleGetProduct(HttpExchange exchange, int id) throws IOException {
            List<Map<String, Object>> products = loadSeedProducts();
            for (Map<String, Object> p : products) {
                Object idObj = p.get("id");
                if ((idObj instanceof Number n && n.intValue() == id) || String.valueOf(id).equals(String.valueOf(idObj))) {
                    sendJson(exchange, 200, SimpleJson.formatJson(p));
                    return;
                }
            }
            sendJson(exchange, 404, "{\"error\":\"PRODUCT NOT FOUND\"}");
        }

        private void handlePostProduct(HttpExchange exchange) throws IOException {
            String body = readBody(exchange);
            Map<String, Object> map = SimpleJson.parseObject(body);

            String title = (String) map.getOrDefault("title", map.get("name"));
            if (title == null || title.trim().isEmpty()) {
                sendJson(exchange, 400, "{\"error\":\"PRODUCT TITLE / NAME IS REQUIRED\"}");
                return;
            }

            Object priceObj = map.get("price");
            double price = 0;
            if (priceObj instanceof Number n) {
                price = n.doubleValue();
            } else if (priceObj != null) {
                try { price = Double.parseDouble(priceObj.toString().trim()); }
                catch (NumberFormatException e) {
                    sendJson(exchange, 400, "{\"error\":\"VALID NON-NEGATIVE PRICE REQUIRED\"}");
                    return;
                }
            } else {
                sendJson(exchange, 400, "{\"error\":\"PRICE IS REQUIRED\"}");
                return;
            }

            if (price < 0) {
                sendJson(exchange, 400, "{\"error\":\"VALID NON-NEGATIVE PRICE REQUIRED\"}");
                return;
            }

            String tag = (String) map.getOrDefault("tag", map.getOrDefault("category", "New Arrival"));
            String desc = (String) map.getOrDefault("desc", map.getOrDefault("description", "Archival release street collection."));
            String image = (String) map.getOrDefault("image", "https://images.unsplash.com/photo-1556905055-8f358a7a47b2?auto=format&fit=crop&w=600&q=80");
            int stock = 15;
            Object stockObj = map.get("stock");
            if (stockObj instanceof Number n) stock = n.intValue();
            else if (stockObj != null) {
                try { stock = Integer.parseInt(stockObj.toString().trim()); } catch (Exception ignored) {}
            }

            List<Map<String, Object>> products = loadSeedProducts();
            int maxId = 0;
            for (Map<String, Object> p : products) {
                Object idObj = p.get("id");
                if (idObj instanceof Number n) {
                    maxId = Math.max(maxId, n.intValue());
                }
            }
            int newId = maxId + 1;

            Map<String, Object> newProduct = new LinkedHashMap<>();
            newProduct.put("id", newId);
            newProduct.put("title", title);
            newProduct.put("name", title);
            newProduct.put("price", Math.round(price * 100.0) / 100.0);
            newProduct.put("tag", tag);
            newProduct.put("category", tag);
            newProduct.put("stock", Math.max(0, stock));
            newProduct.put("image", image);
            newProduct.put("desc", desc);
            newProduct.put("description", desc);

            products.add(newProduct);
            Files.writeString(SEED_FILE, SimpleJson.formatJson(products), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            sendJson(exchange, 201, SimpleJson.formatJson(newProduct));
        }

        private void handleUpdateProduct(HttpExchange exchange, int id) throws IOException {
            String body = readBody(exchange);
            Map<String, Object> map = SimpleJson.parseObject(body);

            List<Map<String, Object>> products = loadSeedProducts();
            Map<String, Object> target = null;
            for (Map<String, Object> p : products) {
                Object idObj = p.get("id");
                if ((idObj instanceof Number n && n.intValue() == id) || String.valueOf(id).equals(String.valueOf(idObj))) {
                    target = p;
                    break;
                }
            }

            if (target == null) {
                sendJson(exchange, 404, "{\"error\":\"PRODUCT NOT FOUND\"}");
                return;
            }

            if (map.containsKey("title") || map.containsKey("name")) {
                String title = (String) map.getOrDefault("title", map.get("name"));
                if (title != null && !title.trim().isEmpty()) {
                    target.put("title", title.trim());
                    target.put("name", title.trim());
                }
            }

            if (map.containsKey("price")) {
                Object priceObj = map.get("price");
                double price = -1;
                if (priceObj instanceof Number n) {
                    price = n.doubleValue();
                } else if (priceObj != null) {
                    try { price = Double.parseDouble(priceObj.toString().trim()); } catch (Exception ignored) {}
                }
                if (price >= 0) {
                    target.put("price", Math.round(price * 100.0) / 100.0);
                }
            }

            if (map.containsKey("tag") || map.containsKey("category")) {
                String tag = (String) map.getOrDefault("tag", map.get("category"));
                if (tag != null && !tag.trim().isEmpty()) {
                    target.put("tag", tag.trim());
                    target.put("category", tag.trim());
                }
            }

            if (map.containsKey("stock")) {
                Object stockObj = map.get("stock");
                int stock = -1;
                if (stockObj instanceof Number n) {
                    stock = n.intValue();
                } else if (stockObj != null) {
                    try { stock = Integer.parseInt(stockObj.toString().trim()); } catch (Exception ignored) {}
                }
                if (stock >= 0) {
                    target.put("stock", stock);
                }
            }

            if (map.containsKey("image")) {
                String image = (String) map.get("image");
                if (image != null && !image.trim().isEmpty()) {
                    target.put("image", image.trim());
                }
            }

            if (map.containsKey("desc") || map.containsKey("description")) {
                String desc = (String) map.getOrDefault("desc", map.get("description"));
                if (desc != null) {
                    target.put("desc", desc.trim());
                    target.put("description", desc.trim());
                }
            }

            Files.writeString(SEED_FILE, SimpleJson.formatJson(products), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            sendJson(exchange, 200, SimpleJson.formatJson(target));
        }

        private void handleDeleteProduct(HttpExchange exchange, int id) throws IOException {
            synchronized (DB_LOCK) {
                List<Map<String, Object>> products = loadSeedProducts();
                boolean removed = products.removeIf(p -> {
                    Object idObj = p.get("id");
                    return (idObj instanceof Number n && n.intValue() == id) || String.valueOf(id).equals(String.valueOf(idObj));
                });

                if (!removed) {
                    sendJson(exchange, 404, "{\"error\":\"PRODUCT NOT FOUND\"}");
                    return;
                }

                saveSeedProducts(products);
                sendJson(exchange, 200, "{\"ok\":true,\"message\":\"PRODUCT DELETED FROM DATABASE\"}");
            }
        }

        private void handleBulkImportProducts(HttpExchange exchange) throws IOException {
            String body = readBody(exchange);
            Map<String, Object> req = SimpleJson.parseObject(body);
            Object arrObj = req.get("products");
            if (!(arrObj instanceof List<?> rawList) || rawList.isEmpty()) {
                sendJson(exchange, 400, "{\"error\":\"PRODUCTS ARRAY IS REQUIRED FOR BULK IMPORT\"}");
                return;
            }

            synchronized (DB_LOCK) {
                List<Map<String, Object>> products = loadSeedProducts();
                int maxId = 0;
                for (Map<String, Object> p : products) {
                    Object idObj = p.get("id");
                    if (idObj instanceof Number n) maxId = Math.max(maxId, n.intValue());
                }

                int imported = 0;
                for (Object item : rawList) {
                    if (!(item instanceof Map<?, ?> m)) continue;
                    String title = m.get("title") != null ? String.valueOf(m.get("title")).trim() : "";
                    if (title.isEmpty()) continue;

                    double price = 19.99;
                    Object pObj = m.get("price");
                    if (pObj instanceof Number n) price = Math.max(0, n.doubleValue());
                    else if (pObj != null) {
                        try { price = Math.max(0, Double.parseDouble(pObj.toString().trim())); } catch (Exception ignored) {}
                    }

                    int stock = 20;
                    Object sObj = m.get("stock");
                    if (sObj instanceof Number n) stock = Math.max(0, n.intValue());
                    else if (sObj != null) {
                        try { stock = Math.max(0, Integer.parseInt(sObj.toString().trim())); } catch (Exception ignored) {}
                    }

                    String tag = m.get("tag") != null && !String.valueOf(m.get("tag")).isBlank()
                            ? String.valueOf(m.get("tag")).trim() : "New Arrival";
                    String image = m.get("image") != null && !String.valueOf(m.get("image")).isBlank()
                            ? String.valueOf(m.get("image")).trim()
                            : "https://images.unsplash.com/photo-1556905055-8f358a7a47b2?auto=format&fit=crop&w=600&q=80";
                    String desc = m.get("desc") != null && !String.valueOf(m.get("desc")).isBlank()
                            ? String.valueOf(m.get("desc")).trim() : "Imported streetwear drop.";

                    maxId++;
                    products.add(makeSeedProduct(maxId, title, Math.round(price * 100.0) / 100.0, tag, tag, stock, image, desc));
                    imported++;
                }

                saveSeedProducts(products);
                sendJson(exchange, 200, "{\"ok\":true,\"imported\":" + imported + "}");
            }
        }

        private void handleGetSettings(HttpExchange exchange) throws IOException {
            Map<String, Object> settings = loadSettings();
            sendJson(exchange, 200, SimpleJson.formatJson(settings));
        }

        private void handleUpdateSettings(HttpExchange exchange) throws IOException {
            String body = readBody(exchange);
            Map<String, Object> req = SimpleJson.parseObject(body);
            synchronized (DB_LOCK) {
                Map<String, Object> settings = loadSettings();
                if (req.containsKey("ticker") && req.get("ticker") != null && !String.valueOf(req.get("ticker")).isBlank()) {
                    settings.put("ticker", String.valueOf(req.get("ticker")).trim());
                }
                if (req.containsKey("headline") && req.get("headline") != null && !String.valueOf(req.get("headline")).isBlank()) {
                    settings.put("headline", String.valueOf(req.get("headline")).trim());
                }
                saveSettings(settings);
                sendJson(exchange, 200, SimpleJson.formatJson(settings));
            }
        }

        private void handleAdminReset(HttpExchange exchange) throws IOException {
            synchronized (DB_LOCK) {
                saveSeedProducts(defaultCatalog());
                saveOrders(new ArrayList<>());
                saveUsers(defaultUsersList());
                saveMessages(new ArrayList<>());
                saveSubscribers(new ArrayList<>());
                saveSettings(defaultSettings());
                saveReviews(new ArrayList<>());
            }
            sendJson(exchange, 200, "{\"ok\":true,\"message\":\"DATABASE RESET TO FACTORY DEFAULTS\"}");
        }

        private void handleUpdateMessageStatus(HttpExchange exchange, String msgId) throws IOException {
            String body = readBody(exchange);
            Map<String, Object> req = SimpleJson.parseObject(body);
            synchronized (DB_LOCK) {
                List<Map<String, Object>> msgs = loadMessages();
                Map<String, Object> target = null;
                for (Map<String, Object> m : msgs) {
                    if (msgId.equalsIgnoreCase(String.valueOf(m.get("id")))) {
                        target = m;
                        break;
                    }
                }
                if (target == null) {
                    sendJson(exchange, 404, "{\"error\":\"MESSAGE NOT FOUND\"}");
                    return;
                }
                String current = String.valueOf(target.getOrDefault("status", "Pending"));
                String next = req.get("status") != null ? String.valueOf(req.get("status"))
                        : ("Resolved".equalsIgnoreCase(current) ? "Pending" : "Resolved");
                target.put("status", next);
                saveMessages(msgs);
                sendJson(exchange, 200, SimpleJson.formatJson(target));
            }
        }

        private void handleGetAllReviews(HttpExchange exchange) throws IOException {
            List<Map<String, Object>> reviews = loadReviews();
            sendJson(exchange, 200, SimpleJson.formatJson(reviews));
        }

        private void handleGetProductReviews(HttpExchange exchange, int prodId) throws IOException {
            List<Map<String, Object>> reviews = loadReviews();
            List<Map<String, Object>> matched = new ArrayList<>();
            for (Map<String, Object> r : reviews) {
                Object pid = r.get("productId");
                if ((pid instanceof Number n && n.intValue() == prodId) || String.valueOf(prodId).equals(String.valueOf(pid))) {
                    matched.add(r);
                }
            }
            sendJson(exchange, 200, SimpleJson.formatJson(matched));
        }

        private void handlePostProductReview(HttpExchange exchange, int prodId) throws IOException {
            Map<String, Object> claims = requireAuth(exchange);
            if (claims == null) return;

            String body = readBody(exchange);
            Map<String, Object> req = SimpleJson.parseObject(body);
            int rating = 5;
            Object ratingObj = req.get("rating");
            if (ratingObj instanceof Number n) rating = Math.min(5, Math.max(1, n.intValue()));
            else if (ratingObj != null) {
                try { rating = Math.min(5, Math.max(1, Integer.parseInt(ratingObj.toString().trim()))); } catch (Exception ignored) {}
            }

            String comment = req.get("comment") != null ? String.valueOf(req.get("comment")).trim() : "";
            if (comment.isEmpty()) {
                sendJson(exchange, 400, "{\"error\":\"REVIEW COMMENT IS REQUIRED\"}");
                return;
            }

            synchronized (DB_LOCK) {
                List<Map<String, Object>> products = loadSeedProducts();
                boolean prodExists = false;
                for (Map<String, Object> p : products) {
                    Object idObj = p.get("id");
                    if ((idObj instanceof Number n && n.intValue() == prodId) || String.valueOf(prodId).equals(String.valueOf(idObj))) {
                        prodExists = true;
                        break;
                    }
                }
                if (!prodExists) {
                    sendJson(exchange, 404, "{\"error\":\"PRODUCT NOT FOUND\"}");
                    return;
                }

                Map<String, Object> review = new LinkedHashMap<>();
                review.put("id", "REV-" + (1000 + new Random().nextInt(9000)));
                review.put("productId", prodId);
                review.put("author", claims.getOrDefault("name", "SOLASTA Member"));
                review.put("email", claims.getOrDefault("sub", ""));
                review.put("verified", Boolean.TRUE.equals(claims.get("verified")) || "admin".equals(claims.get("role")));
                review.put("rating", rating);
                review.put("comment", comment);
                review.put("date", Instant.now().toString().split("T")[0]);

                List<Map<String, Object>> reviews = loadReviews();
                reviews.add(0, review);
                saveReviews(reviews);
                sendJson(exchange, 201, SimpleJson.formatJson(review));
            }
        }

        // ================= ORDER PROCESSING & INVENTORY DECREMENT =================
        private void handleCreateOrder(HttpExchange exchange) throws IOException {
            String body = readBody(exchange);
            Map<String, Object> req = SimpleJson.parseObject(body);

            // Optional authenticated user binding
            Map<String, Object> claims = verifyJwt(exchange.getRequestHeaders().getFirst("Authorization"));
            String accountEmail = claims != null ? String.valueOf(claims.getOrDefault("sub", "")).trim().toLowerCase() : "";

            String name = String.valueOf(req.getOrDefault("name", "Customer")).trim();
            String email = String.valueOf(req.getOrDefault("email", accountEmail)).trim().toLowerCase();
            String address = String.valueOf(req.getOrDefault("address", "")).trim();
            String payment = String.valueOf(req.getOrDefault("payment", "Card")).trim();
            String promoCode = req.get("promoCode") != null ? String.valueOf(req.get("promoCode")).trim() : "";
            boolean promoFlag = Boolean.TRUE.equals(req.get("promo"));

            if (name.isEmpty() || email.isEmpty() || address.isEmpty()) {
                sendJson(exchange, 400, "{\"error\":\"NAME, EMAIL, AND DELIVERY ADDRESS ARE REQUIRED\"}");
                return;
            }

            Object itemsObj = req.get("items");
            List<Map<String, Object>> itemsList = new ArrayList<>();
            if (itemsObj instanceof List<?> rawList) {
                for (Object it : rawList) {
                    if (it instanceof Map<?, ?> m) {
                        Map<String, Object> itemMap = new LinkedHashMap<>();
                        for (Map.Entry<?, ?> e : m.entrySet()) {
                            itemMap.put(String.valueOf(e.getKey()), e.getValue());
                        }
                        itemsList.add(itemMap);
                    }
                }
            }

            if (itemsList.isEmpty()) {
                sendJson(exchange, 400, "{\"error\":\"NO ITEMS IN ORDER PAYLOAD\"}");
                return;
            }

            synchronized (DB_LOCK) {
                List<Map<String, Object>> products = loadSeedProducts();
                List<Map<String, Object>> lineDetails = new ArrayList<>();
                List<String> itemSummaries = new ArrayList<>();
                double subtotal = 0;
                int totalUnits = 0;

                // Validate stock and resolve all products before mutating inventory
                Map<Integer, Integer> requestedQtyByProd = new LinkedHashMap<>();
                for (Map<String, Object> item : itemsList) {
                    int prodId = -1;
                    Object idObj = item.get("id");
                    if (idObj instanceof Number n) prodId = n.intValue();
                    else if (idObj != null) {
                        try { prodId = Integer.parseInt(idObj.toString().trim()); } catch (Exception ignored) {}
                    }
                    int qty = 1;
                    Object qtyObj = item.get("qty");
                    if (qtyObj instanceof Number n) qty = Math.max(1, n.intValue());
                    else if (qtyObj != null) {
                        try { qty = Math.max(1, Integer.parseInt(qtyObj.toString().trim())); } catch (Exception ignored) {}
                    }
                    requestedQtyByProd.merge(prodId, qty, Integer::sum);
                }

                for (Map.Entry<Integer, Integer> entry : requestedQtyByProd.entrySet()) {
                    int prodId = entry.getKey();
                    int reqQty = entry.getValue();
                    Map<String, Object> matchedProduct = findProductById(products, prodId);
                    if (matchedProduct == null) {
                        sendJson(exchange, 404, "{\"error\":\"PRODUCT #" + prodId + " NO LONGER EXISTS\"}");
                        return;
                    }
                    int available = matchedProduct.get("stock") instanceof Number n ? n.intValue() : 0;
                    if (available < reqQty) {
                        String title = String.valueOf(matchedProduct.getOrDefault("title", "Product"));
                        sendJson(exchange, 409, "{\"error\":\"INSUFFICIENT STOCK FOR " + escapeJson(title.toUpperCase()) + " (" + available + " LEFT)\"}");
                        return;
                    }
                }

                for (Map<String, Object> item : itemsList) {
                    int prodId = -1;
                    Object idObj = item.get("id");
                    if (idObj instanceof Number n) prodId = n.intValue();
                    else if (idObj != null) {
                        try { prodId = Integer.parseInt(idObj.toString().trim()); } catch (Exception ignored) {}
                    }

                    int qty = 1;
                    Object qtyObj = item.get("qty");
                    if (qtyObj instanceof Number n) qty = Math.max(1, n.intValue());
                    else if (qtyObj != null) {
                        try { qty = Math.max(1, Integer.parseInt(qtyObj.toString().trim())); } catch (Exception ignored) {}
                    }

                    String size = String.valueOf(item.getOrDefault("size", "M"));
                    Map<String, Object> matchedProduct = findProductById(products, prodId);

                    String title = String.valueOf(matchedProduct.getOrDefault("title", "Item"));
                    double price = matchedProduct.get("price") instanceof Number n ? n.doubleValue() : 0.0;

                    subtotal += (price * qty);
                    totalUnits += qty;

                    int currentStock = matchedProduct.get("stock") instanceof Number n ? n.intValue() : 0;
                    matchedProduct.put("stock", Math.max(0, currentStock - qty));

                    Map<String, Object> line = new LinkedHashMap<>();
                    line.put("id", prodId);
                    line.put("title", title);
                    line.put("price", price);
                    line.put("qty", qty);
                    line.put("size", size);
                    lineDetails.add(line);

                    itemSummaries.add(qty + "x " + title + " (" + size + ")");
                }

                // Persist updated inventory back to seed-products.json
                saveSeedProducts(products);

                // Server-side promo verification: 2+ units OR valid URBAN15 promo code
                boolean discountApplied = (totalUnits >= 2) || "URBAN15".equalsIgnoreCase(promoCode) || (promoFlag && promoCode.isEmpty() && totalUnits >= 2);
                double discountAmount = discountApplied ? Math.round((subtotal * 0.15) * 100.0) / 100.0 : 0.0;
                double finalTotal = Math.round(Math.max(0.0, subtotal - discountAmount) * 100.0) / 100.0;

                String orderId = "ORD-" + (1000 + new Random().nextInt(9000));
                String dateIso = Instant.now().toString();

                Map<String, Object> orderRecord = new LinkedHashMap<>();
                orderRecord.put("id", orderId);
                orderRecord.put("customer", name + (email.isEmpty() ? "" : " (" + email + ")"));
                orderRecord.put("name", name);
                orderRecord.put("email", email);
                if (!accountEmail.isEmpty()) {
                    orderRecord.put("userEmail", accountEmail);
                }
                orderRecord.put("address", address);
                orderRecord.put("items", String.join(", ", itemSummaries));
                orderRecord.put("lines", lineDetails);
                orderRecord.put("subtotal", Math.round(subtotal * 100.0) / 100.0);
                orderRecord.put("discount", discountAmount);
                orderRecord.put("total", finalTotal);
                orderRecord.put("payment", payment);
                orderRecord.put("status", "Pending");
                orderRecord.put("date", dateIso);

                // Persist order to orders.json (newest first)
                List<Map<String, Object>> orders = loadOrders();
                orders.add(0, orderRecord);
                saveOrders(orders);

                sendJson(exchange, 201, SimpleJson.formatJson(orderRecord));
            }
        }

        private Map<String, Object> findProductById(List<Map<String, Object>> products, int prodId) {
            for (Map<String, Object> p : products) {
                Object pId = p.get("id");
                if ((pId instanceof Number n && n.intValue() == prodId) || String.valueOf(prodId).equals(String.valueOf(pId))) {
                    return p;
                }
            }
            return null;
        }

        private void handleGetOrders(HttpExchange exchange) throws IOException {
            List<Map<String, Object>> orders = loadOrders();
            sendJson(exchange, 200, SimpleJson.formatJson(orders));
        }

        private void handleMyOrders(HttpExchange exchange) throws IOException {
            Map<String, Object> claims = requireAuth(exchange);
            if (claims == null) return;
            String email = String.valueOf(claims.getOrDefault("sub", "")).trim().toLowerCase();
            List<Map<String, Object>> orders = loadOrders();
            List<Map<String, Object>> mine = new ArrayList<>();
            for (Map<String, Object> o : orders) {
                String oEmail = String.valueOf(o.getOrDefault("email", "")).trim().toLowerCase();
                String uEmail = String.valueOf(o.getOrDefault("userEmail", "")).trim().toLowerCase();
                if (!email.isEmpty() && (email.equals(oEmail) || email.equals(uEmail))) {
                    mine.add(o);
                }
            }
            sendJson(exchange, 200, SimpleJson.formatJson(mine));
        }

        private void handleOrderTrack(HttpExchange exchange) throws IOException {
            String query = exchange.getRequestURI().getQuery();
            String q = "";
            if (query != null && query.contains("q=")) {
                for (String part : query.split("&")) {
                    if (part.startsWith("q=")) {
                        q = URLDecoder.decode(part.substring(2), StandardCharsets.UTF_8).trim().toLowerCase();
                        break;
                    }
                }
            }

            if (q.isEmpty()) {
                sendJson(exchange, 400, "{\"error\":\"ENTER YOUR ORDER ID OR EMAIL ADDRESS TO TRACK\"}");
                return;
            }

            List<Map<String, Object>> orders = loadOrders();
            List<Map<String, Object>> matched = new ArrayList<>();
            for (Map<String, Object> o : orders) {
                String id = String.valueOf(o.getOrDefault("id", "")).trim().toLowerCase();
                String email = String.valueOf(o.getOrDefault("email", "")).trim().toLowerCase();
                if (id.equals(q) || email.equals(q)) {
                    matched.add(o);
                }
            }
            sendJson(exchange, 200, SimpleJson.formatJson(matched));
        }

        private void handleUpdateOrderStatus(HttpExchange exchange, String ordId) throws IOException {
            String body = readBody(exchange);
            Map<String, Object> req = SimpleJson.parseObject(body);

            String targetId = ordId != null ? ordId : (String) req.get("id");
            if (targetId == null || targetId.isBlank()) {
                sendJson(exchange, 400, "{\"error\":\"ORDER ID REQUIRED\"}");
                return;
            }

            synchronized (DB_LOCK) {
                List<Map<String, Object>> orders = loadOrders();
                Map<String, Object> target = null;
                for (Map<String, Object> o : orders) {
                    if (targetId.equalsIgnoreCase(String.valueOf(o.get("id")))) {
                        target = o;
                        break;
                    }
                }

                if (target == null) {
                    sendJson(exchange, 404, "{\"error\":\"ORDER NOT FOUND\"}");
                    return;
                }

                String currentStatus = String.valueOf(target.getOrDefault("status", "Pending"));
                String newStatus = req.get("status") != null ? String.valueOf(req.get("status")).trim() : null;
                if (newStatus == null || newStatus.isEmpty()) {
                    newStatus = switch (currentStatus) {
                        case "Pending" -> "Packed";
                        case "Packed" -> "Shipped";
                        case "Shipped" -> "Delivered";
                        default -> "Pending";
                    };
                }
                target.put("status", newStatus);
                saveOrders(orders);

                sendJson(exchange, 200, SimpleJson.formatJson(target));
            }
        }

        // ================= AUTHENTICATION, JWT, EMAIL VERIFICATION & PASSWORD RESET =================
        private void handleAdminLogin(HttpExchange exchange) throws IOException {
            String body = readBody(exchange);
            Map<String, Object> req = SimpleJson.parseObject(body);
            String email = (String) req.get("email");
            String password = (String) req.get("password");

            if (ADMIN_EMAIL.equalsIgnoreCase(email != null ? email.trim() : "") && ADMIN_PASSWORD.equals(password)) {
                Map<String, Object> claims = new LinkedHashMap<>();
                claims.put("sub", ADMIN_EMAIL);
                claims.put("role", "admin");
                claims.put("name", "ROOT ADMINISTRATOR");
                claims.put("iat", System.currentTimeMillis() / 1000);
                claims.put("exp", (System.currentTimeMillis() / 1000) + (7 * 86400));

                String token = signJwt(claims);
                Map<String, Object> resp = new LinkedHashMap<>();
                resp.put("token", token);

                Map<String, Object> user = new LinkedHashMap<>();
                user.put("role", "admin");
                user.put("name", "ROOT ADMINISTRATOR");
                user.put("email", ADMIN_EMAIL);
                resp.put("user", user);

                sendJson(exchange, 200, SimpleJson.formatJson(resp));
            } else {
                sendJson(exchange, 401, "{\"error\":\"ACCESS DENIED: INVALID ADMIN CREDENTIALS\"}");
            }
        }

        private void handleConsumerLogin(HttpExchange exchange) throws IOException {
            String body = readBody(exchange);
            Map<String, Object> req = SimpleJson.parseObject(body);
            String email = (String) req.get("email");
            String password = (String) req.get("password");

            if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
                sendJson(exchange, 400, "{\"error\":\"EMAIL AND PASSWORD ARE REQUIRED\"}");
                return;
            }

            email = email.trim().toLowerCase();

            // Check if admin credentials entered in consumer box
            if (ADMIN_EMAIL.equalsIgnoreCase(email) && ADMIN_PASSWORD.equals(password)) {
                handleAdminLogin(exchange);
                return;
            }

            List<Map<String, Object>> users = loadUsers();
            Map<String, Object> matchedUser = null;
            for (Map<String, Object> u : users) {
                if (email.equalsIgnoreCase(String.valueOf(u.get("email")))) {
                    matchedUser = u;
                    break;
                }
            }

            if (matchedUser == null) {
                sendJson(exchange, 401, "{\"error\":\"ACCOUNT NOT FOUND. PLEASE REGISTER FIRST.\"}");
                return;
            }

            String salt = (String) matchedUser.get("salt");
            String storedHash = (String) matchedUser.get("passwordHash");
            String inputHash = hashPassword(password, salt);

            if (!inputHash.equals(storedHash)) {
                sendJson(exchange, 401, "{\"error\":\"INVALID CREDENTIALS: PASSWORD DOES NOT MATCH\"}");
                return;
            }

            boolean isVerified = Boolean.TRUE.equals(matchedUser.get("verified"));
            String name = (String) matchedUser.getOrDefault("name", email.split("@")[0]);

            Map<String, Object> claims = new LinkedHashMap<>();
            claims.put("sub", email);
            claims.put("role", "consumer");
            claims.put("name", name);
            claims.put("verified", isVerified);
            claims.put("iat", System.currentTimeMillis() / 1000);
            claims.put("exp", (System.currentTimeMillis() / 1000) + (7 * 86400));

            String token = signJwt(claims);

            Map<String, Object> safeUser = sanitizeUser(matchedUser);
            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("token", token);
            resp.put("user", safeUser);
            sendJson(exchange, 200, SimpleJson.formatJson(resp));
        }

        private void handleRegister(HttpExchange exchange) throws IOException {
            String body = readBody(exchange);
            Map<String, Object> req = SimpleJson.parseObject(body);

            String name = (String) req.getOrDefault("name", "");
            String email = (String) req.getOrDefault("email", "");
            String password = (String) req.getOrDefault("password", "");

            if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
                sendJson(exchange, 400, "{\"error\":\"EMAIL AND PASSWORD ARE REQUIRED\"}");
                return;
            }

            email = email.trim().toLowerCase();
            if (ADMIN_EMAIL.equalsIgnoreCase(email)) {
                sendJson(exchange, 400, "{\"error\":\"RESERVED ROOT ADMIN IDENTIFIER\"}");
                return;
            }

            if (name == null || name.trim().isEmpty()) {
                name = email.split("@")[0];
            }

            List<Map<String, Object>> users = loadUsers();
            for (Map<String, Object> u : users) {
                if (email.equalsIgnoreCase(String.valueOf(u.get("email")))) {
                    sendJson(exchange, 409, "{\"error\":\"ACCOUNT ALREADY EXISTS — PLEASE SIGN IN\"}");
                    return;
                }
            }

            String salt = generateSalt();
            String hash = hashPassword(password, salt);
            String verifyCode = String.format("%06d", 100000 + new Random().nextInt(900000));

            Map<String, Object> newUser = new LinkedHashMap<>();
            newUser.put("id", "USR-" + (100 + users.size() + 1));
            newUser.put("name", name);
            newUser.put("email", email);
            newUser.put("salt", salt);
            newUser.put("passwordHash", hash);
            newUser.put("role", "consumer");
            newUser.put("verified", false);
            newUser.put("verifyCode", verifyCode);
            newUser.put("joined", Instant.now().toString().split("T")[0]);

            users.add(newUser);
            saveUsers(users);

            Map<String, Object> claims = new LinkedHashMap<>();
            claims.put("sub", email);
            claims.put("role", "consumer");
            claims.put("name", name);
            claims.put("verified", false);
            claims.put("iat", System.currentTimeMillis() / 1000);
            claims.put("exp", (System.currentTimeMillis() / 1000) + (7 * 86400));

            String token = signJwt(claims);

            Map<String, Object> safeUser = sanitizeUser(newUser);
            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("token", token);
            resp.put("user", safeUser);
            resp.put("verifyCode", verifyCode);
            resp.put("message", "ACCOUNT CREATED // EMAIL VERIFICATION CODE: " + verifyCode);

            sendJson(exchange, 201, SimpleJson.formatJson(resp));
        }

        private void handleVerifyEmail(HttpExchange exchange) throws IOException {
            String body = readBody(exchange);
            Map<String, Object> req = SimpleJson.parseObject(body);

            String email = (String) req.get("email");
            String code = (String) req.get("code");

            if (email == null || code == null) {
                sendJson(exchange, 400, "{\"error\":\"EMAIL AND VERIFICATION CODE ARE REQUIRED\"}");
                return;
            }

            email = email.trim().toLowerCase();
            code = code.trim();

            List<Map<String, Object>> users = loadUsers();
            Map<String, Object> target = null;
            for (Map<String, Object> u : users) {
                if (email.equalsIgnoreCase(String.valueOf(u.get("email")))) {
                    target = u;
                    break;
                }
            }

            if (target == null) {
                sendJson(exchange, 404, "{\"error\":\"ACCOUNT NOT FOUND\"}");
                return;
            }

            String actualCode = (String) target.get("verifyCode");
            if (actualCode != null && code.equals(actualCode)) {
                target.put("verified", true);
                target.remove("verifyCode");
                saveUsers(users);

                Map<String, Object> claims = new LinkedHashMap<>();
                claims.put("sub", email);
                claims.put("role", "consumer");
                claims.put("name", target.get("name"));
                claims.put("verified", true);
                claims.put("iat", System.currentTimeMillis() / 1000);
                claims.put("exp", (System.currentTimeMillis() / 1000) + (7 * 86400));
                String token = signJwt(claims);

                Map<String, Object> resp = new LinkedHashMap<>();
                resp.put("ok", true);
                resp.put("token", token);
                resp.put("user", sanitizeUser(target));
                resp.put("message", "EMAIL VERIFIED! FULL SYSTEM PRIVILEGES UNLOCKED.");
                sendJson(exchange, 200, SimpleJson.formatJson(resp));
            } else {
                sendJson(exchange, 400, "{\"error\":\"INVALID OR EXPIRED VERIFICATION CODE\"}");
            }
        }

        private void handleResendVerifyCode(HttpExchange exchange) throws IOException {
            String body = readBody(exchange);
            Map<String, Object> req = SimpleJson.parseObject(body);
            String email = (String) req.get("email");
            if (email == null) {
                sendJson(exchange, 400, "{\"error\":\"EMAIL IS REQUIRED\"}");
                return;
            }
            email = email.trim().toLowerCase();

            List<Map<String, Object>> users = loadUsers();
            Map<String, Object> target = null;
            for (Map<String, Object> u : users) {
                if (email.equalsIgnoreCase(String.valueOf(u.get("email")))) {
                    target = u;
                    break;
                }
            }

            if (target == null) {
                sendJson(exchange, 404, "{\"error\":\"ACCOUNT NOT FOUND\"}");
                return;
            }

            String newCode = String.format("%06d", 100000 + new Random().nextInt(900000));
            target.put("verifyCode", newCode);
            saveUsers(users);

            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("ok", true);
            resp.put("verifyCode", newCode);
            resp.put("message", "NEW VERIFICATION CODE TRANSMITTED: " + newCode);
            sendJson(exchange, 200, SimpleJson.formatJson(resp));
        }

        private void handleForgotPassword(HttpExchange exchange) throws IOException {
            String body = readBody(exchange);
            Map<String, Object> req = SimpleJson.parseObject(body);
            String email = (String) req.get("email");
            if (email == null || email.trim().isEmpty()) {
                sendJson(exchange, 400, "{\"error\":\"EMAIL ADDRESS IS REQUIRED\"}");
                return;
            }
            email = email.trim().toLowerCase();

            List<Map<String, Object>> users = loadUsers();
            Map<String, Object> target = null;
            for (Map<String, Object> u : users) {
                if (email.equalsIgnoreCase(String.valueOf(u.get("email")))) {
                    target = u;
                    break;
                }
            }

            if (target == null) {
                sendJson(exchange, 404, "{\"error\":\"NO ACCOUNT FOUND WITH THIS EMAIL ADDRESS\"}");
                return;
            }

            String resetCode = String.format("%06d", 100000 + new Random().nextInt(900000));
            long expiresAt = System.currentTimeMillis() + (15 * 60 * 1000); // 15 mins
            target.put("resetCode", resetCode);
            target.put("resetExpires", expiresAt);
            saveUsers(users);

            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("ok", true);
            resp.put("resetCode", resetCode);
            resp.put("message", "PASSWORD RESET CODE GENERATED: " + resetCode + " (VALID FOR 15 MINUTES)");
            sendJson(exchange, 200, SimpleJson.formatJson(resp));
        }

        private void handleResetPassword(HttpExchange exchange) throws IOException {
            String body = readBody(exchange);
            Map<String, Object> req = SimpleJson.parseObject(body);
            String email = (String) req.get("email");
            String code = (String) req.get("code");
            String newPassword = (String) req.get("newPassword");

            if (email == null || code == null || newPassword == null || newPassword.trim().isEmpty()) {
                sendJson(exchange, 400, "{\"error\":\"EMAIL, RESET CODE, AND NEW PASSWORD ARE REQUIRED\"}");
                return;
            }

            email = email.trim().toLowerCase();
            code = code.trim();

            List<Map<String, Object>> users = loadUsers();
            Map<String, Object> target = null;
            for (Map<String, Object> u : users) {
                if (email.equalsIgnoreCase(String.valueOf(u.get("email")))) {
                    target = u;
                    break;
                }
            }

            if (target == null) {
                sendJson(exchange, 404, "{\"error\":\"ACCOUNT NOT FOUND\"}");
                return;
            }

            String actualCode = (String) target.get("resetCode");
            Object expObj = target.get("resetExpires");
            long expiresAt = expObj instanceof Number n ? n.longValue() : 0;

            if (actualCode == null || !code.equals(actualCode) || System.currentTimeMillis() > expiresAt) {
                sendJson(exchange, 400, "{\"error\":\"INVALID OR EXPIRED RESET CODE\"}");
                return;
            }

            String newSalt = generateSalt();
            String newHash = hashPassword(newPassword.trim(), newSalt);
            target.put("salt", newSalt);
            target.put("passwordHash", newHash);
            target.remove("resetCode");
            target.remove("resetExpires");
            saveUsers(users);

            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("ok", true);
            resp.put("message", "PASSWORD RESET SUCCESSFUL! PLEASE SIGN IN WITH YOUR NEW PASSWORD.");
            sendJson(exchange, 200, SimpleJson.formatJson(resp));
        }

        private void handleMe(HttpExchange exchange) throws IOException {
            String auth = exchange.getRequestHeaders().getFirst("Authorization");
            Map<String, Object> claims = verifyJwt(auth);

            if (claims == null) {
                sendJson(exchange, 401, "{\"error\":\"UNAUTHORIZED: INVALID OR EXPIRED JWT TOKEN\"}");
                return;
            }

            String role = (String) claims.get("role");
            if ("admin".equals(role)) {
                sendJson(exchange, 200, "{\"user\":{\"role\":\"admin\",\"name\":\"ROOT ADMINISTRATOR\",\"email\":\"" + ADMIN_EMAIL + "\"}}");
                return;
            }

            String email = (String) claims.get("sub");
            List<Map<String, Object>> users = loadUsers();
            for (Map<String, Object> u : users) {
                if (email != null && email.equalsIgnoreCase(String.valueOf(u.get("email")))) {
                    Map<String, Object> resp = new LinkedHashMap<>();
                    resp.put("user", sanitizeUser(u));
                    sendJson(exchange, 200, SimpleJson.formatJson(resp));
                    return;
                }
            }

            sendJson(exchange, 200, "{\"user\":{\"role\":\"consumer\",\"name\":\"" + escapeJson((String) claims.get("name")) + "\",\"email\":\"" + escapeJson(email) + "\"}}");
        }

        private Map<String, Object> sanitizeUser(Map<String, Object> u) {
            Map<String, Object> copy = new LinkedHashMap<>(u);
            copy.remove("passwordHash");
            copy.remove("salt");
            copy.remove("resetCode");
            copy.remove("resetExpires");
            return copy;
        }

        // ================= ADMIN DATA AGGREGATION =================
        private void handleAdminData(HttpExchange exchange) throws IOException {
            List<Map<String, Object>> products = loadSeedProducts();
            List<Map<String, Object>> orders = loadOrders();
            List<Map<String, Object>> rawUsers = loadUsers();
            List<Map<String, Object>> safeUsers = new ArrayList<>();
            for (Map<String, Object> u : rawUsers) {
                safeUsers.add(sanitizeUser(u));
            }

            List<Map<String, Object>> messages = loadMessages();
            List<Map<String, Object>> subscribers = loadSubscribers();

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("products", products);
            data.put("orders", orders);
            data.put("users", safeUsers);
            data.put("subscribers", subscribers);
            data.put("messages", messages);

            sendJson(exchange, 200, SimpleJson.formatJson(data));
        }

        // ================= SMART BUNDLE NLP ENGINE =================
        private void handleSmartBundle(HttpExchange exchange) throws IOException {
            String body = readBody(exchange);
            Map<String, Object> req = SimpleJson.parseObject(body);

            String prompt = (String) req.getOrDefault("prompt", req.getOrDefault("query", req.getOrDefault("vibe", "")));
            if (prompt == null) prompt = "";

            Double maxBudget = null;
            Object budgetObj = req.get("maxBudget");
            if (budgetObj instanceof Number n && n.doubleValue() > 0) {
                maxBudget = n.doubleValue();
            } else if (budgetObj != null) {
                try {
                    double b = Double.parseDouble(budgetObj.toString().trim());
                    if (b > 0) maxBudget = b;
                } catch (Exception ignored) {}
            }

            if (maxBudget == null) {
                Pattern p1 = Pattern.compile("(?:under|below|budget|within|max|less than|around|<|₹|\\$)\\s*₹?\\s*(\\d+(?:\\.\\d+)?)", Pattern.CASE_INSENSITIVE);
                Matcher m1 = p1.matcher(prompt);
                if (m1.find()) {
                    try { maxBudget = Double.parseDouble(m1.group(1)); } catch (Exception ignored) {}
                } else {
                    Pattern p2 = Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*(?:rs|inr|₹|\\$)", Pattern.CASE_INSENSITIVE);
                    Matcher m2 = p2.matcher(prompt);
                    if (m2.find()) {
                        try { maxBudget = Double.parseDouble(m2.group(1)); } catch (Exception ignored) {}
                    }
                }
            }

            List<Map<String, Object>> products = loadSeedProducts();
            if (products.isEmpty()) {
                sendJson(exchange, 404, "{\"error\":\"NO PRODUCTS AVAILABLE FOR BUNDLING\"}");
                return;
            }

            String lowerPrompt = prompt.toLowerCase();
            String[] tokens = lowerPrompt.replaceAll("[^a-z0-9₹ ]", " ").split("\\s+");
            Set<String> stopWords = Set.of("a", "an", "the", "for", "with", "and", "under", "in", "to", "my", "me", "of", "get", "look", "kit", "vibe", "please", "i", "want", "need", "show", "below");

            boolean isWorkout = lowerPrompt.matches(".*(workout|gym|fitness|active|sport|run|training|exercise|athletic).*");
            boolean isGift = lowerPrompt.matches(".*(gift|present|special|surprise|combo|pack|deal).*");
            boolean isWinter = lowerPrompt.matches(".*(winter|cozy|cold|warm|hoodie|sweatshirt|fleece|heavy|sweater).*");
            boolean isSummer = lowerPrompt.matches(".*(summer|hot|beach|sun|shorts|breeze).*");
            boolean isStreet = lowerPrompt.matches(".*(street|urban|drip|skate|camo|raw|screenprint|vintage|oversized|pants|cargo).*");

            List<ScoredProduct> scoredList = new ArrayList<>();
            for (Map<String, Object> p : products) {
                int score = 10;
                String title = String.valueOf(p.getOrDefault("title", "")).toLowerCase();
                String desc = String.valueOf(p.getOrDefault("desc", "")).toLowerCase();
                String tag = String.valueOf(p.getOrDefault("tag", "")).toLowerCase();
                String full = title + " " + desc + " " + tag;

                for (String t : tokens) {
                    if (t.length() > 1 && !stopWords.contains(t)) {
                        if (title.contains(t)) score += 30;
                        else if (tag.contains(t)) score += 20;
                        else if (full.contains(t)) score += 15;
                    }
                }

                if (isWorkout && full.matches(".*(short|bermuda|fleece|active|mesh|sweat|cotton|tank).*")) score += 25;
                if (isGift && full.matches(".*(sweatshirt|bandana|best seller|print|cap).*")) score += 20;
                if (isWinter && full.matches(".*(sweatshirt|heavy|terry|loopback|fleece|hoodie).*")) score += 30;
                if (isSummer && full.matches(".*(short|bermuda|bandana|cotton|ripstop|tee).*")) score += 30;
                if (isStreet && full.matches(".*(camo|screenprint|oversized|archival|ripstop|cargo|denim|jeans).*")) score += 25;

                Number stockNum = (Number) p.getOrDefault("stock", 0);
                if (stockNum != null && stockNum.intValue() > 0) score += 10;

                scoredList.add(new ScoredProduct(p, score));
            }

            scoredList.sort((a, b) -> Integer.compare(b.score, a.score));

            List<Map<String, Object>> bestCombo = null;
            int bestComboScore = -1;

            if (scoredList.size() >= 3) {
                for (int i = 0; i < scoredList.size(); i++) {
                    for (int j = i + 1; j < scoredList.size(); j++) {
                        for (int k = j + 1; k < scoredList.size(); k++) {
                            ScoredProduct sp1 = scoredList.get(i), sp2 = scoredList.get(j), sp3 = scoredList.get(k);
                            double total = sp1.price() + sp2.price() + sp3.price();
                            if (maxBudget != null && total > maxBudget) continue;

                            Set<String> tags = new HashSet<>(Arrays.asList(sp1.tag(), sp2.tag(), sp3.tag()));
                            int comboScore = sp1.score + sp2.score + sp3.score + (tags.size() * 15);
                            if (comboScore > bestComboScore) {
                                bestComboScore = comboScore;
                                bestCombo = List.of(sp1.product, sp2.product, sp3.product);
                            }
                        }
                    }
                }
            }

            if (scoredList.size() >= 2) {
                for (int i = 0; i < scoredList.size(); i++) {
                    for (int j = i + 1; j < scoredList.size(); j++) {
                        ScoredProduct sp1 = scoredList.get(i), sp2 = scoredList.get(j);
                        double total = sp1.price() + sp2.price();
                        if (maxBudget != null && total > maxBudget) continue;

                        int synergy = !sp1.tag().equalsIgnoreCase(sp2.tag()) ? 25 : 10;
                        int comboScore = sp1.score + sp2.score + synergy;
                        if (comboScore > bestComboScore) {
                            bestComboScore = comboScore;
                            bestCombo = List.of(sp1.product, sp2.product);
                        }
                    }
                }
            }

            if (bestCombo == null) {
                for (ScoredProduct sp : scoredList) {
                    if (maxBudget == null || sp.price() <= maxBudget) {
                        bestCombo = List.of(sp.product);
                        break;
                    }
                }
            }

            if (bestCombo == null) {
                bestCombo = List.of(scoredList.get(0).product);
            }

            double originalPrice = 0;
            for (Map<String, Object> it : bestCombo) {
                originalPrice += ((Number) it.getOrDefault("price", 0)).doubleValue();
            }
            originalPrice = Math.round(originalPrice * 100.0) / 100.0;

            int discountPercent = bestCombo.size() >= 2 ? 10 : 0;
            double discountAmount = Math.round(originalPrice * (discountPercent / 100.0) * 100.0) / 100.0;
            double bundlePrice = Math.round((originalPrice - discountAmount) * 100.0) / 100.0;

            String bundleTitle;
            if (isWorkout) bundleTitle = "SOLASTA // COMPLETE WORKOUT UTILITY DROP";
            else if (isGift) bundleTitle = "SOLASTA // CURATED STREETWEAR GIFT SET" + (maxBudget != null ? " (UNDER ₹" + Math.round(maxBudget) + ")" : "");
            else if (isWinter) bundleTitle = "SOLASTA // HEAVY FLEECE WINTER DRIFT";
            else if (isSummer) bundleTitle = "SOLASTA // SUMMER CITY BREEZE PACK";
            else if (bestCombo.size() >= 2) bundleTitle = "SOLASTA // " + bestCombo.get(0).get("tag").toString().toUpperCase() + " & " + bestCombo.get(1).get("tag").toString().toUpperCase() + " SYNERGY";
            else bundleTitle = "SOLASTA // CURATED VIBE COMBO";

            String vibeSummary = bestCombo.size() >= 2
                    ? "Curated pairing with complementary street silhouettes. 10% Bundle Combo Discount auto-applied!"
                    : "Curated single drop matching '" + escapeJson(prompt) + "' within budget constraints.";

            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("success", true);
            resp.put("bundleTitle", bundleTitle);
            resp.put("vibeSummary", vibeSummary);
            resp.put("items", bestCombo);
            resp.put("itemCount", bestCombo.size());
            resp.put("originalPrice", originalPrice);
            resp.put("bundlePrice", bundlePrice);
            resp.put("discountPercent", discountPercent);
            resp.put("discountAmount", discountAmount);
            resp.put("savings", discountAmount);
            resp.put("maxBudget", maxBudget);

            sendJson(exchange, 200, SimpleJson.formatJson(resp));
        }

        // ================= CONTACT & NEWSLETTER =================
        private void handleContact(HttpExchange exchange) throws IOException {
            String body = readBody(exchange);
            Map<String, Object> req = SimpleJson.parseObject(body);
            String id = "MSG-" + (100 + new Random().nextInt(900));

            Map<String, Object> msg = new LinkedHashMap<>();
            msg.put("id", id);
            msg.put("name", req.getOrDefault("name", "Visitor"));
            msg.put("email", req.getOrDefault("email", ""));
            msg.put("subject", req.getOrDefault("subject", "General Inquiry"));
            msg.put("message", req.getOrDefault("message", ""));
            msg.put("status", "Pending");
            msg.put("date", Instant.now().toString().split("T")[0]);

            List<Map<String, Object>> msgs = loadMessages();
            msgs.add(0, msg);
            saveMessages(msgs);

            sendJson(exchange, 200, "{\"id\":\"" + id + "\"}");
        }

        private void handleSubscribe(HttpExchange exchange) throws IOException {
            String body = readBody(exchange);
            Map<String, Object> req = SimpleJson.parseObject(body);
            String email = (String) req.get("email");
            if (email != null && !email.trim().isEmpty()) {
                List<Map<String, Object>> subs = loadSubscribers();
                boolean exists = false;
                for (Map<String, Object> s : subs) {
                    if (email.equalsIgnoreCase(String.valueOf(s.get("email")))) {
                        exists = true;
                        break;
                    }
                }
                if (!exists) {
                    Map<String, Object> sub = new LinkedHashMap<>();
                    sub.put("id", "SUB-" + (100 + subs.size() + 1));
                    sub.put("email", email.trim().toLowerCase());
                    sub.put("date", Instant.now().toString().split("T")[0]);
                    subs.add(0, sub);
                    saveSubscribers(subs);
                }
            }
            sendJson(exchange, 200, "{\"ok\":true}");
        }

        // ================= STATIC FILE HANDLER =================
        private void handleStatic(HttpExchange exchange, String path) throws IOException {
            Path file;
            if (path.equals("/") || path.equals("/index.html")) {
                Path p1 = Path.of("public", "index.html");
                Path p2 = Path.of("index.html");
                file = Files.exists(p1) ? p1 : p2;
            } else {
                String sub = path.startsWith("/") ? path.substring(1) : path;
                sub = URLDecoder.decode(sub, StandardCharsets.UTF_8);
                Path p1 = PUBLIC_DIR.resolve(sub);
                Path p2 = Path.of(sub);
                if (Files.exists(p1) && !Files.isDirectory(p1)) {
                    file = p1;
                } else if (Files.exists(p2) && !Files.isDirectory(p2)) {
                    file = p2;
                } else {
                    Path idx = Path.of("public", "index.html");
                    file = Files.exists(idx) ? idx : Path.of("index.html");
                }
            }

            if (!Files.exists(file)) {
                sendJson(exchange, 404, "{\"error\":\"File not found\"}");
                return;
            }

            String mime = getMimeType(file.getFileName().toString());
            byte[] bytes = Files.readAllBytes(file);

            sendCorsHeaders(exchange);
            exchange.getResponseHeaders().set("Content-Type", mime);
            exchange.getResponseHeaders().set("Cache-Control", "no-store");
            exchange.sendResponseHeaders(200, bytes.length);

            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }

        // ================= PERSISTENCE LOADERS (SYNCHRONIZED) =================
        private List<Map<String, Object>> loadSeedProducts() {
            synchronized (DB_LOCK) {
                if (!Files.exists(SEED_FILE)) return new ArrayList<>();
                try {
                    String raw = Files.readString(SEED_FILE, StandardCharsets.UTF_8);
                    return SimpleJson.parseArray(raw);
                } catch (Exception e) {
                    return new ArrayList<>();
                }
            }
        }

        private void saveSeedProducts(List<Map<String, Object>> products) {
            synchronized (DB_LOCK) {
                try {
                    Files.writeString(SEED_FILE, SimpleJson.formatJson(products), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        private List<Map<String, Object>> loadOrders() {
            synchronized (DB_LOCK) {
                if (!Files.exists(ORDERS_FILE)) return new ArrayList<>();
                try {
                    String raw = Files.readString(ORDERS_FILE, StandardCharsets.UTF_8);
                    return SimpleJson.parseArray(raw);
                } catch (Exception e) {
                    return new ArrayList<>();
                }
            }
        }

        private void saveOrders(List<Map<String, Object>> orders) {
            synchronized (DB_LOCK) {
                try {
                    Files.writeString(ORDERS_FILE, SimpleJson.formatJson(orders), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        private List<Map<String, Object>> loadUsers() {
            synchronized (DB_LOCK) {
                if (!Files.exists(USERS_FILE)) return new ArrayList<>();
                try {
                    String raw = Files.readString(USERS_FILE, StandardCharsets.UTF_8);
                    return SimpleJson.parseArray(raw);
                } catch (Exception e) {
                    return new ArrayList<>();
                }
            }
        }

        private void saveUsers(List<Map<String, Object>> users) {
            synchronized (DB_LOCK) {
                try {
                    Files.writeString(USERS_FILE, SimpleJson.formatJson(users), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        private List<Map<String, Object>> loadMessages() {
            synchronized (DB_LOCK) {
                if (!Files.exists(MESSAGES_FILE)) return new ArrayList<>();
                try {
                    String raw = Files.readString(MESSAGES_FILE, StandardCharsets.UTF_8);
                    return SimpleJson.parseArray(raw);
                } catch (Exception e) {
                    return new ArrayList<>();
                }
            }
        }

        private void saveMessages(List<Map<String, Object>> msgs) {
            synchronized (DB_LOCK) {
                try {
                    Files.writeString(MESSAGES_FILE, SimpleJson.formatJson(msgs), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        private List<Map<String, Object>> loadSubscribers() {
            synchronized (DB_LOCK) {
                if (!Files.exists(SUBSCRIBERS_FILE)) return new ArrayList<>();
                try {
                    String raw = Files.readString(SUBSCRIBERS_FILE, StandardCharsets.UTF_8);
                    return SimpleJson.parseArray(raw);
                } catch (Exception e) {
                    return new ArrayList<>();
                }
            }
        }

        private void saveSubscribers(List<Map<String, Object>> subs) {
            synchronized (DB_LOCK) {
                try {
                    Files.writeString(SUBSCRIBERS_FILE, SimpleJson.formatJson(subs), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        private Map<String, Object> loadSettings() {
            synchronized (DB_LOCK) {
                if (!Files.exists(SETTINGS_FILE)) return defaultSettings();
                try {
                    String raw = Files.readString(SETTINGS_FILE, StandardCharsets.UTF_8);
                    Map<String, Object> parsed = SimpleJson.parseObject(raw);
                    return parsed.isEmpty() ? defaultSettings() : parsed;
                } catch (Exception e) {
                    return defaultSettings();
                }
            }
        }

        private void saveSettings(Map<String, Object> settings) {
            synchronized (DB_LOCK) {
                try {
                    Files.writeString(SETTINGS_FILE, SimpleJson.formatJson(settings), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        private List<Map<String, Object>> loadReviews() {
            synchronized (DB_LOCK) {
                if (!Files.exists(REVIEWS_FILE)) return new ArrayList<>();
                try {
                    String raw = Files.readString(REVIEWS_FILE, StandardCharsets.UTF_8);
                    return SimpleJson.parseArray(raw);
                } catch (Exception e) {
                    return new ArrayList<>();
                }
            }
        }

        private void saveReviews(List<Map<String, Object>> reviews) {
            synchronized (DB_LOCK) {
                try {
                    Files.writeString(REVIEWS_FILE, SimpleJson.formatJson(reviews), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        private static void sendCorsHeaders(HttpExchange exchange) {
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, PATCH, DELETE, OPTIONS");
            exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type, Authorization, X-Requested-With");
        }

        private static void sendJson(HttpExchange exchange, int statusCode, String json) throws IOException {
            sendCorsHeaders(exchange);
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
            exchange.getResponseHeaders().set("Cache-Control", "no-store");

            byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(statusCode, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }

        private static String readBody(HttpExchange exchange) throws IOException {
            try (InputStream is = exchange.getRequestBody()) {
                return new String(is.readAllBytes(), StandardCharsets.UTF_8);
            }
        }

        private static String getMimeType(String filename) {
            if (filename.endsWith(".html")) return "text/html; charset=utf-8";
            if (filename.endsWith(".js")) return "application/javascript; charset=utf-8";
            if (filename.endsWith(".css")) return "text/css; charset=utf-8";
            if (filename.endsWith(".json")) return "application/json; charset=utf-8";
            if (filename.endsWith(".png")) return "image/png";
            if (filename.endsWith(".jpg") || filename.endsWith(".jpeg")) return "image/jpeg";
            if (filename.endsWith(".svg")) return "image/svg+xml";
            if (filename.endsWith(".ico")) return "image/x-icon";
            return "application/octet-stream";
        }
    }

    record ScoredProduct(Map<String, Object> product, int score) {
        double price() {
            Object p = product.get("price");
            return p instanceof Number n ? n.doubleValue() : 0.0;
        }
        String tag() {
            return String.valueOf(product.getOrDefault("tag", product.getOrDefault("category", "")));
        }
    }

    private static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
    }

    // Lightweight zero-dependency JSON parser & serializer
    static class SimpleJson {
        public static List<Map<String, Object>> parseArray(String json) {
            List<Map<String, Object>> list = new ArrayList<>();
            json = json.trim();
            if (!json.startsWith("[") || !json.endsWith("]")) return list;

            int depth = 0;
            StringBuilder sb = new StringBuilder();
            boolean inString = false;
            boolean escaped = false;

            for (int i = 1; i < json.length() - 1; i++) {
                char c = json.charAt(i);
                if (c == '\\' && inString) {
                    escaped = !escaped;
                    sb.append(c);
                    continue;
                }
                if (c == '"' && !escaped) inString = !inString;
                escaped = false;

                if (!inString) {
                    if (c == '{') depth++;
                    else if (c == '}') depth--;
                    else if (c == ',' && depth == 0) {
                        String itemStr = sb.toString().trim();
                        if (!itemStr.isEmpty()) list.add(parseObject(itemStr));
                        sb.setLength(0);
                        continue;
                    }
                }
                sb.append(c);
            }
            String last = sb.toString().trim();
            if (!last.isEmpty()) list.add(parseObject(last));
            return list;
        }

        public static Map<String, Object> parseObject(String json) {
            Map<String, Object> map = new LinkedHashMap<>();
            json = json.trim();
            if (!json.startsWith("{") || !json.endsWith("}")) return map;

            json = json.substring(1, json.length() - 1).trim();
            if (json.isEmpty()) return map;

            int depth = 0;
            boolean inString = false;
            boolean escaped = false;
            List<String> entries = new ArrayList<>();
            StringBuilder sb = new StringBuilder();

            for (int i = 0; i < json.length(); i++) {
                char c = json.charAt(i);
                if (c == '\\' && inString) {
                    escaped = !escaped;
                    sb.append(c);
                    continue;
                }
                if (c == '"' && !escaped) inString = !inString;
                escaped = false;

                if (!inString) {
                    if (c == '{' || c == '[') depth++;
                    else if (c == '}' || c == ']') depth--;
                    else if (c == ',' && depth == 0) {
                        entries.add(sb.toString().trim());
                        sb.setLength(0);
                        continue;
                    }
                }
                sb.append(c);
            }
            if (sb.length() > 0) entries.add(sb.toString().trim());

            for (String entry : entries) {
                int colon = -1;
                boolean inStr = false;
                for (int i = 0; i < entry.length(); i++) {
                    char c = entry.charAt(i);
                    if (c == '"' && (i == 0 || entry.charAt(i - 1) != '\\')) inStr = !inStr;
                    if (c == ':' && !inStr) { colon = i; break; }
                }
                if (colon == -1) continue;

                String key = entry.substring(0, colon).trim();
                if (key.startsWith("\"") && key.endsWith("\"")) key = key.substring(1, key.length() - 1);

                String valStr = entry.substring(colon + 1).trim();
                map.put(key, parseValue(valStr));
            }
            return map;
        }

        private static String unescapeJsonString(String s) {
            StringBuilder out = new StringBuilder(s.length());
            for (int i = 0; i < s.length(); i++) {
                char c = s.charAt(i);
                if (c == '\\' && i + 1 < s.length()) {
                    char next = s.charAt(++i);
                    switch (next) {
                        case '"' -> out.append('"');
                        case '\\' -> out.append('\\');
                        case '/' -> out.append('/');
                        case 'b' -> out.append('\b');
                        case 'f' -> out.append('\f');
                        case 'n' -> out.append('\n');
                        case 'r' -> out.append('\r');
                        case 't' -> out.append('\t');
                        case 'u' -> {
                            if (i + 4 < s.length()) {
                                try {
                                    int code = Integer.parseInt(s.substring(i + 1, i + 5), 16);
                                    out.append((char) code);
                                    i += 4;
                                } catch (NumberFormatException e) {
                                    out.append("\\u");
                                }
                            } else {
                                out.append("\\u");
                            }
                        }
                        default -> out.append(next);
                    }
                } else {
                    out.append(c);
                }
            }
            return out.toString();
        }

        private static Object parseValue(String val) {
            if (val.startsWith("\"") && val.endsWith("\"") && val.length() >= 2) {
                return unescapeJsonString(val.substring(1, val.length() - 1));
            }
            if ("true".equalsIgnoreCase(val)) return Boolean.TRUE;
            if ("false".equalsIgnoreCase(val)) return Boolean.FALSE;
            if ("null".equalsIgnoreCase(val)) return null;
            if (val.startsWith("[") && val.endsWith("]")) return parseArray(val);
            if (val.startsWith("{") && val.endsWith("}")) return parseObject(val);

            try {
                if (val.contains(".")) return Double.parseDouble(val);
                return Long.parseLong(val);
            } catch (Exception e) {
                return val;
            }
        }

        public static String formatJson(Object obj) {
            return formatJsonIndent(obj, 0);
        }

        private static String formatJsonIndent(Object obj, int indent) {
            String pad = "  ".repeat(indent);
            String nextPad = "  ".repeat(indent + 1);

            if (obj == null) return "null";
            if (obj instanceof String s) return "\"" + escapeJson(s) + "\"";
            if (obj instanceof Number || obj instanceof Boolean) return obj.toString();

            if (obj instanceof List<?> list) {
                if (list.isEmpty()) return "[]";
                StringBuilder sb = new StringBuilder("[\n");
                for (int i = 0; i < list.size(); i++) {
                    sb.append(nextPad).append(formatJsonIndent(list.get(i), indent + 1));
                    if (i < list.size() - 1) sb.append(",");
                    sb.append("\n");
                }
                sb.append(pad).append("]");
                return sb.toString();
            }

            if (obj instanceof Map<?, ?> map) {
                if (map.isEmpty()) return "{}";
                StringBuilder sb = new StringBuilder("{\n");
                int i = 0;
                for (Map.Entry<?, ?> e : map.entrySet()) {
                    sb.append(nextPad).append("\"").append(escapeJson(String.valueOf(e.getKey()))).append("\": ");
                    sb.append(formatJsonIndent(e.getValue(), indent + 1));
                    if (i < map.size() - 1) sb.append(",");
                    sb.append("\n");
                    i++;
                }
                sb.append(pad).append("}");
                return sb.toString();
            }

            return "\"" + escapeJson(obj.toString()) + "\"";
        }
    }
}
