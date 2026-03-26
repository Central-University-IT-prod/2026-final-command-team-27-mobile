package com.prod.domain.matches.model

import com.prod.domain.common.PageInfo

data class MatchPage(
    val matches: List<Match>,
    val pageInfo: PageInfo? = null
)
