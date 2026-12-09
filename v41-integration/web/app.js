"use strict";
document.getElementById("load").addEventListener("click", async () => {
  const input = document.getElementById("token");
  const token = input.value;
  input.value = "";
  const status = document.getElementById("status");
  const items = document.getElementById("items");
  items.replaceChildren();
  status.textContent = "Consultando...";
  try {
    const response = await fetch("/api/v41/catalog", {headers: {Authorization: "Bearer " + token}, cache: "no-store", redirect: "error"});
    if (!response.ok) throw new Error("Consulta indisponível (" + response.status + ")");
    const data = await response.json();
    for (const item of data.items) {
      const row = document.createElement("tr");
      for (const field of ["source", "id", "titulo"]) {
        const cell = document.createElement("td");
        cell.textContent = String(item[field]);
        row.append(cell);
      }
      items.append(row);
    }
    status.textContent = data.items.length + " registros";
  } catch (e) {
    status.textContent = "Não foi possível consultar os catálogos.";
  }
});
