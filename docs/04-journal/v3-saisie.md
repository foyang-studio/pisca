# La frappe fait foi, et l'accueil survit à une coupure

**Exigences** : US-01, US-02, ENF-2.5, ENF-8.4. Suite de V3 (`v3-accueil.md`).

## Ce qui change
- **Champs de texte** (nom de la ferme, nom d'un bac, recherche) **et champs de nombres** : l'écran garde ce qui est écrit. Quand l'état de l'app revient en retard, il ne remplace plus les lettres tapées entre-temps. Une valeur venue d'ailleurs (curseur, relecture, autre bac) remplace toujours le champ.
- **Un bac modifié deux fois de suite** : l'écran renvoyait le bac entier, tel qu'il le voyait. Sur un téléphone lent, la largeur pouvait effacer la longueur tapée juste avant. Il renvoie maintenant seulement ce qui change.
- **Accueil gardé sur le disque** : chaque réponse et la question ouverte sont écrites dès qu'elles changent. L'app fermée par le système, ou coupée, reprend à la même question. La ferme créée, tout est oublié. Le stockage est le fichier des réglages : **aucune table ne change**.
- **Bac rond** : sous le diamètre, « D'un bord à l'autre, en passant par le milieu. »
- Pendant un enregistrement, les noms ne se modifient plus : le ViewModel ignorait déjà ces frappes, le champ les aurait montrées comme gardées.

## La lettre perdue était-elle un défaut de l'app ?
Le défaut existe : `LateStateTest` perd des lettres avec les anciens champs dès que l'état revient en retard. Rien ne prouve que c'est lui qui a coûté le « i » de « Ferme Essai » sur l'émulateur, où la frappe était injectée.

## Gardes, éprouvées par violation

| Garde | Violation | Refus |
|---|---|---|
| La frappe reste | Champs comme avant | `LateStateTest` : il reste « mi » de « Ferme Essai » |
| La recherche aussi | Champ comme avant | `LateQueryTest` : il reste « cs » de « couleurs » |
| Deux mesures ne s'effacent pas | L'écran renvoie le bac entier | 437 cm devient 4 cm |
| De même dans Paramètres | Idem, pour le nom | 212 cm devient 2 cm |
| Chaque réponse est gardée | Rien d'écrit | `WelcomeResumeTest` : le nom revient vide |
| La ferme créée, tout est oublié | Oubli retiré | L'ancien accueil est encore là |
| Une lecture lente n'efface pas la saisie | Le fichier l'emporte toujours | « Ancien nom » remplace « Nouveau nom » |
| Un pays disparu ne bloque pas | Pays gardé tel quel | Pays « XX » |
| Un bac disparu ne s'ouvre pas | Question gardée telle quelle | L'accueil s'ouvre sur un bac absent |
| Un fichier au mauvais type se lit comme aucun | Panne non rattrapée | `WelcomeMemoryTest` : l'app serait tombée à chaque lancement |
| Rien ne s'écrit avant la lecture | Filtre retiré | Un accueil vide remplace celui à reprendre |
| Rien ne s'écrit pendant l'enregistrement | Contrôle retiré | L'accueil est réécrit |
| L'oubli va au bout | Oubli annulable | L'ancien accueil reste |
| Une recréation ne garde pas un texte périmé | Texte gardé tel quel | `TypingRecreationTest` : « 08 » au lieu de 120 |
| Pas de saisie pendant l'enregistrement | Nom modifiable | `WelcomeLockTest` échoue |
| Un volume tardif ne défait pas la forme | Forme écrasée | Le bac rond redevient « volume connu » |
| Pas de question avant la lecture | Première question affichée | `WelcomeLockTest` échoue |
| Le bac rouvert ramène à la fin | Retour oublié | L'accueil revient au cycle |
| L'ouverture attend l'accueil lu | Lecture non annoncée ; accueil jamais attendu | `SlowStorageTest` échoue |

Les neuf lignes avant la dernière viennent de la relecture. La première d'entre elles était un vrai défaut, corrigé ; les autres étaient justes, sans test.

Au premier passage, deux de ces violations semblaient refusées, mais c'était un autre test, faux, qui échouait. Le test corrigé, elles le sont pour la bonne raison.

`WelcomeMemoryTest` écrit et relit un vrai fichier, rouvert à chaque lancement, y compris illisible ou d'une autre version.

## Non vérifié à ce stade
- **La mort du processus sur un appareil** : jouée par un ViewModel neuf et un fichier rouvert, pas par Android. ENF-2.5 demande des tests d'instrumentation, qui restent à écrire.
- **Paramètres → Ferme** : une correction en cours survit à la rotation, pas à la mort du processus. Seul l'accueil est gardé.
- **La frappe réelle** : le retard est simulé dans le test ; rien n'a été tapé sur un téléphone.
- **Les 2 minutes de l'US-01** : l'aide sous le diamètre n'a été essayée par personne.
