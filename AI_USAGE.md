# AI_USAGE.md — Registro de uso de inteligencia artificial

Registro cronológico de cada herramienta o modelo de IA usado en CampusTech Hub: qué se le pidió, qué archivos intervino y cómo lo validó el equipo.

Regla del equipo: todo código generado o sugerido por IA se revisa, se prueba y se explica por quien lo commitea. Los commits se hacen manualmente.

## Resumen por integrantes

| Integrante | Rama | Uso de IA | Estado del registro |
|---|---|---|---|
| Sergio | `feat/sergio` | HTML/CSS (generación principal), `ui.js`, mentoría | Completo hasta 2026-12-03 |
| Eidan | `feat/eidan` | Tutoría del backend, borrador y corrección de los módulos JS de talleres e inscripciones | Completo, falta el prompt de la Entrada 2 |
| Adriana | `feat/adriana` | Tutoría paso a paso del módulo de usuarios y login, revisión de código, Git y pruebas | Completo hasta 2026-12-04 |
| Santiago | `feat/santiago` | ChatGPT: tutoría de Spring Security, JWT, generación asistida de `api.js`, pruebas automatizadas y documentación | Completo hasta 2026-12-04 |
---

## Sergio

### Entrada 1 — HTML y CSS del frontend (uso principal de IA)

- **Fecha:** 2026-12-02
- **Herramienta / modelo:** Claude (Sonnet 5.5), como agente de código
- **Para qué:** generar la parte visual del frontend (`index.html` y los estilos CSS). Fue el uso principal de IA de Sergio.
- **Archivos intervenidos:**
  - `frontend/index.html`
  - `frontend/styles.css`
  - `frontend/css/variables.css`, `base.css`, `layout.css`, `components.css`, `sections.css`, `responsive.css`, `utilities.css`, `forms.css`
  - `frontend/assets/logo.svg`, `frontend/assets/favicon.svg`
  - `frontend/IDS.md` (lista de ids)
- **Commits asociados (hechos a mano por Sergio):** `176b139`, `5a8b86c`, `a67775b`, `48e3ad9`, `1cfc786`, `ecf15a9`, `4524618`.
- **Cómo se trabajó:** en 7 fases pequeñas, con una pausa y un commit manual al final de cada una (fundamentos, layout y componentes, login y navbar, catálogo e inscripciones, gestión de talleres, gestión de usuarios y responsive, documentación de ids).
- **Restricciones que se le dieron al agente:** sin comandos de Git que escriban, sin metadatos ni atribuciones, solo HTML5/CSS3 puros, sin JavaScript, sin archivos fuera de `frontend/`.
- **Validaciones:**
  - El prompt le pidió al agente comprobar que cada id obligatorio existe una sola vez, que no hay `style="` ni scripts inline, que las 4 pestañas tienen `data-section` y `data-role` correctos, que los `@import` apuntan a archivos existentes y que no hay metadatos de autor.
  - Sergio revisó el HTML resultante contra la lista de ids acordada con el equipo y confirmó que coinciden.
  - Los ids en inglés se informan al equipo en `frontend/IDS.md`, porque los módulos JS de los demás dependen de ellos.

**Prompt usado (completo):**

