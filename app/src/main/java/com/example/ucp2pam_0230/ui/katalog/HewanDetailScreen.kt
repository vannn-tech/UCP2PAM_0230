package com.example.ucp2pam_0230.ui.katalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2pam_0230.R
import com.example.ucp2pam_0230.data.remote.HewanDto
import com.example.ucp2pam_0230.ui.AppViewModelProvider
import com.example.ucp2pam_0230.ui.components.AppIcons
import com.example.ucp2pam_0230.ui.components.ConfirmDeleteDialog
import com.example.ucp2pam_0230.ui.components.ErrorBox
import com.example.ucp2pam_0230.ui.components.LoadingBox
import com.example.ucp2pam_0230.ui.components.UiState
import com.example.ucp2pam_0230.ui.components.formatRupiah
import com.example.ucp2pam_0230.ui.components.formatTanggal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanDetailScreen(
    onBack: () -> Unit,
    onEdit: (Int) -> Unit,
    viewModel: HewanDetailViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showDelete by remember { mutableStateOf(false) }

    // Muat ulang saat kembali dari layar ubah
    LifecycleResumeEffect(Unit) {
        viewModel.load()
        onPauseOrDispose { }
    }
    LaunchedEffect(state.deleted) { if (state.deleted) onBack() }

    val hewan = (state.hewan as? UiState.Success)?.data

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.title_detail)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(AppIcons.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
                actions = {
                    if (hewan != null) {
                        IconButton(onClick = { onEdit(hewan.id) }) {
                            Icon(AppIcons.Edit, contentDescription = stringResource(R.string.cd_edit))
                        }
                        IconButton(onClick = { showDelete = true }) {
                            Icon(AppIcons.Delete, contentDescription = stringResource(R.string.cd_delete))
                        }
                    }
                },
            )
        },
    ) { padding ->
        when (val h = state.hewan) {
            UiState.Loading -> LoadingBox(Modifier.padding(padding))
            is UiState.Error -> ErrorBox(h.message, viewModel::load, Modifier.padding(padding))
            is UiState.Success -> DetailContent(h.data, Modifier.padding(padding))
        }
    }

    if (showDelete && hewan != null) {
        ConfirmDeleteDialog(
            text = stringResource(R.string.delete_confirm, hewan.nama),
            onConfirm = {
                showDelete = false
                viewModel.delete()
            },
            onDismiss = { showDelete = false },
        )
    }
    state.deleteError?.let { message ->
        AlertDialog(
            onDismissRequest = viewModel::clearDeleteError,
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = viewModel::clearDeleteError) { Text(stringResource(R.string.action_ok)) }
            },
        )
    }
}

@Composable
private fun DetailContent(h: HewanDto, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(h.nama, style = MaterialTheme.typography.headlineSmall)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                DetailRow(stringResource(R.string.label_jenis), h.jenis)
                DetailRow(
                    stringResource(R.string.label_tanggal_lahir),
                    h.tanggalLahir?.takeIf { it.isNotBlank() }?.let { formatTanggal(it.take(10)) }
                        ?: stringResource(R.string.not_set),
                )
                DetailRow(stringResource(R.string.label_harga), formatRupiah(h.harga))
                DetailRow(stringResource(R.string.label_status), statusLabel(h.status))
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}
