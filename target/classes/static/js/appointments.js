document.addEventListener("DOMContentLoaded", async () => {
    const doctorSelect = document.getElementById("doctor-id");
    const form = document.getElementById("booking-form");
    const message = document.getElementById("booking-message");
    const submitButton = document.getElementById("booking-submit");

    form.setAttribute("novalidate", "");

    try {
        const response = await window.appApi.request("/api/doctors");
        doctorSelect.replaceChildren(new Option("Select a doctor", ""));
        (response.data || []).forEach((doctor) => {
            doctorSelect.add(new Option(`${doctor.name} · ${doctor.specialization}`, doctor.id));
        });
        if (doctorSelect.options.length === 1) {
            doctorSelect.replaceChildren(new Option("No doctors available", ""));
            doctorSelect.disabled = true;
        } else {
            submitButton.disabled = false;
        }
    } catch (error) {
        doctorSelect.replaceChildren(new Option("Could not load doctors", ""));
        doctorSelect.disabled = true;
        window.appApi.showMessage(message, error.message, "danger");
    }

    form.addEventListener("submit", async (event) => {
        event.preventDefault();
        form.classList.add("was-validated");
        if (!form.checkValidity()) {
            form.reportValidity();
            return;
        }
        window.appApi.clearMessage(message);
        submitButton.disabled = true;

        const formData = new FormData(form);
        const request = {
            patientName: formData.get("patientName"),
            patientEmail: formData.get("patientEmail"),
            appointmentDate: formData.get("appointmentDate"),
            appointmentTime: formData.get("appointmentTime"),
            status: "BOOKED",
            doctor: { id: formData.get("doctorId") }
        };

        try {
            const response = await window.appApi.request("/api/appointments", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(request)
            });
            window.appApi.showMessage(message, response.message || "Appointment booked successfully.", "success");
            form.reset();
        } catch (error) {
            window.appApi.showMessage(message, error.message, "danger");
        } finally {
            submitButton.disabled = doctorSelect.disabled;
        }
    });
});
