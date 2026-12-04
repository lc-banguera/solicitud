# Nexo · Gestión de solicitudes

Aplicación web para que un administrador revise solicitudes de certificados (laboral, ingresos, estudios, notas, paz y salvo, prácticas), las **apruebe** o **rechace** con motivo, y deje todo registrado. Spring Boot 4 · Java 21 · Thymeleaf · JPA · MariaDB (o PostgreSQL).

Implementa el caso de uso **Aprobar / Rechazar solicitud** (Equipo 5):

| Caso de uso | Dónde está |
|---|---|
| 1–2. Acceder al módulo y ver solicitudes pendientes | `/` (pestaña *Pendientes*, de la más antigua a la más nueva) |
| 3–4. Seleccionar una solicitud y ver el detalle completo | `/solicitudes/{id}` |
| 5. Elegir *Aprobar* o *Rechazar* | Botones de la tarjeta *Tu decisión* |
| 6. Solicitar confirmación (y el motivo si se rechaza) | Diálogo de confirmación |
| 3a. Rechazar sin motivo → error y se pide el motivo | Validado en el navegador **y** en el servidor |
| 7–8. Confirmar y mostrar mensaje de éxito | Aviso al volver a la bandeja |
| Postcondición: estado, fecha, aprobador y motivo registrados; solicitante notificado | Entidad `Solicitud` + `NotificacionService` (correo) |

## Ejecutar en local

Necesitas Java 21 y Docker.

```bash
docker compose up -d mariadb     # base de datos
./gradlew bootRun                # Windows: .\gradlew.bat bootRun
```

Abre <http://localhost:8080>. La primera vez crea las tablas y carga **23 solicitudes de prueba** (10 pendientes, 8 aprobadas, 5 rechazadas con motivo).

Para probar todo dentro de Docker (app + base de datos):

```bash
docker compose --profile app up --build
```

Abre <http://localhost:8080>.

Pruebas: `./gradlew test` (las pruebas de contexto necesitan la base de datos encendida).

## Datos de prueba

- Se cargan solo si la tabla está vacía. Las fechas son relativas al arranque, así la bandeja siempre se ve viva.
- Los correos usan `@example.com` (dominio reservado), así que aunque configures SMTP no le escribes a nadie real.
- `SEED_DATA=false` los desactiva. `SEED_RESET=true` borra todo y los recarga en cada arranque (útil para una demo pública: después de que alguien decida solicitudes, basta reiniciar).

## Variables de entorno

| Variable | Para qué | Valor por defecto |
|---|---|---|
| `DB_URL` | URL JDBC. `jdbc:mariadb://…` o `jdbc:postgresql://…?sslmode=require` | MariaDB local |
| `DB_USERNAME` / `DB_PASSWORD` | Credenciales | `solicitudes` |
| `PORT` | Puerto HTTP | `8080` (`80` en la imagen Docker) |
| `APP_ADMIN` | Nombre que se guarda como responsable de la decisión | `Administrador` |
| `SEED_DATA` / `SEED_RESET` | Datos de prueba | `true` / `false` |
| `DDL_AUTO` | `update`, `validate` o `none` | `update` |
| `SPRING_MAIL_HOST`, `SPRING_MAIL_PORT`, `SPRING_MAIL_USERNAME`, `SPRING_MAIL_PASSWORD` | SMTP para avisar al solicitante | sin definir |

Hay una plantilla en `.env.example`.

## Subir a GitHub

```bash
git init
git add .
git commit -m "Nexo: gestión de solicitudes"
git branch -M main
git remote add origin https://github.com/TU_USUARIO/solicitudes.git
git push -u origin main
```

El `.gitignore` ya excluye `build/`, `.gradle/`, `.env` y archivos del IDE. Al subir, GitHub Actions (`.github/workflows/ci.yml`) compila, corre las pruebas con una MariaDB de servicio y construye la imagen Docker.

## Desplegar

Spring Boot es una aplicación Java persistente, no una función de Node. Por eso se despliega como **contenedor** con el `Dockerfile` de la raíz, que funciona igual en cualquier plataforma. Sea cual sea, necesitas una **base de datos administrada** accesible desde internet.

### 1. Base de datos

- **PostgreSQL** (más opciones gratuitas, p. ej. Neon o Supabase): si te dan `postgresql://usuario:clave@host/base?sslmode=require`, configura
  `DB_URL=jdbc:postgresql://host/base?sslmode=require`, `DB_USERNAME=usuario`, `DB_PASSWORD=clave`. Quita parámetros extra como `channel_binding`.
- **MariaDB / MySQL**: `DB_URL=jdbc:mariadb://host:3306/base`. Si el proveedor exige TLS, añade `?sslMode=trust`.

El esquema se crea solo en el primer arranque (`DDL_AUTO=update`).

### 2. Vercel (Container runtime, beta)

1. Sube el proyecto a GitHub (sección anterior).
2. En Vercel: **Add New → Project** → importa el repositorio. Vercel detecta el `Dockerfile` de la raíz; si no elige el preset solo, en *Framework Preset* selecciona **Container**.
3. En *Environment Variables* agrega `DB_URL`, `DB_USERNAME` y `DB_PASSWORD`. No hace falta definir `PORT`: la imagen escucha en el 80, que es el puerto por defecto de Vercel.
4. **Deploy**. El build compila con Gradle dentro de la imagen y tarda unos minutos.

Ten en cuenta:

- El runtime de contenedores de Vercel está en **beta** (estado al 3 de diciembre de 2026; revisa la [documentación](https://vercel.com/docs/functions/runtimes/container)).
- Sin tráfico durante unos 5 minutos en producción, la instancia se apaga. La siguiente visita arranca la JVM de nuevo y la primera página puede tardar varios segundos.
- Las decisiones no dependen de la sesión del navegador (los avisos viajan en la URL), así que la app funciona bien aunque Vercel reparta las peticiones entre instancias.

### 3. Alternativa si Vercel te da problemas

El mismo `Dockerfile` sirve en Render, Railway, Fly.io o Google Cloud Run: crea un servicio desde el repositorio con *Docker* como entorno, define las mismas variables y usa `/salud` como ruta de comprobación de estado.

## Estructura

```
src/main/java/com/yoiner/solicitudes
  SolicitudController   rutas web (stateless: los avisos van en la URL)
  SolicitudService      reglas de negocio y transacción
  Solicitud / Estado    entidad y transición de estado
  Notificacion*         registro y envío del aviso por correo
  DatosIniciales        datos de prueba
  Formato               fechas relativas, iniciales, colores de avatar
src/main/resources
  templates/            Thymeleaf (fragments/layout.html comparte cabecera, iconos y pie)
  static/               CSS, JS y favicon
```

## Pendiente antes de usarlo en serio

- **Autenticación y autorización.** Hoy cualquiera con el enlace puede decidir solicitudes; el administrador es un nombre fijo (`APP_ADMIN`). Spring Security sería el siguiente paso.
- **Migraciones de esquema** (Flyway) en lugar de `ddl-auto=update`.
- Un formulario para que los solicitantes **registren** solicitudes (el caso de uso lo referencia como *Registrar solicitud*, que aún no está implementado).
