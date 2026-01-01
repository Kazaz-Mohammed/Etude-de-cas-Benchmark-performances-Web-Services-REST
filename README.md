# Étude de cas – Benchmark de performances des Web Services REST

Ce projet compare les performances de trois implémentations REST différentes pour exposer des API CRUD sur des entités Category et Item.

## Variantes implémentées

- **Variant A**: Jersey (JAX-RS) + Hibernate
- **Variant C**: Spring Boot + @RestController
- **Variant D**: Spring Boot + Spring Data REST

## Structure du projet

```
.
├── database/              # Script SQL de schéma
├── data-generator/        # Générateur de données (Python)
├── variant-a/             # Implémentation Jersey + Hibernate
├── variant-c/             # Implémentation Spring Boot @RestController
├── variant-d/             # Implémentation Spring Data REST
├── jmeter/                # Plans de test JMeter
├── monitoring/            # Configuration Prometheus/Grafana
├── docs/                  # Documentation et tableaux de résultats
└── docker-compose.yml     # Infrastructure Docker
```

## Prérequis

- Java 21
- Maven 3.8+
- PostgreSQL 14+
- Python 3.8+ (pour le générateur de données)
- Docker & Docker Compose
- JMeter 5.6+ (optionnel, pour les tests de charge)

## Installation

### 1. Démarrer l'infrastructure

```bash
docker-compose up -d
```

Cela démarre:
- PostgreSQL (port 5432)
- Prometheus (port 9090)
- Grafana (port 3000)
- InfluxDB (port 8086)

### 2. Initialiser la base de données

Le schéma est automatiquement créé au démarrage de PostgreSQL via `database/schema.sql`.

### 3. Générer les données de test

```bash
cd data-generator
pip install -r requirements.txt
python generate_data.py
```

Cela génère:
- 2000 catégories
- ~100,000 items (moyenne de 50 par catégorie)

### 4. Compiler et démarrer les variantes

#### Variant A (Jersey)
```bash
cd variant-a
mvn clean package
java -jar target/variant-a-1.0.0.war
# Ou utiliser VariantAApplication pour un serveur embarqué
```

#### Variant C (Spring Boot @RestController)
```bash
cd variant-c
mvn clean package
java -jar target/variant-c-1.0.0.jar
# Port: 8081
```

#### Variant D (Spring Data REST)
```bash
cd variant-d
mvn clean package
java -jar target/variant-d-1.0.0.jar
# Port: 8082
```

## Endpoints REST

Toutes les variantes exposent les mêmes endpoints:

### Catégories
- `GET /categories?page=0&size=20` - Liste paginée
- `GET /categories/{id}` - Détails d'une catégorie
- `POST /categories` - Créer une catégorie
- `PUT /categories/{id}` - Mettre à jour une catégorie
- `DELETE /categories/{id}` - Supprimer une catégorie
- `GET /categories/{id}/items?page=0&size=20` - Items d'une catégorie

### Items
- `GET /items?page=0&size=20` - Liste paginée
- `GET /items?categoryId={id}&page=0&size=20` - Items par catégorie
- `GET /items/{id}` - Détails d'un item
- `POST /items` - Créer un item
- `PUT /items/{id}` - Mettre à jour un item
- `DELETE /items/{id}` - Supprimer un item

## Tests de charge avec JMeter

### Préparation

1. Générer les données de test JMeter:
```bash
cd jmeter/scripts
python generate_test_data.py
```

2. Créer les plans de test JMeter (voir `jmeter/test-plans/README.md`)

### Scénarios de test

1. **READ-heavy**: 50% items list, 20% items by category, 20% cat→items, 10% cat list
   - Threads: 50 → 100 → 200
   - Durée: 10 min par palier

2. **JOIN-filter**: 70% items?categoryId, 30% item id
   - Threads: 60 → 120
   - Durée: 8 min par palier

3. **MIXED**: GET/POST/PUT/DELETE sur items + categories
   - Threads: 50 → 100
   - Durée: 10 min par palier
   - Payload: 1 KB

4. **HEAVY-body**: POST/PUT items avec payload 5 KB
   - Threads: 30 → 60
   - Durée: 8 min par palier

### Configuration InfluxDB

Dans JMeter Backend Listener:
- URL: `http://localhost:8086/api/v2/write?org=perf&bucket=jmeter`
- Token: `jmeter-token-12345`
- Organization: `perf`
- Bucket: `jmeter`

## Monitoring

### Prometheus
- URL: http://localhost:9090
- Métriques JVM exposées via Actuator (variantes C et D)

### Grafana
- URL: http://localhost:3000
- Login: admin / admin
- Dashboards pré-configurés pour JVM et JMeter

### InfluxDB
- URL: http://localhost:8086
- Login: admin / admin123
- Organization: perf
- Bucket: jmeter

## Documentation des résultats

Utiliser les tableaux dans `docs/`:
- `T0-Configuration.md` - Configuration matérielle/logicielle
- `T1-Scenarios.md` - Configuration des scénarios
- `T2-Results-JMeter.md` - Résultats JMeter
- `T3-Resources-JVM.md` - Métriques JVM
- `T4-Endpoint-Details-JOIN-filter.md` - Détails endpoints (JOIN-filter)
- `T5-Endpoint-Details-MIXED.md` - Détails endpoints (MIXED)
- `T6-Incidents-Errors.md` - Incidents et erreurs
- `T7-Synthesis-Conclusion.md` - Synthèse et conclusions

## Configuration JVM recommandée

```bash
-Xms2g -Xmx4g -XX:+UseG1GC -XX:MaxGCPauseMillis=200
```

## Configuration HikariCP

- Minimum idle: 5
- Maximum pool size: 20
- Connection timeout: 30000ms
- Idle timeout: 600000ms
- Max lifetime: 1800000ms

## Notes importantes

1. **Variante A (Jersey)**: Nécessite une configuration manuelle de Hibernate et Jersey. Le serveur embarqué utilise Jetty.

2. **Variante C (@RestController)**: Configuration Spring Boot standard avec contrôleurs manuels.

3. **Variante D (Spring Data REST)**: Exposition automatique via HAL. Les endpoints relationnels sont automatiquement exposés.

4. **Optimisations N+1**: 
   - Variante A: Utiliser `JOIN FETCH` dans les requêtes HQL
   - Variante C: Utiliser `@Query` avec `JOIN FETCH`
   - Variante D: Spring Data REST gère automatiquement, mais peut nécessiter des projections

## Auteur

Projet d'étude de cas - Benchmark de performances Web Services REST

## Licence

Ce projet est fourni à des fins éducatives.

