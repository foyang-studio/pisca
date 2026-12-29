# Contrastes vérifiés

> GÉNÉRÉ par `docs/02-design/outils/tokens.py`. Ratio WCAG 2.x calculé sur les valeurs hexadécimales livrées.
> Seuils : 4,5 texte (AA), 7 chiffres critiques et texte de carte (AAA), 3 objets graphiques et bordures (WCAG 1.4.11).
> Séparation (ΔE_ok, informative, comme au lot 1) : sous 0.08, deux aplats voisins se confondent facilement. La couleur ne porte jamais seule l’information (ENF-5.6). La dernière colonne du sommaire donne, pour chaque palette, l’écart minimal entre sa primaire et une teinte qui porte un sens.

**4 palettes statiques : 656 paires. Dynamique : 7872 paires simulées sur 48 couleurs sources. 0 échec(s) au total.**

## Sommaire

| Palette | Paires | Échecs | Plus petite marge | Primaire ↔ teintes de sens, ΔE_ok min |
|---|---:|---:|---|---:|
| Eau profonde | 164 | 0 | dark `onSecondaryContainer` sur `secondaryContainer` : 7.16 pour 7 | 0.058 |
| Lagune | 164 | 0 | dark `success.onContainer` sur `success.container` : 7.19 pour 7 | 0.126 |
| Basalte | 164 | 0 | dark `success.onContainer` sur `success.container` : 7.19 pour 7 | 0.082 |
| Argile | 164 | 0 | dark `onSecondaryContainer` sur `secondaryContainer` : 7.18 pour 7 | 0.079 |
| Dynamique (simulée) | 7872 | 0 | dark `onPrimaryContainer` sur `primaryContainer` : 7.06 pour 7 (teinte 150°, chroma 0.16) | voir la note |

## Différences entre palettes

Deux palettes doivent se distinguer d'un coup d'œil, en clair comme en sombre. Contrôle bloquant : `primary` ≥ 0.075 et `surfaceContainerHighest` ≥ 0.015 (ΔE_ok), pour chaque paire et chaque mode.

| Palettes | Mode | `primary` | `primaryContainer` | `secondaryContainer` | `surface` | `surfaceContainerHighest` | Verdict |
|---|---|---:|---:|---:|---:|---:|---|
| Eau profonde / Lagune | light | 0.151 | 0.057 | 0.037 | 0.010 | 0.034 | OK |
| Eau profonde / Lagune | dark | 0.086 | 0.124 | 0.052 | 0.034 | 0.037 | OK |
| Eau profonde / Basalte | light | 0.195 | 0.091 | 0.056 | 0.013 | 0.039 | OK |
| Eau profonde / Basalte | dark | 0.153 | 0.186 | 0.071 | 0.039 | 0.039 | OK |
| Eau profonde / Argile | light | 0.082 | 0.064 | 0.033 | 0.008 | 0.017 | OK |
| Eau profonde / Argile | dark | 0.082 | 0.066 | 0.040 | 0.017 | 0.018 | OK |
| Lagune / Basalte | light | 0.124 | 0.035 | 0.023 | 0.006 | 0.022 | OK |
| Lagune / Basalte | dark | 0.076 | 0.114 | 0.030 | 0.023 | 0.020 | OK |
| Lagune / Argile | light | 0.171 | 0.043 | 0.028 | 0.011 | 0.041 | OK |
| Lagune / Argile | dark | 0.088 | 0.142 | 0.046 | 0.042 | 0.044 | OK |
| Basalte / Argile | light | 0.156 | 0.053 | 0.034 | 0.012 | 0.037 | OK |
| Basalte / Argile | dark | 0.110 | 0.158 | 0.045 | 0.036 | 0.037 | OK |

## Différences entre eaux

L'en-tête d'eau suit la palette (V5a). Contrôle bloquant : entre deux palettes, `header.top` ≥ 0.04 et `header.bottom` ≥ 0.075 (ΔE_ok) ; entre une eau et la couleur d'alerte (`attention.color`), ≥ 0.05.

| Eaux | Mode | `header.top` | `header.bottom` | Verdict |
|---|---|---:|---:|---|
| Eau profonde / Lagune | light | 0.097 | 0.154 | OK |
| Eau profonde / Basalte | light | 0.162 | 0.186 | OK |
| Eau profonde / Argile | light | 0.113 | 0.154 | OK |
| Lagune / Basalte | light | 0.086 | 0.097 | OK |
| Lagune / Argile | light | 0.164 | 0.233 | OK |
| Basalte / Argile | light | 0.174 | 0.190 | OK |
| Eau profonde / alerte | light | 0.255 | 0.219 | OK |
| Lagune / alerte | light | 0.290 | 0.286 | OK |
| Basalte / alerte | light | 0.281 | 0.227 | OK |
| Argile / alerte | light | 0.187 | 0.065 | OK |
| Eau profonde / Lagune | dark | 0.071 | 0.133 | OK |
| Eau profonde / Basalte | dark | 0.121 | 0.179 | OK |
| Eau profonde / Argile | dark | 0.084 | 0.138 | OK |
| Lagune / Basalte | dark | 0.065 | 0.091 | OK |
| Lagune / Argile | dark | 0.119 | 0.210 | OK |
| Basalte / Argile | dark | 0.129 | 0.190 | OK |
| Eau profonde / alerte | dark | 0.596 | 0.454 | OK |
| Lagune / alerte | dark | 0.604 | 0.481 | OK |
| Basalte / alerte | dark | 0.605 | 0.471 | OK |
| Argile / alerte | dark | 0.587 | 0.431 | OK |

**Dynamique.** Les contrastes ne dépendent que de la luminance, donc du ton : la teinte du fond d'écran ne les change pas. Le balayage le vérifie sur 24 teintes × 2 chromas. La séparation, elle, dépend de la teinte : un fond d'écran vert rapproche la primaire du succès. C'est accepté parce que la couleur ne porte jamais seule l'information (ENF-5.6) ; la séparation n'est donc pas une condition pour la Dynamique.

## Eau profonde

*L'eau sombre et verte des bacs hors-sol.*

