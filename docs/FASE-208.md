# FĒNXĪ Fase 208 — v1.11.2 Alfa

Posiciones/Activos en Auto Trading y auditoría de apartados.

- Fuera de la vista del Panel general las seis tarjetas: CAPITAL VIRTUAL, DISPONIBLE, EXPOSICIÓN, P/L REALIZADO, P/L ABIERTO y COMISIONES. La lógica interna de capital, riesgo, ticket, límites y estadísticas queda intacta.
- En su sitio, pestañas Posiciones y Activos. Posiciones con el acomodo de la captura: icono oficial, par completo, tipo de mercado, Aislado/Cruzado con apalancamiento real, indicador de riesgo y compartir; PNL no realizado y ROI en grande verde/rojo; Tamaño, Margen y Tasa de margen; Precio de entrada, Precio de marca vivo y Precio liq. calculado y declarado. Datos paper reales; sin posición se dice honesto sin inventar números; varias posiciones se listan una por una.
- Activos: saldos paper (disponible y margen usado en USD, cantidad en posición por activo) desde la misma fuente única, sin repetir las seis tarjetas ni mezclar dinero real.
- Control principal y kill switch intactos.
- Auditoría de los nueve apartados: ESTADÍSTICAS Y RENDIMIENTO repetía los datos del Historial (cerradas, win rate y rendimiento paper derivados de los mismos resultados); su resumen se fusionó como cabecera dentro de HISTORIAL DE OPERACIONES y el apartado separado se eliminó del menú (quedan ocho). Conservados por función real propia: Panel general (Posiciones), Estrategias IA, Ejecución automática (ticket y órdenes), Enviar y copiar señales (enviar/copiar/recibir señales y proveedores, no repite Ejecución ni Alertas), Administrador de riesgo (capital, perfiles, límites, apalancamiento), Conexiones de exchanges (conectar/validar/balances/permisos/revocar en backend y mercado público real) y Configuración (modos manual/semiautomático/automático/paper y dinero real bloqueado, que no viven en Riesgo ni en Ajustes).
- Dinero real bloqueado, sin ejecutor de órdenes reales.
