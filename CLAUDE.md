# Contexto del repositorio

Responder siempre en español. El dueño del proyecto está en Colombia.

**Nada de emojis** en el sitio (ni en plantillas, textos o mapas). Usar los íconos SVG de la marca y
la paleta corporativa (Azul Puerto `#0B4A6F` + Ámbar Arena `#E9A23B`). Ver `juan_amaris/inmobiliaria/MARCA.md`.

## Proyectos
- `juan_amaris/inmobiliaria/` → **proyecto principal**: portal inmobiliario (Spring Boot 3.5, Java 21, Thymeleaf, JPA).
- `juan_amaris/inventario/` → proyecto anterior de inventario (no tocar salvo que se pida).
- `legal/` → espacio de trabajo de **Argenis**, el agente legal (`.claude/agents/argenis.md`).
  Sus reglas propias están en `legal/CLAUDE.md`. Todo lo legal se le delega a él.
- `juan/` → espacio de trabajo de **Juan**, desarrollador y fundador (`.claude/agents/juan.md`).
  Sus reglas propias están en `juan/CLAUDE.md`. Desarrollo del portal y decisiones de producto.
- `jdoor/` → espacio de trabajo de **JDoor**, ciberseguridad senior (`.claude/agents/jdoor.md`).
  Sus reglas propias están en `jdoor/CLAUDE.md`. Revisa la seguridad del portal y reporta hallazgos en
  `coordinacion/seguridad/`; Juan los corrige. Solo prueba en `localhost`.

## Idea de negocio (decidida)
Inmobiliaria propia en Colombia donde **las personas suben sus inmuebles y otras los buscan**.
Nicho fuerte: **vivienda para estudiantes cerca a universidades**.
Monetización prevista: anuncios destacados (sobre todo en temporada de matrículas: ene-feb y jul-ago),
sello de "verificado", comisión por arriendo cerrado, planes para inmobiliarias/constructoras,
alianzas con oficinas de bienestar universitario.

## Lo que ya está hecho (inmobiliaria)
- Registro/login (correo + celular colombiano), contraseñas BCrypt, CSRF.
- **Recuperar contraseña por correo** (`/recuperar`, `/restablecer`, `RecuperacionService`): enlace de un solo uso,
  30 min, máx. 3 por hora, solo se guarda el hash SHA-256, misma respuesta exista o no la cuenta, al cambiarla se cierran
  las demás sesiones (`SesionBloqueada`) y llega un aviso. Correos por **Brevo** (SMTP, `CorreoService`, plantillas en
  `templates/correo/`). Credenciales en `juan_amaris/inmobiliaria/.env` (ver `.env.example`, no se sube); sin ellas el
  enlace sale en la consola.
- **Continuar con Google** (OpenID Connect, `GoogleConfig`, `IngresoGoogleService`, `GoogleController`): solo aparece si hay
  `GOOGLE_CLIENT_ID`/`GOOGLE_CLIENT_SECRET` en el `.env`. Solo correos verificados por Google; une con la cuenta del mismo
  correo una vez (`Usuario.googleId`) y rechaza otra cuenta de Google; las cuentas nuevas completan celular y apellidos en
  `/completar-registro`. No se guarda la foto. Tras Google se inicia una sesión normal del portal (`SesionService`).
- **Política de datos y autorización** (Ley 1581/2012, Decreto 1377/2013): página `/politica-de-datos` (generada del borrador
  de Argenis, versión 1.0, responsable "Nidal Inmuebles", Medellín, `nidalinmuebles@gmail.com`), casilla obligatoria en
  `/registro` y `/completar-registro` (`AutorizacionDatos`), prueba en `Usuario` (fecha, versión, canal, hash del texto; sin IP).
  Cuentas sin autorización vigente van a `/autorizacion` (`SesionBloqueada`). Si cambia el texto, subir `VERSION`.
- **Seguridad del ingreso** (JDoor; informe 001 solo local, no se sube): en `prod` la IP real sale de la derecha de
  `X-Forwarded-For` (`forward-headers-strategy=native`); el panel muestra "Su IP vista por el portal" para comprobarlo. máx. 5 intentos fallidos por cuenta y 30 por IP en 15 min (`IntentosIngreso`, en memoria),
  sesión de 30 min guardada en la base (Spring Session JDBC, tablas `SPRING_SESSION*`: no se cierra al publicar una versión;
  las pruebas MockMvc la excluyen), cookie HttpOnly/SameSite=Lax (`APP_COOKIE_SEGURA=true` en producción), contraseñas 8-64 sin las
  comunes de `datos/contrasenas_comunes.txt` (`ValidadorContrasena`). Spring Boot 3.5.16 + Tomcat 10.1.61.
