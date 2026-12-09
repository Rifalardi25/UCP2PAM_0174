package com.example.ternakku.view

import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.uicontroller.route.DestinasiEdit
import com.example.ternakku.viewmodel.EditViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditHewanScreen(
    navigateBack: () -> Unit,
    onNavigateUp: () -> Unit,
    onSessionExpired: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current

    LaunchedEffect(viewModel.isSesiBerakhir) {
        if (viewModel.isSesiBerakhir) {
            Toast.makeText(
                context,
                "Sesi Anda telah berakhir. Silakan masuk kembali.",
                Toast.LENGTH_LONG
            ).show()
            viewModel.resetStatusSesi()
            onSessionExpired()
        }
    }

    Scaffold(
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiEdit.titleRes),
                canNavigateBack = true,
                navigateUp = onNavigateUp
            )
        },
        modifier = modifier
    ) { innerPadding ->
        when {
            viewModel.isLoadingAwal -> {
                LoadingScreen(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                )
            }
            viewModel.uiStateHewan.detailHewan.id == 0 && viewModel.pesanError != null -> {
                ErrorScreen(
                    pesan = viewModel.pesanError ?: "",
                    retryAction = viewModel::muatDataEdit,
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                )
            }
            else -> {
                EntryHewanBody(
                    uiStateHewan = viewModel.uiStateHewan,
                    onHewanValueChange = viewModel::updateUiState,
                    onSaveClick = {
                        viewModel.editSatuHewan(
                            onBerhasil = {
                                Toast.makeText(
                                    context,
                                    "Data hewan berhasil diperbarui",
                                    Toast.LENGTH_SHORT
                                ).show()
                                navigateBack()
                            }
                        )
                    },
                    isLoading = viewModel.isMenyimpan,
                    pesanError = viewModel.pesanError,
                    modifier = Modifier
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .fillMaxWidth()
                )
            }
        }
    }
}