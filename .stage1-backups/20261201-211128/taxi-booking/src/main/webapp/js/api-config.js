"use strict";

(function () {
    var JWT_KEY = "taxi_booking.jwt";
    var USER_KEY = "taxi_booking.user";

    window.TaxiBookingConfig = {
        apiBaseUrl: "http://127.0.0.1:8081"
    };

    window.TaxiBookingApi = {
        getToken: function () { return window.sessionStorage.getItem(JWT_KEY); },
        getUser: function () {
            var value = window.sessionStorage.getItem(USER_KEY);
            if (!value) return null;
            try { return JSON.parse(value); } catch (error) { return null; }
        },
        setSession: function (authResponse) {
            if (!authResponse || !authResponse.token) return;
            window.sessionStorage.setItem(JWT_KEY, authResponse.token);
            window.sessionStorage.setItem(USER_KEY, JSON.stringify(authResponse.user));
        },
        clearSession: function () {
            window.sessionStorage.removeItem(JWT_KEY);
            window.sessionStorage.removeItem(USER_KEY);
        },
        isAuthenticated: function () { return !!this.getToken(); },
        request: async function (path, options) {
            var settings = Object.assign({
                headers: { "Accept": "application/json", "Content-Type": "application/json" }
            }, options || {});

            var token = this.getToken();
            if (token) settings.headers["Authorization"] = "Bearer " + token;

            var response;
            try {
                response = await window.fetch(window.TaxiBookingConfig.apiBaseUrl + path, settings);
            } catch (error) {
                throw { status: 0, message: "The backend is unavailable. Please try again." };
            }

            var payload = null;
            var contentType = response.headers.get("content-type") || "";
            if (contentType.indexOf("application/json") !== -1) {
                payload = await response.json().catch(function () { return null; });
            }

            if (!response.ok) {
                var message = "The request could not be completed.";
                if (payload && Array.isArray(payload.message)) {
                    message = payload.message.join(" ");
                } else if (payload && payload.message) {
                    message = payload.message;
                } else if (response.status === 400) message = "Please check the information entered.";
                else if (response.status === 401) message = "Sign in is required or your credentials are invalid.";
                else if (response.status === 403) message = "You do not have permission to perform this action.";
                else if (response.status === 404) message = "The requested information was not found.";
                else if (response.status === 409) message = "An account or resource with these details already exists.";
                else if (response.status >= 500) message = "The service is temporarily unavailable. Please try again.";

                throw { status: response.status, message: message };
            }

            return payload;
        }
    };
})();
