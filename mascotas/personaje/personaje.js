/*
 * personaje.js — TOBY, mi perro, convertido en mascota.
 *
 * Toby es un perrito color crema, con las orejas caídas un poco más oscuras, una
 * mancha blanca que le baja por la frente hasta el hocico, nariz negra y casi
 * siempre la lengua afuera. Dibujado en estilo anime chibi: cabeza grande, ojos
 * brillantes y mejillas sonrojadas.
 *
 * Reglas para que todo funcione (las revisa diagnostico.html y `node --test`):
 *   - nombre: cómo se llama.
 *   - frases: una lista por cada momento. Al menos una frase en cada uno.
 *   - dibujo.svg: el dibujo. Para que se anime necesita partes con estas clases:
 *        class="ojo"     → cada ojo (parpadea, se cierra al dormir)      OBLIGATORIO
 *        class="boca"    → la boca (se mueve cuando habla)               OBLIGATORIO
 *        class="cuerpo"  → el cuerpo (respira)                           recomendado
 *        class="mueve"   → algo que se mece: aquí, la cola               opcional
 *   - Caras: una parte con class="si-feliz" sólo se ve cuando está feliz; con
 *     class="no-feliz" se esconde en ese momento. Toby tiene las cuatro:
 *        feliz        → ojitos ^ ^ y destellos
 *        arrastrada   → ojos redondos de susto, boca en O y gota de sudor
 *        concentrada  → banda roja en la frente, cejas decididas y la lengüita de lado
 *        dormida      → ojos cerrados y una pompa en la nariz
 *   - Clases extra que usa funciones/colita.js para moverlo como perro:
 *        cola, oreja izq / oreja der, lengua, pompa.
 */
