# Pomoc

ShopList pokazuje listę zakupów z Home Assistant albo listę offline zapisaną tylko na tym urządzeniu. Zmiany są na bieżąco synchronizowane z Home Assistant i innymi urządzeniami. Bez połączenia aplikacja je zapamiętuje i wysyła później.

[toc] Spis treści

## Ekran główny

![Ekran główny](main.webp)

- Nowe artykuły wpisujesz w polu „Nowy element”. Podpowiedzi pochodzą z historii produktów. Symbol obok pola wybiera dział sklepu (pusta etykieta oznacza „Brak kategorii”), „+” dodaje artykuł. Symbol skanera w polu skanuje kod kreskowy.
- Dotknij pola wyboru, aby odhaczyć artykuł. Dotknij nazwy lub zdjęcia produktu, aby otworzyć okno produktu: tytuł, dział, a przy zeskanowanych produktach zdjęcie i aliasy.
- Przytrzymaj pozycję i przeciągnij ją, aby posortować listę. Zakończone pozycje trafiają na dół i usuwa się je przyciskiem „Usuń zakończone”.
- Czy nowe artykuły trafiają na górę, czy na dół, czy widać ikony kategorii i zdjęcia produktów oraz czy pokazywać „Usuń ukończone”, ustawiasz na karcie „Listy”.

### Zmiana listy

![Menu list](list_menu.webp)

Dotknij nazwy listy w lewym górnym rogu. Dostępne są wszystkie listy zadań z Home Assistant; bieżąca jest zaznaczona.

## Skanowanie produktów

Artykuły możesz dodawać także aparatem. Funkcja jest na początku wyłączona; włączasz ją na karcie „Listy” w sekcji „Skanowanie kodów kreskowych”.

- Symbol skanera w polu „Nowy element” otwiera aparat. Trzymaj kod kreskowy w ramce; zostanie rozpoznany sam.
- Aplikacja pyta Open Food Facts, otwartą bazę danych żywności, o nazwę, zdjęcie i kategorię. Potrzebuje do tego twojej zgody: udzielasz jej przy pierwszym uruchomieniu lub na karcie „Listy” i możesz ją tam w każdej chwili cofnąć. Raz znalezione produkty zostają na urządzeniu i nie są wyszukiwane ponownie.
- Jeśli produkt jest już nieodhaczony na liście, aplikacja o tym informuje i nie dodaje drugiego artykułu.
- Aplikacja zapisuje kod kreskowy w elemencie w Home Assistant. Dzięki temu inne urządzenia z ShopList też pokazują produkt ze zdjęciem.

### Okno produktu

![Okno produktu](product.webp)

- Okno produktu otwiera się po skanowaniu i po dotknięciu artykułu. Tutaj zmieniasz tytuł i dział.
- Jako podpowiedzi masz nazwę z Open Food Facts, także z marką, oraz swoje aliasy. Alias to tytuł, który nadałeś produktowi, np. „12 x Mleko”. Przy następnym skanowaniu wybrany jest ostatnio użyty; ✕ usuwa alias.
- Aplikacja zapamiętuje wybrany dział dla produktu.
- Dotknij zdjęcia, aby zobaczyć je w dużym rozmiarze. Okrągła strzałka ponownie wczytuje dane produktu z Open Food Facts i ustawia znaleziony tam dział.
- „Skanuj dalej” dodaje artykuł i od razu znów otwiera aparat.
- W „Więcej działań” opcja „Przypisz kod kreskowy” łączy artykuł z produktem przez skanowanie, a „Szukaj w Open Food Facts” znajduje go po nazwie. Obie zastępują też już przypisany produkt.
- Informacja na dole otwiera stronę produktu. Produkty, które nie są żywnością, pochodzą z siostrzanych baz danych (Open Beauty Facts, Open Pet Food Facts, Open Products Facts).

## Sklepy: jedna kolejność na sklep

Każdy sklep jest urządzony inaczej. Sklep zapamiętuje, w jakiej kolejności przechodzisz przez działy i jakie działy w nim są.