```
Eres un desarrollador frontend senior que escribe código MUY SIMPLE y didáctico, pensado para que un estudiante que apenas está aprendiendo HTML y CSS lo entienda leyéndolo. Vas a crear la parte visual (HTML + CSS) de "CampusTech Hub", una plataforma de talleres y mentorías técnicas de un entorno académico. Todo va dentro de la carpeta frontend/ del repositorio.

REGLAS DE GIT Y METADATOS (prioridad máxima)
- NO ejecutes NINGÚN comando de Git que modifique o sincronice el repositorio: nada de git add, commit, push, pull, fetch, merge, rebase, checkout, switch, branch, stash, reset, tag ni similares. Los commits los hago yo, a mano.
- Solo puedes usar Git en modo lectura si lo necesitas (git status, git diff, git log).
- NO agregues metadatos ni atribuciones de ningún tipo: ni líneas "Co-Authored-By", ni "Generated with…", ni enlaces de sesión, ni comentarios del tipo "generado por IA", ni autor/fecha/versión en los archivos.
- En el <head> del HTML pon solo lo necesario: charset, viewport, title, favicon y la hoja de estilos. Sin <meta name="author">, <meta name="generator"> ni similares.
- NO crees ni edites README.md, AI_USAGE.md, .gitignore ni ningún archivo fuera de frontend/.
- No instales dependencias ni crees package.json.

FLUJO DE TRABAJO: PAUSAS POR FUNCIONALIDAD (prioridad máxima)
Trabaja en FASES pequeñas. Al terminar cada fase DETENTE y espera mi mensaje "continúa" antes de pasar a la siguiente. No avances por tu cuenta.

Antes de la Fase 1: muéstrame el árbol de archivos que vas a crear (lista corta) y espera mi "ok".

En cada pausa responde SIEMPRE con este formato breve:
1. Qué se hizo: 2 o 3 líneas.
2. Archivos creados o modificados: lista.
3. Cómo revisarlo: qué abrir (por ejemplo index.html con Live Server) y qué mirar.
4. Commit recomendado:
   - Mensaje en una sola línea, en español, en imperativo, máximo 72 caracteres, con prefijo feat:, fix:, refactor: o docs:
   - Archivos que conviene incluir, escritos como texto para que yo los copie (por ejemplo: git add frontend/css/variables.css). Es solo una sugerencia: NO la ejecutes.
   - Sin Co-Authored-By ni ninguna línea extra de atribución.
5. Pregunta final: "¿Continúo con la Fase X?"

Si yo te pido un cambio después de una pausa, hazlo y vuelve a darme el punto 4 con el commit actualizado (normalmente un commit tipo fix: o refactor:).

FASES
- Fase 1 · Fundamentos: carpeta frontend/, todos los archivos de css/ creados (los que aún no se usan llevan solo el comentario de cabecera), css/variables.css completo, css/base.css completo, styles.css con los @import, assets/logo.svg y assets/favicon.svg.
  Commit sugerido: feat: agrega variables de diseño y estilos base del frontend
- Fase 2 · Layout y componentes: css/layout.css y css/components.css (botones, tarjetas, badges de estado, barra de cupos, tabla, formularios, alertas, modal, estados vacío y carga).
  Commit sugerido: feat: agrega layout y componentes reutilizables
- Fase 3 · Login, alertas y barra de navegación: index.html con el <head>, skip-link, #alert-container, #navbar, #login-section y los <script defer> al final; sus estilos en css/sections.css.
  Commit sugerido: feat: agrega vista de login y barra de navegación
- Fase 4 · Catálogo y mis inscripciones: #catalog-section (filtros y lista) y #my-enrollments-section, con sus estilos.
  Commit sugerido: feat: agrega vistas de catálogo y mis inscripciones
- Fase 5 · Gestión de talleres: #admin-workshops-section con el formulario, la lista y #attendees-modal, con sus estilos.
  Commit sugerido: feat: agrega gestión de talleres y modal de inscritos
- Fase 6 · Gestión de usuarios y responsive: #admin-users-section, el <footer> y css/responsive.css (640px y 1024px).
  Commit sugerido: feat: agrega gestión de usuarios y ajustes responsive
- Fase 7 · Documentación de ids y verificación: frontend/IDS.md y la VERIFICACIÓN completa (abajo). Si la verificación encuentra errores, corrígelos y propón un commit fix: aparte.
  Commit sugerido: docs: agrega lista de ids del frontend

REGLAS GENERALES
- HTML5 + CSS3 puros. Sin frameworks, sin CDN (ni fuentes ni íconos externos), sin JavaScript inline, sin estilos inline (nada de style="...").
- NO crees ni modifiques archivos .js: los escriben otros compañeros. Solo enlázalos en index.html.
- Todo texto visible para el usuario en ESPAÑOL. Todos los ids, clases, atributos name y data-* en INGLÉS (kebab-case).
- SPA simple: una sola página; las secciones se muestran/ocultan con la clase .hidden (display:none). Al inicio solo #login-section es visible (el resto lleva .hidden); el JS hará lo demás.
- Responsive (móvil primero) y accesible: <label> asociado a cada campo, contraste suficiente, foco visible, un enlace "Saltar al contenido", aria-live en #alert-container, aria-current="page" en la pestaña activa (lo cambia el JS), aria-label en los botones que solo tienen ícono.

REGLAS DE "CÓDIGO PARA ESTUDIANTE" (muy importante)
- Comentarios en español al inicio de cada archivo (qué hace) y antes de cada bloque, con este formato: /* === Botones === */
- Un selector por regla, sin anidar. Prefiere clases (.card) sobre selectores largos. Nada de !important.
- Prohibido: preprocesadores, @layer, container queries, :has(), :is(), :where(), nesting CSS, calc() complicados, animaciones largas.
- Permitido: variables CSS (con comentario que explique qué son), flexbox, grid con auto-fill/minmax, transition simple, @media (min-width) solo con 2 puntos: 640px y 1024px.
- Nombres de clases descriptivos y cortos. Una clase = una idea.
- Máximo ~150 líneas por archivo CSS.

ESTRUCTURA DE ARCHIVOS A CREAR
frontend/
  index.html
  styles.css            → SOLO contiene líneas @import de los archivos de css/ (en este orden)
  IDS.md                → tabla con todos los ids/clases/data-* para los otros compañeros
  css/
    variables.css       → colores, espacios, radios, sombras, tipografía (:root)
    base.css            → reset mínimo, body, títulos, enlaces, .hidden, foco visible, .skip-link
    layout.css          → #alert-container, #navbar, contenedor principal, .card-grid, .form-grid
    components.css      → .btn*, .card*, .badge*, .progress, .table, .alert*, campos de formulario, modal
    sections.css        → estilos propios de login, catálogo (filtros), panel admin, usuarios
    responsive.css      → los @media (640px y 1024px)
  assets/
    logo.svg            → logo sencillo y ORIGINAL (por ejemplo un birrete o un chip estilizado) en verde azulado
    favicon.svg
  (la carpeta js/ la crean los compañeros; no la crees)

ESTRUCTURA DE index.html
- <head>: charset, viewport, title "CampusTech Hub", favicon, <link rel="stylesheet" href="styles.css">.
- <body> con las secciones en este orden, cada una precedida por un comentario <!-- ===== NOMBRE ===== -->:
  skip-link → #alert-container → #navbar → <main> con #login-section, #catalog-section, #my-enrollments-section, #admin-workshops-section (incluye #attendees-modal), #admin-users-section → <footer> sencillo.
- Al final del body, con defer y en este orden: js/api.js, js/ui.js, js/auth.js, js/workshops.js, js/enrollments.js, js/admin-workshops.js, js/admin-users.js.

IDS Y ESTRUCTURA OBLIGATORIOS (exactos, no los cambies)
#alert-container: zona fija arriba para alertas. Clases .alert, .alert-error, .alert-success, .alert-warning.

#navbar (oculta con .hidden hasta iniciar sesión): #nav-user-name, #nav-user-role (badge), botón #logout-button ("Cerrar sesión") y pestañas <button class="nav-tab" data-section="..." data-role="...">:
- "Catálogo"             data-section="catalog-section"          data-role="ALL"
- "Mis inscripciones"    data-section="my-enrollments-section"   data-role="USER"
- "Gestión de talleres"  data-section="admin-workshops-section"  data-role="ADMIN"
- "Gestión de usuarios"  data-section="admin-users-section"      data-role="ADMIN"

#login-section: <form id="login-form"> con #login-email (type=email), #login-password (type=password), botón submit "Iniciar sesión" y <p id="login-error" class="form-error hidden">.

#catalog-section: filtros #filter-status (select: opción vacía "Todos los estados" + SCHEDULED "Programado", IN_PROGRESS "En curso", FINISHED "Finalizado", CANCELLED "Cancelado"), #filter-category (input texto, placeholder "Categoría o tecnología"), botones #filter-apply "Filtrar" y #filter-clear "Limpiar". Resultados: <div id="workshop-list" class="card-grid"></div> (vacío).

#my-enrollments-section: <div id="enrollment-list" class="card-grid"></div> (vacío).

#admin-workshops-section:
- <form id="workshop-form" class="form-grid"> con: input hidden #workshop-id, #workshop-title (texto), #workshop-description (textarea, maxlength=500), #workshop-mentor (texto), #workshop-category (texto), #workshop-starts-at (datetime-local), #workshop-max-capacity (number, min=1), botón submit #workshop-submit "Guardar taller" y botón #workshop-cancel-edit "Cancelar edición" (con .hidden por defecto). Los atributos name son: title, description, mentor, category, startsAt, maxCapacity.
- <div id="admin-workshop-list"></div> (vacío; el JS dibuja una tabla o tarjetas con acciones editar, cambiar estado y ver inscritos).
- #attendees-modal (role="dialog", aria-modal="true", aria-labelledby="attendees-title", con .hidden): título #attendees-title, <ul id="attendees-list"></ul>, botón #attendees-close "Cerrar".

#admin-users-section:
- <form id="user-form" class="form-grid"> con #user-name, #user-email (email), #user-password (password, minlength=12, con pista visible "Mínimo 12 caracteres"), #user-role (select: USER "Participante", ADMIN "Administrador"), botón submit "Registrar usuario". Los name son: name, email, password, role.
- <div id="user-list"></div> (vacío).

CLASES REUTILIZABLES QUE EL JS VA A USAR (defínelas todas en CSS)
.card, .card-title, .card-meta, .card-actions, .btn, .btn-primary, .btn-secondary, .btn-danger, .btn:disabled, .badge, .badge-scheduled, .badge-in-progress, .badge-finished, .badge-cancelled, .progress (barra de cupos: dentro lleva un hijo .progress-bar cuyo ancho pone el JS desde su código), .table, .form-grid, .form-error, .hidden, .nav-tab y .nav-tab.active.
Extras útiles: .empty-state (mensaje "no hay datos"), .loading (estado de carga simple), .table-wrapper (scroll horizontal en móvil), .modal-backdrop.

DISEÑO VISUAL (que se vea profesional, pero simple de leer)
- Paleta sobria, verde azulado (teal) como color principal. Define en variables.css: --color-primary, --color-primary-dark, --color-primary-light, --color-bg, --color-surface, --color-text, --color-text-muted, --color-border, --color-success, --color-warning, --color-danger. Escala de espacios (--space-1 … --space-6), radios (--radius-sm/md/lg) y 2 sombras (--shadow-sm, --shadow-md).
- Tipografía: pila de fuentes del sistema (system-ui, -apple-system, "Segoe UI", Roboto, sans-serif). Títulos con peso 700, texto base 16px, interlineado 1.5.
- Colores de estado (badge): Programado = azul suave, En curso = verde, Finalizado = gris, Cancelado = rojo suave. Fondo claro + texto oscuro del mismo tono (buen contraste).
- Barra de cupos: fondo gris claro, relleno teal; agrega .progress-bar-warning (ámbar) y .progress-bar-full (rojo) para cuando quedan pocos cupos o está lleno.
- Login: tarjeta centrada con logo, título, sombra suave; en escritorio, panel dividido (izquierda un bloque teal con el nombre y un lema corto, derecha el formulario).
- Navbar: pegajosa arriba (sticky), fondo blanco con sombra sutil; pestañas con subrayado teal en la activa; en móvil las pestañas hacen scroll horizontal.
- Tarjetas: borde sutil, esquinas redondeadas, hover con ligera elevación (transition de 0.2s). Grid con repeat(auto-fill, minmax(280px, 1fr)).
- Botones: altura cómoda (mín. 40px), estados hover, :focus-visible con anillo teal visible y :disabled atenuado.
- Campos: borde claro, foco con borde teal y anillo, mensaje .form-error en rojo con buen contraste.
- Modal: fondo oscuro translúcido, caja blanca centrada, máximo 480px.
- Alertas: caja fija arriba al centro, con borde izquierdo de color según tipo.
- @media (prefers-reduced-motion: reduce) para quitar transiciones.
- Textos de ejemplo en el HTML solo en títulos de sección y etiquetas; nunca datos inventados dentro de los contenedores que llena el JS.

IDS.md (Fase 7)
Tabla en español con columnas: Sección | Elemento | id / clase | Quién lo usa (api.js, ui.js, auth.js, workshops.js, enrollments.js, admin-workshops.js, admin-users.js). Al final, una lista de las clases reutilizables y para qué sirve cada una.

VERIFICACIÓN (Fase 7; muéstrame el resultado)
1. Comprueba con grep o un script que CADA id de este prompt existe exactamente una vez en index.html y que no hay style=" ni <script> con código inline.
2. Comprueba que las 4 pestañas tienen el data-section y data-role correctos.
3. Comprueba que todo @import de styles.css apunta a un archivo existente.
4. Comprueba que no quedó ningún comentario o meta con autor, generador, fecha o atribución en los archivos.
5. Si tienes navegador disponible, abre index.html y revisa a 375px, 768px y 1280px. Si quitas .hidden temporalmente para ver una sección, déjala exactamente como estaba.
6. Confirma que no usaste nada de la lista prohibida y que NO ejecutaste comandos de Git que escriban.

CIERRE
Al terminar la Fase 7 entrega solo: el árbol final de archivos, el resultado de la verificación y cualquier decisión que yo deba conocer. Deja todo sin commitear.
```



