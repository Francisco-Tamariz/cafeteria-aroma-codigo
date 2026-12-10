# Manual Técnico — Sistema de Gestión de Cafetería "Aroma & Código"

## 1. Arquitectura del Sistema

El sistema está diseñado bajo una **arquitectura monolítica en capas sobre Jakarta EE 10 (Web Profile)** desplegada en **Payara Server 6** con persistencia relacional en **MySQL 8.4**. Expone simultáneamente:

1. **Interfaz Web Monolítica (MVC):** Vistas Jakarta Faces (JSF 4.0 / Facelets `.xhtml`) con plantillas reutilizables e internacionalización (`i18n` en Español e Inglés).
2. **Servicio Web RESTful (JAX-RS 3.1):** Endpoints JSON bajo `/api/*` con filtro CORS para consumo desde clientes externos.
3. **Cliente REST Independiente:** Aplicación SPA ligera en HTML5 + CSS3 + JavaScript `fetch` ubicada en `rest-client/`.

```mermaid
flowchart LR
    Browser["Navegador Web (JSF UI)"] --> Faces["Capa Web MVC (Jakarta Faces + CDI Controllers)"]
    RestClient["Cliente REST Independiente (HTML5 + Fetch)"] --> JaxRs["Capa API REST (JAX-RS + CorsFilter)"]
    Faces --> Services["Capa de Servicios y Reglas de Negocio (@Transactional)"]
    JaxRs --> Services
    Services --> Patterns["Patrones: Singleton + Strategy + Factory"]
    Services --> Repos["Capa DAO / Repository (JPA EntityManager)"]
    Repos --> DB[("MySQL 8.4 - cafeteria_db")]
```

---

## 2. Stack Tecnológico

| Capa | Tecnología | Versión |
| :--- | :--- | :--- |
| Lenguaje | Java (compilado con release 17) | JDK 17 / 25 |
| Plataforma | Jakarta EE Web Profile (Faces, JPA, CDI, JAX-RS, JTA) | 10.0.0 |
| Servidor de Aplicaciones | Payara Server Full (Docker) | 6.2025.11-jdk17 |
| Base de Datos | MySQL Community Server | 8.4 |
| Driver JDBC | MySQL Connector/J | 9.4.0 |
| Construcción | Apache Maven | 3.9.x |
| Seguridad | jBCrypt (hash de contraseñas) | 0.4 |
| Logging | SLF4J API + SLF4J Simple | 2.0.17 |
| Productividad | Project Lombok | 1.18.48 |
| Pruebas y Cobertura | JUnit 5 + Mockito + JaCoCo | 5.13.4 / 5.19.0 / 0.8.14 |
| Cliente REST | HTML5 + CSS3 + JavaScript ES6 (`fetch`) | Estándar Web |

---

## 3. Modelo de Datos y Diagrama Entidad-Relación (ER)

El esquema físico se encuentra en `infra/db/schema.sql` y los datos semilla en `infra/db/seed.sql`.

```mermaid
erDiagram
    EMPLEADOS ||--o{ PEDIDOS : "atiende"
    CLIENTES ||--o{ PEDIDOS : "realiza"
    PEDIDOS ||--|{ DETALLE_PEDIDOS : "contiene"
    PRODUCTOS ||--o{ DETALLE_PEDIDOS : "incluido_en"

    EMPLEADOS {
        BIGINT id PK
        VARCHAR username UK
        VARCHAR password_hash
        VARCHAR nombre
        VARCHAR correo UK
        VARCHAR telefono
        VARCHAR rol
        VARCHAR turno
        TINYINT activo
        DATETIME fecha_ingreso
    }

    CLIENTES {
        BIGINT id PK
        VARCHAR nombre
        VARCHAR correo UK
        VARCHAR telefono
        VARCHAR tipo_membresia
        INT puntos_fidelidad
        TINYINT activo
        DATETIME fecha_registro
    }

    PRODUCTOS {
        BIGINT id PK
        VARCHAR codigo UK
        VARCHAR nombre
        VARCHAR descripcion
        VARCHAR categoria
        DECIMAL precio
        INT stock
        TINYINT disponible
        DATETIME fecha_creacion
    }

    INSUMOS {
        BIGINT id PK
        VARCHAR codigo UK
        VARCHAR nombre
        VARCHAR unidad_medida
        DECIMAL stock_actual
        DECIMAL stock_minimo
        DECIMAL costo_unitario
        VARCHAR proveedor
        DATETIME fecha_actualizacion
    }

    PEDIDOS {
        BIGINT id PK
        VARCHAR folio UK
        BIGINT cliente_id FK
        BIGINT empleado_id FK
        DATETIME fecha_pedido
        VARCHAR estado
        VARCHAR tipo_promocion
        DECIMAL subtotal
        DECIMAL descuento
        DECIMAL impuesto
        DECIMAL total
    }

    DETALLE_PEDIDOS {
        BIGINT id PK
        BIGINT pedido_id FK
        BIGINT producto_id FK
        INT cantidad
        DECIMAL precio_unitario
        DECIMAL subtotal_linea
        VARCHAR notas
    }
```

