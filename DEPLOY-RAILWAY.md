# 🚂 Guía paso-a-paso: Desplegar MicroInternships en Railway

> Tiempo estimado: **15 minutos** (la mayor parte es esperar el build).
>
> Esta guía es para que tú, Gustavo, hagas el deploy real con tus propias
> capturas. Sigue cada paso en orden.

---

## ✅ Antes de empezar — verifica esto en tu máquina

```bash
cd ruta/a/microinternships-java

# 1. ¿Compila localmente con Maven?
mvn clean package -DskipTests
# Debe terminar con BUILD SUCCESS y un .jar en target/

# 2. ¿La imagen Docker se construye?
docker build -t microinternships:local .
docker images | grep microinternships
# Debe aparecer la imagen con tamaño < 300 MB

# 3. ¿El stack completo levanta con Compose?
docker compose up -d --build
docker compose ps
# Ambos servicios (app y db) deben estar Up/healthy

# 4. ¿Responde el healthcheck?
curl http://localhost:8080/actuator/health
# → {"status":"UP",...}

# 5. ¿Apaga todo cuando hayas verificado?
docker compose down
```

### 📸 Capturas para guardar de esta fase (Checkpoint 2)
- Terminal mostrando `docker compose ps` con ambos servicios en `Up`/`healthy`
- Terminal con `curl localhost:8080/actuator/health` → `{"status":"UP"}`
- Navegador en `http://localhost:8080/login` mostrando la pantalla de login
- Navegador en `http://localhost:8080/swagger-ui.html` mostrando los endpoints

---

## 🔁 PASO 1 — Subir todo a GitHub

```bash
cd microinternships-java
git init
git remote add origin https://github.com/GaoaCorp/Ordo-ez-post1-u12_web.git

# Asegúrate de tener un .gitignore (o que se haya quedado intacto el que tengas).
# Si no tienes, crea uno con esto:
cat > .gitignore <<'EOF'
target/
.idea/
*.iml
.DS_Store
.mvn/wrapper/maven-wrapper.jar
*.log
EOF

# Primer commit: Dockerfile + dockerignore
git add Dockerfile .dockerignore .gitignore
git commit -m "feat(docker): agregar Dockerfile multi-stage y .dockerignore"

# Segundo commit: docker-compose + perfil prod
git add docker-compose.yml src/main/resources/application-prod.properties pom.xml
git commit -m "feat(deploy): configurar docker-compose con PostgreSQL y perfil prod"

# Tercer commit: ajustes Railway + README
git add README.md DEPLOY-RAILWAY.md
git commit -m "docs(deploy): documentar despliegue en Railway"

# Cuarto commit: el resto del código (si es la primera vez que subes)
git add .
git commit -m "feat: código fuente completo de la aplicación"

git branch -M main
git push -u origin main
```

> 💡 La rúbrica pide mínimo 3 commits descriptivos. Con los pasos de arriba
> tienes 4. ✅

---

## 🚂 PASO 2 — Crear el proyecto en Railway