### Entrada 2 — `ui.js`

- **Fecha:** 2026-12-03
- **Herramienta / modelo:** Claude Code (Sonnet 5.5)
- **Para qué:** apoyo para escribir las utilidades de interfaz (alertas, barra de navegación, cierre de sesión y navegación por rol).
- **Prompt (resumen):** Sergio pidió continuar con el siguiente paso de su plan. Antes de escribir el archivo se revisaron `auth.js`, `admin-users.js`, `index.html` y el `api.js` de Santiago para alinear los nombres y el contrato de errores.
- **Archivos intervenidos:** `frontend/js/ui.js`
- **Commit asociado (hecho a mano por Sergio):** `722fa0a`
- **Validaciones:**
  - Se comprobó que los ids y las clases usados existen en `index.html`.
  - Se comprobó que `showError` usa `error.status`, `error.message` y `error.errors`, tal como los lanza `apiFetch`.
  - Prueba manual en navegador (login, navbar por rol, alertas, cierre de sesión): **[completar]**

### Entrada 3 — Mentoría y desbloqueo

- **Herramienta / modelo:** Claude (Sonnet 5.5)
- **Para qué:** pedir pistas, explicaciones conceptuales y revisión de la lógica paso a paso, en lugar de pedir el código completo, cuando algo no salía.
- **Archivos intervenidos:** ninguno directamente. Las explicaciones se aplicaron al código que Sergio escribió y entiende.
- **Validación:** Sergio explica por sí mismo cada parte que commitea.

