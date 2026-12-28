# Aprendizajes de JDoor

<!-- Más recientes arriba. Ver reglas en CLAUDE.md, sección "Aprendizajes". -->

- **2026-12-28 — Cabeceras con HEAD engañan:** el portal solo permite GET en rutas públicas; `curl -I` (HEAD) devuelve 302 a `/login` incluso en `/salud`, y con el candado el 401 se convierte en 302.
  **Por qué importa:** para revisar cabeceras usar `curl -s -D - -o /dev/null URL` (GET), no `curl -I`.
