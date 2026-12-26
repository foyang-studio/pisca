# Journal : les barres du système ne recouvrent plus l'app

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

## Non vérifié à ce stade
- **Le rendu sur un téléphone** : à revoir avec le prochain APK d'essai, en portrait, en paysage et clavier ouvert.
- **La couleur de l'heure et de la batterie** n'a pas de test.
- **Android 14 et avant** : non joué. Robolectric tourne sur l'API 36.
