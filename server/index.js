const admin = require('firebase-admin');
const express = require('express');

// To use this, generate a new private key from Firebase Console -> Project Settings -> Service Accounts
// Then base64 encode the JSON file and set it as an environment variable in Render:
// FIREBASE_SERVICE_ACCOUNT_BASE64
const serviceAccountBase64 = process.env.FIREBASE_SERVICE_ACCOUNT_BASE64;
const databaseURL = "https://aimos-138c0-default-rtdb.firebaseio.com";

// Setup Express for Render health checks (Render web services require binding to a port)
const app = express();
const port = process.env.PORT || 3000;

app.get('/', (req, res) => {
  res.send("Aimos Notification Server is running!");
});

if (!serviceAccountBase64) {
  console.warn("⚠️ Missing FIREBASE_SERVICE_ACCOUNT_BASE64 environment variable.");
  console.warn("Server is starting, but Firebase Admin is NOT initialized. Notifications will not be sent.");
} else {
  try {
    const serviceAccountInfo = JSON.parse(Buffer.from(serviceAccountBase64, 'base64').toString('utf8'));
    admin.initializeApp({
      credential: admin.credential.cert(serviceAccountInfo),
      databaseURL: databaseURL
    });
    console.log("✅ Firebase Admin initialized successfully.");
    setupListeners();
  } catch (error) {
    console.error("❌ Error initializing Firebase Admin:", error);
  }
}

// Function to set up realtime database listeners safely
function setupListeners() {
  const db = admin.database();
  
  const processedTasks = new Set();
  const processedQuestions = new Set();
  const processedSessions = new Set();
  let initLoad = { tasks: true, questions: true, sessions: true };

  // Pre-load existing keys to prevent blasting notifications on server start
  db.ref('tasks').once('value', (snap) => {
    snap.forEach(c => { processedTasks.add(c.key); });
    initLoad.tasks = false;
    console.log(`Loaded ${processedTasks.size} existing tasks. Listening for new tasks...`);
  });

  db.ref('questions').once('value', (snap) => {
    snap.forEach(c => { processedQuestions.add(c.key); });
    initLoad.questions = false;
    console.log(`Loaded ${processedQuestions.size} existing questions. Listening for new questions...`);
  });

  db.ref('mentor_sessions').once('value', (snap) => {
    snap.forEach(c => { processedSessions.add(c.key); });
    initLoad.sessions = false;
    console.log(`Loaded ${processedSessions.size} existing sessions. Listening for new sessions...`);
  });

  // 1. Listen for new Tasks
  db.ref('tasks').on('child_added', (snapshot) => {
    if (initLoad.tasks) return;
    if (!processedTasks.has(snapshot.key)) {
      processedTasks.add(snapshot.key);
      const task = snapshot.val();
      sendNotificationToAll("New Task Added", `A new task was created: ${task.title || 'Untitled'}`);
    }
  });

  // Listen for Task completion toggle
  db.ref('tasks').on('child_changed', (snapshot) => {
    if (initLoad.tasks) return;
    const task = snapshot.val();
    if (task.completed === true) {
       sendNotificationToAll("Task Completed!", `Task '${task.title}' was marked as completed.`);
    }
  });

  // 2. Listen for new Questions
  db.ref('questions').on('child_added', (snapshot) => {
    if (initLoad.questions) return;
    if (!processedQuestions.has(snapshot.key)) {
      processedQuestions.add(snapshot.key);
      const question = snapshot.val();
      sendNotificationToAll("New Block Logged", `A new question/blocker was added for ${question.course || 'a course'}.`);
    }
  });

  // Listen for Answered Questions
  db.ref('questions').on('child_changed', (snapshot) => {
    if (initLoad.questions) return;
    const question = snapshot.val();
    if (question.status === 'Answered') {
      sendNotificationToAll("Feedback Loop Updated", `Question answered: ${question.answer?.substring(0, 50)}...`);
    }
  });

  // 3. Listen for new Mentor Sessions
  db.ref('mentor_sessions').on('child_added', (snapshot) => {
    if (initLoad.sessions) return;
    if (!processedSessions.has(snapshot.key)) {
       processedSessions.add(snapshot.key);
       const session = snapshot.val();
       sendNotificationToAll("Tutorship Loop Updated", `New session scheduled for ${session.nextSessionDate || 'soon'}.`);
    }
  });

  async function sendNotificationToAll(title, body) {
    try {
      const usersSnapshot = await db.ref('users').once('value');
      const users = usersSnapshot.val();
      if (!users) return;

      const tokens = [];
      for (const key in users) {
         if (users[key].fcmToken) {
           tokens.push(users[key].fcmToken);
         }
      }

      if (tokens.length === 0) {
         console.log("No FCM tokens found in database. Skipping notification.");
         return;
      }

      const message = {
        notification: { title, body },
        tokens: tokens,
      };

      const response = await admin.messaging().sendEachForMulticast(message);
      console.log(`Notification sent: "${title}" - ${response.successCount} successful, ${response.failureCount} failed.`);
    } catch (error) {
      console.error("Error sending multicase notification: ", error);
    }
  }
}

app.listen(port, () => {
  console.log(`Notification Server listening on port ${port}`);
});
