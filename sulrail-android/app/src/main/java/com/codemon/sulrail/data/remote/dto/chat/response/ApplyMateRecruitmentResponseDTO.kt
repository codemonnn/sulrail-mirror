package com.codemon.sulrail.data.remote.dto.chat.response

import com.google.gson.annotations.SerializedName

data class ApplyMateRecruitmentResponseDTO(

    @SerializedName("success")
    val success: Boolean,

    @SerializedName("chatRoomId")
    val chatRoomId: Long
)