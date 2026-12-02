package com.medcare.web;

import com.medcare.config.DatabaseConfig;
import com.medcare.dao.*;
import com.medcare.model.*;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;

/**
 * Embedded Java HTTP Web Server for MedCare Pro.
 * Enables cloud/server deployment with a live web URL while sharing
 * the exact same JDBC DAO persistence layer as the Swing desktop app.
 */
public class WebServer {

    private static final UserDAO userDAO = new UserDAO();
    private static final PatientDAO patientDAO = new PatientDAO();
    private static final DoctorDAO doctorDAO = new DoctorDAO();
    private static final AppointmentDAO appointmentDAO = new AppointmentDAO();
    private static final BillDAO billDAO = new BillDAO();

    public static void main(String[] args) throws IOException {
        int port = 8080;
        String envPort = System.getenv("PORT");
        if (envPort != null && !envPort.isBlank()) {
            try {
                port = Integer.parseInt(envPort.trim());
            } catch (NumberFormatException ignored) {}
        }

        System.out.println("Initializing MedCare Pro JDBC Database (" + DatabaseConfig.getDbType() + ")...");
        DatabaseConfig.initializeDatabase();
        System.out.println("Database initialized successfully.");

        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);
        server.setExecutor(Executors.newFixedThreadPool(8));

        server.createContext("/api/health", WebServer::handleHealth);
        server.createContext("/api/login", WebServer::handleLogin);
        server.createContext("/api/dashboard", WebServer::handleDashboard);
        server.createContext("/api/patients", WebServer::handlePatients);
        server.createContext("/api/doctors", WebServer::handleDoctors);
        server.createContext("/api/appointments", WebServer::handleAppointments);
        server.createContext("/api/bills", WebServer::handleBills);
        server.createContext("/", WebServer::handleStatic);

