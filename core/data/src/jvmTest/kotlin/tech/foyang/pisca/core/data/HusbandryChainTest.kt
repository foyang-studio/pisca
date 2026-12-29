package tech.foyang.pisca.core.data

import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import tech.foyang.pisca.core.data.HusbandryFixture.Companion.TODAY
import tech.foyang.pisca.core.data.HusbandryFixture.Companion.meal
import tech.foyang.pisca.core.domain.engine.Reading
import tech.foyang.pisca.core.domain.engine.meal.Appetite
import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity
import tech.foyang.pisca.core.domain.engine.meal.MealBasis
import tech.foyang.pisca.core.domain.engine.meal.MealPlanRequest
import tech.foyang.pisca.core.domain.engine.meal.MealPlanner
import tech.foyang.pisca.core.domain.engine.meal.TankFeeding
import tech.foyang.pisca.core.domain.engine.stock.StockReading
import tech.foyang.pisca.core.domain.engine.stock.TakeoverRefusal
import tech.foyang.pisca.core.domain.engine.twin.EngagedCost
import tech.foyang.pisca.core.domain.husbandry.BatchDraft
import tech.foyang.pisca.core.domain.husbandry.EntryKind
import tech.foyang.pisca.core.domain.husbandry.HusbandryEntry
import tech.foyang.pisca.core.domain.husbandry.HusbandryRefusal
import tech.foyang.pisca.core.domain.husbandry.Takeover
import tech.foyang.pisca.core.domain.husbandry.WeighingSample
import tech.foyang.pisca.core.domain.husbandry.fedMeals
import tech.foyang.pisca.core.domain.husbandry.weighings
import tech.foyang.pisca.core.model.CurrencyCode
import tech.foyang.pisca.core.model.Estimate
import tech.foyang.pisca.core.model.Money
import tech.foyang.pisca.core.model.RecordSource
import tech.foyang.pisca.core.model.species.FeedingMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours

/**
 * Le test de chaîne de l'élevage (tests.md §2.1) : base vide, vrais dépôts, vrais moteurs, aucune doublure. Chaque étape
 * est vérifiée sur ce que lit la suivante.
 */
class HusbandryChainTest {
    @Test
    fun `base vide, lot, repas, ventes, comptage, et le moteur relit le bon effectif`() =
        runTest {
            with(HusbandryFixture.create()) {
                val batch = start()
                assertEquals(300, batch.fish())

                for (rank in 1..4) batch.record(meal(FeedQuantity.Grams(500L + rank), rank))
                batch.record(HusbandryEntry.Deaths(22))
                batch.record(HusbandryEntry.Sale(40))
                assertEquals(238, batch.fish())

                // Le lendemain, le plan propose ce qui a été donné la veille, repas par repas.
                base.clock.advance(1.days)
                val tomorrow = LocalDate(2027, 1, 12)
                val plan =
                    MealPlanner(RealSpeciesPack.parameters).plan(
                        MealPlanRequest(
                            date = tomorrow,
                            fishCount = batch.fish(tomorrow),
                            weightG = 600.0,
                            feeding = TankFeeding(FeedingMode.Satiety, (1..4).map { LocalTime(6 + it, 0) }),
                            history = batch.events().fedMeals(),
                        ),
                    )
                assertEquals((501L..504L).map { Reading.Known(FeedQuantity.Grams(it)) }, plan.meals.map { it.quantity })
                assertEquals(setOf<MealBasis>(MealBasis.SameMeal(TODAY)), plan.meals.map { it.basis }.toSet())

                // Un comptage remplace l'estimation ; une vente faite après, le même jour, s'en retire.
                batch.record(HusbandryEntry.Count(230))
                batch.record(HusbandryEntry.Sale(30))
                val reading = batch.stock(tomorrow) as StockReading.Known
                assertEquals(Estimate(200L, 200L, 200L), reading.estimate.fish)
            }
        }

