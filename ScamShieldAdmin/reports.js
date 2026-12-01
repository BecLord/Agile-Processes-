
import { db } from "./firebase.js";

import {
    collection,
    getDocs
} from "https://www.gstatic.com/firebasejs/10.12.2/firebase-firestore.js";

async function loadReports() {
    try {
        const reportsSnapshot = await getDocs(collection(db, "scamReports"));

        document.getElementById("totalReports").textContent = reportsSnapshot.size;

        const reportsTable = document.getElementById("reportsTable");

        reportsSnapshot.forEach(function(doc) {
            const report = doc.data();

            reportsTable.innerHTML += `
                <tr>
                    <td>${report.phoneNumber || ""}</td>
                    <td>${report.scamType || ""}</td>
                    <td>${report.dateReported || ""}</td>
                    <td>${report.status || ""}</td>
                </tr>
            `;
        });

    } catch (error) {
        console.error("Error loading reports:", error);
        alert("Could not load scam reports.");
    }
}

loadReports();