### Entrada 4 — Correcciones del checklist (BL-07 y BL-08)

- **Fecha:** 2026-12-04
- **Herramienta / modelo:** Claude Code (Sonnet 5.5)
- **Para qué:** revisar el checklist de pendientes y aplicar los puntos de Sergio: handlers 405, 415 y 409 en `GlobalExceptionHandler` con sus pruebas, y ajustes del README.
- **Archivos intervenidos:** `GlobalExceptionHandler.java`, `GlobalExceptionHandlerTest.java`, `README.md`, `backend/gradlew` (permiso de ejecución)
- **Validaciones:** **[completar: resultado de `./gradlew test`]**

---

## Eidan

### Entrada 1 — Tutoría del backend

- **Fecha:** 2026-11-30 a 2026-12-03
- **Herramienta / modelo:** Claude (app de Claude)
- **Para qué:** obtener las rúbricas paso a paso, pedir explicaciones de conceptos (JPA, bloqueo pesimista, `@PreAuthorize`, Mockito) y recibir revisión del código que Eidan escribió.
- **Archivos intervenidos:** entidades, repositorios, servicios, DTOs y controladores de talleres e inscripciones, pruebas y `database/schema.sql`.
- **Validaciones:** compiló el proyecto, ejecutó `./gradlew test` con resultado en verde y probó los endpoints en Swagger.

