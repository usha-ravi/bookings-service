document.addEventListener("DOMContentLoaded", () => {
    const autoSubmitElements = document.querySelectorAll("[data-autosubmit]");
    autoSubmitElements.forEach((element) => {
        element.addEventListener("change", () => {
            const form = element.closest("form");
            if (form) {
                form.submit();
            }
        });
    });
});
