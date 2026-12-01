
import { auth } from "./firebase.js";

import {
    onAuthStateChanged,
    signOut
} from "https://www.gstatic.com/firebasejs/10.12.2/firebase-auth.js";

// check if admin is logged in
onAuthStateChanged(auth, function(user) {
    if (!user) {
        window.location.href = "login.html";
    }
});

// log out admin
const logoutLink = document.getElementById("logoutLink");

if (logoutLink) {
    logoutLink.addEventListener("click", async function(event) {
        event.preventDefault();

        try {
            await signOut(auth);
            window.location.href = "login.html";
        } catch (error) {
            alert("Could not log out. Please try again.");
        }
    });
}
