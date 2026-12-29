# Privacy Policy

---
>
> deutsche Version:  [Datenschutzerklärung](Datenschutzerklaerung_DE.md)
>
---

## 1. General
This app is intended solely for use as a shopping list in combination with Home Assistant.

The developer of this app does not collect, store, or process any personal data of users.

## 2. Network Communication
The app communicates exclusively with the Home Assistant server configured by the user.

Only technical information required for organizing the shopping list is transmitted.

This communication takes place directly between the app and the Home Assistant server.
Apart from the update check, the optional product lookup and the transfer to a paired watch (all described below), no data is transmitted to external servers.

Whether the connection is encrypted depends on the address entered. With an address starting with https://, all data including the authentication token is transmitted encrypted. With an address starting with http://, data is transmitted unencrypted. The app explicitly warns the user before such an address is used. HTTPS is recommended for connections outside your own home network.

### Transfer to a Paired Watch (Wear OS)
If the user has paired a Wear OS watch with the phone and uses the app on it, the phone app and the watch app exchange data so that the watch works without its own setup and shows the current list. The phone sends the address of the Home Assistant server, the authentication token, the names of the lists, the selected list with its items, display and category settings, and frequently used products as suggestions. The watch tells the phone when another list is selected on it and when it needs the settings or the current list. This also happens in the background while the apps are closed.

The transfer uses the Google Play services on both devices. According to Google, the data is sent over an encrypted Bluetooth connection. If Bluetooth is not available, it can be sent over the internet through Google's servers; according to Google, it is end-to-end encrypted in this case. Other apps have no access to it. The provider is Google; Google's privacy policy applies: https://policies.google.com/privacy

The watch stores the received data locally so that the list can also be used without a connection. With this data, the watch app also connects to the Home Assistant server directly. The data on the watch is removed when the watch app is uninstalled.

### Update Check (GitHub Version Only)
The version of the app distributed directly via GitHub regularly checks whether a new version is available. To do so, it calls the public GitHub interface (api.github.com) and, if needed, downloads the new version from GitHub. For technical reasons, GitHub receives the device's IP address and common connection data. No Home Assistant data, tokens, or shopping lists are transmitted. The provider is GitHub, Inc. (USA). GitHub's privacy policy applies.

The version installed via Google Play does not perform this check.

### Product Lookup via Open Food Facts (Optional)
The app can scan the barcodes of products and search products by name at Open Food Facts. This feature is switched off by default. It is only used if the user explicitly agrees to it in the app (consent); consent can be withdrawn at any time in the settings under "Lists" → "Barcode scan".

With consent, the app sends the barcode of a product to Open Food Facts to retrieve the product's name, brand, package size, categories and pictures. This happens when the user scans a barcode, refreshes product data or opens a product picture. For products that other users of the same list have scanned, the app only downloads their product picture from the image server of Open Food Facts and stores it on the device; it sends no barcode to the product database for this. If the barcode is not a food product, Open Food Facts redirects the request to the association's database that has the product (Open Beauty Facts, Open Pet Food Facts or Open Products Facts); the app then retrieves data and pictures from there, with the same information. When the user searches a product by name, the app sends the search words the user enters or accepts (prefilled with the item's title) to Open Food Facts, only after tapping "Search". The app loads the preview pictures of the results from the image server of Open Food Facts and keeps them only in the device's cache. For technical reasons, Open Food Facts receives the device's IP address and common connection data; the requests also name the app, its version and a contact address of the developer. No Home Assistant data, tokens, shopping lists or camera images are transmitted.

The provider is the Open Food Facts association (France), servers: world.openfoodfacts.org and images.openfoodfacts.org. The privacy policy of Open Food Facts applies: https://world.openfoodfacts.org/privacy

The product data comes from Open Food Facts and is licensed under the Open Database License (ODbL), the product pictures under CC BY-SA.

## 3. Data Storage
The app does not store any personal data.

Depending on usage, technical settings may be stored locally on the device, for example:

- the IP address of the Home Assistant server
- the authentication token
- the selected shopping list
- locally stored product suggestions for autocomplete
- scanned products: barcode, product data and pictures from Open Food Facts, own titles (aliases) and chosen categories

This data remains on the user's device; only the data described under "Transfer to a Paired Watch" is also sent to the user's own watch. If the user has switched on the backup of Android, it can include the product suggestions and the scanned products; the app excludes the address of the Home Assistant server, the authentication token and the lists from the cloud backup. Product pictures and product suggestions can be removed in the settings under "Data" → "Clear product history".

When a scanned product is put on the shopping list, the app stores its barcode and the file name of its product picture at Open Food Facts with the item in Home Assistant, so that other users of the same list recognise the product as well and see its picture. There it is visible, like the rest of the list, to everyone with access to the list.

## 4. Permissions
The app may require network and/or internet access, depending on where the Home Assistant server is available.

For the barcode scan, the app asks for permission to use the camera. The camera image is only analysed on the device to recognise the barcode; it is neither stored nor transmitted.

No other sensitive permissions are used.

## 5. Third Parties
This app does not use any analytics tools or advertising. Third-party services are only used for the update check via GitHub described above (GitHub version only), for the transfer to a paired watch via Google Play services and for the optional product lookup via Open Food Facts (only with consent).

## 6. Changes to This Privacy Policy
This privacy policy may be updated if necessary to reflect changes to the app or legal requirements.

## 7. Contact
If you have any questions about data protection, you can contact the developer.

Email: hashoplist@robnice.de
