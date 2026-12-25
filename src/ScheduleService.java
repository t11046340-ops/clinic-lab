
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class ScheduleService {

    private final List<Appointment> appointments = new ArrayList<>();

    private final Set<LocalDate> holidays = Set.of(
            LocalDate.of(2027, 1, 1),
            LocalDate.of(2027, 1, 2),
            LocalDate.of(2027, 3, 8),
            LocalDate.of(2027, 3, 22),
            LocalDate.of(2027, 5, 1),
            LocalDate.of(2027, 5, 9),
            LocalDate.of(2027, 12, 16)
    );

    public void addAppointment(Appointment appointment) {
        appointments.add(appointment);
    }

    public List<Appointment> getAppointments() {
        return appointments;
    }

    public boolean isAvailable(LocalDateTime dateTime) {
        DayOfWeek day = dateTime.getDayOfWeek();

        if (day == DayOfWeek.SATURDAY ||
            day == DayOfWeek.SUNDAY) {
            return false;
        }

        if (holidays.contains(dateTime.toLocalDate())) {
            return false;
        }

        for (Appointment appointment : appointments) {
            if (appointment.getDate().equals(dateTime)) {
                return false;
            }
        }

        return true;
    }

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

    public boolean cancelAppointment(int id) {
        return appointments.removeIf(
                appointment -> appointment.getId() == id);
    }
}
