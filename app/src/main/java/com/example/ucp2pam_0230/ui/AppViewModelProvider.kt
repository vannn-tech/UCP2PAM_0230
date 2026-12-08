package com.example.ucp2pam_0230.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ucp2pam_0230.UcpApp
import com.example.ucp2pam_0230.ui.auth.LoginViewModel
import com.example.ucp2pam_0230.ui.auth.RegisterViewModel
import com.example.ucp2pam_0230.ui.katalog.HewanDetailViewModel
import com.example.ucp2pam_0230.ui.katalog.HewanFormViewModel
import com.example.ucp2pam_0230.ui.katalog.KatalogViewModel

fun CreationExtras.app(): UcpApp =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as UcpApp

/** Pabrik ViewModel tunggal; Composable tidak memanggil API secara langsung. */
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer { LoginViewModel(app().container.authRepository) }
        initializer { RegisterViewModel(app().container.authRepository) }
        initializer { KatalogViewModel(app().container.hewanRepository, app().container.authRepository) }
        initializer { HewanDetailViewModel(createSavedStateHandle(), app().container.hewanRepository) }
        initializer { HewanFormViewModel(createSavedStateHandle(), app().container.hewanRepository) }
    }
}
