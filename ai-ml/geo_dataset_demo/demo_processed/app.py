from pathlib import Path
import joblib
import pandas as pd
from fastapi import FastAPI
from pydantic import BaseModel, Field

MODEL_PATH = Path(__file__).with_name("pain_scale_model.joblib")
bundle = joblib.load(MODEL_PATH)
model = bundle["model"]
features = bundle["features"]

app = FastAPI(title="Pain Scale Demo")


class SensorValues(BaseModel):
    bvp: float = Field(..., allow_inf_nan=False)
    eda: float = Field(..., allow_inf_nan=False)
    x: float = Field(..., allow_inf_nan=False)
    y: float = Field(..., allow_inf_nan=False)
    z: float = Field(..., allow_inf_nan=False)
    temperature: float = Field(..., allow_inf_nan=False)


@app.get("/health")
def health():
    return {"status": "ok"}


@app.post("/predict")
def predict(values: SensorValues):
    row = pd.DataFrame(
        [[getattr(values, name) for name in features]],
        columns=features,
    )
    prediction = model.predict(row)[0]
    return {"pain_scale": int(prediction)}
