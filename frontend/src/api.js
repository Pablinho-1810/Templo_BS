const BASE = import.meta.env.VITE_API_URL ?? "http://localhost:8080";

export async function obtener(ruta) {
  const respuesta = await fetch(`${BASE}${ruta}`);
  if (!respuesta.ok) {
    throw new Error(`HTTP ${respuesta.status} en ${ruta}`);
  }
  return respuesta.json();
}