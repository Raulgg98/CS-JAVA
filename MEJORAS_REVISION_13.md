# Revisión 13 — Arsenal profesional

## Objetivo
Mejorar la respuesta visual y táctil del arsenal en primera persona sin sustituir el sistema de armas, el cálculo de daño, la cadencia ni la lógica de impactos.

## Cambios
- **Fogonazo multicapa:** el destello de boca ahora se compone de núcleo cálido y halo naranja, agrupados en un único nodo para poder activarlos y ocultarlos juntos.
- **Pulso del fogonazo:** se amplía ligeramente la ventana visible y se anima su escala durante la vida del efecto. La rotación varía levemente entre disparos.
- **Casquillos detallados:** cada casquillo se compone de cuerpo de latón, reborde y cebador. El conjunto sigue siendo un único objeto temporal a efectos de movimiento y giro.
- **Respuesta de muñeca:** se añade un impulso pequeño a los resortes de la mano fuerte durante el disparo, manteniendo el sistema existente de retroceso y recuperación.
- **Rendimiento:** se reutilizan mallas estáticas de casquillos y se mantiene el límite existente de efectos activos. No se añaden luces dinámicas por disparo ni dependencias externas.

## Archivos modificados
- `mijuego/ModelosDetallados.java`
- `mijuego/GestorEfectosYCadaveres.java`
- `mijuego/AnimadorPrimeraPersona.java`
- `mijuego/Juego3D.java`

## Validación
Cambios revisados contra las APIs y estructuras ya presentes en el proyecto. Pendiente de compilar y probar dentro del juego con la versión de Java y jMonkeyEngine del proyecto. Revisar especialmente el fogonazo al cambiar entre pistolas, rifles y escopetas, y el comportamiento de casquillos en ráfagas.
