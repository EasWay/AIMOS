const path = require('path');
// Load environment variables from the workspace root .env or local /server/.env
require('dotenv').config({ path: path.resolve(__dirname, '../.env') });
require('dotenv').config();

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
  const processedReflections = new Set();
  let initLoad = { tasks: true, questions: true, sessions: true, reflections: true };

  // Pre-load existing keys to prevent blasting notifications on server start
  db.ref('tasks').once('value', (snap) => {
    snap.forEach(c => { processedTasks.add(c.key); });
    initLoad.tasks = false;
    console.log(`[VERBOSE] Loaded ${processedTasks.size} existing tasks. Listening for new tasks...`);
  });

  db.ref('questions').once('value', (snap) => {
    snap.forEach(c => { processedQuestions.add(c.key); });
    initLoad.questions = false;
    console.log(`[VERBOSE] Loaded ${processedQuestions.size} existing questions. Listening for new questions...`);
  });

  db.ref('mentor_sessions').once('value', (snap) => {
    snap.forEach(c => { processedSessions.add(c.key); });
    initLoad.sessions = false;
    console.log(`[VERBOSE] Loaded ${processedSessions.size} existing sessions. Listening for new sessions...`);
  });

  db.ref('reflections').once('value', (snap) => {
    snap.forEach(c => { processedReflections.add(c.key); });
    initLoad.reflections = false;
    console.log(`[VERBOSE] Loaded ${processedReflections.size} existing reflections. Listening for new reflections...`);
  });

  // 1. Listen for new Tasks
  db.ref('tasks').on('child_added', (snapshot) => {
    if (initLoad.tasks) return;
    if (!processedTasks.has(snapshot.key)) {
      processedTasks.add(snapshot.key);
      const task = snapshot.val();
      console.log("[VERBOSE] New task added:", JSON.stringify(task));
      const isTutor = task.authorEmail === "godfredfokuo199@gmail.com";
      const notifTitle = isTutor ? "Godfred assigned a task" : "New personal task";
      const notifMessage = isTutor 
        ? `Godfred added a new task to your routine: ${task.title || 'Untitled'}` 
        : `Excel added a new study task: ${task.title || 'Untitled'}`;
      sendNotificationToOtherUser(task.authorEmail, notifTitle, notifMessage);
    }
  });

  // Listen for Task completion toggle
  db.ref('tasks').on('child_changed', (snapshot) => {
    if (initLoad.tasks) return;
    const task = snapshot.val();
    console.log("[VERBOSE] Task changed:", JSON.stringify(task));
    const completedState = task.completed === true;
    const lastUpdatedBy = task.lastUpdatedBy || task.authorEmail;
    const title = completedState ? "Task Completed!" : "Task Reopened";
    
    const isTutor = lastUpdatedBy === "godfredfokuo199@gmail.com";
    const authorText = isTutor ? "Godfred" : "Excel";
    const actionText = completedState ? "completed" : "reopened";
    const notifMessage = (completedState && !isTutor) 
      ? `Excel crushed it! She completed: '${task.title || 'Untitled'}'.` 
      : `${authorText} ${actionText} '${task.title || 'Untitled'}'.`;
      
    sendNotificationToOtherUser(lastUpdatedBy, title, notifMessage);
  });

  // 2. Listen for new Questions
  db.ref('questions').on('child_added', (snapshot) => {
    if (initLoad.questions) return;
    if (!processedQuestions.has(snapshot.key)) {
      processedQuestions.add(snapshot.key);
      const question = snapshot.val();
      console.log("[VERBOSE] New question added:", JSON.stringify(question));
      const isTutor = question.authorEmail === "godfredfokuo199@gmail.com";
      const notifTitle = "New Question Logged";
      const notifMessage = isTutor 
        ? `Godfred highlighted a question for ${question.course || 'a course'}. Check it before our meeting.` 
        : `Excel logged a blocker for ${question.course || 'a course'}. Queue updated.`;
      sendNotificationToOtherUser(question.authorEmail, notifTitle, notifMessage);
    }
  });

  // Listen for Answered Questions
  db.ref('questions').on('child_changed', (snapshot) => {
    if (initLoad.questions) return;
    const question = snapshot.val();
    console.log("[VERBOSE] Question changed:", JSON.stringify(question));
    if (question.status === 'Answered') {
      const lastUpdatedBy = question.lastUpdatedBy || "godfredfokuo199@gmail.com";
      const isTutor = lastUpdatedBy === "godfredfokuo199@gmail.com";
      const notifTitle = "Feedback Loop Updated";
      const notifMessage = isTutor 
        ? `Godfred provided detailed feedback for your ${question.course || 'a course'} question. Dive in!` 
        : `Excel added notes to the ${question.course || 'a course'} question.`;
      sendNotificationToOtherUser(lastUpdatedBy, notifTitle, notifMessage);
    }
  });

  // 3. Listen for new Mentor Sessions
  db.ref('mentor_sessions').on('child_added', (snapshot) => {
    if (initLoad.sessions) return;
    if (!processedSessions.has(snapshot.key)) {
       processedSessions.add(snapshot.key);
       const session = snapshot.val();
       console.log("[VERBOSE] New session added:", JSON.stringify(session));
       const isTutor = session.authorEmail === "godfredfokuo199@gmail.com";
       const notifTitle = "Tutorship Loop Updated";
       const formattedDate = session.nextSessionDate || 'soon';
       const notifMessage = isTutor 
         ? `Godfred scheduled a meeting with you for ${formattedDate}. Check it out.` 
         : `Excel scheduled a meeting for ${formattedDate}. Check it out.`;
       sendNotificationToOtherUser(session.authorEmail, notifTitle, notifMessage);
     }
  });

  // 4. Listen for new Reflections
  db.ref('reflections').on('child_added', (snapshot) => {
    if (initLoad.reflections) return;
    if (!processedReflections.has(snapshot.key)) {
      processedReflections.add(snapshot.key);
      const reflection = snapshot.val();
      console.log("[VERBOSE] New reflection added:", JSON.stringify(reflection));
      const isTutor = reflection.authorEmail === "godfredfokuo199@gmail.com";
      const notifTitle = "Journal Logged";
      const notifMessage = isTutor 
        ? "Godfred dropped some thoughts in the journal." 
        : "Excel poured her thoughts into today's journal. Streak maintained!";
      sendNotificationToOtherUser(reflection.authorEmail, notifTitle, notifMessage);
    }
  });

  async function sendNotificationToOtherUser(senderEmail, title, body) {
    try {
      if (!senderEmail) {
        console.log("[VERBOSE] No senderEmail provided. Sending to all users as a fallback.");
        await sendNotificationToAll(title, body);
        return;
      }
      const cleanSender = senderEmail.trim().toLowerCase();
      let recipientEmail = "";
      if (cleanSender === "godfredfokuo199@gmail.com") {
        recipientEmail = "exceltrineabenantewusu@gmail.com";
      } else if (cleanSender === "exceltrineabenantewusu@gmail.com") {
        recipientEmail = "godfredfokuo199@gmail.com";
      } else {
        console.log(`[VERBOSE] Unknown sender email: ${senderEmail}. Sending to all users as a fallback.`);
        await sendNotificationToAll(title, body);
        return;
      }

      console.log(`[VERBOSE] Sender: ${cleanSender}, Determined Recipient: ${recipientEmail}`);

      const base64Recipient = Buffer.from(recipientEmail).toString('base64');
      const userSnapshot = await db.ref(`users/${base64Recipient}`).once('value');
      const userData = userSnapshot.val();
      if (!userData || !userData.fcmToken) {
        console.log(`[VERBOSE] Target FCM token not found for ${recipientEmail} under base64 key ${base64Recipient}. Sending to all users as fallback.`);
        
        // Log all user keys to help debugging
        const allUsersSnapshot = await db.ref('users').once('value');
        console.log("[VERBOSE] Current user database state:", JSON.stringify(allUsersSnapshot.val()));
        
        await sendNotificationToAll(title, body);
        return;
      }

      const message = {
        notification: { title, body },
        token: userData.fcmToken,
        android: {
          priority: "high",
          notification: {
            sound: "default",
            channelId: "aimos_channel_id"
          }
        },
        data: {
          title: title,
          body: body
        }
      };

      const response = await admin.messaging().send(message);
      console.log(`[VERBOSE] Notification successfully sent to recipient ${recipientEmail} with response ID:`, response);
    } catch (error) {
      console.error("[VERBOSE] Error in sendNotificationToOtherUser:", error);
    }
  }

  async function sendNotificationToAll(title, body) {
    try {
      const usersSnapshot = await db.ref('users').once('value');
      const users = usersSnapshot.val();
      if (!users) {
        console.log("[VERBOSE] No users found in database.");
        return;
      }

      const tokens = [];
      for (const key in users) {
         if (users[key].fcmToken) {
           tokens.push(users[key].fcmToken);
         }
      }

      if (tokens.length === 0) {
         console.log("[VERBOSE] No FCM tokens found in database. Skipping fallback notification.");
         return;
      }

      const message = {
        notification: { title, body },
        tokens: tokens,
        android: {
          priority: "high",
          notification: {
            sound: "default",
            channelId: "aimos_channel_id"
          }
        },
        data: {
          title: title,
          body: body
        }
      };

      const response = await admin.messaging().sendEachForMulticast(message);
      console.log(`[VERBOSE] Fallback Notification sent: "${title}" - ${response.successCount} successful, ${response.failureCount} failed.`);
    } catch (error) {
      console.error("[VERBOSE] Error sending fallback notification: ", error);
    }
  }
}

app.listen(port, () => {
  console.log(`Notification Server listening on port ${port}`);
});
