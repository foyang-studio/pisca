package tech.foyang.pisca.core.domain.engine.stock

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import tech.foyang.pisca.core.domain.engine.Missing
import tech.foyang.pisca.core.domain.engine.Reading
import tech.foyang.pisca.core.domain.engine.RealSpeciesPack
import tech.foyang.pisca.core.domain.engine.map
import tech.foyang.pisca.core.model.Estimate
import tech.foyang.pisca.core.model.EstimateBasis
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

/** G4.11 à G4.20, le tableau de l'ADR-006 §5, puis les règles qui l'entourent (CA-10.6, CA-82.1). */
class DeclaredStockTest {
    private val estimator = StockEstimator(RealSpeciesPack.parameters.mortality)
    private val start = LocalDate(2026, 6, 1)
    private val range = StockEvent.Declared(start, 150, 200)
    private val advised = setOf(StockSignal.CountAdvised)

    private fun day(n: Int) = start.plus(DatePeriod(days = n))

    private fun read(
        vararg events: StockEvent,
        on: Int = 0,
        stocked: Long? = null,
    ) = estimator.read(start, stocked, events.toList(), day(on))

    private fun known(
        vararg events: StockEvent,
        on: Int = 0,
        stocked: Long? = null,
    ) = (read(*events, on = on, stocked = stocked) as StockReading.Known).estimate

    private fun sold(
        count: Long,
        on: Int = 0,
    ) = StockEvent.Sale(day(on), count)

    private fun seen(
        count: Long,
        on: Int = 0,
    ) = StockEvent.PartialCount(day(on), count)

    private fun check(
        low: Long,
        central: Long,
        high: Long,
        signals: Set<StockSignal>,
        actual: StockEstimate,
    ) {
        assertEquals(Estimate(central, low, high), actual.fish)
        assertEquals(signals, actual.signals)
    }

    @Test
    fun `G4_11 - entre 150 et 200, central 175`() {
        check(150, 175, 200, emptySet(), known(range))
        assertEquals(EstimateBasis.Declared, known(range).basis)
    }

    @Test
    fun `G4_12 - 100 jours plus tard, min 142`() = check(142, 175, 200, emptySet(), known(range, on = 100))

    @Test
    fun `G4_13 - 180 vendus, 0 à 20, central 10, comptage conseillé`() = check(0, 10, 20, advised, known(range, sold(180)))

    @Test
    fun `G4_14 - 210 vendus, 0 à 10, central 0, comptage conseillé`() = check(0, 0, 10, advised, known(range, sold(210)))

    @Test
    fun `G4_15 - 160 comptés en partie puis 30 vendus, 130 à 170`() = check(130, 150, 170, emptySet(), known(range, seen(160), sold(30)))

    @Test
    fun `G4_16 - 160 comptés en partie au jour 100, 160 à 200 le jour même`() =
        check(160, 180, 200, emptySet(), known(range, seen(160, on = 100), on = 100))

    @Test
    fun `G4_17 - comptage total 100, partiel 120, 5 vendus, 115 et comptage conseillé`() {
        val estimate = known(StockEvent.Count(start, 100), seen(120), sold(5))
        check(115, 115, 115, advised, estimate)
        assertEquals(EstimateBasis.Count, estimate.basis)
    }

    @Test
    fun `G4_18 - inconnu, 160 comptés en partie puis 30 vendus, au moins 130`() =
        assertEquals(StockReading.Unknown(130), read(seen(160), sold(30)))

    @Test
    fun `G4_19 - 160 comptés en partie au jour 100, lus au jour 200, min 152`() =
        check(152, 180, 200, emptySet(), known(range, seen(160, on = 100), on = 200))

    @Test
    fun `G4_20 - même cas, 30 vendus au jour 150, min 123`() =
        check(123, 150, 170, emptySet(), known(range, seen(160, on = 100), sold(30, on = 150), on = 200))

    @Test
    fun `des ventes au-dessus du bas déclaré mais pas des poissons comptés ne conseillent rien`() =
        check(30, 35, 40, emptySet(), known(range, seen(190), sold(160)))

    @Test
    fun `inconnu - sans comptage partiel, aucun minimum, et tout ce qui en dépend est inconnu`() {
        val reading = read(sold(30))
        assertEquals(StockReading.Unknown(null), reading)
        assertEquals(Reading.unknown(Missing.FishCount), reading.fish.map { it.value * 600 })
        assertEquals(Reading.Known(105_000L), read(range).fish.map { it.value * 600 })
    }

