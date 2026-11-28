# Gestion des tâches — Mini-projet DevSecOps

Application REST Java / Spring Boot pour gérer des tâches.

## Prérequis
- Java 17
- Maven 3.6+
- VS Code (avec Extension Pack for Java recommandée)

## Ouvrir le projet
1. Décompresser `gestion-taches.zip`.
2. Dans VS Code, choisir **File > Open Folder**.
3. Sélectionner le dossier `gestion-taches` (celui qui contient `pom.xml`).
4. Attendre le téléchargement des dépendances Maven.

## Lancer l'application
Dans le terminal ouvert à la racine du projet :

```bash
mvn spring-boot:run
```

L'API sera disponible sur http://localhost:8080.

## Construire et tester
```bash
mvn clean test
mvn clean package
```

Le fichier généré sera `target/gestion-taches.jar`.

## Endpoints REST

| Méthode | URL | Action |
|---|---|---|
| GET | `/api/taches` | Lister les tâches |
| GET | `/api/taches/{id}` | Consulter une tâche |
| POST | `/api/taches` | Ajouter une tâche |
| PUT | `/api/taches/{id}` | Modifier une tâche |
| DELETE | `/api/taches/{id}` | Supprimer une tâche |

### Exemple POST
Envoyer un corps JSON avec Postman :

```json
{
  "titre": "Préparer le projet DevSecOps",
  "description": "Créer et tester l'application Spring Boot",
  "statut": "A_FAIRE"
}
```

Valeurs possibles pour `statut` : `A_FAIRE`, `EN_COURS`, `TERMINEE`.

## Console H2
Ouvrir http://localhost:8080/h2-console puis utiliser :
- JDBC URL : `jdbc:h2:file:./data/gestion-taches`
- User Name : `sa`
- Password : laisser vide

## Docker (étape ultérieure)
Après `mvn clean package` :

```bash
docker build -t gestion-taches:v1 .
docker run --rm -p 8080:8080 gestion-taches:v1
```

Remarque : cette configuration H2 utilise un fichier local. Pour conserver les données dans Docker après suppression du conteneur, il faudra ajouter un volume.

