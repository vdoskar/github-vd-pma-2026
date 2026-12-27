package com.example.a17lbctipovacka.ui

import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.a17lbctipovacka.Ui
import com.example.a17lbctipovacka.databinding.ItemRowBinding

/** Obecný řádek seznamu. Každá obrazovka si do něj převede svoje data. */
data class Row(
    val id: String,
    val title: String,
    val subtitle: String = "",
    val value: String = "",
    val photo: String = "",
    val mine: Boolean = false // řádek přihlášeného hráče se zvýrazní
)

/** Jeden adapter pro všechny seznamy v aplikaci, stejný princip jako NoteAdapter v 09NoteApp. */
class RowAdapter(
    private val onRowClick: (Row) -> Unit
) : ListAdapter<Row, RowAdapter.RowViewHolder>(RowDiff) {

    class RowViewHolder(val binding: ItemRowBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RowViewHolder {
        val binding = ItemRowBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RowViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RowViewHolder, position: Int) {
        val row = getItem(position)
        val binding = holder.binding
        binding.tvRowTitle.text = row.title
        binding.tvRowTitle.setTypeface(null, if (row.mine) Typeface.BOLD else Typeface.NORMAL)
        binding.tvRowSubtitle.text = row.subtitle
        binding.tvRowSubtitle.isVisible = row.subtitle != ""
        binding.tvRowValue.text = row.value
        Ui.showPhoto(binding.ivRowPhoto, row.photo)
        binding.root.setOnClickListener { onRowClick(row) }
    }

    // DiffUtil porovná starý a nový seznam a překreslí jen změněné řádky
    private object RowDiff : DiffUtil.ItemCallback<Row>() {
        override fun areItemsTheSame(oldItem: Row, newItem: Row) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Row, newItem: Row) = oldItem == newItem
    }
}
