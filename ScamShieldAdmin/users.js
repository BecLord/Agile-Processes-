
import { db } from "./firebase.js";

import {
    collection,
    getDocs
} from "https://www.gstatic.com/firebasejs/10.12.2/firebase-firestore.js";

async function loadUsers() {
    try {
        const usersSnapshot = await getDocs(collection(db, "users"));

        document.getElementById("totalUsers").textContent = usersSnapshot.size;

        const usersTable = document.getElementById("usersTable");

        usersSnapshot.forEach(function(doc) {
            const user = doc.data();

            usersTable.innerHTML += `
                <tr>
                    <td>${doc.id}</td>
                    <td>${user.name || ""}</td>
                    <td>${user.email || ""}</td>
                    <td>${user.status || ""}</td>
                </tr>
            `;
        });

    } catch (error) {
        console.error("Error loading users:", error);
        alert("Could not load users.");
    }
}

loadUsers();
