package com.example.a10firestoretest

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.a10firestoretest.databinding.ActivityMainBinding
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.MetadataChanges

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var tasks: CollectionReference
    private lateinit var adapter: TaskAdapter
    private var taskListener: ListenerRegistration? = null
    private var previousTasks: Map<String, Task>? = null
    private val requestNotifications = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        val contentPadding = binding.root.paddingLeft
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val safeArea = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                    WindowInsetsCompat.Type.displayCutout() or WindowInsetsCompat.Type.ime()
            )
            view.updatePadding(
                left = contentPadding + safeArea.left,
                top = contentPadding + safeArea.top,
                right = contentPadding + safeArea.right,
                bottom = contentPadding + safeArea.bottom
            )
            insets
        }

        tasks = FirebaseFirestore.getInstance().collection("tasks_2026")
        adapter = TaskAdapter(::setCompleted, ::deleteTask)
        binding.recyclerViewTasks.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewTasks.adapter = adapter
        binding.buttonAdd.setOnClickListener { addTask() }

        createNotificationChannel()
        if (savedInstanceState == null &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
        ) {
            requestNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    override fun onStart() {
        super.onStart()
        listenForTasks()
    }

    override fun onStop() {
        taskListener?.remove()
        taskListener = null
        previousTasks = null
        super.onStop()
    }

    private fun addTask() {
        val title = binding.inputTask.text.toString().trim()
        if (title.isEmpty()) {
            binding.inputTask.error = getString(R.string.task_title_required)
            return
        }

        val note = binding.inputNote.text.toString().trim()
        tasks.add(mapOf("title" to title, "completed" to false, "note" to note))
            .addOnFailureListener(this) { showError(R.string.task_add_failed, it) }
        binding.inputTask.text.clear()
        binding.inputNote.text.clear()
    }

    private fun setCompleted(task: Task, completed: Boolean) {
        tasks.document(task.id).update("completed", completed)
            .addOnFailureListener(this) { showError(R.string.task_update_failed, it) }
    }

    private fun deleteTask(task: Task) {
        tasks.document(task.id).delete()
            .addOnFailureListener(this) { showError(R.string.task_delete_failed, it) }
    }

    private fun listenForTasks() {
        taskListener = tasks.addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
            if (error != null) {
                showError(R.string.task_read_failed, error)
                return@addSnapshotListener
            }
            if (snapshot == null) return@addSnapshotListener

            val taskList = snapshot.documents.map { document ->
                Task(
                    id = document.id,
                    title = document.getString("title").orEmpty(),
                    completed = document.getBoolean("completed") ?: false,
                    note = document.getString("note").orEmpty()
                )
            }
            adapter.submitList(taskList)

            // Porovnáváme potvrzené změny. Lokální zápisy se mohou při chybě vrátit zpět.
            if (!snapshot.metadata.isFromCache) {
                val oldTasks = previousTasks.orEmpty()
                val newTasks = mutableMapOf<String, Task>()
                for ((document, task) in snapshot.documents.zip(taskList)) {
                    val oldTask = oldTasks[task.id]
                    if (document.metadata.hasPendingWrites()) {
                        if (oldTask != null) newTasks[task.id] = oldTask
                        continue
                    }
                    if (oldTask?.completed == false && task.completed) {
                        showCompletionNotification(task)
                    }
                    newTasks[task.id] = task
                }
                previousTasks = newTasks
            }
        }
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            TASKS_CHANNEL,
            getString(R.string.task_notification_channel),
            NotificationManager.IMPORTANCE_DEFAULT
        )
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun showCompletionNotification(task: Task) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return

        val notification = NotificationCompat.Builder(this, TASKS_CHANNEL)
            .setSmallIcon(R.drawable.ic_task_done)
            .setContentTitle(getString(R.string.task_notification_title))
            .setContentText(getString(R.string.task_notification_message, task.title))
            .build()
        NotificationManagerCompat.from(this).notify(task.id, 0, notification)
    }

    private fun showError(@StringRes message: Int, error: Exception) {
        Log.w("MainActivity", getString(message), error)
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    private companion object {
        const val TASKS_CHANNEL = "tasks_channel"
    }
}
