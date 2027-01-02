/*
 * Buscadores: muestra los filtros activos como etiquetas que se quitan con un clic, cuenta los de "Más filtros"
 * y envía el formulario al cambiar los controles marcados con data-enviar. Sin librerías.
 */
(() => {
    const form = document.getElementById('form-busqueda');
    if (!form) return;
    const caja = document.getElementById('chips');
    const enviar = () => form.requestSubmit();

    // No mandar campos vacíos: direcciones cortas y fáciles de compartir
    form.addEventListener('submit', () => {
        const vacios = [...form.elements].filter((c) => c.name && !c.disabled
            && (c.name.startsWith('_') || (c.type !== 'checkbox' && !c.value) || (c.name === 'orden' && c.value === 'recientes')));
        vacios.forEach((c) => { c.disabled = true; });
        setTimeout(() => vacios.forEach((c) => { c.disabled = false; }), 0);
    });
    [...form.elements].filter((c) => 'enviar' in c.dataset).forEach((c) => c.addEventListener('change', enviar));

    const activo = (c) => c.name && !c.name.startsWith('_') && c.name !== 'orden' && !('sinChip' in c.dataset)
        && c.type !== 'hidden' && c.type !== 'submit' && (c.type === 'checkbox' ? c.checked : c.value !== '');
    const texto = (c) => {
        if (c.type === 'checkbox') return c.parentElement.textContent.trim();
        if (c.tagName === 'SELECT') return (c.name === 'soy' ? 'Soy ' : '') + c.selectedOptions[0].textContent.trim()
            + (c.name === 'habitacionesMin' ? ' habitaciones' : '');
        if (c.type === 'number') return (c.name === 'precioMin' ? 'Desde $' : 'Hasta $') + Number(c.value).toLocaleString('es-CO');
        return '"' + c.value + '"';
    };
    const activos = [...form.elements].filter(activo);

    const mas = form.querySelector('.mas-filtros');
    if (mas) {
        const n = activos.filter((c) => mas.contains(c)).length;
        const cuenta = mas.querySelector('.cuenta');
        cuenta.textContent = n;
        cuenta.hidden = n === 0;
    }
    if (!caja || !activos.length) return;
    activos.forEach((c) => {
        const b = document.createElement('button');
        b.type = 'button';
        b.className = 'chip';
        b.textContent = texto(c);
        b.setAttribute('aria-label', 'Quitar filtro ' + b.textContent);
        b.addEventListener('click', () => {
            if (c.type === 'checkbox') c.checked = false; else c.value = '';
            enviar();
        });
        caja.append(b);
    });
    const limpiar = document.createElement('a');
    limpiar.href = form.getAttribute('action');
    limpiar.textContent = 'Quitar todos';
    caja.append(limpiar);
    caja.hidden = false;
})();