| Mode | Premier plan | Fond | Ratio | Seuil | Verdict | Usage |
|---|---|---|---:|---:|---|---|
| light | `onPrimary` #FFFFFF | `primary` #1B6C67 | 6.20 | 4.5 | OK | libellé sur bouton plein |
| light | `onPrimaryContainer` #09201D | `primaryContainer` #B4F0F0 | 13.48 | 7 | OK | texte de carte |
| light | `onSecondary` #FFFFFF | `secondary` #3C6860 | 6.29 | 4.5 | OK | libellé sur bouton plein |
| light | `onSecondaryContainer` #121E1C | `secondaryContainer` #CCEAE5 | 13.41 | 7 | OK | texte de carte |
| light | `onTertiary` #FFFFFF | `tertiary` #A13419 | 6.95 | 4.5 | OK | libellé sur bouton plein |
| light | `onTertiaryContainer` #340D07 | `tertiaryContainer` #FADBD0 | 13.35 | 7 | OK | texte de carte |
| light | `onError` #FFFFFF | `error` #9F295E | 7.11 | 4.5 | OK | libellé sur bouton plein |
| light | `onErrorContainer` #320B1B | `errorContainer` #FAD8E2 | 13.33 | 4.5 | OK | texte de carte |
| light | `onSurface` #151D1C | `surface` #F6FBFA | 16.41 | 7 | OK | texte et chiffres critiques |
| light | `onSurfaceVariant` #3A4B48 | `surface` #F6FBFA | 8.82 | 4.5 | OK | texte secondaire |
| light | `onSurface` #151D1C | `surfaceContainerLowest` #FFFFFF | 17.15 | 7 | OK | texte et chiffres critiques |
| light | `onSurfaceVariant` #3A4B48 | `surfaceContainerLowest` #FFFFFF | 9.21 | 4.5 | OK | texte secondaire |
| light | `onSurface` #151D1C | `surfaceContainerLow` #EDF6F4 | 15.59 | 7 | OK | texte et chiffres critiques |
| light | `onSurfaceVariant` #3A4B48 | `surfaceContainerLow` #EDF6F4 | 8.37 | 4.5 | OK | texte secondaire |
| light | `onSurface` #151D1C | `surfaceContainer` #E6F0EF | 14.76 | 7 | OK | texte et chiffres critiques |
| light | `onSurfaceVariant` #3A4B48 | `surfaceContainer` #E6F0EF | 7.93 | 4.5 | OK | texte secondaire |
| light | `onSurface` #151D1C | `surfaceContainerHigh` #E0EBE9 | 14.07 | 7 | OK | texte et chiffres critiques |
| light | `onSurfaceVariant` #3A4B48 | `surfaceContainerHigh` #E0EBE9 | 7.56 | 4.5 | OK | texte secondaire |
| light | `onSurface` #151D1C | `surfaceContainerHighest` #DAE5E3 | 13.31 | 7 | OK | texte et chiffres critiques |
| light | `onSurfaceVariant` #3A4B48 | `surfaceContainerHighest` #DAE5E3 | 7.15 | 4.5 | OK | texte secondaire |
| light | `onBackground` #151D1C | `background` #F6FBFA | 16.41 | 7 | OK | texte sur le fond de l'écran |
| light | `onSurfaceVariant` #3A4B48 | `surfaceVariant` #D3E8E4 | 7.21 | 4.5 | OK | texte secondaire |
| light | `onPrimaryFixed` #09201D | `primaryFixed` #B4F0F0 | 13.48 | 4.5 | OK | texte sur couleur fixe |
| light | `onPrimaryFixedVariant` #16514C | `primaryFixed` #B4F0F0 | 7.20 | 4.5 | OK | texte secondaire sur couleur fixe |
| light | `onPrimaryFixed` #09201D | `primaryFixedDim` #89D7D6 | 10.32 | 4.5 | OK | texte sur couleur fixe |
| light | `onPrimaryFixedVariant` #16514C | `primaryFixedDim` #89D7D6 | 5.51 | 4.5 | OK | texte secondaire sur couleur fixe |
| light | `onSecondaryFixed` #121E1C | `secondaryFixed` #CCEAE5 | 13.41 | 4.5 | OK | texte sur couleur fixe |
| light | `onSecondaryFixedVariant` #2E4E48 | `secondaryFixed` #CCEAE5 | 7.16 | 4.5 | OK | texte secondaire sur couleur fixe |
| light | `onSecondaryFixed` #121E1C | `secondaryFixedDim` #ACCFCA | 10.20 | 4.5 | OK | texte sur couleur fixe |
| light | `onSecondaryFixedVariant` #2E4E48 | `secondaryFixedDim` #ACCFCA | 5.45 | 4.5 | OK | texte secondaire sur couleur fixe |
| light | `onTertiaryFixed` #340D07 | `tertiaryFixed` #FADBD0 | 13.35 | 4.5 | OK | texte sur couleur fixe |
| light | `onTertiaryFixedVariant` #7C2412 | `tertiaryFixed` #FADBD0 | 7.61 | 4.5 | OK | texte secondaire sur couleur fixe |
| light | `onTertiaryFixed` #340D07 | `tertiaryFixedDim` #F8B49D | 9.95 | 4.5 | OK | texte sur couleur fixe |
| light | `onTertiaryFixedVariant` #7C2412 | `tertiaryFixedDim` #F8B49D | 5.67 | 4.5 | OK | texte secondaire sur couleur fixe |
| light | `primary` #1B6C67 | `surface` #F6FBFA | 5.93 | 4.5 | OK | texte ou icône coloré |
| light | `primary` #1B6C67 | `surfaceContainerHighest` #DAE5E3 | 4.81 | 4.5 | OK | texte ou icône coloré |
| light | `tertiary` #A13419 | `surface` #F6FBFA | 6.65 | 4.5 | OK | texte ou icône coloré |
| light | `tertiary` #A13419 | `surfaceContainerHighest` #DAE5E3 | 5.40 | 4.5 | OK | texte ou icône coloré |
| light | `error` #9F295E | `surface` #F6FBFA | 6.81 | 4.5 | OK | texte ou icône coloré |
| light | `error` #9F295E | `surfaceContainerHighest` #DAE5E3 | 5.52 | 4.5 | OK | texte ou icône coloré |
| light | `outline` #697C79 | `surface` #F6FBFA | 4.22 | 3 | OK | bordure interactive (WCAG 1.4.11) |
| light | `outline` #697C79 | `surfaceContainerHighest` #DAE5E3 | 3.42 | 3 | OK | bordure interactive (WCAG 1.4.11) |
| light | `inverseOnSurface` #EAF3F2 | `inverseSurface` #2A3231 | 11.63 | 4.5 | OK | message éphémère (snackbar) |
| light | `inversePrimary` #89D7D6 | `inverseSurface` #2A3231 | 7.98 | 4.5 | OK | action du message éphémère |
| light | `money.color` #664F0A | `surface` #F6FBFA | 7.48 | 4.5 | OK | texte money |
| light | `money.color` #664F0A | `surfaceContainerHighest` #DAE5E3 | 6.06 | 4.5 | OK | texte money sur carte |
| light | `money.onColor` #FFFFFF | `money.color` #664F0A | 7.81 | 4.5 | OK | libellé sur pastille money |
| light | `money.onContainer` #221B05 | `money.container` #FCDEAB | 13.18 | 7 | OK | texte sur conteneur money |
| light | `success.color` #1E6F44 | `surface` #F6FBFA | 5.89 | 4.5 | OK | texte success |
| light | `success.color` #1E6F44 | `surfaceContainerHighest` #DAE5E3 | 4.78 | 4.5 | OK | texte success sur carte |
| light | `success.onColor` #FFFFFF | `success.color` #1E6F44 | 6.15 | 4.5 | OK | libellé sur pastille success |
| light | `success.onContainer` #0A2113 | `success.container` #B8F3CB | 13.49 | 7 | OK | texte sur conteneur success |
| light | `attention.color` #A13419 | `surface` #F6FBFA | 6.65 | 4.5 | OK | texte attention |
| light | `attention.color` #A13419 | `surfaceContainerHighest` #DAE5E3 | 5.40 | 4.5 | OK | texte attention sur carte |
| light | `attention.onColor` #FFFFFF | `attention.color` #A13419 | 6.95 | 4.5 | OK | libellé sur pastille attention |
| light | `attention.onContainer` #340D07 | `attention.container` #FADBD0 | 13.35 | 7 | OK | texte sur conteneur attention |
| light | `onSurface` #151D1C | `tertiaryContainer` #FADBD0 | 13.16 | 7 | OK | ligne « maintenant » du ruban et des tâches |
| light | `onSurfaceVariant` #3A4B48 | `tertiaryContainer` #FADBD0 | 7.07 | 4.5 | OK | détail de la ligne « maintenant » |
| light | `water.color` #208883 | `surface` #F6FBFA | 4.09 | 3 | OK | niveau d'eau du jumeau (objet graphique) |
| light | `water.deep` #16514C | `water.band` #89D7D6 | 5.51 | 3 | OK | limite de la fourchette sur le jumeau |
| light | `header.content` #EDFDFE | `header.top` #113834 | 12.25 | 4.5 | OK | texte sur l'en-tête d'eau |
| light | `header.content` #EDFDFE | `header.bottom` #1B6C67 | 5.93 | 4.5 | OK | texte sur l'en-tête d'eau |
| light | `tank.tarp` #196396 | `surface` #F6FBFA | 6.15 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tank.tarp` #196396 | `surfaceContainerHighest` #DAE5E3 | 4.99 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tankOnWater.tarp` #9ACDF8 | `header.top` #113834 | 7.60 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| light | `tankOnWater.tarp` #9ACDF8 | `header.bottom` #1B6C67 | 3.68 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| light | `tank.concrete` #717975 | `surface` #F6FBFA | 4.28 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tank.concrete` #717975 | `surfaceContainerHighest` #DAE5E3 | 3.47 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tankOnWater.concrete` #C2C8C5 | `header.top` #113834 | 7.54 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| light | `tankOnWater.concrete` #C2C8C5 | `header.bottom` #1B6C67 | 3.65 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| light | `tank.plastic` #16514C | `surface` #F6FBFA | 8.68 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tank.plastic` #16514C | `surfaceContainerHighest` #DAE5E3 | 7.04 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tankOnWater.plastic` #A7E8E9 | `header.top` #113834 | 9.37 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| light | `tankOnWater.plastic` #A7E8E9 | `header.bottom` #1B6C67 | 4.54 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| light | `tank.pond` #7C5528 | `surface` #F6FBFA | 6.31 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tank.pond` #7C5528 | `surfaceContainerHighest` #DAE5E3 | 5.11 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tankOnWater.pond` #E2BF9C | `header.top` #113834 | 7.42 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| light | `tankOnWater.pond` #E2BF9C | `header.bottom` #1B6C67 | 3.59 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| light | `tank.cage` #4D5550 | `surface` #F6FBFA | 7.36 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tank.cage` #4D5550 | `surfaceContainerHighest` #DAE5E3 | 5.97 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tankOnWater.cage` #DEE4E1 | `header.top` #113834 | 9.94 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| light | `tankOnWater.cage` #DEE4E1 | `header.bottom` #1B6C67 | 4.81 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `onPrimary` #113834 | `primary` #89D7D6 | 7.78 | 4.5 | OK | libellé sur bouton plein |
| dark | `onPrimaryContainer` #B4F0F0 | `primaryContainer` #16514C | 7.20 | 7 | OK | texte de carte |
| dark | `onSecondary` #203531 | `secondary` #ACCFCA | 7.76 | 4.5 | OK | libellé sur bouton plein |
| dark | `onSecondaryContainer` #CCEAE5 | `secondaryContainer` #2E4E48 | 7.16 | 7 | OK | texte de carte |
| dark | `onTertiary` #57180D | `tertiary` #F8B49D | 7.79 | 4.5 | OK | libellé sur bouton plein |
| dark | `onTertiaryContainer` #FADBD0 | `tertiaryContainer` #7C2412 | 7.61 | 7 | OK | texte de carte |
| dark | `onError` #551330 | `error` #F8AEC6 | 7.79 | 4.5 | OK | libellé sur bouton plein |
| dark | `onErrorContainer` #FAD8E2 | `errorContainer` #7C1947 | 7.66 | 4.5 | OK | texte de carte |
| dark | `onSurface` #DAE5E3 | `surface` #0D1514 | 14.37 | 7 | OK | texte et chiffres critiques |
| dark | `onSurfaceVariant` #B8CBC8 | `surface` #0D1514 | 10.94 | 4.5 | OK | texte secondaire |
| dark | `onSurface` #DAE5E3 | `surfaceContainerLowest` #08100F | 14.93 | 7 | OK | texte et chiffres critiques |
| dark | `onSurfaceVariant` #B8CBC8 | `surfaceContainerLowest` #08100F | 11.38 | 4.5 | OK | texte secondaire |
| dark | `onSurface` #DAE5E3 | `surfaceContainerLow` #151D1C | 13.31 | 7 | OK | texte et chiffres critiques |
| dark | `onSurfaceVariant` #B8CBC8 | `surfaceContainerLow` #151D1C | 10.14 | 4.5 | OK | texte secondaire |
| dark | `onSurface` #DAE5E3 | `surfaceContainer` #192220 | 12.62 | 7 | OK | texte et chiffres critiques |
| dark | `onSurfaceVariant` #B8CBC8 | `surfaceContainer` #192220 | 9.62 | 4.5 | OK | texte secondaire |
| dark | `onSurface` #DAE5E3 | `surfaceContainerHigh` #242C2B | 11.09 | 7 | OK | texte et chiffres critiques |
| dark | `onSurfaceVariant` #B8CBC8 | `surfaceContainerHigh` #242C2B | 8.44 | 4.5 | OK | texte secondaire |
| dark | `onSurface` #DAE5E3 | `surfaceContainerHighest` #2E3735 | 9.51 | 7 | OK | texte et chiffres critiques |
| dark | `onSurfaceVariant` #B8CBC8 | `surfaceContainerHighest` #2E3735 | 7.24 | 4.5 | OK | texte secondaire |
| dark | `onBackground` #DAE5E3 | `background` #0D1514 | 14.37 | 7 | OK | texte sur le fond de l'écran |
| dark | `onSurfaceVariant` #B8CBC8 | `surfaceVariant` #3A4B48 | 5.45 | 4.5 | OK | texte secondaire |
| dark | `onPrimaryFixed` #09201D | `primaryFixed` #B4F0F0 | 13.48 | 4.5 | OK | texte sur couleur fixe |
| dark | `onPrimaryFixedVariant` #16514C | `primaryFixed` #B4F0F0 | 7.20 | 4.5 | OK | texte secondaire sur couleur fixe |
| dark | `onPrimaryFixed` #09201D | `primaryFixedDim` #89D7D6 | 10.32 | 4.5 | OK | texte sur couleur fixe |
| dark | `onPrimaryFixedVariant` #16514C | `primaryFixedDim` #89D7D6 | 5.51 | 4.5 | OK | texte secondaire sur couleur fixe |
| dark | `onSecondaryFixed` #121E1C | `secondaryFixed` #CCEAE5 | 13.41 | 4.5 | OK | texte sur couleur fixe |
| dark | `onSecondaryFixedVariant` #2E4E48 | `secondaryFixed` #CCEAE5 | 7.16 | 4.5 | OK | texte secondaire sur couleur fixe |
| dark | `onSecondaryFixed` #121E1C | `secondaryFixedDim` #ACCFCA | 10.20 | 4.5 | OK | texte sur couleur fixe |
| dark | `onSecondaryFixedVariant` #2E4E48 | `secondaryFixedDim` #ACCFCA | 5.45 | 4.5 | OK | texte secondaire sur couleur fixe |
| dark | `onTertiaryFixed` #340D07 | `tertiaryFixed` #FADBD0 | 13.35 | 4.5 | OK | texte sur couleur fixe |
| dark | `onTertiaryFixedVariant` #7C2412 | `tertiaryFixed` #FADBD0 | 7.61 | 4.5 | OK | texte secondaire sur couleur fixe |
| dark | `onTertiaryFixed` #340D07 | `tertiaryFixedDim` #F8B49D | 9.95 | 4.5 | OK | texte sur couleur fixe |
| dark | `onTertiaryFixedVariant` #7C2412 | `tertiaryFixedDim` #F8B49D | 5.67 | 4.5 | OK | texte secondaire sur couleur fixe |
| dark | `primary` #89D7D6 | `surface` #0D1514 | 11.24 | 4.5 | OK | texte ou icône coloré |
| dark | `primary` #89D7D6 | `surfaceContainerHighest` #2E3735 | 7.44 | 4.5 | OK | texte ou icône coloré |
| dark | `tertiary` #F8B49D | `surface` #0D1514 | 10.58 | 4.5 | OK | texte ou icône coloré |
| dark | `tertiary` #F8B49D | `surfaceContainerHighest` #2E3735 | 7.00 | 4.5 | OK | texte ou icône coloré |
| dark | `error` #F8AEC6 | `surface` #0D1514 | 10.46 | 4.5 | OK | texte ou icône coloré |
| dark | `error` #F8AEC6 | `surfaceContainerHighest` #2E3735 | 6.92 | 4.5 | OK | texte ou icône coloré |
| dark | `outline` #829592 | `surface` #0D1514 | 5.87 | 3 | OK | bordure interactive (WCAG 1.4.11) |
| dark | `outline` #829592 | `surfaceContainerHighest` #2E3735 | 3.89 | 3 | OK | bordure interactive (WCAG 1.4.11) |
| dark | `inverseOnSurface` #2A3231 | `inverseSurface` #DAE5E3 | 10.19 | 4.5 | OK | message éphémère (snackbar) |
| dark | `inversePrimary` #1B6C67 | `inverseSurface` #DAE5E3 | 4.81 | 4.5 | OK | action du message éphémère |
| dark | `money.color` #F4BD48 | `surface` #0D1514 | 10.77 | 4.5 | OK | texte money |
| dark | `money.color` #F4BD48 | `surfaceContainerHighest` #2E3735 | 7.13 | 4.5 | OK | texte money sur carte |
| dark | `money.onColor` #3B2F08 | `money.color` #F4BD48 | 7.66 | 4.5 | OK | libellé sur pastille money |
| dark | `money.onContainer` #FCDEAB | `money.container` #57440A | 7.23 | 7 | OK | texte sur conteneur money |
| dark | `success.color` #92DAAB | `surface` #0D1514 | 11.32 | 4.5 | OK | texte success |
| dark | `success.color` #92DAAB | `surfaceContainerHighest` #2E3735 | 7.49 | 4.5 | OK | texte success sur carte |
| dark | `success.onColor` #123923 | `success.color` #92DAAB | 7.85 | 4.5 | OK | libellé sur pastille success |
| dark | `success.onContainer` #B8F3CB | `success.container` #195333 | 7.19 | 7 | OK | texte sur conteneur success |
| dark | `attention.color` #F8B49D | `surface` #0D1514 | 10.58 | 4.5 | OK | texte attention |
| dark | `attention.color` #F8B49D | `surfaceContainerHighest` #2E3735 | 7.00 | 4.5 | OK | texte attention sur carte |
| dark | `attention.onColor` #57180D | `attention.color` #F8B49D | 7.79 | 4.5 | OK | libellé sur pastille attention |
| dark | `attention.onContainer` #FADBD0 | `attention.container` #7C2412 | 7.61 | 7 | OK | texte sur conteneur attention |
| dark | `onSurface` #DAE5E3 | `tertiaryContainer` #7C2412 | 7.69 | 7 | OK | ligne « maintenant » du ruban et des tâches |
| dark | `onSurfaceVariant` #B8CBC8 | `tertiaryContainer` #7C2412 | 5.86 | 4.5 | OK | détail de la ligne « maintenant » |
| dark | `water.color` #208883 | `surface` #0D1514 | 4.33 | 3 | OK | niveau d'eau du jumeau (objet graphique) |
| dark | `water.deep` #113834 | `water.band` #5ABEBC | 5.81 | 3 | OK | limite de la fourchette sur le jumeau |
| dark | `header.content` #CEFBFC | `header.top` #0B2521 | 14.47 | 4.5 | OK | texte sur l'en-tête d'eau |
| dark | `header.content` #CEFBFC | `header.bottom` #16514C | 8.13 | 4.5 | OK | texte sur l'en-tête d'eau |
| dark | `tank.tarp` #73B2E5 | `surface` #0D1514 | 8.13 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tank.tarp` #73B2E5 | `surfaceContainerHighest` #2E3735 | 5.38 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tankOnWater.tarp` #9ACDF8 | `header.top` #0B2521 | 9.58 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `tankOnWater.tarp` #9ACDF8 | `header.bottom` #16514C | 5.38 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `tank.concrete` #8B938E | `surface` #0D1514 | 5.87 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tank.concrete` #8B938E | `surfaceContainerHighest` #2E3735 | 3.89 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tankOnWater.concrete` #A6ADA9 | `header.top` #0B2521 | 7.05 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `tankOnWater.concrete` #A6ADA9 | `header.bottom` #16514C | 3.96 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `tank.plastic` #89D7D6 | `surface` #0D1514 | 11.24 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tank.plastic` #89D7D6 | `surfaceContainerHighest` #2E3735 | 7.44 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tankOnWater.plastic` #A7E8E9 | `header.top` #0B2521 | 11.81 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `tankOnWater.plastic` #A7E8E9 | `header.bottom` #16514C | 6.63 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `tank.pond` #B2875B | `surface` #0D1514 | 5.74 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tank.pond` #B2875B | `surfaceContainerHighest` #2E3735 | 3.80 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tankOnWater.pond` #CAA37B | `header.top` #0B2521 | 6.95 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `tankOnWater.pond` #CAA37B | `header.bottom` #16514C | 3.90 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `tank.cage` #C2C8C5 | `surface` #0D1514 | 10.90 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tank.cage` #C2C8C5 | `surfaceContainerHighest` #2E3735 | 7.21 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tankOnWater.cage` #DEE4E1 | `header.top` #0B2521 | 12.52 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `tankOnWater.cage` #DEE4E1 | `header.bottom` #16514C | 7.04 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |

