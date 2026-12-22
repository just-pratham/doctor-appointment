document.addEventListener("DOMContentLoaded", () => {
    const list = document.getElementById("doctors-list");
    const message = document.getElementById("doctors-message");
    const form = document.getElementById("doctor-form");
    const formMessage = document.getElementById("doctor-form-message");
    const submitButton = document.getElementById("doctor-submit");
    const searchForm = document.getElementById("doctor-search-form");
    const searchInput = document.getElementById("specialization-search");
    const clearSearchButton = document.getElementById("doctor-search-clear");
    const detailsModal = new bootstrap.Modal(document.getElementById("doctor-details-modal"));
    const detailsContent = document.getElementById("doctor-details-content");

    function renderDoctors(doctors) {
        list.replaceChildren();
        if (doctors.length === 0) {
            const emptyState = document.createElement("div");
            emptyState.className = "col-12";
            const emptyCard = document.createElement("div");
            emptyCard.className = "content-card text-secondary";
            emptyCard.textContent = "No matching doctors found.";
            emptyState.append(emptyCard);
            list.append(emptyState);
            return;
        }

        doctors.forEach((doctor) => {
            const column = document.createElement("div");
            column.className = "col-sm-6 col-lg-4";
            const card = document.createElement("article");
            card.className = "doctor-card";

            const cardHeader = document.createElement("div");
            cardHeader.className = "d-flex justify-content-between align-items-start";
            const initials = document.createElement("div");
            initials.className = "doctor-avatar";
            initials.textContent = (doctor.name || "D").split(/\s+/).map((part) => part[0]).slice(0, 2).join("");
            const availability = document.createElement("span");
            availability.className = "doctor-care-label";
            availability.innerHTML = '<i class="bi bi-heart-pulse me-1"></i>Care team';
            cardHeader.append(initials, availability);

            const name = document.createElement("h2");
            name.className = "h5 mt-3 mb-1";
            name.textContent = doctor.name;

            const specialization = document.createElement("p");
            specialization.className = "doctor-specialty-badge mb-3";
            specialization.textContent = doctor.specialization;

            const experience = document.createElement("p");
            experience.className = "doctor-experience mb-3";
            experience.innerHTML = `<i class="bi bi-award me-2"></i>${doctor.experience} years of experience`;

            const detailsButton = document.createElement("button");
            detailsButton.type = "button";
            detailsButton.className = "btn btn-outline-primary btn-sm w-100";
            detailsButton.innerHTML = 'View details <i class="bi bi-arrow-right ms-1"></i>';
            detailsButton.addEventListener("click", () => {
                detailsContent.replaceChildren();

                const nameHeading = document.createElement("h3");
                nameHeading.className = "h4";
                nameHeading.textContent = doctor.name;
                const specialty = document.createElement("p");
                specialty.className = "doctor-specialty-badge";
                specialty.textContent = doctor.specialization;
                const experienceDetails = document.createElement("p");
                experienceDetails.className = "text-secondary mt-3 mb-0";
                experienceDetails.innerHTML = `<i class="bi bi-award me-2"></i>${doctor.experience} years of experience`;

                detailsContent.append(nameHeading, specialty, experienceDetails);
                detailsModal.show();
            });

            card.append(cardHeader, name, specialization, experience, detailsButton);
            column.append(card);
            list.append(column);
        });
    }

    async function loadDoctors(specialization = "") {
        window.appApi.clearMessage(message);
        const searchTerm = specialization.trim();
        const endpoint = searchTerm
            ? `/api/doctors/search?${new URLSearchParams({ specialization: searchTerm })}`
            : "/api/doctors";

        try {
            const response = await window.appApi.request(endpoint);
            renderDoctors(response.data || []);
        } catch (error) {
            list.replaceChildren();
            window.appApi.showMessage(message, error.message, "danger");
        }
    }

    form.addEventListener("submit", async (event) => {
        event.preventDefault();
        window.appApi.clearMessage(formMessage);
        submitButton.disabled = true;

        const formData = new FormData(form);
        const doctor = {
            name: formData.get("name"),
            specialization: formData.get("specialization"),
            experience: Number(formData.get("experience"))
        };

        try {
            const response = await window.appApi.request("/api/doctors", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(doctor)
            });
            window.appApi.showMessage(
                formMessage,
                response.message || "Doctor added successfully.",
                "success"
            );
            form.reset();
            searchInput.value = "";
            await loadDoctors();
        } catch (error) {
            window.appApi.showMessage(formMessage, error.message, "danger");
        } finally {
            submitButton.disabled = false;
        }
    });

    searchForm.addEventListener("submit", (event) => {
        event.preventDefault();
        loadDoctors(searchInput.value);
    });

    clearSearchButton.addEventListener("click", () => {
        searchInput.value = "";
        loadDoctors();
    });

    loadDoctors();
});
