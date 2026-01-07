const API_URL = "http://localhost:8080/api/mantenimientos";
const API_ESTACIONES = "http://localhost:8080/api/estaciones";

// === Toast ===
function showToast(message, type = "success") {
  const toastEl = document.getElementById("toastMsg");
  const toastBody = document.getElementById("toastBody");
  toastEl.className = `toast align-items-center text-white border-0 bg-${
    type === "success" ? "success" : "danger"
  }`;
  toastBody.innerText = message;
  new bootstrap.Toast(toastEl).show();
}

// === Materiales seleccionados ===
function obtenerMateriales() {
  const checks = document.querySelectorAll(".form-check-input:checked");
  let materiales = Array.from(checks).map((chk) => chk.value);

  if (materiales.includes("Otro")) {
    const otro = document.getElementById("materialOtro").value.trim();
    if (otro) materiales.push(otro);
  }
  return materiales;
}

// === Cargar estaciones ===
async function cargarEstaciones() {
  const res = await fetch(API_ESTACIONES, {
    headers: { Authorization: "Bearer " + token },
  });
  const estaciones = await res.json();
  const lista = document.getElementById("estacion");
  lista.innerHTML = "";

  estaciones.forEach((est) => {
    // value = id (para guardar), visible = nombre
     lista.innerHTML += `<option value="${est.nombre}" data-id="${est.id}"></option>`;
  });
}

// === Cargar mantenimientos ===
async function cargarMantenimientos() {
  const res = await fetch(API_URL, {
    headers: { Authorization: "Bearer " + token },
  });
  const lista = await res.json();
  const tbody = document.querySelector("#tablaMantenimientos tbody");
  tbody.innerHTML = "";

  lista.forEach((item) => {
    const estado = item.realizado ? "✅ Realizado" : "❌ No Realizado";
    tbody.innerHTML += `
      <tr>
        <td>${item.tipoEquipo} - ${
      item.estacion ? item.estacion.nombre : "N/A"
    }</td>
        <td>${item.tipoMantenimiento}</td>
        <td>${item.fecha || "N/A"} ${item.hora || ""}</td>
        <td>${item.materiales || "N/A"}</td>
        <td>${item.solicitadoPor || "N/A"}</td>
        <td>
          <button class="btn btn-sm btn-info" onclick="verFicha(${
            item.id
          })">📄</button>
          <button class="btn btn-sm btn-warning" onclick='editarMantenimiento(${JSON.stringify(
            item
          )})'>✏️</button>
          <button class="btn btn-sm btn-danger" onclick="borrarMantenimiento(${
            item.id
          })">🗑️</button>
        </td>
      </tr>`;
  });
}

// === Inicialización ===
document.addEventListener("DOMContentLoaded", () => {
  cargarMantenimientos();
  cargarEstaciones();

  document
    .getElementById("matOtro")
    .addEventListener("change", (e) => {
      document
        .getElementById("materialOtro")
        .classList.toggle("d-none", !e.target.checked);
    });

  document.getElementById("btnAgregar").addEventListener("click", () => {
    document.getElementById("formMantenimiento").reset();
    document.getElementById("mantenimientoId").value = "";
    document.querySelector("#modalMantenimiento .modal-title").innerText =
      "➕ Nuevo Mantenimiento";
    new bootstrap.Modal(
      document.getElementById("modalMantenimiento")
    ).show();
  });

  document
    .getElementById("guardarMantenimiento")
    .addEventListener("click", async () => {
      const id = document.getElementById("mantenimientoId").value;

      const payload = {
        tipoEquipo: document.getElementById("tipoEquipo").value,
        tipoMantenimiento: document.getElementById("tipoMantenimiento").value,
        estacion: {
  id: parseInt(document.getElementById("estacion").value), // 🔧 convierte a número
},

        fecha: document.getElementById("fecha").value,
        hora: document.getElementById("hora").value,
        motivoIntervencion: document.getElementById("motivo").value,
        descripcionLabor: document.getElementById("descripcionLabor").value,
        materiales: obtenerMateriales().join(", "),
        solicitadoPor: document.getElementById("solicitadoPor").value,
        notasObservaciones:
          document.getElementById("notasObservaciones").value,
        realizado:
          document.getElementById("realizado").value === "REALIZADO"
            ? true
            : false,
      };

      const url = id ? `${API_URL}/${id}` : API_URL;
      const method = id ? "PUT" : "POST";

      const res = await fetch(url, {
        method,
        headers: {
          "Content-Type": "application/json",
          Authorization: "Bearer " + token,
        },
        body: JSON.stringify(payload),
      });

      if (res.ok) {
        showToast(
          id ? "Mantenimiento actualizado ✏️" : "Mantenimiento agregado ✅"
        );
        cargarMantenimientos();
        bootstrap.Modal.getInstance(
          document.getElementById("modalMantenimiento")
        ).hide();
      } else {
        showToast("Error guardando ❌", "error");
      }
    });

  document.getElementById("btnFiltrar").addEventListener("click", () => {
    const texto = [
      document.getElementById("filtroEquipo").value,
      document.getElementById("filtroTipo").value,
      document.getElementById("filtroSolicitado").value,
    ]
      .join(" ")
      .toLowerCase()
      .trim();

    document.querySelectorAll("#tablaMantenimientos tbody tr").forEach((fila) => {
      fila.style.display = fila.innerText.toLowerCase().includes(texto)
        ? ""
        : "none";
    });
  });

  document.getElementById("btnLimpiar").addEventListener("click", () => {
    document.getElementById("filtroEquipo").value = "";
    document.getElementById("filtroTipo").value = "";
    document.getElementById("filtroSolicitado").value = "";
    cargarMantenimientos();
  });
});

