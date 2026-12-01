
import { auth } from "./firebase.js";

import {
    sendPasswordResetEmail
} from "https://www.gstatic.com/firebasejs/10.12.2/firebase-auth.js";

const resetForm = document.getElementById("resetForm");

resetForm.addEventListener("submit", async function(event) {
    event.preventDefault();

    const email = document.getElementById("email").value;
    const message = document.getElementById("resetMessage");

    try {
        await sendPasswordResetEmail(auth, email);

        message.innerText = "Password reset email sent! Check your inbox.";
        message.style.color = "green";

    } catch (error) {
        message.innerText = "Could not send reset email. Check the email address.";
        message.style.color = "red";
    }
});