Séparation (Eau profonde)

| Mode | A | B | ΔE_ok | Note |
|---|---|---|---:|---|
| light | `primary` #1B6C67 | `success.color` #1E6F44 | 0.058 | à surveiller |
| light | `primary` #1B6C67 | `money.color` #664F0A | 0.131 | — |
| light | `primary` #1B6C67 | `attention.color` #A13419 | 0.219 | — |
| light | `primary` #1B6C67 | `error` #9F295E | 0.234 | — |
| light | `tertiary` #A13419 | `error` #9F295E | 0.099 | — |
| light | `tertiary` #A13419 | `money.color` #664F0A | 0.127 | — |
| light | `error` #9F295E | `money.color` #664F0A | 0.186 | — |
| light | `tertiaryContainer` #FADBD0 | `errorContainer` #FAD8E2 | 0.028 | à surveiller |
| dark | `primary` #89D7D6 | `success.color` #92DAAB | 0.063 | à surveiller |
| dark | `primary` #89D7D6 | `money.color` #F4BD48 | 0.187 | — |
| dark | `primary` #89D7D6 | `attention.color` #F8B49D | 0.159 | — |
| dark | `primary` #89D7D6 | `error` #F8AEC6 | 0.166 | — |
| dark | `tertiary` #F8B49D | `error` #F8AEC6 | 0.063 | à surveiller |
| dark | `tertiary` #F8B49D | `money.color` #F4BD48 | 0.101 | — |
| dark | `error` #F8AEC6 | `money.color` #F4BD48 | 0.163 | — |
| dark | `tertiaryContainer` #7C2412 | `errorContainer` #7C1947 | 0.082 | — |

## Lagune

*Le bleu profond des lagunes de la côte, de Kribi à Ebodjé.*

