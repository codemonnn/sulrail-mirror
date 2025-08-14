package com.codemon.sulrail.data.remote.dto.mate.request

import com.google.gson.annotations.SerializedName

data class BookmarkCreateRequestDTO(
    @SerializedName("id")
    val id: Long // 동행 구인 글 ID
)