// estaciones.js (reemplaza por este)

function showToast(message, type = "success") {
  const toastEl = document.getElementById("toastMsg");
  const toastBody = document.getElementById("toastBody");

  toastEl.className = `toast align-items-center text-white border-0 bg-${
    type === "success" ? "success" : "danger"
  }`;
  toastBody.innerText = message;

  new bootstrap.Toast(toastEl).show();
}

document.addEventListener("DOMContentLoaded", () => {
  const token = localStorage.getItem("accessToken");

  const buildImageUrl = (path) => {
  if (!path) return null;
  if (path.startsWith("http://") || path.startsWith("https://")) return path;
  return `http://localhost:8080/${path}`;
};

  const tablaBody = document.querySelector("#tablaEstaciones tbody");
  const modalEstacionEl = document.getElementById("modalEstacion");
  const modalHojaVidaEl = document.getElementById("modalHojaVida");
  const previewImagen = document.getElementById("previewImagen");
  const inputImagen = document.getElementById("imagen");
  const detalleEstacionEl = document.getElementById("detalleEstacion");
  const imagenEstacionPrincipal = document.getElementById("imagenEstacionPrincipal");
  const estadoEstacionEl = document.getElementById("estadoEstacion");

  // Si la imagen falla al cargar (404), la ocultamos
  imagenEstacionPrincipal.onerror = () => {
    imagenEstacionPrincipal.style.display = "none";
    console.warn("Imagen estación no encontrada o no accesible.");
  };

  // Preview al seleccionar archivo
  inputImagen.addEventListener("change", (e) => {
    const file = e.target.files[0];
    if (file) {
      const reader = new FileReader();
      reader.onload = function (ev) {
        previewImagen.src = ev.target.result;
        previewImagen.style.display = "block";
      };
      reader.readAsDataURL(file);
    } else {
      previewImagen.src = "";
      previewImagen.style.display = "none";
    }
  });

  // Limpiar modal al abrir Agregar
  document.getElementById("btnAgregar").addEventListener("click", () => {
    document.getElementById("formEstacion").reset();
    document.getElementById("estacionId").value = "";
    document.querySelector("#modalEstacion .modal-title").innerText = "➕ Agregar Estación";
    previewImagen.src = "";
    previewImagen.style.display = "none";
    inputImagen.value = "";
    new bootstrap.Modal(modalEstacionEl).show();
  });

  // Limpiar al cerrarse modal
  modalEstacionEl.addEventListener("hidden.bs.modal", () => {
    document.getElementById("formEstacion").reset();
    document.getElementById("estacionId").value = "";
    previewImagen.src = "";
    previewImagen.style.display = "none";
    inputImagen.value = "";
  });

  // Muestra detalle (imagen + estado) arriba de la tabla
  function mostrarDetalleEstacion(est) {
    if (!est) {
      detalleEstacionEl.style.display = "none";
      return;
    }

    if (est.imagePath) {
      imagenEstacionPrincipal.src = buildImageUrl(est.imagePath);
      imagenEstacionPrincipal.style.display = "block";
    } else {
      imagenEstacionPrincipal.src = "";
      imagenEstacionPrincipal.style.display = "none";
    }

    const estadoVal = (est.estado || "").toString().toUpperCase();
    if (estadoVal === "HABILITADA") {
      estadoEstacionEl.innerHTML = '<span class="badge bg-success">🟢 Activo</span>';
    } else {
      estadoEstacionEl.innerHTML = '<span class="badge bg-danger">🔴 Inactivo</span>';
    } 

    detalleEstacionEl.style.display = "block";
  }

  // Cargar estaciones
  async function cargarEstaciones() {
    try {
      const res = await fetch("http://localhost:8080/api/estaciones", {
        headers: { Authorization: "Bearer " + token }
      });
      if (!res.ok) throw new Error(`HTTP ${res.status}`);
      const lista = await res.json();
      tablaBody.innerHTML = "";

      lista.forEach(item => {
        const tr = document.createElement("tr");
        tr.innerHTML = `
          <td>${item.nombre || "N/A"}</td>
          <td>${item.area || "N/A"}</td>
          <td>${item.usuario || "N/A"}</td>
          <td>${item.subLabor || "N/A"}</td>
          <td>${item.programa || "N/A"}</td>
          <td>${item.variable || "N/A"}</td>
          <td>${item.tipo || "N/A"}</td>
          <td>${item.prioridad || "N/A"}</td>
          <td>${item.ubicacion || "N/A"}</td>
          <td>
            <button class="btn btn-sm btn-warning" onclick="editarEstacion(${item.id})">✏️</button>
            <button class="btn btn-sm btn-danger" onclick="borrarEstacion(${item.id})">🗑️</button>
            <button class="btn btn-sm btn-info" onclick="verHojaVida(${item.id})">📋</button>
            <button class="btn btn-sm btn-dark" onclick="abrirEtiqueta(${item.id})">🖨️</button>

          </td>
        `;

        // click en la fila muestra detalle (excepto cuando clickeas un botón)
        tr.addEventListener("click", (e) => {
          if (e.target.closest("button")) return;
          mostrarDetalleEstacion(item);
        });

        tablaBody.appendChild(tr);
      });
    } catch (err) {
      console.error(err);
      showToast("Error cargando estaciones", "error");
    }
  }

  cargarEstaciones();

  // Guardar estación (POST / PUT) con imagen
  document.getElementById("guardarEstacion").addEventListener("click", async () => {
    const id = document.getElementById("estacionId").value;
    const estacion = {
      nombre: document.getElementById("nombreEstacion").value,
      area: document.getElementById("area").value,
      usuario: document.getElementById("usuario").value,
      subLabor: document.getElementById("subLabor").value,
      programa: document.getElementById("programa").value,
      variable: document.getElementById("variable").value,
      tipo: document.getElementById("tipo").value,
      prioridad: document.getElementById("prioridad").value,
      ubicacion: document.getElementById("ubicacion").value
    };

    const formData = new FormData();
    formData.append("estacion", new Blob([JSON.stringify(estacion)], { type: "application/json" }));

    const file = inputImagen.files[0];
    if (file) formData.append("imagen", file);

    const url = id ? `http://localhost:8080/api/estaciones/${id}` : "http://localhost:8080/api/estaciones";
    const method = id ? "PUT" : "POST";

    try {
      const res = await fetch(url, {
        method,
        headers: { Authorization: "Bearer " + token },
        body: formData
      });
      if (!res.ok) {
        const txt = await res.text();
        throw new Error(txt || `HTTP ${res.status}`);
      }
      showToast(id ? "Estación actualizada ✏️" : "Estación agregada ✅");
      const modal = bootstrap.Modal.getInstance(modalEstacionEl);
      if (modal) modal.hide();
      inputImagen.value = "";
      previewImagen.src = "";
      previewImagen.style.display = "none";
      await cargarEstaciones();
    } catch (err) {
      console.error(err);
      showToast("Error guardando estación ❌: " + (err.message || ""), "error");
    }
  });

  // funciones globales
  window.editarEstacion = async (id) => {
    try {
      const res = await fetch(`http://localhost:8080/api/estaciones/${id}`, {
        headers: { Authorization: "Bearer " + token }
      });
      if (!res.ok) throw new Error(`HTTP ${res.status}`);
      const est = await res.json();

      document.getElementById("estacionId").value = est.id;
      document.getElementById("nombreEstacion").value = est.nombre || "";
      document.getElementById("area").value = est.area || "";
      document.getElementById("usuario").value = est.usuario || "";
      document.getElementById("subLabor").value = est.subLabor || "";
      document.getElementById("programa").value = est.programa || "";
      document.getElementById("variable").value = est.variable || "";
      document.getElementById("tipo").value = est.tipo || "";
      document.getElementById("prioridad").value = est.prioridad || "";
      document.getElementById("ubicacion").value = est.ubicacion || "";

      if (est.imagePath) {
        previewImagen.src = buildImageUrl(est.imagePath);
        previewImagen.style.display = "block";
      } else {
        previewImagen.src = "";
        previewImagen.style.display = "none";
      }
      inputImagen.value = "";

      document.querySelector("#modalEstacion .modal-title").innerText = "✏️ Editar Estación";
      new bootstrap.Modal(modalEstacionEl).show();
    } catch (err) {
      console.error(err);
      showToast("Error cargando estación", "error");
    }
  };

  window.borrarEstacion = async (id) => {
    if (!confirm("¿Seguro de borrar esta estación?")) return;
    try {
      const res = await fetch(`http://localhost:8080/api/estaciones/${id}`, {
        method: "DELETE",
        headers: { Authorization: "Bearer " + token }
      });
      if (!res.ok) throw new Error(`HTTP ${res.status}`);
      showToast("Estación eliminada 🗑️");
      detalleEstacionEl.style.display = "none";
      await cargarEstaciones();
    } catch (err) {
      console.error(err);
      showToast("Error borrando estación", "error");
    }
  };

  window.verHojaVida = async (id) => {
    try {
      const res = await fetch(`http://localhost:8080/api/estaciones/${id}/hoja-vida`, {
        headers: { Authorization: "Bearer " + token }
      });
      if (!res.ok) throw new Error(`HTTP ${res.status}`);
      const data = await res.json();
      const est = data.estacion;
      const dispositivos = data.dispositivos || [];

      // actualizar detalle superior también
      mostrarDetalleEstacion(est);

      // Modal: imagen + estado + datos
      let imagenHtml = "";
      if (est.imagePath) {
        imagenHtml = `
          <div class="text-center mb-3">
            <img src="${buildImageUrl(est.imagePath)}"
                 alt="Imagen estación"
                 class="img-fluid rounded shadow"
                 style="max-height:250px;">
            <div class="mt-2">
              ${ ((est.estado||"").toString().toUpperCase() === "HABILITADA")
                  ? '<span class="badge bg-success">🟢 Activo</span>'
                  : '<span class="badge bg-danger">🔴 Inactivo</span>'}
            </div>
          </div>
        `;
      } else {
        imagenHtml = `
          <div class="text-center mb-3">
            <div class="mb-2"></div>
            <div class="mt-2">
              ${ ((est.estado||"").toString().toUpperCase() === "HABILITADA")
                  ? '<span class="badge bg-success">🟢 Activo</span>'
                  : '<span class="badge bg-danger">🔴 Inactivo</span>'}
            </div>
          </div>
        `;
      }

      document.getElementById("infoEstacion").innerHTML = `
        ${imagenHtml}
        <p><b>Estación:</b> ${est.nombre || ""}</p>
        <p><b>Usuario:</b> ${est.usuario || ""}</p>
        <p><b>Área:</b> ${est.area || ""}</p>
        <p><b>Ubicación:</b> ${est.ubicacion || ""}</p>
        
      `;

      const tbody = document.getElementById("tablaDispositivos");
      tbody.innerHTML = "";
      dispositivos.forEach(d => {
        tbody.innerHTML += `
          <tr>
            <td>${d.placa || ""}</td>
            <td>${d.nombreActivo || ""}</td>
            <td>${d.marca || ""}</td>
            <td>${d.fechaAsignacion || ""}</td>
          </tr>`;
      });

      new bootstrap.Modal(modalHojaVidaEl).show();
    } catch (err) {
      console.error(err);
      showToast("Error cargando hoja de vida", "error");
    }
  };

  // filtros (mantengo tu lógica)
  document.getElementById("btnFiltrar").addEventListener("click", () => {
    const texto = [
      document.getElementById("filtroEstacion").value,
      document.getElementById("filtroUsuario").value,
      document.getElementById("filtroArea").value,
      document.getElementById("filtroUbicacion").value
    ].join(" ").toLowerCase().trim();

    document.querySelectorAll("#tablaEstaciones tbody tr").forEach(fila => {
      fila.style.display = fila.innerText.toLowerCase().includes(texto) ? "" : "none";
    });
  });

  document.getElementById("btnLimpiar").addEventListener("click", () => {
    document.getElementById("filtroEstacion").value = "";
    document.getElementById("filtroUsuario").value = "";
    document.getElementById("filtroArea").value = "";
    document.getElementById("filtroUbicacion").value = "";
    cargarEstaciones();
  });

    

});

