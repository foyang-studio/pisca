package tech.foyang.pisca.core.model

/** D'où vient une estimation (ADR-006 §5) : un comptage, une pesée, la courbe du pack ou une valeur par défaut. */
public enum class EstimateBasis {
    Count,
    Weighing,
    Curve,
    Default,
}
