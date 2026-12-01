
import { db } from "./firebase.js";

import {
    collection,
    getDocs
} from "https://www.gstatic.com/firebasejs/10.12.2/firebase-firestore.js";

// load detection results from firebase
async function loadDetections() {
    try {
        const snapshot = await getDocs(collection(db, "aiDetections"));

        document.getElementById("totalDetections").textContent =
            snapshot.size;

        const table = document.getElementById("detectionTable");
        const message = document.getElementById("detectionMessage");

        snapshot.forEach(function(doc) {
            const detection = doc.data();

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
        });

        if (snapshot.empty) {
            message.textContent = "No AI detection records found yet.";
        }

    } catch (error) {
        console.error("Error loading detections:", error);
        document.getElementById("detectionMessage").textContent =
            "Could not load detection results.";
    }
}

loadDetections();
