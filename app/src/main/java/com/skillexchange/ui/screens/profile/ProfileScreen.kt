package com.skillexchange.ui.screens.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    uid: String,
    onBack: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val user    by viewModel.user.collectAsState()
    val saving  by viewModel.saving.collectAsState()
    val saved   by viewModel.saved.collectAsState()
    val aiBio   by viewModel.aiBio.collectAsState()

    // Local editable state — pre-filled from Firestore
    var name       by remember { mutableStateOf("") }
    var profession by remember { mutableStateOf("") }
    var location   by remember { mutableStateOf("") }
    var bio        by remember { mutableStateOf("") }
    var skills     by remember { mutableStateOf<List<String>>(emptyList()) }
    var initialized by remember { mutableStateOf(false) }

    // Load profile from Firestore when screen opens
    LaunchedEffect(uid) { viewModel.loadProfile(uid) }

    // Pre-fill fields once user data arrives from Firestore
    LaunchedEffect(user) {
        if (user != null && !initialized) {
            name       = user!!.name
            profession = user!!.profession
            location   = user!!.location
            bio        = user!!.bio
            skills     = user!!.skills          // ← skills loaded from Firestore
            initialized = true
        }
    }

    // Apply AI generated bio
    LaunchedEffect(aiBio) {
        if (aiBio != null) bio = aiBio!!
    }

    // Go back after successful save
    LaunchedEffect(saved) {
        if (saved) {
            viewModel.resetSaved()
            onBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Skill Profile", fontWeight = FontWeight.Bold) },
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // ── Basic Info ────────────────────────────────────────────────────
            Text("Basic Info", style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)

            OutlinedTextField(
                value = name, onValueChange = { name = it },
                label = { Text("Your full name") },
                leadingIcon = { Icon(Icons.Default.Person, null) },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )

            OutlinedTextField(
                value = profession, onValueChange = { profession = it },
                label = { Text("Your profession") },
                placeholder = { Text("e.g. Plumber, Electrician, Carpenter") },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )

            OutlinedTextField(
                value = location, onValueChange = { location = it },
                label = { Text("Your village / area") },
                leadingIcon = { Icon(Icons.Default.LocationOn, null) },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )

            HorizontalDivider()

            // ── Skills Section (THE FIX — saved to Firestore) ─────────────────
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Your Skills", style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                    Text(
                        "Tap to select all skills you offer",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                // skill count badge
                if (skills.isNotEmpty()) {
                    Badge(containerColor = MaterialTheme.colorScheme.primary) {
                        Text("${skills.size} selected",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            }

            // Skill chip grid — tap to add/remove, saved to Firestore on Save
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement   = Arrangement.spacedBy(8.dp)
            ) {
                viewModel.skillCategories.forEach { skill ->
                    val selected = skill in skills
                    FilterChip(
                        selected = selected,
                        onClick  = { skills = viewModel.toggleSkill(skill, skills) },
                        label    = { Text(skill) },
                        colors   = FilterChipDefaults.filterChipColors(
                            selectedContainerColor    = MaterialTheme.colorScheme.primary,
                            selectedLabelColor        = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }

            if (skills.isEmpty()) {
                Text(
                    "⚠ Please select at least one skill",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            HorizontalDivider()

            // ── Bio Section ───────────────────────────────────────────────────
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("About You", style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                TextButton(
                    onClick = { viewModel.generateBio(name, profession, skills, location) },
                    enabled = name.isNotBlank() && profession.isNotBlank()
                ) {
                    Icon(Icons.Default.AutoAwesome, null,
                        Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.width(4.dp))
                    Text("AI Write", color = MaterialTheme.colorScheme.secondary,
                        style = MaterialTheme.typography.labelLarge)
                }
            }

            OutlinedTextField(
                value = bio, onValueChange = { bio = it },
                label = { Text("Short bio (optional)") },
                placeholder = { Text("Tell the community about yourself...") },
                modifier = Modifier.fillMaxWidth().height(100.dp),
                maxLines = 4
            )

            Spacer(Modifier.height(4.dp))

            // ── Save Button — persists everything to Firestore ────────────────
            Button(
                onClick = {
                    viewModel.saveProfile(name, profession, skills, bio, location)
                },
                enabled = name.isNotBlank()
                        && profession.isNotBlank()
                        && skills.isNotEmpty()
                        && !saving,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                if (saving) {
                    CircularProgressIndicator(
                        Modifier.size(22.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("Saving...")
                } else {
                    Text("💾  Save Profile", style = MaterialTheme.typography.titleSmall)
                }
            }

            // Show currently saved skills as confirmation
            if (user?.skills?.isNotEmpty() == true) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text("✅ Currently saved skills:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            user!!.skills.joinToString(" · "),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
