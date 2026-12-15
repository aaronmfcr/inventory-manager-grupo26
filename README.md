# Inventory Manager – Grupo 26

Sistema web de control de inventario para un local comercial.
Curso **Desarrollo de Aplicaciones Web y Patrones** – Universidad Fidélitas – III Cuatrimestre 2026.

**Integrantes:** Aaron Mauricio Flores Redondo · Melvin Ariel Rojas Hernández
**Prototipo UI:** [Figma – Grupo 26](https://www.figma.com/design/3Xgthr3AhlcguEAR1UYLMH/Grupo-26-Desarrollo-Web)

## Tecnologías (semanas 1 a 8 del curso)

| Tecnología | Uso en el proyecto |
|---|---|
| Java 17 + Spring Boot 3.5.5 | Aplicación web (patrón MVC: domain → repository → service → controller) |
| Thymeleaf | Vistas HTML con fragmentos y plantillas (`templates/general/fragmentos.html`) |
| Bootstrap 5, Font Awesome, jQuery (webjars) | Diseño, íconos y ventanas modales |
| Spring Data JPA / Hibernate | Acceso a datos, asociaciones `@ManyToOne` / `@OneToMany`, consultas derivadas y JPQL |
| MySQL 8 | Base de datos `inventario` (script en `bd/inventario.sql`) |
| Internacionalización | `messages.properties` (español) y `messages_en.properties` (inglés) |
| NetBeans + Maven + Git/GitHub | Desarrollo y control de versiones |
| **API REST** (`@RestController`, JSON) | *Investigación:* estadísticas en `/api/estadisticas/*` |
| **Chart.js 4** | *Investigación:* gráficos de la página de inicio, alimentados por la API REST |
| Exportación CSV | Reportes de ventas e inventario que se abren en Excel |

## Historias de usuario implementadas

| HU | Descripción | Dónde |
|---|---|---|
| HU1 | Registro de productos nuevos | Productos → *Añadir producto* |
| HU2 | Edición de productos | Productos → ícono de lápiz |
| HU3 | Eliminar productos (con confirmación) | Productos → ícono de basurero |
| HU4 | Búsqueda de productos (nombre, SKU o categoría) | Barra superior *Buscar* |
| HU5 | Categorías de productos (filtro y administración) | Productos → pestañas / *Categorías* |
| HU6 | Registro de ventas (descuenta stock) | Ventas → *Registrar Venta* |
| HU7 | Alertas de stock bajo (stock ≤ mínimo) | Notificaciones |
| HU8 | Actualización de stock al reponer | Productos → *Reponer stock* y Pedidos → *Completar* |
| HU9 | Creación de pedidos a proveedores | Pedidos → *Nuevo pedido* |
| HU10 | Sección de notificaciones (stock, pedidos y mensajes) | Notificaciones / campana |
| HU12 | Configuración de la información del negocio | Configuración |
| HU13 | Estatus de pedidos (Procesando / Completado / Cancelado) | Pedidos |
| HU13/HU15 | Soporte técnico por mensajes | Soporte / *Ayuda* |
| HU14 | Cambio de idioma (español / inglés) | Selector *Español* de la barra superior |

La versión corregida de las historias de usuario (con criterios de aceptación) está en [`docs/historias-de-usuario.md`](docs/historias-de-usuario.md).

## Investigación: API REST + gráficos

Además de los temas del curso, el proyecto incorpora una **API REST** que devuelve estadísticas en formato JSON. La **página de inicio** la consume con `fetch()` y la dibuja con **Chart.js**.

| Método | Endpoint | Devuelve |
|---|---|---|
| GET | `/api/estadisticas/resumen` | Total de productos, ventas, ingresos y valor del inventario |
| GET | `/api/estadisticas/ventas-mensuales?meses=12` | Ingresos y unidades vendidas por mes |
| GET | `/api/estadisticas/stock-categorias` | Stock y cantidad de productos por categoría |
| GET | `/api/estadisticas/estado-stock` | Productos en stock, con stock bajo y sin stock |
| GET | `/api/estadisticas/mas-vendidos?limite=5` | Productos más vendidos |

## Reportes

En **Página de inicio → Ver reportes** (`/reporte`):
- Ventas filtradas por rango de fechas, con totales y ventas por producto.
- Descarga en **CSV** (se abre en Excel) de las ventas del período y del inventario con su valor.

## Cómo ejecutar

1. Abrir **MySQL Workbench**, abrir `bd/inventario.sql` y ejecutarlo completo (ícono del rayo).
   Crea la base `inventario`, el usuario `usuario_inventario` y datos de prueba.
   Opcional: ejecutar también `bd/datos_estadisticas.sql` para tener ventas de varios meses en los gráficos.
2. Abrir la carpeta del proyecto en **NetBeans** (File → Open Project).
3. Clic derecho al proyecto → **Clean and Build** y luego **Run**.
4. Abrir <http://localhost> en el navegador.
   Si el puerto 80 está ocupado, cambiar `server.port=8080` en `application.properties` y abrir <http://localhost:8080>.

## Estructura

```
src/main/java/com/inventario
├── InventarioApplication.java
├── ProjectConfig.java            (idiomas)
├── domain/        Categoria, Producto, Venta, Pedido, Notificacion, MensajeSoporte, Configuracion
├── dto/           Estadisticas (records que devuelve la API REST)
├── repository/    interfaces JpaRepository (consultas derivadas y JPQL)
├── service/       reglas de negocio (@Transactional)
└── controller/    controladores MVC
src/main/resources
├── templates/     vistas Thymeleaf (general/fragmentos.html = plantilla)
├── static/        css, js y tipografías del prototipo
└── messages*.properties
bd/inventario.sql  script de la base de datos
bd/datos_estadisticas.sql  ventas de demostración para los gráficos (opcional)
docs/              historias de usuario corregidas
```
