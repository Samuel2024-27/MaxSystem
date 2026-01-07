    // =========================
    // 🔐 Manejo de sesión y tokens
    // =========================

    let token = localStorage.getItem("accessToken");
    let expiresAt = localStorage.getItem("expiresAt");
    const role = localStorage.getItem("role");

    // ✅ Convertir fecha si viene como string
    function parseExpiresAt(value) {
        if (!value) return 0;
        if (typeof value === "string" && isNaN(value)) {
            return new Date(value).getTime();
        }
        return Number(value);
    }
    expiresAt = parseExpiresAt(expiresAt);

    // ✅ Refrescar Access Token usando Refresh Token
    async function refreshAccessToken() {
        const refreshToken = localStorage.getItem("refreshToken");
        if (!refreshToken) {
            console.warn("⚠️ No hay refreshToken, cerrando sesión...");
            logout();
            return null;
        }

        try {
            const res = await fetch("http://localhost:8080/api/auth/refresh", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ refreshToken })
            });

            if (!res.ok) {
                console.error("❌ Error refrescando token");
                logout();
                return null;
            }

            const data = await res.json();

            // 👇 corregido
            let newExpiresAt = parseExpiresAt(data.expiresAt);

            console.log("🔁 Nuevo accessToken generado:", data.accessToken);
            console.log("⏰ Nuevo expira:", new Date(newExpiresAt).toLocaleString());

            // Guardar nuevo token y expiración
            localStorage.setItem("accessToken", data.accessToken);
            localStorage.setItem("expiresAt", newExpiresAt);

            // 🔑 Actualizar en memoria también
            token = data.accessToken;
            expiresAt = newExpiresAt;

            return data.accessToken;
        } catch (err) {
            console.error("⚠️ Error en refresh:", err);
            logout();
            return null;
        }
    }

    // ✅ Función centralizada de fetch con auto-refresh
    async function authFetch(url, options = {}) {
        if (Date.now() > Number(expiresAt)) {
            console.log("⏰ Token expirado → refrescando...");
            token = await refreshAccessToken();
            if (!token) return null;
        }

        const headers = {
            ...(options.headers || {}),
            "Authorization": "Bearer " + token
        };

        return fetch(url, { ...options, headers });
    }

    // ✅ Validar rol y sesión
    async function validarSesion(rolRequerido = "ADMIN") {
        if (!token || role !== rolRequerido) {
            mostrarNotificacion("Acceso denegado. Inicia sesión como " + rolRequerido, "error");
            logout();
            return;
        }

        if (Date.now() > Number(expiresAt)) {
            token = await refreshAccessToken();
            if (!token) return;
        }

        console.log("🔑 Token actual:", token);
        console.log("⏰ Expira en:", new Date(Number(expiresAt)).toLocaleString());
    }

    // ✅ Logout global
    async function logout() {
        const refreshToken = localStorage.getItem("refreshToken");
        const accessToken = localStorage.getItem("accessToken");

        try {
            await fetch("http://localhost:8080/api/auth/logout", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    ...(accessToken ? { "Authorization": "Bearer " + accessToken } : {})
                },
                body: JSON.stringify({ refreshToken })
            });
        } catch (err) {
            console.warn("Error logout (ignored):", err);
        } finally {
            localStorage.clear();
            window.location.href = "login.html";
        }
    }



    // Notificación bonita (reemplazo de alert)
    function mostrarNotificacion(msg, tipo = "info") {
        const cont = document.getElementById("notificaciones") || (() => {
            const div = document.createElement("div");
            div.id = "notificaciones";
            div.style.position = "fixed";
            div.style.top = "20px";
            div.style.right = "20px";
            div.style.zIndex = "9999";
            document.body.appendChild(div);
            return div;
        })();

        const card = document.createElement("div");
        card.textContent = msg;
        card.style.padding = "10px 15px";
        card.style.marginTop = "10px";
        card.style.borderRadius = "6px";
        card.style.color = "white";
        card.style.fontWeight = "bold";
        card.style.boxShadow = "0 2px 6px rgba(0,0,0,0.2)";
        card.style.background = tipo === "error" ? "#e74c3c" : "#2ecc71";

        cont.appendChild(card);

        setTimeout(() => card.remove(), 4000);
    }

    // Obtener info del usuario logueado
    async function cargarPerfil() {
        try {
            const adminCard = document.getElementById("adminCard");
            if (!adminCard) return; // ⛔ No hay card → NO romper
            const res = await authFetch("http://localhost:8080/api/auth/me");
            if (!res || !res.ok) {
                mostrarNotificacion("Token inválido o expirado. Vuelva a iniciar sesión.", "error");
                localStorage.clear();
                window.location.href = "login.html";
                return;
            }

            const me = await res.json();
            document.getElementById("adminCard").innerHTML = `
                <h3>👤 Perfil</h3>
                <p><b>Usuario:</b> ${me.username}</p>
                <p><b>Nombre:</b> ${me.nombre} ${me.apellido}</p>
                <p><b>Rol:</b> ${me.role}</p>
                <p><b>Token expira:</b> ${new Date(Number(expiresAt)).toLocaleString()}</p>
            `;
        } catch (err) {
            console.error(err);
        }
    }

    // Registrar un nuevo usuario
    async function registrarUsuario(form) {
        const usuario = document.getElementById("newUsuario").value;
        const password = document.getElementById("newPassword").value;
        const nombre = document.getElementById("newNombre").value;
        const apellido = document.getElementById("newApellido").value;

        const payload = { usuario, password, nombre, apellido };

        const resp = await authFetch("http://localhost:8080/api/admin/registrar", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });

        if (!resp || !resp.ok) {
            const txt = await resp.text();
            mostrarNotificacion("Error al crear usuario: " + txt, "error");
            return;
        }
        mostrarNotificacion("Usuario creado con éxito ✅", "ok");
        form.reset();
        cargarUsuarios();
    }

    // Cargar usuarios
    async function cargarUsuarios() {
        try {
            const tabla = document.querySelector("#tablaUsuarios tbody");
        if (!tabla) return; // ⛔ Si no existe, no ejecutar nada
            const res = await authFetch("http://localhost:8080/api/auth/usuarios");
            if (!res || !res.ok) throw new Error("Error al obtener usuarios");

            const lista = await res.json();
            const tbody = document.querySelector("#tablaUsuarios tbody");
            tbody.innerHTML = "";
            lista.forEach(u => {
                const row = `
                    <tr>
                        <td>${u.id}</td>
                        <td>${u.usuario}</td>
                        <td>${u.nombre}</td>
                        <td>${u.apellido}</td>
                        <td>${u.rol}</td>
                    </tr>
                `;
                tbody.innerHTML += row;
            });
        } catch (err) {
            console.error("❌ Error cargando usuarios:", err);
        }
    }

    // =========================
    // 🚀 Inicialización
    // =========================
    document.addEventListener("DOMContentLoaded", async () => {

        await validarSesion("ADMIN");

        // Ejecutar solo si existe adminCard
        if (document.getElementById("adminCard")) {
            await cargarPerfil();
        }

        // Ejecutar solo si existe tablaUsuarios
        if (document.querySelector("#tablaUsuarios tbody")) {
            await cargarUsuarios();
        }

        const form = document.getElementById("registerForm");
        if (form) {
            form.addEventListener("submit", async (e) => {
                e.preventDefault();
                registrarUsuario(form);
            });
        }
    });



