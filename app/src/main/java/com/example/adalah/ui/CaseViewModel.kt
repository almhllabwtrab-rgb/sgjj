package com.example.adalah.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.adalah.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class CaseViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).dao()
    val cases = dao.observeCases().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    fun addCase(number: String, type: String, court: String, circuit: String, client: String, opponent: String, role: String, summary: String) {
        viewModelScope.launch { dao.insertCase(LegalCase(number=number, type=type, court=court, circuit=circuit, client=client, opponent=opponent, clientRole=role, summary=summary)) }
    }
    fun addSession(caseId: Long, date: Long, happened: String, next: String) {
        viewModelScope.launch { dao.insertSession(CaseSession(caseId=caseId, dateTime=date, whatHappened=happened, nextRequirements=next)) }
    }
    fun sessions(caseId: Long) = dao.observeSessions(caseId)
    fun addPayment(caseId: Long, amount: Double, note: String) {
        viewModelScope.launch { dao.insertPayment(Payment(caseId=caseId, amount=amount, note=note)) }
    }
    fun payments(caseId: Long) = dao.observePayments(caseId)
    fun paid(caseId: Long) = dao.totalPaid(caseId)
    suspend fun getCase(id: Long) = dao.getCase(id)
}