### Entrada 2 — Borrador de los módulos JS

- **Fecha:** 2026-12-03
- **Herramienta / modelo:** Claude
- **Para qué:** generar un primer borrador de `workshops.js`, `enrollments.js` y `admin-workshops.js` a partir de una lista de requisitos.
- **Prompt:** **[completar: pegar el prompt o la lista de requisitos usada]**
- **Archivos intervenidos:** `frontend/js/workshops.js`, `frontend/js/enrollments.js`, `frontend/js/admin-workshops.js`
- **Validaciones:** el borrador se revisó con Claude (Entrada 3).

### Entrada 3 — Revisión y corrección del frontend

- **Fecha:** 2026-12-04
- **Herramienta / modelo:** Claude
- **Para qué:** revisar los tres archivos JS. Claude corrigió cuatro problemas: la lista de inscripciones no se pintaba, el modal usaba `showModal()` sobre un `div`, había una carga de datos antes del login y los errores no se mostraban.
- **Archivos intervenidos:** `frontend/js/workshops.js`, `frontend/js/enrollments.js`, `frontend/js/admin-workshops.js`
- **Validaciones:** prueba con el HTML real y un backend simulado, y prueba manual en Live Server como USER y como ADMIN.

## Adriana

### Entrada 1 — Planeación y flujo de Git

