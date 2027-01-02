# V5c : tablette et pliable

Lot V5c, sur la base de Bacs (V5b). Décisions : ADR-017, §5, §8 et §9.

## Livré

- **Barre à gauche** sur grand écran : verticale, centrée, toujours là une fois l'accueil fini. L'eau de l'en-tête passe dessous, les titres et le contenu commencent après elle.
- **Bacs côte à côte** dès 640 dp : la liste, et la fiche du bac choisi, ou celle du premier. Le bac ouvert est entouré dans la liste. Une seule eau vit : celle de la fiche.
- **Aujourd'hui sur deux colonnes** dès 520 dp de contenu.
- **Réglages, recherche et aide** bornés à 640 dp.
- **Pliable à moitié ouvert** : ni texte ni bouton sous la pliure, question « Quitter sans enregistrer ? » comprise.
- **L'écran d'un lot** (#65) laisse la place de la barre ; sa question et son calendrier évitent la pliure.
- **Plier, déplier, tourner** garde la destination, la pile, l'état des écrans et la saisie.

## Choix

- La fiche ouverte d'office n'entre pas dans la pile : replier l'appareil ramène à la liste, et non à un bac qu'on n'a pas ouvert.
- Le retour quitte la liste et la fiche ensemble. Ne fermer que la fiche montrerait celle d'un autre bac.
- À partir de 150 % de texte, un seul volet : les mots ont besoin de toute la largeur.
- La liste et la fiche gardent chacune leur loupe et leur « ? » : chaque « ? » ouvre l'aide de son écran.
- Sur une pliure, un écran qui n'a pas deux volets prend un seul côté ; l'eau couvre l'autre.
- Dans une fenêtre trop basse pour elle, la barre de gauche défile.
- La place de « Noter » (en bas à droite) reste libre ; rien ne s'y affiche avant M2.

## Gardes éprouvées

38 violations volontaires jouées sur la CI, une par une, à côté d'un témoin vert : 37 refusées, une qui ne l'est pas (voir « Non vérifié »).

| Ce qui est gardé | Violations | Test qui refuse |
|---|---|---|
| Les seuils de la barre : 600 dp, et 480 dp de haut si la fenêtre n'est pas étroite | seuil large, seuil bas, fenêtre basse et étroite | `WindowShapeTest`, `DestinationBarTest` |
| La mesure est celle de la fenêtre, pas de la place au-dessus du clavier | mesure au-dessus du clavier | `BigScreenTest` |
| La barre de gauche : toujours là, sauf à l'accueil ; elle défile si besoin ; l'écran commence après elle | effacée en profondeur, effacée par le clavier, montrée à l'accueil, sans défilement, écran dessous | `DestinationBarTest` |
| Ses noms tiennent à toute taille de texte | nom coupé | `FloatingBarTest` |
| Deux volets dès 640 dp, la fiche du premier bac d'office, un bac remplace l'autre, le retour quitte les deux | seuil, sans premier bac, bac empilé, retour de la fiche seule | `WindowShapeTest`, `TankPanesTest` |
| Une seule eau vit, et le bac ouvert est marqué | deux eaux, bac non marqué | `OneLivingTankTest` |
| Rien d'important sous la pliure, et rien ne change à plat | verticale ignorée, horizontale ignorée, fiche dessous, question dessous, pli à plat pris pour une pliure, petit côté choisi (deux sens) | `FoldTest`, `TankPanesTest`, `WindowFoldTest` |
| Aujourd'hui en deux colonnes dès 520 dp, jamais en très gros texte | seuil, très gros texte | `TodayContentTest` |
| Titres et corps commencent après la barre, le corps s'arrête à 640 dp | corps étiré, corps dessous, titre dessous | `SideInsetTest` |
| Changer de destination retire la question en attente | question gardée | `RouteStackTest` |
| L'écran d'un lot : sa question et son calendrier hors de la pliure, son corps après la barre | question dessous, calendrier dessous, corps dessous | `FoldTest`, `StockingContentTest` |
| Restes de la relecture de Bacs | appétit montré seul, fiche d'un bac d'une autre ferme, jours négatifs, rythme économe tu, dessin gardé en très gros texte | `ReadTanksTest`, `BacsContentTest` |

## Trouvé en route

- La fiche du premier bac ne s'ouvrait jamais : la pile était comparée à une liste d'un autre genre, toujours différente. Quatre tests l'ont dit au premier essai.

## Non vérifié

- La question « Quitter » prend toute la largeur de la fenêtre sur une pliure (`usePlatformDefaultWidth`), car la largeur d'Android pourrait la recentrer dessous. Retirer ce réglage ne fait échouer aucun test : Robolectric ne montre pas de différence. À regarder sur un vrai pliable.
- Un échec vu une seule fois sur la CI (exécution 53329181125), et non expliqué. `StackDisplayTest`, « une destination cachee garde l'etat et les ViewModels de ses ecrans », ligne 141 : `kotlinx.coroutines.test.UncaughtExceptionsBeforeTest: There were uncaught exceptions before the test started.` L'exception vient d'un test précédent ; le journal de la CI n'a gardé ni son nom ni sa trace. Pas revu en 60 passages de la suite (12 machines, 5 passages chacune, exécution 53331683021).
- Rien n'a été vu sur une tablette ni un pliable réels : la pliure est simulée, et aucune animation de pliage n'a été observée.
- `FoldTest` ne parcourt ni l'accueil ni le refus d'une base trop récente.
- La place du défilement après un pliage n'a pas de test dédié.
- Le navigateur et le bureau : mêmes règles, aucune image dédiée.
