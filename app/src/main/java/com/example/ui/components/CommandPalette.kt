package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.ActiveDetailSheet
import com.example.data.StudioSection
import com.example.data.StudioUiState
import com.example.ui.theme.LocalStudioGlass

private data class CommandSearchItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val icon: ImageVector,
    val onSelect: () -> Unit
)

@Composable
fun CommandPaletteOverlay(
    visible: Boolean,
    state: StudioUiState,
    onQueryChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onNavigate: (StudioSection) -> Unit,
    onOpenSheet: (ActiveDetailSheet) -> Unit,
    onExportCsv: () -> Unit,
    onToggleTimer: () -> Unit
) {
    val glass = LocalStudioGlass.current

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + scaleIn(initialScale = 0.96f),
        exit = fadeOut() + scaleOut(targetScale = 0.96f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.62f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    ),
                shape = RoundedCornerShape(24.dp),
                color = glass.dockBackground,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                shadowElevation = 20.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = state.commandQuery,
                            onValueChange = onQueryChange,
                            placeholder = { Text("Type a command, project, client, or invoice…") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = "Search",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            },
                            trailingIcon = {
                                IconButton(onClick = onDismiss) {
                                    Icon(Icons.Filled.Close, contentDescription = "Close command search")
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = glass.glassBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("command_palette_input")
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = glass.glassBorder)
                    Spacer(modifier = Modifier.height(8.dp))

                    val query = state.commandQuery.trim().lowercase()
                    val items = remember(state.projects, state.clients, state.invoices, state.inbox, query) {
                        buildList {
                            add(
                                CommandSearchItem(
                                    "cmd_new_proj",
                                    "Create New Project",
                                    "Launch a workspace project",
                                    "Action",
                                    Icons.Filled.Add
                                ) { onOpenSheet(ActiveDetailSheet.NewProjectForm) }
                            )
                            add(
                                CommandSearchItem(
                                    "cmd_new_inv",
                                    "Create New Invoice",
                                    "Bill a client & project",
                                    "Action",
                                    Icons.Filled.ReceiptLong
                                ) { onOpenSheet(ActiveDetailSheet.NewInvoiceForm) }
                            )
                            add(
                                CommandSearchItem(
                                    "cmd_export_csv",
                                    "Export Invoices CSV",
                                    "Generate ledger CSV report",
                                    "Action",
                                    Icons.Filled.Download
                                ) {
                                    onDismiss()
                                    onExportCsv()
                                }
                            )
                            add(
                                CommandSearchItem(
                                    "cmd_timer",
                                    if (state.isTimerRunning) "Pause Studio Timer" else "Resume Studio Timer",
                                    "Floating time tracker control",
                                    "Action",
                                    Icons.Filled.Timer
                                ) {
                                    onToggleTimer()
                                    onDismiss()
                                }
                            )

                            StudioSection.entries.forEach { sec ->
                                add(
                                    CommandSearchItem(
                                        "nav_${sec.name}",
                                        "Go to ${sec.title}",
                                        "Switch studio workspace view",
                                        "Navigate",
                                        sectionIcon(sec, true)
                                    ) { onNavigate(sec) }
                                )
                            }

                            state.projects.forEach { proj ->
                                add(
                                    CommandSearchItem(
                                        "proj_${proj.id}",
                                        proj.title,
                                        "${proj.stage.label} • $${proj.budget}",
                                        "Project",
                                        Icons.Filled.FolderCopy
                                    ) {
                                        onNavigate(StudioSection.PROJECTS)
                                        onOpenSheet(ActiveDetailSheet.ProjectDetail(proj.id))
                                    }
                                )
                            }

                            state.clients.forEach { cl ->
                                add(
                                    CommandSearchItem(
                                        "cl_${cl.id}",
                                        cl.name,
                                        "${cl.industry} • ${cl.contactName}",
                                        "Client",
                                        Icons.Filled.People
                                    ) {
                                        onNavigate(StudioSection.CLIENTS)
                                        onOpenSheet(ActiveDetailSheet.ClientDetail(cl.id))
                                    }
                                )
                            }

                            state.invoices.forEach { inv ->
                                val clientName = state.clients.find { it.id == inv.clientId }?.name ?: ""
                                add(
                                    CommandSearchItem(
                                        "inv_${inv.id}",
                                        "${inv.number} • $$${inv.amount}".replace("$$", "$"),
                                        "$clientName • ${inv.status.label}",
                                        "Invoice",
                                        Icons.Filled.ReceiptLong
                                    ) {
                                        onNavigate(StudioSection.INVOICES)
                                        onOpenSheet(ActiveDetailSheet.InvoiceDetail(inv.id))
                                    }
                                )
                            }

                            state.inbox.forEach { thread ->
                                add(
                                    CommandSearchItem(
                                        "msg_${thread.id}",
                                        thread.subject,
                                        "From ${thread.senderName}",
                                        "Inbox",
                                        Icons.Filled.Inbox
                                    ) {
                                        onNavigate(StudioSection.INBOX)
                                        onOpenSheet(ActiveDetailSheet.ThreadDetail(thread.id))
                                    }
                                )
                            }
                        }.filter { item ->
                            query.isEmpty() ||
                                item.title.lowercase().contains(query) ||
                                item.subtitle.lowercase().contains(query) ||
                                item.category.lowercase().contains(query)
                        }.take(12)
                    }

                    if (items.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No matching studio records found.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.heightIn(max = 360.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(items, key = { it.id }) { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { item.onSelect() }
                                        .padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = item.icon,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = item.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = item.subtitle,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        StatusPill(
                                            label = item.category,
                                            color = MaterialTheme.colorScheme.secondary,
                                            showDot = false
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
