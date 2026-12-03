"use strict";

document.querySelectorAll(".password-toggle").forEach(function (toggle) {
    toggle.addEventListener("click", function () {
        var passwordInput = document.getElementById(toggle.getAttribute("aria-controls"));
        var isVisible = passwordInput.type === "text";

        passwordInput.type = isVisible ? "password" : "text";
        toggle.textContent = isVisible ? "Show" : "Hide";
        toggle.setAttribute("aria-pressed", String(!isVisible));
    });
});

var registrationForm = document.getElementById("register-form");

if (registrationForm) {
    var passwordInput = document.getElementById("register-password");
    var confirmationInput = document.getElementById("register-confirm-password");

    function validatePasswordMatch() {
        if (confirmationInput.value && confirmationInput.value !== passwordInput.value) {
            confirmationInput.setCustomValidity("Passwords do not match.");
        } else {
            confirmationInput.setCustomValidity("");
        }
    }

    passwordInput.addEventListener("input", validatePasswordMatch);
    confirmationInput.addEventListener("input", validatePasswordMatch);
}

document.querySelectorAll(".auth-form").forEach(function (form) {
    form.querySelector('button[type="submit"]').disabled = false;

    form.addEventListener("submit", function (event) {
        event.preventDefault();

        var feedback = document.getElementById(form.id.replace("-form", "-feedback"));
        feedback.textContent = "Authentication is not connected yet. Your details were not sent or saved.";
        feedback.classList.add("is-visible");
    });
});
