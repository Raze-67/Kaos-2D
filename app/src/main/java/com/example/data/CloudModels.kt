package com.example.data

import androidx.annotation.Keep
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties

@Keep
@IgnoreExtraProperties
data class CloudUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "البطل",
    val wins: Int = 0,
    val matchesPlayed: Int = 0,
    val unlockedGoldenSkin: Boolean = false,
    val equipGoldenSkin: Boolean = false,
    val selectedHero: String = "scientist",
    val selectedSubject: String = "SCIENCE",
    val selectedSemester: String = "FIRST",
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L,
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "البطل",
    val heroClass: String = "scientist",
    val wins: Int = 0,
    val matchesPlayed: Int = 0,
    val hasGoldenSkin: Boolean = false,
    val updatedAtMillis: Long = 0L,
)

@Keep
@IgnoreExtraProperties
data class LobbyRoom(
    @DocumentId val id: String = "",
    val hostId: String = "",
    val hostName: String = "المضيف",
    val code: String = "",
    val subject: String = "SCIENCE",
    val semester: String = "FIRST",
    val status: String = "waiting",
    val maxPlayers: Int = 10,
    val memberUids: List<String> = emptyList(),
    val memberNames: List<String> = emptyList(),
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L,
)

sealed interface CloudUiState<out T> {
    data object Loading : CloudUiState<Nothing>
    data class Success<T>(val data: T) : CloudUiState<T>
    data class Error(val messageAr: String) : CloudUiState<Nothing>
}
