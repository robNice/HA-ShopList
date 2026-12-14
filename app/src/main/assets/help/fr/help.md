# Aide

ShopList affiche une liste de courses de Home Assistant, ou une liste hors ligne enregistrée uniquement sur cet appareil. Les modifications sont synchronisées en direct avec Home Assistant et les autres appareils. Sans connexion, l’application les garde et les envoie plus tard.

[toc] Sommaire

## L’écran principal

![Écran principal](main.webp)

- Saisis les nouveaux articles dans le champ « Nouvel élément ». Les suggestions viennent de ton historique des produits. Le symbole à côté du champ choisit le rayon du magasin (une étiquette vide signifie « Aucune catégorie »), « + » ajoute l’article. Le symbole du scanner dans le champ scanne un code-barres.
- Appuie sur la case pour cocher un article. Appuie sur le nom ou l’image du produit pour ouvrir la boîte de dialogue du produit : titre, rayon et, pour les produits scannés, image et alias.
- Appuyez longuement sur un article puis faites-le glisser pour trier la liste. Les articles terminés sont regroupés en bas et retirés avec « Supprimer les éléments terminés ».
- L’onglet « Listes » règle si les nouveaux articles vont en haut ou en bas, si les icônes de catégorie et les images des produits apparaissent et si « Effacer les terminés » est affiché.

### Changer de liste

![Menu des listes](list_menu.webp)

Touchez le nom de la liste en haut à gauche. Toutes les listes de tâches de Home Assistant sont proposées ; la liste actuelle est cochée.

## Scanner des produits

Tu peux aussi ajouter des articles avec l’appareil photo. La fonction est désactivée au départ ; active-la dans l’onglet « Listes », sous « Scan de codes-barres ».

- Le symbole du scanner dans le champ « Nouvel élément » ouvre l’appareil photo. Tiens le code-barres dans le cadre ; il est reconnu tout seul.
- L’app demande à Open Food Facts, une base de données alimentaire ouverte, le nom, l’image et la catégorie. Il lui faut ton consentement : tu le donnes au premier démarrage ou dans l’onglet « Listes », et tu peux le retirer là à tout moment. Les produits trouvés restent sur l’appareil et ne sont pas redemandés.
- Si le produit figure déjà, non coché, sur la liste, l’app le signale et n’ajoute pas de second article.
- L’app enregistre le code-barres dans l’article de Home Assistant. Ainsi, les autres appareils avec ShopList affichent aussi le produit avec son image.

### La boîte de dialogue du produit

![Boîte de dialogue du produit](product.webp)

- La boîte de dialogue du produit s’ouvre après un scan et quand tu appuies sur un article. Tu y modifies le titre et le rayon.
- Les suggestions proposent le nom d’Open Food Facts, aussi avec la marque, et tes alias. Un alias est un titre que tu as donné à un produit, par exemple « 12 x Lait ». Au scan suivant, le dernier utilisé est présélectionné ; ✕ supprime un alias.
- L’app retient le rayon choisi pour le produit.
- Appuie sur l’image pour l’afficher en grand. La flèche circulaire recharge les données du produit depuis Open Food Facts et choisit le rayon trouvé là-bas.
- « Scanner le suivant » ajoute l’article et rouvre aussitôt l’appareil photo.
- Sous « Autres actions », « Associer un code-barres » relie l’article à un produit par un scan, « Rechercher sur Open Food Facts » le trouve par son nom. Les deux remplacent aussi un produit déjà associé.
- La mention en bas ouvre la page du produit. Les produits qui ne sont pas alimentaires viennent des bases sœurs (Open Beauty Facts, Open Pet Food Facts, Open Products Facts).

## Magasins : un ordre par boutique

Chaque boutique est organisée différemment. Un magasin mémorise l’ordre dans lequel vous parcourez les rayons et les rayons qu’il propose.

- En magasin, la liste suit votre parcours, sans allers-retours.
- Les rayons qu’une boutique n’a pas (p. ex. un rayon traiteur au hard-discount) peuvent être masqués. Ils ne sont alors plus proposés pour les nouveaux articles.
- Exemple : « Supermarché » avec la boulangerie à l’entrée, « Hard-discount » avec les boissons d’abord, « Marché » avec uniquement des produits frais.

## Associer listes et magasins

Chaque liste a son magasin. Le magasin de chaque liste se définit dans l’onglet « Listes » ; les listes sans magasin utilisent le premier. Quand vous changez de liste – dans l’application ou sur la montre –, ses articles sont aussitôt triés selon son magasin.

- Exemple : liste « Droguerie » avec le magasin « Hard-discount », liste « Marché » avec le magasin « Marché ». Un toucher sur la liste suffit et l’ordre est bon.

## Les paramètres

Les paramètres ont cinq onglets. Touchez une icône ou balayez sur le côté pour changer. Les modifications de la connexion, de l’affichage de la liste et des magasins sont appliquées avec « Enregistrer » ; les interrupteurs agissent tout de suite. Le (i) à côté de nombreux paramètres les explique en détail.

### Connexion

![Onglet Connexion](settings_connection.webp)

- Liste hors ligne : la liste reste uniquement sur cet appareil, sans Home Assistant.
- URL de Home Assistant et jeton d’accès longue durée : la connexion à votre serveur. Créez le jeton dans Home Assistant, dans votre profil, sous « Sécurité ».

### Listes

![Onglet Listes](settings_lists.webp)

