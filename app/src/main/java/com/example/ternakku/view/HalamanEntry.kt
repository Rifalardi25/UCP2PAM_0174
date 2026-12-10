package com.example.ternakku.view

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

val DAFTAR_JENIS_HEWAN = listOf(
    "Sapi",
    "Kambing",
    "Domba",
    "Kerbau",
    "Ayam",
    "Bebek",
    "Kelinci",
    "Lainnya"
)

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

@OptIn(ExperimentalMaterial3Api::class)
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
    var dropdownJenisExpanded by remember { mutableStateOf(false) }
    var tampilkanDatePicker by remember { mutableStateOf(false) }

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

        ExposedDropdownMenuBox(
            expanded = dropdownJenisExpanded && enabled,
            onExpandedChange = {
                if (enabled) {
                    dropdownJenisExpanded = !dropdownJenisExpanded
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = detailHewan.jenis,
                onValueChange = {},
                readOnly = true,
                label = { Text("Jenis Hewan*") },
                placeholder = { Text("Pilih jenis hewan ternak") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = dropdownJenisExpanded && enabled
                    )
                },
                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = enabled)
                    .fillMaxWidth(),
                enabled = enabled,
                singleLine = true
            )

            ExposedDropdownMenu(
                expanded = dropdownJenisExpanded && enabled,
                onDismissRequest = { dropdownJenisExpanded = false }
            ) {
                DAFTAR_JENIS_HEWAN.forEach { jenisPilihan ->
                    DropdownMenuItem(
                        text = { Text(jenisPilihan) },
                        onClick = {
                            onValueChange(detailHewan.copy(jenis = jenisPilihan))
                            dropdownJenisExpanded = false
                        },
                        contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                    )
                }
            }
        }

        OutlinedTextField(
            value = detailHewan.harga,
            onValueChange = { input ->
                val hanyaAngka = input.filter { it.isDigit() }
                    .trimStart('0')
                    .take(10)
                onValueChange(detailHewan.copy(harga = hanyaAngka))
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            label = { Text(stringResource(R.string.harga_hewan)) },
            supportingText = { Text("Minimal Rp 1 dan maksimal Rp 1.000.000.000") },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )

        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = detailHewan.tanggalLahir,
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(R.string.tanggal_lahir_hewan)) },
                placeholder = { Text("Pilih tanggal (2020 - 2030)") },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (detailHewan.tanggalLahir.isNotEmpty() && enabled) {
                            IconButton(
                                onClick = {
                                    onValueChange(detailHewan.copy(tanggalLahir = ""))
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Hapus tanggal lahir"
                                )
                            }
                        }
                        IconButton(
                            onClick = { if (enabled) tampilkanDatePicker = true },
                            enabled = enabled
                        ) {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = "Pilih tanggal lahir"
                            )
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = enabled,
                singleLine = true
            )

            if (enabled) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(end = 96.dp)
                        .clickable { tampilkanDatePicker = true }
                )
            }
        }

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

    if (tampilkanDatePicker) {
        DialogPilihTanggalLahir(
            tanggalAwal = detailHewan.tanggalLahir,
            onTanggalDipilih = { tanggalBaru ->
                onValueChange(detailHewan.copy(tanggalLahir = tanggalBaru))
                tampilkanDatePicker = false
            },
            onDismiss = { tampilkanDatePicker = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DialogPilihTanggalLahir(
    tanggalAwal: String,
    onTanggalDipilih: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val batasMinMillis = remember {
        Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(2020, Calendar.JANUARY, 1, 0, 0, 0)
        }.timeInMillis
    }

    val batasMaxMillis = remember {
        Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(2030, Calendar.DECEMBER, 31, 23, 59, 59)
        }.timeInMillis
    }

    val initialSelectedMillis = remember(tanggalAwal) {
        konversiStringKeUtcMillis(tanggalAwal)?.coerceIn(batasMinMillis, batasMaxMillis)
    }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialSelectedMillis,
        yearRange = 2020..2030,
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return utcTimeMillis in batasMinMillis..batasMaxMillis
            }

            override fun isSelectableYear(year: Int): Boolean {
                return year in 2020..2030
            }
        }
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val terpilih = datePickerState.selectedDateMillis
                    if (terpilih != null) {
                        onTanggalDipilih(konversiUtcMillisKeString(terpilih))
                    } else {
                        onDismiss()
                    }
                }
            ) {
                Text("Pilih")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}

private fun konversiUtcMillisKeString(utcMillis: Long): String {
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return formatter.format(Date(utcMillis))
}

private fun konversiStringKeUtcMillis(tanggal: String): Long? {
    if (tanggal.isBlank()) return null
    return try {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
            isLenient = false
        }
        formatter.parse(tanggal)?.time
    } catch (_: Exception) {
        null
    }
}