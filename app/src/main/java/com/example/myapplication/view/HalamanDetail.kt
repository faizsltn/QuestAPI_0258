package com.example.myapplication.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.modeldata.DataSiswa
import com.example.myapplication.uicontroller.route.DestinasiDetail
import com.example.myapplication.viewmodel.DetailViewModel
import com.example.myapplication.viewmodel.PenyediaViewModel
import com.example.myapplication.viewmodel.StatusUIDetail
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailSiswaScreen(
    navigateToEditItem: (Int) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    var deleteConfirmationRequired by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            SiswaTopAppBar(
                title = stringResource(DestinasiDetail.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },
        floatingActionButton = {
            if (viewModel.statusUIDetail is StatusUIDetail.Success) {
                val siswa = (viewModel.statusUIDetail as StatusUIDetail.Success).satusiswa
                FloatingActionButton(
                    onClick = { navigateToEditItem(siswa.id) },
                    modifier = Modifier.padding(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Data"
                    )
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        DetailBody(
            statusUIDetail = viewModel.statusUIDetail,
            onRetry = { viewModel.getSatuSiswa() },
            onDelete = {
                coroutineScope.launch {
                    viewModel.hapusSatuSiswa()
                    navigateBack()
                }
            },
            deleteConfirmationRequired = deleteConfirmationRequired,
            onToggleDeleteConfirmation = { deleteConfirmationRequired = it },
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .fillMaxSize()
        )
    }
}
@Composable
private fun DetailBody(
    statusUIDetail: StatusUIDetail,
    onRetry: () -> Unit,
    onDelete: () -> Unit,
    deleteConfirmationRequired: Boolean,
    onToggleDeleteConfirmation: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    when (statusUIDetail) {
        is StatusUIDetail.Loading -> {
            Column(modifier = modifier.padding(16.dp)) {
                Text(text = "Memuat data...")
            }
        }
        is StatusUIDetail.Error -> {
            Column(
                modifier = modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(text = "Gagal memuat detail data.")
                Button(onClick = onRetry) {
                    Text(text = "Coba Lagi")
                }
            }
        }
        is StatusUIDetail.Success -> {
            DetailSiswaCard(
                siswa = statusUIDetail.satusiswa,
                deleteConfirmationRequired = deleteConfirmationRequired,
                onToggleDeleteConfirmation = onToggleDeleteConfirmation,
                onDelete = onDelete,
                modifier = modifier.padding(16.dp)
            )
        }
    }
}

@Composable
private fun DetailSiswaCard(
    siswa: DataSiswa,
    deleteConfirmationRequired: Boolean,
    onToggleDeleteConfirmation: (Boolean) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Nama: ${siswa.nama}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Alamat: ${siswa.alamat}",
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = "Telpon: ${siswa.telpon}",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        OutlinedButton(
            onClick = { onToggleDeleteConfirmation(!deleteConfirmationRequired) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Hapus")
        }

        if (deleteConfirmationRequired) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { onToggleDeleteConfirmation(false) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = "Batal")
                }
                Button(
                    onClick = onDelete,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = "Ya, Hapus")
                }
            }
        }
    }
}