- Affichage de la liste : « Simple » affiche une liste à plat, « Par catégories » regroupe les articles par rayon dans l’ordre du magasin actif.
- « Afficher l’icône de catégorie à côté du produit » : désactivé, les icônes à côté des articles disparaissent. En mode « Simple », le symbole de catégorie à côté du champ de saisie disparaît aussi et les nouveaux articles n’ont pas de rayon.
- « Nouveaux articles » : « En haut » ou « En bas ». « En haut » place aussi les nouveaux articles en tête dans Home Assistant si la liste permet de réordonner, y compris ceux ajoutés hors connexion. En mode « Par catégories », ils arrivent en premier ou en dernier dans leur rayon.
- L’interrupteur de « Supprimer les éléments terminés » affiche ou masque ce bouton dans l’app et dans les widgets. Ces réglages s’appliquent eux aussi avec « Enregistrer ».
- Vos listes : toutes les listes de tâches de Home Assistant, chacune avec son magasin.
- Créer et supprimer des listes nécessite le jeton d’un administrateur. Seules les listes de l’intégration « Liste de tâches locale » peuvent être supprimées ; pour les autres intégrations, Home Assistant supprimerait toute l’intégration.
- « Scan de codes-barres » : « Afficher le bouton de scan » affiche le scanner dans le champ de saisie. « Rechercher les produits sur Open Food Facts » donne ou retire ton consentement. « Afficher les images des produits dans la liste » montre les images des produits scannés à côté des articles.

### Magasins

![Onglet Magasins](settings_markets.webp)

- Le champ de sélection choisit le magasin que vous modifiez. Le crayon le renomme, la corbeille le supprime ; le dernier magasin est toujours conservé.
- Faites glisser les rayons par la poignée dans l’ordre de votre parcours ; l’interrupteur masque un rayon.

![Ajouter un magasin](market_add.webp)

« + » ajoute un magasin : vide avec l’ordre par défaut, ou en copie d’un magasin existant que vous n’avez plus qu’à ajuster.

### Données

![Onglet Données](settings_data.webp)

- Notifications : l’application réagit aussi en arrière-plan aux modifications venant de Home Assistant.
- Historique des produits : la base des suggestions, ainsi que les produits scannés avec leurs images. Le bouton indique la place occupée et efface tout en une fois.
- Sauvegarde et restauration : un fichier chiffré avec la connexion, les magasins, l’historique des produits et les produits scannés. Les images des produits sont incluses sur demande ; la case indique leur taille.

## Widgets de l’écran d’accueil

Quatre widgets placent la liste sur l’écran d’accueil : appui long sur l’écran d’accueil → Widgets → HomeShopList. Tous affichent la liste actuelle de l’app et leur taille est réglable.

- « Liste de courses » : liste avec champ de saisie, choix de catégorie et changement de liste.
- « Liste » : uniquement la liste de courses.
- « Ajout rapide » : uniquement le champ de saisie avec choix de catégorie.
- « Changement de liste » : affiche la liste actuelle avec le nombre d’éléments ouverts et la change.

### Utilisation

- Un appui sur la case coche un élément ou le décoche. « Supprimer les éléments terminés », sous les éléments terminés, les supprime après confirmation.
- Un appui sur le champ de saisie ouvre la saisie juste au-dessus du widget, avec des suggestions issues de l’historique des produits. Elle reste ouverte, vous pouvez donc ajouter plusieurs éléments à la suite.
- Le symbole à côté du champ choisit la catégorie des nouveaux éléments.
- Un appui sur le nom de la liste change de liste. Le changement s’applique à l’app et à tous les widgets.
- La maison et la flèche en haut à droite ouvrent l’app.
- Touchez « Terminés » pour déplier les articles terminés, puis les replier.
- Réglez les couleurs et l’opacité de chaque widget lors de son ajout, ou plus tard dans le menu du widget si votre lanceur le permet.
- Tant que l’app tourne, les widgets se mettent à jour immédiatement. Sinon, lorsque vous les utilisez et environ toutes les 30 minutes.
- Pour voir les changements plus vite, les deux widgets avec la liste ont l’option « Mise à jour en direct » dans leurs paramètres : tant que le téléphone est déverrouillé, les modifications apparaissent en quelques secondes. Sinon, le bouton d’actualisation en haut du widget recharge la liste.
- Les réglages de l’onglet « Listes » valent aussi pour les widgets : icônes et choix de catégorie, position des nouveaux articles et « Supprimer les éléments terminés ».

## Hors ligne

- Sans connexion, vous pouvez continuer à cocher et ajouter des articles. Les modifications restent liées à leur liste et sont envoyées dès que la connexion revient.

## La montre (Wear OS)

![Montre](wear.webp)

- La montre reprend automatiquement la connexion, les listes et les magasins du téléphone.
- En haut à gauche, vous changez de liste ; le téléphone suit. Au centre, vous voyez le nombre d’articles restants ; « + » ajoute un article.
- Touchez un article pour le cocher. « Supprimer les éléments terminés » en fin de liste retire les articles cochés. Les articles terminés sont repliés. Touchez « Terminés » pour les afficher.
- Sans connexion, la montre continue avec la dernière liste chargée ; le cercle autour du nombre devient orange. Les modifications sont envoyées dès que la connexion revient.
- La vignette affiche le nombre d’articles restants de la liste actuelle.

### Ajouter des articles

- « + » ouvre la saisie de texte de la montre – clavier ou voix selon la montre – avec vos produits les plus utilisés en suggestions.
- Les produits connus reçoivent automatiquement leur catégorie.
- Pour un nouveau produit, vous choisissez la catégorie par son icône. Sont proposées les catégories actives dans le magasin de la liste actuelle, dans son ordre. ✕ ajoute l’article sans catégorie, « Retour » annule.
