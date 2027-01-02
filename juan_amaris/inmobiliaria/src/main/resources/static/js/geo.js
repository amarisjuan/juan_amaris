/*
 * Selectores encadenados: primero la ciudad, después la universidad y el barrio de esa ciudad.
 * Los datos vienen del servidor (mapas ciudad -> universidades y ciudad -> barrios). Sin librerías.
 */
const Geo = (() => {
    const opcion = (valor, texto, seleccionada) => {
        const o = document.createElement('option');
        o.value = valor; o.textContent = texto; o.selected = !!seleccionada;
        return o;
    };

    function llenarUniversidades(sel, universidades, ciudad, textoVacio, todas) {
        const actual = sel.value || sel.dataset.seleccionada || '';
        sel.innerHTML = '';
        if (!ciudad && todas) {   // en los buscadores: todas, agrupadas por ciudad
            sel.append(opcion('', textoVacio));
            Object.keys(universidades || {}).sort((a, b) => a.localeCompare(b, 'es')).forEach((c) => {
                const grupo = document.createElement('optgroup');
                grupo.label = c;
                universidades[c].forEach((u) => grupo.append(opcion(u.id, u.nombre, String(u.id) === actual)));
                sel.append(grupo);
            });
            sel.disabled = false;
            return;
        }
        if (!ciudad) {
            sel.append(opcion('', 'Primero elige la ciudad'));
            sel.disabled = true;
            return;
        }
        const lista = (universidades && universidades[ciudad]) || [];
        sel.append(opcion('', lista.length ? textoVacio : 'No hay universidades registradas en ' + ciudad));
        lista.forEach((u) => sel.append(opcion(u.id, u.nombre, String(u.id) === actual)));
        sel.disabled = lista.length === 0;
    }

    function llenarBarrios(lista, barrios, ciudad) {
        if (!lista) return;
        lista.innerHTML = '';
        ((barrios && barrios[ciudad]) || []).forEach((b) => lista.append(opcion(b, b)));
    }

    /**
     * cfg: { ciudad, universidad, barrio?, listaBarrios?, universidades, barrios, textoVacio, todas? }
     */
    function enlazar(cfg) {
        const ciudad = cfg.ciudad, uni = cfg.universidad;
        const cambiar = () => {
            llenarUniversidades(uni, cfg.universidades, ciudad.value, cfg.textoVacio || 'Cualquier universidad', cfg.todas);
            llenarBarrios(cfg.listaBarrios, cfg.barrios, ciudad.value);
        };
        ciudad.addEventListener('change', cambiar);
        if (!ciudad.value && !cfg.todas) { uni.disabled = true; }
        // Elegir universidad sin ciudad completa la ciudad sola
        if (cfg.todas) uni.addEventListener('change', () => {
            const grupo = uni.selectedOptions[0] && uni.selectedOptions[0].parentElement;
            if (!ciudad.value && grupo && grupo.tagName === 'OPTGROUP') { ciudad.value = grupo.label; cambiar(); }
        });
        cambiar();
        return { cambiar };
    }

    return { enlazar };
})();
