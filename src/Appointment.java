
import java.time.LocalDateTime;

public class Appointment {
    private int id;
    private String patientName;
    private String doctorName;
    private LocalDateTime date;
    private String timeZone;

    public Appointment(int id, String patientName, String doctorName,
                       LocalDateTime date, String timeZone) {
        this.id = id;
        this.patientName = patientName;
        this.doctorName = doctorName;
        this.date = date;
        this.timeZone = timeZone;
    }

    public int getId() {
        return id;
    }

    public String getPatientName() {
        return patientName;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public String getTimeZone() {
        return timeZone;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public void setTimeZone(String timeZone) {
        this.timeZone = timeZone;
    }
}
