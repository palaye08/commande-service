# commande-service

Microservice de gestion des **commandes**. Il crée, modifie, supprime et liste les commandes, et lance leur paiement en appelant le microservice **paiement-service**.

| | |
|---|---|
| Port | `8081` |
| Base de données | PostgreSQL `commandedb` (conteneur Docker `commande-db`, port `5440`) |
| Stack | Spring Boot 3.5.3, Java 21, Spring Data JPA, RestClient |

## Modèle `Commande`

| Champ | Type | Description |
|---|---|---|
| `id` | Long | Identifiant généré automatiquement |
| `client` | String | Nom du client |
| `produit` | String | Produit commandé |
| `quantite` | Integer | Quantité |
| `prixUnitaire` | Double | Prix d'une unité |
| `montantTotal` | Double | Calculé : `quantite × prixUnitaire` (lecture seule) |
| `statut` | Enum | `EN_ATTENTE`, `PAYEE`, `ANNULEE` |
| `dateCommande` | DateTime | Date de création |

## Endpoints

| Méthode | URL | Description |
|---|---|---|
| GET | `/api/commandes` | Liste toutes les commandes |
| GET | `/api/commandes/{id}` | Détail d'une commande |
| POST | `/api/commandes` | Crée une commande (statut `EN_ATTENTE`) |
| PUT | `/api/commandes/{id}` | Modifie une commande |
| DELETE | `/api/commandes/{id}` | Supprime une commande |
| POST | `/api/commandes/{id}/payer?mode=WAVE` | Paie la commande via paiement-service (`mode` vaut `ESPECES` par défaut) |

Exemple de création :
```bash
curl -X POST http://localhost:8081/api/commandes \
  -H "Content-Type: application/json" \
  -d '{"client":"Abdou","produit":"Clavier","quantite":2,"prixUnitaire":5000}'
```

## Communication avec paiement-service

commande-service est le **client** de paiement-service. Les deux services communiquent en **HTTP/REST synchrone** (JSON), avec le `RestClient` de Spring. Ils ne partagent pas de base de données.

```mermaid
sequenceDiagram
    participant C as Client (Postman / Gateway)
    participant CS as commande-service :8081
    participant DB1 as commandedb
    participant PS as paiement-service :8082
    participant DB2 as paiementdb

    C->>CS: POST /api/commandes/1/payer?mode=WAVE
    CS->>DB1: lit la commande 1
    CS->>PS: POST /api/paiements {commandeId, montant, modePaiement}
    PS->>DB2: enregistre le paiement (VALIDE)
    PS-->>CS: 201 + paiement (JSON)
    CS->>DB1: statut commande → PAYEE
    CS-->>C: 200 + paiement (JSON)
```

- L'appel HTTP se trouve dans [`PaiementClient`](src/main/java/com/gestion/commande/service/PaiementClient.java). Les objets échangés sont les DTO `PaiementRequest` et `PaiementResponse` du package `dto`.
- L'adresse de paiement-service se règle dans `application.yml` :
  ```yaml
  paiement:
    service:
      url: http://localhost:8082
  ```
- Cas d'erreur :
  - paiement-service arrêté → **503** `Service Paiement indisponible` ;
  - commande déjà payée → **409** ;
  - commande inexistante → **404**.

## Lancer le service

```bash
# 1. Démarrer la base PostgreSQL (dans ce dossier)
docker compose up -d

# 2. Démarrer le service
mvn spring-boot:run
```

Pour que `/payer` fonctionne, paiement-service doit aussi être démarré.

> Le conteneur reprend le nom et le port de la base du `docker-compose.yml` global (projet GestionCommande). N'en lance qu'un des deux à la fois.
