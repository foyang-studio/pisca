# ADR-017 : une barre flottante et des destinations stables

- **Statut** : accepté le 2026-12-28 par le fondateur (« un peu comme celle de la nouvelle Netflix », verticale à gauche sur tablette)
- **Remplace** : les quatre destinations de la direction A (Aujourd'hui, Bacs, Ventes, Argent), citées par l'ADR-005
- **Maquette** : « navigation et vivier », lot V5

## Décision

1. **Quatre destinations, toujours dans cet ordre** : Aujourd'hui, Bacs, Argent, Ma ferme. Argent réunit ventes, dépenses et marge. Ma ferme réunit la ferme, l'apparence, l'aide, puis les rapports.
2. **On ne montre que ce qui marche** (ENF-0). Aujourd'hui et Ma ferme d'abord ; Bacs avec sa liste ; Argent en M3. Chacune prend alors sa place définitive.
3. **La barre est un composant de Pisca** (`FloatingBar`), pas une `NavigationBar` recolorée : une pilule d'eau sombre aux couleurs de la palette, un filet clair, une ombre. Une pilule plus claire passe derrière l'icône **et** le nom de la destination active.
4. **Chaque destination garde sa pile, sa saisie et son défilement.** Le retour revient à Aujourd'hui, puis quitte l'app. Toucher la destination où l'on est ramène à son premier écran. Changer de destination ne demande rien, même avec une saisie en cours ; mais si le retour allait quitter l'app en l'abandonnant, il ramène à cette saisie et pose sa question.
5. **Où elle se montre.** Au téléphone : sur le premier écran de chaque destination, jamais à l'accueil, ni pendant l'ouverture, ni sur le refus d'une base trop récente ; elle s'efface devant le clavier. Sur grand écran : à gauche, verticale, centrée, toujours là une fois l'accueil fini, même dans les écrans profonds et devant le clavier.
   - **À gauche** dès 600 dp de large, ou sous 480 dp de haut si la fenêtre fait au moins 480 dp de large. Une petite fenêtre partagée de 360 x 400 dp la garde donc en bas.
   - **La mesure est celle de la fenêtre**, pas de la place qui reste au-dessus du clavier : la barre ne change pas de côté pendant une saisie.
6. **« Noter » (+) est séparé de la barre**, au-dessus d'elle à droite. Il arrive en M2 avec ses premiers gestes, pas avant.
7. **La recherche reste en haut** de chaque écran, avec l'aide.

8. **Sur grand écran** : la liste des bacs et une fiche côte à côte dès 640 dp, Aujourd'hui sur deux colonnes, les réglages et les textes bornés à 640 dp. Tant qu'aucun bac n'est choisi, la fiche du premier est ouverte ; elle n'entre pas dans la pile, donc replier l'appareil ramène à la liste. En très gros texte, un seul volet. Sur un appareil posé à plat, la liste est dans la moitié haute et la fiche dans la moitié basse ; Ma ferme se sert aussi des deux côtés de la pliure. La loupe et le « ? » ne sont qu'une fois à l'écran, en haut à droite.
9. **Pliable à moitié ouvert, ou charnière** : ni texte ni bouton dessous. Verticale, elle sépare la liste des bacs de la fiche ; les autres écrans prennent un côté, et l'eau couvre l'autre. Horizontale, tout prend le plus grand côté. Un pli à plat ne change rien.

## Conséquences

- L'icône Paramètres quitte l'en-tête d'Aujourd'hui, et l'écran Paramètres s'appelle **Ma ferme**. Chercher « paramètres » le trouve toujours.
- Un premier écran ajoute au bout de son défilement la place que la barre lui cache.
- La barre mesure ses noms : s'ils ne tiennent plus côte à côte (texte grossi, écran étroit), elle passe sur deux rangées. Aucun nom n'est coupé.
- À la taille normale du texte, quatre destinations tiennent sur une seule rangée dès 360 dp, dans chaque police. Pour cela, les noms perdent l'espacement des petits textes.
- Aucun flou : le fond est opaque à 96 %, ce qui marche dès Android 7.

## Non vérifié

- La mémoire que gardent les écrans cachés des autres destinations : à mesurer sur l'APK n° 4.
- La sensation du ressort et la lecture en plein soleil, à voir sur un téléphone.
