# V5a : l'eau suit la palette

**Exigences** : US-01a (CA-01a.2 précisé), ADR-016, ENF-5. S'appuie sur V4 (l'eau sur tous les écrans).

## Le constat
L'eau occupe la tête de chaque écran, et elle était la même dans les cinq palettes. Changer de palette ne se voyait presque pas.

## Ce qui est livré
- **Quatre eaux générées** par `tokens.py` : Eau profonde (inchangée), Lagune bleue, Basalte violette, Argile terre cuite. La Dynamique prend la couleur du fond d'écran.
- **En-têtes, bacs dessinés et silures suivent la palette**, sauf les bacs d'Argile (voir plus bas).
- **Apparence** : la palette se choisit sur des aperçus d'eau (`WaterChoice`), plus sur des pastilles. La phrase sous le groupe dit ce qui change et ce qui ne change pas.

## Décisions
- **Deux eaux séparées** : `scenery` est le décor, une par palette ; `domain.water` est l'eau des mesures et des courbes, commune. Une fourchette garde sa couleur partout.
- **Les gouttes de la journée ne suivent pas la palette** : vert « fait », latérite « maintenant ». Ce sont des couleurs qui portent un sens, elles restent donc les mêmes.
- **L'ouverture reste en Eau profonde** : c'est la marque.
- **Argile a sa propre teinte d'eau**, car sa primaire presque grise ferait une eau morte. Elle est plus terne que la latérite, la couleur des alertes.
- **Les silures ne traversent aucun texte** : l'en-tête mesure ses lignes et ses icônes, et ils ne nagent que dans l'eau libre, à toutes les tailles de texte. Demande de la Coordination après lecture des images.
- **L'eau des bacs en Argile** reste celle d'Eau profonde, en clair et en sombre : le fondateur a choisi sur images, car la terre cuite paraissait boueuse. L'en-tête et l'aperçu du choix restent terre cuite. Clé `tankWater` de `tokens.py`.
- **Les aperçus sont immobiles** : une seule eau vit à l'écran, celle de l'en-tête.
- **Dynamique indisponible** : une tuile sans eau, pas une eau pâlie.

## Gardes, éprouvées par violation

| Garde | Violation | Refus |
|---|---|---|
| Chaque palette a son eau | Toutes prennent celle d'Eau profonde | `ColorParityTest` échoue |
| La Dynamique suit le fond d'écran, comme `tokens.py` | Son eau prend la teinte secondaire | `ColorParityTest` échoue |
| Dynamique indisponible : un appui ne change rien | L'appui la choisit | `WaterChoiceTest` échoue |
| Texte très grossi : l'en-tête d'Aujourd'hui défile | Il reste fixe | `TodayContentTest` échoue |
| L'eau monte jusqu'au bord de l'écran | Elle s'arrête sous l'heure | `SystemMarginsTest` : « une bande unie derrière l'heure » |
| Aucun silure derrière un texte ou une icône | L'eau libre commence au bord gauche, sous le texte | `FreeWaterTest` échoue |
| Un silure tient dans son eau libre | Il peut faire deux fois sa hauteur permise | `FreeWaterTest` échoue |
| Le second silure nage dans la place la plus haute | La plus basse est choisie | `FreeWaterTest` échoue |
| Les bacs d'Argile gardent l'eau d'Eau profonde | Un ton redevient terre cuite | `ColorParityTest` échoue |
| L'heure garde de l'eau derrière elle après défilement | Plus de bande d'eau | `SystemMarginsTest` : « fond trop clair derrière l'heure » |

`tokens.py` s'arrête aussi si deux eaux se ressemblent trop, si une eau approche la couleur d'alerte, ou si un contraste manque.

La garde sur la hauteur du silure a d'abord laissé passer sa violation : aucune eau essayée n'était assez large et basse. Ce cas est ajouté, et le refus vérifié.

Deux de ces gardes viennent de la relecture de V4 : l'en-tête qui défile en texte très grossi, et l'eau derrière l'heure.

## Non vérifié à ce stade
- **Rien n'a été vu sur un téléphone** : ni les quatre eaux, ni la Dynamique avec un vrai fond d'écran, ni la lisibilité au soleil.
- **Dynamique et sens des couleurs** : un fond d'écran rouge ou vert donne une eau proche d'une alerte ou d'une réussite. Rien ne l'empêche ; l'icône et le mot portent le sens (ENF-5.6).
- **La Dynamique peut ressembler à une autre eau** : c'est le fond d'écran qui décide. Avec la couleur d'essai, elle est presque celle de Basalte.
- **Une alerte sous l'en-tête d'Argile** est de la même famille de couleur (écart de 0,065 en clair, pour un seuil de 0,05). À regarder en premier sur un téléphone.
- **La tuile de la Dynamique indisponible** est pâle et vide : elle dit sa raison dessous, mais un motif discret serait plus clair.
- **Le passage d'une palette à l'autre** est immédiat, sans fondu.
