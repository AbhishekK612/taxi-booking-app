"use strict";

(function () {
    function appendFeedback(form) {
        var existing = form.querySelector(".booking-feedback");
        if (existing) return existing;
        var feedback = document.createElement("p");
        feedback.className = "booking-feedback";
        feedback.setAttribute("role", "status");
        feedback.setAttribute("aria-live", "polite");
        var buttonRow = form.lastElementChild;
        if (buttonRow) buttonRow.appendChild(feedback);
        else form.appendChild(feedback);
        return feedback;
    }

    function showFeedback(form, message, isError) {
        var feedback = appendFeedback(form);
        feedback.textContent = message;
        feedback.style.marginTop = "12px";
        feedback.style.color = isError ? "#a83232" : "#177245";
    }

    function combinePickupTime(dateValue, timeValue) {
        if (!dateValue || !timeValue) return null;
        var date = new Date(dateValue + " " + timeValue);
        if (Number.isNaN(date.getTime())) return null;
        return date.toISOString();
    }

    document.querySelectorAll("#taxi-booking-form").forEach(function (form) {
        form.addEventListener("submit", async function (event) {
            event.preventDefault();

            if (!window.TaxiBookingApi.isAuthenticated()) {
                showFeedback(form, "Please sign in before creating a booking.", true);
                return;
            }

            if (!form.reportValidity()) return;

            var button = form.querySelector('button[type="submit"]');
            setProcessing(button, form, true);

            var pickupLocation = form.elements["from"] ? form.elements["from"].value.trim() : "";
            var dropoffLocation = form.elements["to"] ? form.elements["to"].value.trim() : "";
            var dateValue = form.elements["date"] ? form.elements["date"].value.trim() : "";
            var timeValue = form.elements["time"] ? form.elements["time"].value.trim() : "";
            var pickupTime = combinePickupTime(dateValue, timeValue);

            if (!pickupLocation || !dropoffLocation || !pickupTime) {
                showFeedback(form, "Enter a pickup location, destination, date and time.", true);
                setProcessing(button, form, false);
                return;
            }

            var body = {
                pickupLocation: pickupLocation,
                dropoffLocation: dropoffLocation,
                pickupTime: pickupTime
            };

            try {
                var booking = await window.TaxiBookingApi.request("/api/bookings", {
                    method: "POST",
                    body: JSON.stringify(body)
                });

                var unsupported = form.querySelector('[name="cars"]') || form.querySelector('[name="passengers"]')
                    ? " Car, passenger and message preferences are not stored by the current booking API."
                    : "";
                showFeedback(form, "Booking confirmed. ID: " + booking.id + "; status: " + booking.status + "." + unsupported, false);
            } catch (error) {
                showFeedback(form, error.message, true);
            } finally {
                setProcessing(button, form, false);
            }
        });
    });

    function setProcessing(button, form, processing) {
        if (!button) return;
        button.disabled = processing;
        form.setAttribute("aria-busy", String(processing));
    }
})();
