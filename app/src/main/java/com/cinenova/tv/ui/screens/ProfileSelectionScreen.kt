package com.cinenova.tv.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.tv.material3.Border
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.Card
import androidx.tv.material3.CardDefaults
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import com.cinenova.tv.data.repository.ProfileRepository
import com.cinenova.tv.domain.model.Profile
import com.cinenova.tv.ui.components.CineNovaWordmark
import com.cinenova.tv.ui.theme.CineNovaColors
import kotlinx.coroutines.launch

val ProfileColors = listOf(
    0xFFFF3D57L,
    0xFF38BDF8L,
    0xFFF59E0BL,
    0xFF10B981L,
    0xFFA855F7L,
    0xFFEC4899L
)

val ProfileIcons: List<ImageVector> = listOf(
    Icons.Default.Person,
    Icons.Default.Movie,
    Icons.Default.Star,
    Icons.Default.Tv,
    Icons.Default.Face,
    Icons.Default.ChildCare
)

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun ProfileSelectionScreen(
    profileRepository: ProfileRepository,
    onProfileSelected: (Profile) -> Unit
) {
    val profiles by profileRepository.observeProfiles().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var showCreateDialog by remember { mutableStateOf(false) }
    var manageMode by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        profileRepository.ensureDefaultProfileIfEmpty()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF12141E), CineNovaColors.ObsidianBg)
                )
            )
            .padding(horizontal = 56.dp, vertical = 40.dp)
    ) {
        CineNovaWordmark(
            logoSize = 34.dp,
            fontSize = 22.sp,
            modifier = Modifier.align(Alignment.TopStart)
        )

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (manageMode) "Manage Profiles" else "Who's Watching?",
                color = CineNovaColors.TextPrimary,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (manageMode) {
                    "Select a profile to remove it from this TV"
                } else {
                    "Select a profile for personalized watchlists and playback progress"
                },
                color = CineNovaColors.TextSecondary,
                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.height(40.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(28.dp),
                contentPadding = PaddingValues(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(profiles, key = { it.id }) { profile ->
                    ProfileAvatarCard(
                        profile = profile,
                        manageMode = manageMode && profiles.size > 1,
                        onClick = {
                            if (manageMode && profiles.size > 1) {
                                scope.launch {
                                    profileRepository.deleteProfile(profile.id)
                                    if (profiles.size <= 2) manageMode = false
                                }
                            } else {
                                onProfileSelected(profile)
                            }
                        }
                    )
                }

                item {
                    AddProfileCard(onClick = { showCreateDialog = true })
                }
            }

            if (profiles.size > 1) {
                Spacer(modifier = Modifier.height(36.dp))
                OutlinedButton(
                    onClick = { manageMode = !manageMode }
                ) {
                    Text(
                        text = if (manageMode) "Done" else "Manage Profiles",
                        color = CineNovaColors.TextPrimary
                    )
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateProfileDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { name, colorHex, iconIdx, isKids ->
                scope.launch {
                    val newId = profileRepository.createProfile(
                        name = name,
                        avatarColorHex = colorHex,
                        avatarIconIndex = iconIdx,
                        isKidsProfile = isKids
                    )
                    val created = profileRepository.getProfileById(newId)
                    showCreateDialog = false
                    if (created != null) {
                        onProfileSelected(created)
                    }
                }
            }
        )
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun ProfileAvatarCard(
    profile: Profile,
    manageMode: Boolean,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Card(
            onClick = onClick,
            modifier = Modifier.size(144.dp),
            shape = CardDefaults.shape(RoundedCornerShape(20.dp)),
            scale = CardDefaults.scale(focusedScale = 1.08f),
            border = CardDefaults.border(
                focusedBorder = Border(
                    border = BorderStroke(3.dp, CineNovaColors.FocusRing),
                    shape = RoundedCornerShape(20.dp)
                )
            ),
            colors = CardDefaults.colors(
                containerColor = Color(profile.avatarColorHex)
            )
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = ProfileIcons[profile.avatarIconIndex.coerceIn(0, ProfileIcons.lastIndex)],
                    contentDescription = profile.name,
                    tint = Color.White,
                    modifier = Modifier.size(64.dp)
                )
                if (manageMode) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.55f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete ${profile.name}",
                            tint = CineNovaColors.CrimsonPrimary,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = profile.name,
            color = CineNovaColors.TextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )
        if (profile.isKidsProfile) {
            Text(
                text = "KIDS",
                color = CineNovaColors.AmberGold,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp
            )
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun AddProfileCard(onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Card(
            onClick = onClick,
            modifier = Modifier.size(144.dp),
            shape = CardDefaults.shape(RoundedCornerShape(20.dp)),
            scale = CardDefaults.scale(focusedScale = 1.08f),
            border = CardDefaults.border(
                border = Border(
                    border = BorderStroke(1.5.dp, CineNovaColors.BorderSubtle),
                    shape = RoundedCornerShape(20.dp)
                ),
                focusedBorder = Border(
                    border = BorderStroke(3.dp, CineNovaColors.FocusRing),
                    shape = RoundedCornerShape(20.dp)
                )
            ),
            colors = CardDefaults.colors(containerColor = CineNovaColors.SurfaceDark)
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Profile",
                    tint = CineNovaColors.TextPrimary,
                    modifier = Modifier.size(56.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "Add Profile",
            color = CineNovaColors.TextSecondary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun CreateProfileDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, colorHex: Long, iconIndex: Int, isKids: Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedColor by remember { mutableLongStateOf(ProfileColors.first()) }
    var selectedIconIndex by remember { mutableIntStateOf(0) }
    var isKids by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .width(520.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(CineNovaColors.SurfaceDark)
                .padding(28.dp)
        ) {
            Text(
                text = "Create Profile",
                color = CineNovaColors.TextPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 20) name = it },
                label = { Text("Profile Name", color = CineNovaColors.TextSecondary) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = CineNovaColors.TextPrimary,
                    unfocusedTextColor = CineNovaColors.TextPrimary,
                    focusedBorderColor = CineNovaColors.CrimsonPrimary,
                    unfocusedBorderColor = CineNovaColors.BorderSubtle,
                    cursorColor = CineNovaColors.CrimsonPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(18.dp))
            Text("Avatar Color", color = CineNovaColors.TextSecondary, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ProfileColors.forEach { colorHex ->
                    val selected = selectedColor == colorHex
                    Surface(
                        onClick = { selectedColor = colorHex },
                        modifier = Modifier.size(38.dp),
                        shape = ClickableSurfaceDefaults.shape(CircleShape),
                        colors = ClickableSurfaceDefaults.colors(containerColor = Color(colorHex)),
                        border = ClickableSurfaceDefaults.border(
                            border = if (selected) {
                                Border(border = BorderStroke(2.5.dp, Color.White), shape = CircleShape)
                            } else Border.None,
                            focusedBorder = Border(border = BorderStroke(3.dp, CineNovaColors.FocusRing), shape = CircleShape)
                        )
                    ) {}
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            Text("Avatar Icon", color = CineNovaColors.TextSecondary, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ProfileIcons.forEachIndexed { idx, icon ->
                    val selected = selectedIconIndex == idx
                    Surface(
                        onClick = { selectedIconIndex = idx },
                        modifier = Modifier.size(44.dp),
                        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(10.dp)),
                        colors = ClickableSurfaceDefaults.colors(
                            containerColor = if (selected) CineNovaColors.CrimsonPrimary else CineNovaColors.SurfaceElevated
                        ),
                        border = ClickableSurfaceDefaults.border(
                            focusedBorder = Border(border = BorderStroke(2.dp, CineNovaColors.FocusRing), shape = RoundedCornerShape(10.dp))
                        )
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(imageVector = icon, contentDescription = null, tint = Color.White)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            Surface(
                onClick = { isKids = !isKids },
                shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(10.dp)),
                colors = ClickableSurfaceDefaults.colors(
                    containerColor = if (isKids) CineNovaColors.AmberGold.copy(alpha = 0.2f) else CineNovaColors.SurfaceElevated
                ),
                border = ClickableSurfaceDefaults.border(
                    focusedBorder = Border(border = BorderStroke(2.dp, CineNovaColors.FocusRing), shape = RoundedCornerShape(10.dp))
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.ChildCare,
                        contentDescription = null,
                        tint = if (isKids) CineNovaColors.AmberGold else CineNovaColors.TextSecondary
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (isKids) "Kids Profile: ON" else "Kids Profile: OFF",
                        color = CineNovaColors.TextPrimary,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(onClick = onDismiss) {
                    Text("Cancel", color = CineNovaColors.TextPrimary)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Button(
                    onClick = {
                        val cleanName = name.trim().ifEmpty { "Viewer" }
                        onCreate(cleanName, selectedColor, selectedIconIndex, isKids)
                    },
                    colors = ButtonDefaults.colors(
                        containerColor = CineNovaColors.CrimsonPrimary,
                        contentColor = Color.White
                    )
                ) {
                    Text("Create & Enter", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
