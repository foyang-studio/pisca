package tech.foyang.pisca.core.model

/**
 * Les réglages livrés, par leur clé stable. La recherche y mène et le met en évidence (CA-04.2) ;
 * chacun a son article d'aide (CA-05.3, garde `HelpRulesTest`).
 */
public enum class SettingKey {
    Theme,
    Palette,
    TypePairing,
    TextSize,
    FarmName,
    Country,
    Species,
    Cycle,
    Tanks,
    MeasuringBox,
}
