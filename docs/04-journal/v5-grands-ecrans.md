# V5c : tablette et pliable

Lot V5c, sur la base de Bacs (V5b). Décisions : ADR-017, §5, §8 et §9.

## Livré

- **Barre à gauche** sur grand écran : verticale, centrée, toujours là une fois l'accueil fini. L'eau de l'en-tête passe dessous, les titres et le contenu commencent après elle.
- **Bacs côte à côte** dès 640 dp : la liste, et la fiche du bac choisi, ou celle du premier. Le bac ouvert est entouré dans la liste. Une seule eau vit : celle de la fiche.
- **Aujourd'hui sur deux colonnes** dès 520 dp de contenu.
- **Réglages, recherche et aide** bornés à 640 dp.
- **Pliable à moitié ouvert** : ni texte ni bouton sous la pliure, question « Quitter sans enregistrer ? » comprise.
- **Plier, déplier, tourner** garde la destination, la pile, l'état des écrans et la saisie.

## Choix

- La fiche ouverte d'office n'entre pas dans la pile : replier l'appareil ramène à la liste, et non à un bac qu'on n'a pas ouvert.
- Le retour quitte la liste et la fiche ensemble. Ne fermer que la fiche montrerait celle d'un autre bac.
- À partir de 150 % de texte, un seul volet : les mots ont besoin de toute la largeur.
- Sur une pliure, un écran qui n'a pas deux volets prend un seul côté ; l'eau couvre l'autre.
- Dans une fenêtre trop basse pour elle, la barre de gauche défile.
- La place de « Noter » (en bas à droite) reste libre ; rien ne s'y affiche avant M2.

## Gardes éprouvées

À REMPLIR

## Non vérifié

- Rien n'a été vu sur une tablette ni un pliable réels : la pliure est simulée, et aucune animation de pliage n'a été observée.
- Le navigateur et le bureau : mêmes règles, aucune image dédiée.
- L'écran « Mettre un lot dans ce bac » laisse la place de la barre, mais son en-tête d'eau ne passe pas encore dessous, et sa question « Quitter » peut tomber sous une pliure. À faire dans cet écran une fois la #65 fusionnée.
