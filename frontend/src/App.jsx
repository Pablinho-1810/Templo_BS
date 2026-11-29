import GraficaBarras from "./GraficaBarras";
import { useApi } from "./useApi";
import "./index.css";

const METRICAS_VENTA = [
  { clave: "valorVendido", etiqueta: "Valor vendido", dinero: true },
  { clave: "facturas", etiqueta: "Facturas" },
  { clave: "lineas", etiqueta: "Líneas" },
];

const METRICAS_PRODUCTO = [
  { clave: "valorVendido", etiqueta: "Valor vendido", dinero: true },
  { clave: "facturas", etiqueta: "Facturas" },
  { clave: "unidades", etiqueta: "Unidades" },
];

const METRICAS_PARES = [{ clave: "facturasJuntas", etiqueta: "Facturas juntas" }];

const METRICAS_LINEAS = [
  { clave: "lineasPromedio", etiqueta: "Líneas promedio por factura" },
  { clave: "facturas", etiqueta: "Facturas" },
];

const etiquetarPares = (filas) =>
  filas.map((f) => ({ ...f, par: `${f.categoriaA} + ${f.categoriaB}` }));

const etiquetarHoras = (filas) =>
  filas.map((f) => ({ ...f, horaTexto: `${f.hora}:00` }));

function EstadoApi() {
  const { cargando, error } = useApi("/api/salud");
  if (cargando) return <span className="insignia">Conectando…</span>;
  if (error) return <span className="insignia mala">API sin conexión</span>;
  return <span className="insignia buena">API conectada</span>;
}

export default function App() {
  return (
    <main className="pagina">
      <header className="encabezado">
        <div>
          <h1>Templo Analytics</h1>
          <p>
            Estacionalidad y canasta de compra · sede nueva de El Templo Tés e
            Infusiones · septiembre 2026
          </p>
        </div>
        <EstadoApi />
      </header>

      <div className="rejilla">
        <GraficaBarras
          titulo="Ventas por día de la semana"
          descripcion="P2 · agregado de todo septiembre"
          ruta="/api/analisis/ventas-por-dia"
          ejeX="dia"
          metricas={METRICAS_VENTA}
        />
        <GraficaBarras
          titulo="Ventas por hora"
          descripcion="P3 · hora de la factura"
          ruta="/api/analisis/ventas-por-hora"
          ejeX="horaTexto"
          metricas={METRICAS_VENTA}
          transformar={etiquetarHoras}
        />
        <GraficaBarras
          titulo="Top 10 productos"
          descripcion="P5 · ordenado por unidades vendidas"
          ruta="/api/analisis/top-productos?limite=10"
          ejeX="producto"
          metricas={METRICAS_PRODUCTO}
          horizontal
        />
        <GraficaBarras
          titulo="Categorías que se compran juntas"
          descripcion="P7 · facturas donde coinciden ambas categorías"
          ruta="/api/analisis/pares-categorias?limite=10"
          ejeX="par"
          metricas={METRICAS_PARES}
          horizontal
          transformar={etiquetarPares}
        />
        <GraficaBarras
          titulo="Líneas promedio por factura según el día"
          descripcion="P8"
          ruta="/api/analisis/lineas-promedio/por-dia"
          ejeX="dia"
          metricas={METRICAS_LINEAS}
        />
        <GraficaBarras
          titulo="Líneas promedio por factura según la mesa"
          descripcion="P9"
          ruta="/api/analisis/lineas-promedio/por-mesa"
          ejeX="mesa"
          metricas={METRICAS_LINEAS}
        />
      </div>
    </main>
  );
}