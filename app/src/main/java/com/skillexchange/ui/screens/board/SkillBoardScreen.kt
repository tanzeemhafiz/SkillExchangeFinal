package com.skillexchange.ui.screens.board

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.skillexchange.data.model.NeedPost
import com.skillexchange.data.model.UrgencyLevel
import com.skillexchange.ui.theme.Amber600
import com.skillexchange.ui.theme.Green50
import com.skillexchange.ui.theme.Green700
import com.skillexchange.ui.theme.Green900

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SkillBoardScreen(
    onPostClick: (String) -> Unit,
    onCreatePost: () -> Unit,
    viewModel: SkillBoardViewModel = hiltViewModel()
) {
    val posts        by viewModel.posts.collectAsState()
    val selectedSkill by viewModel.selectedSkill.collectAsState()
    val isLoading    by viewModel.isLoading.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Skill Board", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(
                            "${posts.size} open request${if (posts.size != 1) "s" else ""}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Green700,
                    titleContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onCreatePost,
                icon = { Icon(Icons.Default.Add, null, tint = Color.Black) },
                text = { Text("Post a Need", fontWeight = FontWeight.SemiBold,
                    color = Color.Black) },
                containerColor = Amber600,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        },
        containerColor = Color(0xFFF5F5F0)
    ) { padding ->
        Column(Modifier.padding(padding)) {

            // ── Skill filter chips ────────────────────────────────────────────
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    SkillChip(
                        label = "All Skills",
                        selected = selectedSkill == null,
                        onClick = { viewModel.setSkillFilter(null) }
                    )
                }
                items(viewModel.categories) { skill ->
                    SkillChip(
                        label = skill,
                        selected = selectedSkill == skill,
                        onClick = { viewModel.setSkillFilter(skill) }
                    )
                }
            }

            HorizontalDivider(color = Color(0xFFE0E0E0))

            // ── Body ──────────────────────────────────────────────────────────
            when {
                isLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = Green700)
                            Spacer(Modifier.height(12.dp))
                            Text("Loading skill posts...",
                                fontSize = 14.sp, color = Color.Gray)
                        }
                    }
                }

                posts.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(32.dp)
                        ) {
                            Box(
                                Modifier
                                    .size(80.dp)
                                    .clip(RoundedCornerShape(40.dp))
                                    .background(Green50),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🔍", fontSize = 32.sp)
                            }
                            Spacer(Modifier.height(16.dp))
                            Text(
                                if (selectedSkill != null)
                                    "No posts for $selectedSkill"
                                else "No posts yet",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Green900
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                if (selectedSkill != null)
                                    "Try a different skill filter or check back later"
                                else "Be the first to post a need!\nTap '+ Post a Need' below",
                                fontSize = 14.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center,
                                lineHeight = 20.sp
                            )
                            if (selectedSkill != null) {
                                Spacer(Modifier.height(16.dp))
                                OutlinedButton(
                                    onClick = { viewModel.setSkillFilter(null) },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Show all posts", color = Green700)
                                }
                            }
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = 14.dp, end = 14.dp,
                            top = 12.dp, bottom = 100.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // active filter banner
                        if (selectedSkill != null) {
                            item {
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Green50)
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        "Showing: $selectedSkill  (${posts.size} result${if (posts.size != 1) "s" else ""})",
                                        fontSize = 12.sp, color = Green700,
                                        fontWeight = FontWeight.Medium
                                    )
                                    TextButton(
                                        onClick = { viewModel.setSkillFilter(null) },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text("Clear", fontSize = 11.sp, color = Green700)
                                    }
                                }
                            }
                        }

                        items(posts, key = { it.id }) { post ->
                            NeedPostCard(post = post, onClick = { onPostClick(post.id) })
                        }
                    }
                }
            }
        }
    }
}

// ── Skill filter chip ─────────────────────────────────────────────────────────
@Composable
fun SkillChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) Green700 else Color.White)
            .then(
                if (!selected) Modifier.padding(1.dp) else Modifier
            )
            .let { m ->
                if (!selected) m else m
            }
    ) {
        FilterChip(
            selected = selected,
            onClick = onClick,
            label = {
                Text(
                    label,
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                )
            },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = Green700,
                selectedLabelColor = Color.White,
                containerColor = Color.White,
                labelColor = Color(0xFF555555)
            ),
            border = FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = selected,
                borderColor = Color(0xFFCCCCCC),
                selectedBorderColor = Green700,
                borderWidth = 1.dp,
                selectedBorderWidth = 0.dp
            )
        )
    }
}

// ── Need Post Card ────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NeedPostCard(post: NeedPost, onClick: () -> Unit) {
    val urgencyColor = when (post.urgency) {
        UrgencyLevel.HIGH   -> Color(0xFFFFEBEE)
        UrgencyLevel.MEDIUM -> Color(0xFFFFF8E1)
        UrgencyLevel.LOW    -> Color(0xFFE8F5E9)
    }
    val urgencyTextColor = when (post.urgency) {
        UrgencyLevel.HIGH   -> Color(0xFFC62828)
        UrgencyLevel.MEDIUM -> Color(0xFFF57F17)
        UrgencyLevel.LOW    -> Color(0xFF2E7D32)
    }
    val urgencyEmoji = when (post.urgency) {
        UrgencyLevel.HIGH   -> "🔴"
        UrgencyLevel.MEDIUM -> "🟡"
        UrgencyLevel.LOW    -> "🟢"
    }

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(Modifier.padding(16.dp)) {

            // Top row — skill tag + urgency
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Skill category tag
                Box(
                    Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Green50)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        post.skillRequired.ifBlank { "General" },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Green700
                    )
                }

                // Urgency badge
                Box(
                    Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(urgencyColor)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        "$urgencyEmoji ${post.urgency.name}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = urgencyTextColor
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Title
            Text(
                post.title.ifBlank { "Untitled Post" },
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1A1A)
            )

            Spacer(Modifier.height(5.dp))

            // Description
            Text(
                post.description.ifBlank { "No description provided." },
                fontSize = 13.sp,
                color = Color(0xFF666666),
                lineHeight = 18.sp,
                maxLines = 2
            )

            Spacer(Modifier.height(12.dp))

            HorizontalDivider(color = Color(0xFFF0F0F0))

            Spacer(Modifier.height(10.dp))

            // Footer — author + points
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Green700),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            post.authorName.firstOrNull()?.uppercase() ?: "?",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Text(
                        post.authorName.ifBlank { "Villager" },
                        fontSize = 12.sp,
                        color = Color(0xFF555555),
                        fontWeight = FontWeight.Medium
                    )
                }

                // Points badge
                Row(
                    Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFFFF8E1))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("⭐", fontSize = 11.sp)
                    Text(
                        "${post.pointsOffered} pt${if (post.pointsOffered != 1) "s" else ""}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFF57F17)
                    )
                }
            }
        }
    }
}
