# Hilfe

ShopList zeigt eine Einkaufsliste aus Home Assistant – oder eine Offline-Liste, die nur auf diesem Gerät gespeichert ist. Änderungen werden live mit Home Assistant und allen anderen Geräten abgeglichen. Ohne Verbindung merkt sich die App sie und sendet sie später.

[toc] Inhalt

## Der Hauptbildschirm

![Hauptbildschirm](main.webp)

- Neue Artikel gibst du im Feld „Neuer Eintrag“ ein. Vorschläge kommen aus deiner Produkthistorie. Das Symbol neben dem Feld wählt den Bereich im Laden (ein leeres Etikett heißt „Keine Kategorie“), „+“ fügt den Artikel hinzu. Das Scanner-Symbol im Feld scannt einen Barcode.
- Ein Tipp auf das Kästchen hakt einen Artikel ab. Ein Tipp auf den Namen oder das Produktbild öffnet den Produkt-Dialog: Titel, Bereich und bei gescannten Produkten Bild und Aliase.
- Lange drücken und ziehen sortiert die Liste. Erledigte Artikel sammeln sich unten und werden mit „Erledigte löschen“ entfernt.
- Ob neue Artikel oben oder unten landen, ob Kategorie-Icons und Produktbilder erscheinen und ob „Erledigte löschen“ angezeigt wird, stellst du im Reiter „Listen“ ein.

### Liste wechseln

![Listen-Menü](list_menu.webp)

Tippe oben links auf den Listennamen. Angeboten werden alle To-do-Listen aus Home Assistant, die aktuelle ist mit Haken markiert.

## Produkte scannen

Artikel fügst du auch mit der Kamera hinzu. Die Funktion ist anfangs aus; du schaltest sie im Reiter „Listen“ unter „Barcode-Scan“ ein.

- Das Scanner-Symbol im Feld „Neuer Eintrag“ öffnet die Kamera. Halte den Barcode in den Rahmen; er wird von selbst erkannt.
- Die App fragt Open Food Facts, eine offene Lebensmitteldatenbank, nach Name, Bild und Kategorie. Dafür braucht sie deine Zustimmung: Du gibst sie beim ersten Start oder im Reiter „Listen“ und kannst sie dort jederzeit entziehen. Einmal gefundene Produkte bleiben auf dem Gerät und werden nicht erneut abgefragt.
- Steht das Produkt schon offen auf der Liste, meldet die App das und legt keinen zweiten Eintrag an.
- Den Barcode speichert die App im Eintrag in Home Assistant. So zeigen auch andere Geräte mit ShopList das Produkt mit Bild.

### Der Produkt-Dialog

![Produkt-Dialog](product.webp)

- Der Produkt-Dialog öffnet sich nach einem Scan und wenn du einen Artikel antippst. Hier änderst du Titel und Bereich.
- Als Vorschläge stehen der Name von Open Food Facts, auch mit Marke, und deine Aliase bereit. Ein Alias ist ein Titel, den du einem Produkt gegeben hast, zum Beispiel „12 x Milch“. Beim nächsten Scan ist der zuletzt benutzte vorausgewählt; ✕ löscht einen Alias.
- Den gewählten Bereich merkt sich die App für das Produkt.
- Ein Tipp auf das Bild zeigt es groß. Der Kreispfeil lädt die Produktdaten neu von Open Food Facts und setzt den Bereich, der dort gefunden wird.
- „Weiter scannen“ fügt den Artikel hinzu und öffnet gleich wieder die Kamera.
- Unter „Weitere Aktionen“ verknüpft „Barcode zuordnen“ den Artikel per Scan mit einem Produkt, „Bei Open Food Facts suchen“ findet es über seinen Namen. Beides ersetzt auch ein schon zugeordnetes Produkt.
- Der Hinweis unten öffnet die Produktseite. Produkte, die keine Lebensmittel sind, kommen aus den Schwester-Datenbanken (Open Beauty Facts, Open Pet Food Facts, Open Products Facts).

## Märkte: eine Reihenfolge pro Laden

Jeder Laden ist anders aufgebaut. Ein Markt speichert, in welcher Reihenfolge du die Bereiche abläufst und welche Bereiche es dort gibt.

