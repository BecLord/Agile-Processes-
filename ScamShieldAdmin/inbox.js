
import { db } from "./firebase.js";

import {
    collection,
    getDocs,
    doc,
    updateDoc,
    arrayUnion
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

            const messageDiv = document.createElement("div");
            messageDiv.className = "message";

            const heading = document.createElement("h4");
            heading.innerText = message.userName || "Unknown User";

            const paragraph = document.createElement("p");
            paragraph.innerText = message.message || "";

            const button = document.createElement("button");
            button.innerText = "View Conversation";
            button.addEventListener("click", function() {
                openMessage(messageDoc.id);
            });

            messageDiv.appendChild(heading);
            messageDiv.appendChild(paragraph);
            messageDiv.appendChild(button);

            messagesList.appendChild(messageDiv);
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

// open selected conversation
async function openMessage(id) {
    selectedMessage = id;

    try {
        const messagesSnapshot = await getDocs(collection(db, "messages"));

        const messageDoc = messagesSnapshot.docs.find(function(item) {
            return item.id === id;
        });

        if (!messageDoc) {
            alert("Message not found.");
            return;
        }

        const message = messageDoc.data();

        document.getElementById("conversation").style.display = "block";

        document.getElementById("userMessage").innerText =
            message.message || "";

        document.getElementById("reply").value = "";
        document.getElementById("replyMessage").innerText = "";

        displayReplies(message.replies || []);

    } catch (error) {
        console.error("Error opening conversation:", error);
    }
}

// display all admin replies
function displayReplies(replies) {
    const savedReply = document.getElementById("savedReply");

    savedReply.innerHTML = "";

    if (!replies || replies.length === 0) {
        savedReply.innerText = "No replies yet.";
        return;
    }

    replies.forEach(function(reply) {
        const paragraph = document.createElement("p");

        if (typeof reply === "string") {
            paragraph.innerText = reply;
        } else {
            paragraph.innerText = reply.message || "Reply unavailable.";
        }

        savedReply.appendChild(paragraph);
    });
}

// send a new admin reply
async function sendReply() {
    const reply = document.getElementById("reply").value.trim();

    if (reply === "") {
        alert("Please write a reply first.");
        return;
    }

    if (!selectedMessage) {
        alert("Please select a conversation first.");
        return;
    }

    try {
        await updateDoc(doc(db, "messages", selectedMessage), {
            replies: arrayUnion({
                message: reply,
                date: new Date().toISOString()
            }),
            status: "Replied"
        });

        document.getElementById("reply").value = "";

        document.getElementById("replyMessage").innerText =
            "Reply sent successfully!";

        // reload conversation to display saved replies
        await openMessage(selectedMessage);

        document.getElementById("replyMessage").innerText =
            "Reply sent successfully!";

    } catch (error) {
        console.error("Error saving reply:", error);
        alert("Could not save reply.");
    }
}

// send reply button
document.getElementById("sendReply").addEventListener("click", sendReply);

// load inbox when page opens
loadMessages();
