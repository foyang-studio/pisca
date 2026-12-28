# V3 : l'accueil, une question par écran

**Exigences** : US-01 à US-03, ENF-5, ADR-016 §5. S'appuie sur V2 (en-tête d'eau, bac dessiné).

## Ce qui est livré
- **Quatre écrans** : la ferme, le cycle, le premier bac, la fin. Pays et espèce ont leur propre écran quand il y a un choix à faire ; sinon l'app les règle et le dit (« Déjà réglé pour toi »).
- **Le bac prend forme dans l'eau** pendant la saisie, avec son volume.
- **Chaque dimension s'écrit ou se glisse.** Le curseur s'arrête à 10 m de côté, 2 m d'eau ou 10 000 L ; au-delà, le nombre s'écrit.
- **Revenir ne perd rien**, par la flèche ou par le retour du téléphone.
- **La fin** montre les bacs : en rouvrir un, en ajouter, déclarer une boîte de mesure, commencer.
- Les Paramètres gardent leur formulaire d'une page. L'aide de l'accueil est réécrite.

## Les gestes, comptés
Même parcours sur les deux accueils : un bac rectangulaire, le reste laissé par défaut, sur un écran de 360 × 640.

| | Touchers et « Suivant » | Défilements | Total |
|---|---|---|---|
| Ancien accueil, une page | 5 | au moins 3 | au moins 8 |
| Nouveau, au clavier | 7 | 0 | 7 |
| Nouveau, aux curseurs | 7 | 0 | 7 |

- **Nouveau** : compté par `WelcomeFlowTest`, qui refuse de toucher ce qui n'est pas déjà visible. Les chiffres tapés, les mêmes des deux côtés, ne sont pas comptés.
- **Ancien** : calculé d'après la position des éléments (« Commencer » à 1 685 dp du haut). Les défilements n'ont pas été joués.
- Le nouveau demande donc **deux touchers de plus**, et supprime les défilements.

## Décisions
- **Trois hauteurs.** Sous 720 dp, le bac se range à côté de son volume. Sous 520 dp (clavier ouvert), le titre laisse sa place. Sous 320 dp (téléphone couché), tout défile. Avec un texte très grossi, tout défile aussi.
- **Répondre au cycle fait avancer** : deux grands boutons, sans « Continuer ».
- **« Suivant » du clavier** passe au champ d'après, aussi dans les Paramètres.
- **Bibliothèque ajoutée** : `navigationevent-compose` 1.1.0, celle qu'apporte déjà Compose Multiplatform. `BackHandler` est déprécié (ADR-001).

## Gardes, éprouvées par violation

| Garde | Violation | Refus |
|---|---|---|
| Rien à faire défiler pour un bac, sur 360 × 640 | Bac dessiné en grand dès 520 dp | Le curseur de hauteur d'eau n'est plus visible |
| Un champ reste visible quand la place disparaît | En-tête et bouton toujours fixes | Le champ n'est plus à l'écran |
| Une valeur exacte n'est jamais arrondie | Le curseur renvoie sa valeur au champ | 437 cm n'est pas gardé |
| Le retour du téléphone remonte d'une question | Retour ignoré | `RecreationTest` échoue |

Les tests de marges se jouent maintenant sur un écran de 360 × 640. Celui de Robolectric par défaut, 320 × 470, est plus petit que tout téléphone visé.

## Points de la Revue sur V2 (#49), fermés ici
| Ce que rien n'éprouvait | Garde ajoutée |
|---|---|
| Bac rectangulaire sans longueur, puis sans profondeur | `TankGeometryTest` essaie les cinq dimensions |
| L'eau continue hors de l'écran | `WaterLifeTest` |
| L'eau ne repart pas au retour | `WaterLifeTest` |
| L'eau ne vit pas huit secondes | `WaterLifeTest` |
| Une goutte ne dit que l'heure à TalkBack | `WaterLifeTest` |
| À 200 %, les heures se touchent | Écart de 8 dp entre deux gouttes, `WaterLifeTest` |

Chaque violation de la Revue, rejouée, est refusée. L'accueil n'a qu'un temps d'eau, partagé par l'en-tête et les bacs.

## Non vérifié à ce stade
- **Les deux minutes d'US-01** : non prouvées. Les gestes sont comptés, le temps ne l'est pas.
- **Sur un téléphone** : le clavier réel, le glissé des curseurs au doigt, le geste de retour et la fluidité de l'eau.
- **TalkBack** : l'écran annonce son nouveau titre, mais ce n'est pas écouté sur appareil.
- **L'heure et la batterie du téléphone sur l'eau** : leur couleur se règle en V4.
