function showToast(message, type = "success") {
  const toastEl = document.getElementById("toastMsg");
  const toastBody = document.getElementById("toastBody");

  toastEl.className = `toast align-items-center text-white border-0 bg-${
    type === "success" ? "success" : "danger"
  }`;
  toastBody.innerText = message;

  new bootstrap.Toast(toastEl).show();
}

async function cargarInventario() {
    const res = await fetch("http://localhost:8080/api/inventario", {
      headers: { Authorization: "Bearer " + token }
    });
    const lista = await res.json();
    const tbody = document.querySelector("#tablaInventario tbody");
    tbody.innerHTML = "";

    lista.forEach(item => {
      tbody.innerHTML += `
        <tr>
          <td>${item.placa}</td>
          <td>${item.nombreActivo}</td>
          <td>${item.marca}</td>
          <td>${item.modelo}</td>
          <td>${item.serial}</td>
          <td>${item.fecha}</td>
          <td>${item.mac || "N/A"}</td>
          <td>${item.asignadoA || "N/A"}</td>
          <td>${item.estado || "En Stock"}</td>
          <td>${item.fechaAsignacion || "N/A"}</td>
          <td>
            <button class="btn btn-sm btn-warning" 
 onclick='editarInventario(${JSON.stringify(item)})'>✏️</button>

            <button class="btn btn-sm btn-danger" onclick="borrarInventario(${item.id})">🗑️</button>
            <button class="btn btn-sm btn-info" onclick="asignarInventario(${item.id})">👤</button>
             <button class="btn btn-sm btn-secondary" onclick="cambiarEstado(${item.id})">🔄</button> <!-- 👈 Nuevo -->
          </td>
        </tr>`;
    });
  }

document.addEventListener("DOMContentLoaded", async () => {
  let token = localStorage.getItem("accessToken");

  

  cargarInventario();

  
  document.getElementById("btnAgregar").addEventListener("click", () => {
    document.getElementById("formInventario").reset();
    document.getElementById("inventarioId").value = "";
    document.getElementById("fecha").value = new Date().toISOString().split("T")[0];
    document.querySelector("#modalInventario .modal-title").innerText = "➕ Agregar Inventario";
    new bootstrap.Modal(document.getElementById("modalInventario")).show();
  });


  document.getElementById("guardarInventario").addEventListener("click", async () => {

    const id = document.getElementById("inventarioId").value;
    const payload = {
      nombreActivo: document.getElementById("nombreActivo").value,
      marca: document.getElementById("marca").value,
      modelo: document.getElementById("modelo").value,
      serial: document.getElementById("serial").value,
      mac: document.getElementById("mac").value,
      fecha: document.getElementById("fecha").value
    };

    const url = id ? `http://localhost:8080/api/inventario/${id}` : "http://localhost:8080/api/inventario";
    const method = id ? "PUT" : "POST";

    const res = await fetch(url, {
      method,
      headers: { "Content-Type": "application/json", Authorization: "Bearer " + token },
      body: JSON.stringify(payload)
    });

    if (res.ok) {
      showToast(id ? "Inventario actualizado ✏️" : "Inventario agregado ✅");
      cargarInventario();
      bootstrap.Modal.getInstance(document.getElementById("modalInventario")).hide();
    } else {
      showToast("Error guardando inventario ❌", "error");
    }
  });


window.editarInventario = (item) => {
  document.getElementById("inventarioId").value = item.id;
  document.getElementById("nombreActivo").value = item.nombreActivo;
  document.getElementById("marca").value = item.marca;
  document.getElementById("modelo").value = item.modelo;
  document.getElementById("serial").value = item.serial;
  document.getElementById("mac").value = item.mac;

  // 👇 guardar en los hidden lo que no se edita en este modal
  document.getElementById("asignadoAHidden").value = item.asignadoA || "";
  document.getElementById("estadoHidden").value = item.estado || "";
  document.getElementById("fechaAsignacionHidden").value = item.fechaAsignacion || "";

  document.getElementById("fecha").value = new Date().toISOString().split("T")[0];
  document.querySelector("#modalInventario .modal-title").innerText = "✏️ Editar Inventario";

  new bootstrap.Modal(document.getElementById("modalInventario")).show();
};


 
  window.borrarInventario = async (id) => {
    if (!confirm("¿Seguro de borrar este activo?")) return;
    const res = await fetch(`http://localhost:8080/api/inventario/${id}`, {
      method: "DELETE",
      headers: { Authorization: "Bearer " + token }
    });
    if (res.ok) {
      showToast("Activo eliminado 🗑️");
      cargarInventario();
    }
  };

 


  document.getElementById("btnFiltrar").addEventListener("click", () => {
    const texto = [
      document.getElementById("filtroNombre").value,
      document.getElementById("filtroPlaca").value,
      document.getElementById("filtroAsignacion").value,
      document.getElementById("filtroMac").value
    ].join(" ").toLowerCase().trim();

    document.querySelectorAll("#tablaInventario tbody tr").forEach(fila => {
      fila.style.display = fila.innerText.toLowerCase().includes(texto) ? "" : "none";
    });
  });

  document.getElementById("btnLimpiar").addEventListener("click", () => {
    document.getElementById("filtroNombre").value = "";
    document.getElementById("filtroPlaca").value = "";
    document.getElementById("filtroAsignacion").value = "";
    document.getElementById("filtroMac").value = "";
    cargarInventario();
  });
});


  
window.asignarInventario = (id) => {
  document.getElementById("asignarId").value = id;
  document.getElementById("asignadoA").value = "";
  document.getElementById("fechaAsignacion").value = new Date().toISOString().split("T")[0];

  new bootstrap.Modal(document.getElementById("modalAsignar")).show();
};


  document.getElementById("formAsignar").addEventListener("submit", (e) => {
    e.preventDefault();
  });

document.getElementById("guardarAsignacion").addEventListener("click", async () => {
  
  const fechaAsignacion = document.getElementById("fechaAsignacion").value;
  const id = document.getElementById("asignarId").value;
  const asignadoA = document.getElementById("asignadoA").value.trim();
  if (!asignadoA) {
    showToast("Debes ingresar un nombre ❌", "error");
    return;
  }

  const res = await fetch(`http://localhost:8080/api/inventario/${id}/asignar`, {
    method: "PUT",
    headers: { 
      "Content-Type": "application/json",
      Authorization: "Bearer " + token 
    },
    body: JSON.stringify({ persona: asignadoA, fechaAsignacion }) 
  });

  if (res.ok) {
    showToast("Activo asignado 👤");
    await cargarInventario();
    bootstrap.Modal.getInstance(document.getElementById("modalAsignar")).hide();
    
  } else {
    showToast("Error asignando activo ❌", "error");
  }

  
});
window.cambiarEstado = async (id) => {
  if (!confirm("¿Seguro de cambiar el estado a BAJAS?")) return;
  const res = await fetch(`http://localhost:8080/api/inventario/${id}/baja`, {
    method: "PUT",
    headers: {
      Authorization: "Bearer " + localStorage.getItem("accessToken"),
      "Content-Type": "application/json"
    },
    body: JSON.stringify({ estado: "Bajas" })
  });

  if (res.ok) {
    showToast("Estado cambiado a Bajas ⚠️");
    await cargarInventario();
  } else {
    showToast("Error cambiando estado ❌", "error");
  }
};
