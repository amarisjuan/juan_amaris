/*
 * Modo claro u oscuro. Se carga en el <head> (sin defer) para que la página no parpadee.
 * La primera vez sigue al dispositivo; si la persona elige, se recuerda en este navegador.
 */
(() => {
    const raiz = document.documentElement;
    const delSistema = window.matchMedia('(prefers-color-scheme: dark)');
    const leer = () => { try { return localStorage.getItem('tema'); } catch (e) { return null; } };
    const poner = (tema) => {
        raiz.dataset.tema = tema;
        const color = document.querySelector('meta[name="theme-color"]');
        if (color) color.content = tema === 'oscuro' ? '#152431' : '#0B4A6F';
        document.querySelectorAll('.boton-tema').forEach((b) => {
            b.setAttribute('aria-label', tema === 'oscuro' ? 'Cambiar a modo claro' : 'Cambiar a modo oscuro');
            b.title = b.getAttribute('aria-label');
        });
    };
    const actual = () => leer() || (delSistema.matches ? 'oscuro' : 'claro');

    poner(actual());
    document.addEventListener('DOMContentLoaded', () => poner(actual()));
    delSistema.addEventListener('change', () => poner(actual()));
    window.addEventListener('storage', (e) => { if (e.key === 'tema') poner(actual()); });
    document.addEventListener('click', (e) => {
        if (!e.target.closest('.boton-tema')) return;
        const nuevo = raiz.dataset.tema === 'oscuro' ? 'claro' : 'oscuro';
        try { localStorage.setItem('tema', nuevo); } catch (err) { /* navegación privada: solo esta página */ }
        poner(nuevo);
    });
})();