// ---------- BLOQUE ETIQUETAS (Pegar aquí, fuera del DOMContentLoaded) ----------

window.abrirEtiqueta = async function(id) {
  try {
    const token = localStorage.getItem("accessToken");
    const res = await fetch(`http://localhost:8080/api/estaciones/${id}`, {
      headers: { Authorization: "Bearer " + token }
    });
    if (!res.ok) throw new Error("Error al obtener estación");
    const data = await res.json();

    // Mapear campos del DTO que devuelve tu backend
    document.getElementById("etiquetaId").value = data.id || "";
    document.getElementById("etiquetaEstacion").value = data.nombre || "";
    document.getElementById("etiquetaUsuario").value = data.usuario || "";
    document.getElementById("etiquetaSubLabor").value = data.subLabor || "";
    document.getElementById("etiquetaPrograma").value = data.programa || "";
    document.getElementById("etiquetaVariable").value = data.variable || "";

    new bootstrap.Modal(document.getElementById("modalEtiqueta")).show();
  } catch (err) {
    console.error("abrirEtiqueta:", err);
    showToast("Error cargando datos de etiqueta", "error");
  }
};

window.guardarEtiqueta = async function() {
  try {
    const token = localStorage.getItem("accessToken");
    const id = document.getElementById("etiquetaId").value;
    if (!id) { showToast("ID inválido", "error"); return; }

    // Traemos la estación actual para mantener todos los campos que el backend espera
    const getRes = await fetch(`http://localhost:8080/api/estaciones/${id}`, {
      headers: { Authorization: "Bearer " + token }
    });
    if (!getRes.ok) throw new Error("No se pudo obtener estación previa");
    const est = await getRes.json();

    // Construimos payload basado en lo que el backend espera (mantenemos campos existentes)
    const payload = {
      id: est.id,
      nombre: document.getElementById("etiquetaEstacion").value || est.nombre,
      usuario: document.getElementById("etiquetaUsuario").value || est.usuario,
      subLabor: document.getElementById("etiquetaSubLabor").value || est.subLabor,
      programa: document.getElementById("etiquetaPrograma").value || est.programa,
      variable: document.getElementById("etiquetaVariable").value || est.variable,
      // mantenemos otros campos tal cual para evitar pérdida
      area: est.area,
      tipo: est.tipo,
      prioridad: est.prioridad,
      ubicacion: est.ubicacion,
      estado: est.estado,
      imagePath: est.imagePath
    };

    const putRes = await fetch(`http://localhost:8080/api/estaciones/${id}`, {
      method: "PUT",
      headers: {
        "Content-Type": "application/json",
        Authorization: "Bearer " + token
      },
      body: JSON.stringify(payload)
    });

    if (!putRes.ok) {
      const txt = await putRes.text();
      throw new Error(txt || "Error guardando");
    }

    showToast("Etiqueta guardada ✅");
    // cerramos modal
    const modal = bootstrap.Modal.getInstance(document.getElementById("modalEtiqueta"));
    if (modal) modal.hide();
    // opcional: recargar lista (si tu función cargarEstaciones está global)
    if (typeof cargarEstaciones === "function") cargarEstaciones();
  } catch (err) {
    console.error("guardarEtiqueta:", err);
    showToast("Error guardando etiqueta", "error");
  }
};

