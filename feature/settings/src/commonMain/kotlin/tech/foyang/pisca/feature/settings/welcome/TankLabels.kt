package tech.foyang.pisca.feature.settings.welcome

import org.jetbrains.compose.resources.StringResource
import tech.foyang.pisca.core.domain.tank.TankProblem
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.core.model.species.FeedingMode
import tech.foyang.pisca.feature.settings.resources.Res
import tech.foyang.pisca.feature.settings.resources.welcome_problem_depth
import tech.foyang.pisca.feature.settings.resources.welcome_problem_diameter
import tech.foyang.pisca.feature.settings.resources.welcome_problem_length
import tech.foyang.pisca.feature.settings.resources.welcome_problem_name_blank
import tech.foyang.pisca.feature.settings.resources.welcome_problem_volume
import tech.foyang.pisca.feature.settings.resources.welcome_problem_volume_large
import tech.foyang.pisca.feature.settings.resources.welcome_problem_width
import tech.foyang.pisca.feature.settings.resources.welcome_tank_feeding_calculated
import tech.foyang.pisca.feature.settings.resources.welcome_tank_feeding_own_percent
import tech.foyang.pisca.feature.settings.resources.welcome_tank_feeding_own_quantities
import tech.foyang.pisca.feature.settings.resources.welcome_tank_feeding_satiety
import tech.foyang.pisca.feature.settings.resources.welcome_tank_type_cage
import tech.foyang.pisca.feature.settings.resources.welcome_tank_type_concrete
import tech.foyang.pisca.feature.settings.resources.welcome_tank_type_plastic
import tech.foyang.pisca.feature.settings.resources.welcome_tank_type_pond
import tech.foyang.pisca.feature.settings.resources.welcome_tank_type_tarp

internal fun TankProblem.isVolume(): Boolean = this == TankProblem.VolumeNotPositive || this == TankProblem.VolumeTooLarge

internal fun TankProblem.message(): StringResource =
    when (this) {
        TankProblem.NameBlank -> Res.string.welcome_problem_name_blank
        TankProblem.LengthNotPositive -> Res.string.welcome_problem_length
        TankProblem.WidthNotPositive -> Res.string.welcome_problem_width
        TankProblem.DiameterNotPositive -> Res.string.welcome_problem_diameter
        TankProblem.WaterDepthNotPositive -> Res.string.welcome_problem_depth
        TankProblem.VolumeNotPositive -> Res.string.welcome_problem_volume
        TankProblem.VolumeTooLarge -> Res.string.welcome_problem_volume_large
    }

internal fun TankType.label(): StringResource =
    when (this) {
        TankType.Tarp -> Res.string.welcome_tank_type_tarp
        TankType.Concrete -> Res.string.welcome_tank_type_concrete
        TankType.Plastic -> Res.string.welcome_tank_type_plastic
        TankType.Pond -> Res.string.welcome_tank_type_pond
        TankType.Cage -> Res.string.welcome_tank_type_cage
    }

/** Les méthodes proposées ici : les deux autres (CA-29.1) demandent un pourcentage ou des quantités, que cet écran ne saisit pas. */
internal val offeredFeedingModes: List<FeedingMode> = listOf(FeedingMode.Satiety, FeedingMode.Calculated)

internal fun FeedingMode.label(): StringResource =
    when (this) {
        FeedingMode.Satiety -> Res.string.welcome_tank_feeding_satiety
        FeedingMode.Calculated -> Res.string.welcome_tank_feeding_calculated
        FeedingMode.OwnPercent -> Res.string.welcome_tank_feeding_own_percent
        FeedingMode.OwnQuantities -> Res.string.welcome_tank_feeding_own_quantities
    }
