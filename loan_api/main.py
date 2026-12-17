from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field
import joblib
import numpy as np

app = FastAPI(title="Loan Approval Predictor API")
from fastapi.middleware.cors import CORSMiddleware

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# Load model artifacts once at startup
model = joblib.load("models/loan_model.pkl")
scaler = joblib.load("models/scaler.pkl")
le_education = joblib.load("models/le_education.pkl")
le_self_employed = joblib.load("models/le_self_employed.pkl")
le_status = joblib.load("models/le_status.pkl")


class LoanApplication(BaseModel):
    no_of_dependents: int = Field(..., ge=0, le=10, example=2)
    education: str = Field(..., example="Graduate")          # "Graduate" or "Not Graduate"
    self_employed: str = Field(..., example="No")            # "Yes" or "No"
    income_annum: float = Field(..., gt=0, example=5000000)
    loan_amount: float = Field(..., gt=0, example=15000000)
    loan_term: int = Field(..., gt=0, example=12)
    cibil_score: int = Field(..., ge=300, le=900, example=700)
    residential_assets_value: float = Field(..., ge=0, example=2400000)
    commercial_assets_value: float = Field(..., ge=0, example=1700000)
    luxury_assets_value: float = Field(..., ge=0, example=14400000)
    bank_asset_value: float = Field(..., ge=0, example=4500000)


class PredictionResponse(BaseModel):
    loan_status: str
    approval_probability: float


@app.get("/")
def root():
    return {"message": "Loan Approval Predictor API is running"}


@app.post("/predict", response_model=PredictionResponse)
def predict(application: LoanApplication):
    try:
        # Encode categorical fields using the SAME encoders from training
        education_enc = le_education.transform([application.education])[0]
        self_employed_enc = le_self_employed.transform([application.self_employed])[0]
    except ValueError as e:
        raise HTTPException(status_code=400, detail=f"Invalid category value: {e}")

    # Build feature array in the EXACT order used during training
    features = np.array([[
        application.no_of_dependents,
        education_enc,
        self_employed_enc,
        application.income_annum,
        application.loan_amount,
        application.loan_term,
        application.cibil_score,
        application.residential_assets_value,
        application.commercial_assets_value,
        application.luxury_assets_value,
        application.bank_asset_value
    ]])

    # Scale using the SAME scaler from training
    features_scaled = scaler.transform(features)

    # Predict
    pred_encoded = model.predict(features_scaled)[0]
    pred_proba = model.predict_proba(features_scaled)[0]

    # Decode prediction back to "Approved"/"Rejected"
    pred_label = le_status.inverse_transform([pred_encoded])[0]

    # Probability of "Approved" class specifically
    approved_class_index = list(le_status.classes_).index("Approved")
    approval_prob = float(pred_proba[approved_class_index])

    return PredictionResponse(
        loan_status=pred_label,
        approval_probability=round(approval_prob, 4)
    )
