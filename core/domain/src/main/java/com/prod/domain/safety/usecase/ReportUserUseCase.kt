package com.prod.domain.safety.usecase

import com.prod.domain.safety.model.Complaint
import com.prod.domain.safety.model.ComplaintReceipt
import com.prod.domain.safety.repository.SafetyRepository

class ReportUserUseCase(
    private val repository: SafetyRepository
) {
    suspend operator fun invoke(complaint: Complaint): ComplaintReceipt {
        return repository.reportUser(complaint)
    }
}