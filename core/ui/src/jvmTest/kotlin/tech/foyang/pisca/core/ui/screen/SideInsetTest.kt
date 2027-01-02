package tech.foyang.pisca.core.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.dp
import tech.foyang.pisca.core.designsystem.PiscaTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** La barre de gauche ne cache rien : l'en-tête et le corps commencent après elle, et le corps ne s'étire pas. */
@OptIn(ExperimentalTestApi::class)
class SideInsetTest {
    @Test
    fun `l'en-tete et le corps commencent apres la barre, et le corps s'arrete a 640 dp`() {
        for (bar in listOf(112, 0)) {
            runDesktopComposeUiTest(width = 1_000, height = 600) {
                setContent {
                    CompositionLocalProvider(LocalSideInset provides bar.dp) {
                        PiscaTheme {
                            Column {
                                ScreenHeader("Titre", onBack = {})
                                ScreenBody { Spacer(Modifier.testTag("corps").fillMaxWidth().height(10.dp)) }
                            }
                        }
                    }
                }
                val body = onNodeWithTag("corps").getUnclippedBoundsInRoot()
                assertEquals((bar + 16).dp, body.left)
                assertEquals(640.dp, body.right - body.left)
                assertEquals(body.left, onNodeWithText("Titre").getUnclippedBoundsInRoot().left)
                assertTrue(onNodeWithContentDescription("Retour").getUnclippedBoundsInRoot().left >= bar.dp)
            }
        }
    }
}
