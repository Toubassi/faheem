/**
 * 
 */

const generateButton =
    document.getElementById("generateAiBtn");

if (generateButton) {

    generateButton.addEventListener("click", function () {

        const url = generateButton.dataset.url;

        const feedback =
            document.getElementById("aiAssessment");

        const status =
            document.getElementById("aiStatus");

        const csrfToken =
            document.getElementById("csrfToken").value;

        const csrfHeader =
            document.getElementById("csrfHeader").value;

        const headers = {};

        headers[csrfHeader] = csrfToken;

        generateButton.disabled = true;

        status.textContent =
            "Analyzing your assessment...";

        fetch(url, {

            method: "POST",
            headers: headers

        })

        .then(function (response) {

            if (response.redirected && new URL(response.url).pathname.endsWith("/login")) {
                location.assign(response.url);
                return null;
            }
            if (!response.ok || response.redirected) {

                throw new Error(
                    "Could not generate assessment");
            }

            return response.text();

        })

        .then(function (data) {

            if (data === null) return;
            feedback.textContent = data;

            status.textContent =
                "Feedback updated. It may use score-based "
                + "feedback if Gemini is unavailable.";

        })

        .catch(function () {

            status.textContent =
                "Unable to update feedback. Please try again.";

        })

        .finally(function () {

            generateButton.disabled = false;

        });

    });

}
