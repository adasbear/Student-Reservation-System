package service;

import model.Computer;
import model.ComputerStatus;
import model.MaintenanceRequest;
import model.MaintenanceStatus;
import model.Reservation;
import model.Student;
import model.Teacher;
import model.User;
import model.UserRole;
import model.Worker;
import model.Administrator;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

// Reads and writes all app data in Supabase through the REST API.
// Uses only plain JDK classes (java.net.http.HttpClient).
public class SupabaseStore {
    public static final String CONFIG_FILE = "supabase.properties";

    private static final String TABLE_USERS = "lab_users";
    private static final String TABLE_COMPUTERS = "lab_computers";
    private static final String TABLE_SOFTWARE = "lab_computer_software";
    private static final String TABLE_RESERVATIONS = "lab_reservations";
    private static final String TABLE_REQUESTS = "lab_maintenance_requests";

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    private SupabaseStore() {
    }

    // Read the config file from the folder where the app is started.
    // Returns null if the file is missing or not complete.
    private static Properties readConfig() {
        File file = new File(System.getProperty("user.dir"), CONFIG_FILE);
        if (!file.isFile()) {
            return null;
        }
        Properties props = new Properties();
        try (InputStream in = new FileInputStream(file)) {
            props.load(in);
        } catch (Exception e) {
            System.out.println("Could not read " + CONFIG_FILE + ": " + e.getMessage());
            return null;
        }
        String url = props.getProperty("supabase.url");
        String key = props.getProperty("supabase.anonKey");
        if (url == null || key == null || url.trim().isEmpty() || key.trim().isEmpty()) {
            return null;
        }
        url = url.trim();
        while (url.endsWith("/")) {
            url = url.substring(0, url.length() - 1);
        }
        props.setProperty("supabase.url", url);
        props.setProperty("supabase.anonKey", key.trim());
        return props;
    }

    // True if supabase.properties exists and has the needed values
    public static boolean isConfigured() {
        return readConfig() != null;
    }

    // Load all data from the database.
    // Returns null if the config is missing or the database cannot be reached,
    // so the app can fall back to the local data file.
    // If the tables are empty, the default seed data is uploaded first.
    public static DataStore.Data loadData() {
        Properties cfg = readConfig();
        if (cfg == null) {
            return null;
        }
        String base = cfg.getProperty("supabase.url");
        String key = cfg.getProperty("supabase.anonKey");
        try {
            List<Map<String, Object>> userRows = getRows(base, key, TABLE_USERS);
            List<Map<String, Object>> computerRows = getRows(base, key, TABLE_COMPUTERS);
            List<Map<String, Object>> softwareRows = getRows(base, key, TABLE_SOFTWARE);
            List<Map<String, Object>> reservationRows = getRows(base, key, TABLE_RESERVATIONS);
            List<Map<String, Object>> requestRows = getRows(base, key, TABLE_REQUESTS);

            if (userRows.isEmpty() && computerRows.isEmpty()) {
                // First run: upload the default seed data
                DataStore.Data seed = new DataStore.Data(new AuthService(), new LabService(),
                        new ReservationService(), new MaintenanceService());
                saveAll(seed);
                return seed;
            }
            return buildData(userRows, computerRows, softwareRows, reservationRows, requestRows);
        } catch (Exception e) {
            System.out.println("Could not load data from Supabase, using local data: " + e.getMessage());
            return null;
        }
    }