### Descripción de Tablas

- **`empleados`**: Personal operativo (`ADMIN`, `BARISTA`, `CAJERO`) con credenciales cifradas en BCrypt y turno asignado.
- **`clientes`**: Clientes registrados en el programa de fidelidad (`REGULAR`, `FRECUENTE`, `VIP`) con puntos acumulados automáticamente en cada compra.
- **`productos`**: Catálogo vendible de la cafetería (`BEBIDA_CALIENTE`, `BEBIDA_FRIA`, `POSTRE`, `PANADERIA`, `SNACK`) con control de precio, stock y disponibilidad.
- **`insumos`**: Inventario de materia prima (`GRAMOS`, `KILOGRAMOS`, `MILILITROS`, `LITROS`, `PIEZAS`) con alertas de bajo stock (`stock_actual <= stock_minimo`).
- **`pedidos`**: Encabezado transaccional de cada venta con folio único (`CAF-YYYYMMDD-NNNN`), estrategia de promoción aplicada, subtotal, descuento, IVA (16%) y total.
- **`detalle_pedidos`**: Líneas de producto por pedido con cantidad, precio congelado al momento de venta, subtotal de línea y notas de preparación del barista.

---

## 4. Patrones de Diseño Aplicados

| Patrón | Ubicación en el Código | Responsabilidad |
| :--- | :--- | :--- |
| **Singleton** | `com.cafeteria.pattern.singleton.CafeteriaConfig` | Implementación *Initialization-on-demand Holder* (segura para concurrencia). Centraliza tasa de IVA (16%), moneda (`MXN`), umbrales de fidelidad y generador atómico de folios. |
| **Strategy** | `com.cafeteria.pattern.strategy.PromocionStrategy` y sus 5 implementaciones (`SinDescuentoStrategy`, `ClienteFrecuenteStrategy`, `ClienteVipStrategy`, `HoraFelizStrategy`, `ComboCafeteriaStrategy`) | Desacopla las fórmulas de cálculo de promociones y descuentos del flujo principal de ventas en `PedidoService`. |
| **Factory Method** | `com.cafeteria.pattern.factory.PromocionStrategyFactory` | Instancia dinámicamente la estrategia de promoción correcta según el código elegido en caja o la membresía del cliente (`AUTO`). |
| **DAO / Repository** | `com.cafeteria.repository.GenericRepository` y los 5 repositorios JPA (`ProductoRepository`, `InsumoRepository`, `ClienteRepository`, `EmpleadoRepository`, `PedidoRepository`) | Aísla las consultas JPQL y operaciones de persistencia de la capa de servicios. |
| **MVC** | Vistas `.xhtml` + Controladores CDI (`com.cafeteria.web.*`) + Modelo/Servicios | Separa la presentación (Facelets), el control de eventos y la lógica de negocio. |

---

## 5. Plantillas e Internacionalización (i18n)

- **Plantillas Facelets (`src/main/webapp/WEB-INF/templates/`):**
  - `base-template.xhtml`: Plantilla base para pantallas de autenticación (`login.xhtml`, `register.xhtml`).
  - `app-template.xhtml`: Plantilla principal con barra lateral de navegación, cabecera, notificaciones globales y selector de idioma.
  - `lang-select.xhtml`: Componente reutilizable de selección dinámica de idioma.
