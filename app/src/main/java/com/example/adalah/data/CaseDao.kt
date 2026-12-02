package com.example.adalah.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CaseDao {
    @Query("SELECT * FROM cases ORDER BY id DESC") fun observeCases(): Flow<List<LegalCase>>
    @Query("SELECT * FROM cases WHERE id = :id") suspend fun getCase(id: Long): LegalCase?
    @Insert suspend fun insertCase(item: LegalCase): Long
    @Update suspend fun updateCase(item: LegalCase)
    @Delete suspend fun deleteCase(item: LegalCase)

    @Query("SELECT * FROM sessions WHERE caseId = :caseId ORDER BY dateTime") fun observeSessions(caseId: Long): Flow<List<CaseSession>>
    @Insert suspend fun insertSession(item: CaseSession): Long
    @Query("SELECT * FROM sessions WHERE dateTime >= :from AND dateTime < :to") suspend fun sessionsBetween(from: Long, to: Long): List<CaseSession>

    @Query("SELECT * FROM payments WHERE caseId = :caseId ORDER BY createdAt DESC") fun observePayments(caseId: Long): Flow<List<Payment>>
    @Insert suspend fun insertPayment(item: Payment): Long
    @Query("SELECT COALESCE(SUM(amount),0) FROM payments WHERE caseId = :caseId") fun totalPaid(caseId: Long): Flow<Double>
}
