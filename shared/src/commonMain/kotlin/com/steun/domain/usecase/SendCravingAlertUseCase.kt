package com.steun.domain.usecase

import com.steun.data.remote.SosResponse

class SendCravingAlertUseCase(
    private val sendSosUseCase: SendSosUseCase,
) {
    suspend operator fun invoke(): Result<SosResponse> {
        return sendSosUseCase("I'm having a craving", "Craving")
    }
}
