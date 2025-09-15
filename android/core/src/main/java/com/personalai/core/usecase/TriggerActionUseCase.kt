package com.personalai.core.usecase

import com.personalai.data.repository.ActionRepository
import javax.inject.Inject

class TriggerActionUseCase @Inject constructor(
    private val actionRepository: ActionRepository
) {
    suspend operator fun invoke(
        actionId: String,
        triggerType: String = "manual"
    ): Result<Unit> {
        return try {
            val currentTime = System.currentTimeMillis()
            actionRepository.markActionAsTriggered(actionId, currentTime)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}