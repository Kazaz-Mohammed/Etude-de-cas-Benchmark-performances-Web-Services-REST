# T4 — Détails par endpoint (scénario JOIN-filter)

## GET /items?categoryId=

| Variante | RPS | p95 (ms) | Err % | Observations (JOIN, N+1, projection) |
|----------|-----|----------|-------|----------------------------------|
| A | | | | |
| C | | | | |
| D | | | | |

## GET /categories/{id}/items

| Variante | RPS | p95 (ms) | Err % | Observations (JOIN, N+1, projection) |
|----------|-----|----------|-------|----------------------------------|
| A | | | | |
| C | | | | |
| D | | | | |

## Notes
- Analyser les requêtes SQL générées (logs Hibernate)
- Détecter les problèmes N+1
- Vérifier l'utilisation des JOIN
- Noter les optimisations possibles

