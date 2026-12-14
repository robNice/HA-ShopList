# Ayuda

ShopList muestra una lista de la compra de Home Assistant, o una lista sin conexión guardada solo en este dispositivo. Los cambios se sincronizan al momento con Home Assistant y con los demás dispositivos. Sin conexión, la app los guarda y los envía más tarde.

[toc] Índice

## La pantalla principal

![Pantalla principal](main.webp)

- Escribe los artículos nuevos en el campo «Nuevo elemento». Las sugerencias vienen de tu historial de productos. El símbolo junto al campo elige la sección de la tienda (una etiqueta vacía significa «Sin categoría»), «+» añade el artículo. El símbolo del escáner en el campo escanea un código de barras.
- Toca la casilla para marcar un artículo como hecho. Toca el nombre o la imagen del producto para abrir el diálogo del producto: título, sección y, en productos escaneados, imagen y alias.
- Mantén pulsado un artículo y arrástralo para ordenar la lista. Los completados se juntan abajo y se quitan con «Borrar completados».
- En la pestaña «Listas» eliges si los artículos nuevos van arriba o abajo, si aparecen los iconos de categoría y las imágenes de productos y si se muestra «Borrar completados».

### Cambiar de lista

![Menú de listas](list_menu.webp)

Toca el nombre de la lista arriba a la izquierda. Se ofrecen todas las listas de tareas de Home Assistant; la actual está marcada.

## Escanear productos

También puedes añadir artículos con la cámara. La función está desactivada al principio; actívala en la pestaña «Listas», en «Escaneo de códigos de barras».

- El símbolo del escáner en el campo «Nuevo elemento» abre la cámara. Sostén el código de barras dentro del marco; se reconoce solo.
- La app consulta a Open Food Facts, una base de datos abierta de alimentos, el nombre, la imagen y la categoría. Para ello necesita tu consentimiento: lo das en el primer inicio o en la pestaña «Listas», y puedes retirarlo allí en cualquier momento. Los productos encontrados se quedan en el dispositivo y no se vuelven a consultar.
- Si el producto ya está pendiente en la lista, la app lo indica y no añade un segundo artículo.
- La app guarda el código de barras en el artículo de Home Assistant. Así, otros dispositivos con ShopList también muestran el producto con su imagen.

### El diálogo del producto

![Diálogo del producto](product.webp)

- El diálogo del producto se abre tras un escaneo y al tocar un artículo. Aquí cambias el título y la sección.
- Como sugerencias aparecen el nombre de Open Food Facts, también con la marca, y tus alias. Un alias es un título que diste a un producto, por ejemplo «12 x Leche». En el siguiente escaneo se preselecciona el último usado; ✕ borra un alias.
- La app recuerda la sección elegida para el producto.
- Toca la imagen para verla en grande. La flecha circular vuelve a cargar los datos del producto desde Open Food Facts y pone la sección que encuentra allí.
- «Escanear otro» añade el artículo y abre de nuevo la cámara.
- En «Más acciones», «Asignar código de barras» vincula el artículo con un producto escaneando, «Buscar en Open Food Facts» lo encuentra por su nombre. Ambos sustituyen también un producto ya asignado.
- La nota de abajo abre la página del producto. Los productos que no son alimentos vienen de las bases de datos hermanas (Open Beauty Facts, Open Pet Food Facts, Open Products Facts).

## Tiendas: un orden por comercio

Cada comercio está organizado de otra manera. Una tienda guarda en qué orden recorres las secciones y qué secciones tiene.

- En la tienda, la lista sigue tu recorrido, sin ir y venir.
- Las secciones que no existen en un comercio (p. ej. charcutería en la tienda de descuento) se pueden ocultar. Ya no se ofrecen para artículos nuevos.
- Ejemplo: «Supermercado» con la panadería en la entrada, «Tienda de descuento» con las bebidas primero, «Mercadillo» solo con productos frescos.

## Vincular listas y tiendas

Cada lista tiene su tienda. Qué tienda pertenece a cada lista se fija en la pestaña «Listas»; las listas sin tienda usan la primera. Al cambiar de lista –en la app o en el reloj–, sus artículos se ordenan al instante según su tienda.

- Ejemplo: lista «Droguería» con la tienda «Tienda de descuento», lista «Mercadillo» con la tienda «Mercadillo». Basta con tocar la lista y el orden es el correcto.

## Los ajustes

Los ajustes tienen cinco pestañas. Cambias tocando un icono o deslizando de lado. Los cambios en la conexión, la vista de la lista y las tiendas se aplican con «Guardar»; los interruptores actúan al instante. La (i) junto a muchos ajustes los explica en detalle.

### Conexión

![Pestaña Conexión](settings_connection.webp)

- Lista sin conexión: la lista se guarda solo en este dispositivo, sin Home Assistant.
- URL de Home Assistant y token de acceso de larga duración: la conexión con tu servidor. El token se crea en Home Assistant, en tu perfil, en «Seguridad».

### Listas

![Pestaña Listas](settings_lists.webp)

