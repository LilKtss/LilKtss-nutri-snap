package com.nutrisnap.ui.profile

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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nutrisnap.data.api.UserUpdate
import com.nutrisnap.ui.common.ErrorText
import com.nutrisnap.ui.common.Loading

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onAccountDeleted: () -> Unit,
    viewModel: ProfileViewModel = viewModel(),
) {
    val state = viewModel.state
    LaunchedEffect(state.deleted) {
        if (state.deleted) onAccountDeleted()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Perfil") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
                    }
                },
            )
        },
    ) { padding ->
        when {
            state.loading -> Loading(Modifier.padding(padding))
            state.user == null -> Column(
                Modifier.padding(padding).padding(24.dp).fillMaxSize(),
            ) {
                ErrorText(state.error ?: "Erro")
            }
            else -> ProfileForm(
                modifier = Modifier.padding(padding),
                initial = state.user,
                saving = state.saving,
                error = state.error,
                savedAt = state.savedAt,
                onSave = viewModel::save,
                onDelete = viewModel::deleteAccount,
            )
        }
    }
}

@Composable
private fun ProfileForm(
    modifier: Modifier,
    initial: com.nutrisnap.data.api.UserDto,
    saving: Boolean,
    error: String?,
    savedAt: Long?,
    onSave: (UserUpdate) -> Unit,
    onDelete: () -> Unit,
) {
    var name by remember { mutableStateOf(initial.name ?: "") }
    var age by remember { mutableStateOf(initial.age?.toString() ?: "") }
    var weight by remember { mutableStateOf(initial.weight_kg?.toString() ?: "") }
    var height by remember { mutableStateOf(initial.height_cm?.toString() ?: "") }
    var goalKcal by remember { mutableStateOf(initial.goal_calories?.toString() ?: "") }
    var goalP by remember { mutableStateOf(initial.goal_protein_g?.toString() ?: "") }
    var goalC by remember { mutableStateOf(initial.goal_carbs_g?.toString() ?: "") }
    var goalG by remember { mutableStateOf(initial.goal_fat_g?.toString() ?: "") }
    var confirmingDelete by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Card {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(initial.email, style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumericField(age, { age = it }, "Idade", Modifier.weight(1f))
                    NumericField(weight, { weight = it }, "Peso (kg)", Modifier.weight(1f))
                    NumericField(height, { height = it }, "Altura (cm)", Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Text("Metas diárias", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumericField(goalKcal, { goalKcal = it }, "Calorias", Modifier.weight(1f))
                    NumericField(goalP, { goalP = it }, "P (g)", Modifier.weight(1f))
                    NumericField(goalC, { goalC = it }, "C (g)", Modifier.weight(1f))
                    NumericField(goalG, { goalG = it }, "G (g)", Modifier.weight(1f))
                }
                error?.let { ErrorText(it) }
                savedAt?.let {
                    Text(
                        "Salvo",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Button(
                    onClick = {
                        onSave(
                            UserUpdate(
                                name = name.ifBlank { null },
                                age = age.toIntOrNull(),
                                weight_kg = weight.toDoubleOrNull(),
                                height_cm = height.toDoubleOrNull(),
                                goal_calories = goalKcal.toIntOrNull(),
                                goal_protein_g = goalP.toDoubleOrNull(),
                                goal_carbs_g = goalC.toDoubleOrNull(),
                                goal_fat_g = goalG.toDoubleOrNull(),
                            )
                        )
                    },
                    enabled = !saving,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(if (saving) "Salvando…" else "Salvar")
                }
            }
        }

        Card {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("LGPD", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Você pode excluir sua conta e todos os dados associados a qualquer " +
                        "momento.",
                    style = MaterialTheme.typography.bodySmall,
                )
                if (!confirmingDelete) {
                    Button(
                        onClick = { confirmingDelete = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                        ),
                    ) {
                        Text("Excluir conta")
                    }
                } else {
                    Text("Tem certeza? Esta ação não pode ser desfeita.")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onDelete,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                            ),
                        ) { Text("Sim, excluir") }
                        Button(onClick = { confirmingDelete = false }) { Text("Cancelar") }
                    }
                }
            }
        }
    }
}

@Composable
private fun NumericField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
            keyboardType = KeyboardType.Number,
        ),
        modifier = modifier,
    )
}
