import numpy as np
from fastapi import FastAPI
from pydantic import BaseModel
from sklearn.ensemble import IsolationForest

app = FastAPI(title="MoneyMap ML service")

MIN_ROWS = 10
SCORE_CUTOFF = 0.65

class TransactionIn(BaseModel):
    id: int
    amount: float
    category: str


class ScoreOut(BaseModel):
    id: int
    score: float
    is_anomaly: bool


@app.get("/health")
def health():
    return {"status": "UP"}

def build_features(rows):
    spend = np.array([abs(r.amount) for r in rows])
    medians = {
        cat: np.median([abs(r.amount) for r in rows if r.category == cat])
        for cat in {r.category for r in rows}
    }
    ratio = np.array([
        abs(r.amount) / medians[r.category] if medians[r.category] > 0 else 1.0
        for r in rows
    ])
    return np.column_stack([np.log1p(spend), ratio])

@app.post("/detect", response_model=list[ScoreOut])
def detect(rows: list[TransactionIn]):
    if len(rows) < MIN_ROWS:
        return []
    features = build_features(rows)
    model = IsolationForest(n_estimators=200, random_state=42)
    model.fit(features)
    scores = -model.score_samples(features)
    return [
        ScoreOut(id=r.id, score=round(float(s), 2), is_anomaly=bool(s >= SCORE_CUTOFF))
        for r, s in zip(rows, scores)
    ]