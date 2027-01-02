/*
 * Formulario de contratos: muestra solo las preguntas que aplican (data-si), pone puntos a los valores en pesos,
 * agrega filas al inventario y copia el mensaje para la otra persona. El servidor vuelve a revisar todo.
 */
(() => {
    document.querySelectorAll('[data-copiar]').forEach((b) => b.addEventListener('click', async () => {
        const texto = document.getElementById(b.dataset.copiar).textContent;
        try { await navigator.clipboard.writeText(texto); b.textContent = 'Copiado'; } catch (e) { b.textContent = 'Selecciona el texto y cópialo'; }
    }));

    const form = document.getElementById('form-contrato');
    if (!form) return;

    const valor = (n) => { const c = form.elements[n]; return c === undefined ? null : (c.value || ''); };
    // null = la pregunta es de otro paso: el servidor ya decidió
    const termino = (t) => {
        if (t.startsWith('@')) return true;
        const distinto = t.includes('!=');
        const [n, op] = t.split(distinto ? '!=' : '=');
        const v = valor(n);
        if (v === null) return true;
        return v !== '' && op.split('|').includes(v) !== distinto;
    };
    const condicionadas = [...form.querySelectorAll('[data-si]')];
    const actualizar = () => condicionadas.forEach((d) => {
        const ver = d.dataset.si.split(';').some((g) => g.split('&').every(termino));
        d.hidden = !ver;
    });
    form.addEventListener('change', actualizar);
    actualizar();

    const puntos = (c) => { c.value = c.value.replace(/\D/g, '').slice(0, 13).replace(/\B(?=(\d{3})+(?!\d))/g, '.'); };
    form.querySelectorAll('[data-dinero]').forEach((c) => { puntos(c); c.addEventListener('input', () => puntos(c)); });

    const caja = document.getElementById('inventario');
    if (caja) {
        document.getElementById('inventario-agregar').addEventListener('click', () => {
            const fila = caja.lastElementChild.cloneNode(true);
            fila.querySelectorAll('input').forEach((i) => { i.value = ''; });
            caja.append(fila);
            fila.querySelector('input').focus();
        });
        caja.addEventListener('click', (e) => {
            const b = e.target.closest('.inventario-quitar');
            if (!b) return;
            const fila = b.closest('.inventario-fila');
            if (caja.children.length > 1) fila.remove(); else fila.querySelectorAll('input').forEach((i) => { i.value = ''; });
        });
    }
    const error = form.querySelector('.con-error');
    if (error) error.scrollIntoView({ block: 'center' });
})();
