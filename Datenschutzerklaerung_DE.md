
# Datenschutzerklärung

---
> 
> english version:  [Privacy Policy](Privacy_Policy_EN.md)
>
---

## 1. Allgemeines
Diese App dient ausschließlich als Einkaufsliste im Verbund mit Home Assistant.

Der Entwickler dieser App erhebt, speichert oder verarbeitet keine personenbezogenen Daten der Nutzer.

## 2. Netzwerkkommunikation
Die App kommuniziert ausschließlich mit dem vom Nutzer eingestellten Home-Assistant-Server.

Dabei werden lediglich technische Informationen übertragen, die für das Organisieren der Einkaufsliste erforderlich sind.

Diese Kommunikation erfolgt direkt zwischen der App und dem Home-Assistant-Server.
Abgesehen von der Update-Prüfung und der optionalen Produktsuche (beide unten beschrieben) werden keine Daten an externe Server übertragen.

Ob die Verbindung verschlüsselt ist, hängt von der eingegebenen Adresse ab. Bei einer Adresse mit https:// werden alle Daten einschließlich des Authentifizierungs-Tokens verschlüsselt übertragen. Bei einer Adresse mit http:// erfolgt die Übertragung unverschlüsselt. Die App weist vor der Verwendung einer solchen Adresse ausdrücklich darauf hin. Für Verbindungen außerhalb des eigenen Heimnetzes wird HTTPS empfohlen.

### Update-Prüfung (nur GitHub-Version)
Die direkt über GitHub verteilte Version der App prüft regelmäßig, ob eine neue Version verfügbar ist. Dazu ruft sie die öffentliche Schnittstelle von GitHub (api.github.com) auf und lädt bei Bedarf die neue Version von GitHub herunter. Dabei erhält GitHub technisch bedingt die IP-Adresse des Geräts sowie übliche Verbindungsdaten. Es werden keine Home-Assistant-Daten, Tokens oder Einkaufslisten übertragen. Anbieter ist GitHub, Inc. (USA). Es gilt die Datenschutzerklärung von GitHub.

Die über Google Play installierte Version führt diese Prüfung nicht durch.

### Produktsuche über Open Food Facts (optional)
Die App kann Barcodes von Produkten scannen und Produkte über ihren Namen bei Open Food Facts suchen. Diese Funktion ist standardmäßig ausgeschaltet. Sie wird nur genutzt, wenn der Nutzer ihr in der App ausdrücklich zustimmt (Einwilligung); die Zustimmung kann jederzeit in den Einstellungen unter „Listen“ → „Barcode-Scan“ widerrufen werden.

Mit Zustimmung sendet die App den Barcode eines Produkts an Open Food Facts, um Name, Marke, Packungsgröße, Kategorien und Bilder des Produkts abzurufen. Das geschieht, wenn der Nutzer einen Barcode scannt, Produktdaten aktualisiert oder ein Produktbild öffnet. Für Produkte, die andere Nutzer derselben Liste gescannt haben, lädt die App nur deren Produktbild vom Bildserver von Open Food Facts herunter und speichert es auf dem Gerät; dabei sendet sie keinen Barcode an die Produktdatenbank. Ist der Barcode kein Lebensmittel, leitet Open Food Facts die Anfrage an die Datenbank des Vereins weiter, die das Produkt führt (Open Beauty Facts, Open Pet Food Facts oder Open Products Facts); die App ruft Daten und Bilder dann von dort ab, mit denselben Angaben. Sucht der Nutzer ein Produkt über seinen Namen, sendet die App die Suchwörter, die er selbst eingibt oder übernimmt (vorbelegt mit dem Titel des Eintrags), erst nach Antippen von „Suchen“ an Open Food Facts. Die Vorschaubilder der Treffer lädt die App vom Bildserver von Open Food Facts und legt sie nur im Zwischenspeicher des Geräts ab. Dabei erhält Open Food Facts technisch bedingt die IP-Adresse des Geräts sowie übliche Verbindungsdaten; die Anfragen nennen außerdem den App-Namen, die App-Version und eine Kontaktadresse des Entwicklers. Es werden keine Home-Assistant-Daten, Tokens, Einkaufslisten oder Kamerabilder übertragen.

Anbieter ist die Open Food Facts Association (Frankreich), Server: world.openfoodfacts.org und images.openfoodfacts.org. Es gilt die Datenschutzerklärung von Open Food Facts: https://world.openfoodfacts.org/privacy

Die Produktdaten stammen von Open Food Facts und stehen unter der Open Database License (ODbL), die Produktbilder unter der Lizenz CC BY-SA.

## 3. Datenspeicherung
Die App speichert keine personenbezogenen Daten.

Je nach Nutzung können lokal auf dem Gerät technische Einstellungen gespeichert werden, beispielsweise:

- die IP-Adresse des Home-Assistant-Servers
- das Authentifizierungs-Token
- die ausgewählte Einkaufsliste
- lokal gespeicherte Produktvorschläge für die Autovervollständigung
- gescannte Produkte: Barcode, Produktdaten und Bilder von Open Food Facts, eigene Titel (Aliase) und gewählte Kategorien

Diese Daten verbleiben ausschließlich auf dem Gerät des Nutzers. Produktbilder und Produktvorschläge lassen sich in den Einstellungen unter „Daten“ → „Produkthistorie löschen“ entfernen.

Wird ein gescanntes Produkt auf die Einkaufsliste gesetzt, speichert die App seinen Barcode und den Dateinamen seines Produktbilds bei Open Food Facts zusammen mit dem Eintrag in Home Assistant, damit andere Nutzer derselben Liste das Produkt ebenfalls erkennen und sein Bild sehen. Er ist dort wie der übrige Listeninhalt für alle sichtbar, die Zugriff auf die Liste haben.

## 4. Berechtigungen
Die App benötigt möglicherweise Netzwerk- und/oder Internetzugriff, je nachdem wo der Home-Assistant-Server verfügbar ist.

Für den Barcode-Scan fragt die App nach der Berechtigung für die Kamera. Das Kamerabild wird nur auf dem Gerät ausgewertet, um den Barcode zu erkennen; es wird weder gespeichert noch übertragen.

Es werden keine weiteren sensiblen Berechtigungen verwendet.

## 5. Drittanbieter
Diese App verwendet keine Analyse-Tools und keine Werbung. Drittanbieter-Dienste werden nur für die oben beschriebene Update-Prüfung über GitHub (nur GitHub-Version) und die optionale Produktsuche über Open Food Facts (nur mit Einwilligung) genutzt.

## 6. Änderungen dieser Datenschutzerklärung
Diese Datenschutzerklärung kann bei Bedarf aktualisiert werden, um Änderungen der App oder rechtliche Anforderungen abzubilden.

## 7. Kontakt
Bei Fragen zum Datenschutz können Sie den Entwickler kontaktieren.

E-Mail: hashoplist@robnice.de