| Mode | Premier plan | Fond | Ratio | Seuil | Verdict | Usage |
|---|---|---|---:|---:|---|---|
| light | `onPrimary` #FFFFFF | `primary` #195AB6 | 6.61 | 4.5 | OK | libellé sur bouton plein |
| light | `onPrimaryContainer` #051B38 | `primaryContainer` #D6E3FB | 13.31 | 7 | OK | texte de carte |
| light | `onSecondary` #FFFFFF | `secondary` #525F76 | 6.45 | 4.5 | OK | libellé sur bouton plein |
| light | `onSecondaryContainer` #111B2E | `secondaryContainer` #DAE3F4 | 13.34 | 7 | OK | texte de carte |
| light | `onTertiary` #FFFFFF | `tertiary` #A13419 | 6.95 | 4.5 | OK | libellé sur bouton plein |
| light | `onTertiaryContainer` #340D07 | `tertiaryContainer` #FADBD0 | 13.35 | 7 | OK | texte de carte |
| light | `onError` #FFFFFF | `error` #9F295E | 7.11 | 4.5 | OK | libellé sur bouton plein |
| light | `onErrorContainer` #320B1B | `errorContainer` #FAD8E2 | 13.33 | 4.5 | OK | texte de carte |
| light | `onSurface` #141B2C | `surface` #F7F9FF | 16.31 | 7 | OK | texte et chiffres critiques |
| light | `onSurfaceVariant` #3B4661 | `surface` #F7F9FF | 8.93 | 4.5 | OK | texte secondaire |
| light | `onSurface` #141B2C | `surfaceContainerLowest` #FFFFFF | 17.17 | 7 | OK | texte et chiffres critiques |
| light | `onSurfaceVariant` #3B4661 | `surfaceContainerLowest` #FFFFFF | 9.40 | 4.5 | OK | texte secondaire |
| light | `onSurface` #141B2C | `surfaceContainerLow` #EEF4FF | 15.55 | 7 | OK | texte et chiffres critiques |
| light | `onSurfaceVariant` #3B4661 | `surfaceContainerLow` #EEF4FF | 8.51 | 4.5 | OK | texte secondaire |
| light | `onSurface` #141B2C | `surfaceContainer` #E6EEFF | 14.75 | 7 | OK | texte et chiffres critiques |
| light | `onSurfaceVariant` #3B4661 | `surfaceContainer` #E6EEFF | 8.07 | 4.5 | OK | texte secondaire |
| light | `onSurface` #141B2C | `surfaceContainerHigh` #DEE8FF | 13.98 | 7 | OK | texte et chiffres critiques |
| light | `onSurfaceVariant` #3B4661 | `surfaceContainerHigh` #DEE8FF | 7.65 | 4.5 | OK | texte secondaire |
| light | `onSurface` #141B2C | `surfaceContainerHighest` #D8E3FA | 13.32 | 7 | OK | texte et chiffres critiques |
| light | `onSurfaceVariant` #3B4661 | `surfaceContainerHighest` #D8E3FA | 7.29 | 4.5 | OK | texte secondaire |
| light | `onBackground` #141B2C | `background` #F7F9FF | 16.31 | 7 | OK | texte sur le fond de l'écran |
| light | `onSurfaceVariant` #3B4661 | `surfaceVariant` #D6E3FF | 7.29 | 4.5 | OK | texte secondaire |
| light | `onPrimaryFixed` #051B38 | `primaryFixed` #D6E3FB | 13.31 | 4.5 | OK | texte sur couleur fixe |
| light | `onPrimaryFixedVariant` #0D448B | `primaryFixed` #D6E3FB | 7.33 | 4.5 | OK | texte secondaire sur couleur fixe |
| light | `onPrimaryFixed` #051B38 | `primaryFixedDim` #ABC7FA | 10.06 | 4.5 | OK | texte sur couleur fixe |
| light | `onPrimaryFixedVariant` #0D448B | `primaryFixedDim` #ABC7FA | 5.54 | 4.5 | OK | texte secondaire sur couleur fixe |
| light | `onSecondaryFixed` #111B2E | `secondaryFixed` #DAE3F4 | 13.34 | 4.5 | OK | texte sur couleur fixe |
| light | `onSecondaryFixedVariant` #3B475D | `secondaryFixed` #DAE3F4 | 7.25 | 4.5 | OK | texte secondaire sur couleur fixe |
| light | `onSecondaryFixed` #111B2E | `secondaryFixedDim` #BBC7DD | 10.10 | 4.5 | OK | texte sur couleur fixe |
| light | `onSecondaryFixedVariant` #3B475D | `secondaryFixedDim` #BBC7DD | 5.49 | 4.5 | OK | texte secondaire sur couleur fixe |
| light | `onTertiaryFixed` #340D07 | `tertiaryFixed` #FADBD0 | 13.35 | 4.5 | OK | texte sur couleur fixe |
| light | `onTertiaryFixedVariant` #7C2412 | `tertiaryFixed` #FADBD0 | 7.61 | 4.5 | OK | texte secondaire sur couleur fixe |
| light | `onTertiaryFixed` #340D07 | `tertiaryFixedDim` #F8B49D | 9.95 | 4.5 | OK | texte sur couleur fixe |
| light | `onTertiaryFixedVariant` #7C2412 | `tertiaryFixedDim` #F8B49D | 5.67 | 4.5 | OK | texte secondaire sur couleur fixe |
| light | `primary` #195AB6 | `surface` #F7F9FF | 6.27 | 4.5 | OK | texte ou icône coloré |
| light | `primary` #195AB6 | `surfaceContainerHighest` #D8E3FA | 5.12 | 4.5 | OK | texte ou icône coloré |
| light | `tertiary` #A13419 | `surface` #F7F9FF | 6.60 | 4.5 | OK | texte ou icône coloré |
| light | `tertiary` #A13419 | `surfaceContainerHighest` #D8E3FA | 5.39 | 4.5 | OK | texte ou icône coloré |
| light | `error` #9F295E | `surface` #F7F9FF | 6.76 | 4.5 | OK | texte ou icône coloré |
| light | `error` #9F295E | `surfaceContainerHighest` #D8E3FA | 5.52 | 4.5 | OK | texte ou icône coloré |
| light | `outline` #6A7794 | `surface` #F7F9FF | 4.26 | 3 | OK | bordure interactive (WCAG 1.4.11) |
| light | `outline` #6A7794 | `surfaceContainerHighest` #D8E3FA | 3.48 | 3 | OK | bordure interactive (WCAG 1.4.11) |
| light | `inverseOnSurface` #EAF1FF | `inverseSurface` #283042 | 11.64 | 4.5 | OK | message éphémère (snackbar) |
| light | `inversePrimary` #ABC7FA | `inverseSurface` #283042 | 7.72 | 4.5 | OK | action du message éphémère |
| light | `money.color` #664F0A | `surface` #F7F9FF | 7.42 | 4.5 | OK | texte money |
| light | `money.color` #664F0A | `surfaceContainerHighest` #D8E3FA | 6.06 | 4.5 | OK | texte money sur carte |
| light | `money.onColor` #FFFFFF | `money.color` #664F0A | 7.81 | 4.5 | OK | libellé sur pastille money |
| light | `money.onContainer` #221B05 | `money.container` #FCDEAB | 13.18 | 7 | OK | texte sur conteneur money |
| light | `success.color` #1E6F44 | `surface` #F7F9FF | 5.85 | 4.5 | OK | texte success |
| light | `success.color` #1E6F44 | `surfaceContainerHighest` #D8E3FA | 4.77 | 4.5 | OK | texte success sur carte |
| light | `success.onColor` #FFFFFF | `success.color` #1E6F44 | 6.15 | 4.5 | OK | libellé sur pastille success |
| light | `success.onContainer` #0A2113 | `success.container` #B8F3CB | 13.49 | 7 | OK | texte sur conteneur success |
| light | `attention.color` #A13419 | `surface` #F7F9FF | 6.60 | 4.5 | OK | texte attention |
| light | `attention.color` #A13419 | `surfaceContainerHighest` #D8E3FA | 5.39 | 4.5 | OK | texte attention sur carte |
| light | `attention.onColor` #FFFFFF | `attention.color` #A13419 | 6.95 | 4.5 | OK | libellé sur pastille attention |
| light | `attention.onContainer` #340D07 | `attention.container` #FADBD0 | 13.35 | 7 | OK | texte sur conteneur attention |
| light | `onSurface` #141B2C | `tertiaryContainer` #FADBD0 | 13.17 | 7 | OK | ligne « maintenant » du ruban et des tâches |
| light | `onSurfaceVariant` #3B4661 | `tertiaryContainer` #FADBD0 | 7.21 | 4.5 | OK | détail de la ligne « maintenant » |
| light | `water.color` #208883 | `surface` #F7F9FF | 4.06 | 3 | OK | niveau d'eau du jumeau (objet graphique) |
| light | `water.deep` #16514C | `water.band` #89D7D6 | 5.51 | 3 | OK | limite de la fourchette sur le jumeau |
| light | `header.content` #F7F9FE | `header.top` #092E62 | 12.63 | 4.5 | OK | texte sur l'en-tête d'eau |
| light | `header.content` #F7F9FE | `header.bottom` #1F59B7 | 6.29 | 4.5 | OK | texte sur l'en-tête d'eau |
| light | `tank.tarp` #196396 | `surface` #F7F9FF | 6.11 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tank.tarp` #196396 | `surfaceContainerHighest` #D8E3FA | 4.99 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tankOnWater.tarp` #9ACDF8 | `header.top` #092E62 | 7.89 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| light | `tankOnWater.tarp` #9ACDF8 | `header.bottom` #1F59B7 | 3.93 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| light | `tank.concrete` #717975 | `surface` #F7F9FF | 4.25 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tank.concrete` #717975 | `surfaceContainerHighest` #D8E3FA | 3.47 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tankOnWater.concrete` #C2C8C5 | `header.top` #092E62 | 7.83 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| light | `tankOnWater.concrete` #C2C8C5 | `header.bottom` #1F59B7 | 3.90 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| light | `tank.plastic` #0D428F | `surface` #F7F9FF | 9.10 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tank.plastic` #0D428F | `surfaceContainerHighest` #D8E3FA | 7.43 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tankOnWater.plastic` #CADBFB | `header.top` #092E62 | 9.52 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| light | `tankOnWater.plastic` #CADBFB | `header.bottom` #1F59B7 | 4.74 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| light | `tank.pond` #7C5528 | `surface` #F7F9FF | 6.26 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tank.pond` #7C5528 | `surfaceContainerHighest` #D8E3FA | 5.11 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tankOnWater.pond` #E2BF9C | `header.top` #092E62 | 7.71 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| light | `tankOnWater.pond` #E2BF9C | `header.bottom` #1F59B7 | 3.84 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| light | `tank.cage` #4D5550 | `surface` #F7F9FF | 7.31 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tank.cage` #4D5550 | `surfaceContainerHighest` #D8E3FA | 5.96 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tankOnWater.cage` #DEE4E1 | `header.top` #092E62 | 10.32 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| light | `tankOnWater.cage` #DEE4E1 | `header.bottom` #1F59B7 | 5.14 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `onPrimary` #0A2F5F | `primary` #ABC7FA | 7.75 | 4.5 | OK | libellé sur bouton plein |
| dark | `onPrimaryContainer` #D6E3FB | `primaryContainer` #0D448B | 7.33 | 7 | OK | texte de carte |
| dark | `onSecondary` #253145 | `secondary` #BBC7DD | 7.69 | 4.5 | OK | libellé sur bouton plein |
| dark | `onSecondaryContainer` #DAE3F4 | `secondaryContainer` #3B475D | 7.25 | 7 | OK | texte de carte |
| dark | `onTertiary` #57180D | `tertiary` #F8B49D | 7.79 | 4.5 | OK | libellé sur bouton plein |
| dark | `onTertiaryContainer` #FADBD0 | `tertiaryContainer` #7C2412 | 7.61 | 7 | OK | texte de carte |
| dark | `onError` #551330 | `error` #F8AEC6 | 7.79 | 4.5 | OK | libellé sur bouton plein |
| dark | `onErrorContainer` #FAD8E2 | `errorContainer` #7C1947 | 7.66 | 4.5 | OK | texte de carte |
| dark | `onSurface` #D8E3FA | `surface` #0C1323 | 14.38 | 7 | OK | texte et chiffres critiques |
| dark | `onSurfaceVariant` #B8C7E7 | `surface` #0C1323 | 10.91 | 4.5 | OK | texte secondaire |
| dark | `onSurface` #D8E3FA | `surfaceContainerLowest` #070D1D | 15.02 | 7 | OK | texte et chiffres critiques |
| dark | `onSurfaceVariant` #B8C7E7 | `surfaceContainerLowest` #070D1D | 11.40 | 4.5 | OK | texte secondaire |
| dark | `onSurface` #D8E3FA | `surfaceContainerLow` #141B2C | 13.32 | 7 | OK | texte et chiffres critiques |
| dark | `onSurfaceVariant` #B8C7E7 | `surfaceContainerLow` #141B2C | 10.11 | 4.5 | OK | texte secondaire |
| dark | `onSurface` #D8E3FA | `surfaceContainer` #181F30 | 12.75 | 7 | OK | texte et chiffres critiques |
| dark | `onSurfaceVariant` #B8C7E7 | `surfaceContainer` #181F30 | 9.68 | 4.5 | OK | texte secondaire |
| dark | `onSurface` #D8E3FA | `surfaceContainerHigh` #222A3B | 11.14 | 7 | OK | texte et chiffres critiques |
| dark | `onSurfaceVariant` #B8C7E7 | `surfaceContainerHigh` #222A3B | 8.45 | 4.5 | OK | texte secondaire |
| dark | `onSurface` #D8E3FA | `surfaceContainerHighest` #2D3447 | 9.62 | 7 | OK | texte et chiffres critiques |
| dark | `onSurfaceVariant` #B8C7E7 | `surfaceContainerHighest` #2D3447 | 7.30 | 4.5 | OK | texte secondaire |
| dark | `onBackground` #D8E3FA | `background` #0C1323 | 14.38 | 7 | OK | texte sur le fond de l'écran |
| dark | `onSurfaceVariant` #B8C7E7 | `surfaceVariant` #3B4661 | 5.53 | 4.5 | OK | texte secondaire |
| dark | `onPrimaryFixed` #051B38 | `primaryFixed` #D6E3FB | 13.31 | 4.5 | OK | texte sur couleur fixe |
| dark | `onPrimaryFixedVariant` #0D448B | `primaryFixed` #D6E3FB | 7.33 | 4.5 | OK | texte secondaire sur couleur fixe |
| dark | `onPrimaryFixed` #051B38 | `primaryFixedDim` #ABC7FA | 10.06 | 4.5 | OK | texte sur couleur fixe |
| dark | `onPrimaryFixedVariant` #0D448B | `primaryFixedDim` #ABC7FA | 5.54 | 4.5 | OK | texte secondaire sur couleur fixe |
| dark | `onSecondaryFixed` #111B2E | `secondaryFixed` #DAE3F4 | 13.34 | 4.5 | OK | texte sur couleur fixe |
| dark | `onSecondaryFixedVariant` #3B475D | `secondaryFixed` #DAE3F4 | 7.25 | 4.5 | OK | texte secondaire sur couleur fixe |
| dark | `onSecondaryFixed` #111B2E | `secondaryFixedDim` #BBC7DD | 10.10 | 4.5 | OK | texte sur couleur fixe |
| dark | `onSecondaryFixedVariant` #3B475D | `secondaryFixedDim` #BBC7DD | 5.49 | 4.5 | OK | texte secondaire sur couleur fixe |
| dark | `onTertiaryFixed` #340D07 | `tertiaryFixed` #FADBD0 | 13.35 | 4.5 | OK | texte sur couleur fixe |
| dark | `onTertiaryFixedVariant` #7C2412 | `tertiaryFixed` #FADBD0 | 7.61 | 4.5 | OK | texte secondaire sur couleur fixe |
| dark | `onTertiaryFixed` #340D07 | `tertiaryFixedDim` #F8B49D | 9.95 | 4.5 | OK | texte sur couleur fixe |
| dark | `onTertiaryFixedVariant` #7C2412 | `tertiaryFixedDim` #F8B49D | 5.67 | 4.5 | OK | texte secondaire sur couleur fixe |
| dark | `primary` #ABC7FA | `surface` #0C1323 | 10.84 | 4.5 | OK | texte ou icône coloré |
| dark | `primary` #ABC7FA | `surfaceContainerHighest` #2D3447 | 7.25 | 4.5 | OK | texte ou icône coloré |
| dark | `tertiary` #F8B49D | `surface` #0C1323 | 10.60 | 4.5 | OK | texte ou icône coloré |
| dark | `tertiary` #F8B49D | `surfaceContainerHighest` #2D3447 | 7.09 | 4.5 | OK | texte ou icône coloré |
| dark | `error` #F8AEC6 | `surface` #0C1323 | 10.47 | 4.5 | OK | texte ou icône coloré |
| dark | `error` #F8AEC6 | `surfaceContainerHighest` #2D3447 | 7.00 | 4.5 | OK | texte ou icône coloré |
| dark | `outline` #8391AF | `surface` #0C1323 | 5.86 | 3 | OK | bordure interactive (WCAG 1.4.11) |
| dark | `outline` #8391AF | `surfaceContainerHighest` #2D3447 | 3.92 | 3 | OK | bordure interactive (WCAG 1.4.11) |
| dark | `inverseOnSurface` #283042 | `inverseSurface` #D8E3FA | 10.23 | 4.5 | OK | message éphémère (snackbar) |
| dark | `inversePrimary` #195AB6 | `inverseSurface` #D8E3FA | 5.12 | 4.5 | OK | action du message éphémère |
| dark | `money.color` #F4BD48 | `surface` #0C1323 | 10.78 | 4.5 | OK | texte money |
| dark | `money.color` #F4BD48 | `surfaceContainerHighest` #2D3447 | 7.21 | 4.5 | OK | texte money sur carte |
| dark | `money.onColor` #3B2F08 | `money.color` #F4BD48 | 7.66 | 4.5 | OK | libellé sur pastille money |
| dark | `money.onContainer` #FCDEAB | `money.container` #57440A | 7.23 | 7 | OK | texte sur conteneur money |
| dark | `success.color` #92DAAB | `surface` #0C1323 | 11.33 | 4.5 | OK | texte success |
| dark | `success.color` #92DAAB | `surfaceContainerHighest` #2D3447 | 7.58 | 4.5 | OK | texte success sur carte |
| dark | `success.onColor` #123923 | `success.color` #92DAAB | 7.85 | 4.5 | OK | libellé sur pastille success |
| dark | `success.onContainer` #B8F3CB | `success.container` #195333 | 7.19 | 7 | OK | texte sur conteneur success |
| dark | `attention.color` #F8B49D | `surface` #0C1323 | 10.60 | 4.5 | OK | texte attention |
| dark | `attention.color` #F8B49D | `surfaceContainerHighest` #2D3447 | 7.09 | 4.5 | OK | texte attention sur carte |
| dark | `attention.onColor` #57180D | `attention.color` #F8B49D | 7.79 | 4.5 | OK | libellé sur pastille attention |
| dark | `attention.onContainer` #FADBD0 | `attention.container` #7C2412 | 7.61 | 7 | OK | texte sur conteneur attention |
| dark | `onSurface` #D8E3FA | `tertiaryContainer` #7C2412 | 7.69 | 7 | OK | ligne « maintenant » du ruban et des tâches |
| dark | `onSurfaceVariant` #B8C7E7 | `tertiaryContainer` #7C2412 | 5.84 | 4.5 | OK | détail de la ligne « maintenant » |
| dark | `water.color` #208883 | `surface` #0C1323 | 4.33 | 3 | OK | niveau d'eau du jumeau (objet graphique) |
| dark | `water.deep` #113834 | `water.band` #5ABEBC | 5.81 | 3 | OK | limite de la fourchette sur le jumeau |
| dark | `header.content` #EBF1FD | `header.top` #061F41 | 14.48 | 4.5 | OK | texte sur l'en-tête d'eau |
| dark | `header.content` #EBF1FD | `header.bottom` #0D428F | 8.45 | 4.5 | OK | texte sur l'en-tête d'eau |
| dark | `tank.tarp` #73B2E5 | `surface` #0C1323 | 8.14 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tank.tarp` #73B2E5 | `surfaceContainerHighest` #2D3447 | 5.45 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tankOnWater.tarp` #9ACDF8 | `header.top` #061F41 | 9.74 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `tankOnWater.tarp` #9ACDF8 | `header.bottom` #0D428F | 5.68 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `tank.concrete` #8B938E | `surface` #0C1323 | 5.88 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tank.concrete` #8B938E | `surfaceContainerHighest` #2D3447 | 3.93 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tankOnWater.concrete` #A6ADA9 | `header.top` #061F41 | 7.17 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `tankOnWater.concrete` #A6ADA9 | `header.bottom` #0D428F | 4.18 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `tank.plastic` #ACC7FA | `surface` #0C1323 | 10.86 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tank.plastic` #ACC7FA | `surfaceContainerHighest` #2D3447 | 7.26 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tankOnWater.plastic` #CADBFB | `header.top` #061F41 | 11.75 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `tankOnWater.plastic` #CADBFB | `header.bottom` #0D428F | 6.86 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `tank.pond` #B2875B | `surface` #0C1323 | 5.75 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tank.pond` #B2875B | `surfaceContainerHighest` #2D3447 | 3.84 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tankOnWater.pond` #CAA37B | `header.top` #061F41 | 7.06 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `tankOnWater.pond` #CAA37B | `header.bottom` #0D428F | 4.12 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `tank.cage` #C2C8C5 | `surface` #0C1323 | 10.91 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tank.cage` #C2C8C5 | `surfaceContainerHighest` #2D3447 | 7.30 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tankOnWater.cage` #DEE4E1 | `header.top` #061F41 | 12.73 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `tankOnWater.cage` #DEE4E1 | `header.bottom` #0D428F | 7.43 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |

