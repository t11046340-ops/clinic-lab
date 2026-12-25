
const doctorList = document.getElementById("doctor-list");
const doctorSelect = document.getElementById("doctorName");
const bookingForm = document.getElementById("booking-form");
const bookingMessage = document.getElementById("booking-message");

// Дәрігерлер тізімін серверден алу
async function loadDoctors() {
    try {
        const response = await fetch("/api/doctors");

        if (!response.ok) {
            throw new Error("Дәрігерлерді жүктеу қатесі");
        }

        const doctors = await response.json();

        doctorList.innerHTML = "";
        doctorSelect.innerHTML =
            '<option value="">Дәрігерді таңдаңыз</option>';

        doctors.forEach(doctor => {
            const card = document.createElement("article");
            card.className = "card";

            const icon = document.createElement("div");
            icon.className = "card-icon";
            icon.textContent = "⚕";

            const name = document.createElement("h3");
            name.textContent = doctor.name;

            const specialty = document.createElement("p");
            specialty.textContent = doctor.specialty;

            const status = document.createElement("p");
            status.className = "doctor-status";
            status.textContent = "Қабылдауға жазылуға болады";

            card.append(icon, name, specialty, status);
            doctorList.appendChild(card);

            const option = document.createElement("option");
            option.value = doctor.name;
            option.textContent =
                doctor.name + " — " + doctor.specialty;

            doctorSelect.appendChild(option);
        });

    } catch (error) {
        doctorList.textContent =
            "Дәрігерлер тізімін жүктеу мүмкін болмады.";

        console.error(error);
    }
}

// Қабылдауға жазылу
bookingForm.addEventListener("submit", async function(event) {
    event.preventDefault();

    const patientName =
        document.getElementById("patientName").value.trim();

    const doctorName = doctorSelect.value;

    const appointmentDate =
        document.getElementById("appointmentDate").value;

    if (!patientName || !doctorName || !appointmentDate) {
        bookingMessage.textContent =
            "Барлық өрістерді толтырыңыз.";

        return;
    }

    const data = new URLSearchParams();

    data.append("patientName", patientName);
    data.append("doctorName", doctorName);
    data.append("appointmentDate", appointmentDate);

    try {
        bookingMessage.textContent = "Жазылу жіберілуде...";

        const response = await fetch("/api/bookings", {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: data.toString()
        });

        const result = await response.json();

        bookingMessage.textContent = result.message;

        if (response.ok) {
            bookingMessage.style.color = "#078b98";
            bookingForm.reset();
        } else {
            bookingMessage.style.color = "#d9534f";
        }

    } catch (error) {
        bookingMessage.textContent =
            "Сервермен байланысу мүмкін болмады.";

        bookingMessage.style.color = "#d9534f";
        console.error(error);
    }
});

// Бетті ашқанда дәрігерлерді жүктеу
document.addEventListener("DOMContentLoaded", loadDoctors);
