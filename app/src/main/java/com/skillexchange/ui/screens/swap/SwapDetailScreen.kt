package com.skillexchange.ui.screens.swap

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.skillexchange.data.model.NeedPost
import com.skillexchange.data.model.SwapOffer
import com.skillexchange.data.model.SwapStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwapDetailScreen(
    postId: String,
    onBack: () -> Unit,
    onOpenChat: (String) -> Unit,
    viewModel: SwapViewModel = hiltViewModel()
) {
    val post by viewModel.post.collectAsState()
    val offers by viewModel.getOffersForPost(postId).collectAsState()
    val aiSuggestion by viewModel.aiSuggestion.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val currentUid = viewModel.currentUid

    var showOfferSheet by remember { mutableStateOf(false) }
    var skillOffered by remember { mutableStateOf("") }
    var hours by remember { mutableStateOf(1) }
    var message by remember { mutableStateOf("") }

    LaunchedEffect(postId) { 
        viewModel.loadPost(postId) 
    }
    
    LaunchedEffect(aiSuggestion) {
        if (aiSuggestion != null && skillOffered.isEmpty()) skillOffered = aiSuggestion ?: ""
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(post?.skillRequired ?: "Post Detail") },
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
        if (post == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        val p = post!!

        LazyColumn(
            Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Post summary card
            item {
                Card(colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(Modifier.padding(16.dp)) {
                        Text(p.title, style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(p.description, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("👤 ${p.authorName}", style = MaterialTheme.typography.labelMedium)
                            Text("⭐ ${p.pointsOffered} pts", style = MaterialTheme.typography.labelMedium)
                            Text("📍 ${p.location}", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            // AI Swap Suggestion
            if (aiSuggestion != null && currentUid != p.authorUid) {
                item {
                    Card(colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("🤖", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text("AI Swap Suggestion", style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer)
                                Text(aiSuggestion!!, style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer)
                            }
                        }
                    }
                }
            }

            // Send offer button (only for non-author)
            if (currentUid != null && currentUid != p.authorUid) {
                item {
                    Button(
                        onClick = { showOfferSheet = true },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Send Swap Offer")
                    }
                }
            }

            // Existing offers
            if (offers.isNotEmpty()) {
                item {
                    Text("Swap Offers (${offers.size})",
                        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
                items(offers) { offer ->
                    SwapOfferCard(
                        offer = offer,
                        isRequester = currentUid == p.authorUid,
                        currentUid = currentUid,
                        onAccept = { viewModel.acceptOffer(offer.id) },
                        onDecline = { viewModel.declineOffer(offer.id) },
                        onConfirm = { viewModel.confirmCompletion(offer.id) },
                        onChat = { onOpenChat(offer.id) }
                    )
                }
            }
        }
    }

    // ── Bottom Sheet: Send Offer ───────────────────────────────────────────────
    if (showOfferSheet && post != null) {
        ModalBottomSheet(onDismissRequest = { showOfferSheet = false }) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Make a Swap Offer", style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold)

                OutlinedTextField(
                    value = skillOffered, onValueChange = { skillOffered = it },
                    label = { Text("What skill will you offer?") },
                    modifier = Modifier.fillMaxWidth(),
                    supportingText = { Text("AI: ${aiSuggestion ?: "loading..."}",
                        color = MaterialTheme.colorScheme.primary) }
                )

                Text("Hours (1 hr = 1 Skill Point): $hours",
                    style = MaterialTheme.typography.labelLarge)
                Slider(value = hours.toFloat(), onValueChange = { hours = it.toInt() },
                    valueRange = 1f..8f, steps = 6, modifier = Modifier.fillMaxWidth())

                OutlinedTextField(
                    value = message, onValueChange = { message = it },
                    label = { Text("Message (optional)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        viewModel.sendOffer(post!!, skillOffered, hours, message)
                        showOfferSheet = false
                    },
                    enabled = skillOffered.isNotBlank() && !loading,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Send Offer")
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun SwapOfferCard(
    offer: SwapOffer,
    isRequester: Boolean,
    currentUid: String?,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    onConfirm: () -> Unit,
    onChat: () -> Unit
) {
    val statusColor = when (offer.status) {
        SwapStatus.COMPLETED -> MaterialTheme.colorScheme.primary
        SwapStatus.ACCEPTED, SwapStatus.REQUESTER_DONE, SwapStatus.PROVIDER_DONE
            -> MaterialTheme.colorScheme.secondary
        SwapStatus.DECLINED, SwapStatus.CANCELLED -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(1.dp)) {
        Column(Modifier.padding(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(offer.providerName, fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodyLarge)
                Badge(containerColor = statusColor) {
                    Text(offer.status.name, style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary)
                }
            }
            Spacer(Modifier.height(4.dp))
            Text("Offering: ${offer.skillOffered}", style = MaterialTheme.typography.bodyMedium)
            Text("${offer.hoursEstimated} hr${if (offer.hoursEstimated > 1) "s" else ""} · ${offer.pointsAgreed} pts",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (offer.message.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text("\"${offer.message}\"", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Spacer(Modifier.height(8.dp))

            // Action buttons based on status and role
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (offer.status == SwapStatus.PENDING && isRequester) {
                    IconButton(onClick = onAccept,
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                        Icon(Icons.Default.Check, "Accept", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = onDecline,
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer)) {
                        Icon(Icons.Default.Close, "Decline", tint = MaterialTheme.colorScheme.error)
                    }
                }

                if (offer.status in listOf(SwapStatus.ACCEPTED, SwapStatus.REQUESTER_DONE, SwapStatus.PROVIDER_DONE)) {
                    val myConfirmed = (currentUid == offer.requesterUid && offer.requesterConfirmed) ||
                            (currentUid == offer.providerUid && offer.providerConfirmed)
                    if (!myConfirmed) {
                        Button(onClick = onConfirm, modifier = Modifier.height(36.dp)) {
                            Text("Confirm Done", style = MaterialTheme.typography.labelMedium)
                        }
                    } else {
                        Text("✓ You confirmed. Waiting for other party.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary)
                    }

                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = onChat,
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Icon(Icons.Default.Chat, "Chat")
                    }
                }
            }
        }
    }
}
