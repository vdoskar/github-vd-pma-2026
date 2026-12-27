package com.example.a17lbctipovacka

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.a17lbctipovacka.data.Db
import com.example.a17lbctipovacka.data.Result
import com.example.a17lbctipovacka.data.Skater
import com.example.a17lbctipovacka.data.Tip
import com.example.a17lbctipovacka.data.User
import com.example.a17lbctipovacka.databinding.ActivityListBinding
import com.example.a17lbctipovacka.ui.Row
import com.example.a17lbctipovacka.ui.RowAdapter
import java.util.concurrent.ExecutionException
import java.util.concurrent.TimeoutException
import kotlinx.coroutines.launch

/** Tipy všech hráčů na jedno kolo. Otevírá se až po uzávěrce, dřív by je server nevydal. */
class TipsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityListBinding
    private val adapter = RowAdapter(onRowClick = {})

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.tvTitle.setText(R.string.tips_title)
        binding.btnAdd.visibility = View.GONE
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
        binding.btnBack.setOnClickListener { finish() }
        loadTips(intent.getStringExtra(EXTRA_ROUND).orEmpty())
    }

    private fun loadTips(roundId: String) {
        lifecycleScope.launch {
            try {
                val users = Db.await(Db.users.get()).documents.map { User.from(it) }
                val skaters = Db.await(Db.skaters.get()).documents.map { Skater.from(it) }
                val tips = Db.await(Db.tips(roundId).get()).documents.map { Tip.from(it) }
                val results = Db.await(Db.results.whereEqualTo("roundId", roundId).get())
                    .documents.map { Result.from(it) }

                binding.tvEmpty.visibility = if (tips.isEmpty()) View.VISIBLE else View.GONE
                adapter.submitList(tips.map { tip ->
                    val scorers = tip.scorers.joinToString(", ") { id -> skaters.find { it.id == id }?.name ?: "?" }
                    var text = getString(
                        R.string.tip_summary, tip.mainHome, tip.mainAway, scorers, tip.secondHome, tip.secondAway
                    )
                    if (tip.answer != "") text += "\n" + getString(R.string.tip_answer, tip.answer)
                    if (tip.powerPlay) text += "\n" + getString(R.string.tip_power_play)
                    Row(
                        id = tip.userId,
                        title = users.find { it.id == tip.userId }?.nick ?: getString(R.string.deleted_player),
                        subtitle = text,
                        value = results.find { it.userId == tip.userId }?.total?.toString().orEmpty(),
                        mine = tip.userId == Db.myId
                    )
                })
            } catch (e: ExecutionException) {
                Ui.showError(this@TipsActivity, R.string.load_failed, e)
            } catch (e: TimeoutException) {
                Ui.showError(this@TipsActivity, R.string.no_connection, e)
            }
        }
    }

    companion object {
        const val EXTRA_ROUND = "round_id"
    }
}