    // Build the app services from the database rows
    private static DataStore.Data buildData(List<Map<String, Object>> userRows,
                                            List<Map<String, Object>> computerRows,
                                            List<Map<String, Object>> softwareRows,
                                            List<Map<String, Object>> reservationRows,
                                            List<Map<String, Object>> requestRows) {
        AuthService authService = new AuthService();
        ArrayList<User> users = new ArrayList<>();
        for (Map<String, Object> row : userRows) {
            String username = str(row, "username");
            String password = str(row, "password");
            String fullName = str(row, "full_name");
            String department = str(row, "department");
            String role = str(row, "role").toUpperCase();
            User user;
            if (role.equals("STUDENT")) {
                user = new Student(username, password, fullName, department);
            } else if (role.equals("TEACHER")) {
                user = new Teacher(username, password, fullName, department);
            } else if (role.equals("WORKER")) {
                user = new Worker(username, password, fullName, department);
            } else if (role.equals("ADMIN")) {
                user = new Administrator(username, password, fullName);
            } else {
                continue;
            }
            if (username.trim().isEmpty()) {
                continue;
            }
            user.setActive(bool(row, "active", true));
            users.add(user);
        }
        authService.loadUsers(users);

        HashMap<String, ArrayList<String>> softwareByComputer = new HashMap<>();
        for (Map<String, Object> row : softwareRows) {
            String computerId = str(row, "computer_id");
            String software = str(row, "software");
            if (computerId.isEmpty() || software.isEmpty()) {
                continue;
            }
            ArrayList<String> list = softwareByComputer.get(computerId);
            if (list == null) {
                list = new ArrayList<>();
                softwareByComputer.put(computerId, list);
            }
            list.add(software);
        }

        LabService labService = new LabService();
        ArrayList<Computer> computers = new ArrayList<>();
        for (Map<String, Object> row : computerRows) {
            String id = str(row, "computer_id");
            if (id.isEmpty()) {
                continue;
            }
            ComputerStatus status;
            try {
                status = ComputerStatus.valueOf(str(row, "status").toUpperCase());
            } catch (IllegalArgumentException e) {
                status = ComputerStatus.AVAILABLE;
            }
            Computer pc = new Computer(id, str(row, "name"), str(row, "room"), status);
            ArrayList<String> sw = softwareByComputer.get(id);
            if (sw != null) {
                for (String s : sw) {
                    pc.addSoftware(s);
                }
            }
            computers.add(pc);
        }
        Collections.sort(computers, (a, b) -> a.getComputerId().compareTo(b.getComputerId()));
        labService.loadComputers(computers);

        ReservationService reservationService = new ReservationService();
        ArrayList<Reservation> reservations = new ArrayList<>();
        for (Map<String, Object> row : reservationRows) {
            String reservId = str(row, "reservation_id");
            if (reservId.isEmpty()) {
                continue;
            }
            Reservation r = new Reservation(reservId, str(row, "computer_id"),
                    str(row, "username"), str(row, "time_slot"));
            if (!bool(row, "active", true)) {
                r.cancel();
            }
            reservations.add(r);
        }
        reservationService.loadReservations(reservations);

        MaintenanceService maintenanceService = new MaintenanceService();
        ArrayList<MaintenanceRequest> requests = new ArrayList<>();
        for (Map<String, Object> row : requestRows) {
            String requestId = str(row, "request_id");
            if (requestId.isEmpty()) {
                continue;
            }
            MaintenanceRequest req = new MaintenanceRequest(requestId, str(row, "computer_id"),
                    str(row, "reported_by"), str(row, "issue"));
            try {
                req.setStatus(MaintenanceStatus.valueOf(str(row, "status").toUpperCase()));
            } catch (IllegalArgumentException e) {
                req.setStatus(MaintenanceStatus.PENDING);
            }
            requests.add(req);
        }
        maintenanceService.loadRequests(requests);

        return new DataStore.Data(authService, labService, reservationService, maintenanceService);
    }

    // Write the full current state to the database.
    // Returns true on success. Returns false if the config is missing or a request fails.
    public static boolean saveAll(DataStore.Data data) {
        if (data == null) {
            return false;
        }
        Properties cfg = readConfig();
        if (cfg == null) {
            return false;
        }
        String base = cfg.getProperty("supabase.url");
        String key = cfg.getProperty("supabase.anonKey");
        try {
            // Delete old rows. Child tables first so foreign keys are respected.
            deleteAll(base, key, TABLE_SOFTWARE, "computer_id");
            deleteAll(base, key, TABLE_RESERVATIONS, "reservation_id");
            deleteAll(base, key, TABLE_REQUESTS, "request_id");
            deleteAll(base, key, TABLE_COMPUTERS, "computer_id");
            deleteAll(base, key, TABLE_USERS, "username");

            // Insert current rows. Parent tables first.
            insertUsers(base, key, data.authService);
            insertComputers(base, key, data.labService);
            insertSoftware(base, key, data.labService);
            insertReservations(base, key, data.reservationService);
            insertRequests(base, key, data.maintenanceService);
            return true;
        } catch (Exception e) {
            System.out.println("Could not save data to Supabase: " + e.getMessage());
            return false;
        }
    }

