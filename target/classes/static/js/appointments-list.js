document.addEventListener("DOMContentLoaded", () => {
    const tableBody = document.getElementById("appointments-table-body");
    const message = document.getElementById("appointments-message");

    async function loadAppointments() {
        window.appApi.clearMessage(message);
        try {
            const response = await window.appApi.request("/api/appointments");
            const appointments = response.data || [];
            tableBody.replaceChildren();

            if (appointments.length === 0) {
                const row = tableBody.insertRow();
                const cell = row.insertCell();
                cell.colSpan = 7;
                cell.className = "text-secondary p-4";
                cell.textContent = "No appointments have been booked yet.";
                return;
            }

            appointments.forEach((appointment) => {
                const row = tableBody.insertRow();
                [
                    appointment.patientName,
                    appointment.patientEmail,
                    appointment.appointmentDate,
                    appointment.appointmentTime
                ].forEach((value) => {
                    row.insertCell().textContent = value || "—";
                });

                const statusCell = row.insertCell();
                const statusBadge = document.createElement("span");
                const statusClass = {
                    BOOKED: "status-booked",
                    COMPLETED: "status-completed",
                    CANCELLED: "status-cancelled"
                }[appointment.status] || "status-booked";
                statusBadge.className = `status-badge ${statusClass}`;
                statusBadge.innerHTML = `<i class="bi bi-circle-fill"></i>${appointment.status || "UNKNOWN"}`;
                statusCell.append(statusBadge);
                row.insertCell().textContent = appointment.doctor?.name || "—";

                const actionCell = row.insertCell();
                if (appointment.status === "CANCELLED") {
                    actionCell.textContent = "Cancelled";
                    actionCell.className = "text-secondary";
                    return;
                }

                const cancelButton = document.createElement("button");
                cancelButton.type = "button";
                cancelButton.className = "btn btn-sm btn-outline-danger";
                cancelButton.textContent = "Cancel";
                cancelButton.addEventListener("click", async () => {
                    cancelButton.disabled = true;
                    try {
                        const result = await window.appApi.request(
                            `/api/appointments/${encodeURIComponent(appointment.id)}/cancel`,
                            { method: "PUT" }
                        );
                        window.appApi.showMessage(
                            message,
                            result.message || "Appointment cancelled successfully.",
                            "success"
                        );
                        await loadAppointments();
                    } catch (error) {
                        cancelButton.disabled = false;
                        window.appApi.showMessage(message, error.message, "danger");
                    }
                });
                actionCell.append(cancelButton);
            });
        } catch (error) {
            tableBody.replaceChildren();
            window.appApi.showMessage(message, error.message, "danger");
        }
    }

    loadAppointments();
});
