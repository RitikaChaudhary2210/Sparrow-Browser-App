package com.example.sparrowbrowser.ui.tabs

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.GridLayoutManager
import com.example.sparrowbrowser.MainActivity
import com.example.sparrowbrowser.R
import com.example.sparrowbrowser.databinding.FragmentTabSwitcherBinding
import com.example.sparrowbrowser.ui.browser.BrowserViewModel
import com.example.sparrowbrowser.util.WindowInsetsHelper
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class TabSwitcherFragment : Fragment() {

    private var _binding: FragmentTabSwitcherBinding? = null
    private val binding get() = _binding!!

    private val viewModel: BrowserViewModel by activityViewModels()
    private lateinit var tabAdapter: TabAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTabSwitcherBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        WindowInsetsHelper.applySystemBarPadding(binding.root)
        setupRecyclerView()
        setupHeader()
        setupBottomNav()
        observeTabs()
    }

    private fun setupRecyclerView() {
        tabAdapter = TabAdapter(
            onTabClick = { tab ->
                viewModel.switchTab(tab.id)
                (activity as? MainActivity)?.closeTabSwitcher()
            },
            onTabClose = { tab ->
                viewModel.closeTab(tab.id)
            },
            onNewTabClick = {
                viewModel.createTab()
                (activity as? MainActivity)?.closeTabSwitcher()
            }
        )
        binding.tabsRecyclerView.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.tabsRecyclerView.adapter = tabAdapter
    }

    private fun setupHeader() {
        binding.headerNewTab.setOnClickListener {
            viewModel.createTab()
            (activity as? MainActivity)?.closeTabSwitcher()
        }
    }

    private fun setupBottomNav() {
        binding.tabNavHome.setOnClickListener {
            viewModel.resetActiveTab()
            (activity as? MainActivity)?.closeTabSwitcher()
        }
        binding.tabNavNewTab.setOnClickListener {
            viewModel.createTab()
            (activity as? MainActivity)?.closeTabSwitcher()
        }
        binding.tabNavTabCount.setOnClickListener {
            // Already on tab switcher
        }
    }

    private fun observeTabs() {
        viewModel.tabs.observe(viewLifecycleOwner) { tabs ->
            binding.tabCountLabel.text = getString(R.string.tabs_count, tabs.size)
            binding.tabNavTabCount.text = tabs.size.toString()
            tabAdapter.submitList(tabs, viewModel.getActiveTabId())
        }

        viewModel.activeTab.observe(viewLifecycleOwner) {
            tabAdapter.submitList(viewModel.tabs.value.orEmpty(), viewModel.getActiveTabId())
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
