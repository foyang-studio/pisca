// Capacités de la plateforme (ADR-008) : interfaces et `actual`. Seul module qui lit les horloges du
// système (R7, garde ArchitectureRulesTest) ; le reste du code les reçoit par injection.
plugins {
    id("pisca.kmp.library")
    id("pisca.kmp.web")
}