- Im Laden folgt die Liste deinem Weg – kein Hin- und Herlaufen.
- Bereiche, die es im Laden nicht gibt (z. B. eine Frischetheke beim Discounter), kannst du ausblenden. Sie werden dann für neue Artikel nicht mehr angeboten.
- Beispiel: „Supermarkt“ mit der Bäckerei am Eingang, „Discounter“ mit Getränken zuerst, „Wochenmarkt“ nur mit frischen Lebensmitteln.

## Listen mit Märkten verbinden

Jede Liste hat ihren Markt. Welcher Markt zu welcher Liste gehört, legst du im Reiter „Listen“ fest; Listen ohne Zuordnung verwenden den ersten Markt. Wechselst du die Liste – in der App oder auf der Uhr –, werden ihre Artikel sofort in der Reihenfolge ihres Markts sortiert.

- Beispiel: Liste „Drogerie“ mit Markt „Discounter“, Liste „Wochenmarkt“ mit Markt „Wochenmarkt“. Ein Tipp auf die Liste genügt, und die Reihenfolge stimmt.

## Die Einstellungen

Die Einstellungen haben fünf Reiter. Du wechselst per Tipp auf ein Symbol oder durch seitliches Wischen. Änderungen an Verbindung, Listenanzeige und Märkten übernimmst du mit „Speichern“; Schalter wirken sofort. Das (i) neben vielen Einstellungen erklärt sie ausführlich.

### Verbindung

![Reiter Verbindung](settings_connection.webp)

- Offline-Liste: Die Liste liegt nur auf diesem Gerät, ohne Home Assistant.
- Home-Assistant-URL und langlebiges Zugriffstoken: die Verbindung zu deinem Server. Das Token erstellst du in Home Assistant in deinem Profil unter „Sicherheit“.

### Listen

![Reiter Listen](settings_lists.webp)

- Listenanzeige: „Simpel“ zeigt eine flache Liste, „Kategorisiert“ gruppiert die Artikel nach Bereichen in der Reihenfolge des aktiven Markts.
- „Kategorie-Icon neben dem Produkt anzeigen“: Ausgeschaltet verschwinden die Icons neben den Artikeln. Bei „Simpel“ entfällt dann auch das Kategorie-Symbol am Eingabefeld, und neue Artikel bekommen keinen Bereich.
- „Neue Einträge“: „Oben“ oder „Unten“. „Oben“ setzt neue Artikel auch in Home Assistant an den Anfang, sofern die Liste das Umsortieren unterstützt – auch offline hinzugefügte. Bei „Kategorisiert“ stehen sie zuerst bzw. zuletzt in ihrem Bereich.
- Der Schalter für „Erledigte löschen“ blendet diese Schaltfläche in der App und in den Widgets ein oder aus. Auch diese Einstellungen übernimmst du mit „Speichern“.
- Deine Listen: alle To-do-Listen aus Home Assistant, jeweils mit ihrem Markt.
- Listen anlegen und löschen geht nur mit dem Token eines Administrators. Löschen lassen sich nur Listen der Integration „Lokale To-do-Liste“ – bei anderen Integrationen würde Home Assistant die ganze Integration entfernen.
- „Barcode-Scan“: „Scan-Schaltfläche anzeigen“ blendet den Scanner im Eingabefeld ein. „Produkte bei Open Food Facts nachschlagen“ gibt oder entzieht deine Zustimmung. „Produktbilder in der Liste anzeigen“ zeigt die Bilder gescannter Produkte neben den Artikeln.

### Märkte

![Reiter Märkte](settings_markets.webp)

- Das Auswahlfeld wählt, welchen Markt du bearbeitest. Der Stift benennt ihn um, der Papierkorb löscht ihn – der letzte Markt bleibt immer erhalten.
- Ziehe Bereiche am Griff in die Reihenfolge deines Weges; der Schalter blendet einen Bereich aus.

![Markt hinzufügen](market_add.webp)

„+“ legt einen Markt an: neu mit der Standard-Reihenfolge oder als Kopie eines vorhandenen Markts, den du dann nur noch anpasst.

### Daten

![Reiter Daten](settings_data.webp)

