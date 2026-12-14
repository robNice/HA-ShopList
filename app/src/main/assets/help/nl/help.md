# Help

ShopList toont een boodschappenlijst uit Home Assistant, of een offline lijst die alleen op dit apparaat staat. Wijzigingen worden live gesynchroniseerd met Home Assistant en alle andere apparaten. Zonder verbinding bewaart de app ze en verstuurt ze later.

[toc] Inhoud

## Het hoofdscherm

![Hoofdscherm](main.webp)

- Typ nieuwe artikelen in het veld ‘Nieuw item’. Suggesties komen uit je productgeschiedenis. Het symbool naast het veld kiest de afdeling van de winkel (een leeg label betekent ‘Geen categorie’), ‘+’ voegt het artikel toe. Het scannersymbool in het veld scant een barcode.
- Tik op het vakje om een artikel af te vinken. Tik op de naam of de productafbeelding om het productvenster te openen: titel, afdeling en bij gescande producten afbeelding en aliassen.
- Houd een item ingedrukt en sleep het om de lijst te sorteren. Afgevinkte items komen onderaan en verdwijnen met “Voltooide items wissen”.
- Of nieuwe artikelen bovenaan of onderaan komen, of categoriepictogrammen en productafbeeldingen verschijnen en of ‘Voltooide wissen’ wordt getoond, stel je in op het tabblad ‘Lijsten’ in.

### Van lijst wisselen

![Lijstmenu](list_menu.webp)

Tik linksboven op de lijstnaam. Alle takenlijsten uit Home Assistant worden aangeboden; de huidige is aangevinkt.

## Producten scannen

Je kunt artikelen ook met de camera toevoegen. De functie staat eerst uit; zet hem aan op het tabblad ‘Lijsten’ onder ‘Barcodescan’.

- Het scannersymbool in het veld ‘Nieuw item’ opent de camera. Houd de barcode in het kader; hij wordt vanzelf herkend.
- De app vraagt Open Food Facts, een open voedingsdatabase, om naam, afbeelding en categorie. Daarvoor is je toestemming nodig: je geeft die bij de eerste start of op het tabblad ‘Lijsten’ en kunt hem daar altijd weer intrekken. Eenmaal gevonden producten blijven op het apparaat en worden niet opnieuw opgevraagd.
- Staat het product al open op de lijst, dan meldt de app dat en voegt geen tweede artikel toe.
- De app slaat de barcode op in het item in Home Assistant. Zo tonen ook andere apparaten met ShopList het product met afbeelding.

### Het productvenster

![Productvenster](product.webp)

- Het productvenster opent na een scan en als je op een artikel tikt. Hier wijzig je titel en afdeling.
- Als suggesties staan de naam van Open Food Facts, ook met merk, en je aliassen klaar. Een alias is een titel die je een product hebt gegeven, bijvoorbeeld ‘12 x Melk’. Bij de volgende scan is de laatst gebruikte voorgeselecteerd; ✕ verwijdert een alias.
- De app onthoudt de gekozen afdeling voor het product.
- Tik op de afbeelding om hem groot te zien. De ronde pijl laadt de productgegevens opnieuw van Open Food Facts en zet de afdeling die daar gevonden wordt.
- ‘Volgende scannen’ voegt het artikel toe en opent meteen weer de camera.
- Onder ‘Meer acties’ koppelt ‘Barcode koppelen’ het artikel met een scan aan een product, ‘Zoeken bij Open Food Facts’ vindt het via zijn naam. Beide vervangen ook een al gekoppeld product.
- De vermelding onderaan opent de productpagina. Producten die geen levensmiddelen zijn, komen uit de zusterdatabanken (Open Beauty Facts, Open Pet Food Facts, Open Products Facts).

## Winkels: één volgorde per winkel

Elke winkel is anders ingedeeld. Een winkel onthoudt in welke volgorde je door de afdelingen loopt en welke afdelingen er zijn.

- In de winkel volgt de lijst je route – geen heen-en-weer gelopen.
- Afdelingen die een winkel niet heeft (bijv. een vleeswarentoonbank bij de discounter) kun je verbergen. Ze worden dan niet meer aangeboden voor nieuwe items.
- Voorbeeld: “Supermarkt” met de bakker bij de ingang, “Discounter” met eerst de dranken, “Markt” met alleen verse producten.

## Lijsten en winkels koppelen

Elke lijst heeft zijn winkel. Welke winkel bij welke lijst hoort, stel je in op het tabblad “Lijsten”; lijsten zonder winkel gebruiken de eerste winkel. Wissel je van lijst – in de app of op het horloge –, dan worden de items meteen gesorteerd in de volgorde van die winkel.

- Voorbeeld: lijst “Drogist” met winkel “Discounter”, lijst “Markt” met winkel “Markt”. Eén tik op de lijst en de volgorde klopt.

## De instellingen

De instellingen hebben vijf tabbladen. Je wisselt door op een pictogram te tikken of opzij te vegen. Wijzigingen aan verbinding, lijstweergave en winkels pas je toe met “Opslaan”; schakelaars werken meteen. De (i) naast veel instellingen legt ze uitgebreid uit.

### Verbinding

![Tabblad Verbinding](settings_connection.webp)

- Offline lijst: de lijst staat alleen op dit apparaat, zonder Home Assistant.
- Home Assistant-URL en toegangstoken met lange levensduur: de verbinding met je server. Het token maak je in Home Assistant in je profiel onder “Beveiliging”.

### Lijsten

![Tabblad Lijsten](settings_lists.webp)

