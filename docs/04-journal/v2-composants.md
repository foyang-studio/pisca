# V2 : les composants de l'eau

**Exigences** : US-02, ENF-3.6, ENF-5, ADR-016. Maquette : `docs/02-design/directions/vivier/trois-directions.html`, direction A. Spécification : `composants.md` §14 à §16.

## Ce qui est livré
- **Bac dessiné** (`DrawnTank`, `TankPicture`) : rond, rectangulaire ou de forme inconnue, avec cinq matières. Un silure de profil y nage, par deux.
- **En-tête d'eau** (`WaterHeader`) et **journée en gouttes** (`DayDrops`).
- **Un temps commun** (`rememberWaterClock`) : l'eau vit 8 s, puis s'arrête sur l'image dont elle est partie. Elle repart au retour sur l'écran ou dans l'app. Avec les animations réduites, elle ne bouge pas.

Aucun écran ne les emploie encore : l'accueil arrive avec V3, Aujourd'hui avec V4. Les gouttes attendent M2, car il n'y a pas encore de repas à montrer.

## Décisions
- **La hauteur du bac n'est pas connue.** Le bord au-dessus de l'eau fait 10 dp pour tous les bacs, sans champ ni chiffre (Coordination).
- **Une dimension manquante** donne le dessin neutre, comme un volume seul. Pendant la saisie, le bac prend forme quand on peut le dessiner sans rien inventer.
- **Proportions bornées** : un bac de 20 m sur 1 m de profondeur garde 26 dp d'eau. C'est le seul endroit où le dessin s'écarte des dimensions.
- **Écart avec la maquette** : le fond de l'en-tête s'arrête au ton 40. Plus clair, comme dans la maquette, il ferait perdre du contraste au texte.
- **Couleurs** : trois rampes communes de plus (`tarp`, `concrete`, `earth`). Elles ne changent pas avec la palette.

## Gardes, éprouvées par violation

| Garde | Violation | Refus |
|---|---|---|
| Même bord pour tous | Bord multiplié par l'échelle | `TankGeometryTest` échoue |
| Rien d'inventé si une dimension manque | Un diamètre nul accepté | `TankGeometryTest` échoue |
| Texte lisible sur l'eau, mesuré sur l'image | Rais à 0,6 d'opacité | 2,3:1 pour 4,5:1 |
| L'eau s'arrête sur l'image de départ | Vague de 2,5 longueurs par tour | 2 800 points sautent |
| Animations réduites : eau immobile | Réglage ignoré | `WaterTest` échoue |
| Le dessin ne s'annonce pas | « 2 silures » dit par TalkBack | `WaterTest` échoue |

Konsist a refusé la première version : proportions et opacités écrites dans le code, durée hors de `PiscaMotion`. Elles sont passées dans les tokens.

## Non vérifié à ce stade
- **La fluidité sur un téléphone** (ENF-3.6), surtout avec plusieurs bacs à l'écran.
- **Le mouvement à l'œil** : relu en images fixes seulement.
- **La lisibilité en plein soleil.**
- **L'heure et la batterie du téléphone sur l'en-tête** : leur couleur se règle avec l'écran, en V4.
