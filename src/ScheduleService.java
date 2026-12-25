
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

    // Бос уақыттарды іздеу
    public List<LocalDateTime> findFreeTime(
            LocalDateTime start, LocalDateTime end) {

        List<LocalDateTime> freeTimes = new ArrayList<>();

        LocalDateTime current = start;

        while (!current.isAfter(end)) {
            if (isAvailable(current)) {
                freeTimes.add(current);
            }
            current = current.plusHours(1);
        }

        return freeTimes;
    }

    // Қабылдауды болдырмау
    public boolean cancelAppointment(int id) {
        return appointments.removeIf(
                appointment -> appointment.getId() == id);
    }
}
