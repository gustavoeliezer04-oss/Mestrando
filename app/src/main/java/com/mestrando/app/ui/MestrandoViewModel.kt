package com.mestrando.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mestrando.app.data.Campaign
import com.mestrando.app.data.CampaignMap
import com.mestrando.app.data.GameSession
import com.mestrando.app.data.MestrandoDao
import com.mestrando.app.data.SessionEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class MestrandoViewModel(private val dao: MestrandoDao) : ViewModel() {
    val campaigns = dao.observeCampaigns()
    fun sessions(campaignId: Long): Flow<List<GameSession>> = dao.observeSessions(campaignId)
    fun entries(sessionId: Long): Flow<List<SessionEntry>> = dao.observeEntries(sessionId)
    fun campaignEntries(campaignId: Long): Flow<List<SessionEntry>> = dao.observeCampaignEntries(campaignId)
    fun campaignMap(campaignId: Long): Flow<CampaignMap?> = dao.observeCampaignMap(campaignId)
    fun saveCampaignMap(map: CampaignMap) = viewModelScope.launch { dao.saveCampaignMap(map) }
    fun rulesetForSession(sessionId: Long): Flow<String?> = dao.observeRulesetForSession(sessionId)

    fun addCampaign(name: String, description: String, ruleset: String) = viewModelScope.launch {
        if (name.isNotBlank()) dao.insertCampaign(Campaign(name = name.trim(), description = description.trim(), ruleset = ruleset))
    }
    fun updateCampaign(item: Campaign) = viewModelScope.launch { dao.updateCampaign(item) }
    fun removeCampaign(item: Campaign) = viewModelScope.launch { dao.deleteCampaign(item) }

    fun addSession(campaignId: Long, title: String, summary: String) = viewModelScope.launch {
        if (title.isNotBlank()) dao.insertSession(GameSession(campaignId = campaignId, title = title.trim(), summary = summary.trim()))
    }
    fun updateSession(item: GameSession) = viewModelScope.launch { dao.updateSession(item) }
    fun removeSession(item: GameSession) = viewModelScope.launch { dao.deleteSession(item) }

    fun addEntry(sessionId: Long, category: String, title: String, description: String, detailsJson: String = "{}") = viewModelScope.launch {
        if (title.isNotBlank()) dao.insertEntry(
            SessionEntry(sessionId = sessionId, campaignId = null, category = category, title = title.trim(), description = description.trim(), detailsJson = detailsJson)
        )
    }
    fun addCampaignEntry(campaignId: Long, category: String, title: String, description: String, detailsJson: String = "{}") = viewModelScope.launch {
        if (title.isNotBlank()) dao.insertEntry(
            SessionEntry(sessionId = null, campaignId = campaignId, category = category, title = title.trim(), description = description.trim(), detailsJson = detailsJson)
        )
    }
    fun updateEntry(item: SessionEntry) = viewModelScope.launch { dao.updateEntry(item) }
    fun removeEntry(item: SessionEntry) = viewModelScope.launch { dao.deleteEntry(item) }
}

class MestrandoViewModelFactory(private val dao: MestrandoDao) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MestrandoViewModel::class.java)) return MestrandoViewModel(dao) as T
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}