package tech.foyang.pisca.core.designsystem.components.previews

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import tech.foyang.pisca.core.designsystem.components.AdvisorCard
import tech.foyang.pisca.core.designsystem.components.AdvisorLevel
import tech.foyang.pisca.core.designsystem.components.CostGauge
import tech.foyang.pisca.core.designsystem.components.CostPart
import tech.foyang.pisca.core.designsystem.components.FeedButton
import tech.foyang.pisca.core.designsystem.components.FeedState
import tech.foyang.pisca.core.designsystem.components.FloatingBar
import tech.foyang.pisca.core.designsystem.components.FloatingBarItem
import tech.foyang.pisca.core.designsystem.components.MoneyFigure
import tech.foyang.pisca.core.designsystem.components.MoneyStyle
import tech.foyang.pisca.core.designsystem.components.MoneyTone
import tech.foyang.pisca.core.designsystem.components.PiscaIcons
import tech.foyang.pisca.core.designsystem.components.QuickEntry
import tech.foyang.pisca.core.designsystem.components.QuickEntryItem
import tech.foyang.pisca.core.designsystem.components.RangeConfidence
import tech.foyang.pisca.core.designsystem.components.RangeFigure
import tech.foyang.pisca.core.designsystem.components.SatietyFeedControl
import tech.foyang.pisca.core.designsystem.components.TaskRow
import tech.foyang.pisca.core.designsystem.components.TaskState
import tech.foyang.pisca.core.designsystem.components.WaterChoiceGroup
import tech.foyang.pisca.core.designsystem.tokens.DynamicColorTokens
import tech.foyang.pisca.core.designsystem.tokens.PiscaPalette
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing

// Les montants d'exemple suivent le formateur de core:ui : espace fine insécable (U+202F) entre les milliers,
// vrai signe moins (U+2212), espace sécable avant le symbole : la seule coupure permise.

@Preview
@Composable
internal fun MoneyFigurePreview(
    @PreviewParameter(PreviewModeProvider::class) mode: PreviewMode,
) {
    PreviewFrame(mode) {
        MoneyFigure("194 000 F", "cent quatre-vingt-quatorze mille francs CFA", style = MoneyStyle.Hero)
        MoneyFigure("48 500 F", "quarante-huit mille cinq cents francs CFA", style = MoneyStyle.Large, tone = MoneyTone.Gain)
        MoneyFigure("−12 300 F", "moins douze mille trois cents francs CFA", tone = MoneyTone.Loss)
        MoneyFigure("1 450 F", "mille quatre cent cinquante francs CFA", style = MoneyStyle.Small)
        // Un montant long : à 200 %, « F » passe à la ligne, la flèche au-dessus ; le nombre reste entier.
        MoneyFigure("−12 345 678 900 F", "moins 12345678900 francs CFA", style = MoneyStyle.Hero, tone = MoneyTone.Loss)
    }
}

@Preview
@Composable
internal fun RangeFigurePreview(
    @PreviewParameter(PreviewModeProvider::class) mode: PreviewMode,
) {
    PreviewFrame(mode) {
        RangeFigure(
            valueText = "235",
            lowText = "230",
            highText = "241",
            basisText = "d'après la pesée du 2 déc.",
            spokenText = "Environ 235 poissons, entre 230 et 241, d'après la pesée du 2 décembre",
            low = 230,
            estimate = 235,
            high = 241,
        )
        RangeFigure(
            valueText = "182 g",
            lowText = "160 g",
            highText = "205 g",
            basisText = "estimé, dernière pesée il y a 24 jours",
            spokenText = "Environ 182 grammes, entre 160 et 205, estimé",
            low = 160,
            estimate = 182,
            high = 205,
            confidence = RangeConfidence.Wide,
            refineLabel = "Pèse pour préciser",
        )
        // Une fourchette de largeur nulle : le comptage est exact.
        RangeFigure(
            valueText = "235",
            lowText = "235",
            highText = "235",
            basisText = "d'après le comptage",
            spokenText = "235, d'après le comptage",
            low = 235,
            estimate = 235,
            high = 235,
        )
    }
}

