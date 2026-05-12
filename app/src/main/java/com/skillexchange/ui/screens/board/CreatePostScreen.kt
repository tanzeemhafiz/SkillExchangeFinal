package com.skillexchange.ui.screens.board

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.skillexchange.data.model.UrgencyLevel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostScreen(
    onBack: () -> Unit,
    viewModel: CreatePostViewModel = hiltViewModel()
) {
    val done by viewModel.done.collectAsState()
    val posting by viewModel.posting.collectAsState()
    val suggestedCategory by viewModel.suggestedCategory.collectAsState()

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedSkill by remember { mutableStateOf("") }
    var urgency by remember { mutableStateOf(UrgencyLevel.MEDIUM) }
    var points by remember { mutableStateOf(1) }
    var categoryExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(done) { if (done) onBack() }
    LaunchedEffect(suggestedCategory) {
        if (suggestedCategory != null && selectedSkill.isEmpty()) {
            selectedSkill = suggestedCategory!!
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Post a Need") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = title, onValueChange = { title = it },
                label = { Text("What do you need help with?") },
                placeholder = { Text("e.g. Leaking roof repair") },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )

            OutlinedTextField(
                value = description,
                onValueChange = {
                    description = it
                    viewModel.autoDetectCategory(it) // GenAI auto-tag
                },
                label = { Text("Describe the problem") },
                placeholder = { Text("Explain what needs to be done...") },
                modifier = Modifier.fillMaxWidth().height(100.dp),
                maxLines = 4
            )

            // ── Skill Category Dropdown ────────────────────────────────────
            ExposedDropdownMenuBox(
                expanded = categoryExpanded,
                onExpandedChange = { categoryExpanded = !categoryExpanded }
            ) {
                OutlinedTextField(
                    value = selectedSkill,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Skill required") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(categoryExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    supportingText = if (suggestedCategory != null) {
                        { Text("AI suggested: $suggestedCategory",
                            color = MaterialTheme.colorScheme.primary) }
                    } else null
                )
                ExposedDropdownMenu(expanded = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false }) {
                    viewModel.categories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat) },
                            onClick = { selectedSkill = cat; categoryExpanded = false }
                        )
                    }
                }
            }

            // ── Urgency selector ───────────────────────────────────────────
            Text("Urgency", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                UrgencyLevel.entries.forEach { level ->
                    FilterChip(
                        selected = urgency == level,
                        onClick = { urgency = level },
                        label = { Text(level.name) }
                    )
                }
            }

            // ── Skill Points slider ────────────────────────────────────────
            Text("Skill Points offered: $points (1 point = 1 hour)",
                style = MaterialTheme.typography.labelLarge)
            Slider(
                value = points.toFloat(),
                onValueChange = { points = it.toInt() },
                valueRange = 1f..8f, steps = 6,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = { viewModel.createPost(title, description, selectedSkill, urgency, points) },
                enabled = title.isNotBlank() && selectedSkill.isNotBlank() && !posting,
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                if (posting) CircularProgressIndicator(Modifier.size(20.dp),
                    color = MaterialTheme.colorScheme.onPrimary)
                else Text("Post to Skill Board")
            }
        }
    }
}