- Vista de la lista: «Simple» muestra una lista plana; «Por categorías» agrupa los artículos por sección en el orden de la tienda activa.
- «Mostrar icono de categoría junto al producto»: desactivado, desaparecen los iconos junto a los artículos. En «Simple» desaparece también el símbolo de categoría junto al campo de entrada y los artículos nuevos no reciben sección.
- «Nuevos artículos»: «Arriba» o «Abajo». «Arriba» también coloca los artículos nuevos al principio en Home Assistant si la lista permite reordenar, incluso los añadidos sin conexión. En «Por categorías» quedan los primeros o los últimos de su sección.
- El interruptor de «Borrar completados» muestra u oculta ese botón en la app y en los widgets. Estos ajustes también se aplican con «Guardar».
- Tus listas: todas las listas de tareas de Home Assistant, cada una con su tienda.
- Crear y eliminar listas requiere el token de un administrador. Solo se pueden eliminar listas de la integración «Lista de tareas local»; en otras integraciones Home Assistant eliminaría toda la integración.
- «Escaneo de códigos de barras»: «Mostrar botón de escaneo» muestra el escáner en el campo de entrada. «Buscar productos en Open Food Facts» da o retira tu consentimiento. «Mostrar imágenes de productos en la lista» muestra las imágenes de los productos escaneados junto a los artículos.

### Tiendas

![Pestaña Tiendas](settings_markets.webp)

- El campo de selección elige qué tienda editas. El lápiz le cambia el nombre y la papelera la elimina; la última tienda siempre se conserva.
- Arrastra las secciones por el asa en el orden de tu recorrido; el interruptor oculta una sección.

![Añadir tienda](market_add.webp)

«+» añade una tienda: nueva con el orden predeterminado o como copia de otra que luego solo ajustas.

### Datos

![Pestaña Datos](settings_data.webp)

- Notificaciones: la app reacciona también en segundo plano a los cambios de Home Assistant.
- Historial de productos: la base de las sugerencias, además de los productos escaneados con sus imágenes. El botón muestra cuánto espacio ocupa todo y lo borra de una vez.
- Copia de seguridad y restauración: un archivo cifrado con la conexión, las tiendas, el historial de productos y los productos escaneados. Las imágenes de productos se incluyen si lo pides; la casilla muestra su tamaño.

## Widgets de la pantalla de inicio

Cuatro widgets llevan la lista a la pantalla de inicio: mantén pulsada la pantalla de inicio → Widgets → HomeShopList. Todos muestran la lista actual de la app y se puede cambiar su tamaño.

- «Lista de la compra»: lista con campo de entrada, selección de categoría y cambio de lista.
- «Lista»: solo la lista de la compra.
- «Añadir rápido»: solo el campo de entrada con selección de categoría.
- «Cambio de lista»: muestra la lista actual con el número de elementos pendientes y la cambia.

### Uso

- Un toque en la casilla marca un elemento como hecho o lo desmarca. «Borrar completados», debajo de los elementos completados, los elimina tras una confirmación.
- Un toque en el campo de entrada abre la entrada justo encima del widget, con sugerencias de tu historial de productos. Permanece abierta, así puedes añadir varios elementos seguidos.
- El símbolo junto al campo elige la categoría de los nuevos elementos.
- Un toque en el nombre de la lista cambia la lista. El cambio se aplica a la app y a todos los widgets.
- La casa y la flecha arriba a la derecha abren la app.
- Al tocar «Completados» se despliegan los artículos completados y se vuelven a contraer.
- Ajusta los colores y la opacidad de cada widget al añadirlo, o después desde el menú del widget si tu launcher lo permite.
- Mientras la app está en marcha, los widgets se actualizan al instante. Si no, al usarlos y aproximadamente cada 30 minutos.
- Para ver los cambios antes, los dos widgets con la lista tienen la opción «Actualizar en directo» en sus ajustes: mientras el teléfono está desbloqueado, los cambios aparecen en segundos. Si está desactivada, el botón de actualizar de la parte superior vuelve a cargar la lista.
- Los ajustes de la pestaña «Listas» también valen para los widgets: iconos y elección de categoría, posición de los nuevos artículos y «Borrar completados».

## Sin conexión

- Sin conexión puedes seguir marcando y añadiendo artículos. Los cambios quedan asignados a su lista y se envían en cuanto vuelve la conexión.

## El reloj (Wear OS)

![Reloj](wear.webp)

- El reloj toma la conexión, las listas y las tiendas del teléfono automáticamente.
- Arriba a la izquierda cambias de lista; el teléfono cambia también. En el centro ves el número de artículos pendientes; «+» añade un artículo.
- Toca un artículo para marcarlo. «Borrar completados» al final de la lista quita los artículos marcados. Los artículos completados están contraídos. Toca «Completados» para mostrarlos.
- Sin conexión, el reloj sigue funcionando con la última lista cargada; el círculo alrededor del número se vuelve naranja. Los cambios se envían en cuanto vuelve la conexión.
- El mosaico muestra el número de artículos pendientes de la lista actual.

### Añadir artículos

- «+» abre la entrada de texto del reloj (teclado o voz, según el reloj) con tus productos más usados como sugerencias.
- Los productos conocidos reciben su categoría automáticamente.
- Para productos nuevos eliges la categoría por su icono. Se ofrecen las categorías activas en la tienda de la lista actual, en su orden. ✕ añade el artículo sin categoría; «Atrás» cancela.
