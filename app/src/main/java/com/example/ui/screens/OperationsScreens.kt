package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActiveDetailSheet
import com.example.data.InvoiceStatus
import com.example.data.ProjectStage
import com.example.data.StudioProject
import com.example.data.StudioUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.OdometerText
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalStudioGlass
import kotlin.math.roundToInt

@Composable
fun ProjectsScreen(
    state: StudioUiState,
    isWideScreen: Boolean,
    onSelectStageFilter: (ProjectStage?) -> Unit,
    onMoveStage: (String, ProjectStage) -> Unit,
    onOpenSheet: (ActiveDetailSheet) -> Unit,
    modifier: Modifier = Modifier
) {
    val filtered = state.projects.filter {
        state.selectedProjectStageFilter == null || it.stage == state.selectedProjectStageFilter
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Projects Board",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${state.projects.size} engagements • Move stages with undo",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = { onOpenSheet(ActiveDetailSheet.NewProjectForm) },
                    shape = CircleShape,
                    modifier = Modifier.testTag("projects_new_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.new_project))
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = state.selectedProjectStageFilter == null,
                        onClick = { onSelectStageFilter(null) },
                        label = { Text("All (${state.projects.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
                items(ProjectStage.entries) { stage ->
                    val count = state.projects.count { it.stage == stage }
                    FilterChip(
                        selected = state.selectedProjectStageFilter == stage,
                        onClick = {
                            onSelectStageFilter(if (state.selectedProjectStageFilter == stage) null else stage)
                        },
                        label = { Text("${stage.label} ($count)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = stageColor(stage).copy(alpha = 0.22f),
                            selectedLabelColor = stageColor(stage)
                        )
                    )
                }
            }
        }

        if (isWideScreen && state.selectedProjectStageFilter == null) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ProjectStage.entries.forEach { stage ->
                        val stageProjects = state.projects.filter { it.stage == stage }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatusPill(
                                label = "${stage.label.uppercase()} (${stageProjects.size})",
                                color = stageColor(stage)
                            )
                            stageProjects.forEach { proj ->
                                ProjectBoardCard(
                                    project = proj,
                                    clientName = state.clients.find { it.id == proj.clientId }?.name ?: "Studio",
                                    leadInitials = state.team.find { it.id == proj.leadId }?.initials ?: "AC",
                                    onMoveStage = onMoveStage,
                                    onClick = { onOpenSheet(ActiveDetailSheet.ProjectDetail(proj.id)) }
                                )
                            }
                        }
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { proj ->
                ProjectBoardCard(
                    project = proj,
                    clientName = state.clients.find { it.id == proj.clientId }?.name ?: "Studio",
                    leadInitials = state.team.find { it.id == proj.leadId }?.initials ?: "AC",
                    onMoveStage = onMoveStage,
                    onClick = { onOpenSheet(ActiveDetailSheet.ProjectDetail(proj.id)) }
                )
            }
        }
    }
}

@Composable
private fun ProjectBoardCard(
    project: StudioProject,
    clientName: String,
    leadInitials: String,
    onMoveStage: (String, ProjectStage) -> Unit,
    onClick: () -> Unit
) {
    val stages = ProjectStage.entries
    val currentIdx = stages.indexOf(project.stage)
    val prevStage = stages.getOrNull(currentIdx - 1)
    val nextStage = stages.getOrNull(currentIdx + 1)
    val animatedProgress by animateFloatAsState(
        targetValue = project.progress,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "board_progress_${project.id}"
    )

    GlassCard(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("project_card_${project.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusPill(label = project.tag, color = stageColor(project.stage), showDot = false)
            Text(
                text = "Due ${project.dueDate}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = project.title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = clientName,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape),
            color = stageColor(project.stage),
            trackColor = MaterialTheme.colorScheme.outlineVariant
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = leadInitials,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = "${formatUsd(project.budget)} • ${project.loggedHours}h",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (prevStage != null) {
                    IconButton(
                        onClick = { onMoveStage(project.id, prevStage) },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Move back to ${prevStage.label}",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                if (nextStage != null) {
                    IconButton(
                        onClick = { onMoveStage(project.id, nextStage) },
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("advance_project_${project.id}")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Advance to ${nextStage.label}",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ClientsScreen(
    state: StudioUiState,
    onOpenSheet: (ActiveDetailSheet) -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalStudioGlass.current
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Studio Clients",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${state.clients.size} active partners",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = { onOpenSheet(ActiveDetailSheet.NewClientForm) },
                    shape = CircleShape,
                    modifier = Modifier.testTag("clients_new_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.new_client))
                }
            }
        }

        items(state.clients, key = { it.id }) { client ->
            val projectCount = state.projects.count { it.clientId == client.id }
            val billed = state.invoices.filter { it.clientId == client.id }.sumOf { it.amount }
            GlassCard(
                onClick = { onOpenSheet(ActiveDetailSheet.ClientDetail(client.id)) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = client.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${client.industry} • ${client.location}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    StatusPill(
                        label = client.tier.label,
                        color = glass.champagne,
                        showDot = false
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${client.contactName} • $projectCount projects",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = glass.champagne,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "${client.satisfactionScore}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = formatUsd(billed),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun InvoicesScreen(
    state: StudioUiState,
    onSelectFilter: (InvoiceStatus?) -> Unit,
    onUpdateStatus: (String, InvoiceStatus) -> Unit,
    onExportCsv: () -> Unit,
    onOpenSheet: (ActiveDetailSheet) -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalStudioGlass.current
    val filtered = state.invoices.filter {
        state.selectedInvoiceFilter == null || it.status == state.selectedInvoiceFilter
    }
    val paidTotal = state.invoices.filter { it.status == InvoiceStatus.PAID }.sumOf { it.amount }
    val pendingTotal = state.invoices.filter { it.status == InvoiceStatus.PENDING || it.status == InvoiceStatus.OVERDUE }.sumOf { it.amount }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Invoices & Ledger",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${state.invoices.size} records • Real-time CSV export",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onExportCsv,
                        shape = CircleShape,
                        modifier = Modifier.testTag("export_csv_button")
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("CSV")
                    }
                    Button(
                        onClick = { onOpenSheet(ActiveDetailSheet.NewInvoiceForm) },
                        shape = CircleShape,
                        modifier = Modifier.testTag("invoices_new_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New")
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassCard(modifier = Modifier.weight(1f)) {
                    Text("Settled", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(4.dp))
                    OdometerText(
                        text = formatUsd(paidTotal),
                        style = MaterialTheme.typography.headlineMedium,
                        color = glass.positive,
                        animateRoll = state.odometerEnabled
                    )
                }
                GlassCard(modifier = Modifier.weight(1f)) {
                    Text("Outstanding", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(4.dp))
                    OdometerText(
                        text = formatUsd(pendingTotal),
                        style = MaterialTheme.typography.headlineMedium,
                        color = glass.warning,
                        animateRoll = state.odometerEnabled
                    )
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = state.selectedInvoiceFilter == null,
                        onClick = { onSelectFilter(null) },
                        label = { Text("All (${state.invoices.size})") }
                    )
                }
                items(InvoiceStatus.entries) { status ->
                    val count = state.invoices.count { it.status == status }
                    FilterChip(
                        selected = state.selectedInvoiceFilter == status,
                        onClick = {
                            onSelectFilter(if (state.selectedInvoiceFilter == status) null else status)
                        },
                        label = { Text("${status.label} ($count)") }
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { invoice ->
            val clientName = state.clients.find { it.id == invoice.clientId }?.name ?: "Client"
            val projectTitle = state.projects.find { it.id == invoice.projectId }?.title ?: "Project"
            val statusColor = invoiceStatusColor(invoice.status)

            GlassCard(
                onClick = { onOpenSheet(ActiveDetailSheet.InvoiceDetail(invoice.id)) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${invoice.number} • $clientName",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$projectTitle • Due ${invoice.dueDate}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    StatusPill(label = invoice.status.label, color = statusColor)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OdometerText(
                        text = formatUsd(invoice.amount),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        animateRoll = state.odometerEnabled
                    )
                    if (invoice.status != InvoiceStatus.PAID) {
                        Surface(
                            shape = CircleShape,
                            color = glass.positive.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, glass.positive.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .testTag("mark_paid_${invoice.id}")
                                .clip(CircleShape)
                                .clickable { onUpdateStatus(invoice.id, InvoiceStatus.PAID) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Mark Paid",
                                    tint = glass.positive,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Mark Paid",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = glass.positive
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "Issued ${invoice.issuedDate}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun invoiceStatusColor(status: InvoiceStatus): Color {
    val glass = LocalStudioGlass.current
    return when (status) {
        InvoiceStatus.PAID -> glass.positive
        InvoiceStatus.PENDING -> glass.warning
        InvoiceStatus.OVERDUE -> glass.alert
        InvoiceStatus.DRAFT -> MaterialTheme.colorScheme.onSurfaceVariant
    }
}
