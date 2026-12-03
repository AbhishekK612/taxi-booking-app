"use strict";

(function () {
    function showFeedback(feedback, message, isError) {
        feedback.textContent = message;
        feedback.classList.toggle("is-error", !!isError);
        feedback.classList.add("is-visible");
    }

    function setProcessing(form, button, processing) {
        button.disabled = processing;
        form.setAttribute("aria-busy", String(processing));
    }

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

        registrationForm.addEventListener("submit", async function (event) {
            event.preventDefault();
            if (!registrationForm.reportValidity()) return;

            var button = registrationForm.querySelector('button[type="submit"]');
            var feedback = document.getElementById("register-feedback");
            setProcessing(registrationForm, button, true);

            var body = {
                name: document.getElementById("register-name").value.trim(),
                email: document.getElementById("register-email").value.trim().toLowerCase(),
                phone: document.getElementById("register-phone").value.trim() || null,
                password: passwordInput.value
            };

            try {
                var response = await window.TaxiBookingApi.request("/api/auth/register", {
                    method: "POST",
                    body: JSON.stringify(body)
                });
                window.TaxiBookingApi.setSession(response);
                showFeedback(feedback, "Account created successfully. You are signed in.", false);
            } catch (error) {
                showFeedback(feedback, error.message, true);
            } finally {
                setProcessing(registrationForm, button, false);
            }
        });
    }

    var loginForm = document.getElementById("login-form");
    if (loginForm) {
        loginForm.addEventListener("submit", async function (event) {
            event.preventDefault();
            if (!loginForm.reportValidity()) return;

            var button = loginForm.querySelector('button[type="submit"]');
            var feedback = document.getElementById("login-feedback");
            setProcessing(loginForm, button, true);

            var body = {
                email: document.getElementById("login-email").value.trim().toLowerCase(),
                password: document.getElementById("login-password").value
            };

            try {
                var response = await window.TaxiBookingApi.request("/api/auth/login", {
                    method: "POST",
                    body: JSON.stringify(body)
                });
                window.TaxiBookingApi.setSession(response);
                showFeedback(feedback, "Signed in successfully.", false);
            } catch (error) {
                showFeedback(feedback, error.message, true);
            } finally {
                setProcessing(loginForm, button, false);
            }
        });
    }

    document.querySelectorAll(".auth-form").forEach(function (form) {
        form.querySelector('button[type="submit"]').disabled = false;
    });

    document.querySelectorAll('a[href="login.html"]').forEach(function (link) {
        if (window.TaxiBookingApi.isAuthenticated()) {
            link.textContent = "Sign out";
            link.href = "#";
            link.setAttribute("data-login-link", "true");
        }
    });

    document.querySelectorAll('[data-login-link]').forEach(function (link) {
        link.addEventListener("click", function (event) {
            event.preventDefault();
            window.TaxiBookingApi.clearSession();
            window.location.href = "login.html";
        });
    });
})();
