# Sistema de Gestión de Cafetería — Aroma & Código

Proyecto monolítico en **Jakarta EE 10 (JSF 4.0, JPA 3.1, CDI 4.0, JAX-RS 3.1)** con base de datos **MySQL 8.4**, servidor **Payara 6**, internacionalización (**ES / EN**), **API REST**, **Cliente REST independiente** y pruebas unitarias con **JUnit 5 + Mockito + JaCoCo**.

## Estructura del Repositorio

```text
cafeteria-app/
├── pom.xml                        # Configuración Maven, dependencias Jakarta EE 10 y JaCoCo (>= 80%)
├── .gitignore                     # Reglas limpias para Maven, IDEs y archivos sensibles
├── docs/                          # Documentación completa del proyecto
│   ├── MANUAL_TECNICO.md
│   ├── MANUAL_USUARIO.md
│   └── DOCUMENTACION_PROYECTO.md
├── infra/                         # Docker Compose (MySQL 8.4 + Payara 6), schema.sql, seed.sql y scripts
├── rest-client/                   # Cliente REST independiente (HTML5 + CSS3 + JS fetch)
└── src/
    ├── main/java/com/cafeteria/
    │   ├── entity/                # 6 Entidades JPA + Enums de dominio
    │   ├── pattern/               # Singleton, Strategy y Factory Method
    │   ├── repository/            # Patrón DAO / Repository (JPA)
    │   ├── rest/                  # Recursos JAX-RS (/api/productos, /api/pedidos), CORS y DTOs
    │   ├── security/              # PasswordService (BCrypt)
    │   ├── service/               # Lógica de negocio transaccional y reportes
    │   ├── validation/            # Validaciones de backend y BusinessException
    │   └── web/                   # Controladores MVC (JSF/CDI) e i18n (LocaleController)
    ├── main/resources/            # persistence.xml y messages_es / messages_en
    ├── main/webapp/               # Plantillas Facelets, vistas .xhtml y CSS
    └── test/java/com/cafeteria/   # Suite JUnit 5 + Mockito
```

## Inicio Rápido

1. **Compilar y verificar pruebas + cobertura (>= 80%):**
   ```powershell
   mvn clean verify
   ```
2. **Levantar MySQL 8.4 y Payara 6:**
   ```powershell
   cd infra
   Copy-Item .env.example .env
   docker compose up -d --build
   .\scripts\configure-payara.ps1
   .\scripts\deploy-app.ps1
   ```
3. **Abrir la aplicación:**
   - Web JSF: `http://localhost:8085/cafeteria-app/` (demo: `admin` / `password`)
   - API REST: `http://localhost:8085/cafeteria-app/api/productos`
   - Cliente REST: abrir `rest-client/index.html`
