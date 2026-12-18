# Personal Loan Approval Predictor

An end-to-end machine learning project: a Logistic Regression model predicts whether a personal loan would be approved, a FastAPI backend serves it, and an Android app (Kotlin, Jetpack Compose) lets a user enter details and see the result.

```
Android app  --JSON over HTTP-->  FastAPI  -->  scaler + Logistic Regression  -->  Approved / Rejected + probability
```

![Roadmap](personal_loan_approval_predictor_roadmap.png)

## Screenshots

<p align="center">
  <img src="Screenshot_2026-11-24-12-36-09-51_4efa0658da583e22e5f70af241dc2201.jpg" width="200">
  &nbsp;&nbsp;&nbsp;
  <img src="Screenshot_2026-11-24-12-36-33-18_4efa0658da583e22e5f70af241dc2201.jpg" width="200">
</p>

## Repository layout

| Folder | What it contains |
|---|---|
| `dataset/` | Kaggle loan approval CSV (4,269 rows) |
| `loan_approval.ipynb` | EDA, preprocessing, training, evaluation, saving the model |
| `loan_api/` | FastAPI backend and the saved model files in `models/` |
| `LoanPredictionApp/` | Android Studio project |

## 1. Model

- Dataset: [Loan Approval Prediction Dataset](https://www.kaggle.com/datasets/architsharma01/loan-approval-prediction-dataset) on Kaggle (see the dataset page for its license).
- Preprocessing: dropped `loan_id`, label-encoded `education`, `self_employed` and `loan_status`, scaled features with `StandardScaler`.
- Model: `LogisticRegression(class_weight='balanced')`, 80/20 stratified split.
- Results on the test set: accuracy 93.6%, ROC-AUC 0.975.
- Main finding: CIBIL score is by far the strongest predictor (correlation 0.77 with approval). Income, education, self-employment and assets have almost no effect.

## 2. Run the API

```bash
cd loan_api
pip install -r requirements.txt
uvicorn main:app --reload --host 0.0.0.0 --port 8000
```

Run it from inside `loan_api/`, because the model files are loaded with relative paths. Interactive docs are at `http://localhost:8000/docs`.

The model files were saved with scikit-learn 1.7.2, so keep that version.

Example request:

```bash
curl -X POST http://localhost:8000/predict \
  -H "Content-Type: application/json" \
  -d '{
    "no_of_dependents": 2,
    "education": "Graduate",
    "self_employed": "No",
    "income_annum": 5000000,
    "loan_amount": 15000000,
    "loan_term": 12,
    "cibil_score": 700,
    "residential_assets_value": 2400000,
    "commercial_assets_value": 1700000,
    "luxury_assets_value": 14400000,
    "bank_asset_value": 4500000
  }'
```

Response:

```json
{ "loan_status": "Approved", "approval_probability": 0.9719 }
```

`approval_probability` is always the probability of Approved. With the same input and CIBIL 400, the API returns Rejected with a probability of about 0.02.

`education` must be exactly `"Graduate"` or `"Not Graduate"`, and `self_employed` exactly `"Yes"` or `"No"`.

## 3. Run the Android app

1. Open `LoanPredictionApp/` in Android Studio.
2. Set the backend address in `app/src/main/java/com/example/loanpredictionapp/data/ApiConfig.kt`:
   - Emulator: `http://10.0.2.2:8000/`
   - Real phone: `http://<your-computer-ip>:8000/` (phone and computer on the same network)
3. Start the API with `--host 0.0.0.0`, and allow port 8000 through your firewall if needed.
4. Run the app.

The app is built with Jetpack Compose and Retrofit, using a ViewModel and a data / domain / ui layering. The form validates inputs against the ranges seen in the training data before calling the API.

## Limitations

- The dataset appears synthetic: apart from CIBIL score, features barely affect the outcome, which real lending data would not show. This is a learning project, not a credit-risk model.
- Results are model estimates, not bank decisions.
- Development-only settings: plain HTTP (`usesCleartextTraffic`), CORS open to all origins, no authentication or rate limiting.

## Possible next steps

- Compare against tree-based models and use cross-validation.
- Show which inputs drove each prediction.
- Deploy the API with HTTPS.
