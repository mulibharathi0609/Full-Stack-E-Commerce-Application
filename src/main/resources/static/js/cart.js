
async function loadCart() {
    const token = localStorage.getItem("token");
    const container = document.getElementById("cartContainer");
    const totalElement = document.getElementById("total");

    if (!token) {
        window.location.href = "login.html";
        return;
    }

    try {
        const response = await fetch(
            "http://localhost:8088/api/cart/items",
            {
                method: "GET",
                headers: {
                    "Authorization": "Bearer " + token
                }
            }
        );

        if (!response.ok) {
            container.innerText =
                "Failed to load cart. Status: " + response.status;
            return;
        }

        const items = await response.json();
        container.innerHTML = "";
        let total = 0;

        if (items.length === 0) {
            container.innerText = "Your cart is empty.";
            totalElement.innerText = "₹0";
            return;
        }

        items.forEach(item => {
            const price = item.product ? item.product.price : 0;
            const subtotal = price * item.quantity;
            total += subtotal;

            const div = document.createElement("div");
            div.innerHTML = `
                <p>Product ID: ${item.productId}</p>
                <p>Quantity: ${item.quantity}</p>
                <p>Subtotal: ₹${subtotal}</p>
                <hr>
            `;
            container.appendChild(div);
        });

        totalElement.innerText = "₹" + total;

    } catch (error) {
        console.error("Cart error:", error);
        container.innerText = "Backend connection failed.";
    }
}

loadCart();
