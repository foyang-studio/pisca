package tech.foyang.pisca.core.model

/**
 * D'où vient une estimation (ADR-006 §5) : un comptage, une pesée, la courbe du pack, une valeur par défaut
 * ou une fourchette donnée par l'éleveur.
 */
public enum class EstimateBasis {
    Count,
    Weighing,
    Curve,
    Default,
    Declared,
}
