# Scam Shield Project Overview

This diagram summarizes the repository's major components and their current data flows. Separate lanes indicate prototypes that are not integrated with one another.

```mermaid
flowchart LR
    subgraph Android["Android mobile app"]
        direction LR
        Phone["Incoming call"] --> Screening["CallScreeningService"]
        User["App user"] --> UI["Jetpack Compose UI"]
        Screening --> Detector["Kotlin demo detector"]
        Detector --> Decision["Allow or block decision"]
        Decision --> Room["Room database (local)"]
        UI <--> Room
    end

    subgraph Training["Offline Python audio and ML pipeline"]
        direction LR
        Dataset["Labeled audio dataset"] --> Prep["Normalize audio, encode labels, extract features"]
        Prep --> Train["Train Logistic Regression and SVM"]
        Train --> Results["Evaluation results and saved models"]
    end

    subgraph ModelAPI["Standalone model API prototype"]
        direction LR
        WAV["WAV upload"] --> API["Flask prediction API"]
        API --> FeatureAPI["Extract 26 MFCC summary features"]
        FeatureAPI --> HF["Hugging Face hosted model"]
        HF --> Prediction["JSON prediction"]
    end

    subgraph Speech["Browser speech prototype"]
        direction LR
        Browser["Browser microphone"] --> Flask["Flask transcription server"]
        Flask --> GoogleSpeech["Google Cloud Speech-to-Text"]
        GoogleSpeech --> PhraseAnalysis["Suspicious-phrase analysis"]
        PhraseAnalysis --> SpeechResult["Transcript and risk result in browser"]
    end

    subgraph Batch["Transcript batch analysis"]
        direction LR
        Transcript["Saved transcript files"] --> BatchScript["Python transcript analyzer"]
        BatchScript --> CSV["Risk-results CSV"]
    end

    subgraph Admin["Admin website"]
        direction LR
        AdminUser["Administrator"] --> Website["Static HTML and JavaScript site"]
        Website --> Auth["Firebase Authentication"]
        Website --> Firestore["Cloud Firestore"]
        Firestore --> Dashboard["Users, reports, detections, and inbox"]
    end

```

The Android app currently stores data in Room and uses demonstration detection logic; it is not connected to the website's Firebase project or the standalone model API. The Python training pipeline, model API, browser speech prototype, transcript batch analyzer, and admin website are also separate components.
