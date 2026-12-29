# V5 : une pile d'écrans par destination

Préparation de la barre flottante (V5b). Rien de nouveau à l'écran, sauf le retour (plus bas).

## Ce qui change

- **`Destination`** nomme les grandes parties de l'app qui marchent : Aujourd'hui et Ma ferme (Paramètres, la rubrique Ferme, Apparence). Bacs s'ajoute avec sa liste, Argent en M3.
- **`RouteStack`** garde une pile par destination. Un `when` exhaustif dit où s'ouvre chaque écran : une route ajoutée sans destination ne compile pas. La recherche et l'aide s'ouvrent là où l'on est.
- **`StackDisplay`** tient les écrans de toutes les destinations, même cachées : saisie, défilement et ViewModels restent jusqu'à ce qu'on ferme vraiment l'écran.
- **Le retour** remonte la destination, revient à Aujourd'hui, puis quitte l'app.
- **Changer de destination ne ferme rien**, donc ne pose pas la question « Quitter sans enregistrer ? ». Ce qui fermerait la saisie, même demandé d'ailleurs, y ramène et la pose.
- **Pendant l'accueil**, il n'y a qu'une pile : tout s'ouvre par-dessus lui.
- **Sur le refus d'une base trop récente** (`Route.NewerData`), rien ne s'ouvre, même avec des piles restaurées : tout autre écran lirait la base.

**Le retour change un peu dès maintenant.** Paramètres ouvert depuis la recherche d'Aujourd'hui ne ferme plus la recherche : le retour y revient, avec le texte tapé. Et la rubrique Ferme ouverte par la recherche a maintenant Paramètres derrière elle.

Un état enregistré par une version à une seule pile n'est pas relu : l'app repart d'Aujourd'hui, sans planter. Seule la position dans l'app est perdue, pas les données de la ferme.

## Preuves

`RouteStackTest` (les règles), `StackDisplayTest` (état et ViewModels d'une destination cachée, aussi après une recréation), `RecreationTest` (l'app entière, vraie base).

Témoin vert sur la CI : `composeApp:jvmTest`, `androidApp:testDebugUnitTest` et la mise en forme. L'analyse complète (detekt avec les types) est celle de la CI de la PR. Dix violations volontaires, chacune posée seule sur la CI et refusée par le test prévu :

| Violation | Test qui la refuse |
|---|---|
| L'identité d'un écran oublie sa destination | `RouteStackTest` : « la meme recherche dans deux destinations… » ; `StackDisplayTest` : « un ecran ferme repart de zero… » |
| Choisir une destination ramène à son premier écran | `RouteStackTest` : « chaque destination reste ou on l'a laissee » |
| Le retour ne ramène pas à Aujourd'hui | `RouteStackTest` : « le retour passe par Aujourd'hui… » |
| Seules les destinations visibles gardent leurs écrans | `StackDisplayTest` : « une destination cachee garde l'etat et les ViewModels… » |
| L'état d'une version à une seule pile est lu tel quel | `RouteStackTest` : « un etat d'une version a une seule pile… » |
| Changer de destination lâche la saisie retenue | `RouteStackTest` : « changer de destination garde la saisie retenue… » |
| L'accueil a déjà des destinations | `RouteStackTest` : « pendant l'accueil, tout s'ouvre par-dessus lui » |
| Les ViewModels d'un écran fermé restent | `StackDisplayTest` : « un ecran ferme repart de zero… » |
| La destination courante n'est pas enregistrée | `RouteStackTest` : « les piles enregistrees se relisent identiques » |
| Un écran s'ouvre sur le refus d'une base trop récente | `RouteStackTest` : « rien ne s'ouvre sur le refus… » |

## Non vérifié

- Rien sur un téléphone ni à l'émulateur. Le geste de retour prédictif vers Aujourd'hui n'a pas été vu.
- `select` (changer de destination) n'a pas encore de bouton : la barre l'appellera en V5b. Seuls les tests l'exercent.
- Des piles restaurées s'affichent avant que la porte ait répondu, comme avant cette PR. Si l'app est remplacée par une version plus ancienne puis rouverte sur un état enregistré, un écran pourrait donc lire la base avant le refus. Non essayé.
- La mémoire que gardent les écrans cachés n'est pas mesurée.
