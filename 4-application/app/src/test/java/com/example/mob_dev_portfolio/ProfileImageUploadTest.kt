package com.example.mob_dev_portfolio

import android.net.Uri
import com.google.firebase.storage.StorageReference
import org.junit.Test
import org.mockito.Mockito.*

class ProfileImageUploadTest {

    private val mockStorageReference = mock(StorageReference::class.java)
    private val mockChildReference = mock(StorageReference::class.java)

    @Test
    fun `upload profile image successfully`() {
        // Arrange
        val userId = "testUserId"
        val imageUri = mock(Uri::class.java)
        `when`(mockStorageReference.child("profile_images/$userId.jpg")).thenReturn(mockChildReference)

        // Act
        mockChildReference.putFile(imageUri)

        // Assert
        verify(mockChildReference).putFile(imageUri)
    }
}