- **Fecha:** 2026-11-30 y 2026-12-01
- **Herramienta / modelo:** Claude (Opus 5.5), app de Claude
- **Para qué:** entender el enunciado y la rúbrica, revisar la división del trabajo y aprender el flujo de ramas y Pull Requests.
- **Prompt (resumen):** "Mira el proyecto y ayúdame a entender qué me toca a mí", "hice el PR a main en vez de develop, ¿cómo lo arreglo?".
- **Archivos intervenidos:** ninguno directamente.
- **Validaciones:** creé la rama `feat/adriana` desde `develop` y la subí. Corregí el PR #1, que había ido a `main` por error, devolviendo `main` al commit inicial `ed8ca20`, y abrí el PR correcto hacia `develop`.

### Entrada 2 — Tutoría del módulo de usuarios (backend)

- **Fecha:** 2026-11-30 a 2026-12-02
- **Herramienta / modelo:** Claude (Opus 5.5), app de Claude, con acceso de lectura a mi carpeta del proyecto para revisar lo que yo escribía
- **Para qué:** construir el módulo paso a paso, una clase a la vez, siguiendo el estilo del proyecto `todolist` del profesor y de mi proyecto anterior (Blushbar). Claude explicaba cada concepto, daba la estructura o el fragmento de código y revisaba lo que yo escribía. También me hizo ejercicios de completar código y preguntas para comprobar que entendía.
- **Prompt (resumen):** "Explícame qué es un passwordHash", "¿qué hace el AuthenticationManager?", "¿qué es Bearer y por qué va en la respuesta del login?".
- **Archivos intervenidos:**
  - `model/Role.java`, `model/User.java`
  - `repository/UserRepository.java`
  - `dto/UserRequest.java`, `dto/UserResponse.java`, `dto/LoginRequest.java`, `dto/LoginResponse.java`
  - `service/UserService.java`, `service/AuthService.java`
  - `controller/UserController.java`, `controller/AuthController.java`
  - `config/DataInitializer.java` y las propiedades `app.admin.*` en `application.properties` y `application-example.properties`
