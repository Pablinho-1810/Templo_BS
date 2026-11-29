import { useEffect, useState } from "react";
import { obtener } from "./api";

export function useApi(ruta) {
  const [estado, setEstado] = useState({
    datos: null,
    cargando: true,
    error: null,
  });

  useEffect(() => {
    let activo = true;
    obtener(ruta)
      .then((datos) => {
        if (activo) setEstado({ datos, cargando: false, error: null });
      })
      .catch((e) => {
        if (activo) setEstado({ datos: null, cargando: false, error: e.message });
      });
    return () => {
      activo = false;
    };
  }, [ruta]);

  return estado;
}