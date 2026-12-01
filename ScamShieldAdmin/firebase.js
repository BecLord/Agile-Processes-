
import { initializeApp } from "https://www.gstatic.com/firebasejs/10.12.2/firebase-app.js";
import { getAuth } from "https://www.gstatic.com/firebasejs/10.12.2/firebase-auth.js";
import { getFirestore } from "https://www.gstatic.com/firebasejs/10.12.2/firebase-firestore.js";

const firebaseConfig = {
    apiKey: "AIzaSyBhU2thf0wEQqqSkSVUPA7TSdUnHQnozkE",
    authDomain: "scam-shield-b10b6.firebaseapp.com",
    projectId: "scam-shield-b10b6",
    storageBucket: "scam-shield-b10b6.firebasestorage.app",
    messagingSenderId: "426220874290",
    appId: "1:426220874290:web:113eb1a7f60c9cc7772a2b"
};

// initialize firebase
const app = initializeApp(firebaseConfig);

// initialize authentication and database
const auth = getAuth(app);
const db = getFirestore(app);

export { app, auth, db };
