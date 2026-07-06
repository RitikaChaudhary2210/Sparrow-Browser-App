package com.example.sparrowbrowser.ui.tabs

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.sparrowbrowser.R
import com.example.sparrowbrowser.data.model.Tab
import com.example.sparrowbrowser.databinding.ItemNewTabBinding
import com.example.sparrowbrowser.databinding.ItemTabBinding

class TabAdapter(
    private val onTabClick: (Tab) -> Unit,
    private val onTabClose: (Tab) -> Unit,
    private val onNewTabClick: () -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var tabs: List<Tab> = emptyList()
    private var activeTabId: Long = 0

    fun submitList(newTabs: List<Tab>, newActiveTabId: Long) {
        tabs = newTabs
        activeTabId = newActiveTabId
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = tabs.size + 1

    override fun getItemViewType(position: Int): Int {
        return if (position < tabs.size) VIEW_TYPE_TAB else VIEW_TYPE_NEW_TAB
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == VIEW_TYPE_TAB) {
            TabViewHolder(ItemTabBinding.inflate(inflater, parent, false))
        } else {
            NewTabViewHolder(ItemNewTabBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is TabViewHolder -> holder.bind(tabs[position], tabs[position].id == activeTabId)
            is NewTabViewHolder -> holder.bind()
        }
    }

    inner class TabViewHolder(
        private val binding: ItemTabBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(tab: Tab, isActive: Boolean) {
            val context = binding.root.context
            binding.tabDomain.text = tab.displayUrl.ifBlank {
                context.getString(R.string.new_tab_title)
            }
            binding.tabTitle.text = tab.title

            if (tab.favicon != null) {
                binding.tabFavicon.setImageBitmap(tab.favicon)
            } else {
                binding.tabFavicon.setImageResource(R.drawable.ic_globe)
            }

            if (tab.thumbnail != null) {
                binding.tabThumbnail.setImageBitmap(tab.thumbnail)
            } else {
                binding.tabThumbnail.setImageResource(0)
                binding.tabThumbnail.setBackgroundResource(R.drawable.bg_thumbnail_placeholder)
            }

            val backgroundRes = if (isActive) R.drawable.bg_tab_active else R.drawable.bg_tab_inactive
            binding.root.setBackgroundResource(backgroundRes)

            binding.tabClose.setOnClickListener { onTabClose(tab) }
            binding.root.setOnClickListener { onTabClick(tab) }
        }
    }

    inner class NewTabViewHolder(
        private val binding: ItemNewTabBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind() {
            binding.root.setOnClickListener { onNewTabClick() }
        }
    }

    companion object {
        private const val VIEW_TYPE_TAB = 0
        private const val VIEW_TYPE_NEW_TAB = 1
    }
}
