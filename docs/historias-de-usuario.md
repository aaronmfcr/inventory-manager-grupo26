# Historias de usuario (versión corregida)

Inventory Manager – Grupo 26 · Desarrollo de Aplicaciones Web y Patrones · III Cuatrimestre 2026

Correcciones respecto al **Avance 1**:

1. **HU3** tenía copiada la necesidad de la HU11 ("crear cuentas, asignar roles…"). Se corrigió la necesidad y el beneficio.
2. Había **dos HU13** ("Soporte técnico por mensajes" y "Estatus de pedidos"). Además, "Soporte técnico por mensajes" y la **HU15** describían lo mismo. Se fusionaron en la **HU13** y se renumeró: Estatus de pedidos pasó a ser la **HU15**.
3. Se unificó el rol "Encargado de inventario" y se usó el formato *Como… quiero… para…*.
4. Se agregaron **criterios de aceptación** a cada historia.

Roles: **Encargado de inventario** y **Administrador del sistema**.

| HU | Título | Historia | Criterios de aceptación |
|---|---|---|---|
| HU1 | Registro de productos | Como encargado de inventario, quiero registrar productos con nombre, SKU, categoría, precio, cantidad y stock mínimo, para mantener un registro completo del local. | El SKU no se puede repetir. Todos los campos son obligatorios. El producto aparece en el listado al guardarlo. |
| HU2 | Edición de productos | Como encargado de inventario, quiero editar la información de un producto, para mantenerla actualizada cuando haya cambios. | Se cargan los datos actuales. Al guardar se actualiza el listado. Se valida el SKU repetido. |
| HU3 | Eliminación de productos | Como encargado de inventario, quiero eliminar productos que ya no se venden, para mantener el catálogo limpio y confiable. | Se pide confirmación antes de eliminar. No se puede eliminar un producto con ventas o pedidos registrados. |
| HU4 | Búsqueda de productos | Como encargado de inventario, quiero buscar productos por nombre, SKU o categoría, para encontrarlos rápidamente. | La búsqueda no distingue mayúsculas. Se muestra el número de resultados o un mensaje si no hay. |
| HU5 | Categorías de productos | Como encargado de inventario, quiero clasificar los productos por categoría, para mantener un orden por tipo de producto. | Se puede crear y eliminar categorías. Se filtra el listado por categoría. No se elimina una categoría con productos. |
| HU6 | Registro de ventas | Como encargado de inventario, quiero registrar cada venta con su producto y cantidad, para controlar el stock y saber qué se vendió. | El total se calcula solo. El stock se descuenta. No se permite vender más que el stock disponible. |
| HU7 | Alertas de stock bajo | Como encargado de inventario, quiero recibir una alerta cuando un producto llegue a su stock mínimo, para reponerlo a tiempo. | Se genera una notificación de *Stock bajo* o *Sin stock* al llegar al mínimo, sin duplicar alertas no leídas. |
| HU8 | Actualización de stock | Como encargado de inventario, quiero sumar al stock lo que se repone, para que el inventario coincida con la realidad. | Se puede reponer desde Productos. Al completar un pedido se suma su cantidad. |
| HU9 | Creación de pedidos | Como encargado de inventario, quiero crear pedidos a proveedores indicando producto, cantidad y proveedor, para reabastecer el inventario. | El pedido queda en estado *Procesando* y genera una notificación. |
| HU10 | Sección de notificaciones | Como usuario del sistema, quiero ver las notificaciones de stock, pedidos y mensajes, para tener visibilidad de lo que ocurre. | La campana muestra las no leídas. Se pueden eliminar una por una o limpiar todas. |
| HU11 | Administración de usuarios | Como administrador del sistema, quiero crear cuentas, asignar roles y administrar accesos, para mantener la seguridad y repartir responsabilidades. | Solo el administrador ve la gestión de usuarios. Cada usuario inicia sesión y ve únicamente las opciones de su rol. |
| HU12 | Configuración del negocio | Como administrador del sistema, quiero configurar el nombre, contacto y dirección del negocio, para tener la información correcta. | Los datos se guardan en la base de datos. El nombre es obligatorio. |
| HU13 | Soporte técnico | Como usuario del sistema, quiero enviar un mensaje a soporte técnico, para recibir ayuda ante errores o problemas. | El mensaje se guarda con nombre, email, asunto y texto, y genera una notificación. |
| HU14 | Cambio de idioma | Como usuario del sistema, quiero cambiar el idioma entre español e inglés, para usar el sistema en mi idioma. | Toda la interfaz se traduce y el idioma se mantiene durante la sesión. |
| HU15 | Estatus de pedidos | Como encargado de inventario, quiero ver el estado de los pedidos, para saber cuáles faltan por completar. | Estados: *Procesando*, *Completado*, *Cancelado*. Solo se modifican los pedidos en proceso. |

Funcionalidades adicionales (investigación): **API REST de estadísticas**, **gráficos con Chart.js** y **reportes con exportación a CSV**.
