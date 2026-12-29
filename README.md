# MoneyMap

A personal finance project that imports bank transactions, categorizes them, and flags unusual spending. Anomalies are detected by a machine learning model (Isolation Forest), with a statistical baseline as a fallback.

> **Status: work in progress.** The backend and ML service work locally. The web dashboard and deployment are not built yet.

## Roadmap

- [x] Spring Boot API with manual transaction entry
- [x] CSV import with validation
- [x] Rule-based categorization
- [x] Baseline anomaly detector (Java)
- [x] ML anomaly detector (Python, Isolation Forest)
- [ ] Web dashboard with charts and alerts (GitHub Pages)
- [ ] Automated tests and CI
- [ ] Deployment

## How it works

A Spring Boot API owns the data (H2 database, plain SQL). On request it sends spending transactions to a small, stateless Python service, which scores them with scikit-learn's Isolation Forest. If the Python service is unreachable, the API falls back to a modified z-score detector written in Java. The response always names the method that ran.

## Tech stack

Java 21, Spring Boot, Spring JDBC, H2 | Python, FastAPI, scikit-learn

## Run locally (Windows PowerShell)

Start the Java API from `backend`:

```powershell
.\mvnw spring-boot:run
```

Start the ML service from `ml-service`:

```powershell
python -m venv .venv
.\.venv\Scripts\Activate.ps1
pip install -r requirements.txt
uvicorn main:app --reload --port 8000
```

Import the sample data and run detection from the repo root:

```powershell
curl.exe -F "file=@sample-data/spending-history.csv" http://localhost:8080/api/import/csv
curl.exe -X POST http://localhost:8080/api/anomalies/detect
Invoke-RestMethod http://localhost:8080/api/alerts
```

The sample file contains one planted anomaly, a 312.40 grocery transaction.

## API

| Endpoint | Purpose |
|---|---|
| `GET /health` | Health check |
| `GET /api/transactions` | List transactions |
| `POST /api/transactions` | Add a transaction manually |
| `POST /api/import/csv` | Import a CSV (`date,description,amount`) |
| `POST /api/anomalies/detect` | Run detection and replace alerts |
| `GET /api/alerts` | List alerts with their transactions |

## Design decisions

- **Plain SQL (Spring JDBC) instead of JPA**, because the project is mostly filtering and aggregation, and the SQL stays visible.
- **All-or-nothing CSV import.** Every row is validated first, and any error rejects the whole file with row numbers, so a fixed file can be re-uploaded without partial data.
- **Rules stored in a table** for categorization, with the longest matching keyword winning.
- **Modified z-score (median and MAD)** for the baseline, because a classic z-score is distorted by the outlier it is trying to catch.
- **Stateless ML service** that trains per request, so it needs no stored model or database access.
- **Fallback with an 8-second timeout**, so the app still works when a free-tier host is asleep.

## Known limitations

- Importing the same file twice creates duplicate transactions.
- The CSV format is fixed to `date,description,amount`.
- Categories are assigned when a transaction is saved, so changing a rule does not recategorize old rows.
- The ML score cutoff (0.65) was tuned on a very small sample and is not calibrated.
- Baseline and ML scores are on different scales and are not comparable. The method is always shown beside the score.

## License

MIT