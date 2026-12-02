# Spécification — tri des signalements de maintenance (français / espagnol)

Version 0.2 du 02/12/2026 — **validée par Guillaume le 02/12/2026.**
Changement depuis la 0.1 : le modèle est interchangeable (section 10).
Nom de travail : `demo_signalements`. Aucune marque ni nom de produit d'un éditeur dans le dépôt.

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
| R4 | L'agent choisit une urgence : haute (sécurité, fuite d'eau, coupure de courant, logement inutilisable), normale, basse. |
| R5 | L'agent extrait le logement s'il est cité (« la 12 », « mobil-home 7 », « parcela 42 »). Sinon le champ reste vide et le ticket est marqué « à compléter ». |
| R6 | L'agent rédige un résumé d'une ligne dans les deux langues. |
| R7 | Si la réponse du modèle est illisible ou hors des listes, la proposition devient : catégorie « autre », urgence « normale », marquée « à vérifier ». |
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
