package com.example.ucp2pam_0230.ui.katalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.ucp2pam_0230.ui.components.EmptyBox
import com.example.ucp2pam_0230.ui.components.ErrorBox
import com.example.ucp2pam_0230.ui.components.LoadingBox
import com.example.ucp2pam_0230.ui.components.SearchField
import com.example.ucp2pam_0230.ui.components.formatRupiah

@Composable
fun statusLabel(status: String): String = when (status) {
    "tersedia" -> stringResource(R.string.status_tersedia)
    "terjual" -> stringResource(R.string.status_terjual)
    else -> status
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KatalogScreen(
    onOpenDetail: (Int) -> Unit,
    onAdd: () -> Unit,
    viewModel: KatalogViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // Muat ulang setiap layar tampil, misalnya setelah menambah, mengubah, atau menghapus
    LifecycleResumeEffect(Unit) {
        viewModel.reload()
        onPauseOrDispose { }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.title_katalog)) },
                actions = {
                    TextButton(onClick = viewModel::logout) { Text(stringResource(R.string.action_logout)) }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) {
                Icon(AppIcons.Add, contentDescription = stringResource(R.string.cd_add))
            }
        },
    ) { padding ->
        Column(Modifier.padding(padding)) {
            SearchField(
                value = state.query,
                onValueChange = viewModel::onQuery,
                placeholder = stringResource(R.string.search_hewan),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
            when {
                state.loading -> LoadingBox()
                state.error != null && state.items.isEmpty() ->
                    ErrorBox(state.error.orEmpty(), onRetry = viewModel::reload)
                else -> PullToRefreshBox(
                    isRefreshing = state.refreshing,
                    onRefresh = viewModel::reload,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (state.visible.isEmpty()) {
                            val text = if (state.items.isEmpty()) R.string.empty_katalog else R.string.empty_search
                            item { EmptyBox(stringResource(text), Modifier.fillParentMaxSize()) }
                        }
                        items(state.visible, key = { it.id }) { h ->
                            HewanCard(h, onClick = { onOpenDetail(h.id) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HewanCard(h: HewanDto, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(h.nama, style = MaterialTheme.typography.titleMedium)
            Text(h.jenis, style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    formatRupiah(h.harga),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    statusLabel(h.status),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (h.status == "tersedia") {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                )
            }
        }
    }
}
