# Journal : les barres du système, et les défauts du premier essai

**Défaut**, vu sur un téléphone le 2026-12-26 (Xiaomi 2607DRA18G, Android 16, 1280 × 2772) : la loupe et l'aide étaient dessinées par-dessus l'heure et la batterie, et la barre de gestes passait sur « Ajouter un bac ». `MainActivity` dessine bord à bord (`enableEdgeToEdge`), mais aucune marge n'était appliquée. Les images de la CI ont des marges nulles et ne pouvaient pas le voir.

## Ce qui change
- **Une seule marge, à un seul endroit.** `App` entoure tous les écrans de `safeDrawingPadding` : barres du système, encoche (paysage compris) et clavier. Aucun écran n'en ajoute, donc rien n'est compté deux fois.
- **L'ouverture couvre toujours tout l'écran.** Sa signature garde 48 dp en bas.
- **Le clavier** : l'activité passe en `adjustResize`, pour que sa hauteur parvienne à l'app aussi sur les anciens Android.
- **L'heure et la batterie restent lisibles** quand l'app est en sombre sur un téléphone en clair, et l'inverse : leur couleur suit le thème de l'app, plus celui du téléphone.

## Le test
`SystemMarginsTest` lance la vraie activité et lui donne des marges non nulles, dont les 117 px du téléphone.

| | Sans le correctif | Avec |
|---|---|---|
| Haut de la loupe, barre d'état de 117 px | 4 px | 121 px |
| Bord gauche du titre, encoche de 90 px | 16 px | 106 px |
| Bas de « Commencer », barre de navigation de 60 px | 470 px | 410 px |

Le clavier et la barre de navigation ne s'additionnent pas : seule la plus haute des deux compte.

**Clavier ouvert sur le champ du bas** : l'en-tête garde sa place, et le champ reste visible entre l'en-tête et le clavier. Sur le téléphone, toute l'app glissait vers le haut et le titre passait sous l'heure : c'est ce que fait Android sans `adjustResize`. La JVM ne joue pas ce glissement ; le test vérifie donc aussi que le mode est bien posé.

## Autres défauts du premier essai
- **Un champ vide n'est plus traité comme une faute.** Il dit quoi écrire (« Écris le diamètre, en cm. »). « Doit être plus grand que 0 » reste pour un 0 écrit, que le champ garde maintenant au lieu de l'effacer. Même champ à l'accueil et dans Paramètres.
- **Petits volumes** : sous 0,1 m³, les litres seuls (« 5 L d'eau » au lieu de « 0,0 m³ · 5 L d'eau »).
- **Une boîte sans poids reste refusée**, avec un message qui dit quoi faire. L'accepter demande une table : elle attend `feeding_unit` (US-29, M2 ; décision de la Coordination du 2026-12-26). Le téléphone porte une vraie ferme, dans la version 1 de la base.

- **Fond rose lavande.** Seize rôles de Material 3 n'étaient pas remplis, dans toutes les palettes et les deux modes : `background`, `onBackground`, `surfaceVariant`, `surfaceTint` et les douze couleurs « fixed ». Ils gardaient le violet de Material, et `App` peint `background`. Ce rose était sur toutes les images de référence ; personne ne l'avait relevé avant le téléphone. Les rôles viennent maintenant de `tokens.py`, contrastes compris (0 échec sur 6 240 paires). `ColorSchemeRolesTest` lit les rôles sur la classe de Material : un rôle ajouté plus tard sera contrôlé d'office.
- **Ouverture « beaucoup trop rapide ».** Sa durée se compte depuis le relais : 3 200 ms, ou 2 000 ms les fois suivantes (ADR-004). La version courte n'avait encore jamais été jouée dans l'app ; elle l'est maintenant dès la deuxième ouverture d'un même `versionCode`.

## Non vérifié à ce stade
- **L'ouverture à l'œil**, dans ses nouvelles durées : à juger sur le téléphone.
- **Le rendu sur un téléphone** : à revoir avec le prochain APK d'essai, en portrait, en paysage et clavier ouvert.
- **La couleur de l'heure et de la batterie** n'a pas de test.
- **Android 14 et avant** : non joué. Robolectric tourne sur l'API 36.
