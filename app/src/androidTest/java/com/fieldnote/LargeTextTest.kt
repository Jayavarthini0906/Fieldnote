package com.fieldnote

import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.*
import androidx.lifecycle.ViewModelProvider
import org.junit.Rule
import org.junit.Test
import java.time.*

class LargeTextTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    @Test fun narrowScreenSupportsFilteringAndOutcomeSelection() {
        val data = Journal(Day(LocalDate.now(), ZoneId.systemDefault()), listOf(
            Visit("1", "Asha Stores", Outcome.ORDER, "Deliver before Friday.", 0, SyncStatus.PENDING),
            Visit("2", "Mercado Central de Abastos y Provisiones", Outcome.CLOSED, "", 0, SyncStatus.SYNCED),
            Visit("3", "花屋", Outcome.FOLLOW_UP, "", 0, SyncStatus.FAILED)
        ))
        val form = mutableStateOf(false)
        ui.runOnUiThread {
            val vm = ViewModelProvider(ui.activity)[VisitsViewModel::class.java]
            ui.activity.setContent {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 1.6f)) {
                    JournalTheme(Palette.Clay) {
                        Surface(Modifier.width(320.dp).fillMaxHeight()) {
                            if (form.value) Fieldnote(vm, Palette.Clay)
                            else Box(Modifier.padding(horizontal = 20.dp).systemBarsPadding()) {
                                JournalPage(data, false, false, {}, {})
                            }
                        }
                    }
                }
            }
        }
        ui.onNodeWithText("All (3)").assertIsDisplayed()
        ui.onNodeWithContentDescription("Filter visits").performClick()
        ui.onNodeWithText("To sync").performClick()
        ui.onNodeWithText("To sync (2)").assertExists()
        ui.onNodeWithText("Mercado Central de Abastos y Provisiones").assertDoesNotExist()
        ui.onNodeWithText("Asha Stores").performScrollTo().assertIsDisplayed()
        ui.runOnIdle { form.value = true }
        ui.onNodeWithText("Log a visit").performClick()
        ui.onNodeWithText("Shop closed").performScrollTo().performClick().assertIsSelected()
    }
}
