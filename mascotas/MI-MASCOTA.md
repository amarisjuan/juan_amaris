# Toby

> La ficha de mi mascota. Toby es mi perro de verdad, convertido en mascota animada
> estilo anime chibi.

## Quién es

Toby es un perrito color crema, con las orejas caídas un poco más oscuras, una mancha
blanca que le baja por la frente hasta el hocico, nariz negra y casi siempre la lengua
afuera. Es juguetón, leal y tranquilo. Me acompaña mientras estudio: me saluda, me
recuerda tomar agua y estirarme, y me cuida durante el pomodoro.

## Sus caras

| Estado | Cuándo pasa | Cómo se ve |
|---|---|---|
| normal | casi siempre | ojos grandes de anime con brillos, lengua afuera jadeando |
| `feliz` | cuando lo toco o despierta | ojitos `^ ^`, destellos, menea la cola rapidito y mueve las orejas |
| `arrastrada` | mientras lo muevo con el mouse | ojos redondos de susto, boca en O, gota de sudor y las orejas aletean |
| `concentrada` | mientras corre el pomodoro 🍅 | banda roja en la frente, cejas decididas y la lengüita de lado |
| `dormida` | cuando duerme 🌙 | ojos cerrados y una pompa en la nariz que se infla y se desinfla |

## Lo que sabe hacer

| Función | Qué hace | Cómo compruebo que funciona |
|---|---|---|
| Pomodoro | 25 minutos de concentración, con la cuenta en el título de la pestaña | `index.html?minutos=0.2`, pulso 🍅 y a los 12 segundos me avisa |
| Flotar | lo saca a una ventanita encima de las demás (Chrome, Edge, Firefox reciente) | pulso 🪟 Flotar y Toby queda en una ventanita |
| Colita (`funciones/colita.js`) | movimientos de perro: menea la cola, jadea, aletea las orejas e infla la pompa al dormir | lo toco: la cola se mueve rápido; lo arrastro: las orejas aletean; 🌙 Dormir: la pompa crece y se achica |

## Sus stickers

En `stickers/` está su hoja de 15 stickers estilo anime, hecha con el mismo dibujo de
`personaje/personaje.js` y con las reglas del prompt del taller (5 × 3, fondo blanco,
contorno oscuro grueso, sin texto, sin marcos):

![Hoja de stickers de Toby](stickers/hoja-stickers-toby.png)

| Archivo | Para qué |
|---|---|
| `stickers/hoja-stickers-toby.png` | la hoja completa, 5 columnas × 3 filas |
| `stickers/png/` | cada sticker suelto, 512 × 512, fondo transparente |
| `stickers/webp/` | los mismos en WebP, el formato de los stickers de WhatsApp |
| `stickers/toby-animado.webp` y `.gif` | Toby meneando la cola y parpadeando |
| `stickers/hoja-stickers.html` | la hoja dibujada en vivo: ábrela con doble clic |
| `stickers/PROMPT-STICKERS.md` | el prompt para pedirle la hoja a una IA de imágenes |

Los 15: 1 saluda con la patita · 2 feliz · 3 curioso, con la cabeza ladeada ·
4 concentrado en su portátil · 5 asustado · 6 dormido con gorro · 7 tomando agua ·
8 con su hueso · 9 enamorado · 10 ojitos de cachorro · 11 enojado de mentiritas ·
12 llorando a mares · 13 guiño · 14 ¡lo logró! con medalla · 15 jugando con su pelota.

## Sus pruebas

[pendiente] Toby todavía no tiene una regla propia con su prueba (bloque 4 del taller,
receta 7). Por ahora `pruebas.html` corre las pruebas de ejemplo y `node --test` revisa
que el personaje esté completo y que `funciones/colita.js` esté cargado en `index.html`.

## Lo que mi IA hizo mal

<!-- Esta sección la escribo yo. -->

## Cómo abrirla

Doble clic en `index.html`. Para ver las pruebas, doble clic en `pruebas.html`. Para
revisar el personaje y sus caras, doble clic en `diagnostico.html`.
