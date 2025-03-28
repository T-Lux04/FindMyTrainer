package com.example.mob_dev_portfolio.search

import android.os.Parcelable
import com.google.firebase.firestore.DocumentSnapshot
import kotlinx.parcelize.Parcelize

@Parcelize
data class Trainer(
    val id: String = "",
    val name: String = "",
    val location: String = "",
    val specialty: String = "",
    var distance: Double = Double.MAX_VALUE,
    val pricePerHour: Int = 0,
    val profileImage: String = ""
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
                    profileImage = doc.getString("profileImage") ?: ""
                )
            }
        }
    }