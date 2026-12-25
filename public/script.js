
const doctorList = document.getElementById("doctor-list");
const doctorSelect = document.getElementById("doctorName");
const specialtyFilter = document.getElementById("specialty-filter");
const bookingForm = document.getElementById("booking-form");
const bookingMessage = document.getElementById("booking-message");
const scheduleList = document.getElementById("schedule-list");

async function loadDoctors() {
    try {
        const specialty = specialtyFilter.value;
        const url = specialty
            ? `/api/doctors?specialty=${encodeURIComponent(specialty)}`
            : "/api/doctors";

        const response = await fetch(url);
        if (!response.ok) throw new Error("Дәрігерлер жүктелмеді");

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
            status.textContent = "Қабылдауға жазылуға болады";

            card.append(icon, name, specialty, status);
            doctorList.appendChild(card);

            const option = document.createElement("option");
            option.value = doctor.name;
            option.textContent =
                doctor.name + " — " + doctor.specialty;

            doctorSelect.appendChild(option);
        });

        if (doctors.length === 0) {
            doctorList.textContent = "Дәрігер табылмады.";
        }
    } catch (error) {
        doctorList.textContent =
            "Дәрігерлер тізімін жүктеу мүмкін болмады.";
        console.error(error);
    }
}

specialtyFilter.addEventListener("change", loadDoctors);

bookingForm.addEventListener("submit", async event => {
    event.preventDefault();

    const data = new URLSearchParams();
    data.append("patientName",
        document.getElementById("patientName").value.trim());
    data.append("doctorName", doctorSelect.value);
    data.append("appointmentDate",
        document.getElementById("appointmentDate").value);

    try {
        bookingMessage.textContent = "Жазылу өңделуде...";

        const response = await fetch("/api/bookings", {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: data.toString()
        });

        const result = await response.json();

        bookingMessage.textContent = result.message;
        bookingMessage.style.color =
            response.ok ? "#078b98" : "#d9534f";

        if (response.ok) {
            bookingForm.reset();
            await loadSchedule();
        }
    } catch (error) {
        bookingMessage.textContent =
            "Сервермен байланысу мүмкін болмады.";
        bookingMessage.style.color = "#d9534f";
    }
});

async function loadSchedule() {
    try {
        const response = await fetch("/api/bookings");
        if (!response.ok) throw new Error("Кесте жүктелмеді");

        const appointments = await response.json();
        scheduleList.innerHTML = "";

        if (appointments.length === 0) {
            scheduleList.textContent = "Әзірге жазылулар жоқ.";
            return;
        }

        appointments.forEach(appointment => {
            const card = document.createElement("article");
            card.className = "card";

            const title = document.createElement("h3");
            title.textContent = "Қабылдау №" + appointment.id;

            const patient = document.createElement("p");
            patient.textContent =
                "Пациент: " + appointment.patientName;

            const doctor = document.createElement("p");
            doctor.textContent =
                "Дәрігер: " + appointment.doctorName;

            const date = document.createElement("p");
            date.textContent =
                "Уақыты: " +
                new Date(appointment.date).toLocaleString("kk-KZ");

            const cancelButton = document.createElement("button");
            cancelButton.type = "button";
            cancelButton.textContent = "Жазылудан бас тарту";

            cancelButton.addEventListener("click", async () => {
                try {
                    const result = await fetch(
                        `/api/bookings?id=${appointment.id}`,
                        { method: "DELETE" }
                    );

                    const message = await result.json();
                    alert(message.message);
                    await loadSchedule();
                } catch (error) {
                    alert("Жазылуды жою мүмкін болмады.");
                }
            });

            card.append(title, patient, doctor, date, cancelButton);
            scheduleList.appendChild(card);
        });
    } catch (error) {
        scheduleList.textContent =
            "Қабылдау кестесін жүктеу мүмкін болмады.";
    }
}

document.getElementById("refresh-schedule")
    .addEventListener("click", loadSchedule);

// Бос уақыттарды іздеу
document.getElementById("find-free-time")
    .addEventListener("click", async () => {
        const selectedDate =
            document.getElementById("free-date").value;

        const results =
            document.getElementById("free-time-results");

        if (!selectedDate) {
            results.textContent = "Алдымен күнді таңдаңыз.";
            return;
        }

        results.textContent = "Бос уақыттар ізделуде...";

        try {
            const response = await fetch(
                `/api/free-times?date=${encodeURIComponent(selectedDate)}`
            );

            const freeTimes = await response.json();
            results.innerHTML = "";

            if (!response.ok) {
                results.textContent =
                    freeTimes.message || "Іздеу кезінде қате пайда болды.";
                return;
            }

            if (freeTimes.length === 0) {
                results.textContent =
                    "Бұл күні бос уақыт жоқ немесе клиника демалыста.";
                return;
            }

            const heading = document.createElement("h3");
            heading.textContent = "Қолжетімді уақыттар:";
            results.appendChild(heading);

            freeTimes.forEach(time => {
                const button = document.createElement("button");
                button.type = "button";
                button.className = "main-btn";

                const date = new Date(time);
                button.textContent = date.toLocaleTimeString(
                    "kk-KZ",
                    { hour: "2-digit", minute: "2-digit" }
                );

                button.addEventListener("click", () => {
                    document.getElementById("appointmentDate").value =
                        time.slice(0, 16);

                    document.getElementById("booking")
                        .scrollIntoView({ behavior: "smooth" });
                });

                results.appendChild(button);
            });
        } catch (error) {
            results.textContent =
                "Сервермен байланысу мүмкін болмады.";
        }
    });

loadDoctors();
loadSchedule();
