package com.codemon.sulrail.data.remote.dto.mate

import com.google.gson.annotations.SerializedName

data class BookmarkCreateRequest(
    @SerializedName("id")
    val id: Long // 동행 구인 글 ID
)