- Publicar, editar, pausar y eliminar inmuebles con hasta 10 fotos (máx. 20 inmuebles por cuenta, salvo ADMIN). Fotos en `uploads/`
  o, si hay variables `FOTOS_S3_*` (bucket compatible con S3: Railway Buckets, R2, AWS), en la nube bajo `fotos/`
  (`AlmacenFotosService`; al arrancar copia las del disco que falten). Las sirve `FotosController` en `/fotos/{uuid}.ext`.
- Búsqueda pública con filtros (operación, ciudad, tipo, barrio, precio, habitaciones, estrato),
  orden y paginación.
- Detalle con contacto por WhatsApp (+57) y llamada.
- Estudiantes: catálogo de 29 universidades (`config/CatalogoUniversidades.java`, con coordenadas
  aproximadas), universidad cercana, minutos a pie, amoblado, servicios incluidos, página `/estudiantes`.
- Mapas con Leaflet (webjar) + OpenStreetMap: en `/estudiantes`, búsqueda, detalle y formulario
  (clic para ubicar; minutos a pie calculados solos).
- Reglas de la vivienda (convivencia, mascotas, visitas, fumar, horario) con filtros; solo en arriendos.
- Tablero "Busco compañero de cuarto" en `/companeros` (contacto solo con sesión iniciada, máx. 3 por usuario).
- **Privacidad de la ubicación** (decisión 2026-11-06, `coordinacion/consultas/001`): no se publica la dirección
  exacta; el mapa muestra una zona de 300 m guardada (mínimo recomendado por Argenis; no bajar) (`UbicacionPrivadaService`), minutos y distancias redondeados,
  direcciones bloqueadas en los textos (`DetectorDirecciones`) y fotos sin EXIF/GPS (`LimpiadorMetadatos`).
- **Registro privado de anunciantes** (Ley 1480 art. 53): documento y dirección de notificaciones, obligatorio antes
  de publicar (`/mi-registro`); solo visible en `/admin/anunciantes`.
- **Panel del administrador** (`/admin`, rol ADMIN): visitas, visitantes aproximados, contactos (los botones pasan por
  `/contacto/...`), inmuebles más y menos contactados, búsquedas sin resultados; se actualiza solo cada 15 s (`static/js/panel-vivo.js`). Conteos diarios sin IP
  (`ActividadService`). Consulta 002 a Argenis pendiente.
- **Nombre público** "Laura M." (`Usuario.getNombrePublico()`; nunca `nombre` en vistas públicas) y perfil público
  `/anunciantes/{id}`. **Reportes** confidenciales (`/reportar`, umbral 3 cuentas graves en 30 días oculta en revisión),
  **bloqueos** por correo y cédula (`/admin/reportes`, `/admin/bloqueos`), **aviso antiestafa** antes de WhatsApp o llamada
  y página `/seguridad` (consulta 003).
- **Datos oficiales** en `juan_amaris/inmobiliaria/src/main/resources/datos/`: `municipios.csv` (1.103 municipios,
  DIVIPOLA/MinSalud) e `instituciones.csv` (361 instituciones activas, SNIES/MEN, en 82 municipios). Se regeneran con
  `juan/execution/importar_datos_oficiales.mjs`. Al arrancar, `ImportadorUniversidades` agrega las que falten sin duplicar
  las ya catalogadas (`CatalogoUniversidades`). Las nuevas usan el centro del municipio como ubicación (aproximada).
- **Selectores encadenados** (`static/js/geo.js`): primero la ciudad; la universidad solo muestra las de esa ciudad;
  los barrios se sugieren de `barrios` (se aprenden de las publicaciones). La universidad de un inmueble debe estar
  en la misma ciudad (`PublicacionController.validarUbicacion`).
- **Pendiente:** barrios oficiales por ciudad (la fuente OpenStreetMap/Overpass no está permitida en el entorno actual).
- Base H2 en archivo por defecto (`./data`); perfil `mysql` opcional. **PostgreSQL**: si existe la variable `DATABASE_URL`
  (formato `postgresql://usuario:clave@host:puerto/base`, la de Railway), `config/BaseDatosRailway` la convierte a JDBC y el
  portal usa esa base (probado con PostgreSQL 16). Las fotos siguen en el volumen `/datos/uploads`.
