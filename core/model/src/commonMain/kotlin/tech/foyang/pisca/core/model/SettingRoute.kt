package tech.foyang.pisca.core.model

/** L'écran où se change ce réglage, le réglage mis en évidence (CA-04.2) : la recherche et l'aide y mènent. */
public fun SettingKey.route(): Route =
    when (this) {
        SettingKey.Theme, SettingKey.Palette, SettingKey.TypePairing, SettingKey.TextSize -> {
            Route.Appearance(this)
        }

        SettingKey.FarmName, SettingKey.Country, SettingKey.Species, SettingKey.Cycle, SettingKey.Tanks, SettingKey.MeasuringBox -> {
            Route.FarmSettings(this)
        }
    }