- **Correcciones que Claude señaló en mi código:** `package` escrito con mayúscula y el valor `ROLE` en lugar de `USER` en el enum; `@Size(min = 12)` copiado por error en el email del `UserRequest`; los DTOs cruzados en la firma de `login` (`UserRequest` en lugar de `LoginRequest`); un paréntesis de más en `DataInitializer`.
- **Validaciones:**
  - Revisé y entendí cada clase antes de commitearla; los commits los hice yo, uno por clase.
  - Resolví a mano el conflicto de `application.properties` al traer `develop` (se conservaron las líneas de JWT de Santiago y las del admin inicial).

### Entrada 3 — Frontend: `auth.js` y `admin-users.js`

- **Fecha:** 2026-12-02 a 2026-12-04
- **Herramienta / modelo:** Claude (Opus 5.5), app de Claude
- **Para qué:** escribir paso a paso el login y la gestión de usuarios en JavaScript, repasando `fetch`, `async/await`, `localStorage` y `try/catch`.
- **Prompt (resumen):** "Explícame cada línea, no recuerdo bien JavaScript", "mi profe dijo que `innerHTML` es mala práctica, ¿cómo lo hago bien?".
- **Archivos intervenidos:** `frontend/js/auth.js`, `frontend/js/admin-users.js`
- **Decisiones:** la tabla de usuarios se arma con `createElement` y `textContent` en lugar de `innerHTML`, para evitar XSS. El 2026-12-04, por recomendación de Sergio, el login termina con `startSession()` y los errores se muestran con `showError()` de `ui.js`.
- **Validaciones:** los nombres guardados en `localStorage` (`"token"` y `"user"`) y el uso de `apiFetch` se acordaron con Santiago y Sergio.


### Entrada 4 — Pruebas unitarias

- **Fecha:** 2026-12-03 y 2026-12-04
- **Herramienta / modelo:** Claude (Opus 5.5), app de Claude
- **Para qué:** aprender qué es una prueba unitaria, qué son JUnit y Mockito, y escribir las pruebas del `UserService`.
- **Archivos intervenidos:** `backend/src/test/java/com/campustech/hub/service/UserServiceTest.java`
- **Validaciones:** ejecuté las pruebas en IntelliJ y pasaron (3 pruebas, 0 fallos): email repetido, creación con contraseña encriptada y email normalizado, y listado de usuarios.

## Santiago

## Santiago

### Entrada 1 — Tutoría y desarrollo del backend

- **Fecha:** 2026-11-30 a 2026-12-04
- **Herramienta / modelo:** ChatGPT (OpenAI).
- **Para qué:** recibir orientación paso a paso para implementar la seguridad del backend, utilizando como referencia los proyectos trabajados anteriormente en clase. Se solicitaron explicaciones de conceptos como Spring Security, BCrypt, JWT, filtros de autenticación, CORS, CSRF y permisos por roles.
- **Cómo se trabajó:** ChatGPT indicaba qué archivos crear, qué conceptos consultar. Santiago escribía el código y posteriormente solicitaba una revisión. Cuando existían dificultades específicas, se solicitaba una excepción para recibir fragmentos de código y explicaciones de su funcionamiento.
- **Archivos intervenidos:**
  - `SecurityConfig.java`
  - `CustomUserDetailsService.java`
  - `JwtService.java`
  - `JwtAuthenticationFilter.java`

### Entrada 2 — Generación asistida de `api.js`

- **Fecha:** 2026-12-03
- **Herramienta / modelo:** ChatGPT (OpenAI).
- **Para qué:** implementar un cliente HTTP centralizado que permitiera la comunicación entre el frontend y el backend utilizando JavaScript puro.
- **Prompt (resumen):** solicitar orientación y, posteriormente, excepciones para obtener el código de las diferentes partes de la función `apiFetch`, incluyendo el envío de peticiones, el manejo de tokens JWT y el tratamiento de errores HTTP.
- **Archivos intervenidos:** `frontend/js/api.js`.
- **Commit asociado:** `71d0d9e`.
- **Cómo se trabajó:** este fue el archivo principal de implementación con ayuda de ChatGPT, mediante diferentes fragmentos solicitados durante el desarrollo. Santiago incorporó los fragmentos, revisó su funcionamiento y realizó las pruebas correspondientes.
- **Funcionalidades implementadas:**
  - Configuración de la URL base del backend.
  - Envío de peticiones HTTP mediante `fetch`.
  - Obtención del JWT desde `localStorage`.
  - Incorporación automática del encabezado Authorization.
  - Manejo de errores HTTP 401 y 403.
  - Eliminación de los datos de autenticación ante sesiones inválidas.
  - Procesamiento de respuestas JSON y respuestas sin contenido.

