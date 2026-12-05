/*
 * Colita: movimientos de perro para Toby.
 *
 * - Feliz (cuando lo tocas o despierta): menea la cola rapidito y mueve las orejas.
 * - Siempre: jadea suavecito con la lengua afuera.
 * - Mientras lo arrastras: las orejas aletean como si volara.
 * - Dormido: la pompa de la nariz se infla y se desinfla.
 *
 * Sólo agrega estilos para partes del dibujo con estas clases (personaje.js):
 * cola, oreja izq / oreja der, lengua, pompa. Si el dibujo no las tiene, no pasa
 * nada. Si tu sistema pide menos movimiento, mascota.css apaga estas animaciones.
 */
Mascota.agregarFuncion({
  nombre: "colita",
  iniciar(M) {
    const estilo = document.createElement("style");
    estilo.textContent = `
      /* La cola gira desde donde nace (abajo a la izquierda), no desde el centro. */
      .mascota .mueve.cola { transform-origin: 8% 92%; }
      .mascota.esta-feliz .mueve.cola { animation: toby-menear 0.16s ease-in-out infinite alternate; }

      .mascota .oreja { transform-box: fill-box; }
      .mascota .oreja.izq { transform-origin: 88% 10%; }
      .mascota .oreja.der { transform-origin: 12% 10%; }
      .mascota.esta-feliz .oreja.izq { animation: toby-oreja-izq 0.25s ease-in-out 4 alternate; }
      .mascota.esta-feliz .oreja.der { animation: toby-oreja-der 0.25s ease-in-out 4 alternate; }
      .mascota.esta-arrastrada .oreja.izq { animation: toby-aletea-izq 0.18s ease-in-out infinite alternate; }
      .mascota.esta-arrastrada .oreja.der { animation: toby-aletea-der 0.18s ease-in-out infinite alternate; }

      .mascota .lengua { transform-box: fill-box; transform-origin: 50% 0; animation: toby-jadeo 1.1s ease-in-out infinite; }

      .mascota .pompa { transform-box: fill-box; transform-origin: 0% 60%; animation: toby-pompa 3s ease-in-out infinite; }

      @keyframes toby-menear { from { transform: rotate(-14deg); } to { transform: rotate(14deg); } }
      @keyframes toby-oreja-izq { to { transform: rotate(12deg); } }
      @keyframes toby-oreja-der { to { transform: rotate(-12deg); } }
      @keyframes toby-aletea-izq { from { transform: rotate(18deg); } to { transform: rotate(38deg); } }
      @keyframes toby-aletea-der { from { transform: rotate(-18deg); } to { transform: rotate(-38deg); } }
      @keyframes toby-jadeo { 0%, 100% { transform: scaleY(1); } 50% { transform: scaleY(1.12); } }
      @keyframes toby-pompa { 0%, 100% { transform: scale(0.45); } 50% { transform: scale(1); } }
    `;
    document.head.append(estilo);
  },
});
