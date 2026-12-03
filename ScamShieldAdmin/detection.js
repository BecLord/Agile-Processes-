
import { db } from "./firebase.js";

import {
    collection,
    getDocs,
    addDoc
} from "https://www.gstatic.com/firebasejs/10.12.2/firebase-firestore.js";

// connect to the audio detection api
const API_URL = "http://127.0.0.1:8080/predict";

// load detection results from firebase
async function loadDetections() {
    try {
        const snapshot = await getDocs(collection(db, "aiDetections"));

        const table = document.getElementById("detectionTable");
        const message = document.getElementById("detectionMessage");

        document.getElementById("totalDetections").textContent =
            snapshot.size;

        // remove old rows before loading
        while (table.rows.length > 1) {
            table.deleteRow(1);
        }

        snapshot.forEach(function(doc) {
            const detection = doc.data();
            addDetectionRow(detection, table);
        });

        if (snapshot.empty) {
            message.textContent = "No AI detection records found yet.";
        } else {
            message.textContent = "";
        }

    } catch (error) {
        console.error("Error loading detections:", error);

        document.getElementById("detectionMessage").textContent =
            "Could not load detection results.";
    }
}

// add a detection to the results table
function addDetectionRow(detection, table) {
    const row = document.createElement("tr");

    const date = document.createElement("td");
    date.textContent = detection.dateDetected || "";

    const recording = document.createElement("td");
    recording.textContent = detection.recordingName || "";

    const model = document.createElement("td");
    model.textContent = detection.model || "";

    const result = document.createElement("td");
    result.textContent = detection.result || "";

    row.appendChild(date);
    row.appendChild(recording);
    row.appendChild(model);
    row.appendChild(result);

    table.appendChild(row);
}

// analyse the uploaded audio recording
document.getElementById("analyseButton").addEventListener("click", async function() {

    const fileInput = document.getElementById("audioFile");
    const message = document.getElementById("analysisMessage");
    const resultBox = document.getElementById("analysisResult");

    const file = fileInput.files[0];

    // check if a file was selected
    if (!file) {
        message.textContent = "Please select a WAV recording first.";
        resultBox.style.display = "none";
        return;
    }

    // check file type
    if (!file.name.toLowerCase().endsWith(".wav")) {
        message.textContent = "Please upload a WAV file.";
        resultBox.style.display = "none";
        return;
    }

    message.textContent = "Analysing recording... Please wait.";
    resultBox.style.display = "none";

    try {
        // send audio to the python api
        const formData = new FormData();
        formData.append("file", file);

        const response = await fetch(API_URL, {
            method: "POST",
            body: formData
        });

        const data = await response.json();

        if (!response.ok) {
            throw new Error(data.error || "Audio analysis failed.");
        }

        // calculate confidence for the predicted class
        const confidence = data.prediction === "AI-GENERATED"
            ? data.scam_percentage
            : 100 - data.scam_percentage;

        // display prediction
        document.getElementById("predictionResult").textContent =
            "Prediction: " + data.prediction;

        document.getElementById("predictionConfidence").textContent =
            "Prediction confidence: " + confidence + "%";

        resultBox.style.display = "block";
        message.textContent = "Recording analysed successfully!";

        // prepare detection record
        const detection = {
            dateDetected: new Date().toLocaleString(),
            recordingName: file.name,
            model: data.model,
            result: data.prediction,
            confidence: confidence
        };

        // save result to firebase
        await addDoc(collection(db, "aiDetections"), detection);

        // add new result to the table
        const table = document.getElementById("detectionTable");
        addDetectionRow(detection, table);

        // update total recordings
        const total = document.getElementById("totalDetections");
        total.textContent = Number(total.textContent) + 1;

        fileInput.value = "";

    } catch (error) {
        console.error("Detection error:", error);

        message.textContent =
            "Could not analyse recording. Check that the Python API is running.";
    }
});

// load existing detection history
loadDetections();