@Preview
@Composable
internal fun FeedButtonPreview(
    @PreviewParameter(PreviewModeProvider::class) mode: PreviewMode,
) {
    PreviewFrame(mode) {
        FeedButton(FeedState.Due, "Nourri", "Nourri, bac A, 2,2 kilos", onFeed = {}, quantity = "2,2 kg · 12 boîtes")
        FeedButton(FeedState.Late, "Nourri", "Nourri, bac B, en retard", onFeed = {}, quantity = "1,8 kg", lateText = "En retard de 40 min")
        FeedButton(FeedState.Done, "Nourri à 8 h 12", "Nourri à 8 heures 12", onFeed = {})
        FeedButton(FeedState.Disabled, "Nourri", "Nourri, aucun bac actif", onFeed = {})
        Row(horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space4), verticalAlignment = Alignment.CenterVertically) {
            FeedButton(FeedState.Upcoming, "Nourri", "Nourri, à 12 heures", onFeed = {})
            SatietyFeedControl(
                feedButton = { FeedButton(FeedState.Due, "Nourri", "Nourri, bac A", onFeed = {}, quantity = "2,2 kg") },
                referenceText = "Référence : 2,4 kg",
                lessSpoken = "Un peu moins",
                moreSpoken = "Un peu plus",
                onLess = {},
                onMore = {},
            )
        }
    }
}

@Preview
@Composable
internal fun TaskRowPreview(
    @PreviewParameter(PreviewModeProvider::class) mode: PreviewMode,
) {
    PreviewFrame(mode) {
        TaskRow("6 h 30", "Nourrir le bac A", "2,2 kg de granulé 6 mm · 12 boîtes", TaskState.PastDone, "6 heures 30, fait")
        TaskRow(
            "8 h",
            "Nourrir le bac B",
            "1,8 kg de granulé 4 mm",
            TaskState.Now,
            "8 heures, nourrir le bac B, à faire maintenant",
            action = { FeedButton(FeedState.Upcoming, "Nourri", "Nourri, bac B", onFeed = {}) },
        )
        TaskRow("7 h", "Contrôler l'eau", "Oxygène et température", TaskState.Late, "7 heures, contrôler l'eau, en retard")
        TaskRow("12 h", "Nourrir le bac A", "2,2 kg", TaskState.Upcoming, "12 heures, nourrir le bac A")
        TaskRow("10 h", "Pesée du bac C", "Sautée : pluie", TaskState.Skipped, "10 heures, pesée du bac C, sautée")
    }
}

@Preview
@Composable
internal fun AdvisorCardPreview(
    @PreviewParameter(PreviewModeProvider::class) mode: PreviewMode,
) {
    PreviewFrame(mode) {
        AdvisorCard(
            level = AdvisorLevel.Attention,
            levelLabel = "Attention",
            title = "Commande l'aliment avant samedi",
            figure = { MoneyFigure("−18 000 F", "moins dix-huit mille francs CFA", tone = MoneyTone.Loss) },
            reasoning =
                "Au rythme actuel, le stock de granulé 4 mm tient 4 jours ; le fournisseur livre en 5. " +
                    "Un jour sans aliment coûte la croissance d'une semaine.",
            source = "Règle R2 · stock du 9 déc.",
            moreLabel = "plus de détails",
            actionLabel = "Commander",
            onAction = {},
            dismissLabel = "Pas pertinent",
            onDismiss = {},
        )
        AdvisorCard(
            level = AdvisorLevel.Opportunity,
            levelLabel = "Opportunité",
            title = "Vends le bac B cette semaine",
            figure = { MoneyFigure("62 000 F", "soixante-deux mille francs CFA", tone = MoneyTone.Gain) },
            reasoning = "Le prix du kg est au plus haut du mois.",
            source = "Prix relevés le 8 déc.",
            moreLabel = "plus de détails",
            actionLabel = "Préparer la vente",
            onAction = {},
            dismissLabel = "Pas pertinent",
            onDismiss = {},
        )
    }
}

/** Les deux autres niveaux du conseiller : une information, un risque. */
@Preview
@Composable
internal fun AdvisorCardLevelsPreview(
    @PreviewParameter(PreviewModeProvider::class) mode: PreviewMode,
) {
    PreviewFrame(mode) {
        AdvisorCard(
            level = AdvisorLevel.Info,
            levelLabel = "Information",
            title = "La pesée du bac A est due jeudi",
            figure = {},
            reasoning = "Dernière pesée il y a 12 jours.",
            source = "Calendrier du cycle",
            moreLabel = "plus de détails",
            actionLabel = "Planifier",
            onAction = {},
            dismissLabel = "Pas pertinent",
            onDismiss = {},
        )
        AdvisorCard(
            level = AdvisorLevel.Risk,
            levelLabel = "Risque",
            title = "Oxygène bas dans le bac C",
            figure = { MoneyFigure("−45 000 F", "moins quarante-cinq mille francs CFA", tone = MoneyTone.Loss) },
            reasoning = "3,1 mg/L ce matin, sous le seuil de 4 mg/L. Une nuit chaude peut tuer une partie du bac.",
            source = "Règle R4 · relevé de 6 h",
            moreLabel = "plus de détails",
            actionLabel = "Aérer",
            onAction = {},
            dismissLabel = "Pas pertinent",
            onDismiss = {},
        )
    }
}

