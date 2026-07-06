package com.example.sparrowbrowser.data.repository

import androidx.lifecycle.LiveData
import com.example.sparrowbrowser.data.model.Tab
import androidx.lifecycle.MutableLiveData
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TabRepository @Inject constructor() {

    private val tabs = mutableListOf<Tab>()
    private var nextId = 1L

    private val _tabsLiveData = MutableLiveData<List<Tab>>()
    val tabsLiveData: LiveData<List<Tab>> = _tabsLiveData

    private val _activeTabLiveData = MutableLiveData<Tab>()
    val activeTabLiveData: LiveData<Tab> = _activeTabLiveData

    var activeTabId: Long = 0
        private set

    init {
        val firstTab = createTabInternal()
        activeTabId = firstTab.id
        publish()
    }

    fun getTabs(): List<Tab> = tabs.toList()

    fun getTab(id: Long): Tab? = tabs.find { it.id == id }

    fun getActiveTab(): Tab? = getTab(activeTabId)

    fun createTab(): Tab {
        val tab = createTabInternal()
        activeTabId = tab.id
        publish()
        return tab
    }

    fun switchTab(tabId: Long) {
        if (tabs.any { it.id == tabId }) {
            activeTabId = tabId
            publish()
        }
    }

    fun closeTab(tabId: Long) {
        if (tabs.size <= 1) {
            resetTab(tabId)
            return
        }

        val index = tabs.indexOfFirst { it.id == tabId }
        if (index == -1) return

        tabs.removeAt(index)

        if (activeTabId == tabId) {
            val newIndex = index.coerceAtMost(tabs.lastIndex)
            activeTabId = tabs[newIndex].id
        }

        publish()
    }

    fun resetTab(tabId: Long) {
        getTab(tabId)?.apply {
            url = ""
            title = "New Tab"
            isLoading = false
            loadProgress = 0
            hasError = false
            favicon = null
            thumbnail = null
            scrollY = 0
            webViewState = null
            forwardUrl = ""
            forwardTitle = ""
            forwardFavicon = null
            forwardScrollY = 0
        }
        publish()
    }

    fun updateTab(tab: Tab) {
        publish()
    }

    private fun createTabInternal(): Tab {
        val tab = Tab(id = nextId++)
        tabs.add(tab)
        return tab
    }

    private fun publish() {
        _tabsLiveData.value = tabs.toList()
        _activeTabLiveData.value = getActiveTab()
    }
}
