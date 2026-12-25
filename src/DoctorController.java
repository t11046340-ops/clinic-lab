
import java.util.ArrayList;
import java.util.List;

public class DoctorController {
    private List<Doctor> doctors = new ArrayList<>();

    public DoctorController() {
        doctors.add(new Doctor(1, "Айжан Сәрсенова", "Кардиолог"));
        doctors.add(new Doctor(2, "Ерлан Мұратов", "Терапевт"));
        doctors.add(new Doctor(3, "Дана Қасымова", "Невролог"));
        doctors.add(new Doctor(4, "Марат Әлиев", "Кардиолог"));
    }

    public List<Doctor> getAllDoctors() {
        return doctors;
    }

    public List<Doctor> getDoctorsBySpecialty(String specialty) {
        List<Doctor> result = new ArrayList<>();

        for (Doctor doctor : doctors) {
            if (doctor.getSpecialty().equalsIgnoreCase(specialty)) {
                result.add(doctor);
            }
        }

        return result;
    }
}
