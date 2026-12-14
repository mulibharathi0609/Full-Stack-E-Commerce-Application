
async function addToCart(productId) {
    const token = localStorage.getItem("token");

    try {
        const response = await fetch(
            `http://localhost:8088/api/cart/1/add?productId=${productId}&quantity=1`,
            {
                method: "POST",
                headers: {
                    "Authorization": "Bearer " + token
                }
            }
        );

        if (response.ok) {
            alert("Product added to cart!");
        } else {
            const errorMessage = await response.text();
            console.error("Cart error:", errorMessage);
            alert("Failed to add product: " + errorMessage);
        }

    } catch (error) {
        console.error(error);
        alert("Backend server connection failed.");
    }
}
