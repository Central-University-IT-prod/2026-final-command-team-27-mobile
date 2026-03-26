package com.prod.domain.conversations.model

import com.prod.domain.common.PageInfo

data class MessagePage(
    val messages: List<Message>,
    val pageInfo: PageInfo? = null
)