- Panel `/admin/usuarios`: lista de cuentas con buscador (nombre, correo, celular), solo ADMIN.
- **Mi cuenta** (`/mi-cuenta`, `MiCuentaController`): ver y actualizar nombres, apellidos y celular, cambiar contraseña (cierra las otras
  sesiones). Menú desplegable con el nombre público arriba a la derecha (`CuentaActual` pone `cuentaActual` en las vistas).
  Ingreso y registro con panel de marca (`accesoMarca`). **Eliminar mi cuenta** (`EliminacionCuentaService`): pide escribir
  ELIMINAR (+ contraseña si no es cuenta de Google); borra inmuebles, fotos, compañeros y tokens y anonimiza el usuario
  (`eliminadaEn`, bloqueado); conserva prueba de autorización, registro de anunciante y reportes según la política. El ADMIN no puede.
- **Guardados (favoritos)**: botón "Guardar" en el detalle, página `/guardados` (máx. 100, solo inmuebles visibles;
  `Favorito`, `FavoritoService`). Al eliminar un inmueble o una cuenta se borran sus favoritos. 
- **Alertas por correo** (`/alertas`, `AlertaService`, `AutorizacionAlertas`): ciudad obligatoria + universidad, operación,
  tipo y precio máximo opcionales; máx. 5 por cuenta; cada hora (minuto 7) se revisan y a cada alerta le llega máx. 1 correo
  cada 24 h (`correo/alerta.html`). Autorización APARTE y opcional (texto ALERTAS-1, prueba en `Usuario.alertas*`, sin IP);
  borrar la última alerta, "dejar de recibir todas", el enlace del correo (`/alertas/baja`, GET muestra botón y POST borra; el
  token cambia en cada correo, solo se guarda su hash) o eliminar la cuenta revocan. Botón "Avísame de nuevos así" en la búsqueda.
- **Política de datos 1.1** (2026-12-29, alertas). `AutorizacionDatos.VERSION=1.1`, `VIGENTES={1.0,1.1}` (quien aceptó la 1.0
  no acepta de nuevo); aviso con "Entendido" en la cabecera (`Usuario.avisoPoliticaVisto`). Fuentes en `legal/datos` y `legal/plantillas`.
- **Rediseño (2027-01-02, en curso):** inicio y `/companeros` listos; faltan estudiantes, detalle, ingreso, mis inmuebles y el resto.
  Fuente Plus Jakarta Sans en `static/fonts`. Dibujos propios `img/barrio.svg` e `img/casa-compartida.svg`. Buscador con etiquetas
  (`.buscador`, `js/filtros.js`: filtros activos que se quitan con un clic); con filtros la portada se compacta (`buscando`). El mapa de
  resultados está oculto hasta tocar "Ver mapa" (el dueño no lo quiso fijo) y los círculos de zona solo salen al abrir una tarjeta.
  **Modo oscuro** (`js/tema.js`, `data-tema` en `<html>`, recuerda en localStorage): en CSS usar `--superficie`, `--titulo`, `--enlace`,
  `--texto-2`, `--borde-fuerte`; `--marca-900` y `--blanco` solo para fondos de marca y texto sobre ellos. `antiestafaCorta` en los listados; el aviso completo sigue junto al contacto. Sin degradados ni portadas centradas.
- **Generador de contratos de vivienda** (`/contratos`, paquete `contrato/`, 2027-01-02): formulario de 9 pasos, vista previa con marca de agua y
  PDF (OpenPDF) con cláusulas, firmas e inventario. **Cerrado**: `CONTRATOS_ABIERTO=false`, solo lo ve el ADMIN, que genera sin pago para probar.
  Precio $35.000 (`app.contratos.precio`). Plantilla y preguntas de Argenis en `resources/datos/contratos/` (`vivienda-1.md` y
  `formulario-vivienda-1.json`): si cambia el texto, crear versión nueva y cambiar `CalculoContrato.VERSION`. Textos aceptados en
  `AvisosContrato` (prueba con hash, sin IP). Lo que escribe la persona entra siempre como texto. Borradores: 7 días; contenido: 30 días
  después de generado. El IPC (`CONTRATOS_IPC`) se actualiza cada enero. **Antes de abrir:** forma de pago, datos del vendedor (nombre, NIT,
  dirección, teléfono), política 1.2, términos, abogado y contador.