// === Editar mantenimiento ===
window.editarMantenimiento = (item) => {
  document.getElementById("mantenimientoId").value = item.id;
  document.getElementById("tipoEquipo").value = item.tipoEquipo;
  document.getElementById("tipoMantenimiento").value = item.tipoMantenimiento;
  document.getElementById("estacion").value = item.estacion
    ? item.estacion.id
    : "";
  document.getElementById("fecha").value = item.fecha || "";
  document.getElementById("hora").value = item.hora || "";
  document.getElementById("motivo").value = item.motivoIntervencion || "";
  document.getElementById("descripcionLabor").value =
    item.descripcionLabor || "";
  document.getElementById("solicitadoPor").value = item.solicitadoPor || "";
  document.getElementById("notasObservaciones").value =
    item.notasObservaciones || "";
  document.getElementById("realizado").value = item.realizado
    ? "REALIZADO"
    : "NO REALIZADO";

  const checks = document.querySelectorAll(".form-check-input");
  checks.forEach((chk) => {
    chk.checked = item.materiales?.includes(chk.value);
  });
  if (item.materiales?.includes("Otro")) {
    document.getElementById("matOtro").checked = true;
    document.getElementById("materialOtro").classList.remove("d-none");
  }

  document.querySelector("#modalMantenimiento .modal-title").innerText =
    "✏️ Editar Mantenimiento";
  new bootstrap.Modal(document.getElementById("modalMantenimiento")).show();
};

// === Ver ficha ===
window.verFicha = async (id) => {
  const res = await fetch(`${API_URL}/${id}`, {
    headers: { Authorization: "Bearer " + token },
  });
  const m = await res.json();

  const estadoBadge = m.realizado
    ? `<span class="badge bg-success">✅ Realizado</span>`
    : `<span class="badge bg-danger">❌ No Realizado</span>`;
  const imagenEstacion = m.estacionImagen
    ? `<img src="uploads/estaciones/${m.estacionImagen}" class="img-fluid rounded shadow" style="max-height:150px">`
    : "";

  document.getElementById("detalleMantenimiento").innerHTML = `
    <div class="card border-0 shadow-sm">
      <div class="card-header bg-primary text-white d-flex justify-content-between">
        <span><b>${m.tipoMantenimiento}</b> - ${m.tipoEquipo}</span>
        ${estadoBadge}
      </div>
      <div class="card-body">
        <div class="row">
          <div class="col-md-8">
            <h5 class="card-title">📍 Estación: ${
              m.estacion ? m.estacion.nombre : "N/A"
            }</h5>
            <p><b>Fecha:</b> ${m.fecha || "N/A"} ${m.hora || ""}</p>
            <p><b>Motivo:</b> ${m.motivoIntervencion || "N/A"}</p>
            <p><b>Descripción:</b> ${m.descripcionLabor || "N/A"}</p>
            <hr>
            <p><b>Materiales:</b> ${m.materiales || "N/A"}</p>
            <p><b>Solicitado por:</b> ${m.solicitadoPor || "N/A"}</p>
            <p><b>Notas:</b> ${m.notasObservaciones || "N/A"}</p>
          </div>
          <div class="col-md-4 text-center">
            ${imagenEstacion}
          </div>
        </div>
      </div>
      <div class="card-footer text-end">
        <button class="btn btn-outline-primary" onclick="descargarPDF(${
          m.id
        })">📄 Descargar PDF</button>
      </div>
    </div>
  `;

  new bootstrap.Modal(document.getElementById("modalFicha")).show();
};

// === Borrar mantenimiento ===
window.borrarMantenimiento = async (id) => {
  if (!confirm("¿Seguro de borrar este mantenimiento?")) return;
  const res = await fetch(`${API_URL}/${id}`, {
    method: "DELETE",
    headers: { Authorization: "Bearer " + token },
  });
  if (res.ok) {
    showToast("Mantenimiento eliminado 🗑️");
    cargarMantenimientos();
  } else {
    showToast("Error eliminando ❌", "error");
  }
};

// === Descargar PDF ===
window.descargarPDF = async (id) => {
  const res = await fetch(`${API_URL}/${id}/pdf`, {
    headers: { Authorization: "Bearer " + token },
  });
  if (!res.ok) {
    showToast("Error generando PDF ❌", "error");
    return;
  }
  const blob = await res.blob();
  const url = window.URL.createObjectURL(blob);
  const a = document.createElement("a");
  a.href = url;
  a.download = `mantenimiento_${id}.pdf`;
  document.body.appendChild(a);
  a.click();
  a.remove();
};
