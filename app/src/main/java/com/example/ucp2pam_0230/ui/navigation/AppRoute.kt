package com.example.ucp2pam_0230.ui.navigation

/** Seluruh rute aplikasi dalam satu enum. */
enum class AppRoute(val pattern: String) {
    LOGIN("login"),
    REGISTER("register"),
    KATALOG("katalog"),
    DETAIL("detail/{id}"),
    FORM("form?id={id}"),
}

const val ARG_ID = "id"
const val NO_ID = -1

fun detailRoute(id: Int) = "detail/$id"
fun formRoute(id: Int? = null) = "form?id=${id ?: NO_ID}"
