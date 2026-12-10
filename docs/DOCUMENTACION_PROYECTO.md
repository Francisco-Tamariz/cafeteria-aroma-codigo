# Documentación del Proyecto — Sistema de Gestión de Cafetería "Aroma & Código"

**Materia:** Diseño de Sistemas / Ingeniería en Software II  
**Proyecto:** Sistema Monolítico de Gestión Integral y Servicio REST para Cafetería

---

## 1. Planteamiento del Problema

Las cafeterías de especialidad que operan con registros manuales o notas en papel enfrentan problemáticas frecuentes que afectan tanto la rentabilidad como la experiencia del cliente:

1. **Descontrol de inventario y desabasto:** Al no descontar automáticamente existencias al momento de vender ni monitorear los niveles mínimos de insumos (grano de café, leche, jarabes, empaques), se pierden ventas por faltantes inesperados.
2. **Errores en el cobro y promociones:** El cálculo manual de subtotales, promociones por hora feliz, combos o descuentos por cliente frecuente/VIP suele producir inconsistencias en caja.
3. **Falta de trazabilidad operativa:** Sin un sistema centralizado de pedidos y estados (`PENDIENTE`, `EN_PREPARACION`, `COMPLETADO`, `CANCELADO`), la comunicación entre caja y barra se vuelve lenta y propensa a errores.
4. **Ausencia de información para toma de decisiones:** La gerencia carece de métricas confiables sobre ingresos totales, ticket promedio y productos de mayor rotación.
5. **Limitada interoperabilidad:** Sin una API REST documentada, resulta difícil conectar kioscos digitales, pantallas de menú o clientes externos al catálogo y motor de pedidos de la cafetería.

### Objetivo General
Diseñar e implementar un sistema web monolítico en **Jakarta EE 10 + MySQL 8.4** que integre la operación diaria de la cafetería (punto de venta, catálogo, inventario, clientes, baristas y reportes), incorporando patrones de diseño, soporte multilenguaje (ES/EN), una API RESTful consumida por un cliente independiente y una suite de pruebas unitarias con al menos 80% de cobertura.

---

## 2. Requerimientos Funcionales (RF)

| ID | Requerimiento | Módulo |
| :--- | :--- | :--- |
| **RF-01** | Autenticar empleados mediante usuario y contraseña cifrada con BCrypt y permitir registro de nuevos baristas. | Autenticación |
| **RF-02** | Administrar (CRUD completo) el catálogo de productos/bebidas con código único, categoría, precio, stock y estado de disponibilidad. | Productos |
| **RF-03** | Administrar (CRUD completo) el inventario de insumos, permitiendo registrar entradas, consumos y visualizar alertas de bajo stock. | Inventario |
| **RF-04** | Administrar (CRUD completo) clientes con validación de correo/teléfono, membresía (`REGULAR`, `FRECUENTE`, `VIP`) y acumulación automática de puntos de fidelidad. | Clientes |
| **RF-05** | Administrar (CRUD completo) empleados/baristas con rol operativo y turno. | Empleados |
| **RF-06** | Registrar pedidos en el Punto de Venta validando disponibilidad y stock suficiente, descontando existencias automáticamente en una transacción atómica. | Punto de Venta |
| **RF-07** | Calcular automáticamente subtotal, descuentos promocionales (mediante Strategy + Factory), IVA (16% vía Singleton) y total del pedido. | Punto de Venta |
| **RF-08** | Gestionar el ciclo de vida del pedido (`PENDIENTE` → `EN_PREPARACION` → `COMPLETADO`) y permitir cancelación con reposición automática de stock. | Punto de Venta |
| **RF-09** | Generar reportes ejecutivos con ingresos totales, ticket promedio, Top 5 productos más vendidos e insumos en bajo stock. | Reportes |
| **RF-10** | Cambiar dinámicamente el idioma de la interfaz entre Español e Inglés mediante archivos de recursos i18n. | Transversal |
| **RF-11** | Exponer endpoints RESTful (`GET`, `POST`, `PUT`, `DELETE`) para `/api/productos` y `/api/pedidos` con respuestas JSON y CORS habilitado. | Servicio REST |
| **RF-12** | Proveer un cliente REST independiente en HTML5 + CSS3 + JS `fetch` capaz de listar, consultar detalle, crear, editar, eliminar productos y registrar pedidos. | Cliente REST |

---

## 3. Requerimientos No Funcionales (RNF)

