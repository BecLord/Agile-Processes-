# Scam Shield - 10-Fold Cross-Validation
# Compare Logistic Regression and SVM specificity

from pathlib import Path
import numpy as np

from sklearn.model_selection import (
    train_test_split,
    StratifiedKFold,
    cross_val_score
)
from sklearn.pipeline import Pipeline
from sklearn.preprocessing import StandardScaler
from sklearn.linear_model import LogisticRegression
from sklearn.svm import SVC
from sklearn.metrics import accuracy_score, confusion_matrix, recall_score, make_scorer

# Step 1: Locate the original extracted features
project_folder = Path(__file__).resolve().parents[1]

feature_folder = project_folder.parent / "features" / "model_ready"

X = np.load(feature_folder / "X_features.npy")
y = np.load(feature_folder / "y_labels.npy")

print("SCAM SHIELD - MODEL EVALUATION")
print("Total recordings:", len(y))
print("Feature shape:", X.shape)

# Step 2: Use the same train/test split as our original models
X_train, X_test, y_train, y_test = train_test_split(
    X,
    y,
    test_size=0.20,
    random_state=42,
    stratify=y
)

print("Training recordings:", len(y_train))
print("Testing recordings:", len(y_test))

# Step 3: Define 10-fold cross-validation
cv = StratifiedKFold(
    n_splits=10,
    shuffle=True,
    random_state=42
)

# Human = 0, AI-generated = 1
# Specificity is recall for the human class (0)
specificity_scorer = make_scorer(
    recall_score,
    pos_label=0
)

# Step 4: Define both models
models = {
    "Logistic Regression": Pipeline([
        ("scaler", StandardScaler()),
        ("classifier", LogisticRegression(
            max_iter=1000,
            random_state=42
        ))
    ]),

    "SVM": Pipeline([
        ("scaler", StandardScaler()),
        ("classifier", SVC(
            kernel="rbf",
            C=1.0,
            gamma="scale"
        ))
    ])
}

# Step 5: Calculate specificity separately for each model
for name, model in models.items():

    print("\n" + "=" * 50)
    print(name.upper())
    print("=" * 50)

    scores = cross_val_score(
        model,
        X_train,
        y_train,
        cv=cv,
        scoring=specificity_scorer
    )

    print("\n10-Fold Specificity Results")

    for i, score in enumerate(scores, 1):
        print(f"Fold {i}: {score * 100:.2f}%")

    print(f"\nAVERAGE SPECIFICITY: {scores.mean() * 100:.2f}%")
    print(f"AVERAGE FPR: {(1 - scores.mean()) * 100:.2f}%")

    # Also demonstrate model training and testing
    model.fit(X_train, y_train)
    predictions = model.predict(X_test)

    print(f"\nHeld-out accuracy: {accuracy_score(y_test, predictions) * 100:.2f}%")
    print("Held-out confusion matrix:")
    print(confusion_matrix(y_test, predictions, labels=[0, 1]))

print("\nSCAM SHIELD - EVALUATION COMPLETED")