@Preview
@Composable
internal fun CostGaugePreview(
    @PreviewParameter(PreviewModeProvider::class) mode: PreviewMode,
) {
    PreviewFrame(mode) {
        CostGauge(
            cost = 1_350,
            price = 2_000,
            costText = "Coût 1 350 F/kg",
            marginText = "Marge 650 F/kg",
            lossText = "Perte",
            spokenText = "Coût 1350 francs le kilo, prix 2000, marge 650",
            parts = listOf(CostPart("Aliment", "1 010 F", 1_010), CostPart("Alevins", "340 F", 340)),
            expandedLabel = "replier",
            collapsedLabel = "déplier",
            initiallyExpanded = true,
        )
        CostGauge(
            cost = 1_800,
            price = 2_000,
            costText = "Coût 1 800 F/kg",
            marginText = "Marge 200 F/kg",
            lossText = "Perte",
            spokenText = "Coût 1800 francs le kilo, marge 200, attention",
        )
        CostGauge(
            cost = 2_300,
            price = 2_000,
            costText = "Coût 2 300 F/kg",
            marginText = "−300 F/kg",
            lossText = "Perte",
            spokenText = "Coût 2300 francs le kilo, perte de 300",
        )
    }
}

@Preview
@Composable
internal fun QuickEntryPreview(
    @PreviewParameter(PreviewModeProvider::class) mode: PreviewMode,
) {
    PreviewFrame(mode) {
        val items =
            listOf(
                QuickEntryItem(PiscaIcons.Feed, "Nourri") {},
                QuickEntryItem(PiscaIcons.Mortality, "Morts") {},
                QuickEntryItem(PiscaIcons.Sale, "Vente") {},
                QuickEntryItem(PiscaIcons.Expense, "Dépense") {},
                QuickEntryItem(PiscaIcons.Weigh, "Pesée") {},
                QuickEntryItem(PiscaIcons.Water, "Eau") {},
            )
        Row(horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space6), verticalAlignment = Alignment.Bottom) {
            QuickEntry(false, {}, items, "Saisie rapide", "réduit", "développé, 6 options")
            QuickEntry(true, {}, items, "Saisie rapide", "réduit", "développé, 6 options")
        }
    }
}

@Preview
@Composable
internal fun WaterChoicePreview(
    @PreviewParameter(PreviewModeProvider::class) mode: PreviewMode,
) {
    PreviewFrame(mode) {
        val names =
            mapOf(
                PiscaPalette.EauProfonde to "Eau profonde",
                PiscaPalette.Lagune to "Lagune",
                PiscaPalette.Basalte to "Basalte",
                PiscaPalette.Argile to "Argile",
                PiscaPalette.Dynamic to "Dynamique",
            )
        WaterChoiceGroup(
            selected = PiscaPalette.EauProfonde,
            onSelect = {},
            label = { names.getValue(it) },
            dynamicSeed = DynamicColorTokens.previewSeed,
            unavailableNote = "Dynamique demande Android 12.",
            unavailableState = "indisponible",
            invariantsNote = "Le rouge des pertes et le vert des gains ne changent pas.",
            onUnavailable = {},
        )
        WaterChoiceGroup(
            selected = PiscaPalette.Argile,
            onSelect = {},
            label = { names.getValue(it) },
            dynamicSeed = null,
            unavailableNote = "Dynamique demande Android 12.",
            unavailableState = "indisponible",
            invariantsNote = "Le rouge des pertes et le vert des gains ne changent pas.",
            onUnavailable = {},
        )
    }
}

/** Deux destinations, puis trois avec Bacs, puis quatre avec Argent (ADR-017). */
@Preview
@Composable
internal fun FloatingBarPreview(
    @PreviewParameter(PreviewModeProvider::class) mode: PreviewMode,
) {
    val today = FloatingBarItem(PiscaIcons.Water, "Aujourd’hui")
    val tanks = FloatingBarItem(PiscaIcons.Tank, "Bacs")
    val farm = FloatingBarItem(PiscaIcons.Farm, "Ma ferme")
    PreviewFrame(mode) {
        FloatingBar(listOf(today, farm), selected = 0, onSelect = {})
        FloatingBar(listOf(today, tanks, farm), selected = 1, onSelect = {})
        FloatingBar(
            listOf(today, tanks, FloatingBarItem(PiscaIcons.Coin, "Argent"), farm),
            selected = 3,
            onSelect = {},
        )
        FloatingBar(listOf(today, tanks, farm), selected = 1, onSelect = {}, vertical = true)
    }
}