| ID | Categoría | Especificación |
| :--- | :--- | :--- |
| **RNF-01** | Arquitectura | Monolito en capas (Vista-Controlador JSF, Servicios Transaccionales, Repositorios JPA, API JAX-RS) sobre Jakarta EE 10 y Payara 6. |
| **RNF-02** | Persistencia | Base de datos relacional MySQL 8.4 con llaves foráneas, índices, restricciones `CHECK` y pool JDBC `jdbc/CafeteriaDS`. |
| **RNF-03** | Seguridad | Contraseñas almacenadas exclusivamente con hash BCrypt (`jbcrypt`) y sesiones protegidas con cookies `HttpOnly`. |
| **RNF-04** | Validación | Doble validación (frontend JSF/HTML5 y backend en `ValidationUtils` + servicios) con mensajes claros al usuario. |
| **RNF-05** | Mantenibilidad | Aplicación explícita de patrones Singleton, Strategy, Factory Method, DAO/Repository y MVC; código limpio estilo Sonar sin código duplicado ni advertencias. |
| **RNF-06** | Calidad y Pruebas | Suite automatizada con JUnit 5 y Mockito verificada con JaCoCo logrando **>= 80% de cobertura** de líneas y ramas. |
| **RNF-07** | Portabilidad | Infraestructura reproducible mediante Docker Compose (`mysql:8.4` + `payara:6-jdk17`). |

---

## 4. Diagrama de Casos de Uso

```mermaid
flowchart LR
    Admin(("Administrador"))
    Barista(("Barista / Cajero"))
    ExtClient(("Cliente REST Externo"))

    subgraph Sistema["Sistema de Gestión de Cafetería Aroma & Código"]
        UC1["UC-01 Iniciar Sesión / Cerrar Sesión"]
        UC2["UC-02 Cambiar Idioma (ES / EN)"]
        UC3["UC-03 Registrar Pedido en POS y Aplicar Promociones"]
        UC4["UC-04 Cambiar Estado o Cancelar Pedido"]
        UC5["UC-05 Gestionar Catálogo de Productos (CRUD)"]
        UC6["UC-06 Controlar Inventario de Insumos y Alertas"]
        UC7["UC-07 Administrar Clientes y Puntos de Fidelidad"]
        UC8["UC-08 Administrar Empleados y Baristas"]
        UC9["UC-09 Consultar Reportes de Ventas e Inventario"]
        UC10["UC-10 Consumir API REST (/api/productos, /api/pedidos)"]
    end

    Barista --> UC1
    Barista --> UC2
    Barista --> UC3
    Barista --> UC4
    Barista --> UC6
    Barista --> UC7

    Admin --> UC1
    Admin --> UC2
    Admin --> UC3
    Admin --> UC4
    Admin --> UC5
    Admin --> UC6
    Admin --> UC7
    Admin --> UC8
    Admin --> UC9

    ExtClient --> UC10
```

---

## 5. Plan de Trabajo

| Fase | Entregables Principales | Estado |
| :--- | :--- | :--- |
| **Fase 1: Análisis e Infraestructura** | Definición del dominio de cafetería, esquema relacional MySQL (`schema.sql`, `seed.sql`), configuración Maven y Docker Compose (MySQL 8.4 + Payara 6). | Completada |
| **Fase 2: Modelo, Persistencia y Patrones** | Mapeo de 6 entidades JPA, 5 repositorios DAO/Repository, validaciones centralizadas y patrones Singleton, Strategy y Factory Method. | Completada |
| **Fase 3: Lógica de Negocio** | Servicios transaccionales de autenticación, productos, insumos, clientes (fidelidad), empleados, pedidos (descuento/reposición de stock) y reportes. | Completada |
| **Fase 4: Vista-Controlador, Templates e i18n** | Plantillas Facelets reutilizables, 8 vistas JSF responsivas, controladores CDI y soporte multilenguaje Español/Inglés. | Completada |
| **Fase 5: Servicio REST y Cliente Consumidor** | Endpoints JAX-RS (`/api/productos`, `/api/pedidos`), filtro CORS, mapeo JSON de errores y cliente independiente HTML5 + JS `fetch`. | Completada |
| **Fase 6: Pruebas, Cobertura y Documentación** | Suite JUnit 5 + Mockito con validación automática JaCoCo (>=80%), limpieza de código, `.gitignore` y manuales técnico, de usuario y de proyecto en `/docs`. | Completada |
