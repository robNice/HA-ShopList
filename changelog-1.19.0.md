## What's new

### Barcode scan (optional)
- Scan a barcode with the camera from the input field. The app looks the product up at Open Food Facts: name, brand, quantity, picture and a suggested category. Products that are not food come from the sister databases Open Beauty Facts, Open Pet Food Facts and Open Products Facts.
- The function is off at first. The app asks for consent once at the first start; you can switch it on or off and withdraw the consent at any time in "Lists" → "Barcode scan". Only the barcode or your search words go to Open Food Facts, nothing from Home Assistant.
- Products found once stay on the device and are not looked up again. The request limits of Open Food Facts are respected.

### Product dialog
- Scanning or tapping an item opens the redesigned product dialog: picture, name, brand and quantity, the title with suggestions and your aliases (titles you gave a product, e.g. "12 x Milk") and the category.
- "More actions": assign a barcode by scanning, or search Open Food Facts by name, with pictures of the results. Both also replace a product assigned before.
- The circular arrow loads the product data again and sets the category found there. Tap the picture to see it large; the note at the bottom opens the product page.
- Closing the keyboard with the back arrow no longer closes the dialog.

### List
- Product pictures next to the items (setting "Show product pictures in the list").
- Barcode and picture are stored with the item in Home Assistant, so other devices with ShopList show the product with its picture. They only download the picture and ask Open Food Facts nothing else.
- New categories "Electronics" and "Toys" (hidden in the category picker at first).
- "No category" is shown as an empty label.

### Settings and data
- "Clear product history" deletes suggestions, scanned products and pictures at once and shows their size.
- Backups can include scanned products, aliases and pictures.
- Licenses of Open Food Facts and of the libraries next to the privacy policy.
- "Top" and "Bottom" for new items now stand one above the other, so the label has room in every language.

### Help
- New chapter "Scanning products" and new screenshots in all 13 app languages.

### Updating
- If you share a list, everyone should use the phone app 1.19.0 or newer: older versions remove barcode and picture from an item when they change it.
- Only the phone app is updated. The watch app stays on 1.17.3; it shows items of the new categories without an emoji header.