- W sklepie lista prowadzi Twoją trasą – bez chodzenia tam i z powrotem.
- Działy, których sklep nie ma (np. stoisko z wędlinami w dyskoncie), możesz ukryć. Nie są wtedy proponowane dla nowych pozycji.
- Przykład: „Supermarket” z piekarnią przy wejściu, „Dyskont” z napojami na początku, „Targ” tylko ze świeżą żywnością.

## Łączenie list i sklepów

Każda lista ma swój sklep. Który sklep należy do której listy, ustawiasz na karcie „Listy”; listy bez sklepu używają pierwszego sklepu. Gdy zmienisz listę – w aplikacji lub na zegarku – jej pozycje od razu układają się w kolejności jej sklepu.

- Przykład: lista „Drogeria” ze sklepem „Dyskont”, lista „Targ” ze sklepem „Targ”. Wystarczy dotknąć listy i kolejność się zgadza.

## Ustawienia

Ustawienia mają pięć kart. Przełączasz je, dotykając ikony lub przesuwając palcem w bok. Zmiany połączenia, widoku listy i sklepów zatwierdzasz przyciskiem „Zapisz”; przełączniki działają od razu. (i) obok wielu ustawień objaśnia je szczegółowo.

### Połączenie

![Karta Połączenie](settings_connection.webp)

- Lista offline: lista jest tylko na tym urządzeniu, bez Home Assistant.
- Adres URL Home Assistant i długotrwały token dostępu: połączenie z Twoim serwerem. Token utworzysz w Home Assistant w swoim profilu, w sekcji „Bezpieczeństwo”.

### Listy

![Karta Listy](settings_lists.webp)

- Widok listy: „Prosty” pokazuje jedną płaską listę, „Kategoryzowany” grupuje pozycje według działów w kolejności aktywnego sklepu.
- „Pokazuj ikonę kategorii obok produktu”: po wyłączeniu ikony obok artykułów znikają. W trybie „Prosty” znika też symbol kategorii przy polu wprowadzania, a nowe artykuły nie dostają działu.
- „Nowe elementy”: „Na górze” lub „Na dole”. „Na górze” umieszcza nowe pozycje na początku także w Home Assistant, jeśli lista obsługuje zmianę kolejności – również te dodane offline. W widoku „Kategoryzowany” trafiają na początek lub koniec swojego działu.
- Przełącznik dla „Usuń zakończone” pokazuje lub ukrywa ten przycisk w aplikacji i w widżetach. Te ustawienia również zatwierdzasz przyciskiem „Zapisz”.
- Twoje listy: wszystkie listy zadań z Home Assistant, każda ze swoim sklepem.
- Tworzenie i usuwanie list wymaga tokenu administratora. Usuwać można tylko listy z integracji „Lokalna lista zadań” – w innych integracjach Home Assistant usunąłby całą integrację.
- „Skanowanie kodów kreskowych”: „Pokazuj przycisk skanowania” pokazuje skaner w polu wprowadzania. „Wyszukuj produkty w Open Food Facts” udziela lub cofa twoją zgodę. „Pokazuj zdjęcia produktów na liście” pokazuje zdjęcia zeskanowanych produktów obok artykułów.

### Sklepy

![Karta Sklepy](settings_markets.webp)

- Pole wyboru określa, który sklep edytujesz. Ołówek zmienia jego nazwę, kosz go usuwa – ostatni sklep zawsze zostaje.
- Przeciągnij działy za uchwyt w kolejności swojej trasy; przełącznik ukrywa dział.

![Dodaj sklep](market_add.webp)

„+” dodaje sklep: nowy z domyślną kolejnością albo jako kopię istniejącego sklepu, którą potem tylko dopasowujesz.

### Dane

![Karta Dane](settings_data.webp)

