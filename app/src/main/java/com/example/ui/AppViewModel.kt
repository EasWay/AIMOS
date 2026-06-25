package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AimosDatabase.getDatabase(application)
    private val dao = db.aimosDao()

    val tasks = kotlinx.coroutines.flow.MutableStateFlow<List<Task>>(emptyList())
    val courses = kotlinx.coroutines.flow.MutableStateFlow<List<Course>>(emptyList())
    val allRoutine = kotlinx.coroutines.flow.MutableStateFlow<List<AcademicClass>>(emptyList())
    
    val questions = kotlinx.coroutines.flow.MutableStateFlow<List<Question>>(emptyList())
    val reflections = kotlinx.coroutines.flow.MutableStateFlow<List<Reflection>>(emptyList())
    val latestSession = kotlinx.coroutines.flow.MutableStateFlow<MentorSession?>(null)

    val isLoading = kotlinx.coroutines.flow.MutableStateFlow(true)

    private val firebaseDatabase by lazy {
        val db = com.google.firebase.database.FirebaseDatabase.getInstance()
        try { db.setPersistenceEnabled(true) } catch (e: Exception) {}
        db
    }
    private val questionsRef by lazy { firebaseDatabase.getReference("questions") }
    private val sessionsRef by lazy { firebaseDatabase.getReference("mentor_sessions") }
    private val tasksRef by lazy { firebaseDatabase.getReference("tasks") }
    private val coursesRef by lazy { firebaseDatabase.getReference("courses") }
    private val classesRef by lazy { firebaseDatabase.getReference("classes") }
    private val reflectionsRef by lazy { firebaseDatabase.getReference("reflections") }

    private val prefs = application.getSharedPreferences("aimos_prefs", android.content.Context.MODE_PRIVATE)
    private val notificationHelper = com.example.NotificationHelper(application)

    val currentUserEmail = kotlinx.coroutines.flow.MutableStateFlow(prefs.getString("user_email", null))
    val authEmail = kotlinx.coroutines.flow.MutableStateFlow(prefs.getString("auth_email", null) ?: prefs.getString("user_email", null))
    val isMentorMode = kotlinx.coroutines.flow.MutableStateFlow(prefs.getString("user_email", null) == "godfredfokuo199@gmail.com")
    val currentStreak = kotlinx.coroutines.flow.MutableStateFlow(prefs.getInt("current_streak", 0))

    val dailyLoopChecked = kotlinx.coroutines.flow.MutableStateFlow<List<Boolean>>(List(6) { false })

    fun toggleRole() {
        val emailFromPrefs = prefs.getString("auth_email", null) ?: prefs.getString("user_email", null) ?: ""
        if (emailFromPrefs != "godfredfokuo199@gmail.com") return // Only Godfred is permitted to switch role states
        val current = isMentorMode.value
        val newRole = !current
        isMentorMode.value = newRole
        val newEmail = if (newRole) "godfredfokuo199@gmail.com" else "exceltrineabenantewusu@gmail.com"
        prefs.edit().putString("user_email", newEmail).apply()
        currentUserEmail.value = newEmail
    }

    init {
        setupFirebaseListeners()
        notificationHelper.scheduleDailyReminder()
        viewModelScope.launch(Dispatchers.IO) {
            seedDataIfNeeded()
            loadDailyLoopState()
        }
        
        // Observe currentUserEmail changes to keep the FCM token in sync in Realtime Database in real-time
        viewModelScope.launch {
            currentUserEmail.collect { email ->
                if (email != null && email.isNotEmpty()) {
                    com.google.firebase.messaging.FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            val token = task.result
                            android.util.Log.d("FCM", "Syncing FCM token for $email: $token")
                            val base64Email = android.util.Base64.encodeToString(email.toByteArray(), android.util.Base64.NO_WRAP)
                            firebaseDatabase.getReference("users").child(base64Email).child("fcmToken").setValue(token)
                        } else {
                            android.util.Log.e("FCM", "Failed to retrieve FCM token for $email: ", task.exception)
                        }
                    }
                }
            }
        }
    }

    private fun setupFirebaseListeners() {
        var callbacksCount = 0
        fun checkLoad() {
            callbacksCount++
            if (callbacksCount >= 6) {
                isLoading.value = false
            }
        }

        questionsRef.addValueEventListener(object : com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                val list = mutableListOf<Question>()
                for (child in snapshot.children) {
                    child.getValue(Question::class.java)?.let { list.add(it) }
                }
                questions.value = list.sortedByDescending { it.id }
                checkLoad()
            }
            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {}
        })

        sessionsRef.orderByKey().limitToLast(1).addValueEventListener(object : com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                var lastSession: MentorSession? = null
                for (child in snapshot.children) {
                    lastSession = child.getValue(MentorSession::class.java)
                }
                latestSession.value = lastSession
                checkLoad()
            }
            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {}
        })

        tasksRef.addValueEventListener(object : com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                val list = mutableListOf<Task>()
                for (child in snapshot.children) {
                    child.getValue(Task::class.java)?.let { list.add(it) }
                }
                tasks.value = list.sortedByDescending { it.id }
                checkLoad()
            }
            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {}
        })

        coursesRef.addValueEventListener(object : com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                val list = mutableListOf<Course>()
                for (child in snapshot.children) {
                    child.getValue(Course::class.java)?.let { list.add(it) }
                }
                courses.value = list.sortedByDescending { it.id }
                checkLoad()
            }
            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {}
        })

        classesRef.addValueEventListener(object : com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                val list = mutableListOf<AcademicClass>()
                for (child in snapshot.children) {
                    child.getValue(AcademicClass::class.java)?.let { list.add(it) }
                }
                allRoutine.value = list
                checkLoad()
            }
            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {}
        })

        reflectionsRef.addValueEventListener(object : com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                val list = mutableListOf<Reflection>()
                for (child in snapshot.children) {
                    child.getValue(Reflection::class.java)?.let { list.add(it) }
                }
                reflections.value = list.sortedByDescending { it.id }
                checkLoad()
            }
            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {}
        })
    }

    private fun loadDailyLoopState() {
        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
        val savedDate = prefs.getString("loop_date", "")
        if (savedDate != today) {
            prefs.edit().apply {
                putString("loop_date", today)
                putBoolean("loop_step_0", false)
                putBoolean("loop_step_1", false)
                putBoolean("loop_step_2", false)
                putBoolean("loop_step_3", false)
                putBoolean("loop_step_4", false)
                putBoolean("loop_step_5", false)
                apply()
            }
        }
        val list = List(6) { idx -> prefs.getBoolean("loop_step_$idx", false) }
        dailyLoopChecked.value = list
    }

    fun toggleLoopStep(idx: Int) {
        val currentList = dailyLoopChecked.value.toMutableList()
        if (idx in 0 until 6) {
            val newValue = !currentList[idx]
            currentList[idx] = newValue
            dailyLoopChecked.value = currentList
            prefs.edit().putBoolean("loop_step_$idx", newValue).apply()
        }
    }

    fun completeDailyLoop(): Boolean {
        val allCompleted = dailyLoopChecked.value.all { it }
        if (!allCompleted) return false

        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
        val lastStreakDate = prefs.getString("last_streak_completed_date", "")
        if (lastStreakDate != today) {
            val nextStreak = currentStreak.value + 1
            prefs.edit().apply {
                putInt("current_streak", nextStreak)
                putString("last_streak_completed_date", today)
                apply()
            }
            currentStreak.value = nextStreak
            return true
        }
        return false
    }

    fun loginWithGoogle(email: String): Boolean {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail == "godfredfokuo199@gmail.com" || cleanEmail == "exceltrineabenantewusu@gmail.com") {
            prefs.edit().putString("auth_email", cleanEmail).putString("user_email", cleanEmail).apply()
            currentUserEmail.value = cleanEmail
            authEmail.value = cleanEmail
            isMentorMode.value = (cleanEmail == "godfredfokuo199@gmail.com")
            
            // Upload current FCM token to Realtime Database
            com.google.firebase.messaging.FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val token = task.result
                    android.util.Log.d("FCM", "Successfully retrieved FCM token during login: $token")
                    val base64Email = android.util.Base64.encodeToString(cleanEmail.toByteArray(), android.util.Base64.NO_WRAP)
                    firebaseDatabase.getReference("users").child(base64Email).child("fcmToken").setValue(token)
                } else {
                    android.util.Log.e("FCM", "Failed to retrieve FCM token during login: ", task.exception)
                }
            }
            return true
        }
        return false
    }

    fun logout() {
        val authEmailVal = prefs.getString("auth_email", null) ?: prefs.getString("user_email", null) ?: ""
        if (authEmailVal != "godfredfokuo199@gmail.com") return // Only Godfred is permitted to sign-out or clear workspace bounds
        prefs.edit().apply {
            remove("user_email")
            remove("auth_email")
            apply()
        }
        currentUserEmail.value = null
        authEmail.value = null
        isMentorMode.value = false
    }

    private suspend fun seedDataIfNeeded() {
        if (dao.getCourseCount() == 0) {
            val coursesList = listOf(
                Course(name = "Software Reliability & QA", category = "High Priority", instructor = "Mr. Charles Asiedu", progress = 0.6f, mastery = 72, consistencyScore = 80, analyticalScore = 75, logicalScore = 65),
                Course(name = "Research Methods", category = "Medium Priority", instructor = "Prof. Ebenezer Malcolm", progress = 0.45f, mastery = 81, consistencyScore = 85, analyticalScore = 78, logicalScore = 82),
                Course(name = "Internet Technologies & Web Design", category = "Medium Priority", instructor = "Mr. Christian Bierkro", progress = 0.7f, mastery = 65, consistencyScore = 70, analyticalScore = 60, logicalScore = 68),
                Course(name = "Advanced Visual Basic .Net", category = "Highest Priority", instructor = "Ms. Ananya Santhosh", progress = 0.3f, mastery = 58, consistencyScore = 60, analyticalScore = 55, logicalScore = 50),
                Course(name = "Advanced Java Technologies", category = "Highest Priority", instructor = "Mr. Bill Kissi Frimpong", progress = 0.5f, mastery = 68, consistencyScore = 75, analyticalScore = 65, logicalScore = 72),
                Course(name = "African Studies", category = "Low Priority", instructor = "Dr. Seth Frimpong", progress = 0.8f, mastery = 85, consistencyScore = 90, analyticalScore = 80, logicalScore = 85)
            )
            coursesList.forEach { 
                val key = coursesRef.push().key ?: java.util.UUID.randomUUID().toString()
                coursesRef.child(key).setValue(it.copy(id = Math.abs(key.hashCode()), firebaseKey = key))
                dao.insertCourse(it) 
            }
        }

        if (dao.getClassCount() == 0) {
            val routine = listOf(
                AcademicClass(dayOfWeek = "Mon", timeBlock = "10:00 AM - 12:00 PM", name = "Software Reliability reading & notes", type = "Self Study", details = ""),
                AcademicClass(dayOfWeek = "Mon", timeBlock = "1:00 PM - 3:00 PM", name = "Research Methods reading", type = "Self Study", details = ""),
                AcademicClass(dayOfWeek = "Mon", timeBlock = "6:00 PM - 7:30 PM", name = "IT 392 - Research Methods", type = "Lecture", details = "Prof. Ebenezer Malcolm, Venue C1C"),
                AcademicClass(dayOfWeek = "Mon", timeBlock = "7:30 PM - 9:00 PM", name = "CIET 362 - Software Reliability", type = "Lecture", details = "Mr. Charles Asiedu, Venue C1B"),
                AcademicClass(dayOfWeek = "Mon", timeBlock = "9:15 PM - 10:00 PM", name = "Godfred Tutor Review", type = "Tutorship", details = "Review today's progress"),

                AcademicClass(dayOfWeek = "Tue", timeBlock = "10:00 AM - 12:00 PM", name = "VB.Net practice", type = "Self Study", details = ""),
                AcademicClass(dayOfWeek = "Tue", timeBlock = "1:00 PM - 3:00 PM", name = "Web Design study", type = "Self Study", details = ""),
                AcademicClass(dayOfWeek = "Tue", timeBlock = "6:00 PM - 7:30 PM", name = "IT 302 - Adv. Visual Basic .Net", type = "Lecture", details = "Ms. Ananya Santhosh, Venue C15"),
                AcademicClass(dayOfWeek = "Tue", timeBlock = "7:30 PM - 9:00 PM", name = "IT 344 - Web Design", type = "Lecture", details = "Mr. Christian Bierkro, Venue C1B"),
                AcademicClass(dayOfWeek = "Tue", timeBlock = "9:15 PM - 10:00 PM", name = "Godfred Tutor Review", type = "Tutorship", details = "Code review & unblocking"),

                AcademicClass(dayOfWeek = "Wed", timeBlock = "10:00 AM - 12:00 PM", name = "Java deep study", type = "Self Study", details = ""),
                AcademicClass(dayOfWeek = "Wed", timeBlock = "1:00 PM - 3:00 PM", name = "Assignment work", type = "Self Study", details = ""),
                AcademicClass(dayOfWeek = "Wed", timeBlock = "6:30 PM - 8:30 PM", name = "Project Management Coaching", type = "Tutorship", details = "With Godfred"),

                AcademicClass(dayOfWeek = "Thu", timeBlock = "10:00 AM - 12:00 PM", name = "Java practice", type = "Self Study", details = ""),
                AcademicClass(dayOfWeek = "Thu", timeBlock = "1:00 PM - 3:00 PM", name = "African Studies reading", type = "Self Study", details = ""),
                AcademicClass(dayOfWeek = "Thu", timeBlock = "6:00 PM - 7:30 PM", name = "CICS 312 - Adv. Java", type = "Lecture", details = "Mr. Bill Kissi Frimpong, Venue C9"),
                AcademicClass(dayOfWeek = "Thu", timeBlock = "7:30 PM - 9:00 PM", name = "AFRS 272 - African Studies", type = "Lecture", details = "Dr. Seth Frimpong, Venue C9"),
                AcademicClass(dayOfWeek = "Thu", timeBlock = "9:15 PM - 10:00 PM", name = "Godfred Tutor Review", type = "Tutorship", details = "Review today's progress"),

                AcademicClass(dayOfWeek = "Fri", timeBlock = "10:00 AM - 12:00 PM", name = "Weekly revision", type = "Self Study", details = ""),
                AcademicClass(dayOfWeek = "Fri", timeBlock = "1:00 PM - 3:00 PM", name = "Club / Script Marking", type = "Flexible Work", details = ""),
                AcademicClass(dayOfWeek = "Fri", timeBlock = "Evening", name = "Recovery and Planning", type = "Flexible Work", details = "Prepare next week's mission"),

                AcademicClass(dayOfWeek = "Sat", timeBlock = "10:00 AM - 1:00 PM", name = "Tutor-Assisted Coding Session", type = "Tutorship", details = "Pair programming with Godfred"),
                AcademicClass(dayOfWeek = "Sat", timeBlock = "2:00 PM - 4:00 PM", name = "Project Management Tasks", type = "Self Study", details = ""),
                AcademicClass(dayOfWeek = "Sat", timeBlock = "7:00 PM - 8:00 PM", name = "Weekly Journal", type = "Self Study", details = "Journaling"),

                AcademicClass(dayOfWeek = "Sun", timeBlock = "All Day", name = "Church, Family, Light Revision", type = "Flexible Work", details = "")
            )
            routine.forEach {
                val key = classesRef.push().key ?: java.util.UUID.randomUUID().toString()
                classesRef.child(key).setValue(it.copy(id = Math.abs(key.hashCode()), firebaseKey = key))
            }
            dao.insertClasses(routine)
        }
    }

    fun addTask(title: String, category: String, desc: String, time: String) {
        val key = tasksRef.push().key ?: java.util.UUID.randomUUID().toString()
        val email = currentUserEmail.value ?: ""
        val t = Task(
            id = Math.abs(key.hashCode()), 
            firebaseKey = key, 
            title = title, 
            category = category, 
            description = desc, 
            timeToComplete = time,
            authorEmail = email,
            lastUpdatedBy = email
        )
        tasksRef.child(key).setValue(t)

        val isTutor = isMentorMode.value
        val notifTitle = if (isTutor) "Godfred assigned a task" else "New personal task"
        val notifMessage = if (isTutor) "Godfred added a new task to your routine: $title" else "Excel added a new study task: $title"
        notificationHelper.showNotification(notifTitle, notifMessage)
    }

    fun toggleTask(task: Task) {
        val targetKey = if (task.firebaseKey.isNotEmpty()) task.firebaseKey else {
            // Find existing if missing key (legacy), though unlikely if completely synced
            task.id.toString() 
        }
        val isCompleting = !task.isCompleted
        val email = currentUserEmail.value ?: ""

        if (task.firebaseKey.isNotEmpty()) {
            tasksRef.child(targetKey).updateChildren(mapOf(
                "completed" to isCompleting,
                "lastUpdatedBy" to email
            ))
        } else {
            viewModelScope.launch(Dispatchers.IO) {
                dao.updateTask(task.copy(isCompleted = isCompleting))
            }
            // fallback attempt
            tasks.value.find { it.id == task.id }?.firebaseKey?.let { fbKey ->
                if (fbKey.isNotEmpty()) {
                    tasksRef.child(fbKey).updateChildren(mapOf(
                        "completed" to isCompleting,
                        "lastUpdatedBy" to email
                    ))
                }
            }
        }
        
        val isTutor = isMentorMode.value
        val notifTitle = if (isCompleting) "Task Completed!" else "Task Reopened"
        val authorText = if (isTutor) "Godfred" else "Excel"
        val actionText = if (isCompleting) "completed" else "reopened"
        val notifMessage = if (isCompleting && !isTutor) "Excel crushed it! She completed: '${task.title}'." else "$authorText $actionText '${task.title}'."
        notificationHelper.showNotification(notifTitle, notifMessage)
    }
    
    fun addCourse(name: String, category: String) {
        val key = coursesRef.push().key ?: java.util.UUID.randomUUID().toString()
        val c = Course(id = Math.abs(key.hashCode()), firebaseKey = key, name = name, category = category, instructor = "", progress = 0f, mastery = 0, consistencyScore = 0, analyticalScore = 0, logicalScore = 0)
        coursesRef.child(key).setValue(c)
    }

    fun copyImageToLocal(uriString: String?): String? {
        if (uriString == null) return null
        return try {
            val app = getApplication<android.app.Application>()
            val uri = android.net.Uri.parse(uriString)
            val inputStream = app.contentResolver.openInputStream(uri) ?: return null
            val file = java.io.File(app.filesDir, "img_${System.currentTimeMillis()}.jpg")
            file.outputStream().use { out ->
                inputStream.use { it.copyTo(out) }
            }
            file.absolutePath
        } catch (e: Exception) {
            null
        }
    }

    fun addQuestion(text: String, course: String, imageUri: String? = null) {
        val key = questionsRef.push().key ?: java.util.UUID.randomUUID().toString()
        val email = currentUserEmail.value ?: ""
        val q = Question(
            id = Math.abs(key.hashCode()), 
            firebaseKey = key, 
            text = text, 
            course = course,
            authorEmail = email,
            lastUpdatedBy = email
        )
        questionsRef.child(key).setValue(q)
        
        val isTutor = isMentorMode.value
        val notifTitle = "New Question Logged"
        val notifMessage = if (isTutor) "Godfred highlighted a question for $course. Check it before our meeting." else "Excel logged a blocker for $course. Queue updated."
        notificationHelper.showNotification(notifTitle, notifMessage)
    }
    
    fun answerQuestion(question: Question, answer: String, answerImageUri: String? = null) {
        val email = currentUserEmail.value ?: ""
        if (question.firebaseKey.isNotEmpty()) {
            val updates = mapOf<String, Any>(
                "answer" to answer,
                "status" to "Answered",
                "lastUpdatedBy" to email
            )
            questionsRef.child(question.firebaseKey).updateChildren(updates)
        } else {
            // Fallback for older local-only items (if any synced before migration)
            viewModelScope.launch(Dispatchers.IO) {
                dao.updateQuestion(question.copy(answer = answer, status = "Answered"))
            }
        }
        val isTutor = isMentorMode.value
        val notifTitle = "Feedback Loop Updated"
        val notifMessage = if (isTutor) "Godfred provided detailed feedback for your ${question.course} question. Dive in!" else "Excel added notes to the ${question.course} question."
        notificationHelper.showNotification(notifTitle, notifMessage)
    }

    fun addReflection(date: String, content: String, mood: String) {
        val key = reflectionsRef.push().key ?: java.util.UUID.randomUUID().toString()
        val email = currentUserEmail.value ?: ""
        val ref = Reflection(
            id = Math.abs(key.hashCode()), 
            firebaseKey = key, 
            date = date, 
            content = content, 
            mood = mood,
            authorEmail = email
        )
        reflectionsRef.child(key).setValue(ref)

        val isTutor = isMentorMode.value
        val notifTitle = "Journal Logged"
        val notifMessage = if (isTutor) "Godfred dropped some thoughts in the journal." else "Excel poured her thoughts into today's journal. Streak maintained!"
        notificationHelper.showNotification(notifTitle, notifMessage)
    }
    
    fun saveMentorSession(date: String, agenda: String, feedback: String) {
        val key = sessionsRef.push().key ?: java.util.UUID.randomUUID().toString()
        val email = currentUserEmail.value ?: ""
        val session = MentorSession(
            id = Math.abs(key.hashCode()), 
            firebaseKey = key, 
            nextSessionDate = date, 
            agenda = agenda, 
            feedback = feedback,
            authorEmail = email
        )
        sessionsRef.child(key).setValue(session)

        val isTutor = isMentorMode.value
        val notifTitle = "Tutorship Loop Updated"
        val formattedDate = formatRelativeDate(date)
        val notifMessage = if (isTutor) "Godfred scheduled a meeting with you for $formattedDate. Check it out." else "Excel scheduled a meeting for $formattedDate. Check it out."
        notificationHelper.showNotification(notifTitle, notifMessage)
    }
}
