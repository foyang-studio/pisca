# Les repas du jour dans Aujourd'hui

E2 : US-20, US-20b, US-21, US-22. Module : `feature:today` ; calculs dans `core:domain/today`.

## Ce qui change

- **Aujourd'hui montre les repas de chaque bac**, en quatre parties : Maintenant, Pas encore notés, Donnés, Plus tard.
- **« Nourri » enregistre en un geste** la quantité écrite sur le bouton. « − » et « + » la corrigent avant, d'une demi-unité.
- **Un repas passé est « pas encore noté »**, jamais « en retard » et jamais compté comme zéro. Il se note après coup, avec l'heure prévue proposée.
- **Chaque ligne dit la quantité que son bouton enregistrera.** Sans quantité connue, le bouton demande au lieu d'inventer.
- **« Annuler » reste dix secondes** ; ensuite, le repas touché propose « Ce repas n'a pas été donné ». Les deux écrivent un événement inverse.
- **L'appétit se dit en un geste.** Un refus affiche l'alerte sur l'eau et la santé.
- **Un bac sans méthode choisie le dit** : ses heures et ses quantités sont une proposition.
- L'heure avance pendant que l'écran est ouvert : il se relit chaque minute.

## À l'écran

- **Deux colonnes dès 520 dp de contenu** : la journée à gauche, les bacs à droite. Une ferme sans bac, une journée pas encore lue ou un très gros texte n'en ont qu'une.
- **« Maintenant » domine** : l'heure et le bac sous l'eau, comme une carte de Bacs, et « Nourri » sur toute la largeur.
- **Un repas donné n'est plus pâli** : la coche le dit, et son texte garde 4,5:1. `pastOpacity` quitte les tokens.
- **Les trois réponses tiennent sur une rangée** de largeurs égales. Les deux plus longues y passent sur deux lignes à 360 dp : en une ligne, il faudrait réduire le texte.
- **Une ferme sans bac le dit**, et mène à Bacs.

## Lectures retenues

| Point | Choix | Pourquoi |
|---|---|---|
| Quand un repas devient « pas encore noté » | À l'heure du suivant ; le dernier, après le même intervalle ou à minuit | Décision de la Coordination |
| Unité du bouton « à satiété » | La boîte de l'accueil, sinon la première unité en service ; en grammes sans poids d'unité | CA-20b.3 |
| Pas de « − » et « + » sans unité | 100 g | Le pack n'a qu'un pas en unités |
| Repas à venir | Il se note aussi, à l'heure du geste | L'éleveur nourrit parfois plus tôt |
| Unité retirée du service | « Comme hier » passe dans l'unité qui sert, ou en grammes ; sans son poids, le bouton demande | Ne jamais proposer une unité que l'éleveur n'emploie plus |
| Heure à venir | Le champ s'arrête à maintenant ; plus bas, l'écriture est refusée, l'écran le dit et garde la quantité tapée | Demande de la Coordination |
| Alerte après un refus | Elle tient la journée, et part si la réponse est corrigée ou le repas défait | CA-22.3 |

Corrigé à la relecture : un repas noté après coup à l'heure de maintenant s'enregistrait à l'heure prévue.

## Limites connues

- Un lot mis dans le bac aujourd'hui montre aussi les repas d'avant son arrivée, « pas encore notés ».
- Un repas donné hors du plan, après un changement d'heures, n'est pas affiché ici ; il reste dans l'historique du bac.
- La température supposée (CA-20.4) n'est pas dite : à faire avec le réglage de la méthode (US-29).
- Un repas d'hier non noté se retrouvera dans l'historique du bac, sur l'écran Bacs : pas fait ici.

**Non vérifié** : les gardes des deux colonnes, du contraste et des trois réponses n'ont pas été éprouvées par des violations volontaires ; Android, TalkBack réel.

## Gardes éprouvées

Sept violations volontaires, toutes refusées : heure dite ignorée, petit repas arrondi à rien, proposition inversée, double appui écrit deux fois, correction perdue dans une panne (`FarmDayChainTest`, `TodayViewModelTest`), annonce qui reste, ligne sans sa quantité (`MealsContentTest`).
