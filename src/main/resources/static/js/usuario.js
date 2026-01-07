window.onload = () => {
    const token = localStorage.getItem("accessToken");
    const expiresAt = localStorage.getItem("expiresAt");
    const role = localStorage.getItem("role");

    // Evitar volver con las flechas
window.history.pushState(null, "", window.location.href);
window.onpopstate = function () {
    window.history.pushState(null, "", window.location.href);
};


    // Validar sesión
    if (!token || Date.now() > Number(expiresAt)) {
        console.warn("⛔ Token inválido o expirado");
        localStorage.clear();
        window.location.href = "login.html";
        return;
    }

    // Debug
    console.log("🔑 Token actual:", token);
    console.log("⏰ Expira en:", new Date(Number(expiresAt)));

    // Mostrar bienvenida con rol
    document.getElementById("welcome").innerText = `Bienvenido ${role}`;
};

async function logout() {
  const refreshToken = localStorage.getItem('refreshToken');
  const accessToken = localStorage.getItem('accessToken');

  try {
    // Si tienes accessToken puedes enviarlo en header para logout global:
    await fetch('http://localhost:8080/api/auth/logout', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        ...(accessToken ? { 'Authorization': 'Bearer ' + accessToken } : {})
      },
      body: JSON.stringify({ refreshToken })
    });
  } catch (err) {
    console.warn('Error logout (ignored):', err);
  } finally {
    localStorage.clear();
    window.location.href = 'login.html';
  }
}
