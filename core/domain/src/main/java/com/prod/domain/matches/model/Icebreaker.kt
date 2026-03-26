package com.prod.domain.matches.model

data class Icebreaker(
    val question: String,
    val options: List<String>,
    val myAnswer: String? = null,
    val partnerAnswer: String? = null
)