    @Test
    fun `la dernière base fait foi, dans les deux sens`() {
        assertEquals(StockReading.Unknown(null), read(range, StockEvent.DeclaredUnknown(day(1)), on = 1))
        check(90, 90, 90, emptySet(), known(StockEvent.DeclaredUnknown(start), StockEvent.Count(day(1), 90), on = 1))
        check(150, 175, 200, emptySet(), known(sold(40), seen(190), StockEvent.Declared(day(1), 150, 200), on = 1))
        // Un comptage daté d'avant la déclaration, même saisi après elle, ne change pas l'effectif.
        val late = known(StockEvent.Declared(day(2), 150, 200), StockEvent.Count(day(1), 170), on = 2)
        assertEquals(Estimate(175, 150, 200), late.fish)
    }

    @Test
    fun `une vente avant le comptage partiel s'ajoute à ce qu'il prouve, et le plus fort des partiels l'emporte`() {
        check(160, 165, 170, emptySet(), known(range, sold(30), seen(160)))
        check(160, 180, 200, emptySet(), known(range, seen(160), seen(100)))
    }

    @Test
    fun `un second comptage partiel plus fort remplace le premier - calculé avec la formule de l'ADR-006 §5`() {
        // S = 0, P = max(100, 160) = 160. bas = max(150, 0, 160) = 160, haut = max(200, 160) = 200.
        // central = ⌊360 / 2⌋ − 0 = 180, max = 200. min = la plus haute preuve, 160, le jour même.
        check(160, 180, 200, emptySet(), known(range, seen(100), seen(160)))
    }

    @Test
    fun `plus de sorties qu'un comptage partiel n'en prouvait - calculé avec la formule de l'ADR-006 §5`() {
        // S = 190, P = 160. bas = max(150, 190, 160) = 190, haut = max(200, 160) = 200.
        // central = ⌊390 / 2⌋ − 190 = 5, max = 10. Preuves restantes : 150 − 190 et 160 − 190, donc 0. S > max(150, 160).
        check(0, 5, 10, advised, known(range, seen(160), sold(190)))
        // Effectif inconnu : le partiel ne prouve plus rien, « au moins 0 ».
        assertEquals(StockReading.Unknown(0), read(seen(160), sold(190)))
    }

    @Test
    fun `chaque preuve perd ses propres morts non vues`() {
        // La base : 150 − ⌈7,5⌉ = 142. Le partiel de 160 au jour 60, 40 jours avant : 160 − ⌈3,2⌉ = 156.
        assertEquals(156, known(range, seen(160, on = 60), on = 100).fish.low)
        // Un vieux partiel à peine plus haut que la base récente : la base l'emporte.
        assertEquals(StockReading.Unknown(142), read(seen(150), on = 100))
        assertEquals(149, known(range, seen(10, on = 1), on = 1).fish.low)
    }

    @Test
    fun `une déclaration sans valeur commune avec l'estimation d'avant est signalée, pas refusée`() {
        val contradicts = setOf(StockSignal.DeclarationContradicts)
        check(150, 175, 200, contradicts, known(range, stocked = 300))
        check(150, 175, 200, contradicts, known(range, stocked = 100))
        check(150, 175, 200, emptySet(), known(range, stocked = 200))
        check(150, 175, 200, emptySet(), known(StockEvent.Count(start, 150), range))
        check(0, 10, 20, contradicts + advised, known(range, sold(180), stocked = 300))
    }

    @Test
    fun `l'écart d'un comptage se mesure contre le central d'avant, sans écart si l'effectif était inconnu`() {
        assertEquals(-15, read(range).gapTo(160))
        assertNull(read().gapTo(160))
    }

    @Test
    fun `des déclarations impossibles sont refusées`() {
        assertFailsWith<IllegalArgumentException> { StockEvent.Declared(start, 200, 150) }
        assertFailsWith<IllegalArgumentException> { StockEvent.Declared(start, -1, 150) }
        assertFailsWith<IllegalArgumentException> { read(seen(-1)) }
        assertFailsWith<IllegalArgumentException> { estimator.estimate(start, 10, listOf(StockEvent.DeclaredUnknown(start)), start) }
    }

    @Test
    fun `une vente au nombre estimé laisse l'effectif estimé, jusqu'au comptage ou à la déclaration qui suit`() {
        val byWeight = StockEvent.Sale(day(1), 40, estimated = true)
        val sale = known(byWeight, on = 1, stocked = 300)
        assertEquals(setOf(StockSignal.EstimatedSale), sale.signals)
        assertEquals(known(sold(40, on = 1), on = 1, stocked = 300).fish, sale.fish)
        assertEquals(emptySet(), known(sold(40, on = 1), on = 1, stocked = 300).signals)
        assertEquals(setOf(StockSignal.EstimatedSale), known(byWeight, seen(100, on = 2), on = 2, stocked = 300).signals)
        assertEquals(emptySet(), known(byWeight, StockEvent.Count(day(2), 255), on = 2, stocked = 300).signals)
        assertEquals(emptySet(), known(byWeight, StockEvent.Declared(day(2), 200, 280), on = 2, stocked = 300).signals)
        assertEquals(advised + StockSignal.EstimatedSale, known(byWeight, on = 1, stocked = 30).signals)
    }
}
