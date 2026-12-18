package com.example.mobile_apps_s00273433.util

fun validateTitle(title: String): String? =
    if (title.isBlank()) "Name your project"
    else null