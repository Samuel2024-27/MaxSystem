// 🔔 Toast simple
function showToast(message, type = "success") {
  const toastEl = document.getElementById("toastMsg");
  const toastBody = document.getElementById("toastBody");
  toastEl.className = `toast align-items-center text-white border-0 bg-${type === "success" ? "success" : "danger"}`;
  toastBody.innerText = message;
  new bootstrap.Toast(toastEl).show();
}

// 🔄 Cargar lista
async function cargarImpresoras() {
  try {
    const res = await fetch("http://localhost:8080/api/impresoras", { headers: { Authorization: "Bearer " + token } });
    if (!res.ok) {
      showToast("Error cargando impresoras", "error");
      return;
    }

    const lista = await res.json();
    const tbody = document.querySelector("#tablaImpresoras tbody");
    tbody.innerHTML = "";
    lista.forEach(i => {
      tbody.innerHTML += `
        <tr>
          <td>${i.nombre || "N/A"}</td>
          <td>${i.usuario || ""}</td>
          <td>${i.marca || ""}</td>
          <td>${i.placa || ""}</td>
          <td>${i.modelo || ""}</td>
          <td>${i.serial || ""}</td>
          <td>${i.refToner || ""}</td>
          <td>${i.direccionIp || ""}</td>
          <td>${i.estado || ""}</td>
          <td>${i.imagen ? `<img src="${i.imagen}" width="50" height="50" class="rounded"/>` : "—"}</td>
          <td>
            <button class="btn btn-sm btn-info" onclick="verHojaDeVida(${i.id})">📄</button>
            <button class="btn btn-sm btn-warning" onclick='editarImpresora(${JSON.stringify(i)})'>✏️</button>
            <button class="btn btn-sm btn-danger" onclick="borrarImpresora(${i.id})">🗑️</button>
          </td>
        </tr>`;
    });
  } catch (err) {
    console.error(err);
    showToast("Error inesperado", "error");
  }
}

// ✅ Inicio
document.addEventListener("DOMContentLoaded", () => {
  cargarImpresoras();
  const token = localStorage.getItem("accessToken");

  // abrir modal agregar
  document.getElementById("btnAgregar").addEventListener("click", () => {
    document.getElementById("formImpresora").reset();
    document.getElementById("impresoraId").value = "";
    document.querySelector("#modalImpresora .modal-title").innerText = "➕ Nueva Impresora";
    new bootstrap.Modal(document.getElementById("modalImpresora")).show();
  });

  // 🔍 búsqueda
  document.getElementById("btnBuscar").addEventListener("click", async () => {
    const nombre = document.getElementById("searchNombre").value.trim();
    const placa = document.getElementById("searchPlaca").value.trim();
    const serial = document.getElementById("searchSerial").value.trim();

    try {
      API_URL="http://localhost:8080/api/impresoras"
      let url = id ? `http://localhost:8080/api/impresoras/${id}` : "http://localhost:8080/api/impresoras";
      if (nombre) url = `${API_URL}/buscar/nombre?nombre=${encodeURIComponent(nombre)}`;
      else if (placa) url = `${API_URL}/buscar/placa?placa=${encodeURIComponent(placa)}`;
      else if (serial) url = `${API_URL}/buscar/serial?serial=${encodeURIComponent(serial)}`;

      const res = await fetch("http://localhost:8080/api/impresoras", { headers: { Authorization: "Bearer " + token } });
      if (!res.ok) return showToast("Error en búsqueda", "error");
      const lista = await res.json();

      const tbody = document.querySelector("#tablaImpresoras tbody");
      tbody.innerHTML = "";
      lista.forEach(i => {
        tbody.innerHTML += `
          <tr>
            <td>${i.nombre || "N/A"}</td>
            <td>${i.usuario || ""}</td>
            <td>${i.marca || ""}</td>
            <td>${i.placa || ""}</td>
            <td>${i.modelo || ""}</td>
            <td>${i.serial || ""}</td>
            <td>${i.refToner || ""}</td>
            <td>${i.direccionIp || ""}</td>
            <td>${i.estado || ""}</td>
            <td>${i.imagen ? `<img src="${i.imagen}" width="50" height="50" class="rounded"/>` : "—"}</td>
            <td>
              <button class="btn btn-sm btn-info" onclick="verHojaDeVida(${i.id})">📄</button>
              <button class="btn btn-sm btn-warning" onclick='editarImpresora(${JSON.stringify(i)})'>✏️</button>
              <button class="btn btn-sm btn-info" onclick="verHojaDeVida(${i.id})">📄</button>
              <button class="btn btn-sm btn-danger" onclick="borrarImpresora(${i.id})">🗑️</button>
            </td>
          </tr>`;
      });
    } catch (err) {
      console.error(err);
      showToast("Error búsqueda", "error");
    }
  });

  // limpiar búsqueda
  document.getElementById("btnLimpiar").addEventListener("click", () => {
    document.getElementById("searchNombre").value = "";
    document.getElementById("searchPlaca").value = "";
    document.getElementById("searchSerial").value = "";
    cargarImpresoras();
  });

  // 💾 Guardar (crear / actualizar)
  document.getElementById("guardarImpresora").addEventListener("click", async () => {
    const id = document.getElementById("impresoraId").value;
    let direccionIp = document.getElementById("direccionIp").value.trim();

    // autocompletar IP si no tiene prefijo
    if (direccionIp && !direccionIp.startsWith("192.168.")) {
      direccionIp = "192.168." + direccionIp;
    }

    const impresora = {
  nombre: document.getElementById("nombre").value,
  usuario: document.getElementById("usuario").value,
  marca: document.getElementById("marca").value,
  placa: document.getElementById("placa").value,
  modelo: document.getElementById("modelo").value,
  serial: document.getElementById("serial").value,
  refToner: document.getElementById("refToner").value,
  direccionIp: direccionIp,
  estado: document.getElementById("estado").value
};

const formData = new FormData();
formData.append("impresora", new Blob([JSON.stringify(impresora)], { type: "application/json" }));

const imagenFile = document.getElementById("imagenFile").files[0];
if (imagenFile) formData.append("imagen", imagenFile);


    const url = id ? `${"http://localhost:8080/api/impresoras"}/${id}` : "http://localhost:8080/api/impresoras";
    const method = id ? "PUT" : "POST";

    try {
      const res = await fetch(url, {
        method,
        headers: { Authorization: "Bearer " + token },
        body: formData
      });

      if (!res.ok) {
        const txt = await res.text();
        console.error("Error guardando impresora:", txt);
        showToast("Error guardando impresora", "error");
        return;
      }

      showToast(id ? "Impresora actualizada" : "Impresora creada");
      cargarImpresoras();
      bootstrap.Modal.getInstance(document.getElementById("modalImpresora")).hide();
    } catch (err) {
      console.error(err);
      showToast("Error guardando", "error");
    }
  });
});

