package com.example.ucp2pam_0230.ui.katalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2pam_0230.R
import com.example.ucp2pam_0230.ui.AppViewModelProvider
import com.example.ucp2pam_0230.ui.components.DateField
import com.example.ucp2pam_0230.ui.components.FormField
import com.example.ucp2pam_0230.ui.components.FormScaffold

@Composable
fun HewanFormScreen(
    onBack: () -> Unit,
    viewModel: HewanFormViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.done) { if (state.done) onBack() }

    FormScaffold(
        title = stringResource(if (viewModel.isEdit) R.string.title_ubah else R.string.title_tambah),
        onBack = onBack,
        loading = state.loading,
        loadError = state.loadError,
        onRetry = viewModel::load,
        saving = state.saving,
        saveError = state.saveError,
        onSave = viewModel::save,
    ) {
        FormField(
            value = state.nama,
            onValueChange = viewModel::onNama,
            label = stringResource(R.string.label_nama),
            errorRes = state.namaError,
        )
        FormField(
            value = state.jenis,
            onValueChange = viewModel::onJenis,
            label = stringResource(R.string.label_jenis),
            errorRes = state.jenisError,
        )
        DateField(
            value = state.tanggalLahir,
            onValueChange = viewModel::onTanggalLahir,
            label = stringResource(R.string.label_tanggal_lahir),
        )
        FormField(
            value = state.harga,
            onValueChange = viewModel::onHarga,
            label = stringResource(R.string.label_harga),
            errorRes = state.hargaError,
            keyboardType = KeyboardType.Number,
        )
        Text(
            stringResource(R.string.label_status),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(top = 8.dp),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = state.status == "tersedia",
                onClick = { viewModel.onStatus("tersedia") },
                label = { Text(stringResource(R.string.status_tersedia)) },
            )
            FilterChip(
                selected = state.status == "terjual",
                onClick = { viewModel.onStatus("terjual") },
                label = { Text(stringResource(R.string.status_terjual)) },
            )
        }
    }
}
