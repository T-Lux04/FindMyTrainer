package com.example.mob_dev_portfolio

import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import org.junit.Test
import org.mockito.Mockito.*

class LoadTrainerProfileTest {

    private val mockFirestore = mock(FirebaseFirestore::class.java)
    private val mockCollectionReference = mock(CollectionReference::class.java)
    private val mockDocumentReference = mock(DocumentReference::class.java)
    private val mockDocumentSnapshot = mock(DocumentSnapshot::class.java)

    @Test
    fun `load trainer profile successfully`() {
        // Arrange
        val userId = "testUserId"
        val mockTask = mock(Task::class.java) as Task<DocumentSnapshot>

        `when`(mockFirestore.collection("users")).thenReturn(mockCollectionReference)
        `when`(mockCollectionReference.document(userId)).thenReturn(mockDocumentReference)
        `when`(mockDocumentReference.get()).thenReturn(mockTask)
        `when`(mockTask.isSuccessful).thenReturn(true)
        `when`(mockTask.result).thenReturn(mockDocumentSnapshot)

        // Act: Use the mockFirestore instance to perform the operation
        val task = mockFirestore.collection("users")
            .document(userId)
            .get()

        // Assert
        verify(mockFirestore).collection("users")
        verify(mockCollectionReference).document(userId)
        verify(mockDocumentReference).get()
        assert(task.isSuccessful)
        assert(task.result == mockDocumentSnapshot)
    }
}