package com.example.a16adventofsii.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.a16adventofsii.R
import com.example.a16adventofsii.data.Challenge
import com.example.a16adventofsii.databinding.ItemDayBinding

/** Jeden řádek kalendáře: výzva a její aktuální stav. */
data class DayItem(
    val challenge: Challenge,
    val locked: Boolean,
    val solved: Boolean,
    val hintUsed: Boolean
)

/** Adapter seznamu dnů, stejný princip jako NoteAdapter v 09NoteApp. */
class DayAdapter(
    private val onDayClick: (DayItem) -> Unit
) : ListAdapter<DayItem, DayAdapter.DayViewHolder>(DayDiff) {

    class DayViewHolder(val binding: ItemDayBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DayViewHolder {
        val binding = ItemDayBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return DayViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DayViewHolder, position: Int) {
        val item = getItem(position)
        val binding = holder.binding

        binding.tvDay.text = item.challenge.day.toString()

        // U zamčeného dne neprozradíme název ani předmět
        binding.tvTitle.setText(if (item.locked) R.string.locked else item.challenge.titleRes)
        binding.tvSubject.isVisible = !item.locked
        binding.tvSubject.setText(item.challenge.subjectRes)

        // Ikona podle stavu: zámek, dárek, stříbrná nebo zlatá hvězda
        val icon = when {
            item.locked -> R.drawable.ic_lock
            !item.solved -> R.drawable.ic_gift
            item.hintUsed -> R.drawable.ic_star_silver
            else -> R.drawable.ic_star_gold
        }
        binding.ivState.setImageResource(icon)

        // Kliknutí řeší fragment, ne adapter
        binding.root.setOnClickListener { onDayClick(item) }
    }

    // DiffUtil porovná starý a nový seznam a překreslí jen změněné řádky
    private object DayDiff : DiffUtil.ItemCallback<DayItem>() {
        override fun areItemsTheSame(oldItem: DayItem, newItem: DayItem) =
            oldItem.challenge.day == newItem.challenge.day

        override fun areContentsTheSame(oldItem: DayItem, newItem: DayItem) = oldItem == newItem
    }
}
