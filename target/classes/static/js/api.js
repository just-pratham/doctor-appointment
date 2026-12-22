window.appApi = {
    async request(url, options) {
        const method = options?.method || "GET";
        console.log(`Calling ${method} ${url}`);

        try {
            const response = await fetch(url, options);
            const contentType = response.headers.get("content-type") || "";
            const body = contentType.includes("application/json") ? await response.json() : null;

            if (!response.ok) {
                throw new Error(body?.message || `Request failed (${response.status})`);
            }
            console.log(`${method} ${url} succeeded`);
            return body;
        } catch (error) {
            console.error(error);
            throw error;
        }
    },

    showMessage(element, message, type) {
        element.textContent = message;
        element.className = `alert alert-${type}`;
    },

    clearMessage(element) {
        element.textContent = "";
        element.className = "alert d-none";
    }
};
