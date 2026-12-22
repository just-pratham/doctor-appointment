document.addEventListener("DOMContentLoaded", () => {
    const form = document.getElementById("user-form");
    const formMessage = document.getElementById("user-form-message");
    const listMessage = document.getElementById("users-message");
    const tableBody = document.getElementById("users-table-body");
    const submitButton = document.getElementById("user-submit");

    async function loadUsers() {
        window.appApi.clearMessage(listMessage);
        try {
            const response = await window.appApi.request("/api/users");
            const users = response.data || [];
            tableBody.replaceChildren();

            if (users.length === 0) {
                const row = tableBody.insertRow();
                const cell = row.insertCell();
                cell.colSpan = 3;
                cell.className = "text-secondary p-4";
                cell.textContent = "No users have been registered yet.";
                return;
            }

            users.forEach((user) => {
                const row = tableBody.insertRow();
                [user.name, user.email, user.role].forEach((value) => {
                    row.insertCell().textContent = value || "—";
                });
            });
        } catch (error) {
            tableBody.replaceChildren();
            window.appApi.showMessage(listMessage, error.message, "danger");
        }
    }

    form.addEventListener("submit", async (event) => {
        event.preventDefault();
        window.appApi.clearMessage(formMessage);
        submitButton.disabled = true;

        const formData = new FormData(form);
        const user = {
            name: formData.get("name"),
            email: formData.get("email"),
            password: formData.get("password") || null,
            role: formData.get("role")
        };

        try {
            const response = await window.appApi.request("/api/users", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(user)
            });
            window.appApi.showMessage(
                formMessage,
                response.message || "User created successfully.",
                "success"
            );
            form.reset();
            await loadUsers();
        } catch (error) {
            window.appApi.showMessage(formMessage, error.message, "danger");
        } finally {
            submitButton.disabled = false;
        }
    });

    loadUsers();
});