- Benachrichtigungen: Die App reagiert auch im Hintergrund auf Änderungen aus Home Assistant.
- Produkthistorie: Grundlage für die Vorschläge, dazu die gescannten Produkte mit ihren Bildern. Die Schaltfläche zeigt, wie viel Platz das belegt, und löscht alles auf einmal.
- Sichern und wiederherstellen: eine verschlüsselte Datei mit Verbindung, Märkten, Produkthistorie und gescannten Produkten. Produktbilder sichert die App auf Wunsch mit; die Checkbox zeigt ihre Größe.

## Widgets auf dem Startbildschirm

Vier Widgets bringen die Liste auf den Startbildschirm: lange auf den Startbildschirm drücken → Widgets → HomeShopList. Alle zeigen die aktuelle Liste der App, ihre Größe lässt sich anpassen.

- „Einkaufsliste“: Liste mit Eingabefeld, Kategoriewahl und Listenwechsel.
- „Liste“: nur die Einkaufsliste.
- „Schnell hinzufügen“: nur das Eingabefeld mit Kategoriewahl.
- „Listenwahl“: zeigt die aktuelle Liste mit der Zahl offener Artikel und wechselt sie.

### Bedienung

- Ein Tipp auf das Kästchen hakt einen Artikel ab oder wieder an. „Erledigte löschen“ unter den erledigten Artikeln entfernt sie nach einer Rückfrage.
- Ein Tipp auf das Eingabefeld öffnet die Eingabe direkt über dem Widget, mit Vorschlägen aus der Produkthistorie. Sie bleibt offen, so gibst du mehrere Artikel nacheinander ein.
- Das Symbol neben dem Feld wählt die Kategorie für neue Artikel.
- Ein Tipp auf den Listennamen wechselt die Liste. Der Wechsel gilt für die App und alle Widgets.
- Haus und Pfeil oben rechts öffnen die App.
- Ein Tipp auf „Erledigt“ klappt die erledigten Artikel aus und wieder ein.
- Farben und Deckkraft stellst du für jedes Widget beim Hinzufügen ein. Später geht das über das Widget-Menü, wenn dein Launcher es unterstützt.
- Solange die App läuft, aktualisieren sich die Widgets sofort. Sonst beim Antippen und etwa alle 30 Minuten.
- Für schnellere Änderungen gibt es bei „Einkaufsliste“ und „Liste“ in den Widget-Einstellungen den Schalter „Live aktualisieren“: Solange das Handy entsperrt ist, erscheinen Änderungen innerhalb von Sekunden. Ist er aus, lädt der Aktualisieren-Knopf oben im Widget die Liste neu.
- Die Einstellungen aus dem Reiter „Listen“ gelten auch für die Widgets: Kategorie-Icons und Kategoriewahl, Position neuer Artikel und „Erledigte löschen“.

## Ohne Verbindung

- Ohne Verbindung kannst du weiter abhaken und hinzufügen. Änderungen bleiben ihrer Liste zugeordnet und werden gesendet, sobald die Verbindung wieder steht.

## Die Uhr (Wear OS)

![Uhr](wear.webp)

- Die Uhr übernimmt Verbindung, Listen und Märkte automatisch vom Handy.
- Oben links wechselst du die Liste – das Handy wechselt mit. In der Mitte steht die Zahl der offenen Artikel, „+“ fügt einen Artikel hinzu.
- Ein Tipp auf einen Artikel hakt ihn ab. „Erledigte löschen“ am Ende der Liste entfernt die erledigten Artikel. Erledigte Artikel sind eingeklappt. Ein Tipp auf „Erledigt“ zeigt sie an.
- Ohne Verbindung arbeitet die Uhr mit der zuletzt geladenen Liste weiter; der Kreis um die Zahl wird dann orange. Änderungen werden gesendet, sobald die Verbindung wieder steht.
- Die Kachel zeigt die Zahl der offenen Artikel der aktuellen Liste.

### Artikel hinzufügen

- „+“ öffnet die Texteingabe der Uhr – je nach Uhr Tastatur oder Spracheingabe – mit deinen häufigsten Produkten als Vorschläge.
- Bekannte Produkte bekommen ihre Kategorie automatisch.
- Für neue Produkte wählst du die Kategorie per Symbol. Angeboten werden die Kategorien, die im Markt der aktuellen Liste aktiv sind, in seiner Reihenfolge. ✕ fügt den Artikel ohne Kategorie hinzu, „Zurück“ bricht ab.
