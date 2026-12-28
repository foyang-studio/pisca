# V1 : cinq silures dans l'ouverture

**Exigences** : US-00, ENF-3.6, ENF-5, ADR-016. Référence : `docs/02-design/directions/vivier/silures.js`.

## Ce qui change
- Cinq silures vus du dessus entrent par les bords, nagent sous l'icône et les textes, puis fuient quand la goutte d'or touche l'eau.
- **Version longue** : ils entrent avec les premières ondes. **Version courte** : on les prend en route, et ils fuient moins loin.
- **Animations réduites** : les mêmes silures, immobiles, avant leur fuite.
- Leur nombre est un décor. TalkBack annonce la même phrase qu'avant.
- Couleurs tirées de la rampe d'eau, constantes dans `sys.motion.silures`. Le dos prend le ton 40 : la maquette avait `#2F6F69`, qui n'est pas dans la rampe.

## Un écart avec la maquette
Les barbillons ont une opacité de 0,4, contre 0,8. Un silure peut passer sous la signature : à 0,8, le petit texte tombait à 2,5:1 au lieu des 4,5:1 d'ENF-5. À 0,4, il garde 4,9:1. Le corps du poisson laisse 5,1:1 dans tous les cas.

## Gardes, éprouvées par violation

| Garde | Violation | Refus |
|---|---|---|
| La fuite commence à l'impact | Fuite avancée à la moitié du temps | `SilureTest` échoue |
| La fuite éloigne de la goutte | Sens inversé | « des silures reviennent sur la goutte » |
| La version courte les prend en route | Départ à 100 ms | `SilureTest` échoue |
| Textes lisibles par-dessus un silure | Barbillons à 0,8 | `SilureTest` échoue |

Le contrôle detekt complet (`check`) a refusé deux signatures trop longues, que `detekt` lancé seul ne voyait pas. Elles sont regroupées : `GoutteTime`, et la place d'un silure en un `Offset`.

## Coût
L'échine, les tracés, les traits et le dégradé sont gardés d'une image à l'autre. Mesuré sur la JVM, en rendu logiciel, à 1280 × 2772 : environ 4 Ko alloués et 4,8 ms par image pour les cinq silures. Ce n'est pas une mesure du téléphone, qui dessine avec son processeur graphique.

## Non vérifié à ce stade
- **La fluidité sur un téléphone** (ENF-3.6). Si elle n'est pas tenue, on retire des silures (ADR-016).
- **Le mouvement à l'œil** : relu en images fixes seulement. À juger avec l'APK n° 2.
- **Un toucher avant la goutte** : l'ouverture saute à sa composition finale, silures compris. À regarder sur le téléphone.
