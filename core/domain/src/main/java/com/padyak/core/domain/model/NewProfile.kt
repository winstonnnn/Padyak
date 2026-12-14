package com.padyak.core.domain.model

/** What we ask a new rider when they create an account. */
data class NewProfile(
    val name: String,
    val location: String, // town, e.g. "Alcala"
    val clubName: String, // optional, can be blank
)
