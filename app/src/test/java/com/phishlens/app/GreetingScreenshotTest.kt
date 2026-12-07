package com.phishlens.app

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.phishlens.app.model.ThreatRadarStats
import com.phishlens.app.ui.components.PhishLensHeader
import com.phishlens.app.ui.components.ThreatRadarCard
import com.phishlens.app.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun greeting_screenshot() {
    composeTestRule.setContent {
      MyApplicationTheme {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
          PhishLensHeader(title = "PhishLens")
          ThreatRadarCard(
            stats = ThreatRadarStats(
              threatStatus = "Elevated",
              regionalAlertHeadline = "High volume of 'Bank Reward' & 'Toll Fee' SMS scams detected today.",
              totalScansCount = 14,
              threatsBlockedCount = 5,
              suspiciousCount = 3,
              safeCount = 6
            )
          )
        }
      }
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
  }
}