- Datos demo: usuario `admin@inmobiliaria.co` / `admin123` (cambiar antes de producción).

## Comandos
```bash
cd juan_amaris/inmobiliaria
./mvnw spring-boot:run   # http://localhost:8080
./mvnw test              # 70 pruebas con MockMvc
```

## Cuidado (errores ya vistos)
- En `<script th:inline="javascript">` no escribir `[[` en JavaScript normal: Thymeleaf lo toma
  como expresión. Separar con espacio: `[ [a, b], [c, d] ]`.
- Los `@EntityGraph` deben incluir todas las relaciones que use la vista (`open-in-view=false`).
- Columnas `boolean` nuevas en entidades existentes necesitan `@ColumnDefault`, si no, la base
  existente no se actualiza (`ddl-auto=update` falla con "NULL not allowed").
- `hibernate.validator.apply_to_ddl=false`: las validaciones no se vuelven NOT NULL en la base (si no, agregar
  columnas a tablas con datos falla). Las cuentas viejas se completan con migraciones (`config/Migracion*`).
- Al modificar un usuario cargado en el controlador, recargarlo dentro de la transacción del servicio (si no, no se guarda).
- **Nunca** enviar `inmueble.getLatitud()/getLongitud()` a una vista pública: usar `PuntoMapa.zona(...)`.
- El serializador de JavaScript de Thymeleaf escapa `/` como `\/` (ej. `\/inmuebles\/3`): tenerlo en cuenta en pruebas.
- Rutas públicas nuevas (estáticos, páginas) hay que agregarlas en `config/SeguridadConfig.java`.

## Próximos pasos sugeridos
1. Alertas por correo/WhatsApp (los favoritos ya están).
2. Anuncios destacados pagos (pasarela: Wompi, ePayco o Mercado Pago).
3. Verificación de propietarios.
4. Producción: fotos en la nube (Cloudinary/S3), proveedor de mapas (MapTiler/Stadia),
   política de tratamiento de datos (Ley 1581 de 2012) y hosting.

## Dominio
- **nidalinmuebles.com** comprado en **Spaceship** el 2026-12-28 (1 año, renovación automática, privacidad WHOIS incluida).
  Hosting decidido: **Railway** (`Dockerfile`, `railway.json`, perfil `prod`, volumen en `/datos`, candado `APP_ACCESO_CLAVE`,
  primer admin con `APP_ADMIN_EMAIL`/`APP_ADMIN_CLAVE`).
  **En línea desde el 2026-12-28** en https://nidalinmuebles.com (CNAME `@` → Railway, con candado privado mientras no se
  abra al público). También responde en juanamaris-production.up.railway.app.
  Brevo: dominio autenticado (DKIM, DMARC, subdominio de marca `em`). En Railway los correos salen por la **API HTTPS**
  (`BREVO_API_KEY`, acceso restringido a "Emails transaccionales"); Railway bloquea SMTP en Trial/Hobby.
  **La clave de Brevo vence el 2027-12-28** (o tras 90 días sin uso): renovarla antes.
  **Base de datos en producción: PostgreSQL de Railway** (US East, variable `DATABASE_URL=${{Postgres.DATABASE_URL}}`,
  red privada) desde el 2026-12-28; el volumen `/datos` guarda las fotos y la H2 vieja como respaldo.
  Pendiente: pasar juan_amaris a US East (la base ya está ahí), `www`, respaldos automáticos de Postgres. Antes de quitar el candado: revisar la política publicada.
  **Términos y condiciones:** borrador de Argenis en `legal/.tmp/terminos_condiciones.md` (responsable "Nidal Inmuebles",
  empresa sin NIT aún; plazos aceptados). Se publican después: faltan fecha de vigencia, NIT, dirección, teléfono y el
  procedimiento del art. 53 (abogado). Luego: página `/terminos`, casilla en registro y enlace en el pie.
  Pendiente legal: nombre del responsable (persona natural o empresa), teléfono y dirección física en la política
  (Decreto 1377 art. 13), revisión de abogado, eliminar cuenta desde "Mi cuenta", acuerdos DPA con Railway y Brevo.
