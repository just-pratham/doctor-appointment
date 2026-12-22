document.addEventListener("DOMContentLoaded", () => {
    const askForm = document.getElementById("ask-form");
    const askMessage = document.getElementById("ask-message");
    const askAnswer = document.getElementById("ask-answer");
    const askAnswerPlaceholder = document.getElementById("ask-answer-placeholder");
    const uploadForm = document.getElementById("upload-form");
    const uploadMessage = document.getElementById("upload-message");
    const fileInput = document.getElementById("knowledge-file");
    const uploadDropzone = document.querySelector(".upload-dropzone");
    const selectedFileName = document.getElementById("selected-file-name");
    const documentsList = document.getElementById("documents-list");
    const documentsMessage = document.getElementById("documents-message");
    const faqForm = document.getElementById("faq-form");
    const faqMessage = document.getElementById("faq-message");
    const faqAnswer = document.getElementById("faq-answer");

    async function loadDocuments() {
        try {
            const documents = await window.appApi.request("/api/documents");
            documentsList.replaceChildren();

            if (!documents.length) {
                const item = document.createElement("li");
                item.className = "list-group-item text-secondary";
                item.textContent = "No documents have been uploaded yet.";
                documentsList.append(item);
                return;
            }

            documents.forEach((document) => {
                const item = document.createElement("li");
                item.className = "list-group-item d-flex justify-content-between gap-3";

                const fileName = document.createElement("span");
                fileName.textContent = document.fileName;
                const fileSize = document.createElement("span");
                fileSize.className = "text-secondary text-nowrap";
                fileSize.textContent = `${formatFileSize(document.fileSize)} · ${formatDate(document.uploadDate)}`;

                item.append(fileName, fileSize);
                documentsList.append(item);
            });
        } catch (error) {
            documentsList.replaceChildren();
            window.appApi.showMessage(documentsMessage, error.message, "danger");
        }
    }

    function formatFileSize(fileSize) {
        if (fileSize < 1024) {
            return `${fileSize} B`;
        }
        return `${(fileSize / 1024).toFixed(1)} KB`;
    }

    function formatDate(uploadDate) {
        if (!uploadDate) {
            return "Date unavailable";
        }
        return new Date(uploadDate).toLocaleDateString();
    }

    async function submitQuestion(form, inputId, endpoint, messageElement, answerElement) {
        window.appApi.clearMessage(messageElement);
        answerElement.textContent = "";
        answerElement.classList.add("d-none");
        if (answerElement === askAnswer) {
            askAnswerPlaceholder.classList.add("d-none");
        }
        const submitButton = form.querySelector('button[type="submit"]');
        submitButton.disabled = true;

        try {
            const response = await window.appApi.request(endpoint, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ question: document.getElementById(inputId).value })
            });
            answerElement.textContent = response.answer || "No answer was returned.";
            answerElement.classList.remove("d-none");
        } catch (error) {
            window.appApi.showMessage(messageElement, error.message, "danger");
        } finally {
            submitButton.disabled = false;
        }
    }

    function updateSelectedFile() {
        selectedFileName.textContent = fileInput.files.length
            ? fileInput.files[0].name
            : "No file selected";
    }

    fileInput.addEventListener("change", updateSelectedFile);
    ["dragenter", "dragover"].forEach((eventName) => {
        uploadDropzone.addEventListener(eventName, (event) => {
            event.preventDefault();
            uploadDropzone.classList.add("is-dragging");
        });
    });
    ["dragleave", "drop"].forEach((eventName) => {
        uploadDropzone.addEventListener(eventName, (event) => {
            event.preventDefault();
            uploadDropzone.classList.remove("is-dragging");
        });
    });
    uploadDropzone.addEventListener("drop", (event) => {
        const [file] = event.dataTransfer.files;
        if (file) {
            const transfer = new DataTransfer();
            transfer.items.add(file);
            fileInput.files = transfer.files;
            updateSelectedFile();
        }
    });

    askForm.addEventListener("submit", (event) => {
        event.preventDefault();
        submitQuestion(askForm, "ask-question", "/api/ai/ask", askMessage, askAnswer);
    });

    faqForm.addEventListener("submit", (event) => {
        event.preventDefault();
        submitQuestion(faqForm, "faq-question", "/api/ai/faq", faqMessage, faqAnswer);
    });

    uploadForm.addEventListener("submit", async (event) => {
        event.preventDefault();
        window.appApi.clearMessage(uploadMessage);
        const submitButton = uploadForm.querySelector('button[type="submit"]');
        submitButton.disabled = true;

        try {
            const response = await window.appApi.request("/api/documents/upload", {
                method: "POST",
                body: new FormData(uploadForm)
            });
            console.log("Upload successful");
            window.appApi.showMessage(uploadMessage, "PDF uploaded successfully", "success");
            uploadForm.reset();
            updateSelectedFile();
            await loadDocuments();
        } catch (error) {
            window.appApi.showMessage(uploadMessage, error.message, "danger");
        } finally {
            submitButton.disabled = false;
        }
    });

    loadDocuments();
});
