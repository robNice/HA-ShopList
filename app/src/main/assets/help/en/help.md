# Help

ShopList shows a shopping list from Home Assistant – or an offline list that is stored only on this device. Changes are synced live with Home Assistant and all other devices. Without a connection the app keeps them and sends them later.

[toc] Contents

## The main screen

![Main screen](main.webp)

- Type new items into the field “New item”. Suggestions come from your product history. The symbol next to the field chooses the section of the store (an empty label means “No category”), “+” adds the item. The scanner symbol in the field scans a barcode.
- Tap the checkbox to tick an item off. Tap the name or the product picture to open the product dialog: title, section and, for scanned products, picture and aliases.
- Press and hold an item, then drag it to sort the list. Done items are collected below and removed with “Clear completed”.
- Whether new items go to the top or the bottom, whether category icons and product pictures appear and whether “Clear completed” is shown is set in the “Lists” tab.

### Switching the list

![List menu](list_menu.webp)

Tap the list name at the top left. All to-do lists from Home Assistant are offered; the current one is ticked.

## Scanning products

Add items with the camera. The function is off at first; switch it on in the “Lists” tab under “Barcode scan”.

- The scanner symbol in the field “New item” opens the camera. Hold the barcode in the frame; it is recognized by itself.
- The app asks Open Food Facts, an open food database, for the name, picture and category. This needs your consent: you give it at the first start or in the “Lists” tab, and can withdraw it there at any time. Products found once stay on this device and are not looked up again.
- If the product is already open on the list, the app says so and adds no second item.
- The app stores the barcode in the item in Home Assistant, so other devices with ShopList show the product with its picture too.

### The product dialog

![The product dialog](product.webp)

- The product dialog opens after a scan and when you tap an item. Change title and section here.
- Suggestions offer the name from Open Food Facts, also with the brand, and your aliases. An alias is a title you gave a product, for example “12 x Milk”. At the next scan the one used last is preselected; ✕ deletes an alias.
- The app remembers the chosen section for the product.
- Tap the picture to see it large. The circular arrow loads the product data again from Open Food Facts and sets the section found there.
- “Scan next” adds the item and opens the camera again right away.
- Under “More actions”, “Assign barcode” links the item to a product by scanning, “Search at Open Food Facts” finds it by its name. Both also replace a product assigned before.
- The note at the bottom opens the product page. Products that are not food come from the sister databases (Open Beauty Facts, Open Pet Food Facts, Open Products Facts).

## Stores: one order per shop

Every shop is laid out differently. A store remembers in which order you walk through the sections and which sections it has.

- In the shop the list follows your route – no walking back and forth.
- Sections a shop doesn’t have (e.g. a deli counter at the discount store) can be hidden. They are then no longer offered for new items.
- Example: “Supermarket” with the bakery at the entrance, “Discount store” with drinks first, “Farmers market” with only fresh food.

## Linking lists and stores

Every list has its store. Which store belongs to which list is set in the “Lists” tab; lists without a store use the first store. When you switch the list – in the app or on the watch – its items are sorted along its store right away.

- Example: list “Drugstore” with store “Discount store”, list “Farmers market” with store “Farmers market”. Tapping the list is enough and the order is right.

## The settings

The settings have five tabs. Tap an icon or swipe sideways to switch. Changes to the connection, the list display and the stores are applied with “Save”; switches take effect right away. The (i) next to many settings explains them in detail.

### Connection

![Connection tab](settings_connection.webp)

- Offline list: the list is kept only on this device, without Home Assistant.
- Home Assistant URL and long-lived access token: the connection to your server. You create the token in Home Assistant in your profile under “Security”.

### Lists

![Lists tab](settings_lists.webp)

- List display: “Simple” shows one flat list, “Categorized” groups the items by section in the order of the active store.
- “Show category icon next to the item”: when off, the icons next to the items disappear. In “Simple”, the category symbol next to the input field goes too, and new items get no section.
- “New items”: “Top” or “Bottom”. “Top” also moves new items to the start of the list in Home Assistant if the list supports reordering, including items added offline. In “Categorized” they come first or last within their section.
- The switch for “Clear completed” shows or hides that button in the app and in the widgets. These settings are also applied with “Save”.
- Your lists: all to-do lists from Home Assistant, each with its store.
- Creating and deleting lists needs the token of an administrator. Only lists of the “Local To-do” integration can be deleted – for other integrations Home Assistant would remove the whole integration.
- “Barcode scan”: “Show scan button” shows the scanner in the input field. “Look up products at Open Food Facts” gives or withdraws your consent. “Show product pictures in the list” shows the pictures of scanned products next to the items.

### Stores

![Stores tab](settings_markets.webp)

- The selection field chooses which store you edit. The pencil renames it, the bin deletes it – the last store is always kept.
- Drag sections by the handle into the order of your route; the switch hides a section.

![Add store](market_add.webp)

“+” adds a store: empty with the default order, or as a copy of an existing store, which you then only adjust.

### Data

![Data tab](settings_data.webp)

- Notifications: the app reacts to changes from Home Assistant in the background as well.
- Product history: the basis for suggestions, plus the scanned products with their pictures. The button shows how much space it all takes and deletes it at once.
- Backup and restore: an encrypted file with connection, stores, product history and scanned products. Product pictures are included on request; the checkbox shows their size.

## Home screen widgets

Four widgets bring the list to your home screen: long-press the home screen → Widgets → HomeShopList. All of them show the current list of the app, and you can resize them.

- “Shopping list”: list with input field, category choice and list switch.
- “List”: just the shopping list.
- “Quick add”: just the input field with category choice.
- “List switch”: shows the current list with the number of open items and switches it.

### Using the widgets

- A tap on the box ticks an item off, or back on. “Clear completed” below the completed items removes them after a confirmation.
- A tap on the input field opens the input right over the widget, with suggestions from your product history. It stays open, so you can add several items in a row.
- The symbol next to the field chooses the category for new items.
- A tap on the list name switches the list. The switch applies to the app and all widgets.
- The house and the arrow at the top right open the app.
- A tap on “Completed” expands the completed items and collapses them again.
- Set the colors and opacity of each widget when adding it, or later from the widget menu if your launcher supports it.
- While the app is running, the widgets update right away. Otherwise they update when you use them and about every 30 minutes.
- For faster changes, “Shopping list” and “List” have the switch “Live updates” in the widget settings: while the phone is unlocked, changes appear within seconds. When it is off, the refresh button at the top of the widget loads the list again.
- The settings in the “Lists” tab also apply to the widgets: category icons and category choice, position of new items and “Clear completed”.

## Offline

- Without a connection you can keep ticking off and adding items. Changes stay assigned to their list and are sent as soon as the connection is back.

## The watch (Wear OS)

![Watch](wear.webp)

- The watch takes the connection, lists and stores from the phone automatically.
- At the top left you switch the list – the phone switches too. In the middle you see the number of open items; “+” adds an item.
- Tap an item to tick it off. “Delete completed” at the end of the list removes the completed items. Completed items are collapsed. Tap “Completed” to show them.
- Without a connection the watch keeps working with the last loaded list; the circle around the number turns orange. Changes are sent as soon as the connection is back.
- The tile shows the number of open items of the current list.

### Adding items

- “+” opens the watch’s text input – keyboard or voice, depending on the watch – with your most used products as suggestions.
- Known products get their category automatically.
- For new products you pick the category by its icon. You see the categories that are active in the store of the current list, in its order. ✕ adds the item without a category, “Back” cancels.