Séparation (Lagune)

| Mode | A | B | ΔE_ok | Note |
|---|---|---|---:|---|
| light | `primary` #195AB6 | `success.color` #1E6F44 | 0.209 | — |
| light | `primary` #195AB6 | `money.color` #664F0A | 0.248 | — |
| light | `primary` #195AB6 | `attention.color` #A13419 | 0.287 | — |
| light | `primary` #195AB6 | `error` #9F295E | 0.244 | — |
| light | `tertiary` #A13419 | `error` #9F295E | 0.099 | — |
| light | `tertiary` #A13419 | `money.color` #664F0A | 0.127 | — |
| light | `error` #9F295E | `money.color` #664F0A | 0.186 | — |
| light | `tertiaryContainer` #FADBD0 | `errorContainer` #FAD8E2 | 0.028 | à surveiller |
| dark | `primary` #ABC7FA | `success.color` #92DAAB | 0.142 | — |
| dark | `primary` #ABC7FA | `money.color` #F4BD48 | 0.222 | — |
| dark | `primary` #ABC7FA | `attention.color` #F8B49D | 0.153 | — |
| dark | `primary` #ABC7FA | `error` #F8AEC6 | 0.126 | — |
| dark | `tertiary` #F8B49D | `error` #F8AEC6 | 0.063 | à surveiller |
| dark | `tertiary` #F8B49D | `money.color` #F4BD48 | 0.101 | — |
| dark | `error` #F8AEC6 | `money.color` #F4BD48 | 0.163 | — |
| dark | `tertiaryContainer` #7C2412 | `errorContainer` #7C1947 | 0.082 | — |

## Basalte

*La roche volcanique du mont Cameroun, violette au couchant.*

