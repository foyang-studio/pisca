package tech.foyang.pisca.feature.settings.appearance

import tech.foyang.pisca.core.designsystem.tokens.PiscaPalette
import tech.foyang.pisca.core.designsystem.tokens.PiscaTypePairing
import tech.foyang.pisca.core.model.ThemeMode

/** Ce que la rubrique Apparence demande : un choix, ou un déplacement. Une preview n'en fait rien. */
internal interface AppearanceActions {
    fun theme(mode: ThemeMode) {}

    fun palette(palette: PiscaPalette) {}

    fun typePairing(pairing: PiscaTypePairing) {}

    fun textScale(percent: Int) {}

    fun back() {}

    fun search() {}

    fun help() {}
}

/** Les choix vont au ViewModel, les déplacements à la navigation de l'app. */
internal class ViewModelAppearanceActions(
    private val viewModel: AppearanceViewModel,
    private val onBack: () -> Unit,
    private val onSearch: () -> Unit,
    private val onHelp: () -> Unit,
) : AppearanceActions {
    override fun theme(mode: ThemeMode) = viewModel.selectTheme(mode)

    override fun palette(palette: PiscaPalette) = viewModel.selectPalette(palette)

    override fun typePairing(pairing: PiscaTypePairing) = viewModel.selectTypePairing(pairing)

    override fun textScale(percent: Int) = viewModel.setTextScale(percent)

    override fun back() = onBack()

    override fun search() = onSearch()

    override fun help() = onHelp()
}
