package com.example.a17lbctipovacka.admin

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.a17lbctipovacka.R
import com.example.a17lbctipovacka.data.Db
import com.example.a17lbctipovacka.data.User
import com.example.a17lbctipovacka.databinding.ActivityListBinding
import com.example.a17lbctipovacka.ui.Row
import com.example.a17lbctipovacka.ui.RowAdapter
import com.google.firebase.firestore.ListenerRegistration

/** Hráči tipovačky a jejich role. */
class UsersActivity : AppCompatActivity() {

    private lateinit var binding: ActivityListBinding
    private val adapter = RowAdapter(onRowClick = { openEditor(it.id) })
    private var listener: ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.tvTitle.setText(R.string.admin_users)
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
        binding.btnAdd.setOnClickListener { openEditor("") }
        binding.btnBack.setOnClickListener { finish() }
    }

    override fun onStart() {
        super.onStart()
        listener = Db.users.orderBy("nick").addSnapshotListener { snapshot, error ->
            if (snapshot == null) {
                Log.w("UsersActivity", "Data se nepodařilo načíst", error)
                return@addSnapshotListener
            }
            val items = snapshot.documents.map { User.from(it) }
            binding.tvEmpty.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
            adapter.submitList(items.map {
                Row(
                    id = it.id,
                    title = it.nick,
                    value = getString(if (it.isAdmin) R.string.role_admin else R.string.role_player),
                    mine = it.id == Db.myId
                )
            })
        }
    }

    override fun onStop() {
        listener?.remove()
        super.onStop()
    }

    /** Prázdné ID znamená nový záznam. */
    private fun openEditor(id: String) {
        startActivity(Intent(this, EditUserActivity::class.java).putExtra(EditUserActivity.EXTRA_ID, id))
    }
}
