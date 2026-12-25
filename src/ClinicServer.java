
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class ClinicServer {

    private static final DoctorController doctorController =
            new DoctorController();

    private static final ScheduleService scheduleService =
            new ScheduleService();

    private static final AtomicInteger nextId =
            new AtomicInteger(1);

    public static void main(String[] args) throws IOException {

        HttpServer server = HttpServer.create(
                new InetSocketAddress(8081), 0);

        Path publicFolder = Path.of("public")
                .toAbsolutePath().normalize();

        server.createContext("/api/doctors", exchange -> {
            try {
                String query = exchange.getRequestURI().getQuery();
                List<Doctor> doctors;

                if (query != null && query.startsWith("specialty=")) {
                    String specialty = URLDecoder.decode(
                            query.substring("specialty=".length()),
                            StandardCharsets.UTF_8);
                    doctors = doctorController.getDoctorsBySpecialty(specialty);
                } else {
                    doctors = doctorController.getAllDoctors();
                }

                StringBuilder json = new StringBuilder("[");
                for (int i = 0; i < doctors.size(); i++) {
                    Doctor d = doctors.get(i);
                    if (i > 0) json.append(",");
                    json.append("{\"id\":").append(d.getId())
                        .append(",\"name\":\"").append(d.getName())
                        .append("\",\"specialty\":\"").append(d.getSpecialty())
                        .append("\"}");
                }
                json.append("]");

                sendJson(exchange, 200, json.toString());
            } catch (Exception e) {
                sendJson(exchange, 500, "{\"message\":\"Сервер қатесі\"}");
            }
        });

        server.createContext("/api/bookings", exchange -> {
            try {
                if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                    String body = new String(
                            exchange.getRequestBody().readAllBytes(),
                            StandardCharsets.UTF_8);

                    String patient = getValue(body, "patientName");
                    String doctor = getValue(body, "doctorName");
                    String dateText = getValue(body, "appointmentDate");

                    if (patient.isBlank() || doctor.isBlank()
                            || dateText.isBlank()) {
                        sendJson(exchange, 400,
                                "{\"message\":\"Барлық өрістерді толтырыңыз\"}");
                        return;
                    }

                    LocalDateTime date = LocalDateTime.parse(dateText);

                    if (!scheduleService.isAvailable(date)) {
                        sendJson(exchange, 409,
                                "{\"message\":\"Бұл уақыт бос емес\"}");
                        return;
                    }

                    Appointment appointment = new Appointment(
                            nextId.getAndIncrement(),
                            patient, doctor, date, "Asia/Almaty");

                    scheduleService.addAppointment(appointment);

                    sendJson(exchange, 200,
                            "{\"message\":\"Қабылдауға сәтті жазылдыңыз!\"}");
                } else {
                    sendJson(exchange, 405,
                            "{\"message\":\"Әдіс қолдау таппайды\"}");
                }
            } catch (Exception e) {
                sendJson(exchange, 400,
                        "{\"message\":\"Мәліметтерді тексеріңіз\"}");
            }
        });

        server.createContext("/", exchange -> {
            try {
                String requestPath = exchange.getRequestURI().getPath();
                if (requestPath.equals("/")) requestPath = "/index.html";

                Path file = publicFolder.resolve(
                        requestPath.substring(1)).normalize();

                if (!file.startsWith(publicFolder)
                        || !Files.isRegularFile(file)) {
                    exchange.sendResponseHeaders(404, -1);
                    return;
                }

                String type = "text/plain; charset=UTF-8";
                if (requestPath.endsWith(".html"))
                    type = "text/html; charset=UTF-8";
                else if (requestPath.endsWith(".css"))
                    type = "text/css; charset=UTF-8";
                else if (requestPath.endsWith(".js"))
                    type = "application/javascript; charset=UTF-8";
                else if (requestPath.endsWith(".png"))
                    type = "image/png";

                byte[] data = Files.readAllBytes(file);
                exchange.getResponseHeaders().set("Content-Type", type);
                exchange.sendResponseHeaders(200, data.length);
                exchange.getResponseBody().write(data);
            } catch (Exception e) {
                exchange.sendResponseHeaders(500, -1);
            } finally {
                exchange.close();
            }
        });

        server.start();
        System.out.println("Клиника сервері іске қосылды!");
        System.out.println("Сайт: http://localhost:8081");
    }

    private static String getValue(String body, String key) {
        for (String part : body.split("&")) {
            String[] pair = part.split("=", 2);
            if (pair.length == 2 && pair[0].equals(key)) {
                return URLDecoder.decode(
                        pair[1], StandardCharsets.UTF_8);
            }
        }
        return "";
    }

    private static void sendJson(
            com.sun.net.httpserver.HttpExchange exchange,
            int status, String json) throws IOException {

        byte[] data = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set(
                "Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(status, data.length);
        exchange.getResponseBody().write(data);
        exchange.close();
    }
}
