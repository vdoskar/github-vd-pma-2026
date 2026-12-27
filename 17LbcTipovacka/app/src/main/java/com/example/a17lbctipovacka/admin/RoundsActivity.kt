package com.example.a17lbctipovacka.admin

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.a17lbctipovacka.R
import com.example.a17lbctipovacka.Ui
import com.example.a17lbctipovacka.data.Db
import com.example.a17lbctipovacka.data.Round
import com.example.a17lbctipovacka.databinding.ActivityListBinding
import com.example.a17lbctipovacka.ui.Row
import com.example.a17lbctipovacka.ui.RowAdapter
import com.google.firebase.firestore.ListenerRegistration

/** Seznam kol pro správce. */
class RoundsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityListBinding
    private val adapter = RowAdapter(onRowClick = { openEditor(it.id) })
    private var listener: ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.tvTitle.setText(R.string.admin_rounds)
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
        binding.btnAdd.setOnClickListener { openEditor("") }
        binding.btnBack.setOnClickListener { finish() }
    }

    override fun onStart() {
        super.onStart()
        listener = Db.rounds.orderBy("number").addSnapshotListener { snapshot, error ->
            if (snapshot == null) {
                Log.w("RoundsActivity", "Data se nepodařilo načíst", error)
                return@addSnapshotListener
            }
            val items = snapshot.documents.map { Round.from(it) }
            binding.tvEmpty.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
            adapter.submitList(items.map {
                Row(
                    id = it.id,
                    title = getString(R.string.round_title, it.number),
                    subtitle = it.mainMatch.title + "\n" + getString(R.string.round_deadline, Ui.formatDate(it.deadline)),
                    value = getString(if (it.evaluated) R.string.evaluated else R.string.not_evaluated)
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
        startActivity(Intent(this, EditRoundActivity::class.java).putExtra(EditRoundActivity.EXTRA_ID, id))
    }
}
