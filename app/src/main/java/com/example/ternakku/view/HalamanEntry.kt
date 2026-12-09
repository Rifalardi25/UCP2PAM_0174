package com.example.ternakku.view

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.modeldata.DetailHewan
import com.example.ternakku.modeldata.UIStateHewan
import com.example.ternakku.uicontroller.route.DestinasiEntry
import com.example.ternakku.viewmodel.EntryViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryHewanScreen(
    navigateBack: () -> Unit,
    onSessionExpired: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntryViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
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
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiEntry.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack,
                scrollBehavior = scrollBehavior
            )
        }
    ) { innerPadding ->
        EntryHewanBody(
            uiStateHewan = viewModel.uiStateHewan,
            onHewanValueChange = viewModel::updateUiState,
            onSaveClick = {
                viewModel.tambahHewan(
                    onBerhasil = {
                        Toast.makeText(
                            context,
                            "Data hewan berhasil ditambahkan",
                            Toast.LENGTH_SHORT
                        ).show()
                        navigateBack()
                    }
                )
            },
            isLoading = viewModel.isLoading,
            pesanError = viewModel.pesanError,
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
        )
    }
}

@Composable
fun EntryHewanBody(
    uiStateHewan: UIStateHewan,
    onHewanValueChange: (DetailHewan) -> Unit,
    onSaveClick: () -> Unit,
    isLoading: Boolean,
    pesanError: String?,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium)),
        modifier = modifier.padding(dimensionResource(id = R.dimen.padding_medium))
    ) {
        FormTambahHewan(
            detailHewan = uiStateHewan.detailHewan,
            onValueChange = onHewanValueChange,
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        )

        if (pesanError != null) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = pesanError,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_medium))
                )
            }
        }

        Button(
            onClick = onSaveClick,
            enabled = uiStateHewan.isEntryValid && !isLoading,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text(stringResource(R.string.btn_submit))
            }
        }
    }
}

@Composable
fun FormTambahHewan(
    detailHewan: DetailHewan,
    modifier: Modifier = Modifier,
    onValueChange: (DetailHewan) -> Unit = {},
    enabled: Boolean = true
) {
    val pilihanStatus = listOf(
        stringResource(R.string.status_tersedia),
        stringResource(R.string.status_terjual)
    )

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium))
    ) {
        OutlinedTextField(
            value = detailHewan.nama,
            onValueChange = { onValueChange(detailHewan.copy(nama = it)) },
            label = { Text(stringResource(R.string.nama_hewan)) },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )

        OutlinedTextField(
            value = detailHewan.jenis,
            onValueChange = { onValueChange(detailHewan.copy(jenis = it)) },
            label = { Text(stringResource(R.string.jenis_hewan)) },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )

        OutlinedTextField(
            value = detailHewan.harga,
            onValueChange = { input ->
                val hanyaAngka = input.filter { it.isDigit() }
                onValueChange(detailHewan.copy(harga = hanyaAngka))
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Next
            ),
            label = { Text(stringResource(R.string.harga_hewan)) },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )

        OutlinedTextField(
            value = detailHewan.tanggalLahir,
            onValueChange = { onValueChange(detailHewan.copy(tanggalLahir = it)) },
            label = { Text(stringResource(R.string.tanggal_lahir_hewan)) },
            placeholder = { Text("Contoh: 2024-05-20") },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(R.string.status_hewan),
                style = MaterialTheme.typography.labelLarge
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                pilihanStatus.forEach { opsi ->
                    Row(
                        modifier = Modifier.selectable(
                            selected = detailHewan.status == opsi,
                            enabled = enabled,
                            onClick = { onValueChange(detailHewan.copy(status = opsi)) }
                        ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = detailHewan.status == opsi,
                            enabled = enabled,
                            onClick = { onValueChange(detailHewan.copy(status = opsi)) }
                        )
                        Text(text = opsi.replaceFirstChar { it.uppercase() })
                    }
                }
            }
        }

        Text(
            text = stringResource(R.string.required_field),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        HorizontalDivider(
            thickness = 1.dp,
            color = DividerDefaults.color
        )
    }
}