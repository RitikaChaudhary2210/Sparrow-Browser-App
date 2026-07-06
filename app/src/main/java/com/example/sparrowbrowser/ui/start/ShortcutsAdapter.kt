package com.example.sparrowbrowser.ui.start

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.sparrowbrowser.data.model.Shortcut
import com.example.sparrowbrowser.databinding.ItemShortcutBinding
import com.example.sparrowbrowser.util.UrlUtils

class ShortcutsAdapter(
    private val shortcuts: List<Shortcut>,
    private val onShortcutClick: (Shortcut) -> Unit
) : RecyclerView.Adapter<ShortcutsAdapter.ViewHolder>() {

    inner class ViewHolder(private val binding: ItemShortcutBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(shortcut: Shortcut) {
            binding.shortcutIcon.setImageResource(shortcut.iconRes)
            binding.shortcutLabel.text = shortcut.name
            binding.shortcutDomain.text = UrlUtils.getDomain(shortcut.url) ?: shortcut.url
            binding.root.contentDescription = shortcut.name
            binding.root.setOnClickListener { onShortcutClick(shortcut) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemShortcutBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(shortcuts[position])
    }

    override fun getItemCount(): Int = shortcuts.size
}