# Home ShopList (Android)

## Wichtiger Hinweis zum Update

- Ab Version `1.8` verwendet die App eine neue App-ID.
- Wenn du aktuell eine Version unter `1.8` nutzt, kannst du nicht direkt per In-App-Update auf `1.8` aktualisieren.
- Bitte deinstalliere in diesem Fall zuerst die alte App und installiere danach Version `1.8` oder neuer manuell neu.
- Danach funktionieren künftige Updates auch wieder ganz normal in der App.

---

Standalone-Android-App für die **Home Assistant Todo-Listen** mit Live-Updates über die Home Assistant WebSocket API.

---

## Inhaltsverzeichnis

- [Installation](#installation)
- [Long-Lived Access Token in Home Assistant erstellen](#long-lived-access-token-in-home-assistant-erstellen)
- [Konfiguration](#konfiguration)
- [Items kategorisieren](#items-kategorisieren)
- [Items umbenennen](#items-umbenennen)
- [Items sortieren](#items-sortieren)
- [Settings](#settings)
- [Erledigte Items löschen](#erledigte-items-löschen)
- [Widgets auf dem Startbildschirm](#widgets-auf-dem-startbildschirm)
- [Wear OS Companion App](#wear-os-companion-app)
- [Screenshots](#screenshots)
- [Unterstützen](#unterstützen)
---

## Installation

<a href="https://play.google.com/store/apps/details?id=de.robnice.homeshoplist"><img alt="Jetzt bei Google Play" src="https://play.google.com/intl/en_us/badges/static/images/badges/de_badge_web_generic.png" height="80"></a>

Hol dir die App bei **[Google Play](https://play.google.com/store/apps/details?id=de.robnice.homeshoplist)**.

Alternativ kannst du die aktuelle APK aus den **[Releases](https://github.com/robNice/HA-ShopList/releases)** herunterladen.

---

## Long-Lived Access Token in Home Assistant erstellen

Damit sich die App mit Home Assistant verbinden kann, wird ein **Long-Lived Access Token** benötigt.

So erstellst du ihn:

1. Öffne deine **Home Assistant Oberfläche**
2. Klicke unten links auf dein **Benutzerprofil**
3. Scrolle zum Abschnitt **Long-Lived Access Tokens**
4. Klicke auf **Create Token**
5. Vergib einen Namen (z. B. `Home Shopping List`)
6. Kopiere den erzeugten Token

⚠️ Der Token wird **nur einmal angezeigt**. Speichere ihn daher direkt ab.

---

## Konfiguration

Beim ersten Start öffnet sich automatisch der **Settings-Screen**.

Dort müssen folgende Einstellungen gesetzt werden:

### Home Assistant URL
Die URL deiner Home Assistant Instanz (inkl. eventuellen Port).  
Die App normalisiert die URL automatisch.

### Token
Hier wird der zuvor erzeugte **Long-Lived Access Token** eingefügt.

### Liste

Nach Eingabe von URL und Token lädt die App automatisch alle verfügbaren **Home Assistant Todo-Listen (`todo.*`)**.

Diese erscheinen als **Dropdown-Auswahl**.

Die ausgewählte Liste wird gespeichert und beim nächsten Start automatisch wieder verwendet.

---

## Items kategorisieren

Items können auf mehreren Wegen Kategorien zugewiesen werden.

### Beim Hinzufügen

Vor dem Hinzufügen kann neben dem Eingabefeld die gewünschte Kategorie ausgewählt werden.

### In der Liste

Offene Items lassen sich direkt in der Liste kategorisieren:

1. Ein Item in eine andere Kategorie einsortieren, um Position und Kategorie gleichzeitig zu ändern
2. Die Kategorie über den Kategorie-Button am Item ändern

---

## Items umbenennen

Ein vorhandenes Item kann direkt in der Liste umbenannt werden.

Vorgehen:

1. Auf den **Item-Text tippen**
2. Das Eingabefeld erscheint
3. Neuen Namen eingeben
4. Mit **Enter / Done** bestätigen

Die Änderung wird sofort an Home Assistant übertragen.

---

## Items sortieren

Offene Items können per **Drag & Drop** neu sortiert werden.

Vorgehen:

1. Ein Item **lange gedrückt halten**
2. Item an die gewünschte Position ziehen
3. Loslassen

Die neue Reihenfolge wird automatisch in Home Assistant gespeichert.

---

## Settings

Im Settings-Screen gibt es außerdem Optionen für Listenanzeige und Bereiche.

### Listenanzeige

Die Liste kann wahlweise angezeigt werden als:

- **Simpel**
- **Kategorisiert**

### Weitere Listenoptionen

- **Kategorie-Icon neben dem Produkt anzeigen:** Ausgeschaltet verschwinden die Icons neben den Items. In der simplen Ansicht entfällt dann auch die Kategorieauswahl neben dem Eingabefeld, und neue Items bekommen keine Kategorie.
- **Position neuer Einträge:** **Oben** oder **Unten**. „Oben“ setzt neue Items auch in Home Assistant an den Anfang, sofern die Liste das Umsortieren unterstützt – auch offline hinzugefügte. In der kategorisierten Ansicht stehen sie zuerst bzw. zuletzt in ihrer Kategorie.
- **Schaltfläche „Erledigte löschen“ anzeigen:** blendet die Schaltfläche in der App und in den Widgets ein oder aus.

Diese Optionen gelten auch für die Widgets auf dem Startbildschirm und werden mit **Speichern** übernommen.

### Bereichseditor

Im Bereichseditor lassen sich:

- Bereiche aktivieren oder deaktivieren
- die Reihenfolge der Bereiche ändern

---

## Erledigte Items löschen

Erledigte Items können gesammelt entfernt werden.

Vorgehen:

1. Zum unteren Bereich der Liste scrollen
2. **„Erledigte löschen“** auswählen
3. Löschvorgang im Dialog bestätigen

Alle erledigten Items werden anschließend aus der Liste entfernt.

---

## Widgets auf dem Startbildschirm

Vier Widgets bringen die Liste auf den Startbildschirm: lange auf den Startbildschirm drücken → **Widgets** → **HomeShopList**. Alle zeigen die aktuelle Liste der App, ihre Größe lässt sich anpassen.

- **Einkaufsliste:** Liste mit Eingabefeld, Kategoriewahl und Listenwechsel
- **Liste:** nur die Einkaufsliste
- **Schnell hinzufügen:** nur das Eingabefeld mit Kategoriewahl
- **Listenwahl:** zeigt die aktuelle Liste mit der Zahl offener Items und wechselt sie

### Bedienung

- Ein Tipp auf das Kästchen hakt ein Item ab oder wieder an. **Erledigte löschen** entfernt die erledigten Items nach einer Rückfrage.
- Ein Tipp auf das Eingabefeld öffnet die Eingabe direkt über dem Widget, mit Vorschlägen aus der Produkthistorie. Sie bleibt offen, so lassen sich mehrere Items nacheinander eingeben.
- Ein Tipp auf den Listennamen wechselt die Liste. Der Wechsel gilt für die App und alle Widgets.
- Farben und Deckkraft lassen sich für jedes Widget beim Hinzufügen einstellen, später über das Widget-Menü, wenn der Launcher es unterstützt.
- Solange die App läuft, aktualisieren sich die Widgets sofort. Sonst beim Antippen und etwa alle 30 Minuten.
- **Live aktualisieren:** „Einkaufsliste“ und „Liste“ haben diesen Schalter in den Widget-Einstellungen. Solange das Handy entsperrt ist, erscheinen Änderungen innerhalb von Sekunden. Ist er aus, lädt der Aktualisieren-Knopf oben im Widget die Liste neu.
- Die Listenoptionen aus den Einstellungen (Kategorie-Icons und Kategoriewahl, Position neuer Einträge, „Erledigte löschen“) gelten auch für die Widgets.

---

## Wear OS Companion App

Die App enthält eine **Wear OS Companion App** für den schnellen Zugriff auf deine Einkaufsliste direkt von der Uhr aus.

### Funktionen

- Items abhaken und wieder öffnen; erledigte Items lassen sich einklappen
- Items hinzufügen, mit deinen meistgenutzten Produkten als Vorschläge
- Listen wechseln – das Handy wechselt mit
- Bleibt im Hintergrund aktuell, damit das Handy auch zu Hause bleiben kann: Die Uhr prüft etwa alle 15 Minuten, ob es Änderungen gibt (Android kann das verzögern), und fragt das Handy, wenn sie Home Assistant selbst nicht erreicht. Solange die Handy-App geöffnet ist, kommen Änderungen innerhalb weniger Sekunden an
- Funktioniert offline mit der zuletzt geladenen Liste: Änderungen werden gesendet, sobald die Verbindung wieder da ist
- Kategorisierte Ansicht mit Bereichs-Icons (spiegelt den in der Handy-App eingestellten Anzeigemodus)
- Alle erledigten Items löschen (mit Bestätigungsdialog)
- Einstellungen (URL, Token, Liste, Anzeigemodus) werden automatisch von der Handy-App übertragen — keine manuelle Konfiguration an der Uhr notwendig

### Installation

Die Uhr-App ist eine eigene App und **nicht** in der Handy-APK enthalten. Handy- und Uhr-App müssen aus derselben Quelle stammen (beide aus Google Play oder beide von GitHub), sonst können sie keine Daten austauschen.

- **Google Play:** HomeShopList auf der Uhr aus dem Play Store der Uhr installieren.
- **GitHub:** `homeShopList-wear-<version>.apk` auf der Uhr installieren, z. B. mit `adb install`. Ein Release enthält sie nur, wenn sich die Uhr-App geändert hat; sonst die aus dem letzten Release nehmen, das sie enthält.

> Die Handy-App muss **nicht geöffnet** sein, damit die Uhr-App funktioniert. Die Einstellungen werden im Hintergrund auf die Uhr übertragen.

### Kachel

Zusätzlich zur App steht eine **Kachel** für das Zifferblatt-Karussell zur Verfügung.

- Zeigt den Listennamen, die Zahl offener Items und einen Fortschrittsring
- Ein Tipp öffnet die Liste in der Uhr-App
- Aktualisiert sich, wenn sich die Liste in der Handy- oder Uhr-App ändert, und regelmäßig im Hintergrund

**Kachel hinzufügen:**

1. Zifferblatt lang drücken
2. Nach links zum Kachel-Karussell wischen
3. Auf **+** tippen
4. **Home ShopList** auswählen

---

## Screenshots
<img src="docs/hsl_dark_categories.png" alt="Dark mode categories" width="250">
<img src="docs/hsl_dark_categorized.png" alt="Dark mode categorized list" width="250">
<img src="docs/hsl_dark_categorized_completed.png" alt="Dark mode categorized completed items" width="250">
<img src="docs/hsl_dark_simple.png" alt="Dark mode simple list" width="250">
<img src="docs/hsl_dark_simple_completed.png" alt="Dark mode simple completed items" width="250">
<img src="docs/hsl_light_categories.png" alt="Light mode categories" width="250">
<img src="docs/hsl_light_categorized.png" alt="Light mode categorized list" width="250">
<img src="docs/hsl_light_categorized_completed.png" alt="Light mode categorized completed items" width="250">
<img src="docs/hsl_light_simple.png" alt="Light mode simple list" width="250">
<img src="docs/hsl_light_simple_completed.png" alt="Light mode simple completed items" width="250">

---

## Unterstützen

Wenn dir die App gefällt und du die Weiterentwicklung unterstützen möchtest, kannst du mir auf Ko-fi einen Kaffee spendieren. In der App führt auch die Kaffeetasse unten in den Einstellungen dorthin:

[![Support me on Ko-fi](https://img.shields.io/badge/Ko--fi-Support%20me-FF5E5B?logo=ko-fi&logoColor=white)](https://ko-fi.com/robnice)
