package tech.foyang.pisca.core.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class RouteCodecTest {
    @Test
    fun chaqueRouteSeRelitIdentique() {
        val routes =
            listOf(
                Route.Today,
                Route.Welcome,
                Route.NewerData,
                Route.Search,
                Route.Tanks,
                Route.TankDetail(TankId.new()),
                Route.Stocking(TankId.new()),
                Route.FeedingMethod(TankId.new()),
                Route.Help,
                Route.HelpArticle("tank"),
                Route.HelpArticle("a:b"),
                Route.Appearance(),
                Route.Settings,
                Route.FarmSettings(),
            ) +
                SettingKey.entries.map { it.route() }
        assertEquals(routes, routes.map { RouteCodec.decode(RouteCodec.encode(it)) })
    }

    @Test
    fun uneRouteInconnueEstIgnoree() {
        assertNull(RouteCodec.decode("disparue"))
        assertNull(RouteCodec.decode("help-article:"))
        assertNull(RouteCodec.decode("tank:"))
        assertNull(RouteCodec.decode("stocking:"))
        assertNull(RouteCodec.decode("stocking:pas-un-bac"))
        assertEquals(Route.Appearance(), RouteCodec.decode("appearance:ReglageDisparu"))
    }
}
