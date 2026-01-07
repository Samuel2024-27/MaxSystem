// toner.js
const API = "http://localhost:8080/api/toners";


function showToast(msg) {
  console.log("TOAST:", msg);
  // puedes integrarlo con tu toast real
  alert(msg);
}

/* ---------------- CARGA MODELOS ---------------- */
async function cargarModelos() {
  const res = await fetch(`${API}/modelos`, {
    headers: { Authorization: `Bearer ${token}` }
  });
  if (!res.ok) { showToast("No se pudieron cargar modelos"); return; }
  const modelos = await res.json();
  const select = document.getElementById("modeloSelect");
  select.innerHTML = "";
  modelos.forEach(m => {
    const opt = document.createElement("option");
    opt.value = m.nombre;
    opt.textContent = m.nombre;
    opt.dataset.id = m.id;
    select.appendChild(opt);
  });

  // llenar tabla de modelos
  const tmod = document.querySelector("#tablaModelos tbody");
  tmod.innerHTML = "";
  modelos.forEach(m => {
    const tr = document.createElement("tr");
    tr.innerHTML = `
      <td>${m.nombre}</td>
      <td class="actions">
        <button class="btn btn-ghost" data-id="${m.id}" data-nombre="${m.nombre}" onclick="editarModeloHandler(event)">Editar</button>
        <button class="btn btn-ghost" data-id="${m.id}" onclick="eliminarModeloHandler(event)">Eliminar</button>
      </td>
    `;
    tmod.appendChild(tr);
  });
}

/* -------------- CRUD MODELOS (handlers) --------------- */
window.editarModeloHandler = async function(ev) {
  const id = ev.currentTarget.dataset.id;
  const nombre = prompt("Nuevo nombre del modelo:", ev.currentTarget.dataset.nombre);
  if (!nombre) return;
  const res = await fetch(`${API}/modelo/${id}?nombre=${encodeURIComponent(nombre)}`, {
    method: "PUT",
    headers: { Authorization: `Bearer ${token}` }
  });
  if (!res.ok) { showToast("Error actualizando modelo"); return; }
  showToast("Modelo actualizado");
  await cargarModelos();
};

window.eliminarModeloHandler = async function(ev) {
  const id = ev.currentTarget.dataset.id;
  if (!confirm("Eliminar modelo? Esto no afecta registros existentes.")) return;
  const res = await fetch(`${API}/modelo/${id}`, {
    method: "DELETE",
    headers: { Authorization: `Bearer ${token}` }
  });
  if (!res.ok) { showToast("Error eliminando modelo"); return; }
  showToast("Modelo eliminado");
  await cargarModelos();
};

/* ---------------- REGISTRAR TONER ---------------- */
document.getElementById("btnGuardar").addEventListener("click", async () => {
  const nuevoModelo = document.getElementById("nuevoModelo").value.trim();
  const select = document.getElementById("modeloSelect");
  let modeloFinal = select.value || "";
  const cantidad = parseInt(document.getElementById("cantidad").value) || 0;
  if (!modeloFinal && !nuevoModelo) { showToast("Debes seleccionar o escribir un modelo"); return; }
  if (nuevoModelo) {
    // crear modelo primero
    const r = await fetch(`${API}/modelo?nombre=${encodeURIComponent(nuevoModelo)}`, {
      method: "POST",
      headers: { Authorization: `Bearer ${token}` }
    });
    if (!r.ok) { showToast("Error creando modelo"); return; }
    modeloFinal = nuevoModelo;
    await cargarModelos();
    document.getElementById("nuevoModelo").value = "";
  }
  // luego registrar entrada
  const res = await fetch(`${API}/registrar?modelo=${encodeURIComponent(modeloFinal)}&cantidad=${cantidad}`, {
    method: "POST",
    headers: { Authorization: `Bearer ${token}` }
  });
  if (!res.ok) { showToast("Error registrando tóner"); return; }
  showToast("Registro guardado");
  document.getElementById("cantidad").value = 1;
  await cargarRegistros();
});

/* ---------------- LISTAR REGISTROS ---------------- */
async function cargarRegistros() {
  const res = await fetch(`${API}/registros`, {
    headers: { Authorization: `Bearer ${token}` }
  });
  if (!res.ok) { showToast("No se pudieron cargar registros"); return; }
  const regs = await res.json();
  const tbody = document.querySelector("#tablaRegistros tbody");
  tbody.innerHTML = "";
  regs.forEach(r => {
    const tr = document.createElement("tr");
    tr.innerHTML = `
      <td>${r.modelo ? r.modelo.nombre : ""}</td>
      <td>${r.cantidad}</td>
      <td>${r.fecha}</td>
      <td>
        <!-- podrías agregar acciones por registro aquí -->
      </td>
    `;
    tbody.appendChild(tr);
  });
  document.getElementById("contadorRegistros").textContent = `Registros: ${regs.length}`;
}

/* ---------------- EXPORTAR CSV ---------------- */
document.getElementById("btnExport").addEventListener("click", async () => {
  const res = await fetch(`${API}/registros/export`, {
    headers: { Authorization: `Bearer ${token}` }
  });
  if (!res.ok) { showToast("Error exportando"); return; }
  const blob = await res.blob();
  const url = URL.createObjectURL(blob);
  const a = document.createElement("a");
  a.href = url;
  a.download = "toner_registros.csv";
  document.body.appendChild(a);
  a.click();
  a.remove();
  URL.revokeObjectURL(url);
});

/* ---------------- REFRESH ---------------- */
document.getElementById("btnRefresh").addEventListener("click", async () => {
  await cargarModelos();
  await cargarRegistros();
});

/* ---------------- INIT ---------------- */
document.addEventListener("DOMContentLoaded", async () => {
  await cargarModelos();
  await cargarRegistros();
});
