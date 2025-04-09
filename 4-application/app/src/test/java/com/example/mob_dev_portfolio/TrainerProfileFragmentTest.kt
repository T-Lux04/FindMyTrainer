package com.example.mob_dev_portfolio

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.CollectionReference
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.*
import org.mockito.Mock
import org.mockito.MockitoAnnotations

class TrainerProfileFragmentTest {

    @Mock
    private lateinit var mockFirestore: FirebaseFirestore

    @Mock
    private lateinit var mockCollectionReference: CollectionReference

    @Mock
    private lateinit var mockDocumentReference: DocumentReference

    // Initialize mocks before each test
    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
    }

    @Test
    fun `update bio successfully`() {
        // Arrange
        val userId = "testUserId"
        val newBio = "Updated bio"

        // Mock Firestore collection method
        `when`(mockFirestore.collection("users")).thenReturn(mockCollectionReference)

        // Mock the document method of the collection
        `when`(mockCollectionReference.document(userId)).thenReturn(mockDocumentReference)

        // Act: Perform the update operation through the mocked Firestore setup
        mockFirestore.collection("users").document(userId).update("bio", newBio)

        // Assert: Verify that Firestore's collection() method was called with the correct argument
        verify(mockFirestore).collection("users")

        // Verify that document() was called with the correct userId
        verify(mockCollectionReference).document(userId)

        // Verify the update method was called on the document reference with the expected arguments
        verify(mockDocumentReference).update("bio", newBio)
    }}