| Mode | Premier plan | Fond | Ratio | Seuil | Verdict | Usage |
|---|---|---|---:|---:|---|---|
| light | `onPrimary` #FFFFFF | `primary` #7342A0 | 6.96 | 4.5 | OK | libellé sur bouton plein |
| light | `onPrimaryContainer` #25093F | `primaryContainer` #ECDAFB | 13.44 | 7 | OK | texte de carte |
| light | `onSecondary` #FFFFFF | `secondary` #645971 | 6.54 | 4.5 | OK | libellé sur bouton plein |
| light | `onSecondaryContainer` #20172B | `secondaryContainer` #E8DDF3 | 13.18 | 7 | OK | texte de carte |
| light | `onTertiary` #FFFFFF | `tertiary` #A13419 | 6.95 | 4.5 | OK | libellé sur bouton plein |
| light | `onTertiaryContainer` #340D07 | `tertiaryContainer` #FADBD0 | 13.35 | 7 | OK | texte de carte |
| light | `onError` #FFFFFF | `error` #9F295E | 7.11 | 4.5 | OK | libellé sur bouton plein |
| light | `onErrorContainer` #320B1B | `errorContainer` #FAD8E2 | 13.33 | 4.5 | OK | texte de carte |
| light | `onSurface` #1F1828 | `surface` #FBF8FF | 16.38 | 7 | OK | texte et chiffres critiques |
| light | `onSurfaceVariant` #4C415B | `surface` #FBF8FF | 9.02 | 4.5 | OK | texte secondaire |
| light | `onSurface` #1F1828 | `surfaceContainerLowest` #FFFFFF | 17.22 | 7 | OK | texte et chiffres critiques |
| light | `onSurfaceVariant` #4C415B | `surfaceContainerLowest` #FFFFFF | 9.48 | 4.5 | OK | texte secondaire |
| light | `onSurface` #1F1828 | `surfaceContainerLow` #F7F0FF | 15.47 | 7 | OK | texte et chiffres critiques |
| light | `onSurfaceVariant` #4C415B | `surfaceContainerLow` #F7F0FF | 8.52 | 4.5 | OK | texte secondaire |
| light | `onSurface` #1F1828 | `surfaceContainer` #F2E9FF | 14.66 | 7 | OK | texte et chiffres critiques |
| light | `onSurfaceVariant` #4C415B | `surfaceContainer` #F2E9FF | 8.07 | 4.5 | OK | texte secondaire |
| light | `onSurface` #1F1828 | `surfaceContainerHigh` #EDE3FA | 13.91 | 7 | OK | texte et chiffres critiques |
| light | `onSurfaceVariant` #4C415B | `surfaceContainerHigh` #EDE3FA | 7.66 | 4.5 | OK | texte secondaire |
| light | `onSurface` #1F1828 | `surfaceContainerHighest` #E7DEF4 | 13.24 | 7 | OK | texte et chiffres critiques |
| light | `onSurfaceVariant` #4C415B | `surfaceContainerHighest` #E7DEF4 | 7.29 | 4.5 | OK | texte secondaire |
| light | `onBackground` #1F1828 | `background` #FBF8FF | 16.38 | 7 | OK | texte sur le fond de l'écran |
| light | `onSurfaceVariant` #4C415B | `surfaceVariant` #E9DCFB | 7.27 | 4.5 | OK | texte secondaire |
| light | `onPrimaryFixed` #25093F | `primaryFixed` #ECDAFB | 13.44 | 4.5 | OK | texte sur couleur fixe |
| light | `onPrimaryFixedVariant` #5A2886 | `primaryFixed` #ECDAFB | 7.68 | 4.5 | OK | texte secondaire sur couleur fixe |
| light | `onPrimaryFixed` #25093F | `primaryFixedDim` #DAB4FA | 10.00 | 4.5 | OK | texte sur couleur fixe |
| light | `onPrimaryFixedVariant` #5A2886 | `primaryFixedDim` #DAB4FA | 5.71 | 4.5 | OK | texte secondaire sur couleur fixe |
| light | `onSecondaryFixed` #20172B | `secondaryFixed` #E8DDF3 | 13.18 | 4.5 | OK | texte sur couleur fixe |
| light | `onSecondaryFixedVariant` #4C4158 | `secondaryFixed` #E8DDF3 | 7.29 | 4.5 | OK | texte secondaire sur couleur fixe |
| light | `onSecondaryFixed` #20172B | `secondaryFixedDim` #CCC1D8 | 10.00 | 4.5 | OK | texte sur couleur fixe |
| light | `onSecondaryFixedVariant` #4C4158 | `secondaryFixedDim` #CCC1D8 | 5.53 | 4.5 | OK | texte secondaire sur couleur fixe |
| light | `onTertiaryFixed` #340D07 | `tertiaryFixed` #FADBD0 | 13.35 | 4.5 | OK | texte sur couleur fixe |
| light | `onTertiaryFixedVariant` #7C2412 | `tertiaryFixed` #FADBD0 | 7.61 | 4.5 | OK | texte secondaire sur couleur fixe |
| light | `onTertiaryFixed` #340D07 | `tertiaryFixedDim` #F8B49D | 9.95 | 4.5 | OK | texte sur couleur fixe |
| light | `onTertiaryFixedVariant` #7C2412 | `tertiaryFixedDim` #F8B49D | 5.67 | 4.5 | OK | texte secondaire sur couleur fixe |
| light | `primary` #7342A0 | `surface` #FBF8FF | 6.62 | 4.5 | OK | texte ou icône coloré |
| light | `primary` #7342A0 | `surfaceContainerHighest` #E7DEF4 | 5.36 | 4.5 | OK | texte ou icône coloré |
| light | `tertiary` #A13419 | `surface` #FBF8FF | 6.61 | 4.5 | OK | texte ou icône coloré |
| light | `tertiary` #A13419 | `surfaceContainerHighest` #E7DEF4 | 5.35 | 4.5 | OK | texte ou icône coloré |
| light | `error` #9F295E | `surface` #FBF8FF | 6.76 | 4.5 | OK | texte ou icône coloré |
| light | `error` #9F295E | `surfaceContainerHighest` #E7DEF4 | 5.47 | 4.5 | OK | texte ou icône coloré |
| light | `outline` #7D718D | `surface` #FBF8FF | 4.32 | 3 | OK | bordure interactive (WCAG 1.4.11) |
| light | `outline` #7D718D | `surfaceContainerHighest` #E7DEF4 | 3.50 | 3 | OK | bordure interactive (WCAG 1.4.11) |
| light | `inverseOnSurface` #F4EDFF | `inverseSurface` #342C3E | 11.68 | 4.5 | OK | message éphémère (snackbar) |
| light | `inversePrimary` #DAB4FA | `inverseSurface` #342C3E | 7.55 | 4.5 | OK | action du message éphémère |
| light | `money.color` #664F0A | `surface` #FBF8FF | 7.43 | 4.5 | OK | texte money |
| light | `money.color` #664F0A | `surfaceContainerHighest` #E7DEF4 | 6.01 | 4.5 | OK | texte money sur carte |
| light | `money.onColor` #FFFFFF | `money.color` #664F0A | 7.81 | 4.5 | OK | libellé sur pastille money |
| light | `money.onContainer` #221B05 | `money.container` #FCDEAB | 13.18 | 7 | OK | texte sur conteneur money |
| light | `success.color` #1E6F44 | `surface` #FBF8FF | 5.85 | 4.5 | OK | texte success |
| light | `success.color` #1E6F44 | `surfaceContainerHighest` #E7DEF4 | 4.73 | 4.5 | OK | texte success sur carte |
| light | `success.onColor` #FFFFFF | `success.color` #1E6F44 | 6.15 | 4.5 | OK | libellé sur pastille success |
| light | `success.onContainer` #0A2113 | `success.container` #B8F3CB | 13.49 | 7 | OK | texte sur conteneur success |
| light | `attention.color` #A13419 | `surface` #FBF8FF | 6.61 | 4.5 | OK | texte attention |
| light | `attention.color` #A13419 | `surfaceContainerHighest` #E7DEF4 | 5.35 | 4.5 | OK | texte attention sur carte |
| light | `attention.onColor` #FFFFFF | `attention.color` #A13419 | 6.95 | 4.5 | OK | libellé sur pastille attention |
| light | `attention.onContainer` #340D07 | `attention.container` #FADBD0 | 13.35 | 7 | OK | texte sur conteneur attention |
| light | `onSurface` #1F1828 | `tertiaryContainer` #FADBD0 | 13.21 | 7 | OK | ligne « maintenant » du ruban et des tâches |
| light | `onSurfaceVariant` #4C415B | `tertiaryContainer` #FADBD0 | 7.27 | 4.5 | OK | détail de la ligne « maintenant » |
| light | `water.color` #208883 | `surface` #FBF8FF | 4.07 | 3 | OK | niveau d'eau du jumeau (objet graphique) |
| light | `water.deep` #16514C | `water.band` #89D7D6 | 5.51 | 3 | OK | limite de la fourchette sur le jumeau |
| light | `header.content` #FAF8FE | `header.top` #39156F | 13.19 | 4.5 | OK | texte sur l'en-tête d'eau |
| light | `header.content` #FAF8FE | `header.bottom` #6847A8 | 6.52 | 4.5 | OK | texte sur l'en-tête d'eau |
| light | `tank.tarp` #196396 | `surface` #FBF8FF | 6.11 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tank.tarp` #196396 | `surfaceContainerHighest` #E7DEF4 | 4.94 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tankOnWater.tarp` #9ACDF8 | `header.top` #39156F | 8.25 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| light | `tankOnWater.tarp` #9ACDF8 | `header.bottom` #6847A8 | 4.08 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| light | `tank.concrete` #717975 | `surface` #FBF8FF | 4.25 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tank.concrete` #717975 | `surfaceContainerHighest` #E7DEF4 | 3.44 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tankOnWater.concrete` #C2C8C5 | `header.top` #39156F | 8.18 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| light | `tankOnWater.concrete` #C2C8C5 | `header.bottom` #6847A8 | 4.05 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| light | `tank.plastic` #502D8D | `surface` #FBF8FF | 9.51 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tank.plastic` #502D8D | `surfaceContainerHighest` #E7DEF4 | 7.69 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tankOnWater.plastic` #DFD3F9 | `header.top` #39156F | 9.81 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| light | `tankOnWater.plastic` #DFD3F9 | `header.bottom` #6847A8 | 4.85 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| light | `tank.pond` #7C5528 | `surface` #FBF8FF | 6.27 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tank.pond` #7C5528 | `surfaceContainerHighest` #E7DEF4 | 5.07 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tankOnWater.pond` #E2BF9C | `header.top` #39156F | 8.05 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| light | `tankOnWater.pond` #E2BF9C | `header.bottom` #6847A8 | 3.98 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| light | `tank.cage` #4D5550 | `surface` #FBF8FF | 7.31 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tank.cage` #4D5550 | `surfaceContainerHighest` #E7DEF4 | 5.91 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tankOnWater.cage` #DEE4E1 | `header.top` #39156F | 10.78 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| light | `tankOnWater.cage` #DEE4E1 | `header.bottom` #6847A8 | 5.33 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `onPrimary` #411068 | `primary` #DAB4FA | 7.93 | 4.5 | OK | libellé sur bouton plein |
| dark | `onPrimaryContainer` #ECDAFB | `primaryContainer` #5A2886 | 7.68 | 7 | OK | texte de carte |
| dark | `onSecondary` #352B41 | `secondary` #CCC1D8 | 7.75 | 4.5 | OK | libellé sur bouton plein |
| dark | `onSecondaryContainer` #E8DDF3 | `secondaryContainer` #4C4158 | 7.29 | 7 | OK | texte de carte |
| dark | `onTertiary` #57180D | `tertiary` #F8B49D | 7.79 | 4.5 | OK | libellé sur bouton plein |
| dark | `onTertiaryContainer` #FADBD0 | `tertiaryContainer` #7C2412 | 7.61 | 7 | OK | texte de carte |
| dark | `onError` #551330 | `error` #F8AEC6 | 7.79 | 4.5 | OK | libellé sur bouton plein |
| dark | `onErrorContainer` #FAD8E2 | `errorContainer` #7C1947 | 7.66 | 4.5 | OK | texte de carte |
| dark | `onSurface` #E7DEF4 | `surface` #17101F | 14.29 | 7 | OK | texte et chiffres critiques |
| dark | `onSurfaceVariant` #CDC0DF | `surface` #17101F | 10.79 | 4.5 | OK | texte secondaire |
| dark | `onSurface` #E7DEF4 | `surfaceContainerLowest` #110A19 | 14.94 | 7 | OK | texte et chiffres critiques |
| dark | `onSurfaceVariant` #CDC0DF | `surfaceContainerLowest` #110A19 | 11.28 | 4.5 | OK | texte secondaire |
| dark | `onSurface` #E7DEF4 | `surfaceContainerLow` #1F1828 | 13.24 | 7 | OK | texte et chiffres critiques |
| dark | `onSurfaceVariant` #CDC0DF | `surfaceContainerLow` #1F1828 | 10.00 | 4.5 | OK | texte secondaire |
| dark | `onSurface` #E7DEF4 | `surfaceContainer` #231C2C | 12.68 | 7 | OK | texte et chiffres critiques |
| dark | `onSurfaceVariant` #CDC0DF | `surfaceContainer` #231C2C | 9.58 | 4.5 | OK | texte secondaire |
| dark | `onSurface` #E7DEF4 | `surfaceContainerHigh` #2D2637 | 11.19 | 7 | OK | texte et chiffres critiques |
| dark | `onSurfaceVariant` #CDC0DF | `surfaceContainerHigh` #2D2637 | 8.45 | 4.5 | OK | texte secondaire |
| dark | `onSurface` #E7DEF4 | `surfaceContainerHighest` #383142 | 9.58 | 7 | OK | texte et chiffres critiques |
| dark | `onSurfaceVariant` #CDC0DF | `surfaceContainerHighest` #383142 | 7.24 | 4.5 | OK | texte secondaire |
| dark | `onBackground` #E7DEF4 | `background` #17101F | 14.29 | 7 | OK | texte sur le fond de l'écran |
| dark | `onSurfaceVariant` #CDC0DF | `surfaceVariant` #4C415B | 5.51 | 4.5 | OK | texte secondaire |
| dark | `onPrimaryFixed` #25093F | `primaryFixed` #ECDAFB | 13.44 | 4.5 | OK | texte sur couleur fixe |
| dark | `onPrimaryFixedVariant` #5A2886 | `primaryFixed` #ECDAFB | 7.68 | 4.5 | OK | texte secondaire sur couleur fixe |
| dark | `onPrimaryFixed` #25093F | `primaryFixedDim` #DAB4FA | 10.00 | 4.5 | OK | texte sur couleur fixe |
| dark | `onPrimaryFixedVariant` #5A2886 | `primaryFixedDim` #DAB4FA | 5.71 | 4.5 | OK | texte secondaire sur couleur fixe |
| dark | `onSecondaryFixed` #20172B | `secondaryFixed` #E8DDF3 | 13.18 | 4.5 | OK | texte sur couleur fixe |
| dark | `onSecondaryFixedVariant` #4C4158 | `secondaryFixed` #E8DDF3 | 7.29 | 4.5 | OK | texte secondaire sur couleur fixe |
| dark | `onSecondaryFixed` #20172B | `secondaryFixedDim` #CCC1D8 | 10.00 | 4.5 | OK | texte sur couleur fixe |
| dark | `onSecondaryFixedVariant` #4C4158 | `secondaryFixedDim` #CCC1D8 | 5.53 | 4.5 | OK | texte secondaire sur couleur fixe |
| dark | `onTertiaryFixed` #340D07 | `tertiaryFixed` #FADBD0 | 13.35 | 4.5 | OK | texte sur couleur fixe |
| dark | `onTertiaryFixedVariant` #7C2412 | `tertiaryFixed` #FADBD0 | 7.61 | 4.5 | OK | texte secondaire sur couleur fixe |
| dark | `onTertiaryFixed` #340D07 | `tertiaryFixedDim` #F8B49D | 9.95 | 4.5 | OK | texte sur couleur fixe |
| dark | `onTertiaryFixedVariant` #7C2412 | `tertiaryFixedDim` #F8B49D | 5.67 | 4.5 | OK | texte secondaire sur couleur fixe |
| dark | `primary` #DAB4FA | `surface` #17101F | 10.52 | 4.5 | OK | texte ou icône coloré |
| dark | `primary` #DAB4FA | `surfaceContainerHighest` #383142 | 7.05 | 4.5 | OK | texte ou icône coloré |
| dark | `tertiary` #F8B49D | `surface` #17101F | 10.62 | 4.5 | OK | texte ou icône coloré |
| dark | `tertiary` #F8B49D | `surfaceContainerHighest` #383142 | 7.12 | 4.5 | OK | texte ou icône coloré |
| dark | `error` #F8AEC6 | `surface` #17101F | 10.49 | 4.5 | OK | texte ou icône coloré |
| dark | `error` #F8AEC6 | `surfaceContainerHighest` #383142 | 7.03 | 4.5 | OK | texte ou icône coloré |
| dark | `outline` #978AA7 | `surface` #17101F | 5.76 | 3 | OK | bordure interactive (WCAG 1.4.11) |
| dark | `outline` #978AA7 | `surfaceContainerHighest` #383142 | 3.86 | 3 | OK | bordure interactive (WCAG 1.4.11) |
| dark | `inverseOnSurface` #342C3E | `inverseSurface` #E7DEF4 | 10.25 | 4.5 | OK | message éphémère (snackbar) |
| dark | `inversePrimary` #7342A0 | `inverseSurface` #E7DEF4 | 5.36 | 4.5 | OK | action du message éphémère |
| dark | `money.color` #F4BD48 | `surface` #17101F | 10.81 | 4.5 | OK | texte money |
| dark | `money.color` #F4BD48 | `surfaceContainerHighest` #383142 | 7.25 | 4.5 | OK | texte money sur carte |
| dark | `money.onColor` #3B2F08 | `money.color` #F4BD48 | 7.66 | 4.5 | OK | libellé sur pastille money |
| dark | `money.onContainer` #FCDEAB | `money.container` #57440A | 7.23 | 7 | OK | texte sur conteneur money |
| dark | `success.color` #92DAAB | `surface` #17101F | 11.36 | 4.5 | OK | texte success |
| dark | `success.color` #92DAAB | `surfaceContainerHighest` #383142 | 7.61 | 4.5 | OK | texte success sur carte |
| dark | `success.onColor` #123923 | `success.color` #92DAAB | 7.85 | 4.5 | OK | libellé sur pastille success |
| dark | `success.onContainer` #B8F3CB | `success.container` #195333 | 7.19 | 7 | OK | texte sur conteneur success |
| dark | `attention.color` #F8B49D | `surface` #17101F | 10.62 | 4.5 | OK | texte attention |
| dark | `attention.color` #F8B49D | `surfaceContainerHighest` #383142 | 7.12 | 4.5 | OK | texte attention sur carte |
| dark | `attention.onColor` #57180D | `attention.color` #F8B49D | 7.79 | 4.5 | OK | libellé sur pastille attention |
| dark | `attention.onContainer` #FADBD0 | `attention.container` #7C2412 | 7.61 | 7 | OK | texte sur conteneur attention |
| dark | `onSurface` #E7DEF4 | `tertiaryContainer` #7C2412 | 7.63 | 7 | OK | ligne « maintenant » du ruban et des tâches |
| dark | `onSurfaceVariant` #CDC0DF | `tertiaryContainer` #7C2412 | 5.76 | 4.5 | OK | détail de la ligne « maintenant » |
| dark | `water.color` #208883 | `surface` #17101F | 4.34 | 3 | OK | niveau d'eau du jumeau (objet graphique) |
| dark | `water.deep` #113834 | `water.band` #5ABEBC | 5.81 | 3 | OK | limite de la fourchette sur le jumeau |
| dark | `header.content` #F3EEFC | `header.top` #250E4B | 14.84 | 4.5 | OK | texte sur l'en-tête d'eau |
| dark | `header.content` #F3EEFC | `header.bottom` #502D8D | 8.78 | 4.5 | OK | texte sur l'en-tête d'eau |
| dark | `tank.tarp` #73B2E5 | `surface` #17101F | 8.16 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tank.tarp` #73B2E5 | `surfaceContainerHighest` #383142 | 5.47 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tankOnWater.tarp` #9ACDF8 | `header.top` #250E4B | 10.03 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `tankOnWater.tarp` #9ACDF8 | `header.bottom` #502D8D | 5.93 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `tank.concrete` #8B938E | `surface` #17101F | 5.89 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tank.concrete` #8B938E | `surfaceContainerHighest` #383142 | 3.95 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tankOnWater.concrete` #A6ADA9 | `header.top` #250E4B | 7.38 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `tankOnWater.concrete` #A6ADA9 | `header.bottom` #502D8D | 4.37 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `tank.plastic` #CFBAF8 | `surface` #17101F | 10.64 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tank.plastic` #CFBAF8 | `surfaceContainerHighest` #383142 | 7.14 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tankOnWater.plastic` #DFD3F9 | `header.top` #250E4B | 11.92 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `tankOnWater.plastic` #DFD3F9 | `header.bottom` #502D8D | 7.06 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `tank.pond` #B2875B | `surface` #17101F | 5.76 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tank.pond` #B2875B | `surfaceContainerHighest` #383142 | 3.86 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tankOnWater.pond` #CAA37B | `header.top` #250E4B | 7.27 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `tankOnWater.pond` #CAA37B | `header.bottom` #502D8D | 4.30 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `tank.cage` #C2C8C5 | `surface` #17101F | 10.94 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tank.cage` #C2C8C5 | `surfaceContainerHighest` #383142 | 7.33 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tankOnWater.cage` #DEE4E1 | `header.top` #250E4B | 13.10 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `tankOnWater.cage` #DEE4E1 | `header.bottom` #502D8D | 7.75 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |

Séparation (Basalte)

