# V4 : l'eau sur tous les écrans

**Exigences** : ADR-016 §4 et §6, ENF-0, ENF-5. S'appuie sur V2 (l'eau) et V3 (l'accueil).

## Ce qui est livré
- **L'en-tête d'eau sur chaque écran** : Aujourd'hui, Paramètres, Ferme, Apparence, Recherche, Aide et ses articles. C'est `ScreenHeader` qui le porte : un nouvel écran l'a sans rien faire.
- **L'eau monte sous l'heure et la batterie**, qui restent claires dans les deux thèmes. La barre du bas suit toujours le thème.
- **Aujourd'hui** : le nom de la ferme et son eau dans l'en-tête, puis chaque bac dessiné. Les dessins partagent un seul temps d'eau.
- **Paramètres, Recherche et Aide** : les lignes qui vont ensemble sont réunies dans des cartes (`RowGroup`).

## Décisions
- **Aucun repas, aucune goutte** : ils n'apparaissent qu'avec M2 (ENF-0). La phrase qui le dit reste.
- **Les cartes d'Aujourd'hui ne se touchent pas** : la fiche du bac n'existe pas encore.
- **Volume en litres seuls** dans Aujourd'hui, faute de place. Les m³ restent à l'accueil et dans Ferme.
- **L'heure est toujours claire, les boutons du bas suivent le fond** : sombres sur l'app en clair, clairs sur l'ouverture et l'app en sombre, sans voile.
- **Une bande d'eau profonde** reste derrière l'heure quand l'en-tête défile, en texte très grossi.
- **Téléphone couché** : l'eau s'arrête à l'encoche, sur les côtés.

## Gardes, éprouvées par violation

| Garde | Violation | Refus |
|---|---|---|
| Heure et batterie claires dans les deux thèmes | Elles suivent le thème | `SystemMarginsTest` échoue |
| Titre lisible sur un en-tête bas, silures compris | Silures de la couleur des rais | 1,5:1 pour 4,5:1 |
| L'en-tête additionne l'eau de tous les bacs | Seul le premier compté | `TodayContentTest` échoue |
| Rien d'annoncé avant la lecture | « 0 bac » affiché | `TodayContentTest` échoue |
| L'heure reste claire après l'ouverture | Elle suit le thème | `OpeningBarsTest` et `SystemMarginsTest` échouent |
| Pas de voile sur les boutons du système | Réglage automatique d'Android | `OpeningBarsTest` : « le système voile la barre de navigation » |
| Avant la lecture, l'eau et le titre seuls | Nom ou phrase affichés | `UnreadFarmTest` échoue |
| Avec une barre d'état, l'en-tête garde toute son eau et sa vague | L'eau est coupée à la hauteur de l'en-tête sans l'heure | `SystemMarginsTest` échoue |

Les trois lignes sur l'heure, le voile et la lecture viennent de la réunion avec la #54, qui réglait l'heure sur le thème de l'app.

## Corrigé après l'essai de l'APK n° 3
- **La vague manquait sur tous les écrans du téléphone.** L'eau monte derrière l'heure, mais elle restait coupée à la hauteur de l'en-tête seul : il manquait en bas la hauteur de la barre d'état. Les images de référence n'ont pas de barre d'état, elles ne pouvaient pas le montrer. Un test en pose une.

## Non vérifié à ce stade
- **Sur un téléphone** : la couleur de l'heure et de la batterie, l'eau qui monte derrière elles, la fluidité avec plusieurs bacs (ENF-3.6), le plein soleil. Les images de la CI n'ont pas de barre d'état.
- **La bande d'eau derrière l'heure** n'était gardée par aucun test. Elle l'est depuis V5a (`v5a-eau-palette.md`).