- **Internacionalización:**
  - Configurada en `src/main/webapp/WEB-INF/faces-config.xml` con el paquete `com.cafeteria.i18n.messages`.
  - Archivos de propiedades: `messages_es.properties` (Español, por defecto) y `messages_en.properties` (Inglés).
  - Controlador de sesión: `com.cafeteria.web.LocaleController`.

---

## 6. Documentación de la API REST (`/api`)

Base URL por defecto: `http://localhost:8085/cafeteria-app/api`  
CORS habilitado mediante `com.cafeteria.rest.CorsFilter` (`GET, POST, PUT, DELETE, OPTIONS`).

### Endpoints de Productos (`/api/productos`)

| Método | Ruta | Descripción | Códigos HTTP |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/productos` | Lista productos (soporta `?categoria=...` y `?soloDisponibles=true`) | `200 OK`, `400 Bad Request` |
| `GET` | `/api/productos/{id}` | Consulta detalle de un producto | `200 OK`, `404 Not Found` |
| `POST` | `/api/productos` | Registra un nuevo producto | `201 Created`, `400`, `409 Conflict` |
| `PUT` | `/api/productos/{id}` | Actualiza un producto existente | `200 OK`, `400`, `404`, `409` |
| `DELETE` | `/api/productos/{id}` | Elimina un producto del catálogo | `204 No Content`, `404 Not Found` |

### Endpoints de Pedidos (`/api/pedidos`)

| Método | Ruta | Descripción | Códigos HTTP |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/pedidos` | Lista todos los pedidos registrados | `200 OK` |
| `GET` | `/api/pedidos/{id}` | Consulta un pedido y sus detalles | `200 OK`, `404 Not Found` |
| `POST` | `/api/pedidos` | Crea pedido, descuenta stock y calcula totales/IVA | `201 Created`, `400`, `404` |
| `PUT` | `/api/pedidos/{id}/estado` | Cambia estado (`EN_PREPARACION`, `COMPLETADO`, `CANCELADO`) | `200 OK`, `400`, `404` |
| `DELETE` | `/api/pedidos/{id}` | Cancela pedido y restaura el stock automáticamente | `200 OK`, `400`, `404` |

#### Ejemplo `POST /api/productos`
```json
{
  "codigo": "CAF-020",
  "nombre": "Flat White",
  "descripcion": "Doble ristretto con leche microespumada",
  "categoria": "BEBIDA_CALIENTE",
  "precio": 68.00,
  "stock": 20,
  "disponible": true
}
```

#### Ejemplo `POST /api/pedidos`
```json
{
  "empleadoId": 1,
  "clienteId": 1,
  "codigoPromocion": "AUTO",
  "items": [
    {
      "productoId": 1,
      "cantidad": 2,
      "notas": "Leche de almendra"
    }
  ]
}
```

---

## 7. Requisitos de Entorno e Instalación Paso a Paso

### Requisitos Previos
- JDK 17 o superior (probado con OpenJDK 25 LTS).
- Apache Maven 3.9+.
- Docker Desktop (para levantar MySQL 8.4 y Payara 6 sin instalaciones manuales).

### Paso 1: Compilar, Ejecutar Pruebas y Verificar Cobertura JaCoCo
```powershell
cd cafeteria-app
mvn clean verify
```
El reporte HTML de cobertura se genera en `target/site/jacoco/index.html` y el artefacto desplegable en `target/cafeteria-app.war`.

### Paso 2: Levantar Base de Datos MySQL y Servidor Payara 6
```powershell
cd cafeteria-app/infra
Copy-Item .env.example .env
docker compose up -d --build
```
*(MySQL ejecuta automáticamente `01-schema.sql` y `02-seed.sql` al inicializarse).*

### Paso 3: Configurar DataSource `jdbc/CafeteriaDS` y Desplegar la Aplicación
```powershell
.\scripts\configure-payara.ps1
.\scripts\deploy-app.ps1
```

### Paso 4: Acceder al Sistema y al Cliente REST
- **Aplicación Web Monolítica (JSF):** `http://localhost:8085/cafeteria-app/`
- **API REST (JSON):** `http://localhost:8085/cafeteria-app/api/productos`
- **Cliente REST Independiente:** Abrir `rest-client/index.html` en el navegador (o servirlo con `python -m http.server 5500` dentro de `rest-client/`).
