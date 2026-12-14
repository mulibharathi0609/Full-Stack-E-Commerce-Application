
async function loadProducts() {
    const token = localStorage.getItem("token");
    const container = document.getElementById("productsContainer");

    if (!token) {
        window.location.href = "login.html";
        return;
    }

    try {
        const response = await fetch(
            "http://localhost:8088/api/products",
            {
                method: "GET",
                headers: {
                    "Authorization": "Bearer " + token,
                    "Content-Type": "application/json"
                }
            }
        );

        if (response.status === 401 || response.status === 403) {
            container.innerText =
                "Session expired or access denied. Please login again.";
            return;
        }

        if (!response.ok) {
            container.innerText = "Failed to load products. Status: " + response.status;
            return;
        }

        const products = await response.json();
        container.innerHTML = "";

        if (products.length === 0) {
            container.innerText = "No products available.";
            return;
        }

        products.forEach(function(product) {
            const productDiv = document.createElement("div");

            productDiv.innerHTML = `
                <h2>${product.name}</h2>
                <p>${product.description}</p>
                <p>Price: ₹${product.price}</p>
                <p>Available Quantity: ${product.quantity}</p>
                <p>Category: ${product.category}</p>
                <button onclick="addToCart(${product.id})">
                    Add to Cart
                </button>
                <hr>
            `;

            container.appendChild(productDiv);
        });

    } catch (error) {
        console.error("Products error:", error);
        container.innerText = "Backend server connection failed.";
    }
}


async function addToCart(productId) {
    const token = localStorage.getItem("token");

    if (!token) {
        window.location.href = "login.html";
        return;
    }

    try {
        const response = await fetch(
            `http://localhost:8088/api/cart/add?productId=${productId}&quantity=1`,
            {
                method: "POST",
                headers: {
                    "Authorization": "Bearer " + token,
                    "Content-Type": "application/json"
                }
            }
        );

        if (response.ok) {
            alert("Product added to cart!");
        } else {
            const errorMessage = await response.text();
            console.error("Cart error:", response.status, errorMessage);
            alert("Failed to add product. Status: " + response.status);
        }

    } catch (error) {
        console.error("Cart error:", error);
        alert("Backend server connection failed.");
    }
}


function logout() {
    localStorage.removeItem("token");
    window.location.href = "login.html";
}

loadProducts();
