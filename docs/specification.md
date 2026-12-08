# Spécification — tri des signalements de maintenance (français / espagnol)

Version 0.3 du 08/12/2026 — **validée par Guillaume le 08/12/2026.**
Changements depuis la 0.2 : l'urgence est calculée par le code à partir de faits relevés par l'agent (R4) ; le logement est un identifiant numéroté (R5) ; les consignes se règlent sur un jeu de phrases séparé (section 8).

## 1. But

Dans un hôtel ou un camping, un employé signale un problème en une phrase, en français ou en espagnol. Un agent IA propose un ticket classé. Un responsable valide, corrige ou rejette. Rien n'est créé sans lui.

## 2. Utilisateurs

- **L'employé** dépose un signalement en texte libre.
- **Le responsable** voit les propositions et décide.

## 3. Parcours

1. L'employé écrit : « la ducha de la 12 pierde agua ».
2. L'agent propose : plomberie, urgence haute, logement 12, avec un résumé en français et en espagnol.
3. Le responsable valide, corrige un champ, ou rejette.
4. Le ticket validé apparaît dans la liste, avec la trace de ce que l'agent avait proposé.

## 4. Règles

| N° | Règle |
| --- | --- |
| R1 | Un signalement est un texte de 5 à 500 caractères, en français ou en espagnol. |
| R2 | L'agent détecte la langue du texte. |
| R3 | L'agent choisit une catégorie parmi : plomberie, électricité, climatisation-chauffage, serrurerie, mobilier, propreté, autre. |
| R4 | L'agent relève des faits, par oui ou par non : danger, eau qui s'échappe, plus d'électricité du tout, clients qui ne peuvent pas entrer, logement inutilisable, quelque chose de cassé, réparation rapide d'une petite pièce, simple gêne. **Le code calcule l'urgence** à partir de ces faits : haute si l'un des cinq premiers est vrai ; sinon basse si la réparation est rapide, ou s'il ne s'agit que d'une gêne sans rien de cassé ; sinon normale. |
| R5 | L'agent extrait le logement s'il est cité (« la 12 », « mobil-home 7 », « parcela 42 »). Le logement est un identifiant qui contient un numéro : le code retire le mot devant (« mobil-home 7 » devient « 7 ») et refuse un lieu sans numéro (« terrasse »). Sinon le champ reste vide et le ticket est marqué « à compléter ». |
| R6 | L'agent rédige un résumé d'une ligne dans les deux langues. |
| R7 | Si la réponse du modèle est illisible, hors des listes ou sans les faits demandés, la proposition devient : catégorie « autre », urgence « normale », marquée « à vérifier ». |
| R8 | Une proposition a trois états : proposée, validée, rejetée. Seul le responsable change l'état. |
| R9 | Le responsable peut corriger la catégorie, l'urgence et le logement avant de valider. La proposition d'origine est conservée. |
| R10 | L'agent ne peut ni valider, ni supprimer, ni mettre un logement hors service : aucune route de l'API ne le lui permet. |

## 5. Données

- **Signalement :** identifiant, texte d'origine, langue détectée, date.
- **Ticket :** identifiant, signalement lié, catégorie, urgence, logement, résumé français, résumé espagnol, état, marque « à vérifier » ou « à compléter », proposition d'origine de l'agent, décision du responsable et date.

## 6. API (Spring Boot)

| Route | Effet |
| --- | --- |
| `POST /signalements` | Enregistre le texte, appelle l'agent, renvoie le ticket proposé. |
| `GET /tickets` | Liste les tickets, filtrable par état. |
| `POST /tickets/{id}/decision` | Le responsable valide (avec corrections éventuelles) ou rejette. |

## 7. Écran (Angular)

Un seul écran : à gauche le champ de signalement, à droite la liste des propositions avec les boutons Valider, Corriger, Rejeter. Une bascule français / espagnol pour l'interface.

## 8. Tests écrits avant le code

- Vingt phrases de référence, dix en français et dix en espagnol, avec la catégorie, l'urgence et le logement attendus.
- Les règles R7, R8, R9 et R10 ont chacune leur test, sans modèle : l'agent est remplacé par une réponse fixe.
- Critère de réussite : tous les tests de règles passent ; au moins 17 phrases sur 20 sont bien classées par le modèle local.
- **Deux jeux de phrases.** Les consignes et la règle d'urgence se règlent sur un **jeu de réglage** de 30 phrases nouvelles (`development_phrases.csv`). Les 20 phrases de référence sont **mises de côté** : elles ne servent qu'à la mesure finale, une seule fois par version des consignes, et ne sont jamais recopiées dans les consignes.

Exemples :

| Phrase | Catégorie | Urgence | Logement |
| --- | --- | --- | --- |
| la ducha de la 12 pierde agua | plomberie | haute | 12 |
| clim en panne au mobil-home 7 | climatisation-chauffage | normale | 7 |
| il manque une chaise sur la terrasse | mobilier | basse | (vide, à compléter) |
| no hay luz en la parcela 42 | électricité | haute | 42 |

## 9. Hors périmètre

Comptes et mots de passe, planning des techniciens, photos, notifications, connexion à un vrai logiciel de gestion.

## 10. Choix techniques

- Java 21 et Spring Boot, base en mémoire (rien à installer, rien de conservé).
- Angular, servi par la même application : **un seul fichier à lancer**.
- **Le modèle est interchangeable.** L'application ne connaît qu'une interface : « voici un texte, rends une réponse ». Ollama est le branchement par défaut ; un modèle interne d'entreprise se branche en écrivant un seul fichier, sans toucher aux règles ni aux garde-fous.
- L'adresse et le nom du modèle sont dans la configuration, pas dans le code.
- Un mode « réponses enregistrées » fait tourner la démonstration sans modèle ni réseau.
- Un port réservé (8085), pour ne croiser aucun autre projet.
- Aucune donnée réelle, aucune clé, aucun appel vers l'extérieur.

## 11. Isolement sur le PC

- Construction et tests dans l'espace de travail de Claude, pas sur le PC.
- Sur le PC : un seul dossier, `C:\Users\gpiro\Desktop\emploi\demo_signalements\`. Rien dans WSL, rien dans `Dev`, rien dans `Documents`.
- Supprimer le dossier suffit à tout retirer.

## 12. Décisions prises le 02/12/2026

1. **Nom public du dépôt :** `maintenance-triage`.
2. **Modèle :** réglable dans la configuration ; le nom du modèle Ollama reste à renseigner par Guillaume.
3. **Visibilité :** privé jusqu'à la relecture de Guillaume, public ensuite sur `guillaume-piron-dev`, README en anglais.