    private static void insertUsers(String base, String key, AuthService authService) throws Exception {
        if (authService == null) {
            return;
        }
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (User u : authService.getAllUsers()) {
            if (!first) {
                sb.append(",");
            }
            first = false;
            sb.append("{");
            sb.append("\"username\":").append(jsonString(u.getUsername())).append(",");
            sb.append("\"password\":").append(jsonString(u.getPassword())).append(",");
            sb.append("\"full_name\":").append(jsonString(u.getFullName())).append(",");
            sb.append("\"role\":").append(jsonString(u.getRole().name())).append(",");
            sb.append("\"department\":").append(jsonString(departmentOf(u))).append(",");
            sb.append("\"active\":").append(u.isActive() ? "true" : "false");
            sb.append("}");
        }
        sb.append("]");
        if (!first) {
            insertRows(base, key, TABLE_USERS, sb.toString());
        }
    }

    private static String departmentOf(User u) {
        if (u instanceof Student) {
            return ((Student) u).getDepartment();
        }
        if (u instanceof Teacher) {
            return ((Teacher) u).getDepartment();
        }
        if (u instanceof Worker) {
            return ((Worker) u).getDepartment();
        }
        return "";
    }

    private static void insertComputers(String base, String key, LabService labService) throws Exception {
        if (labService == null) {
            return;
        }
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (Computer pc : labService.getAllComputers()) {
            if (!first) {
                sb.append(",");
            }
            first = false;
            sb.append("{");
            sb.append("\"computer_id\":").append(jsonString(pc.getComputerId())).append(",");
            sb.append("\"name\":").append(jsonString(pc.getName())).append(",");
            sb.append("\"room\":").append(jsonString(pc.getRoom())).append(",");
            sb.append("\"status\":").append(jsonString(pc.getStatus().name()));
            sb.append("}");
        }
        sb.append("]");
        if (!first) {
            insertRows(base, key, TABLE_COMPUTERS, sb.toString());
        }
    }

    private static void insertSoftware(String base, String key, LabService labService) throws Exception {
        if (labService == null) {
            return;
        }
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (Computer pc : labService.getAllComputers()) {
            for (String sw : pc.getInstalledSoftware()) {
                if (!first) {
                    sb.append(",");
                }
                first = false;
                sb.append("{");
                sb.append("\"computer_id\":").append(jsonString(pc.getComputerId())).append(",");
                sb.append("\"software\":").append(jsonString(sw));
                sb.append("}");
            }
        }
        sb.append("]");
        if (!first) {
            insertRows(base, key, TABLE_SOFTWARE, sb.toString());
        }
    }

    private static void insertReservations(String base, String key, ReservationService reservationService) throws Exception {
        if (reservationService == null) {
            return;
        }
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (Reservation r : reservationService.getAllReservations()) {
            if (!first) {
                sb.append(",");
            }
            first = false;
            sb.append("{");
            sb.append("\"reservation_id\":").append(jsonString(r.getReservationId())).append(",");
            sb.append("\"computer_id\":").append(jsonString(r.getComputerId())).append(",");
            sb.append("\"username\":").append(jsonString(r.getUsername())).append(",");
            sb.append("\"time_slot\":").append(jsonString(r.getTimeSlot())).append(",");
            sb.append("\"active\":").append(r.isActive() ? "true" : "false");
            sb.append("}");
        }
        sb.append("]");
        if (!first) {
            insertRows(base, key, TABLE_RESERVATIONS, sb.toString());
        }
    }