        server.start();
        System.out.println("MedCare Pro Web Portal running at http://localhost:" + port);
    }

    private static void handleHealth(HttpExchange ex) throws IOException {
        if (handleCors(ex)) return;
        sendJson(ex, 200, "{\"status\":\"UP\",\"dbType\":" + JsonUtil.str(DatabaseConfig.getDbType()) + "}");
    }

    private static void handleLogin(HttpExchange ex) throws IOException {
        if (handleCors(ex)) return;
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            sendJson(ex, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }
        Map<String, String> body = JsonUtil.parseObject(readBody(ex));
        String username = body.getOrDefault("username", "").trim();
        String password = body.getOrDefault("password", "").trim();

        User user = userDAO.authenticate(username, password);
        if (user == null) {
            sendJson(ex, 401, "{\"success\":false,\"error\":\"Invalid username or password\"}");
            return;
        }
        String json = "{\"success\":true,\"user\":{\"id\":" + user.getId()
                + ",\"username\":" + JsonUtil.str(user.getUsername())
                + ",\"fullName\":" + JsonUtil.str(user.getFullName())
                + ",\"role\":" + JsonUtil.str(user.getRole()) + "}}";
        sendJson(ex, 200, json);
    }

    private static void handleDashboard(HttpExchange ex) throws IOException {
        if (handleCors(ex)) return;
        int patients = patientDAO.getTotalPatientsCount();
        int doctors = doctorDAO.getTotalDoctorsCount();
        int scheduled = appointmentDAO.getScheduledAppointmentsCount();
        double revenue = billDAO.getTotalRevenue();

        String json = String.format(java.util.Locale.US,
                "{\"patients\":%d,\"doctors\":%d,\"scheduledAppointments\":%d,\"revenue\":%.2f,\"dbType\":%s}",
                patients, doctors, scheduled, revenue, JsonUtil.str(DatabaseConfig.getDbType()));
        sendJson(ex, 200, json);
    }

    private static void handlePatients(HttpExchange ex) throws IOException {
        if (handleCors(ex)) return;
        String method = ex.getRequestMethod().toUpperCase();
        String path = ex.getRequestURI().getPath();
        String query = ex.getRequestURI().getQuery();

        if ("GET".equals(method)) {
            String q = getQueryParam(query, "q");
            List<Patient> list = (q != null && !q.isBlank())
                    ? patientDAO.searchPatients(q.trim())
                    : patientDAO.getAllPatients();
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(',');
                sb.append(patientToJson(list.get(i)));
            }
            sb.append(']');
            sendJson(ex, 200, sb.toString());
        } else if ("POST".equals(method)) {
            Map<String, String> b = JsonUtil.parseObject(readBody(ex));
            String name = b.getOrDefault("name", "").trim();
            int age = JsonUtil.parseInt(b, "age", 0);
            String phone = b.getOrDefault("phone", "").trim();
            if (name.isEmpty() || age <= 0 || phone.isEmpty()) {
                sendJson(ex, 400, "{\"error\":\"Name, valid age, and phone are required\"}");
                return;
            }
            Patient p = new Patient(0, name, age,
                    b.getOrDefault("gender", "Male"),
                    phone,
                    b.getOrDefault("bloodGroup", "O+"),
                    b.getOrDefault("address", ""),
                    b.getOrDefault("medicalHistory", ""));
            boolean ok = patientDAO.addPatient(p);
            sendJson(ex, ok ? 201 : 500, ok ? patientToJson(p) : "{\"error\":\"Failed to add patient\"}");
        } else if ("PUT".equals(method)) {
            int id = extractTrailingId(path, "/api/patients/");
            Patient existing = patientDAO.getPatientById(id);
            if (existing == null) {
                sendJson(ex, 404, "{\"error\":\"Patient not found\"}");
                return;
            }
            Map<String, String> b = JsonUtil.parseObject(readBody(ex));
            existing.setName(b.getOrDefault("name", existing.getName()));
            existing.setAge(JsonUtil.parseInt(b, "age", existing.getAge()));
            existing.setGender(b.getOrDefault("gender", existing.getGender()));
            existing.setPhone(b.getOrDefault("phone", existing.getPhone()));
            existing.setBloodGroup(b.getOrDefault("bloodGroup", existing.getBloodGroup()));
            existing.setAddress(b.getOrDefault("address", existing.getAddress()));
            existing.setMedicalHistory(b.getOrDefault("medicalHistory", existing.getMedicalHistory()));
            boolean ok = patientDAO.updatePatient(existing);
            sendJson(ex, ok ? 200 : 500, ok ? patientToJson(existing) : "{\"error\":\"Failed to update patient\"}");
        } else if ("DELETE".equals(method)) {
            int id = extractTrailingId(path, "/api/patients/");
            boolean ok = id > 0 && patientDAO.deletePatient(id);
            sendJson(ex, ok ? 200 : 404, ok ? "{\"deleted\":true}" : "{\"error\":\"Patient not found\"}");
        } else {
            sendJson(ex, 405, "{\"error\":\"Method not allowed\"}");
        }
    }

    private static void handleDoctors(HttpExchange ex) throws IOException {
        if (handleCors(ex)) return;
        String method = ex.getRequestMethod().toUpperCase();
        String path = ex.getRequestURI().getPath();

        if ("GET".equals(method)) {
            List<Doctor> list = doctorDAO.getAllDoctors();
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(',');
                sb.append(doctorToJson(list.get(i)));
            }
            sb.append(']');
            sendJson(ex, 200, sb.toString());
        } else if ("POST".equals(method)) {
            Map<String, String> b = JsonUtil.parseObject(readBody(ex));
            String name = b.getOrDefault("name", "").trim();
            String spec = b.getOrDefault("specialization", "").trim();
            if (name.isEmpty() || spec.isEmpty()) {
                sendJson(ex, 400, "{\"error\":\"Name and specialization are required\"}");
                return;
            }
            Doctor d = new Doctor(0, name, spec,
                    b.getOrDefault("qualification", "MBBS, MD"),
                    b.getOrDefault("phone", ""),
                    b.getOrDefault("email", ""),
                    JsonUtil.parseDouble(b, "consultationFee", 500.0),
                    b.getOrDefault("availableDays", "Mon-Sat"),
                    b.getOrDefault("status", "AVAILABLE"));
            boolean ok = doctorDAO.addDoctor(d);
            sendJson(ex, ok ? 201 : 500, ok ? doctorToJson(d) : "{\"error\":\"Failed to add doctor\"}");
        } else if ("PUT".equals(method) && path.endsWith("/toggle")) {
            String trimmed = path.substring(0, path.length() - "/toggle".length());
            int id = extractTrailingId(trimmed, "/api/doctors/");
            Doctor d = doctorDAO.getDoctorById(id);
            if (d == null) {
                sendJson(ex, 404, "{\"error\":\"Doctor not found\"}");
                return;
            }
            d.setStatus("AVAILABLE".equalsIgnoreCase(d.getStatus()) ? "ON_LEAVE" : "AVAILABLE");
            boolean ok = doctorDAO.updateDoctor(d);
            sendJson(ex, ok ? 200 : 500, ok ? doctorToJson(d) : "{\"error\":\"Failed to update doctor\"}");
        } else if ("DELETE".equals(method)) {
            int id = extractTrailingId(path, "/api/doctors/");
            boolean ok = id > 0 && doctorDAO.deleteDoctor(id);
            sendJson(ex, ok ? 200 : 404, ok ? "{\"deleted\":true}" : "{\"error\":\"Doctor not found\"}");
        } else {
            sendJson(ex, 405, "{\"error\":\"Method not allowed\"}");
        }
    }

    private static void handleAppointments(HttpExchange ex) throws IOException {
        if (handleCors(ex)) return;
        String method = ex.getRequestMethod().toUpperCase();
        String path = ex.getRequestURI().getPath();
        String query = ex.getRequestURI().getQuery();

        if ("GET".equals(method)) {
            String status = getQueryParam(query, "status");
            List<Appointment> list = (status != null && !status.isBlank() && !"ALL".equalsIgnoreCase(status))
                    ? appointmentDAO.getAppointmentsByStatus(status.trim())
                    : appointmentDAO.getAllAppointments();
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(',');
                sb.append(appointmentToJson(list.get(i)));
            }
            sb.append(']');
            sendJson(ex, 200, sb.toString());
        } else if ("POST".equals(method)) {
            Map<String, String> b = JsonUtil.parseObject(readBody(ex));
            int patientId = JsonUtil.parseInt(b, "patientId", 0);
            int doctorId = JsonUtil.parseInt(b, "doctorId", 0);
            String date = b.getOrDefault("appointmentDate", "").trim();
            String time = b.getOrDefault("appointmentTime", "10:00 AM").trim();
            if (patientId <= 0 || doctorId <= 0 || date.isEmpty()) {
                sendJson(ex, 400, "{\"error\":\"Patient, doctor, and date are required\"}");
                return;
            }
            Appointment a = new Appointment(0, patientId, doctorId, date, time,
                    b.getOrDefault("reason", "General Consultation"), "SCHEDULED");
            boolean ok = appointmentDAO.bookAppointment(a);
            sendJson(ex, ok ? 201 : 500, ok ? "{\"id\":" + a.getId() + ",\"success\":true}" : "{\"error\":\"Failed to book appointment\"}");
        } else if ("PUT".equals(method) && path.endsWith("/status")) {
            String trimmed = path.substring(0, path.length() - "/status".length());
            int id = extractTrailingId(trimmed, "/api/appointments/");
            Map<String, String> b = JsonUtil.parseObject(readBody(ex));
            String status = b.getOrDefault("status", "COMPLETED");
            boolean ok = id > 0 && appointmentDAO.updateStatus(id, status);
            sendJson(ex, ok ? 200 : 404, ok ? "{\"updated\":true}" : "{\"error\":\"Appointment not found\"}");
        } else if ("DELETE".equals(method)) {
            int id = extractTrailingId(path, "/api/appointments/");
            boolean ok = id > 0 && appointmentDAO.deleteAppointment(id);
            sendJson(ex, ok ? 200 : 404, ok ? "{\"deleted\":true}" : "{\"error\":\"Appointment not found\"}");
        } else {
            sendJson(ex, 405, "{\"error\":\"Method not allowed\"}");
        }
    }

    private static void handleBills(HttpExchange ex) throws IOException {
        if (handleCors(ex)) return;
        String method = ex.getRequestMethod().toUpperCase();
        String path = ex.getRequestURI().getPath();

        if ("GET".equals(method)) {
            List<Bill> list = billDAO.getAllBills();
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(',');
                sb.append(billToJson(list.get(i)));
            }
            sb.append(']');
            sendJson(ex, 200, sb.toString());
        } else if ("POST".equals(method)) {
            Map<String, String> b = JsonUtil.parseObject(readBody(ex));
            int patientId = JsonUtil.parseInt(b, "patientId", 0);
            if (patientId <= 0) {
                sendJson(ex, 400, "{\"error\":\"Patient is required\"}");
                return;
            }
            double consult = JsonUtil.parseDouble(b, "consultationFee", 500.0);
            double treat = JsonUtil.parseDouble(b, "treatmentCharges", 0.0);
            double med = JsonUtil.parseDouble(b, "medicineCharges", 0.0);
            double disc = JsonUtil.parseDouble(b, "discount", 0.0);
            double total = Math.max(0.0, (consult + treat + med) - disc);
            Bill bill = new Bill(0, patientId, 0, consult, treat, med, disc, total,
                    b.getOrDefault("paymentStatus", "PAID"),
                    b.getOrDefault("paymentMode", "CASH"));
            boolean ok = billDAO.generateBill(bill);
            sendJson(ex, ok ? 201 : 500, ok ? "{\"id\":" + bill.getId() + ",\"totalAmount\":" + total + "}" : "{\"error\":\"Failed to generate bill\"}");
        } else if ("PUT".equals(method) && path.endsWith("/pay")) {
            String trimmed = path.substring(0, path.length() - "/pay".length());
            int id = extractTrailingId(trimmed, "/api/bills/");
            boolean ok = id > 0 && billDAO.updatePaymentStatus(id, "PAID");
            sendJson(ex, ok ? 200 : 404, ok ? "{\"updated\":true}" : "{\"error\":\"Bill not found\"}");
        } else {
            sendJson(ex, 405, "{\"error\":\"Method not allowed\"}");
        }
    }

    private static void handleStatic(HttpExchange ex) throws IOException {
        if (handleCors(ex)) return;
        String reqPath = ex.getRequestURI().getPath();
        if ("/".equals(reqPath) || reqPath.isBlank()) {
            reqPath = "/index.html";
        }
        // Prevent path traversal
        if (reqPath.contains("..")) {
            sendText(ex, 403, "text/plain", "Forbidden");
            return;
        }
        String resourcePath = "web" + reqPath;
        byte[] content = readStaticResource(resourcePath);
        if (content == null) {
            content = readStaticResource("web/index.html");
            reqPath = "/index.html";
        }
        if (content == null) {
            sendText(ex, 404, "text/plain", "Resource not found");
            return;
        }
        String contentType = "text/plain; charset=utf-8";
        if (reqPath.endsWith(".html")) contentType = "text/html; charset=utf-8";
        else if (reqPath.endsWith(".css")) contentType = "text/css; charset=utf-8";
        else if (reqPath.endsWith(".js")) contentType = "application/javascript; charset=utf-8";
        else if (reqPath.endsWith(".svg")) contentType = "image/svg+xml";
        else if (reqPath.endsWith(".png")) contentType = "image/png";

        ex.getResponseHeaders().set("Content-Type", contentType);
        ex.sendResponseHeaders(200, content.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(content);
        }
    }

    private static byte[] readStaticResource(String resourcePath) {
        try (InputStream is = WebServer.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (is != null) {
                return is.readAllBytes();
            }
        } catch (IOException ignored) {}
        Path fsPath = Paths.get("resources", resourcePath);
        if (Files.exists(fsPath) && Files.isRegularFile(fsPath)) {
            try {
                return Files.readAllBytes(fsPath);
            } catch (IOException ignored) {}
        }
        return null;
    }

    private static String patientToJson(Patient p) {
        return String.format(java.util.Locale.US,
                "{\"id\":%d,\"name\":%s,\"age\":%d,\"gender\":%s,\"phone\":%s,\"bloodGroup\":%s,\"address\":%s,\"medicalHistory\":%s}",
                p.getId(), JsonUtil.str(p.getName()), p.getAge(), JsonUtil.str(p.getGender()),
                JsonUtil.str(p.getPhone()), JsonUtil.str(p.getBloodGroup()),
                JsonUtil.str(p.getAddress()), JsonUtil.str(p.getMedicalHistory()));
    }

    private static String doctorToJson(Doctor d) {
        return String.format(java.util.Locale.US,
                "{\"id\":%d,\"name\":%s,\"specialization\":%s,\"qualification\":%s,\"phone\":%s,\"email\":%s,\"consultationFee\":%.2f,\"availableDays\":%s,\"status\":%s}",
                d.getId(), JsonUtil.str(d.getName()), JsonUtil.str(d.getSpecialization()),
                JsonUtil.str(d.getQualification()), JsonUtil.str(d.getPhone()), JsonUtil.str(d.getEmail()),
                d.getConsultationFee(), JsonUtil.str(d.getAvailableDays()), JsonUtil.str(d.getStatus()));
    }

    private static String appointmentToJson(Appointment a) {
        return String.format(java.util.Locale.US,
                "{\"id\":%d,\"patientId\":%d,\"patientName\":%s,\"doctorId\":%d,\"doctorName\":%s,\"doctorSpecialization\":%s,\"appointmentDate\":%s,\"appointmentTime\":%s,\"reason\":%s,\"status\":%s}",
                a.getId(), a.getPatientId(), JsonUtil.str(a.getPatientName()),
                a.getDoctorId(), JsonUtil.str(a.getDoctorName()), JsonUtil.str(a.getDoctorSpecialization()),
                JsonUtil.str(a.getAppointmentDate()), JsonUtil.str(a.getAppointmentTime()),
                JsonUtil.str(a.getReason()), JsonUtil.str(a.getStatus()));
    }

    private static String billToJson(Bill b) {
        String dateStr = b.getBillDate() != null
                ? new SimpleDateFormat("yyyy-MM-dd HH:mm").format(b.getBillDate())
                : "N/A";
        return String.format(java.util.Locale.US,
                "{\"id\":%d,\"patientId\":%d,\"patientName\":%s,\"appointmentId\":%d,\"consultationFee\":%.2f,\"treatmentCharges\":%.2f,\"medicineCharges\":%.2f,\"discount\":%.2f,\"totalAmount\":%.2f,\"paymentStatus\":%s,\"paymentMode\":%s,\"billDate\":%s}",
                b.getId(), b.getPatientId(), JsonUtil.str(b.getPatientName()), b.getAppointmentId(),
                b.getConsultationFee(), b.getTreatmentCharges(), b.getMedicineCharges(),
                b.getDiscount(), b.getTotalAmount(), JsonUtil.str(b.getPaymentStatus()),
                JsonUtil.str(b.getPaymentMode()), JsonUtil.str(dateStr));
    }

    private static boolean handleCors(HttpExchange ex) throws IOException {
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        ex.getResponseHeaders().set("Access-Control-Allow-Methods", "GET,POST,PUT,DELETE,OPTIONS");
        ex.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
        if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod())) {
            ex.sendResponseHeaders(204, -1);
            return true;
        }
        return false;
    }

    private static String readBody(HttpExchange ex) throws IOException {
        try (InputStream is = ex.getRequestBody()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static void sendJson(HttpExchange ex, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static void sendText(HttpExchange ex, int status, String type, String text) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", type);
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static int extractTrailingId(String path, String prefix) {
        if (!path.startsWith(prefix)) return -1;
        String rest = path.substring(prefix.length()).replaceAll("/+$", "");
        try {
            return Integer.parseInt(rest);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static String getQueryParam(String query, String key) {
        if (query == null || query.isBlank()) return null;
        for (String pair : query.split("&")) {
            int idx = pair.indexOf('=');
            if (idx > 0 && pair.substring(0, idx).equals(key)) {
                return URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8);
            }
        }
        return null;
    }
}
