import { db } from "./firebase.js";

import {
    collection,
    getDocs
} from "https://www.gstatic.com/firebasejs/10.12.2/firebase-firestore.js";

// get dashboard numbers
async function loadDashboard() {
    try {
        const usersSnapshot = await getDocs(collection(db, "users"));
        const reportsSnapshot = await getDocs(collection(db, "scamReports"));
        const detectionsSnapshot = await getDocs(collection(db, "aiDetections"));

        // update total users
        document.getElementById("totalUsers").textContent = usersSnapshot.size;

        // update scam reports
        document.getElementById("totalReports").textContent = reportsSnapshot.size;


        document.getElementById("totalDetections").textContent = detectionsSnapshot.size;

        // display recent reports
        const reportsTable = document.getElementById("reportsTable");

        reportsTable.innerHTML = `
            <tr>
                <th>Phone Number</th>
                <th>Report Type</th>
                <th>Status</th>
            </tr>
        `;

        reportsSnapshot.forEach(function(doc) {
            const report = doc.data();

            reportsTable.innerHTML += `
                <tr>
                    <td>${report.phoneNumber || ""}</td>
                    <td>${report.scamType || ""}</td>
                    <td>${report.status || ""}</td>
                </tr>
            `;
        });

    } catch (error) {
        console.error("Error loading dashboard:", error);
        alert("Could not load dashboard data.");
    }
}

loadDashboard();