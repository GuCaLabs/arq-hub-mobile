package br.com.gucalabs.arqhub.features.admin.constants

import kotlinx.serialization.Serializable

@Serializable
object AdminGraph

@Serializable
object AdminRoute

@Serializable
object UserListRoute

@Serializable
object UserFormRoute

@Serializable
data class UserDetailRoute(val userId: String)