1. Ir a **[railway.app](https://railway.app)** → *Login with GitHub*.
2. Click en **+ New Project** → **Deploy from GitHub repo**.
3. Si es la primera vez, autorizar Railway para ver tus repos.
4. Seleccionar **`Ordo-ez-post1-u12_web`**.
5. Railway detecta el `Dockerfile` y arranca el build automáticamente.
6. Esperar el primer build. **No te asustes si la primera vez falla** — falta la
   base de datos. Sigue al paso 3.

### 📸 Captura sugerida
- Panel de Railway con el proyecto creado y el build en progreso.

---

## 🐘 PASO 3 — Agregar PostgreSQL

1. En el panel del proyecto, click en **+ New** (botón arriba a la derecha).
2. Seleccionar **Database** → **Add PostgreSQL**.
3. Railway aprovisiona la BD en ~30 segundos. Verás un nuevo "service" llamado
   **Postgres** al lado de tu app.
4. Click sobre el servicio **Postgres** → pestaña **Variables**.
5. Verás variables como `PGHOST`, `PGPORT`, `PGDATABASE`, `PGUSER`, `PGPASSWORD`,
   `DATABASE_URL`. No las copies — las vamos a referenciar.

### 📸 Captura sugerida
- Panel con los dos servicios (app + Postgres) lado a lado.

---

## ⚙️ PASO 4 — Configurar variables de entorno de la app

1. Click sobre el servicio de tu **app** (no Postgres) → pestaña **Variables**.
2. Click en **+ New Variable** y agregar **una por una**:

   | Nombre | Valor |
   |---|---|
   | `SPRING_PROFILES_ACTIVE` | `prod` |
   | `PGHOST` | `${{Postgres.PGHOST}}` |
   | `PGPORT` | `${{Postgres.PGPORT}}` |
   | `PGDATABASE` | `${{Postgres.PGDATABASE}}` |
   | `PGUSER` | `${{Postgres.PGUSER}}` |
   | `PGPASSWORD` | `${{Postgres.PGPASSWORD}}` |
   | `APP_SECURITY_REMEMBER_ME_KEY` | `clave-secreta-railway-microinternships-2026` |
   | `APP_MAIL_ENABLED` | `false` |

   > ⚠️ Las referencias `${{Postgres.PGHOST}}` se autocompletarán en Railway —
   > debes elegirlas del dropdown que aparece cuando empiezas a escribir `${`.

3. Después de guardar las variables, Railway **re-construye automáticamente**.
   Esta vez el build debe ser exitoso. Espera ~3-5 minutos.

### 📸 Capturas sugeridas
- Panel de Variables con todas las variables configuradas.
- Logs del deploy mostrando `Started MicroInternshipsApplication in X.XXX seconds`.

---

## 🌐 PASO 5 — Generar dominio público

1. En el servicio de la app → **Settings** → bajar a la sección **Networking**.
2. Click en **Generate Domain**.
3. Railway genera una URL como `https://ordo-ez-post1-u12-web-production.up.railway.app`.
4. Copia esa URL.

### 📸 Captura sugerida
- Panel Settings → Networking mostrando la URL generada.

---

## ✅ PASO 6 — Verificar que TODO funciona

Abre una terminal y reemplaza `TU-URL` por la que te dio Railway:

```bash
# 1. Healthcheck (debe retornar UP)
curl https://TU-URL.up.railway.app/actuator/health

# 2. Login web — abrir en navegador
# https://TU-URL.up.railway.app/login
# Usuario: admin@demo.com   Contraseña: admin123

# 3. API REST — listar usuarios (3 endpoints requeridos)
curl -u admin@demo.com:admin123 https://TU-URL.up.railway.app/api/users
curl -u admin@demo.com:admin123 https://TU-URL.up.railway.app/api/roles
curl -u admin@demo.com:admin123 https://TU-URL.up.railway.app/api/notifications

# 4. Documentación Swagger — abrir en navegador
# https://TU-URL.up.railway.app/swagger-ui.html
```

### 📸 Capturas requeridas (Checkpoint 3 — esto es lo que evalúan)
1. **Healthcheck público funcionando** — terminal con `curl .../actuator/health` o navegador en esa URL
2. **Login web** — pantalla de login cargada en tu dominio de Railway
3. **Dashboard logueado** — `/` después de hacer login con admin@demo.com
4. **3 endpoints REST funcionando** (esta es la clave de la rúbrica):
   - `/api/users` → JSON con los 3 usuarios demo
   - `/api/roles` → JSON con ADMIN, STUDENT, PUBLISHER
   - `/api/notifications` → JSON con tu notificación de login
5. **Swagger UI** en `/swagger-ui.html` desde el dominio de Railway
6. **Panel de Railway** mostrando ambos servicios en verde (Active)
7. **Logs de Railway** mostrando que la app arrancó sin errores

---

## 🆘 Si algo falla en Railway — troubleshooting

### El build falla en la fase Maven
Mira los logs en el panel de Railway. Causas comunes:
- Falta de memoria en build → en `Settings` → `Build` aumentar memoria.
- Algún test corre y falla → ya pusimos `-DskipTests`, no debería pasar.

### La app arranca pero no conecta a la BD
- Verificar que las variables `PG*` apunten al servicio Postgres con la
  sintaxis `${{Postgres.PGHOST}}` (NO copy-paste del valor literal).
- En los logs verás `Connection refused` o `password authentication failed`.

### "403 Forbidden" al llamar /api/users
- Estás llamando sin autenticación. Usa `-u admin@demo.com:admin123`.

### "302 Found" redirige a /login
- Eso es porque pediste un endpoint web (no `/api/**`) sin estar logueado.
  Para la API usa `/api/...` con HTTP Basic.

### Healthcheck retorna 503
- La BD aún no conectó. Espera 30-60s y reintenta. Si persiste, revisa logs.

---

## 📄 Para el informe PDF (entregable)

El informe debe contener:
- **URL pública** de la aplicación en Railway.
- **Capturas de pantalla** del panel de Railway, del healthcheck y de mínimo
  3 endpoints REST funcionando (sugerencia: los 4 del Paso 6).
- **Descripción del proceso** de configuración de variables de entorno
  (puedes copy-pastear el paso 4 de esta guía y adjuntarlo).
- **Enlace al repositorio** GitHub: `https://github.com/GaoaCorp/Ordo-ez-post1-u12_web`.

> 💡 Sugerencia: usa **Word** o **Google Docs**, pega las capturas con
> descripciones cortas debajo, y exporta a PDF al final.

---

## ✨ Resumen de URLs para tu informe

Una vez desplegado, completá estos campos:

```
URL Railway:        https://_______________________.up.railway.app
Login web:          https://_______________________.up.railway.app/login
Healthcheck:        https://_______________________.up.railway.app/actuator/health
API Swagger:        https://_______________________.up.railway.app/swagger-ui.html
Repositorio GitHub: https://github.com/GaoaCorp/Ordo-ez-post1-u12_web

Credenciales demo:
  admin@demo.com / admin123       (rol ADMIN)
  student@demo.com / student123   (rol STUDENT)
  publisher@demo.com / publisher123 (rol PUBLISHER)
```

¡Listo! 🎓
