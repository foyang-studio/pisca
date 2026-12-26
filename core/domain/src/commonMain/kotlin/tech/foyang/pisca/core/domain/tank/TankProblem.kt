package tech.foyang.pisca.core.domain.tank

/** Ce qu'il faut corriger avant d'enregistrer un bac (CA-02.4) : l'écran le dit champ par champ. */
public enum class TankProblem {
    LengthNotPositive,
    WidthNotPositive,
    DiameterNotPositive,
    WaterDepthNotPositive,
    VolumeNotPositive,
    VolumeTooLarge,
    NameBlank,
}