window.imprimirEtiqueta = function() {
  const usuario = document.getElementById("etiquetaUsuario").value || "";
  const subLabor = document.getElementById("etiquetaSubLabor").value || "";
  const programa = document.getElementById("etiquetaPrograma").value || "";
  const variable = document.getElementById("etiquetaVariable").value || "";

  const contenido = `
    <div style="font-family: Arial; width:180px; padding:5px;">
      <table style="width:100%; border:1px solid #000; height:80px; border-collapse:collapse; font-size:12px;">
        <tr><td style="font-weight:bold;">Usuario:</td><td>${usuario}</td></tr>
        <tr><td style="font-weight:bold;">Sub-labor:</td><td>${subLabor}</td></tr>
        <tr><td style="font-weight:bold;">Programa:</td><td>${programa}</td></tr>
        <tr><td style="font-weight:bold;">Variable:</td><td>${variable}</td></tr>
      </table>
    </div>
  `;

  // Crear iframe oculto
  const iframe = document.createElement("iframe");
  iframe.style.position = "absolute";
  iframe.style.left = "-9999px";
  document.body.appendChild(iframe);

  // Escribir el contenido en el iframe
  iframe.contentWindow.document.open();
  iframe.contentWindow.document.write(`
    <html>
      
      <body onload="window.print(); setTimeout(()=>window.close(),200);">
        ${contenido}
      </body>
    </html>
  `);
  iframe.contentWindow.document.close();
};

// ---------- FIN BLOQUE ETIQUETAS ----------
