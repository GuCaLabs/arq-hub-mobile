package br.com.gucalabs.arqhub.features.onboarding.constants

import arqhub.shared.generated.resources.Res
import arqhub.shared.generated.resources.onboarding_1
import arqhub.shared.generated.resources.onboarding_2
import arqhub.shared.generated.resources.onboarding_3
import org.jetbrains.compose.resources.DrawableResource

enum class OnboardingPage(
    val title: String,
    val description: String,
    val imageRes: DrawableResource
) {
    MONITORING(
        title = "Monitore suas áreas em tempo real",
        description = "Acompanhe estações, sensores e controladores de qualquer lugar.",
        imageRes = Res.drawable.onboarding_1
    ),
    ALERTS(
        title = "Receba alertas importantes",
        description = "Seja avisado sobre baixa umidade, falhas de comunicação e outras situações que exigem atenção.",
        imageRes = Res.drawable.onboarding_2

    ),
    DECISIONS(
        title = "Transforme dados em decisões",
        description = "Analise históricos, acompanhe consumos e tome decisões mais eficientes para sua operação.",
        imageRes = Res.drawable.onboarding_3

    )
}