    private val xaf = CurrencyCode.XAF

    @Test
    fun `reprise de 05 §8 - 300 alevins, 22 morts, 40 vendus, le jumeau et le coût engagé relisent les totaux`() =
        runTest {
            with(HusbandryFixture.create()) {
                val header = BatchDraft(tank.id, LocalDate(2026, 7, 20), 300, 6, Money(100, xaf), 1_000)
                val costs = HusbandryEntry.OpeningCosts(9, Money(19_500, xaf), Money(63_500, xaf))
                val sale = HusbandryEntry.Sale(40, 24_000, Money(60_000, xaf))
                val id = base.batches.takeOver(farm.id, Takeover(header, 22, sale, meanWeightG = 600, costs = costs)).id
                val batch = checkNotNull(base.batches.batch(farm.id, id))

                assertEquals(header, batch.details)
                assertEquals(238, batch.fish())
                val events = batch.events()
                assertEquals(setOf(RecordSource.Takeover), events.map { it.source }.toSet())
                assertEquals(listOf(600.0), events.weighings(header.stockedOn).map { it.meanG })
                assertEquals(listOf(175), events.weighings(header.stockedOn).map { it.day })
                assertEquals(sale, events.single { it.entry.kind == EntryKind.Sale }.entry)
                val read = events.firstNotNullOf { it.entry as? HusbandryEntry.OpeningCosts }
                val engaged =
                    EngagedCost.of(
                        checkNotNull(batch.details.stockedCount),
                        checkNotNull(batch.details.fingerlingPrice),
                        read.feedBags,
                        read.bagPrice,
                        read.otherSpending,
                    )
                // 300 × 100 + 9 × 19 500 + 63 500.
                assertEquals(Money(269_000, xaf), engaged)
            }
        }

    @Test
    fun `une reprise impossible est refusée avec ses nombres, sauf si l'effectif du jour est déclaré`() =
        runTest {
            with(HusbandryFixture.create()) {
                val sale = HusbandryEntry.Sale(279)
                HusbandryFixture.assertRefused(HusbandryRefusal.ImpossibleTakeover(TakeoverRefusal(300, 22, 279))) {
                    base.batches.takeOver(farm.id, Takeover(draft(), 22, sale))
                }
                assertEquals(0, base.count("batch"))
                val declared = HusbandryEntry.StockDeclared(150L..200L)
                val batch = base.batches.takeOver(farm.id, Takeover(draft(), 22, sale, stock = declared))
                assertEquals(Estimate(175L, 150L, 200L), (batch.stock() as StockReading.Known).estimate.fish)
            }
        }

    @Test
    fun `une vente d'avant la reprise corrigée ne touche pas l'effectif déclaré le jour de la reprise`() =
        runTest {
            with(HusbandryFixture.create()) {
                val takeover = Takeover(draft(null), sale = HusbandryEntry.Sale(40), stock = HusbandryEntry.StockDeclared(150L..200L))
                val batch = base.batches.takeOver(farm.id, takeover)
                base.clock.advance(2.hours)
                val sale = batch.events().single { it.entry.kind == EntryKind.Sale }
                base.journal.reverse(farm.id, batch.id, sale)
                base.journal.record(farm.id, batch.id, HusbandryEntry.Sale(60), sale.at, RecordSource.Takeover)

                assertEquals(175, batch.fish())
                assertEquals(60, batch.totals().sold)
            }
        }

    @Test
    fun `des ventes connues en kg seulement rendent l'effectif inconnu jusqu'au prochain comptage`() =
        runTest {
            with(HusbandryFixture.create()) {
                val batch = base.batches.takeOver(farm.id, Takeover(draft(), 22, HusbandryEntry.Sale(null, 24_000)))
                assertEquals(StockReading.Unknown(null), batch.stock())
                assertEquals(1, batch.totals().salesWithoutCount)
                batch.record(HusbandryEntry.Count(130, partial = true))
                assertEquals(StockReading.Unknown(130), batch.stock())
                batch.record(HusbandryEntry.Count(236))
                assertEquals(236, batch.fish())
            }
        }

