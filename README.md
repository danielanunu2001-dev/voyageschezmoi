# VoyageConnect

VoyageConnect — application de démonstration pour agence de voyage.

## Phases implémentées
- Phase 0..8 : base du projet, entités JPA, services, sécurité, SSR, REST, frontend AJAX, Docker, tests d'intégration.
- Phase 10 : paiement — stubs Stripe/PayPal + instructions d'intégration.

## Exécuter localement (dev)
Pré-requis : Java 21, Maven, Docker (pour DB & Compose), Docker-compose.

1) Build et tests :

```bash
mvn -DskipTests=false clean test
```

2) Démarrer avec Docker Compose :

```bash
# exportez un mot de passe admin pour la création automatique de l'utilisateur admin
export APP_ADMIN_PASSWORD="changeit"
# (optionnel) pour Stripe sandbox
export PAYMENT_PROVIDER=stripe
export STRIPE_SECRET="sk_test_..."

docker-compose up --build
```
L'application sera accessible sur http://localhost:8080. Adminer (DB UI) sur http://localhost:8081.

Démarrer l'application en local (profil H2)

```bash
# utilise la base H2 locale (fichier sous target/h2-local)
mvn -Plocal -Dspring-boot.run.profiles=local spring-boot:run
```

Tests et coverage

```bash
# tests unitaires (H2 inclus en scope test)
mvn -B -DskipTests=false clean test

# exécuter tests d'intégration + vérifier (requires Docker pour Testcontainers)
mvn -B -Djacoco.skip=false clean verify
# rapport JaCoCo: target/site/jacoco
```
Note: JaCoCo peut échouer localement sur JVM trop récente (ex: Java 25) car l'instrumentation n'est pas compatible avec certaines versions d'ASM/JaCoCo. Si vous utilisez une JVM > 21 localement, soit :
- utilisez Java 21 pour exécuter `mvn -Djacoco.skip=false ...`, soit
- contournez en désactivant JaCoCo localement : `-Djacoco.skip=true`.

CI: la workflow GitHub Actions est configurée pour utiliser Java 21 et activer JaCoCo automatiquement.
### Variables d'environnement importantes
- SPRING_DATASOURCE_URL, SPRING_DATASOURCE_USERNAME, SPRING_DATASOURCE_PASSWORD
- APP_ADMIN_PASSWORD — si défini, crée un utilisateur `admin` au démarrage (Phase 6)
- PAYMENT_PROVIDER — `mock`, `stripe`, `paypal`
- STRIPE_SECRET, STRIPE_PUBLIC — si `payment.provider=stripe`

Sécurité des secrets
- Ne commitez jamais de secrets dans le dépôt. Copiez `.env.example` en `.env` et configurez vos variables en local ou via les secrets du CI.


## Docker
- `Dockerfile` multi-stage (build + runtime)
- `docker-compose.yml` : services `app`, `db` (Postgres) et `adminer` (optionnel)
- Ne jamais stocker de secrets dans le repo — utilisez variables d'environnement ou secrets manager

## Paiement (Phase 10)
- `MockPaymentService` (par défaut) — simulation pour tests
- `StripePaymentService` — adapter minimal (requires STRIPE_SECRET)
  - Exemple: set `PAYMENT_PROVIDER=stripe` and `STRIPE_SECRET` to enable
  - Uses Stripe SDK and test token `tok_visa` in example code. For production, implement PaymentIntents and secure token flow.
- `PayPalPaymentService` — stub with instructions for integration (not implemented).

## Postman / cURL examples
See `docs/postman_collection.json` for sample requests (register, login, search, add to cart, checkout).

## Tests d'intégration
- Testcontainers PostgreSQL used for integration tests
- Commandes : `mvn -DskipTests=false verify` (requires Docker)
- JaCoCo report: `mvn jacoco:report` (report in `target/site/jacoco`)

## Security notes
- Spring Security with BCrypt passwords
- CSRF enabled; AJAX calls must include `X-CSRF-TOKEN` header (handled by `static/js/csrf.js`)
- Roles: `ROLE_CLIENT`, `ROLE_ADMIN`

## Next steps recommandés
- Implémenter PayPal adapter complet
- Ajout de tests E2E (Playwright/Selenium)
- CI (GitHub Actions) pour build, tests et image Docker