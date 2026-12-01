
import { db } from "./firebase.js";

import {
    collection,
    getDocs,
    doc,
    updateDoc
} from "https://www.gstatic.com/firebasejs/10.12.2/firebase-firestore.js";

let selectedMessage = null;

// load messages from firestore
async function loadMessages() {
    try {
        const messagesSnapshot = await getDocs(collection(db, "messages"));

        const messagesList = document.getElementById("messagesList");
        messagesList.innerHTML = "";

        messagesSnapshot.forEach(function(messageDoc) {
            const message = messageDoc.data();

            messagesList.innerHTML += `
                <div class="message">
                    <h4>${message.userName || "Unknown User"}</h4>
                    <p>${message.message || ""}</p>
                    <button class="viewMessage" data-id="${messageDoc.id}">
                        View Message
                    </button>
                </div>
            `;
        });

        document.querySelectorAll(".viewMessage").forEach(function(button) {
            button.addEventListener("click", function() {
                openMessage(button.dataset.id, messagesSnapshot);
            });
        });

        if (messagesSnapshot.empty) {
            messagesList.innerHTML = "<p>No messages found.</p>";
        }

    } catch (error) {
        console.error("Error loading messages:", error);
        document.getElementById("messagesList").innerText =
            "Could not load messages.";
    }
}

// open a message
function openMessage(id, messagesSnapshot) {
    selectedMessage = id;

    const messageDoc = messagesSnapshot.docs.find(function(item) {
        return item.id === id;
    });

    const message = messageDoc.data();

    document.getElementById("conversation").style.display = "block";
    document.getElementById("userMessage").innerText = message.message || "";
    document.getElementById("savedReply").innerText = message.reply || "No reply yet.";
    document.getElementById("reply").value = "";
    document.getElementById("replyMessage").innerText = "";
}

// save admin reply
async function sendReply() {
    const reply = document.getElementById("reply").value.trim();

    if (reply === "") {
        alert("Please write a reply first.");
        return;
    }

    if (!selectedMessage) {
        alert("Please select a message first.");
        return;
    }

    try {
        await updateDoc(doc(db, "messages", selectedMessage), {
            reply: reply,
            status: "Replied"
        });

        document.getElementById("savedReply").innerText = reply;
        document.getElementById("reply").value = "";
        document.getElementById("replyMessage").innerText = "Reply saved successfully!";

    } catch (error) {
        console.error("Error saving reply:", error);
        alert("Could not save reply.");
    }
}

document.getElementById("sendReply").addEventListener("click", sendReply);

loadMessages();
