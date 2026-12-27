package com.example.a17lbctipovacka.admin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.a17lbctipovacka.databinding.ItemCounterBinding

/** Řádek s jedním nebo dvěma počítadly (góly a asistence, nebo body za otázku). */
data class CounterRow(
    val id: String,
    val title: String,
    val first: String,
    val second: String // prázdné = druhé tlačítko se nezobrazí
)

/** Seznam počítadel. Klepnutí jen oznámí aktivitě, hodnoty drží ona. */
class CounterAdapter(
    private val onFirstClick: (CounterRow) -> Unit,
    private val onSecondClick: (CounterRow) -> Unit
) : ListAdapter<CounterRow, CounterAdapter.CounterViewHolder>(CounterDiff) {

    class CounterViewHolder(val binding: ItemCounterBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CounterViewHolder {
        val binding = ItemCounterBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CounterViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CounterViewHolder, position: Int) {
        val row = getItem(position)
        val binding = holder.binding
        binding.tvCounterTitle.text = row.title
        binding.btnFirst.text = row.first
        binding.btnSecond.text = row.second
        binding.btnSecond.isVisible = row.second != ""
        binding.btnFirst.setOnClickListener { onFirstClick(row) }
        binding.btnSecond.setOnClickListener { onSecondClick(row) }
    }

    private object CounterDiff : DiffUtil.ItemCallback<CounterRow>() {
        override fun areItemsTheSame(oldItem: CounterRow, newItem: CounterRow) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: CounterRow, newItem: CounterRow) = oldItem == newItem
    }
}
