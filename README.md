# gestionTache — Application de gestion des tâches avec chaîne CI/CD DevSecOps

Mini-projet DevSecOps (Licence Informatique DSI, 3ème année, 2026-2027).
Application Java / Spring Boot dont la construction, l'analyse de sécurité de l'image, la publication et le déploiement sont automatisés avec Jenkins, Docker et Kubernetes (Minikube).

- Dépôt GitHub : https://github.com/neiliimen90-hub/gestionTache
- Image Docker Hub : `neiliimen/gestiontache` (tags = numéro de build Jenkins, plus `latest`)

---

## 1. Architecture

```
Développeur --push--> GitHub --(Poll SCM, toutes les 2 min)--> Jenkins
                                                                  |
   +--------------------------------------------------------------+
   |  1. Checkout          récupération du code
   |  2. Build & Tests     Maven : compilation + tests unitaires (JUnit)
   |  3. Docker Build      construction de l'image
   |  4. Trivy Scan        analyse de l'image (vulnérabilités)
   |  5. Push Docker Hub   publication de l'image validée
   |  6. Deploy K8s        déploiement sur Minikube + vérification du rollout
   +--------------------------------------------------------------+
                                  |
                                  v
                    Kubernetes (Minikube) : Deployment + Service NodePort 30080
```

| Composant | Technologie |
|---|---|
| Application | Java 17, Spring Boot 3.5.7, Spring Data JPA, base H2 (fichier) |
| Supervision | Spring Boot Actuator (`/actuator/health`) |
| Build | Maven 3.9 |
| Versionnement | Git / GitHub (branches `main` et `develop`) |
| CI/CD | Jenkins (Pipeline déclaratif, `Jenkinsfile` versionné) |
| Conteneurisation | Docker |
| Scan d'image | Trivy |
| Registre | Docker Hub |
| Orchestration | Kubernetes via Minikube |

---

## 2. Prérequis (Ubuntu / Linux)

- Java 17 (JDK), Maven 3.9, Git
- Docker
- kubectl et Minikube
- Jenkins (service sur le port 8081), avec les plugins Pipeline, Git/GitHub et JUnit
- Un compte GitHub et un compte Docker Hub (avec un Access Token)

Ressources conseillées pour la machine virtuelle : 5 Go de RAM, 2 CPU, 40 Go de disque.

---

## 3. Exécution locale

```bash
git clone https://github.com/neiliimen90-hub/gestionTache.git
cd gestionTache
mvn clean test          # compilation + tests unitaires
mvn spring-boot:run     # démarrage sur http://localhost:8080
```

Vérification :

```bash
curl http://localhost:8080/actuator/health      # {"status":"UP"}
```

Les tâches (`titre`, `description`, `statut` : `A_FAIRE`, `EN_COURS`, `TERMINEE`) sont exposées par l'API REST de l'application. [À COMPLÉTER : endpoints exacts, par exemple GET/POST/PUT/DELETE /api/taches]

---

## 4. Docker

```bash
mvn clean package -DskipTests
docker build -t neiliimen/gestiontache:1.0 .
docker run --rm -p 8080:8080 neiliimen/gestiontache:1.0
curl http://localhost:8080/actuator/health
```

Publication manuelle sur Docker Hub (le pipeline le fait automatiquement) :

```bash
docker login -u neiliimen
docker push neiliimen/gestiontache:1.0
```

---

## 5. Déploiement Kubernetes (Minikube)

Manifestes dans le dossier `k8s/` : un `Deployment` et un `Service` de type NodePort.

```bash
minikube start --driver=docker
kubectl apply -f k8s/
kubectl get pods,svc
curl $(minikube service gestiontache-svc --url)/actuator/health
```

Caractéristiques du Deployment :
- 1 réplica (la base H2 est un fichier local, elle ne peut pas être partagée entre plusieurs pods)
- `resources` : requests 250m CPU / 384 Mi, limits 1000m CPU / 768 Mi
- `startupProbe`, `readinessProbe` et `livenessProbe` sur `/actuator/health` (le démarrage de Spring Boot est long sur une machine virtuelle ; la startupProbe évite que le pod soit tué pendant le démarrage)
- Service NodePort : port 8080, nodePort 30080

---

## 6. Pipeline Jenkins

Le `Jenkinsfile` est à la racine du dépôt.

**Configuration**
1. Jenkins est installé en service Linux sur le port 8081.
2. Credentials (Administrer Jenkins → Credentials) : `dockerhub` (utilisateur + Access Token) et `github-creds` (utilisateur + token GitHub).
3. Job « gestionTache-pipeline » de type *Pipeline script from SCM*, branche `main`, script `Jenkinsfile`.
4. Déclenchement : *Poll SCM* avec la planification `H/2 * * * *`. Un webhook GitHub n'a pas été retenu car Jenkins tourne en local et n'est pas accessible depuis Internet.
5. `disableConcurrentBuilds()` empêche l'exécution de plusieurs builds en même temps.

**Étapes**

| # | Stage | Rôle |
|---|---|---|
| 1 | Checkout | Récupération du code depuis GitHub |
| 2 | Build & Tests | `mvn clean verify` : compilation et tests unitaires, rapports JUnit publiés |
| 3 | Docker Build | Image `neiliimen/gestiontache:<build>` et `latest` |
| 4 | Trivy Scan | Analyse de l'image avant publication (voir section 7) |
| 5 | Push Docker Hub | Publication, avec `retry(3)` et `timeout` (réseau instable) |
| 6 | Deploy K8s | `kubectl set image` puis `kubectl rollout status` |

---

## 7. Sécurité (DevSecOps)

**Scan de l'image avec Trivy, avant la publication**
- Politique retenue : une vulnérabilité **CRITICAL** pour laquelle un correctif existe **bloque le pipeline** (l'image n'est pas publiée) ; les vulnérabilités **HIGH** sont consignées dans le rapport `trivy-report.txt` (archivé dans les artefacts du build) et analysées ; `--ignore-unfixed` ignore celles sans correctif disponible.
- Limite : le scan porte sur les paquets du système d'exploitation de l'image (`--pkg-types os`). La base de données Java de Trivy (environ 1 Go) n'a pas pu être téléchargée avec le débit disponible (environ 120 Ko/s).

**Bonnes pratiques d'image** [À COMPLÉTER selon le Dockerfile final : image de base officielle et maintenue, exécution en utilisateur non-root, image réduite]

**Non réalisé dans cette version** : SonarQube (SAST et Quality Gate), OWASP Dependency-Check et OWASP ZAP (DAST). Raison : débit réseau très limité (téléchargement des images et des bases de vulnérabilités impossible dans un délai raisonnable) et mémoire limitée de la machine virtuelle. Ces étapes s'intègrent dans le même `Jenkinsfile` ; voir le rapport technique.

---

## 8. Structure du dépôt

```
gestionTache/
├── Jenkinsfile
├── Dockerfile
├── pom.xml
├── README.md
├── k8s/
│   └── deployment.yaml      (Deployment + Service)
└── src/                     (code source et tests)
```

---

## 9. Équipe

[À COMPLÉTER : noms des membres]
Remarque : cette configuration H2 utilise un fichier local. Pour conserver les données dans Docker après suppression du conteneur, il faudra ajouter un volume.

