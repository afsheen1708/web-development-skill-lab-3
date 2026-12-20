package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.CampusStaticData
import com.example.model.Branch
import com.example.model.ResidenceType
import com.example.model.UserProfile
import com.example.model.UserRole
import com.example.ui.components.CuteSafetyHeartIcon
import com.example.ui.components.PastelCard
import com.example.ui.components.PoppyBadge
import com.example.ui.theme.DeepCoralInk
import com.example.ui.theme.DeepIndigoInk
import com.example.ui.theme.DeepMintInk
import com.example.ui.theme.PastelLavenderContainer
import com.example.ui.theme.PastelMintContainer
import com.example.ui.theme.PastelPeachContainer
import com.example.ui.theme.PoppyCoral
import com.example.ui.theme.PoppyIndigo
import com.example.ui.theme.PoppyMint

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SafetySosSheet(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CuteSafetyHeartIcon(size = 28.dp)
                    Column {
                        Text("Safety, Health & SOS Hub", style = MaterialTheme.typography.titleLarge)
                        Text("One-tap campus security, medical & counseling", style = MaterialTheme.typography.bodySmall)
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close SOS hub")
                }
            }

            CampusStaticData.emergencyContacts.forEach { contact ->
                PastelCard(
                    containerColor = if (contact.isPrimarySos) PastelPeachContainer else MaterialTheme.colorScheme.surface,
                    borderColor = if (contact.isPrimarySos) PoppyCoral.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    contact.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (contact.isPrimarySos) DeepCoralInk else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(contact.subtitle, style = MaterialTheme.typography.bodySmall)
                            Spacer(modifier = Modifier.height(4.dp))
                            PoppyBadge(contact.availability, PastelMintContainer, DeepMintInk)
                        }
                        Button(
                            onClick = {
                                context.startActivity(
                                    Intent(Intent.ACTION_DIAL, Uri.parse("tel:${contact.phoneNumber}"))
                                )
                            },
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (contact.isPrimarySos) PoppyCoral else PoppyIndigo
                            ),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = "Call ${contact.title}", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Call")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileContextSheet(
    profile: UserProfile,
    activeRoleMode: UserRole,
    isAdminAccount: Boolean,
    onSaveProfile: (String, String, String, String, String?, Boolean) -> Unit,
    onSelectRoleMode: (UserRole) -> Unit,
    onSignOut: () -> Unit,
    onDismiss: () -> Unit
) {
    var displayName by remember(profile.displayName) { mutableStateOf(profile.displayName) }
    var branch by remember(profile.branch) { mutableStateOf(profile.branch) }
    var section by remember(profile.section) { mutableStateOf(profile.section) }
    var residenceType by remember(profile.residenceType) { mutableStateOf(profile.residenceType) }
    var rollNumber by remember(profile.rollNumber) { mutableStateOf(profile.rollNumber.orEmpty()) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = PoppyIndigo)
                    Text("Fresher Context & Access", style = MaterialTheme.typography.titleLarge)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close profile sheet")
                }
            }

            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it },
                label = { Text("Your Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = rollNumber,
                onValueChange = { rollNumber = it },
                label = { Text("University Roll No (for Student Verification)") },
                placeholder = { Text("e.g. 2026CSE042") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Branch", style = MaterialTheme.typography.titleSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(Branch.entries) { b ->
                    FilterChip(
                        selected = branch == b.code,
                        onClick = { branch = b.code },
                        label = { Text(b.code) }
                    )
                }
            }

            Text("Section & Residence", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("A", "B", "C").forEach { sec ->
                    FilterChip(selected = section == sec, onClick = { section = sec }, label = { Text("Sec $sec") })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ResidenceType.entries.forEach { res ->
                    FilterChip(
                        selected = residenceType == res.code,
                        onClick = { residenceType = res.code },
                        label = { Text(res.label) }
                    )
                }
            }

            Text("Access Role View (RBAC)", style = MaterialTheme.typography.titleSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val roles = if (isAdminAccount) listOf(UserRole.GUEST, UserRole.STUDENT, UserRole.ADMIN)
                else listOf(UserRole.GUEST, UserRole.STUDENT)
                items(roles) { role ->
                    FilterChip(
                        selected = activeRoleMode == role,
                        onClick = { onSelectRoleMode(role) },
                        label = { Text(role.label) }
                    )
                }
            }

            Button(
                onClick = {
                    onSaveProfile(displayName, branch, section, residenceType, rollNumber.ifBlank { null }, true)
                    onDismiss()
                },
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PoppyMint),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("save_profile_button")
            ) {
                Text("Save Academic Context", color = DeepMintInk)
            }

            OutlinedButton(
                onClick = {
                    onDismiss()
                    onSignOut()
                },
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = PoppyCoral),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("sign_out_button")
            ) {
                Icon(Icons.Rounded.Logout, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sign Out")
            }
        }
    }
}
