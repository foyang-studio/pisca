# V5b : la barre flottante

Décisions : [ADR-017](../adr/ADR-017-navigation-flottante.md). Composant : `composants.md` §17.

## Ce qui change

- **Une barre flotte en bas** du premier écran de chaque destination : une pilule d'eau sombre aux couleurs de la palette, et une pilule plus claire qui glisse derrière l'icône et le nom choisis.
- **Deux destinations pour l'instant** : Aujourd'hui et Ma ferme. Bacs s'insère entre elles avec sa liste, Argent en M3. Le composant est essayé à deux, trois et quatre.
- **Paramètres s'appelle Ma ferme** : la ferme, l'apparence, et l'aide. Plus de flèche de retour sur ce premier écran, plus d'icône Paramètres sur Aujourd'hui. Chercher « paramètres » le trouve toujours.
- **Quatre noms tiennent sur une rangée** à 360 dp, à la taille normale du texte, dans chaque police. Quand ils ne tiennent plus (texte grossi, écran étroit), la barre passe sur deux rangées ; aucun nom n'est coupé.
- **La barre s'efface** dans les écrans profonds et devant le clavier. Elle n'existe ni à l'accueil, ni pendant l'ouverture, ni sur le refus d'une base trop récente.
- **Quitter l'app n'abandonne plus une saisie oubliée ailleurs** : le retour y ramène et pose sa question.

## Trouvé en chemin

- `Scaffold` découpe son contenu : l'eau de l'en-tête ne montait plus derrière l'heure. `SystemMarginsTest` l'a refusé. La barre est donc posée par une mise en page à nous.
- Avec quatre destinations, « Aujourd'hui » n'avait pas la place à 360 dp. La barre mesure maintenant ses noms, sans l'espacement des petits textes et avec des marges plus étroites.
- À trois destinations sur deux rangées, la dernière était collée à gauche. Elle est centrée.
- Deux gardes des piles ne mordaient pas (relecture de la #63) : changer de destination sur le refus d'une base trop récente, et la porte qui vide les piles cachées. Elles mordent.

## Preuves

`FloatingBarTest`, `DestinationBarTest`, `RouteStackTest`, `StackDisplayTest` (le vrai retour du système, jusqu'à la sortie de l'app), `TodayContentTest`, `UnderBarTest`, `SystemMarginsTest`, `RecreationTest`.

Sur la CI, la commande complète (`check`, `koverVerify`, `lintDebug`, `compileKotlinWasmJs`) est verte. Seize violations volontaires, chacune posée seule, sont refusées par le test prévu ; le témoin est vert :

| Violation | Test qui la refuse |
|---|---|
| Changer de destination agit sur le refus d'une base trop récente | `RouteStackTest` : « rien ne s'ouvre sur le refus… » |
| La porte ne vide que la pile d'Aujourd'hui | `RouteStackTest` : « la porte qui change de premier ecran… » |
| Le système quitte l'app sur une saisie retenue ailleurs | `StackDisplayTest` : « le retour ne quitte pas l'app… » |
| Le retour ramène à la saisie sans poser sa question | `RouteStackTest` : « le retour qui quitterait l'app… » |
| La barre se montre partout | `DestinationBarTest`, `NewerDataTest` |
| La barre se montre à l'accueil et sur le refus | `DestinationBarTest`, `NewerDataTest` |
| La barre reste devant le clavier | `DestinationBarTest` : « la barre s'efface devant le clavier… » |
| Les écrans ne savent pas la place que la barre cache | `DestinationBarTest` : « les ecrans recoivent la place… » |
| La barre découpe l'écran, comme `Scaffold` | `SystemMarginsTest` : « l'eau de l'en-tete monte… » |
| Le bas d'Aujourd'hui reste sous la barre | `TodayContentTest` : « le bout de l'ecran… » |
| Le bas de Ma ferme reste sous la barre | `UnderBarTest` |
| Une seule rangée, même quand un nom n'y tient pas | `FloatingBarTest` : « aucun nom n'est coupe… » |
| Les noms gardent l'espacement des petits textes | `FloatingBarTest` : « a 360 dp… », dans la police Net |
| La dernière case reste à gauche | `FloatingBarTest` : « a 200 pour cent… » |
| Une case n'est plus un onglet | `FloatingBarTest` : « chaque destination est un onglet… » |
| Le fond de la barre est à 40 % | `FloatingBarTest` : « les noms se lisent dans chaque palette… » |

## Non vérifié

- Aucune image ne montre la barre posée sur un écran entier : les images de référence couvrent la barre seule et les écrans seuls.
- Rien sur un téléphone ni à l'émulateur : la sensation du ressort, la lecture en plein soleil, le geste de retour prédictif.
- **La mémoire que gardent les écrans cachés** : à mesurer sur l'APK n° 4.
- Revenir à une saisie oubliée ailleurs n'est pas encore atteignable d'un toucher : la barre se cache dans les écrans profonds. Seuls les tests l'exercent ; la barre verticale de V5c, toujours là, l'ouvrira.
- Le glissement de la pilule en mouvement réduit (elle doit sauter) n'a pas de test à lui : il vient de `PiscaMotion.morph()`.
