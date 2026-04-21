package com.nutrisnap.ui.capture

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.nutrisnap.data.api.MealItemDto
import com.nutrisnap.ui.common.ErrorText
import java.io.File

private val MEAL_TYPES = listOf(
    "breakfast" to "Café da manhã",
    "lunch" to "Almoço",
    "dinner" to "Jantar",
    "snack" to "Lanche",
    "other" to "Outro",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaptureScreen(
    onSaved: () -> Unit,
    onCancel: () -> Unit,
    viewModel: CaptureViewModel = viewModel(),
) {
    val state = viewModel.state
    val context = LocalContext.current

    LaunchedEffect(state.saved) {
        if (state.saved) onSaved()
    }

    // Gallery / visual media picker
    val pickMedia = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) viewModel.setPhotoUri(uri) }

    // Camera capture via TakePicture + FileProvider
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    val takePicture = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) viewModel.setPhotoUri(pendingCameraUri)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nova refeição") },
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PhotoCard(
                photoUri = state.photoUri,
                onPickGallery = {
                    pickMedia.launch(
                        androidx.activity.result.PickVisualMediaRequest(
                            ActivityResultContracts.PickVisualMedia.ImageOnly
                        )
                    )
                },
                onTakePhoto = {
                    val dir = File(context.cacheDir, "images").apply { mkdirs() }
                    val file = File(dir, "capture-${System.currentTimeMillis()}.jpg")
                    val uri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        file,
                    )
                    pendingCameraUri = uri
                    takePicture.launch(uri)
                },
                analyzing = state.analyzing,
                onAnalyze = { viewModel.analyze(context) },
                note = state.note,
            )

            DetailsCard(
                name = state.mealName,
                onNameChange = viewModel::setName,
                mealType = state.mealType,
                onTypeChange = viewModel::setType,
                consumedOn = state.consumedOn.toString(),
                notes = state.notes,
                onNotesChange = viewModel::setNotes,
            )

            ItemsCard(
                items = state.items,
                onUpdate = viewModel::updateItem,
                onRemove = viewModel::removeItem,
                onAddManual = viewModel::addManualItem,
            )

            state.error?.let { ErrorText(it) }

            Button(
                onClick = viewModel::save,
                enabled = !state.saving && state.items.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (state.saving) "Salvando…" else "Salvar refeição")
            }
        }
    }
}

@Composable
private fun PhotoCard(
    photoUri: Uri?,
    onPickGallery: () -> Unit,
    onTakePhoto: () -> Unit,
    analyzing: Boolean,
    onAnalyze: () -> Unit,
    note: String?,
) {
    Card {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Foto do prato", style = MaterialTheme.typography.labelLarge)
            if (photoUri != null) {
                AsyncImage(
                    model = photoUri,
                    contentDescription = "Foto do prato",
                    modifier = Modifier.fillMaxWidth().height(240.dp),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onTakePhoto, modifier = Modifier.weight(1f)) {
                    Text("Câmera")
                }
                OutlinedButton(onClick = onPickGallery, modifier = Modifier.weight(1f)) {
                    Text("Galeria")
                }
            }
            Button(
                onClick = onAnalyze,
                enabled = photoUri != null && !analyzing,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (analyzing) "Analisando…" else "Analisar foto")
            }
            note?.let {
                Text(it, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailsCard(
    name: String,
    onNameChange: (String) -> Unit,
    mealType: String,
    onTypeChange: (String) -> Unit,
    consumedOn: String,
    notes: String,
    onNotesChange: (String) -> Unit,
) {
    Card {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Detalhes", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                label = { Text("Nome") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            var expanded by remember { mutableStateOf(false) }
            androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { expanded = true },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = MEAL_TYPES.firstOrNull { it.first == mealType }?.second
                            ?: mealType,
                    )
                }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                ) {
                    MEAL_TYPES.forEach { (id, label) ->
                        DropdownMenuItem(
                            text = { Text(label) },
                            onClick = {
                                onTypeChange(id)
                                expanded = false
                            },
                        )
                    }
                }
            }
            Text("Data: $consumedOn", style = MaterialTheme.typography.bodyMedium)
            OutlinedTextField(
                value = notes,
                onValueChange = onNotesChange,
                label = { Text("Observações") },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun ItemsCard(
    items: List<MealItemDto>,
    onUpdate: (Int, MealItemDto) -> Unit,
    onRemove: (Int) -> Unit,
    onAddManual: () -> Unit,
) {
    Card {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Itens", style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = onAddManual) { Text("+ adicionar manual") }
            }
            if (items.isEmpty()) {
                Text(
                    "Envie uma foto e clique em \"Analisar\", ou adicione manualmente.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            items.forEachIndexed { idx, item ->
                ItemRow(
                    item = item,
                    onChange = { onUpdate(idx, it) },
                    onRemove = { onRemove(idx) },
                )
            }
            Spacer(Modifier.height(4.dp))
            val totalKcal = items.sumOf { it.calories }.toInt()
            val totalP = items.sumOf { it.protein_g }.toInt()
            val totalC = items.sumOf { it.carbs_g }.toInt()
            val totalG = items.sumOf { it.fat_g }.toInt()
            Text(
                "$totalKcal kcal · P ${totalP}g · C ${totalC}g · G ${totalG}g",
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun ItemRow(
    item: MealItemDto,
    onChange: (MealItemDto) -> Unit,
    onRemove: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = item.food_name,
                onValueChange = { onChange(item.copy(food_name = it)) },
                label = { Text("alimento") },
                modifier = Modifier.weight(1f),
                singleLine = true,
            )
            Spacer(Modifier.padding(horizontal = 4.dp))
            NumberField(
                value = item.grams,
                onChange = { onChange(item.copy(grams = it)) },
                label = "g",
                modifier = Modifier.weight(0.5f),
            )
            IconButton(onClick = onRemove) {
                Icon(Icons.Default.Delete, contentDescription = "Remover item")
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            NumberField(
                value = item.calories,
                onChange = { onChange(item.copy(calories = it)) },
                label = "kcal",
                modifier = Modifier.weight(1f),
            )
            NumberField(
                value = item.protein_g,
                onChange = { onChange(item.copy(protein_g = it)) },
                label = "P",
                modifier = Modifier.weight(1f),
            )
            NumberField(
                value = item.carbs_g,
                onChange = { onChange(item.copy(carbs_g = it)) },
                label = "C",
                modifier = Modifier.weight(1f),
            )
            NumberField(
                value = item.fat_g,
                onChange = { onChange(item.copy(fat_g = it)) },
                label = "G",
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun NumberField(
    value: Double,
    onChange: (Double) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = if (value == 0.0) "" else value.toString().removeSuffix(".0"),
        onValueChange = { raw -> onChange(raw.toDoubleOrNull() ?: 0.0) },
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
            keyboardType = KeyboardType.Decimal
        ),
        modifier = modifier,
    )
}