    private static void insertRequests(String base, String key, MaintenanceService maintenanceService) throws Exception {
        if (maintenanceService == null) {
            return;
        }
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (MaintenanceRequest r : maintenanceService.getAllRequests()) {
            if (!first) {
                sb.append(",");
            }
            first = false;
            sb.append("{");
            sb.append("\"request_id\":").append(jsonString(r.getRequestId())).append(",");
            sb.append("\"computer_id\":").append(jsonString(r.getComputerId())).append(",");
            sb.append("\"reported_by\":").append(jsonString(r.getReportedBy())).append(",");
            sb.append("\"issue\":").append(jsonString(r.getIssue())).append(",");
            sb.append("\"status\":").append(jsonString(r.getStatus().name()));
            sb.append("}");
        }
        sb.append("]");
        if (!first) {
            insertRows(base, key, TABLE_REQUESTS, sb.toString());
        }
    }

    private static void deleteAll(String base, String key, String table, String column) throws Exception {
        String url = base + "/" + table + "?" + column + "=not.is.null";
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .header("apikey", key)
                .header("Authorization", "Bearer " + key)
                .header("Prefer", "return=minimal")
                .timeout(Duration.ofSeconds(30))
                .DELETE()
                .build();
        HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
        checkStatus(response, "delete from " + table);
    }