    @Test
    fun `des ventes en kg avec une fourchette donnée à la reprise - la fourchette sert de base, rien n'est inconnu`() =
        runTest {
            with(HusbandryFixture.create()) {
                val declared = HusbandryEntry.StockDeclared(150L..200L)
                val takeover = Takeover(draft(), 22, HusbandryEntry.Sale(null, 24_000), stock = declared)
                val batch = base.batches.takeOver(farm.id, takeover)
                assertEquals(Estimate(175L, 150L, 200L), (batch.stock() as StockReading.Known).estimate.fish)
            }
        }

    @Test
    fun `un événement annulé ne compte plus dans l'effectif, ni dans les pesées`() =
        runTest {
            with(HusbandryFixture.create()) {
                val batch = start()
                val sale = batch.record(HusbandryEntry.Sale(40))
                val count = batch.record(HusbandryEntry.Count(200))
                val weighing = batch.record(HusbandryEntry.Weighing(WeighingSample.Together(10, 6_000)))
                assertEquals(200, batch.fish())
                base.journal.reverse(farm.id, batch.id, count)
                assertEquals(260, batch.fish())
                base.journal.reverse(farm.id, batch.id, sale)
                assertEquals(300, batch.fish())
                base.journal.reverse(farm.id, batch.id, weighing)
                assertEquals(emptyList(), batch.events().weighings(batch.details.stockedOn))
            }
        }

    @Test
    fun `l'appétit d'un repas annulé ne compte plus, même si le repas est marqué de nouveau`() =
        runTest {
            with(HusbandryFixture.create()) {
                val batch = start()
                val fed = batch.record(meal(FeedQuantity.Grams(500)))
                val refused = HusbandryEntry.Appetite(fed.id, Appetite.Refused)
                batch.record(refused)
                base.journal.reverse(farm.id, batch.id, fed)
                assertEquals(emptyList(), batch.events().fedMeals())
                HusbandryFixture.assertRefused(HusbandryRefusal.UnknownEvent) { batch.record(refused) }
                val again = meal(FeedQuantity.Grams(600))
                batch.record(again)
                assertEquals(listOf(again.meal), batch.events().fedMeals())
            }
        }

    @Test
    fun `sans nombre de départ ni comptage, l'effectif est inconnu et les morts s'enregistrent quand même`() =
        runTest {
            with(HusbandryFixture.create()) {
                val batch = start(count = null)
                batch.record(HusbandryEntry.Deaths(3))
                assertEquals(StockReading.Unknown(null), batch.stock())
                assertEquals(3, batch.totals().deaths)
            }
        }

    @Test
    fun `l'horloge recule avant le dernier événement - l'effectif se lit encore`() =
        runTest {
            with(HusbandryFixture.create()) {
                val batch = start()
                batch.record(HusbandryEntry.Deaths(5))
                assertEquals(295, batch.fish(today = LocalDate(2026, 12, 1)))
            }
        }

    @Test
    fun `l'appétit noté après le repas revient avec lui, le dernier noté l'emporte`() =
        runTest {
            with(HusbandryFixture.create()) {
                val batch = start()
                val fed = batch.record(meal(FeedQuantity.Grams(500)))
                batch.record(HusbandryEntry.Appetite(fed.id, Appetite.Leftover))
                val last = batch.record(HusbandryEntry.Appetite(fed.id, Appetite.Refused))
                assertEquals(listOf<Appetite?>(Appetite.Refused), batch.events().fedMeals().map { it.appetite })
                base.journal.reverse(farm.id, batch.id, last)
                assertEquals(listOf<Appetite?>(Appetite.Leftover), batch.events().fedMeals().map { it.appetite })
                assertTrue(batch.events().single { it.id == last.id }.reversed)
            }
        }
}
