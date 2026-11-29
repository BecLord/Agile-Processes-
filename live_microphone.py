# Scam Shield - Agile Processes
# Live Microphone Transcription Prototype
# Capture audio in the browser and transcribe it using Google Cloud

from flask import Flask, request, jsonify, render_template_string
from google.cloud import speech
from scam_detector import analyse_transcription
import subprocess

app = Flask(__name__)

client = speech.SpeechClient()


# Step 1: Create the browser interface

HTML_PAGE = """
<!DOCTYPE html>
<html>
<head>
    <title>Scam Shield - Microphone Transcription</title>
</head>

<body style="font-family: Arial; text-align: center; padding: 40px;">

    <h1>Scam Shield</h1>

    <h2>Live Microphone Transcription Prototype</h2>

    <p>Click Start Recording, speak, then click Stop Recording.</p>

    <button onclick="startRecording()">Start Recording</button>

    <button onclick="stopRecording()">Stop Recording</button>

    <h3>Recognised Speech:</h3>

    <p id="result">No transcription yet.</p>

    <h3>Scam Detection Results:</h3>

    <p id="risk_level">Risk Level: Not analysed</p>
    <p id="risk_score">Risk Score: 0</p>
    <p id="detected_phrases">Detected Phrases: None</p>
    <p id="warning"></p>

    <script>

        let mediaRecorder;
        let audioChunks = [];
        let microphoneStream;

        async function startRecording() {

            try {

                microphoneStream =
                    await navigator.mediaDevices.getUserMedia({
                        audio: true
                    });

                audioChunks = [];

                mediaRecorder = new MediaRecorder(microphoneStream);

                mediaRecorder.ondataavailable = event => {
                    if (event.data.size > 0) {
                        audioChunks.push(event.data);
                    }
                };

                mediaRecorder.start();

                document.getElementById("result").innerText =
    data.transcription || data.error || "No speech recognised.";

if (response.ok) {
    document.getElementById("risk_level").innerText =
        "Risk Level: " + data.risk_level;

    document.getElementById("risk_score").innerText =
        "Risk Score: " + data.risk_score;

    document.getElementById("detected_phrases").innerText =
        "Detected Phrases: " +
        (data.detected_phrases.length
            ? data.detected_phrases.join(", ")
            : "None");

    const warning = document.getElementById("warning");

    if (data.risk_level === "HIGH") {
        warning.innerText =
            "WARNING: Possible scam indicators detected. Do not share sensitive information.";
        warning.style.color = "red";
    } else {
        warning.innerText =
            "No high-risk warning triggered. This does not guarantee the call is safe.";
        warning.style.color = "green";
    }
}

            } catch (error) {

                document.getElementById("result").innerText =
                    "Microphone error: " + error.message;
            }
        }


        async function stopRecording() {

            if (!mediaRecorder || mediaRecorder.state !== "recording") {
                return;
            }

            mediaRecorder.onstop = async () => {

                const audioBlob = new Blob(
                    audioChunks,
                    { type: mediaRecorder.mimeType }
                );

                microphoneStream.getTracks().forEach(
                    track => track.stop()
                );

                const formData = new FormData();

                formData.append(
                    "audio",
                    audioBlob,
                    "microphone_recording"
                );

                document.getElementById("result").innerText =
                    "Sending audio to Google Cloud...";

                try {

                    const response = await fetch("/transcribe", {
                        method: "POST",
                        body: formData
                    });

                    const data = await response.json();

document.getElementById("result").innerText =
    data.transcription || data.error || "No speech recognised.";

if (response.ok) {

    document.getElementById("risk_level").innerText =
        "Risk Level: " + data.risk_level;

    document.getElementById("risk_score").innerText =
        "Risk Score: " + data.risk_score;

    document.getElementById("detected_phrases").innerText =
        "Detected Phrases: " +
        (data.detected_phrases.length
            ? data.detected_phrases.join(", ")
            : "None");

    const warning = document.getElementById("warning");

    if (data.risk_level === "HIGH") {

        warning.innerText =
            "WARNING: Possible scam indicators detected. Do not share sensitive information.";

        warning.style.color = "red";

    } else {

        warning.innerText =
            "No high-risk warning triggered. This does not guarantee the call is safe.";

        warning.style.color = "green";
    }
}

                    document.getElementById("result").innerText =
                        data.transcription || data.error ||
                        "No speech recognised.";

                } catch (error) {

                    document.getElementById("result").innerText =
                        "Request failed: " + error.message;
                }
            };

            mediaRecorder.stop();
        }

    </script>

</body>
</html>
"""


# Step 2: Display the web page

@app.route("/")
def home():
    return render_template_string(HTML_PAGE)


# Step 3: Receive microphone audio

@app.route("/transcribe", methods=["POST"])
def transcribe():

    try:

        if "audio" not in request.files:
            return jsonify({"error": "No audio received"}), 400

        audio_file = request.files["audio"]

        audio_data = audio_file.read()

        if not audio_data:
            return jsonify({"error": "Audio recording is empty"}), 400

        # Step 4: Convert browser audio to 16 kHz mono PCM

        conversion = subprocess.run(
            [
                "ffmpeg",
                "-hide_banner",
                "-loglevel", "error",
                "-i", "pipe:0",
                "-ar", "16000",
                "-ac", "1",
                "-f", "s16le",
                "pipe:1"
            ],
            input=audio_data,
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
            check=True
        )

        # Step 5: Send audio to Google Cloud Speech-to-Text

        audio = speech.RecognitionAudio(
            content=conversion.stdout
        )

        config = speech.RecognitionConfig(
            encoding=speech.RecognitionConfig.AudioEncoding.LINEAR16,
            sample_rate_hertz=16000,
            language_code="en-US"
        )

        response = client.recognize(
            config=config,
            audio=audio
        )

        # Step 6: Combine recognised speech

        transcription = " ".join(
            result.alternatives[0].transcript
            for result in response.results
            if result.alternatives
        )



        risk_level, risk_score, detected_phrases = analyse_transcription(
        transcription
)

        print("\nSCAM SHIELD - MICROPHONE ANALYSIS")
        print("Recognised speech:", transcription)
        print("Risk Level:", risk_level)
        print("Risk Score:", risk_score)
        print("Detected phrases:", detected_phrases)


        # Step 7: Analyse recognised speech for scam indicators

        risk_level, risk_score, detected_phrases = analyse_transcription(
            transcription
        )

        print("\nSCAM SHIELD - MICROPHONE ANALYSIS")
        print("Recognised speech:", transcription)
        print("Risk Level:", risk_level)
        print("Risk Score:", risk_score)
        print("Detected phrases:", detected_phrases)

        # Step 8: Return transcription and scam analysis to browser

        return jsonify({
            "transcription": transcription,
            "risk_level": risk_level,
            "risk_score": risk_score,
            "detected_phrases": detected_phrases
        })

    except Exception as error:

        print("Transcription error:", error)

        return jsonify({
            "error": str(error)
        }), 500


# Step 7: Start the web application

if __name__ == "__main__":

    app.run(
        host="0.0.0.0",
        port=8080,
        debug=False
    )