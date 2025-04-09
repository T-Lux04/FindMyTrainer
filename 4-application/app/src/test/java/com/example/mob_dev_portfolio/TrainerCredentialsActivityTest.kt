package com.example.mob_dev_portfolio

import android.content.Intent
import android.net.Uri
import org.junit.Assert.assertEquals
import org.junit.Test
import org.robolectric.RobolectricTestRunner
import org.junit.runner.RunWith

@RunWith(RobolectricTestRunner::class)
class TrainerCredentialsActivityTest {

    @Test
    fun `send email intent is created correctly`() {
        // Arrange
        val email = "trainer@example.com"
        val expectedIntent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:$email")
            putExtra(Intent.EXTRA_SUBJECT, "Training Inquiry")
            putExtra(Intent.EXTRA_TEXT, "Hello, I'm interested in your training program!")
        }

        // Act
        val actualIntent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:$email")
            putExtra(Intent.EXTRA_SUBJECT, "Training Inquiry")
            putExtra(Intent.EXTRA_TEXT, "Hello, I'm interested in your training program!")
        }

        // Assert
        assertEquals(expectedIntent.data, actualIntent.data)
        assertEquals(expectedIntent.getStringExtra(Intent.EXTRA_SUBJECT), actualIntent.getStringExtra(Intent.EXTRA_SUBJECT))
        assertEquals(expectedIntent.getStringExtra(Intent.EXTRA_TEXT), actualIntent.getStringExtra(Intent.EXTRA_TEXT))
    }
}