# ADR-016 — Direction visuelle « Le vivier »

- **Statut** : **accepté le 2026-12-26** par le fondateur, après son premier essai sur téléphone.
- **Exigences** : US-00, US-01, US-02, ENF-3, ENF-5 ; complète ADR-004.
- **Maquettes** : `docs/02-design/directions/vivier/` : `trois-directions.html` (direction A) et `ouverture-silures.html`.

## Contexte

Le fondateur a jugé les écrans de M1 « beaucoup trop simplistes » et l'ouverture « beaucoup trop rapide ». Les écrans étaient justes, mais faits de formulaires et de cartes unies : les composants et les promesses de la phase 2 n'y étaient pas visibles. Trois directions ont été maquettées sur sa vraie ferme : A « Le vivier », B « Le grand marché », C « La nuit dorée ».

## Décision

**A, « Le vivier » : l'app est faite d'eau.** L'ouverture garde son dessin actuel (concept « Goutte », ADR-004) et reçoit des silures.

1. **Ouverture.** Tout reste : monogramme, caustiques, ondes, bulles, goutte d'or. S'y ajoutent cinq silures **vus du dessus**, comme la surface. Ils entrent par les bords, puis s'écartent quand la goutte touche l'eau. Ils passent sous le logotype et les textes. Référence : `silures.js`.
2. **Durées**, comptées depuis le relais Compose : 3 200 ms au premier lancement et après une mise à jour, 2 000 ms ensuite. Un toucher abrège. Notification, raccourci et animations réduites : rien ne change.
3. **Le bac dessiné** devient le composant signature : forme et proportions tirées des dimensions saisies, niveau d'eau, matière selon le type. On le voit à l'accueil, dans Aujourd'hui et dans la fiche du bac.
4. **En-tête d'eau** sur les écrans principaux, contenu sur des cartes claires, et une seule action principale par écran.
5. **Accueil : une question par écran.** Le bac prend forme pendant la saisie. Un curseur ne remplace jamais la saisie au clavier d'une valeur exacte.
6. **Aujourd'hui** : le prochain geste d'abord, la journée en gouttes, puis les bacs.

## Règles

- **Le dessin ne ment pas.** Les silures d'un bac sont un décor, jamais un compte : leur nombre ne suit pas l'effectif, et TalkBack ne l'annonce pas. Mais le décor ne contredit pas le texte (2027-01-02) : **pas de silure sans lot en cours**, dans Bacs comme dans Aujourd'hui. L'eau y reste vivante, avec ses reflets et des bulles, et les silures apparaissent quand un lot arrive. Un lot au nombre inconnu garde les siens. L'accueil et les en-têtes ne changent pas. Un bac saisi par son volume a une forme inconnue : il reçoit un dessin neutre, sans proportions inventées.
- **Aucune fonction promise avant d'exister** (ENF-0) : les repas des maquettes n'apparaissent qu'avec M2.
- **Couleurs** : celles des tokens, dans les cinq palettes, en clair et en sombre. Contrastes d'ENF-5 mesurés sur l'eau, pas seulement sur fond uni. L'eau du décor suit la palette (V5a, 2026-12-29) ; l'eau des mesures, l'argent, la réussite et les alertes ne changent jamais ; l'ouverture reste en Eau profonde, la marque.
- **Coût** : l'animation s'arrête hors écran et suit la charte (`ambientLoops`). Le budget d'images d'ENF-3.6 se mesure sur un appareil d'entrée de gamme. S'il n'est pas tenu, on retire des silures avant de réduire la fluidité.
- **Animations réduites** : même composition, immobile.
- **200 % de texte** : le dessin cède sa place au texte, jamais l'inverse.

## Conséquences

- La porte de M1 ne se ferme qu'une fois l'accueil, Aujourd'hui, Paramètres, Recherche et Aide refaits dans cette direction, et **vus par le fondateur sur son téléphone**.
- La date de fin de M1 est à recalculer ; le lot n'est pas encore chiffré.
- L'objectif de 2 minutes de l'US-01 est à remesurer : une question par écran ne doit pas ralentir l'accueil.

## Non vérifié

- La fluidité des silures sur un téléphone : les maquettes n'ont été regardées qu'en images fixes, dans un navigateur d'ordinateur.
- La lisibilité de l'eau en plein soleil.