- Lijstweergave: “Eenvoudig” toont één platte lijst, “Gecategoriseerd” groepeert de items per afdeling in de volgorde van de actieve winkel.
- ‘Categoriepictogram naast het product tonen’: uitgeschakeld verdwijnen de pictogrammen naast de artikelen. Bij ‘Eenvoudig’ verdwijnt dan ook het categoriesymbool naast het invoerveld en krijgen nieuwe artikelen geen afdeling.
- “Nieuwe items”: “Bovenaan” of “Onderaan”. “Bovenaan” zet nieuwe items ook in Home Assistant vooraan als de lijst herschikken ondersteunt, ook items die offline zijn toegevoegd. Bij “Gecategoriseerd” staan ze eerst of laatst in hun afdeling.
- De schakelaar voor “Voltooide items wissen” toont of verbergt die knop in de app en in de widgets. Ook deze instellingen neem je over met “Opslaan”.
- Jouw lijsten: alle takenlijsten uit Home Assistant, elk met zijn winkel.
- Lijsten aanmaken en verwijderen kan alleen met het token van een beheerder. Alleen lijsten van de integratie “Lokale takenlijst” kunnen worden verwijderd – bij andere integraties zou Home Assistant de hele integratie verwijderen.
- ‘Barcodescan’: ‘Scanknop tonen’ toont de scanner in het invoerveld. ‘Producten opzoeken bij Open Food Facts’ geeft of trekt je toestemming in. ‘Productafbeeldingen in de lijst tonen’ toont de afbeeldingen van gescande producten naast de artikelen.

### Winkels

![Tabblad Winkels](settings_markets.webp)

- Het keuzeveld bepaalt welke winkel je bewerkt. Het potlood hernoemt hem, de prullenbak verwijdert hem – de laatste winkel blijft altijd bestaan.
- Sleep afdelingen aan de greep in de volgorde van je route; de schakelaar verbergt een afdeling.

![Winkel toevoegen](market_add.webp)

“+” voegt een winkel toe: nieuw met de standaardvolgorde, of als kopie van een bestaande winkel die je dan alleen nog aanpast.

### Gegevens

![Tabblad Gegevens](settings_data.webp)

- Meldingen: de app reageert ook op de achtergrond op wijzigingen uit Home Assistant.
- Productgeschiedenis: de basis voor suggesties, plus de gescande producten met hun afbeeldingen. De knop toont hoeveel ruimte dat inneemt en wist alles in één keer.
- Back-up maken en herstellen: een versleuteld bestand met verbinding, winkels, productgeschiedenis en gescande producten. Productafbeeldingen gaan op verzoek mee; het selectievakje toont hun grootte.

## Widgets op het startscherm

Vier widgets zetten de lijst op het startscherm: lang drukken op het startscherm → Widgets → HomeShopList. Ze tonen allemaal de huidige lijst van de app en hun grootte is aan te passen.

- „Boodschappenlijst”: lijst met invoerveld, categoriekeuze en lijstwissel.
- „Lijst”: alleen de boodschappenlijst.
- „Snel toevoegen”: alleen het invoerveld met categoriekeuze.
- „Lijstwissel”: toont de huidige lijst met het aantal open items en wisselt die.

### Bediening

- Een tik op het vakje vinkt een item af of weer aan. „Voltooide items wissen” onder de voltooide items verwijdert ze na een bevestiging.
- Een tik op het invoerveld opent de invoer direct boven de widget, met suggesties uit je productgeschiedenis. Die blijft open, zo voeg je meerdere items na elkaar toe.
- Het symbool naast het veld kiest de categorie voor nieuwe items.
- Een tik op de lijstnaam wisselt de lijst. De wissel geldt voor de app en alle widgets.
- Het huis en de pijl rechtsboven openen de app.
- Tik op „Voltooid” om de voltooide items uit te klappen en weer in te klappen.
- Stel de kleuren en dekking van elke widget in bij het toevoegen, of later via het widgetmenu als je launcher dat ondersteunt.
- Zolang de app draait, worden de widgets meteen bijgewerkt. Anders als je ze gebruikt en ongeveer elke 30 minuten.
- Voor snellere wijzigingen hebben de twee widgets met de lijst in hun instellingen de optie „Live bijwerken”: zolang de telefoon ontgrendeld is, verschijnen wijzigingen binnen enkele seconden. Staat die uit, dan laadt de vernieuwknop bovenaan de widget de lijst opnieuw.
- De instellingen op het tabblad “Lijsten” gelden ook voor de widgets: categorie-iconen en categoriekeuze, positie van nieuwe items en “Voltooide items wissen”.

## Offline

- Zonder verbinding kun je gewoon afvinken en toevoegen. Wijzigingen blijven bij hun lijst en worden verstuurd zodra de verbinding terug is.

## Het horloge (Wear OS)

![Horloge](wear.webp)

- Het horloge neemt de verbinding, lijsten en winkels automatisch over van de telefoon.
- Linksboven wissel je van lijst; de telefoon wisselt mee. In het midden zie je het aantal open items; „+” voegt een item toe.
- Tik op een item om het af te vinken. „Voltooide items wissen” aan het einde van de lijst verwijdert de afgevinkte items. Voltooide items zijn ingeklapt. Tik op „Voltooid” om ze te tonen.
- Zonder verbinding werkt het horloge verder met de laatst geladen lijst; de cirkel rond het getal wordt dan oranje. Wijzigingen worden verstuurd zodra de verbinding terug is.
- De tegel toont het aantal open items van de huidige lijst.

### Items toevoegen

- „+” opent de tekstinvoer van het horloge – toetsenbord of spraak, afhankelijk van het horloge – met je meest gebruikte producten als suggesties.
- Bekende producten krijgen automatisch hun categorie.
- Voor nieuwe producten kies je de categorie via het pictogram. Je ziet de categorieën die actief zijn in de winkel van de huidige lijst, in de volgorde van die winkel. ✕ voegt het item zonder categorie toe, „Terug” annuleert.
