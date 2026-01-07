const API_URL = "/api/auth/login";

document.addEventListener("DOMContentLoaded", () => {
    
    if (localStorage.getItem("accessToken")) {
        console.log("🚪 Cerrando sesión automáticamente al volver al login...");
        localStorage.clear();
        
    }
});

async function olvidocontrasña() {
    window.location.href = 'olvido-contraseña.html';   
}


document.getElementById("loginForm").addEventListener("submit", async (e) => {
    e.preventDefault();

    const usuario = document.getElementById("usuario").value;
    const password = document.getElementById("password").value;
    


    try {
        const res = await fetch(API_URL, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ usuario, password })
        });

        if (!res.ok) throw new Error("Login inválido");

        const data = await res.json();

        // Guardamos tokens y datos en localStorage
        localStorage.setItem("accessToken", data.accessToken);
        localStorage.setItem("refreshToken", data.refreshToken);
        localStorage.setItem("role", data.role);
        localStorage.setItem("expiresAt", data.expiresAt);

        // Debug en consola
        console.log("✅ Login exitoso");
        console.log("🔑 AccessToken:", data.accessToken);
        console.log("🔁 RefreshToken:", data.refreshToken);
        console.log("👤 Rol:", data.role);
        console.log("⏰ Expira en:", data.expiresAt);

        // Redirección según rol
        if (data.role === "ADMIN") {
            window.location.href = "/admin";
        } else {
            window.location.href = "/usuario";
        }

    } catch (err) {
        console.error("❌ Error en login:", err);
        document.getElementById("errorMsg").style.display = "block";
    }
});


// Evitar volver con las flechas
window.history.pushState(null, "", window.location.href);
window.onpopstate = function () {
    window.history.pushState(null, "", window.location.href);
};

