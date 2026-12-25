
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ScheduleService {

    private final List<Appointment> appointments = new ArrayList<>();

    public void addAppointment(Appointment appointment) {
        appointments.add(appointment);
    }

    public List<Appointment> getAppointments() {
        return appointments;
    }

    public boolean isAvailable(LocalDateTime dateTime) {
        for (Appointment appointment : appointments) {
            if (appointment.getDate().equals(dateTime)) {
                return false;
            }
        }
        return true;
    }
}