    private static void insertRows(String base, String key, String table, String jsonArray) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(base + "/" + table))
                .header("apikey", key)
                .header("Authorization", "Bearer " + key)
                .header("Content-Type", "application/json")
                .header("Prefer", "return=minimal")
                .timeout(Duration.ofSeconds(30))
                .POST(HttpRequest.BodyPublishers.ofString(jsonArray, StandardCharsets.UTF_8))
                .build();
        HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
        checkStatus(response, "insert into " + table);
    }

    private static List<Map<String, Object>> getRows(String base, String key, String table) throws Exception {
        String url = base + "/" + table + "?select=*";
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .header("apikey", key)
                .header("Authorization", "Bearer " + key)
                .timeout(Duration.ofSeconds(30))
                .GET()
                .build();
        HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
        checkStatus(response, "read from " + table);
        Object parsed = Json.parse(response.body());
        ArrayList<Map<String, Object>> rows = new ArrayList<>();
        if (parsed instanceof List) {
            for (Object item : (List<?>) parsed) {
                if (item instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> row = (Map<String, Object>) item;
                    rows.add(row);
                }
            }
        }
        return rows;
    }

    private static void checkStatus(HttpResponse<String> response, String action) throws IOException {
        int code = response.statusCode();
        if (code < 200 || code >= 300) {
            throw new IOException(action + " failed with HTTP " + code + ": " + response.body());
        }
    }

    private static String str(Map<String, Object> row, String key) {
        Object value = row.get(key);
        if (value == null) {
            return "";
        }
        if (value instanceof String) {
            return (String) value;
        }
        return String.valueOf(value);
    }

    private static boolean bool(Map<String, Object> row, String key, boolean fallback) {
        Object value = row.get(key);
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        if (value instanceof String) {
            return Boolean.parseBoolean((String) value);
        }
        return fallback;
    }

    // Quote and escape one string for JSON
    private static String jsonString(String text) {
        if (text == null) {
            return "null";
        }
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '"') {
                sb.append("\\\"");
            } else if (c == '\\') {
                sb.append("\\\\");
            } else if (c == '\n') {
                sb.append("\\n");
            } else if (c == '\r') {
                sb.append("\\r");
            } else if (c == '\t') {
                sb.append("\\t");
            } else if (c < 0x20) {
                sb.append(String.format("\\u%04x", (int) c));
            } else {
                sb.append(c);
            }
        }
        sb.append("\"");
        return sb.toString();
    }

    // Very small JSON reader. It handles objects, arrays, strings, booleans, null and numbers.
    private static final class Json {
        static Object parse(String text) {
            Parser parser = new Parser(text);
            Object value = parser.readValue();
            return value;
        }

        static final class Parser {
            private final String text;
            private int pos = 0;

            Parser(String text) {
                this.text = text;
            }

            private void skipSpace() {
                while (pos < text.length() && Character.isWhitespace(text.charAt(pos))) {
                    pos++;
                }
            }

            Object readValue() {
                skipSpace();
                if (pos >= text.length()) {
                    throw new IllegalArgumentException("Bad JSON text");
                }
                char c = text.charAt(pos);
                if (c == '{') {
                    return readObject();
                }
                if (c == '[') {
                    return readArray();
                }
                if (c == '"') {
                    return readString();
                }
                if (text.startsWith("true", pos)) {
                    pos += 4;
                    return Boolean.TRUE;
                }
                if (text.startsWith("false", pos)) {
                    pos += 5;
                    return Boolean.FALSE;
                }
                if (text.startsWith("null", pos)) {
                    pos += 4;
                    return null;
                }
                return readNumber();
            }

            private Map<String, Object> readObject() {
                Map<String, Object> map = new LinkedHashMap<>();
                pos++; // skip {
                skipSpace();
                if (pos < text.length() && text.charAt(pos) == '}') {
                    pos++;
                    return map;
                }
                while (true) {
                    skipSpace();
                    String key = readString();
                    skipSpace();
                    if (pos >= text.length() || text.charAt(pos) != ':') {
                        throw new IllegalArgumentException("Bad JSON object");
                    }
                    pos++;
                    Object value = readValue();
                    map.put(key, value);
                    skipSpace();
                    if (pos >= text.length()) {
                        throw new IllegalArgumentException("Bad JSON object");
                    }
                    char c = text.charAt(pos);
                    pos++;
                    if (c == '}') {
                        return map;
                    }
                    if (c != ',') {
                        throw new IllegalArgumentException("Bad JSON object");
                    }
                }
            }

            private List<Object> readArray() {
                List<Object> list = new ArrayList<>();
                pos++; // skip [
                skipSpace();
                if (pos < text.length() && text.charAt(pos) == ']') {
                    pos++;
                    return list;
                }
                while (true) {
                    list.add(readValue());
                    skipSpace();
                    if (pos >= text.length()) {
                        throw new IllegalArgumentException("Bad JSON array");
                    }
                    char c = text.charAt(pos);
                    pos++;
                    if (c == ']') {
                        return list;
                    }
                    if (c != ',') {
                        throw new IllegalArgumentException("Bad JSON array");
                    }
                }
            }

            private String readString() {
                if (pos >= text.length() || text.charAt(pos) != '"') {
                    throw new IllegalArgumentException("Bad JSON string");
                }
                pos++;
                StringBuilder sb = new StringBuilder();
                while (pos < text.length()) {
                    char c = text.charAt(pos);
                    pos++;
                    if (c == '"') {
                        return sb.toString();
                    }
                    if (c == '\\') {
                        if (pos >= text.length()) {
                            throw new IllegalArgumentException("Bad JSON escape");
                        }
                        char e = text.charAt(pos);
                        pos++;
                        if (e == '"' || e == '\\' || e == '/') {
                            sb.append(e);
                        } else if (e == 'n') {
                            sb.append('\n');
                        } else if (e == 'r') {
                            sb.append('\r');
                        } else if (e == 't') {
                            sb.append('\t');
                        } else if (e == 'b') {
                            sb.append('\b');
                        } else if (e == 'f') {
                            sb.append('\f');
                        } else if (e == 'u' && pos + 4 <= text.length()) {
                            int code = Integer.parseInt(text.substring(pos, pos + 4), 16);
                            sb.append((char) code);
                            pos += 4;
                        }
                    } else {
                        sb.append(c);
                    }
                }
                throw new IllegalArgumentException("Bad JSON string");
            }

            private Object readNumber() {
                int start = pos;
                while (pos < text.length() && "+-0123456789.eE".indexOf(text.charAt(pos)) >= 0) {
                    pos++;
                }
                if (start == pos) {
                    throw new IllegalArgumentException("Bad JSON value");
                }
                return Double.valueOf(text.substring(start, pos));
            }
        }
    }
}
