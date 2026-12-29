# Quatre défauts vus sur l'émulateur : l'ouverture (points 1 à 3)

**Exigences** : US-00, ENF-3.6, ENF-5, ADR-004, ADR-016. Le quatrième point, les champs de texte, est corrigé à part, sur les écrans de V3.

## Ce qui change
- **Heure et batterie** : claires pendant toute l'ouverture, qui est sombre, même sur un téléphone en clair. Elles suivent le thème de l'app une fois l'ouverture partie, et pas avant.
- **Voile blanc** : il venait de `SystemBarStyle.auto`, qui demande au système de garantir le contraste derrière les trois boutons. L'app choisit maintenant elle-même des boutons clairs ou sombres, sans voile. Avant Android 8, les boutons sont toujours blancs : sur l'app en clair, leur fond reçoit une teinte sombre. Il était transparent, donc ces boutons étaient presque invisibles.
- **Aujourd'hui** : rien que le titre tant que la ferme n'est pas lue. La lecture commence déjà sous l'ouverture. L'eau se retire quand la ferme et ses bacs sont lus, au plus tard 5 s après l'arrivée d'Aujourd'hui.
- **Appareil trop lent** : l'ouverture abandonne les caustiques, puis les silures.

## L'écart venait-il seulement de la lenteur de l'émulateur ?
Non. L'ouverture attendait de savoir **quel écran** ouvrir, pas que cet écran ait lu ses données. Et la phrase « Pisca garde ta ferme et tes bacs » s'affichait avant la lecture. Sur un téléphone rapide, la lecture finit pendant l'animation et personne ne le voit. Un toucher qui abrège, ou un stockage lent, suffisait à le montrer.

## L'ouverture savait-elle renoncer ?
À moitié. Il n'y a pas de shader : les caustiques sont une petite image calculée, puis agrandie. Elles s'éteignaient déjà après trois images trop longues. Les silures, eux, ne partaient jamais. De plus, à 2 ou 5 s par image, compter trois images prenait plus que toute l'ouverture : une image figée (700 ms ou plus) compte donc pour toute une étape.

**Un à-coup ne retire jamais les silures**, que le fondateur a choisis. La première image ne compte pas (412 à 492 ms à froid sur son téléphone). Une fois les caustiques éteintes, il faut 2 images figées de suite, ou 6 images lentes de suite, une image figée ne comptant là que pour une. Une image à l'heure remet les deux comptes à zéro. Les silures partent alors en fondu de 400 ms, et ne reviennent pas.

## Gardes, éprouvées par violation

| Garde | Violation | Refus |
|---|---|---|
| L'ouverture attend la ferme lue | Attente retirée | `SlowStorageTest` : « l'ouverture s'est retirée avant la lecture de la ferme » |
| L'attente est bornée | Borne retirée | « l'ouverture attend sans fin » |
| Aucun texte d'état vide avant la lecture | Phrase toujours affichée | « un texte d'état vide s'affiche avant la lecture » |
| Barres claires sur l'ouverture | Barres selon le thème | `OpeningBarsTest` : « l'heure est sombre sur l'ouverture » |
| Pas de voile | Retour à `auto` | « le système voile la barre de navigation » |
| Les silures partent | Compteur remis à zéro | `FrameWatchTest` échoue |
| Une image figée suffit pour les caustiques | Image figée ignorée | `FrameWatchTest` échoue |
| La première image ne compte pas | Première image comptée | `FrameWatchTest` échoue |
| Un à-coup garde les silures | Un seul à-coup les retire | `FrameWatchTest` échoue |
| Des à-coups séparés aussi | Pas de remise à zéro | `FrameWatchTest` échoue |
| Les silures ne reviennent pas | Fondu relancé par une nouvelle lenteur | `FrameWatchTest` échoue |
| Le repli atteint le dessin | Compte débranché ; caustiques ou silures dessinés quand même | `SlowDrawingTest` échoue |
| L'accueil n'attend jamais | Accueil retenu comme Aujourd'hui | `SlowStorageTest` : « l'accueil attend une ferme qui n'existe pas » |
| Barres claires dès la création | Réglage par défaut d'Android | `OpeningBarsTest` échoue |
| Teinte sur Android 7 | Teinte retirée | `OpeningBarsTest` échoue (SDK 24 simulé) |
| Pas de nom sans ses bacs | Nom affiché avant la lecture | `UnreadFarmTest` échoue |

Les six dernières lignes viennent de la relecture : ces violations passaient.

`SlowStorageTest` joue l'app entière sur une vraie base, dont la lecture des bacs est retenue.

## Non vérifié à ce stade
- **À l'écran** : ni l'émulateur ni le téléphone n'ont été utilisés. Les barres sont vérifiées par ce que l'app demande au système, pas par une image.
- **Le gain sur un appareil lent** : la règle est testée sur une horloge simulée. Rien ne dit encore que retirer les caustiques et les silures suffit à rendre l'ouverture fluide sur l'émulateur : si le fond, les bulles et le dévoilement sont eux-mêmes lents, elle sautera encore.
- **Android 7** : la teinte derrière les boutons est vérifiée par sa valeur, sur un Android 7 simulé, jamais vue.