| Mode | A | B | ΔE_ok | Note |
|---|---|---|---:|---|
| light | `primary` #7342A0 | `success.color` #1E6F44 | 0.245 | — |
| light | `primary` #7342A0 | `money.color` #664F0A | 0.227 | — |
| light | `primary` #7342A0 | `attention.color` #A13419 | 0.210 | — |
| light | `primary` #7342A0 | `error` #9F295E | 0.136 | — |
| light | `tertiary` #A13419 | `error` #9F295E | 0.099 | — |
| light | `tertiary` #A13419 | `money.color` #664F0A | 0.127 | — |
| light | `error` #9F295E | `money.color` #664F0A | 0.186 | — |
| light | `tertiaryContainer` #FADBD0 | `errorContainer` #FAD8E2 | 0.028 | à surveiller |
| dark | `primary` #DAB4FA | `success.color` #92DAAB | 0.197 | — |
| dark | `primary` #DAB4FA | `money.color` #F4BD48 | 0.229 | — |
| dark | `primary` #DAB4FA | `attention.color` #F8B49D | 0.136 | — |
| dark | `primary` #DAB4FA | `error` #F8AEC6 | 0.082 | — |
| dark | `tertiary` #F8B49D | `error` #F8AEC6 | 0.063 | à surveiller |
| dark | `tertiary` #F8B49D | `money.color` #F4BD48 | 0.101 | — |
| dark | `error` #F8AEC6 | `money.color` #F4BD48 | 0.163 | — |
| dark | `tertiaryContainer` #7C2412 | `errorContainer` #7C1947 | 0.082 | — |

## Argile

*La terre grise des potières : presque sans couleur, pour qui veut la sobriété.*

| Mode | Premier plan | Fond | Ratio | Seuil | Verdict | Usage |
|---|---|---|---:|---:|---|---|
| light | `onPrimary` #FFFFFF | `primary` #635D57 | 6.49 | 4.5 | OK | libellé sur bouton plein |
| light | `onPrimaryContainer` #1F1B16 | `primaryContainer` #E5E2DD | 13.25 | 7 | OK | texte de carte |
| light | `onSecondary` #FFFFFF | `secondary` #5F5E5C | 6.48 | 4.5 | OK | libellé sur bouton plein |
| light | `onSecondaryContainer` #1C1B19 | `secondaryContainer` #E3E2E0 | 13.29 | 7 | OK | texte de carte |
| light | `onTertiary` #FFFFFF | `tertiary` #A13419 | 6.95 | 4.5 | OK | libellé sur bouton plein |
| light | `onTertiaryContainer` #340D07 | `tertiaryContainer` #FADBD0 | 13.35 | 7 | OK | texte de carte |
| light | `onError` #FFFFFF | `error` #9F295E | 7.11 | 4.5 | OK | libellé sur bouton plein |
| light | `onErrorContainer` #320B1B | `errorContainer` #FAD8E2 | 13.33 | 4.5 | OK | texte de carte |
| light | `onSurface` #1E1B18 | `surface` #FBF9F7 | 16.32 | 7 | OK | texte et chiffres critiques |
| light | `onSurfaceVariant` #4B4640 | `surface` #FBF9F7 | 8.89 | 4.5 | OK | texte secondaire |
| light | `onSurface` #1E1B18 | `surfaceContainerLowest` #FFFFFF | 17.14 | 7 | OK | texte et chiffres critiques |
| light | `onSurfaceVariant` #4B4640 | `surfaceContainerLowest` #FFFFFF | 9.34 | 4.5 | OK | texte secondaire |
| light | `onSurface` #1E1B18 | `surfaceContainerLow` #F6F3EF | 15.50 | 7 | OK | texte et chiffres critiques |
| light | `onSurfaceVariant` #4B4640 | `surfaceContainerLow` #F6F3EF | 8.44 | 4.5 | OK | texte secondaire |
| light | `onSurface` #1E1B18 | `surfaceContainer` #F1EDE9 | 14.72 | 7 | OK | texte et chiffres critiques |
| light | `onSurfaceVariant` #4B4640 | `surfaceContainer` #F1EDE9 | 8.02 | 4.5 | OK | texte secondaire |
| light | `onSurface` #1E1B18 | `surfaceContainerHigh` #ECE7E3 | 13.96 | 7 | OK | texte et chiffres critiques |
| light | `onSurfaceVariant` #4B4640 | `surfaceContainerHigh` #ECE7E3 | 7.61 | 4.5 | OK | texte secondaire |
| light | `onSurface` #1E1B18 | `surfaceContainerHighest` #E6E2DD | 13.29 | 7 | OK | texte et chiffres critiques |
| light | `onSurfaceVariant` #4B4640 | `surfaceContainerHighest` #E6E2DD | 7.24 | 4.5 | OK | texte secondaire |
| light | `onBackground` #1E1B18 | `background` #FBF9F7 | 16.32 | 7 | OK | texte sur le fond de l'écran |
| light | `onSurfaceVariant` #4B4640 | `surfaceVariant` #E8E1DA | 7.21 | 4.5 | OK | texte secondaire |
| light | `onPrimaryFixed` #1F1B16 | `primaryFixed` #E5E2DD | 13.25 | 4.5 | OK | texte sur couleur fixe |
| light | `onPrimaryFixedVariant` #4B4640 | `primaryFixed` #E5E2DD | 7.23 | 4.5 | OK | texte secondaire sur couleur fixe |
| light | `onPrimaryFixed` #1F1B16 | `primaryFixedDim` #CAC6C0 | 10.07 | 4.5 | OK | texte sur couleur fixe |
| light | `onPrimaryFixedVariant` #4B4640 | `primaryFixedDim` #CAC6C0 | 5.49 | 4.5 | OK | texte secondaire sur couleur fixe |
| light | `onSecondaryFixed` #1C1B19 | `secondaryFixed` #E3E2E0 | 13.29 | 4.5 | OK | texte sur couleur fixe |
| light | `onSecondaryFixedVariant` #484744 | `secondaryFixed` #E3E2E0 | 7.18 | 4.5 | OK | texte secondaire sur couleur fixe |
| light | `onSecondaryFixed` #1C1B19 | `secondaryFixedDim` #C7C6C4 | 10.08 | 4.5 | OK | texte sur couleur fixe |
| light | `onSecondaryFixedVariant` #484744 | `secondaryFixedDim` #C7C6C4 | 5.44 | 4.5 | OK | texte secondaire sur couleur fixe |
| light | `onTertiaryFixed` #340D07 | `tertiaryFixed` #FADBD0 | 13.35 | 4.5 | OK | texte sur couleur fixe |
| light | `onTertiaryFixedVariant` #7C2412 | `tertiaryFixed` #FADBD0 | 7.61 | 4.5 | OK | texte secondaire sur couleur fixe |
| light | `onTertiaryFixed` #340D07 | `tertiaryFixedDim` #F8B49D | 9.95 | 4.5 | OK | texte sur couleur fixe |
| light | `onTertiaryFixedVariant` #7C2412 | `tertiaryFixedDim` #F8B49D | 5.67 | 4.5 | OK | texte secondaire sur couleur fixe |
| light | `primary` #635D57 | `surface` #FBF9F7 | 6.18 | 4.5 | OK | texte ou icône coloré |
| light | `primary` #635D57 | `surfaceContainerHighest` #E6E2DD | 5.04 | 4.5 | OK | texte ou icône coloré |
| light | `tertiary` #A13419 | `surface` #FBF9F7 | 6.62 | 4.5 | OK | texte ou icône coloré |
| light | `tertiary` #A13419 | `surfaceContainerHighest` #E6E2DD | 5.39 | 4.5 | OK | texte ou icône coloré |
| light | `error` #9F295E | `surface` #FBF9F7 | 6.77 | 4.5 | OK | texte ou icône coloré |
| light | `error` #9F295E | `surfaceContainerHighest` #E6E2DD | 5.52 | 4.5 | OK | texte ou icône coloré |
| light | `outline` #7C7670 | `surface` #FBF9F7 | 4.27 | 3 | OK | bordure interactive (WCAG 1.4.11) |
| light | `outline` #7C7670 | `surfaceContainerHighest` #E6E2DD | 3.48 | 3 | OK | bordure interactive (WCAG 1.4.11) |
| light | `inverseOnSurface` #F4F0EC | `inverseSurface` #33302C | 11.58 | 4.5 | OK | message éphémère (snackbar) |
| light | `inversePrimary` #CAC6C0 | `inverseSurface` #33302C | 7.72 | 4.5 | OK | action du message éphémère |
| light | `money.color` #664F0A | `surface` #FBF9F7 | 7.44 | 4.5 | OK | texte money |
| light | `money.color` #664F0A | `surfaceContainerHighest` #E6E2DD | 6.06 | 4.5 | OK | texte money sur carte |
| light | `money.onColor` #FFFFFF | `money.color` #664F0A | 7.81 | 4.5 | OK | libellé sur pastille money |
| light | `money.onContainer` #221B05 | `money.container` #FCDEAB | 13.18 | 7 | OK | texte sur conteneur money |
| light | `success.color` #1E6F44 | `surface` #FBF9F7 | 5.86 | 4.5 | OK | texte success |
| light | `success.color` #1E6F44 | `surfaceContainerHighest` #E6E2DD | 4.77 | 4.5 | OK | texte success sur carte |
| light | `success.onColor` #FFFFFF | `success.color` #1E6F44 | 6.15 | 4.5 | OK | libellé sur pastille success |
| light | `success.onContainer` #0A2113 | `success.container` #B8F3CB | 13.49 | 7 | OK | texte sur conteneur success |
| light | `attention.color` #A13419 | `surface` #FBF9F7 | 6.62 | 4.5 | OK | texte attention |
| light | `attention.color` #A13419 | `surfaceContainerHighest` #E6E2DD | 5.39 | 4.5 | OK | texte attention sur carte |
| light | `attention.onColor` #FFFFFF | `attention.color` #A13419 | 6.95 | 4.5 | OK | libellé sur pastille attention |
| light | `attention.onContainer` #340D07 | `attention.container` #FADBD0 | 13.35 | 7 | OK | texte sur conteneur attention |
| light | `onSurface` #1E1B18 | `tertiaryContainer` #FADBD0 | 13.15 | 7 | OK | ligne « maintenant » du ruban et des tâches |
| light | `onSurfaceVariant` #4B4640 | `tertiaryContainer` #FADBD0 | 7.16 | 4.5 | OK | détail de la ligne « maintenant » |
| light | `water.color` #208883 | `surface` #FBF9F7 | 4.07 | 3 | OK | niveau d'eau du jumeau (objet graphique) |
| light | `water.deep` #16514C | `water.band` #89D7D6 | 5.51 | 3 | OK | limite de la fourchette sur le jumeau |
| light | `header.content` #FDF8F6 | `header.top` #4F2113 | 12.78 | 4.5 | OK | texte sur l'en-tête d'eau |
| light | `header.content` #FDF8F6 | `header.bottom` #874D38 | 6.33 | 4.5 | OK | texte sur l'en-tête d'eau |
| light | `tank.tarp` #196396 | `surface` #FBF9F7 | 6.12 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tank.tarp` #196396 | `surfaceContainerHighest` #E6E2DD | 4.99 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tankOnWater.tarp` #9ACDF8 | `header.top` #4F2113 | 7.99 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| light | `tankOnWater.tarp` #9ACDF8 | `header.bottom` #874D38 | 3.96 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| light | `tank.concrete` #717975 | `surface` #FBF9F7 | 4.26 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tank.concrete` #717975 | `surfaceContainerHighest` #E6E2DD | 3.47 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tankOnWater.concrete` #C2C8C5 | `header.top` #4F2113 | 7.93 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| light | `tankOnWater.concrete` #C2C8C5 | `header.bottom` #874D38 | 3.93 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| light | `tank.plastic` #6C3522 | `surface` #FBF9F7 | 9.21 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tank.plastic` #6C3522 | `surfaceContainerHighest` #E6E2DD | 7.51 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tankOnWater.plastic` #F6D1C1 | `header.top` #4F2113 | 9.50 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| light | `tankOnWater.plastic` #F6D1C1 | `header.bottom` #874D38 | 4.70 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| light | `tank.pond` #7C5528 | `surface` #FBF9F7 | 6.27 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tank.pond` #7C5528 | `surfaceContainerHighest` #E6E2DD | 5.11 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tankOnWater.pond` #E2BF9C | `header.top` #4F2113 | 7.80 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| light | `tankOnWater.pond` #E2BF9C | `header.bottom` #874D38 | 3.86 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| light | `tank.cage` #4D5550 | `surface` #FBF9F7 | 7.32 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tank.cage` #4D5550 | `surfaceContainerHighest` #E6E2DD | 5.96 | 3 | OK | bord du bac dessiné (objet graphique) |
| light | `tankOnWater.cage` #DEE4E1 | `header.top` #4F2113 | 10.45 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| light | `tankOnWater.cage` #DEE4E1 | `header.bottom` #874D38 | 5.17 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `onPrimary` #352F2A | `primary` #CAC6C0 | 7.76 | 4.5 | OK | libellé sur bouton plein |
| dark | `onPrimaryContainer` #E5E2DD | `primaryContainer` #4B4640 | 7.23 | 7 | OK | texte de carte |
| dark | `onSecondary` #31302E | `secondary` #C7C6C4 | 7.72 | 4.5 | OK | libellé sur bouton plein |
| dark | `onSecondaryContainer` #E3E2E0 | `secondaryContainer` #484744 | 7.18 | 7 | OK | texte de carte |
| dark | `onTertiary` #57180D | `tertiary` #F8B49D | 7.79 | 4.5 | OK | libellé sur bouton plein |
| dark | `onTertiaryContainer` #FADBD0 | `tertiaryContainer` #7C2412 | 7.61 | 7 | OK | texte de carte |
| dark | `onError` #551330 | `error` #F8AEC6 | 7.79 | 4.5 | OK | libellé sur bouton plein |
| dark | `onErrorContainer` #FAD8E2 | `errorContainer` #7C1947 | 7.66 | 4.5 | OK | texte de carte |
| dark | `onSurface` #E6E2DD | `surface` #161310 | 14.35 | 7 | OK | texte et chiffres critiques |
| dark | `onSurfaceVariant` #CCC5BE | `surface` #161310 | 10.84 | 4.5 | OK | texte secondaire |
| dark | `onSurface` #E6E2DD | `surfaceContainerLowest` #110E0B | 14.92 | 7 | OK | texte et chiffres critiques |
| dark | `onSurfaceVariant` #CCC5BE | `surfaceContainerLowest` #110E0B | 11.27 | 4.5 | OK | texte secondaire |
| dark | `onSurface` #E6E2DD | `surfaceContainerLow` #1E1B18 | 13.29 | 7 | OK | texte et chiffres critiques |
| dark | `onSurfaceVariant` #CCC5BE | `surfaceContainerLow` #1E1B18 | 10.04 | 4.5 | OK | texte secondaire |
| dark | `onSurface` #E6E2DD | `surfaceContainer` #221F1C | 12.72 | 7 | OK | texte et chiffres critiques |
| dark | `onSurfaceVariant` #CCC5BE | `surfaceContainer` #221F1C | 9.60 | 4.5 | OK | texte secondaire |
| dark | `onSurface` #E6E2DD | `surfaceContainerHigh` #2D2926 | 11.18 | 7 | OK | texte et chiffres critiques |
| dark | `onSurfaceVariant` #CCC5BE | `surfaceContainerHigh` #2D2926 | 8.44 | 4.5 | OK | texte secondaire |
| dark | `onSurface` #E6E2DD | `surfaceContainerHighest` #383430 | 9.57 | 7 | OK | texte et chiffres critiques |
| dark | `onSurfaceVariant` #CCC5BE | `surfaceContainerHighest` #383430 | 7.23 | 4.5 | OK | texte secondaire |
| dark | `onBackground` #E6E2DD | `background` #161310 | 14.35 | 7 | OK | texte sur le fond de l'écran |
| dark | `onSurfaceVariant` #CCC5BE | `surfaceVariant` #4B4640 | 5.47 | 4.5 | OK | texte secondaire |
| dark | `onPrimaryFixed` #1F1B16 | `primaryFixed` #E5E2DD | 13.25 | 4.5 | OK | texte sur couleur fixe |
| dark | `onPrimaryFixedVariant` #4B4640 | `primaryFixed` #E5E2DD | 7.23 | 4.5 | OK | texte secondaire sur couleur fixe |
| dark | `onPrimaryFixed` #1F1B16 | `primaryFixedDim` #CAC6C0 | 10.07 | 4.5 | OK | texte sur couleur fixe |
| dark | `onPrimaryFixedVariant` #4B4640 | `primaryFixedDim` #CAC6C0 | 5.49 | 4.5 | OK | texte secondaire sur couleur fixe |
| dark | `onSecondaryFixed` #1C1B19 | `secondaryFixed` #E3E2E0 | 13.29 | 4.5 | OK | texte sur couleur fixe |
| dark | `onSecondaryFixedVariant` #484744 | `secondaryFixed` #E3E2E0 | 7.18 | 4.5 | OK | texte secondaire sur couleur fixe |
| dark | `onSecondaryFixed` #1C1B19 | `secondaryFixedDim` #C7C6C4 | 10.08 | 4.5 | OK | texte sur couleur fixe |
| dark | `onSecondaryFixedVariant` #484744 | `secondaryFixedDim` #C7C6C4 | 5.44 | 4.5 | OK | texte secondaire sur couleur fixe |
| dark | `onTertiaryFixed` #340D07 | `tertiaryFixed` #FADBD0 | 13.35 | 4.5 | OK | texte sur couleur fixe |
| dark | `onTertiaryFixedVariant` #7C2412 | `tertiaryFixed` #FADBD0 | 7.61 | 4.5 | OK | texte secondaire sur couleur fixe |
| dark | `onTertiaryFixed` #340D07 | `tertiaryFixedDim` #F8B49D | 9.95 | 4.5 | OK | texte sur couleur fixe |
| dark | `onTertiaryFixedVariant` #7C2412 | `tertiaryFixedDim` #F8B49D | 5.67 | 4.5 | OK | texte secondaire sur couleur fixe |
| dark | `primary` #CAC6C0 | `surface` #161310 | 10.88 | 4.5 | OK | texte ou icône coloré |
| dark | `primary` #CAC6C0 | `surfaceContainerHighest` #383430 | 7.26 | 4.5 | OK | texte ou icône coloré |
| dark | `tertiary` #F8B49D | `surface` #161310 | 10.58 | 4.5 | OK | texte ou icône coloré |
| dark | `tertiary` #F8B49D | `surfaceContainerHighest` #383430 | 7.05 | 4.5 | OK | texte ou icône coloré |
| dark | `error` #F8AEC6 | `surface` #161310 | 10.45 | 4.5 | OK | texte ou icône coloré |
| dark | `error` #F8AEC6 | `surfaceContainerHighest` #383430 | 6.97 | 4.5 | OK | texte ou icône coloré |
| dark | `outline` #968F89 | `surface` #161310 | 5.80 | 3 | OK | bordure interactive (WCAG 1.4.11) |
| dark | `outline` #968F89 | `surfaceContainerHighest` #383430 | 3.87 | 3 | OK | bordure interactive (WCAG 1.4.11) |
| dark | `inverseOnSurface` #33302C | `inverseSurface` #E6E2DD | 10.18 | 4.5 | OK | message éphémère (snackbar) |
| dark | `inversePrimary` #635D57 | `inverseSurface` #E6E2DD | 5.04 | 4.5 | OK | action du message éphémère |
| dark | `money.color` #F4BD48 | `surface` #161310 | 10.77 | 4.5 | OK | texte money |
| dark | `money.color` #F4BD48 | `surfaceContainerHighest` #383430 | 7.18 | 4.5 | OK | texte money sur carte |
| dark | `money.onColor` #3B2F08 | `money.color` #F4BD48 | 7.66 | 4.5 | OK | libellé sur pastille money |
| dark | `money.onContainer` #FCDEAB | `money.container` #57440A | 7.23 | 7 | OK | texte sur conteneur money |
| dark | `success.color` #92DAAB | `surface` #161310 | 11.31 | 4.5 | OK | texte success |
| dark | `success.color` #92DAAB | `surfaceContainerHighest` #383430 | 7.54 | 4.5 | OK | texte success sur carte |
| dark | `success.onColor` #123923 | `success.color` #92DAAB | 7.85 | 4.5 | OK | libellé sur pastille success |
| dark | `success.onContainer` #B8F3CB | `success.container` #195333 | 7.19 | 7 | OK | texte sur conteneur success |
| dark | `attention.color` #F8B49D | `surface` #161310 | 10.58 | 4.5 | OK | texte attention |
| dark | `attention.color` #F8B49D | `surfaceContainerHighest` #383430 | 7.05 | 4.5 | OK | texte attention sur carte |
| dark | `attention.onColor` #57180D | `attention.color` #F8B49D | 7.79 | 4.5 | OK | libellé sur pastille attention |
| dark | `attention.onContainer` #FADBD0 | `attention.container` #7C2412 | 7.61 | 7 | OK | texte sur conteneur attention |
| dark | `onSurface` #E6E2DD | `tertiaryContainer` #7C2412 | 7.69 | 7 | OK | ligne « maintenant » du ruban et des tâches |
| dark | `onSurfaceVariant` #CCC5BE | `tertiaryContainer` #7C2412 | 5.81 | 4.5 | OK | détail de la ligne « maintenant » |
| dark | `water.color` #208883 | `surface` #161310 | 4.33 | 3 | OK | niveau d'eau du jumeau (objet graphique) |
| dark | `water.deep` #113834 | `water.band` #5ABEBC | 5.81 | 3 | OK | limite de la fourchette sur le jumeau |
| dark | `header.content` #FBEEE8 | `header.top` #35150B | 14.64 | 4.5 | OK | texte sur l'en-tête d'eau |
| dark | `header.content` #FBEEE8 | `header.bottom` #6C3522 | 8.52 | 4.5 | OK | texte sur l'en-tête d'eau |
| dark | `tank.tarp` #73B2E5 | `surface` #161310 | 8.13 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tank.tarp` #73B2E5 | `surfaceContainerHighest` #383430 | 5.42 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tankOnWater.tarp` #9ACDF8 | `header.top` #35150B | 9.86 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `tankOnWater.tarp` #9ACDF8 | `header.bottom` #6C3522 | 5.74 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `tank.concrete` #8B938E | `surface` #161310 | 5.87 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tank.concrete` #8B938E | `surfaceContainerHighest` #383430 | 3.91 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tankOnWater.concrete` #A6ADA9 | `header.top` #35150B | 7.26 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `tankOnWater.concrete` #A6ADA9 | `header.bottom` #6C3522 | 4.23 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `tank.plastic` #EDB9A2 | `surface` #161310 | 10.63 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tank.plastic` #EDB9A2 | `surfaceContainerHighest` #383430 | 7.09 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tankOnWater.plastic` #F6D1C1 | `header.top` #35150B | 11.72 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `tankOnWater.plastic` #F6D1C1 | `header.bottom` #6C3522 | 6.82 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `tank.pond` #B2875B | `surface` #161310 | 5.74 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tank.pond` #B2875B | `surfaceContainerHighest` #383430 | 3.82 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tankOnWater.pond` #CAA37B | `header.top` #35150B | 7.15 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `tankOnWater.pond` #CAA37B | `header.bottom` #6C3522 | 4.16 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `tank.cage` #C2C8C5 | `surface` #161310 | 10.89 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tank.cage` #C2C8C5 | `surfaceContainerHighest` #383430 | 7.26 | 3 | OK | bord du bac dessiné (objet graphique) |
| dark | `tankOnWater.cage` #DEE4E1 | `header.top` #35150B | 12.89 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |
| dark | `tankOnWater.cage` #DEE4E1 | `header.bottom` #6C3522 | 7.51 | 3 | OK | bord du bac dessiné sur l'en-tête d'eau |