// ✏️ Editar
window.editarImpresora = (i) => {
  document.getElementById("impresoraId").value = i.id;
  document.getElementById("nombre").value = i.nombre || "";
  document.getElementById("usuario").value = i.usuario || "";
  document.getElementById("marca").value = i.marca || "";
  document.getElementById("placa").value = i.placa || "";
  document.getElementById("modelo").value = i.modelo || "";
  document.getElementById("serial").value = i.serial || "";
  document.getElementById("refToner").value = i.refToner || "";
  document.getElementById("direccionIp").value = i.direccionIp || "";
  document.getElementById("estado").value = i.estado || "";

  // limpiar input de imagen para evitar que se quede seleccionado
  document.getElementById("imagenFile").value = "";

  // cambiar título del modal
  document.querySelector("#modalImpresora .modal-title").innerText = "✏️ Editar Impresora";

  // abrir modal
  new bootstrap.Modal(document.getElementById("modalImpresora")).show();
};


// 🗑️ Eliminar
async function borrarImpresora(id) {
  if (!confirm("¿Seguro de eliminar esta impresora?")) return;
  try {
    API_URL="http://localhost:8080/api/impresoras"
    const res = await fetch(`${API_URL}/${id}`, {
      method: "DELETE",
      headers: { Authorization: "Bearer " + token }
    });
    if (!res.ok) return showToast("Error eliminando", "error");
    showToast("Impresora eliminada");
    cargarImpresoras();
  } catch (err) {
    console.error(err);
    showToast("Error eliminando", "error");
  }
}
API_URL="http://localhost:8080/api/impresoras"
window.verHojaDeVida = (id) => {
  window.open(`${API_URL}/${id}/pdf`, "_blank");
};

// 📄 Ver PDF (modal vista previa)
async function verHojaDeVida(id) {
  try {
    API_URL="http://localhost:8080/api/impresoras"
    const res = await fetch(`${API_URL}/${id}/pdf`, { headers: { Authorization: "Bearer " + token } });
    if (!res.ok) throw new Error("Error generando PDF");
    const blob = await res.blob();
    const pdfUrl = URL.createObjectURL(blob);

    const iframe = document.getElementById("pdfViewer");
    const modal = new bootstrap.Modal(document.getElementById("modalPDF"));
    document.getElementById("btnDescargarPDF").href = pdfUrl;
    iframe.src = pdfUrl;
    modal.show();

  } catch (err) {
    console.error(err);
    showToast("Error al mostrar PDF", "error");
  }
}
