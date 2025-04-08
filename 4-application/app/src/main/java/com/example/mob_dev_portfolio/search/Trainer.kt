package com.example.mob_dev_portfolio.search

import android.os.Parcelable
import com.google.firebase.firestore.DocumentSnapshot
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

//Set Parcelize annotation to be able to parse object through intents
//Set Serializable annotation to store object into dataStore for back-up if firebase breaks
@Parcelize
@Serializable
data class Trainer(
    val id: String = "",
    val name: String = "",
    val location: String = "",
    val specialty: String = "",
    val imageUrls: List<String>,
    var distance: Double = -1.0,
    val pricePerHour: Int = 0,
    val profileImage: String = "",
    val email: String = "",
    val bio: String = ""
    ) : Parcelable
    {
        companion object {
            fun fromDocument(doc: DocumentSnapshot): Trainer {
                return Trainer(
                    id = doc.id,
                    name = doc.getString("username") ?: "",
                    specialty = doc.getString("specialty") ?: "",
                    location = doc.getString("postcode") ?: "",
                    pricePerHour = (doc.getLong("price") as? Number)?.toInt() ?: 0,
                    profileImage = doc.getString("profileImage") ?: "",
                    imageUrls = (doc.get("imageUrls") as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
                    email = doc.getString("email") ?: "",
                    bio = doc.getString("bio") ?: ""
                )
            }
        }
    }