Séparation (Argile)

| Mode | A | B | ΔE_ok | Note |
|---|---|---|---:|---|
| light | `primary` #635D57 | `success.color` #1E6F44 | 0.104 | — |
| light | `primary` #635D57 | `money.color` #664F0A | 0.085 | — |
| light | `primary` #635D57 | `attention.color` #A13419 | 0.139 | — |
| light | `primary` #635D57 | `error` #9F295E | 0.156 | — |
| light | `tertiary` #A13419 | `error` #9F295E | 0.099 | — |
| light | `tertiary` #A13419 | `money.color` #664F0A | 0.127 | — |
| light | `error` #9F295E | `money.color` #664F0A | 0.186 | — |
| light | `tertiaryContainer` #FADBD0 | `errorContainer` #FAD8E2 | 0.028 | à surveiller |
| dark | `primary` #CAC6C0 | `success.color` #92DAAB | 0.096 | — |
| dark | `primary` #CAC6C0 | `money.color` #F4BD48 | 0.135 | — |
| dark | `primary` #CAC6C0 | `attention.color` #F8B49D | 0.079 | à surveiller |
| dark | `primary` #CAC6C0 | `error` #F8AEC6 | 0.090 | — |
| dark | `tertiary` #F8B49D | `error` #F8AEC6 | 0.063 | à surveiller |
| dark | `tertiary` #F8B49D | `money.color` #F4BD48 | 0.101 | — |
| dark | `error` #F8AEC6 | `money.color` #F4BD48 | 0.163 | — |
| dark | `tertiaryContainer` #7C2412 | `errorContainer` #7C1947 | 0.082 | — |

## Aperçu Dynamique des maquettes (fond d'écran d'exemple #6E5A8A)

164 paires, 0 échec(s). Primaire ↔ teintes de sens, ΔE_ok min : 0.078.

