package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.example.data.ActiveDetailSheet
import com.example.data.ClientTier
import com.example.data.InvoiceStatus
import com.example.data.ProjectStage
import com.example.data.StudioUiState
import com.example.ui.StudioViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.OdometerText
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalStudioGlass

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioSheetHost(
    sheet: ActiveDetailSheet?,
    state: StudioUiState,
    viewModel: StudioViewModel
) {
    if (sheet == null) return
    val glass = LocalStudioGlass.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = { viewModel.closeSheet() },
        sheetState = sheetState,
        containerColor = glass.dockBackground,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            when (sheet) {
                is ActiveDetailSheet.ProjectDetail -> {
                    val project = state.projects.find { it.id == sheet.projectId }
                    if (project != null) {
                        val client = state.clients.find { it.id == project.clientId }
                        val lead = state.team.find { it.id == project.leadId }
                        SheetHeader(title = project.title, subtitle = "${client?.name ?: "Studio"} • ${project.tag}") {
                            viewModel.closeSheet()
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = project.summary,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GlassCard(modifier = Modifier.weight(1f)) {
                                Text("Budget", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(formatUsd(project.budget), style = MaterialTheme.typography.titleLarge)
                            }
                            GlassCard(modifier = Modifier.weight(1f)) {
                                Text("Logged", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${project.loggedHours}h", style = MaterialTheme.typography.titleLarge)
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text("Stage Pipeline", style = MaterialTheme.typography.labelLarge)
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ProjectStage.entries) { stage ->
                                FilterChip(
                                    selected = project.stage == stage,
                                    onClick = { viewModel.moveProjectStage(project.id, stage) },
                                    label = { Text(stage.label) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Lead: ${lead?.name ?: "Aria Chen"}", style = MaterialTheme.typography.bodyMedium)
                            Button(
                                onClick = {
                                    viewModel.switchTimerProject(project.id)
                                    viewModel.closeSheet()
                                },
                                shape = CircleShape
                            ) {
                                Text("Track Time Here")
                            }
                        }
                    }
                }

                is ActiveDetailSheet.ClientDetail -> {
                    val client = state.clients.find { it.id == sheet.clientId }
                    if (client != null) {
                        val clientProjects = state.projects.filter { it.clientId == client.id }
                        val clientBilled = state.invoices.filter { it.clientId == client.id }.sumOf { it.amount }
                        SheetHeader(title = client.name, subtitle = "${client.industry} • ${client.location}") {
                            viewModel.closeSheet()
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Primary Contact", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(client.contactName, style = MaterialTheme.typography.titleMedium)
                            Text(client.contactEmail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            GlassCard(modifier = Modifier.weight(1f)) {
                                Text("Total Billed", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(formatUsd(clientBilled), style = MaterialTheme.typography.titleLarge)
                            }
                            GlassCard(modifier = Modifier.weight(1f)) {
                                Text("Projects", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${clientProjects.size}", style = MaterialTheme.typography.titleLarge)
                            }
                        }
                    }
                }

                is ActiveDetailSheet.InvoiceDetail -> {
                    val invoice = state.invoices.find { it.id == sheet.invoiceId }
                    if (invoice != null) {
                        val clientName = state.clients.find { it.id == invoice.clientId }?.name ?: "Studio Client"
                        val projectName = state.projects.find { it.id == invoice.projectId }?.title ?: "Engagement"
                        SheetHeader(title = invoice.number, subtitle = "$clientName • $projectName") {
                            viewModel.closeSheet()
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        OdometerText(
                            text = formatUsd(invoice.amount),
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Issued ${invoice.issuedDate} • Due ${invoice.dueDate}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Update Status", style = MaterialTheme.typography.labelLarge)
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(InvoiceStatus.entries) { status ->
                                FilterChip(
                                    selected = invoice.status == status,
                                    onClick = { viewModel.updateInvoiceStatus(invoice.id, status) },
                                    label = { Text(status.label) }
                                )
                            }
                        }
                    }
                }

                is ActiveDetailSheet.ThreadDetail -> {
                    val thread = state.inbox.find { it.id == sheet.threadId }
                    if (thread != null) {
                        var replyText by remember(thread.id) { mutableStateOf("") }
                        SheetHeader(title = thread.senderName, subtitle = thread.subject) {
                            viewModel.closeSheet()
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 280.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(thread.messages, key = { it.id }) { msg ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (msg.isFromStudio) {
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                                    } else {
                                        glass.glassFillElevated
                                    },
                                    border = BorderStroke(1.dp, glass.glassBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(msg.author, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                            Text(msg.time, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(msg.body, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = replyText,
                                onValueChange = { replyText = it },
                                placeholder = { Text("Write a reply…") },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp)
                            )
                            Button(
                                onClick = {
                                    viewModel.sendInboxReply(thread.id, replyText)
                                    replyText = ""
                                },
                                enabled = replyText.isNotBlank(),
                                shape = CircleShape
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send reply")
                            }
                        }
                    }
                }

                is ActiveDetailSheet.MediaPreview -> {
                    val asset = state.media.find { it.id == sheet.assetId }
                    if (asset != null) {
                        SheetHeader(title = asset.title, subtitle = "${asset.format} • ${asset.dimensions} • ${asset.sizeLabel}") {
                            viewModel.closeSheet()
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        if (asset.drawableRes != null) {
                            Image(
                                painter = painterResource(id = asset.drawableRes),
                                contentDescription = asset.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 10f)
                                    .clip(RoundedCornerShape(18.dp))
                            )
                        }
                    }
                }

                is ActiveDetailSheet.TimeTrackerControl -> {
                    val activeProj = state.projects.find { it.id == state.timerProjectId } ?: state.projects.firstOrNull()
                    val h = state.timerSeconds / 3600
                    val m = (state.timerSeconds % 3600) / 60
                    val s = state.timerSeconds % 60
                    val formatted = "%02d:%02d:%02d".format(h, m, s)

                    SheetHeader(title = "Studio Time Tracker", subtitle = activeProj?.title ?: "Select project") {
                        viewModel.closeSheet()
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    GlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = formatted,
                                style = MaterialTheme.typography.displayMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { viewModel.toggleTimerRunning() },
                                    shape = CircleShape
                                ) {
                                    Icon(
                                        imageVector = if (state.isTimerRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (state.isTimerRunning) "Pause" else "Start")
                                }
                                Button(
                                    onClick = { viewModel.commitTrackedTime() },
                                    shape = CircleShape
                                ) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Log")
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Switch Active Project", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    state.projects.forEach { proj ->
                        val selected = proj.id == state.timerProjectId
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else glass.glassFill,
                            border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else glass.glassBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { viewModel.switchTimerProject(proj.id) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(proj.title, style = MaterialTheme.typography.titleMedium)
                                Text("${proj.loggedHours}h", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                            }
                        }
                    }
                }

                is ActiveDetailSheet.NewProjectForm -> {
                    var title by remember { mutableStateOf("") }
                    var budget by remember { mutableStateOf("28000") }
                    var tag by remember { mutableStateOf("Design System") }
                    var summary by remember { mutableStateOf("") }
                    var selectedClientId by remember { mutableStateOf(state.clients.firstOrNull()?.id ?: "c1") }

                    SheetHeader(title = "Launch New Project", subtitle = "Creates a linked workspace engagement") {
                        viewModel.closeSheet()
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Project Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("form_project_title")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = budget,
                            onValueChange = { budget = it.filter(Char::isDigit) },
                            label = { Text("Budget (USD)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = tag,
                            onValueChange = { tag = it },
                            label = { Text("Discipline Tag") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Client", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.clients) { client ->
                            FilterChip(
                                selected = selectedClientId == client.id,
                                onClick = { selectedClientId = client.id },
                                label = { Text(client.name) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = summary,
                        onValueChange = { summary = it },
                        label = { Text("Scope Summary") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            viewModel.createProject(
                                title = title,
                                clientId = selectedClientId,
                                budget = budget.toIntOrNull() ?: 25000,
                                tag = tag,
                                summary = summary
                            )
                        },
                        enabled = title.isNotBlank(),
                        shape = CircleShape,
                        modifier = Modifier.fillMaxWidth().testTag("submit_new_project")
                    ) {
                        Text("Create Project")
                    }
                }

                is ActiveDetailSheet.NewClientForm -> {
                    var name by remember { mutableStateOf("") }
                    var industry by remember { mutableStateOf("") }
                    var contact by remember { mutableStateOf("") }
                    var email by remember { mutableStateOf("") }
                    var tier by remember { mutableStateOf(ClientTier.RETAINER) }

                    SheetHeader(title = "Onboard Client", subtitle = "Add partner to Velvet Studio directory") {
                        viewModel.closeSheet()
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Company Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = industry,
                        onValueChange = { industry = it },
                        label = { Text("Industry") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = contact,
                            onValueChange = { contact = it },
                            label = { Text("Contact Name") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ClientTier.entries) { itemTier ->
                            FilterChip(
                                selected = tier == itemTier,
                                onClick = { tier = itemTier },
                                label = { Text(itemTier.label) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { viewModel.createClient(name, industry, contact, email, tier) },
                        enabled = name.isNotBlank(),
                        shape = CircleShape,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Add Client")
                    }
                }

                is ActiveDetailSheet.NewInvoiceForm -> {
                    var amount by remember { mutableStateOf("16500") }
                    var clientId by remember { mutableStateOf(state.clients.firstOrNull()?.id ?: "c1") }
                    var projectId by remember { mutableStateOf(state.projects.firstOrNull()?.id ?: "p1") }
                    var status by remember { mutableStateOf(InvoiceStatus.PENDING) }

                    SheetHeader(title = "Issue Studio Invoice", subtitle = "Updates live revenue odometers") {
                        viewModel.closeSheet()
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it.filter(Char::isDigit) },
                        label = { Text("Amount (USD)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Client", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.clients) { c ->
                            FilterChip(selected = clientId == c.id, onClick = { clientId = c.id }, label = { Text(c.name) })
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Project", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.projects) { p ->
                            FilterChip(selected = projectId == p.id, onClick = { projectId = p.id }, label = { Text(p.title) })
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Initial Status", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(InvoiceStatus.entries) { st ->
                            FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st.label) })
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.createInvoice(clientId, projectId, amount.toIntOrNull() ?: 5000, status) },
                        shape = CircleShape,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Issue Invoice")
                    }
                }

                is ActiveDetailSheet.NewSessionForm -> {
                    var title by remember { mutableStateOf("") }
                    var timeSlot by remember { mutableStateOf("16:30") }
                    var category by remember { mutableStateOf("Review") }
                    var room by remember { mutableStateOf("Glass Room B") }
                    var dayIdx by remember { mutableIntStateOf(state.selectedScheduleDay) }
                    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri")

                    SheetHeader(title = "Schedule Studio Session", subtitle = "Add review or sprint block") {
                        viewModel.closeSheet()
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Session Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = timeSlot,
                            onValueChange = { timeSlot = it },
                            label = { Text("Time (e.g. 16:30)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = room,
                            onValueChange = { room = it },
                            label = { Text("Location / Link") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(days.indices.toList()) { idx ->
                            FilterChip(selected = dayIdx == idx, onClick = { dayIdx = idx }, label = { Text(days[idx]) })
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { viewModel.createSession(title, dayIdx, timeSlot, category, room) },
                        enabled = title.isNotBlank(),
                        shape = CircleShape,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Book Session")
                    }
                }

                is ActiveDetailSheet.CsvExportPreview -> {
                    val clipboard = LocalClipboardManager.current
                    val context = LocalContext.current
                    SheetHeader(title = "CSV Ledger Export", subtitle = "${sheet.rowCount} invoice rows generated") {
                        viewModel.closeSheet()
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, glass.glassBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 220.dp)
                    ) {
                        Text(
                            text = sheet.csvContent,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .verticalScroll(rememberScrollState())
                                .padding(12.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(sheet.csvContent))
                            },
                            shape = CircleShape,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copy CSV")
                        }
                        Button(
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/csv"
                                    putExtra(Intent.EXTRA_SUBJECT, "Velvet Studio Invoices.csv")
                                    putExtra(Intent.EXTRA_TEXT, sheet.csvContent)
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Share Invoices CSV"))
                            },
                            shape = CircleShape,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Share CSV")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SheetHeader(
    title: String,
    subtitle: String,
    onClose: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.headlineMedium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        IconButton(onClick = onClose) {
            Icon(Icons.Filled.Close, contentDescription = "Close sheet")
        }
    }
    Spacer(modifier = Modifier.height(8.dp))
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}
