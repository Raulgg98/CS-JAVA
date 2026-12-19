# Revisión 14 — Interfaz profesional y modelos de cuchillos

## Objetivo
Unificar el acabado visual de la interfaz táctica y elevar el detalle geométrico de los cuchillos sin sustituir los sistemas de entrada, compra, inventario o progresión existentes.

## Cambios realizados

### Menú principal e inventario
- Paleta más oscura y consistente, con contraste cian/dorado.
- Rail lateral y línea superior para dar continuidad visual entre pantallas.
- Cabecera de marca más clara.
- Marcos de esquina en las tarjetas de selección de mapa.
- Marcos independientes para los paneles de loadout, skins y cuchillos.
- Iconos de cuchillo junto a cada opción del inventario para identificar mejor el modelo seleccionado.

### HUD y resultados
- Paneles del HUD con fondo más profundo y bordes de mayor contraste.
- Pantalla de victoria/derrota con laterales, línea central y marco táctico.
- Tabla de puntuación con cabecera diferenciada y mejor jerarquía visual.

### Tienda
- Fondo y cabecera más sobrios.
- Rail de color según el equipo y acento superior.
- Separadores visuales en las cabeceras de categorías, resaltando la categoría activa.

### Modelos 3D de cuchillos
- Empuñaduras con núcleo, cachas, ranuras de agarre y remaches.
- Guarda y pomo con piezas diferenciadas.
- Hoja con perfil extruido, vaceo central y filo pulido.
- Bayoneta M9 con dientes de sierra y guía superior.
- Karambit con perfil curvo y anillo reforzado.
- Cuchillo mariposa con dos mangos y eje central.
- Modelo de tercera persona/suelo con silueta, cachas, guarda, filo y detalles propios.

## Archivos modificados
- `mijuego/ModelosDetallados.java`
- `mijuego/MenuPrincipalUI.java`
- `mijuego/InterfazHUD.java`
- `mijuego/TiendaUI.java`

## Validación
- Se han comprobado en el código las firmas de los métodos geométricos reutilizados (`caja`, `cilindroZ`, `extruirPerfilZY`) y del icono de cuchillo del inventario.
- No se ha podido compilar ni ejecutar el juego en este entorno. La comprobación visual en partida y la compilación local siguen pendientes.
- Esta rama parte de `revision-13-arsenal-profesional`; el PR de revisión 14 debe integrarse después de la revisión 13.