### Entrada 3 — Pruebas automatizadas del backend

- **Fecha:** 2026-12-03 a 2026-12-04
- **Herramienta / modelo:** ChatGPT (OpenAI).
- **Para qué:** aprender a implementar pruebas automatizadas utilizando JUnit, MockMvc y Spring Security Test.
- **Prompt (resumen):** solicitar una guía paso a paso para configurar un entorno de pruebas independiente, simular peticiones HTTP y comprobar las restricciones de acceso según los roles del sistema.
- **Archivos intervenidos:**
  - `backend/src/test/java/com/campustech/hub/security/SecurityRulesTest.java`
  - `backend/src/test/resources/application-test.properties`
- **Commits asociados:** `6f665ba`, `c08d34c`.
- **Cómo se trabajó:** Santiago implementó las pruebas siguiendo las explicaciones de ChatGPT. Se solicitaron fragmentos de código en situaciones específicas, especialmente para corregir las peticiones POST que requerían un cuerpo JSON válido.

### Entrada 4 — Colección de pruebas con Postman

- **Fecha:** 2026-12-03 a 2026-12-04
- **Herramienta / modelo:** ChatGPT (OpenAI).
- **Para qué:** configurar una colección de pruebas de integración que permitiera verificar automáticamente el funcionamiento de la autenticación, la gestión de usuarios y las reglas de seguridad de la API.
- **Prompt (resumen):** solicitar instrucciones para configurar peticiones HTTP, variables de colección, autenticación Bearer Token y scripts de JavaScript en las secciones Before request y After response.
- **Archivos intervenidos:**
  - `postman/CampusTech-Hub.postman_collection.json`
  - `.gitignore`
- **Commit asociado:** `b72c0ed`.
- **Cómo se trabajó:** Santiago creó y configuró manualmente las peticiones en Postman. ChatGPT proporcionó explicaciones y scripts para automatizar las comprobaciones, guardar los JWT y validar las respuestas del backend.

### Entrada 5 — Documentación, revisión e integración

- **Fecha:** 2026-12-04
- **Herramienta / modelo:** ChatGPT (OpenAI).
- **Para qué:** complementar la documentación del proyecto, revisar la configuración de seguridad y facilitar la ejecución de las pruebas por parte de los demás integrantes.
- **Prompt (resumen):** solicitar una revisión de la estructura del proyecto, el README, la configuración JWT y la colección Postman, identificando los cambios necesarios sin duplicar la documentación creada por el equipo.
- **Actividades realizadas:**
  - Documentación del entorno de pruebas.
  - Documentación de las variables de entorno.
  - Instrucciones para ejecutar JUnit y Postman.
  - Actualización de la estructura del repositorio.
  - Corrección de la descripción y configuración de JWT_SECRET en Base64.
  - Orientación para realizar commits, resolver conflictos, revisar Pull Requests y sincronizar ramas.
### Metodología general de uso de IA

ChatGPT fue la única herramienta de inteligencia artificial utilizada por Santiago durante el desarrollo del proyecto. Su uso estuvo enfocado principalmente en la tutoría, la resolución de dudas, la revisión de código y el aprendizaje de conceptos de programación.

Se estableció desde el inicio que la IA no debía proporcionar código completo automáticamente, sino orientar el desarrollo paso a paso. Se realizaron excepciones cuando existían dificultades específicas, especialmente durante la implementación de `api.js`, algunos fragmentos de Java y los scripts de pruebas de Postman.

La creación de archivos, incorporación del código, configuración del entorno local, ejecución de las pruebas, commits, push y merges fueron realizados manualmente por Santiago. El código sugerido por la IA fue revisado y probado antes de integrarse al repositorio.