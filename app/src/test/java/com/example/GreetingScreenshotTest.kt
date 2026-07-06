package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.data.model.DonorEntity
import com.example.ui.screens.DonorCard
import com.example.ui.theme.MyApplicationTheme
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
  fun donor_card_screenshot() {
    val mockDonor = DonorEntity(
        fullName = "Sajjad Hossain",
        bloodGroup = "B+",
        gender = "Male",
        phone = "+8801711122233",
        division = "Dhaka",
        district = "Dhaka",
        area = "Mirpur 10",
        lastDonationDate = "2026-01-05",
        isAvailable = true,
        rating = 4.9f
    )

    composeTestRule.setContent {
      MyApplicationTheme {
        DonorCard(donor = mockDonor, onContactClick = {})
      }
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
  }
}
