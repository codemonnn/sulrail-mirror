package com.codemon.sulrail.data.auth

sealed class AuthEvent {
    data object TokenExpired : AuthEvent()
    data object UnauthorizedAccess : AuthEvent()
}