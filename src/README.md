Objectifs:
- Configurer et Tester un projet Spring Boot avec starters
Prerequis:
- Installer le JDK 21 (17 au minimum), 
- Maven (ou Gradle) 
- IntelliJ IDEA. 
- Réviser la programmation orientée objet en Java (interfaces, classes abstraites, collections). 
- Vérifier avec java -version et mvn -v.
Commandes de lancement:
  mvn spring-boot:run   # Démarre l'application depuis Maven
  mvn spring-boot:run -Dspring-boot.run.profiles=dev  # Idem, avec un profil explicite
  mvn clean package puis java -jar target/academie-api.jar  # Construit puis lance le JAR exécutable
  java -jar academie-api.jar --server.port=9090  # Surcharge une propriété
URL de test:
-  http://localhost:8080/api/ping
- http://localhost:8080/actuator/health

Fusionnez develop dans main, posez le tag td1 et poussez :
- git tag td1 
- git push origin main develop --tags

Pour TD2:
Lien swagger: http://localhost:8080/swagger-ui.html
Lien OpenApi: http://localhost:8080/v3/api-docs

-- Creation Jwt:
openssl rand -base64 32

-- Test avwc curl:

curl -s -X POST http://localhost:8080/api/auth/login \
-H "Content-Type: application/json" \
-d '{"username":"admin","motDePasse":"Admin@2026"}'
--Test:
./mvnw test -Dtest=CalculMoyenneTest

-- Tests d'integration:
./mvnw clean verify
Rapport des tests:
open target/site/jacoco/index.html

__ Dockerisation:
# 1. Construire l'image
docker build -t academie-api:1.0 .

# 2. Lancer le conteneur
docker run --rm -p 8080:8080 \
-e JWT_SECRET=$(openssl rand -base64 32) \
-e SPRING_PROFILES_ACTIVE=dev \
--name academie-api academie-api:1.0

# 3. Tester avec Postman

# Docker compose:
docker compose down -v  # arrer et suppression volume
docker compose up --build  # build api compose
# Erreta
## Ajouter dans service api environnement:
SPRING_JPA_HIBERNATE_DDL_AUTO: update
APP_DEMO_DATA_ENABLED: "true"
APP_SECURITY_CORS_ALLOWED_ORIGINS: http://localhost:517

# Voir les logs dans docker:
docker compose logs -f api 

# Controle du .env
## L’application utilise aussi JWT_SECRET et DB_PASSWORD. Vérifiez qu’elles sont définies :
docker compose config | grep -E "JWT_SECRET|CORS"
docker compose config | grep -i password

