
document.getElementById("loginForm").addEventListener("submit", async function(event) {

    event.preventDefault();

    const username = document.getElementById("username").value;
    const password = document.getElementById("password").value;
    const message = document.getElementById("message");

    message.innerText = "Logging in...";

    try {

        const response = await fetch("http://localhost:8088/api/users/login", {

            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify({
                email: username,
                password: password
            })

        });

        if (response.ok) {

            const token = await response.text();

            localStorage.setItem("token", token);

            message.innerText = "Login successful!";

            window.location.href = "products.html";

        } else {

            const errorText = await response.text();

            message.innerText = "Login failed: " + errorText;

        }

    } catch (error) {

        console.error("Login Error:", error);

        message.innerText = "Backend server connection failed.";

    }

});
