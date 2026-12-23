package tech.foyang.pisca.core.model

/**
 * Une ferme. Le pays désigne le pack pays (devise, fiscalité) ; le fuseau horaire sert à dater
 * les gestes à l'heure de la ferme (ADR-006 §2).
 *
 * L'accueil (US-01) renseigne l'espèce, le cycle et la boîte de mesure. Une ferme créée sans accueil
 * les a à `null`.
 *
 * @property name le nom de l'entreprise de pisciculture ; facultatif (CA-01.1), `null` s'il n'a pas été
 *   donné. Le splash le lit (CA-00.1).
 * @property speciesId l'identifiant du pack espèce.
 * @property cycleStarted vrai si un cycle était déjà en cours à l'accueil (reprise, US-10).
 * @property measuringBoxGrams le poids d'une boîte de mesure pleine (US-03) ; `null` : pas de boîte,
 *   les rations restent en kg.
 */
public data class Farm(
    val id: FarmId,
    val name: String?,
    val countryCode: String,
    val timeZone: String,
    val speciesId: String? = null,
    val cycleStarted: Boolean? = null,
    val measuringBoxGrams: Int? = null,
)
