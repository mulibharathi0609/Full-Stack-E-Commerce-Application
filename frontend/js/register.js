
document.getElementById("registerForm").addEventListener("submit", async function(event) {

    event.preventDefault();

    const name = document.getElementById("name").value;
    const email = document.getElementById("email").value;
    const password = document.getElementById("password").value;
    const message = document.getElementById("message");

    message.innerText = "Registering...";

    try {

        const response = await fetch("http://localhost:8088/api/users/register", {

            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify({
                name: name,
                email: email,
                password: password
            })

        });

        if (response.ok) {

            message.innerText = "Registration successful!";

            setTimeout(function() {
                window.location.href = "login.html";
            }, 1000);

        } else {

            const errorText = await response.text();

            message.innerText = "Registration failed: " + errorText;

        }

    } catch (error) {

        console.error("Registration Error:", error);

        message.innerText = "Backend server connection failed.";

    }

});
