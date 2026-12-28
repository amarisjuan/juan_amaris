# Decisiones

Registro de decisiones de producto con efecto legal. Más recientes arriba.
Formato: fecha, decisión, razón, consulta relacionada, quién la confirmó.

- **2026-12-28 — Política de datos publicada y casilla de autorización.** Se usa el borrador de Argenis (versión 1.0) con
  responsable "Nidal Inmuebles", domicilio Medellín, Antioquia, y correo nidalinmuebles@gmail.com. El usuario prefirió no
  publicar cédula ni dirección física por ahora. **Pendiente:** completar nombre del responsable, teléfono y dirección
  (Decreto 1377 de 2013, art. 13) y revisión de abogado. **Confirmó:** el usuario (fundador).

- **2026-12-28 — Hosting: Railway.** Plan Hobby (unos US$5 al mes, que incluyen US$5 de consumo; se puede poner límite
  de gasto). Se publica desde GitHub con el `Dockerfile` de `juan_amaris/inmobiliaria`, disco permanente en `/datos` y
  candado temporal (`APP_ACCESO_CLAVE`) hasta tener la política de datos y la revisión de JDoor. Se empieza con el
  crédito de prueba. **Confirmó:** el usuario (fundador).

- **2026-12-28 — Dominio nidalinmuebles.com comprado en Spaceship.** US$9.68 el primer año (renueva cerca de US$10.68),
  renovación automática y privacidad WHOIS incluidas; sin productos adicionales. **Confirmó:** el usuario (fundador).

- **2026-12-28 — Ingresar y registrarse con Google.**
  Gratis (solo openid, email y profile). Solo se aceptan correos verificados por Google; si ya hay una cuenta con ese
  correo se une una sola vez; otra cuenta de Google con el mismo correo se rechaza; cuentas y correos bloqueados no entran.
  Las cuentas nuevas completan celular y apellidos. De Google se guarda correo, nombre, apellido e identificador; no la foto.
  **Pendiente:** revisión de JDoor del flujo y de Argenis sobre el aviso de datos (política de privacidad, requisito de
  Google para abrirlo al público). **Confirmó:** el usuario (fundador).

- **2026-11-10 — Zona aproximada definitiva: 300 m (deja sin efecto la de 200 m).** El usuario volvió a 300 m, el
  mínimo recomendado por Argenis para ciudad (consulta 001). Desplazamiento del centro: 80 a 220 m.
  **Confirmó:** el usuario (fundador).

- **2026-11-10 — Zona aproximada del inmueble a 200 m (reemplaza la de 300 m del mismo día).** El usuario la pidió
  más pequeña (propuso 100 m y luego aceptó 200 m). **Está por debajo de lo que recomendó Argenis** (300 a 500 m,
  consulta 001): es más fácil adivinar la casa. Desplazamiento del centro: 50 a 140 m. **Pendiente:** que Argenis
  revise el riesgo y si hace falta compensarlo (por ejemplo, 300 m en municipios pequeños).
  **Confirmó:** el usuario (fundador), informado del riesgo.

- **2026-11-10 — Zona aproximada del inmueble de 400 m a 300 m.** El usuario la pidió más pequeña; 300 m es el mínimo
  que Argenis recomendó para ciudad en la consulta 001 (300 a 500 m), así que no se baja más. Desplazamiento del
  centro: 80 a 220 m. Las zonas antiguas que quedaban fuera de rango se recalculan al arrancar.
  **Consulta:** `consultas/001-direccion-exacta-de-los-inmuebles.md`. **Confirmó:** el usuario (fundador).

- **2026-11-10 — Seguridad del ingreso y actualización de dependencias (recomendaciones de JDoor).**
  Spring Boot 3.5.6 a 3.5.16 y Tomcat 10.1.61 (fallas conocidas en Thymeleaf, Spring Security y Tomcat). Recuperación de
  contraseña por correo con Brevo. Límite de 5 intentos fallidos por cuenta y 30 por IP en 15 min, sesión que se cierra a
  los 30 min sin uso, cookie HttpOnly y SameSite=Lax (Secure en producción), contraseñas de 8 a 64 caracteres sin
  contraseñas comunes ni el propio correo.
  **Razón:** informe de preparación de JDoor (`jdoor/.tmp/preparacion_web.md`), OWASP ASVS y NIST 800-63B.
  **Pendiente:** migrar a Spring Boot 4 (la rama 3.5 ya no recibe arreglos gratuitos), revisión completa de JDoor y
  consulta a Argenis sobre el plazo para reportar incidentes a la SIC. **Confirmó:** el usuario (fundador).

- **2026-11-06 — Nombre público "Laura M.", reportes confidenciales, bloqueo por correo y cédula, aviso antiestafa.**
  **Razón:** prevenir estafas y suplantaciones sin exponer datos de más (Ley 1581 art. 4) ni repetir acusaciones sin pruebas (C.P. art. 222); el anunciante puede responder (Constitución art. 29).
  **Consulta:** `consultas/003-nombre-del-anunciante-reportes-y-avisos-antiestafa.md`. **Confirmó:** el usuario (fundador), siguiendo la recomendación de Argenis.

- **2026-11-06 — Construir primero el panel de administración y el registro de anunciantes; Argenis revisa después.**
  **Razón:** el usuario prioriza terminar la página web. Para reducir el riesgo mientras tanto, se construyó con privacidad desde el diseño (sin IP ni identificación en las estadísticas, registro visible solo para administradores).
  **Consulta:** `consultas/002-estadisticas-de-visitas-y-acceso-a-los-datos.md` (abierta, pendiente). **Confirmó:** el usuario (fundador).
- **2026-11-06 — El registro privado de anunciantes (art. 53, Ley 1480) solo lo ven los administradores.** Obligatorio antes de publicar inmuebles. **Confirmó:** el usuario.

- **2026-11-06 — No publicar la dirección exacta de los inmuebles.** Se muestra ciudad, barrio y una zona aproximada de 400 m; las coordenadas exactas no salen del servidor; se bloquean direcciones en los textos y se quitan los metadatos GPS de las fotos.
  **Razón:** proteger dónde viven personas identificables (muchas, estudiantes) y cumplir los principios de circulación restringida y seguridad de la Ley 1581 de 2012 (art. 4 lit. f y g). Riesgo pasa de alto a bajo según Argenis.
  **Consulta:** `consultas/001-direccion-exacta-de-los-inmuebles.md`. **Confirmó:** el usuario (fundador).


## 2026-12-28 — Base de datos de producción: PostgreSQL en Railway
Se eligió PostgreSQL de Railway (no Supabase): misma red privada, sin pausas, un proveedor menos para la Ley 1581, costo dentro del plan. El portal la usa con `DATABASE_URL`. Confirmado por el usuario.
