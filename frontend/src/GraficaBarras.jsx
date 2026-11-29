import { useState } from "react";
import {
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
} from "recharts";
import { useApi } from "./useApi";

const numero = new Intl.NumberFormat("es-CO", { maximumFractionDigits: 2 });
const dinero = new Intl.NumberFormat("es-CO", {
  style: "currency",
  currency: "COP",
  maximumFractionDigits: 0,
});

export default function GraficaBarras({
  titulo,
  descripcion,
  ruta,
  ejeX,
  metricas,
  horizontal = false,
  transformar,
}) {
  const { datos, cargando, error } = useApi(ruta);
  const [clave, setClave] = useState(metricas[0].clave);

  const metrica = metricas.find((m) => m.clave === clave);
  const filas = transformar ? transformar(datos ?? []) : datos ?? [];
  const formato = (v) => (metrica.dinero ? dinero.format(v) : numero.format(v));
  const formatoCorto = (v) =>
    metrica.dinero ? `${numero.format(v / 1_000_000)} M` : numero.format(v);

  return (
    <section className="tarjeta">
      <header className="tarjeta-cabecera">
        <div>
          <h2>{titulo}</h2>
          <p>{descripcion}</p>
        </div>
        {metricas.length > 1 && (
          <select value={clave} onChange={(e) => setClave(e.target.value)}>
            {metricas.map((m) => (
              <option key={m.clave} value={m.clave}>
                {m.etiqueta}
              </option>
            ))}
          </select>
        )}
      </header>

      {cargando && <p className="estado">Cargando…</p>}
      {error && <p className="estado error">No se pudo cargar: {error}</p>}

      {!cargando && !error && (
        <ResponsiveContainer width="100%" height={horizontal ? 380 : 320}>
          {horizontal ? (
            <BarChart data={filas} layout="vertical" margin={{ left: 10, right: 20 }}>
              <CartesianGrid strokeDasharray="3 3" />
              <XAxis type="number" tickFormatter={formatoCorto} />
              <YAxis type="category" dataKey={ejeX} width={190} tick={{ fontSize: 12 }} />
              <Tooltip formatter={(v) => [formato(v), metrica.etiqueta]} />
              <Bar dataKey={clave} fill="#0f766e" />
            </BarChart>
          ) : (
            <BarChart data={filas} margin={{ left: 10, right: 20 }}>
              <CartesianGrid strokeDasharray="3 3" />
              <XAxis dataKey={ejeX} />
              <YAxis tickFormatter={formatoCorto} />
              <Tooltip formatter={(v) => [formato(v), metrica.etiqueta]} />
              <Bar dataKey={clave} fill="#0f766e" />
            </BarChart>
          )}
        </ResponsiveContainer>
      )}
    </section>
  );
}