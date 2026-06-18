# Aimos Notification Server

This is a lightweight Node.js/Express server that listens to your Firebase Realtime Database and sends Firebase Cloud Messaging (FCM) push notifications when data changes (e.g., new tasks, questions, or mentor sessions).

## How to deploy to Render

1.  Commit this `.zip` to your GitHub repository (or whichever source control you use), or simply commit this `server` directory.
2.  Go to [Render Dashboard](https://dashboard.render.com/).
3.  Click **New** -> **Web Service**.
4.  Connect your GitHub repository.
5.  Set the **Root Directory** to `server`.
6.  Set the **Build Command** to `npm install`.
7.  Set the **Start Command** to `npm start`.

### 🔑 Environment Variables required on Render:

You **MUST** set the `FIREBASE_SERVICE_ACCOUNT_BASE64` environment variable for the server to authenticate securely with Firebase.

**How to get it:**

1.  Go to your [Firebase Console](https://console.firebase.google.com/).
2.  Click the gear icon (Project Settings) -> **Service accounts** tab.
3.  Click **Generate new private key** (this downloads a raw JSON file containing your credentials).
4.  Because supplying raw JSON in environment variables sometimes breaks format, you need to Base64 encode the contents of this JSON file.
    *   **On Mac/Linux terminal:** `cat YourFile.json | base64 | pbcopy` (this puts it on your clipboard)
    *   **Or use a secure online base64 encoder:** Just paste the content of the JSON file and copy the base64 string.
5.  In Render, go to your Web Service -> **Environment**, and add a new environment variable:
    *   **Key:** `FIREBASE_SERVICE_ACCOUNT_BASE64`
    *   **Value:** *(paste the base64 string here)*

And you're done! Render will automatically deploy the server, start up Express, pass the health checks, initialize the Firebase Admin SDK, and start listening to your Realtime Database. Any changes made on your Android app will reliably blast out notifications to your collected FCM tokens.
