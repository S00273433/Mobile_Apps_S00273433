package com.example.mobile_apps_s00273433.ui.theme.navigation

const val NO_ID = -1L
const val ARG_PROJECT_ID = "projectId"

// routes for the navhost
object Routes {
    const val LIST = "list"
    const val EDIT = "edit?$ARG_PROJECT_ID={$ARG_PROJECT_ID}" // no id creates a new project item
    const val DETAIL = "detail/{$ARG_PROJECT_ID}"
    const val TOOLS = "tools/{$ARG_PROJECT_ID}"
    const val CAMERA = "camera/{$ARG_PROJECT_ID}"
    fun edit(id: Long = NO_ID) = "edit?$ARG_PROJECT_ID=$id"
    fun detail(id: Long) = "detail/$id"
    fun tools(id: Long) = "tools/$id"
    fun camera(id: Long) = "camera/$id"
}

//i might change this to the modern type-safe approach later on