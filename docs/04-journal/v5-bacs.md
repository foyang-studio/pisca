# Bacs : la liste et la fiche

Décisions : [ADR-017](../adr/ADR-017-navigation-flottante.md). Composant : `composants.md` §18. Module : `feature:bacs`.

## Ce qui change

- **Bacs prend sa place dans la barre**, entre Aujourd'hui et Ma ferme.
- **La liste montre une grande vue sous l'eau par bac** : son dessin aux proportions saisies, son nom, son volume, puis son lot en une ligne (« Jour 12 · environ 235 dans le bac »). Seul le bac du milieu bouge ; les autres et l'en-tête attendent.
- **Toucher un bac ouvre sa fiche** : le lot en cours avec sa fourchette et sa source, les réglages de repas, les cinq derniers événements.
- **Un bac sans lot a un vrai écran** : ce que Pisca fera d'un lot, et le bouton qui ouvre la saisie (#65).
- **Pas de silure sans lot en cours**, ici comme dans Aujourd'hui : l'eau reste vivante, avec des bulles, et les silures apparaissent quand un lot arrive. L'accueil ne change pas.
- **Rien n'est inventé** : un effectif inconnu se dit « nombre inconnu », une espèce sans modèle n'a pas d'estimation, une reprise n'affiche pas de date.
- **Les deux écrans se relisent à chaque retour**, sur l'écran comme dans l'app : un nouveau jour ou un lot ajouté y sont.
- **Une mise de lot s'ouvre dans Bacs**, au-dessus de la fiche ; le retour y ramène.
- **Dans Ma ferme, deux aides, deux rôles** : le « ? » ouvre l'article de l'écran, comme partout ; la rangée, renommée « Toute l'aide », ouvre le sommaire.

La liste et la fiche sont deux composants séparés : V5c les pose côte à côte sur tablette.

## Suite de la relecture de la #66

- Le nom choisi dans la barre, en gras donc plus large, a son test à la limite exacte d'une rangée.
- Les rangées de Ma ferme ont le leur : chacune ouvre sa rubrique.
- Des images montrent enfin la barre posée sur un écran entier.

## Gardes éprouvées

30 violations volontaires, jouées sur la CI, toutes refusées ; le témoin sans violation passe.

| Ce qu'on a cassé | Ce qui le refuse |
|---|---|
| Plusieurs bacs bougent, l'en-tête bouge, le premier bac au lieu de celui du milieu | `OneLivingTankTest` |
| Une eau qui devrait attendre continue | `WaterLifeTest` |
| Lot clos affiché, événement annulé affiché, ordre inversé, jour négatif | `ReadTanksTest` |
| Lecture ancienne qui écrase une récente, panne passée sous silence | `BacsViewModelTest` |
| Liste ou fiche non relue au retour | `FreshOnReturnTest` |
| Effectif inconnu montré « 0 », demi-mesure perdue, mauvais bac ouvert, bouton sans effet, fin de liste sous la barre | `BacsContentTest` |
| Lot ouvert hors de Bacs | `StackStockingNavigationTest` |
| Nom de la barre mesuré en maigre | `FloatingBarTest` |
| « ? » vers le sommaire, « Toute l'aide » ailleurs | `SettingsRowsTest` |

Neuf d'entre elles gardent « pas de silure sans lot » : des silures partout dans la liste, dans la fiche, dans Aujourd'hui ou dans le dessin lui-même ; un lot au nombre inconnu qui perd les siens ; un lot clos qui les garde ; Aujourd'hui qui ne se relit pas au retour ; une eau sans lot qui s'éteint ; un fondu en mouvement réduit.

La première passe a trouvé une garde manquante (un lot ouvert depuis une autre partie de l'app) et deux tests faux, qui échouaient sans violation. Les trois sont corrigés.

## Après la fusion de la #65

- **Chaque saisie est retenue pour soi.** La pile n'en retenait qu'une : commencer le lot d'un second bac, ou corriger la ferme, faisait oublier la première, qui pouvait alors se fermer sans question. Elle les retient toutes, par écran et par bac. Fermer deux saisies d'un coup pose deux questions, une par écran.
- **De bout en bout**, sur une vraie base (`StockFromTankTest`) : un bac vide, le bouton, 240 silures, le retour sur la fiche avec son lot et ses poissons, puis la liste qui dit « 240 dans le bac ».

Huit violations de plus, toutes refusées, témoin vert :

| Ce qu'on a cassé | Ce qui le refuse |
|---|---|
| Une seule saisie retenue, quitter les oublie toutes, une seule relue après recréation | `RouteStackTest` |
| Une saisie commune à tous les bacs | `StackDisplayTest`, `RouteStackTest` |
| La question posée par les deux écrans à la fois | `StackStockingNavigationTest` |
| Un bouton qui n'ouvre pas l'écran du lot, une fiche lue une seule fois, une fiche sans poissons | `StockFromTankTest` |

Après la relecture, sept de plus, toutes refusées, témoin vert. Les cinq premières étaient passées chez elle :

| Ce qu'on a cassé | Ce qui le refuse |
|---|---|
| Rouvrir la saisie du premier bac ferme celle du second ; un écran caché qui n'a plus rien à perdre oublie toutes les saisies, ou reste retenu | `RouteStackTest` |
| Une reprise datée comme une saisie, plus de cinq événements | `BacsContentTest` |
| La fourchette de l'image remise à la main | `PreviewNumbersTest` |
| La liste pas relue après la mise en bac | `StockFromTankTest` |

L'image de la fiche montrait une fourchette écrite à la main, au-dessus du nombre de départ. Elle montre ce que l'app calcule de ses événements, et `PreviewNumbersTest` refait le calcul.

Une autre violation, dans la première série, ne prouvait rien : relire la fiche à sa création plutôt qu'à son affichage ne change rien sur ce parcours, car l'écran est recréé en y revenant. Le retour depuis une autre app, lui, est gardé par `FreshOnReturnTest`.

## Non vérifié

- **Rien n'a été vu sur un téléphone** : fluidité du défilement, mémoire des écrans cachés, TalkBack. La mémoire se mesure avec l'APK n° 4.
- **Une ferme de nombreux bacs** : la liste n'a été jouée qu'avec quatre.