const PERSONAJE = {
  nombre: "Toby",
  descripcion: "Un perrito color crema, juguetón y leal, que te acompaña con la lengua afuera mientras estudias.",

  frases: {
    saludo: [
      "¡Guau! Llegaste, te estaba esperando.",
      "¡Hola! Ya tengo la cola lista para menearla.",
      "¿Trabajamos un rato? Yo me echo aquí a tu lado.",
      "¡Hola, hola! Hoy va a ser un buen día.",
    ],
    toque: [
      "¡Jeje, más cariñitos!",
      "¡Guau! Detrás de la oreja, por favor.",
      "Mi cola se mueve sola cuando me tocas.",
      "¿Eso fue una caricia? ¡Otra!",
      "¡Te regalo un lengüetazo!",
    ],
    ocio: [
      "¿Tomaste agua? Yo ya me tomé la mía.",
      "Estírate como yo: patitas adelante y aaah.",
      "Una pausa cortita y seguimos, ¿sí?",
      "Endereza la espalda, yo te cuido.",
      "Mira lejos un ratito para descansar los ojos.",
    ],
    dormir: [
      "Me echo un ratito... avísame si me necesitas.",
      "Zzz... soñando con huesitos.",
      "Voy a tomar una siestita perruna.",
    ],
    despertar: [
      "¡Guau! ¡Ya desperté!",
      "¿Ya volviste? ¡Qué alegría!",
      "Mmm... ¿me perdí de algo?",
    ],
    pomodoroInicio: [
      "25 minutos. Yo cuido la puerta, tú concéntrate.",
      "¡A trabajar! Me pongo mi banda de concentración.",
      "Modo concentración: ni un ladrido hasta el final.",
    ],
    pomodoroFin: [
      "¡Lo lograste! ¿Un paseíto de cinco minutos?",
      "¡Guau, guau! Terminaste. Te ganaste un premio.",
      "¡Bien hecho! Estira las patas... digo, las piernas.",
    ],
  },

  dibujo: {
    svg: `
<svg viewBox="0 0 200 200" xmlns="http://www.w3.org/2000/svg">
  <ellipse cx="100" cy="187" rx="66" ry="7" fill="#000" opacity="0.12"/>
  <g class="mueve cola">
    <path d="M144 166 C158 160 166 144 164 124 C163 116 171 113 174 121 C180 142 172 166 150 176 Z" fill="#E8C690" stroke="#5B3B24" stroke-width="3" stroke-linejoin="round"/>
  </g>
  <g class="cuerpo">
    <path d="M50 184 C42 156 60 124 100 122 C140 124 158 156 150 184 Z" fill="#E8C690" stroke="#5B3B24" stroke-width="3" stroke-linejoin="round"/>
    <path d="M78 182 C76 156 86 136 100 134 C114 136 124 156 122 182 Z" fill="#FBF3E2"/>
    <path d="M70 146 C68 160 68 172 70 180 C72 188 93 188 95 180 C96 170 95 158 93 146 Z" fill="#F6E6C6" stroke="#5B3B24" stroke-width="3" stroke-linejoin="round"/>
    <path d="M130 146 C132 160 132 172 130 180 C128 188 107 188 105 180 C104 170 105 158 107 146 Z" fill="#F6E6C6" stroke="#5B3B24" stroke-width="3" stroke-linejoin="round"/>
    <path d="M79 180 V185 M86 180 V185 M114 180 V185 M121 180 V185" stroke="#5B3B24" stroke-width="2" stroke-linecap="round"/>
    <path d="M100 32 C142 32 164 58 164 88 C164 118 140 138 100 138 C60 138 36 118 36 88 C36 58 58 32 100 32 Z" fill="#E8C690" stroke="#5B3B24" stroke-width="3"/>
    <path d="M100 42 C95 42 93 56 92 72 C91 84 88 92 86 98 L114 98 C112 92 109 84 108 72 C107 56 105 42 100 42 Z" fill="#FBF3E2"/>
    <ellipse cx="100" cy="116" rx="31" ry="20" fill="#FBF3E2"/>
    <path class="si-concentrada" d="M42 66 C58 46 142 46 158 66 L156 79 C140 61 60 61 44 79 Z" fill="#E5493D" stroke="#5B3B24" stroke-width="3" stroke-linejoin="round"/>
    <path class="oreja izq" d="M64 42 C46 36 26 48 23 72 C21 88 28 100 37 98 C46 96 50 84 56 72 C60 62 68 52 64 42 Z" fill="#C8955A" stroke="#5B3B24" stroke-width="3" stroke-linejoin="round"/>
    <path class="oreja der" d="M136 42 C154 36 174 48 177 72 C179 88 172 100 163 98 C154 96 150 84 144 72 C140 62 132 52 136 42 Z" fill="#C8955A" stroke="#5B3B24" stroke-width="3" stroke-linejoin="round"/>
  </g>
  <g class="si-concentrada" fill="#E5493D" stroke="#5B3B24" stroke-width="2.5" stroke-linejoin="round">
    <path d="M154 62 C166 56 174 60 186 52 L184 66 C174 70 166 68 156 68 Z"/>
    <path d="M154 68 C164 72 170 80 182 80 L176 90 C166 88 160 80 152 72 Z"/>
    <circle cx="151" cy="66" r="6"/>
  </g>
  <ellipse cx="56" cy="104" rx="9" ry="5.5" fill="#F59A9A" opacity="0.6"/>
  <ellipse cx="144" cy="104" rx="9" ry="5.5" fill="#F59A9A" opacity="0.6"/>
  <path d="M51 106 L54 101 M56 106 L59 101 M61 106 L64 101 M136 106 L139 101 M141 106 L144 101 M146 106 L149 101" stroke="#E0736F" stroke-width="1.5" stroke-linecap="round"/>
  <g class="ojo no-feliz no-arrastrada no-dormida">
    <ellipse cx="74" cy="82" rx="11" ry="13.5" fill="#2E1B10"/>
    <ellipse cx="74" cy="86" rx="7.5" ry="8.5" fill="#8C5730"/>
    <ellipse cx="74" cy="84" rx="4.5" ry="6" fill="#1A0D06"/>
    <circle cx="78.5" cy="76" r="4.3" fill="#fff"/>
    <circle cx="69.5" cy="89" r="2" fill="#fff"/>
  </g>
  <g class="ojo no-feliz no-arrastrada no-dormida">
    <ellipse cx="126" cy="82" rx="11" ry="13.5" fill="#2E1B10"/>
    <ellipse cx="126" cy="86" rx="7.5" ry="8.5" fill="#8C5730"/>
    <ellipse cx="126" cy="84" rx="4.5" ry="6" fill="#1A0D06"/>
    <circle cx="130.5" cy="76" r="4.3" fill="#fff"/>
    <circle cx="121.5" cy="89" r="2" fill="#fff"/>
  </g>
  <g class="si-feliz" fill="none" stroke="#2E1B10" stroke-width="5" stroke-linecap="round">
    <path d="M63 86 Q74 70 85 86"/>
    <path d="M115 86 Q126 70 137 86"/>
  </g>
  <g class="si-dormida" fill="none" stroke="#2E1B10" stroke-width="4" stroke-linecap="round">
    <path d="M63 82 Q74 92 85 82"/>
    <path d="M115 82 Q126 92 137 82"/>
  </g>
  <g class="si-arrastrada">
    <ellipse cx="74" cy="82" rx="12" ry="13" fill="#fff" stroke="#2E1B10" stroke-width="3"/>
    <circle cx="74" cy="83" r="4" fill="#2E1B10"/>
    <ellipse cx="126" cy="82" rx="12" ry="13" fill="#fff" stroke="#2E1B10" stroke-width="3"/>
    <circle cx="126" cy="83" r="4" fill="#2E1B10"/>
  </g>
  <g class="si-concentrada" stroke="#2E1B10" stroke-width="4.5" stroke-linecap="round">
    <path d="M61 63 L85 69"/>
    <path d="M139 63 L115 69"/>
  </g>
  <path d="M89 101 C89 95 111 95 111 101 C111 108 104 112 100 112 C96 112 89 108 89 101 Z" fill="#2A1E1A"/>
  <ellipse cx="95" cy="99.5" rx="3.5" ry="1.8" fill="#fff" opacity="0.75"/>
  <path d="M100 112 V117" stroke="#5B3B24" stroke-width="2.5" stroke-linecap="round"/>
  <path class="no-arrastrada" d="M88 116 Q94 123 100 117 Q106 123 112 116" fill="none" stroke="#5B3B24" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"/>
  <g class="boca no-arrastrada no-concentrada no-dormida">
    <path d="M92 119 Q100 131 108 119 Q100 123 92 119 Z" fill="#6B2E26"/>
    <g class="lengua">
      <path d="M93.5 121 C90 147 110 147 106.5 121 Q100 124 93.5 121 Z" fill="#F47F8E" stroke="#5B3B24" stroke-width="2" stroke-linejoin="round"/>
      <path d="M100 125 V135" stroke="#D45B70" stroke-width="1.6" stroke-linecap="round"/>
    </g>
  </g>
  <path class="boca si-concentrada no-arrastrada" d="M104 118 C103 129 113 131 113 120 Q108 121 104 118 Z" fill="#F47F8E" stroke="#5B3B24" stroke-width="2" stroke-linejoin="round"/>
  <path class="boca si-dormida" d="M96 119 C96 127 104 127 104 119 Q100 121 96 119 Z" fill="#F47F8E" stroke="#5B3B24" stroke-width="2" stroke-linejoin="round"/>
  <ellipse class="boca si-arrastrada" cx="100" cy="124" rx="6.5" ry="8" fill="#6B2E26" stroke="#5B3B24" stroke-width="2"/>
  <g class="si-dormida pompa">
    <circle cx="119" cy="100" r="9" fill="#CBEFFF" fill-opacity="0.75" stroke="#4A9CC6" stroke-width="2"/>
    <circle cx="116" cy="97" r="2.4" fill="#fff"/>
  </g>
  <g class="si-feliz" fill="#FFD54A" stroke="#5B3B24" stroke-width="2" stroke-linejoin="round">
    <path d="M30 22 Q32 30 40 32 Q32 34 30 42 Q28 34 20 32 Q28 30 30 22 Z"/>
    <path d="M172 20 Q173.5 26 180 27.5 Q173.5 29 172 35 Q170.5 29 164 27.5 Q170.5 26 172 20 Z"/>
  </g>
  <g class="si-arrastrada">
    <path d="M152 26 C152 26 143 39 143 44 A9 9 0 0 0 161 44 C161 39 152 26 152 26 Z" fill="#9AD8F5" stroke="#2F6F8F" stroke-width="2"/>
    <path d="M22 26 L30 34 M14 42 L25 45 M32 14 L35 25" stroke="#2E1B10" stroke-width="3" stroke-linecap="round"/>
  </g>
</svg>`,
  },
};

// No borres esta línea: la usan las pruebas (node --test).
if (typeof module !== "undefined") module.exports = PERSONAJE;