- Powiadomienia: aplikacja reaguje także w tle na zmiany z Home Assistant.
- Historia produktów: podstawa podpowiedzi oraz zeskanowane produkty z ich zdjęciami. Przycisk pokazuje, ile miejsca to zajmuje, i usuwa wszystko naraz.
- Kopia zapasowa i przywracanie: zaszyfrowany plik z połączeniem, sklepami, historią produktów i zeskanowanymi produktami. Zdjęcia produktów są dołączane na życzenie; pole wyboru pokazuje ich rozmiar.

## Widżety na ekranie głównym

Cztery widżety umieszczają listę na ekranie głównym: przytrzymaj ekran główny → Widżety → HomeShopList. Wszystkie pokazują bieżącą listę aplikacji, a ich rozmiar można zmieniać.

- „Lista zakupów”: lista z polem wpisywania, wyborem kategorii i zmianą listy.
- „Lista”: tylko lista zakupów.
- „Szybkie dodawanie”: tylko pole wpisywania z wyborem kategorii.
- „Wybór listy”: pokazuje bieżącą listę z liczbą otwartych elementów i ją zmienia.

### Obsługa

- Dotknięcie pola wyboru odhacza element lub cofa odhaczenie. „Usuń zakończone” pod zakończonymi elementami usuwa je po potwierdzeniu.
- Dotknięcie pola wpisywania otwiera wpisywanie tuż nad widżetem, z podpowiedziami z historii produktów. Pozostaje ono otwarte, więc możesz dodać kilka elementów po kolei.
- Symbol obok pola wybiera kategorię nowych elementów.
- Dotknięcie nazwy listy zmienia listę. Zmiana dotyczy aplikacji i wszystkich widżetów.
- Domek i strzałka w prawym górnym rogu otwierają aplikację.
- Dotknięcie „Zakończone” rozwija zakończone pozycje i ponownie je zwija.
- Kolory i krycie każdego widżetu ustawisz przy jego dodawaniu, a później w menu widżetu, jeśli launcher to obsługuje.
- Gdy aplikacja działa, widżety aktualizują się od razu. W przeciwnym razie przy użyciu i mniej więcej co 30 minut.
- Aby szybciej widzieć zmiany, włącz w ustawieniach jednego z dwóch widżetów z listą opcję „Aktualizacja na żywo”: gdy telefon jest odblokowany, zmiany pojawiają się w ciągu kilku sekund. Gdy jest wyłączona, przycisk odświeżania u góry widżetu wczytuje listę ponownie.
- Ustawienia z karty „Listy” obowiązują także w widżetach: ikony i wybór kategorii, pozycja nowych elementów oraz „Usuń zakończone”.

## Bez połączenia

- Bez połączenia możesz dalej odhaczać i dodawać pozycje. Zmiany pozostają przypisane do swojej listy i są wysyłane, gdy tylko połączenie wróci.

## Zegarek (Wear OS)

![Zegarek](wear.webp)

- Zegarek automatycznie przejmuje z telefonu połączenie, listy i sklepy.
- W lewym górnym rogu zmieniasz listę – telefon zmienia ją razem z zegarkiem. Pośrodku widać liczbę pozostałych pozycji, „+” dodaje pozycję.
- Dotknij pozycji, aby ją odhaczyć. „Usuń zakończone” na końcu listy usuwa odhaczone pozycje. Zakończone pozycje są zwinięte. Dotknij „Zakończone”, aby je pokazać.
- Bez połączenia zegarek działa dalej z ostatnio wczytaną listą; kółko wokół liczby staje się pomarańczowe. Zmiany są wysyłane, gdy tylko połączenie wróci.
- Kafelek pokazuje liczbę pozostałych pozycji bieżącej listy.

### Dodawanie pozycji

- „+” otwiera wprowadzanie tekstu na zegarku – klawiaturę lub głos, zależnie od zegarka – z najczęściej używanymi produktami jako podpowiedziami.
- Znane produkty automatycznie dostają swoją kategorię.
- Dla nowych produktów wybierasz kategorię za pomocą ikony. Widoczne są kategorie aktywne w sklepie bieżącej listy, w jego kolejności. ✕ dodaje pozycję bez kategorii, „Wstecz” anuluje.
