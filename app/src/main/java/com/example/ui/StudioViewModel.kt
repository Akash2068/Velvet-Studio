package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ActiveDetailSheet
import com.example.data.ActivityCategory
import com.example.data.ActivityEntry
import com.example.data.AvailabilityStatus
import com.example.data.ClientTier
import com.example.data.InboxMessage
import com.example.data.InvoiceStatus
import com.example.data.ProjectStage
import com.example.data.ScheduleSession
import com.example.data.StudioClient
import com.example.data.StudioInvoice
import com.example.data.StudioProject
import com.example.data.StudioSampleData
import com.example.data.StudioSection
import com.example.data.StudioSnapshot
import com.example.data.StudioUiState
import com.example.data.TimeframeRange
import com.example.ui.theme.StudioThemePreset
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class StudioViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

    private val undoStack = ArrayDeque<StudioSnapshot>()

    init {
        // Trigger subtle staggered cinematic reveal right after mount
        viewModelScope.launch {
            delay(90)
            _uiState.update { it.copy(introRevealed = true) }
        }
        // Persistent live studio time tracker ticker
        viewModelScope.launch {
            while (true) {
                delay(1000)
                _uiState.update { state ->
                    if (state.isTimerRunning) {
                        state.copy(timerSeconds = state.timerSeconds + 1L)
                    } else {
                        state
                    }
                }
            }
        }
    }

    private fun createInitialState(): StudioUiState = StudioUiState(
        projects = StudioSampleData.projects,
        clients = StudioSampleData.clients,
        invoices = StudioSampleData.invoices,
        team = StudioSampleData.team,
        schedule = StudioSampleData.schedule,
        inbox = StudioSampleData.inbox,
        media = StudioSampleData.media,
        activity = StudioSampleData.activity,
        chartByTimeframe = StudioSampleData.chartByTimeframe
    )

    private fun pushSnapshot(state: StudioUiState) {
        if (undoStack.size >= 15) undoStack.removeFirst()
        undoStack.addLast(
            StudioSnapshot(
                projects = state.projects,
                clients = state.clients,
                invoices = state.invoices,
                team = state.team,
                schedule = state.schedule,
                inbox = state.inbox,
                activity = state.activity
            )
        )
    }

    fun navigateTo(section: StudioSection) {
        _uiState.update { state ->
            if (state.currentSection == section) {
                state.copy(isCommandPaletteOpen = false)
            } else {
                val nextStack = (state.backStack.filterNot { it == section } + section).takeLast(8)
                state.copy(
                    currentSection = section,
                    backStack = nextStack,
                    isCommandPaletteOpen = false
                )
            }
        }
    }

    fun navigateBack(): Boolean {
        val current = _uiState.value
        if (current.isCommandPaletteOpen) {
            closeCommandPalette()
            return true
        }
        if (current.activeSheet != null) {
            closeSheet()
            return true
        }
        if (current.backStack.size > 1) {
            val popped = current.backStack.dropLast(1)
            _uiState.update {
                it.copy(
                    currentSection = popped.last(),
                    backStack = popped
                )
            }
            return true
        }
        if (current.currentSection != StudioSection.OVERVIEW) {
            _uiState.update {
                it.copy(
                    currentSection = StudioSection.OVERVIEW,
                    backStack = listOf(StudioSection.OVERVIEW)
                )
            }
            return true
        }
        return false
    }

    fun setTimeframe(range: TimeframeRange) {
        _uiState.update { it.copy(timeframe = range) }
    }

    fun setThemePreset(preset: StudioThemePreset) {
        _uiState.update { it.copy(themePreset = preset) }
    }

    fun toggleOdometer(enabled: Boolean) {
        _uiState.update { it.copy(odometerEnabled = enabled) }
    }

    fun toggleCompactDensity(compact: Boolean) {
        _uiState.update { it.copy(compactDensity = compact) }
    }

    fun openCommandPalette() {
        _uiState.update { it.copy(isCommandPaletteOpen = true, commandQuery = "") }
    }

    fun closeCommandPalette() {
        _uiState.update { it.copy(isCommandPaletteOpen = false, commandQuery = "") }
    }

    fun updateCommandQuery(query: String) {
        _uiState.update { it.copy(commandQuery = query) }
    }

    fun openSheet(sheet: ActiveDetailSheet) {
        _uiState.update { it.copy(activeSheet = sheet, isCommandPaletteOpen = false) }
    }

    fun closeSheet() {
        _uiState.update { it.copy(activeSheet = null) }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun undoLastAction() {
        val snapshot = undoStack.removeLastOrNull() ?: return
        _uiState.update {
            it.copy(
                projects = snapshot.projects,
                clients = snapshot.clients,
                invoices = snapshot.invoices,
                team = snapshot.team,
                schedule = snapshot.schedule,
                inbox = snapshot.inbox,
                activity = snapshot.activity,
                canUndo = undoStack.isNotEmpty(),
                snackbarMessage = "Action reverted"
            )
        }
    }

    // --- Projects ---
    fun setProjectStageFilter(stage: ProjectStage?) {
        _uiState.update { it.copy(selectedProjectStageFilter = stage) }
    }

    fun moveProjectStage(projectId: String, newStage: ProjectStage) {
        _uiState.update { state ->
            val target = state.projects.find { it.id == projectId } ?: return@update state
            if (target.stage == newStage) return@update state
            pushSnapshot(state)
            val newProgress = when (newStage) {
                ProjectStage.BACKLOG -> 0.15f
                ProjectStage.IN_PROGRESS -> target.progress.coerceIn(0.35f, 0.80f)
                ProjectStage.REVIEW -> 0.90f
                ProjectStage.SHIPPED -> 1.0f
            }
            val updatedProjects = state.projects.map {
                if (it.id == projectId) it.copy(stage = newStage, progress = newProgress) else it
            }
            val newLog = ActivityEntry(
                id = "act_${System.currentTimeMillis()}",
                title = "Stage moved: ${target.title}",
                detail = "${target.stage.label} → ${newStage.label}",
                timestamp = "Just now",
                category = ActivityCategory.PROJECT
            )
            state.copy(
                projects = updatedProjects,
                activity = listOf(newLog) + state.activity,
                canUndo = true,
                snackbarMessage = "${target.title} moved to ${newStage.label}"
            )
        }
    }

    fun createProject(title: String, clientId: String, budget: Int, tag: String, summary: String) {
        if (title.isBlank()) return
        _uiState.update { state ->
            pushSnapshot(state)
            val newProj = StudioProject(
                id = "p_${System.currentTimeMillis()}",
                title = title.trim(),
                clientId = clientId,
                leadId = state.team.firstOrNull()?.id ?: "t1",
                stage = ProjectStage.IN_PROGRESS,
                progress = 0.25f,
                budget = budget.coerceAtLeast(1000),
                loggedHours = 4.0,
                dueDate = "Jan 18",
                tag = tag.ifBlank { "Product" },
                summary = summary.ifBlank { "New studio engagement initialized in V63 workspace." }
            )
            val newLog = ActivityEntry(
                id = "act_${System.currentTimeMillis()}",
                title = "Project launched: ${newProj.title}",
                detail = "Budget $${newProj.budget}",
                timestamp = "Just now",
                category = ActivityCategory.PROJECT
            )
            state.copy(
                projects = listOf(newProj) + state.projects,
                activity = listOf(newLog) + state.activity,
                activeSheet = null,
                canUndo = true,
                snackbarMessage = "Created project ${newProj.title}"
            )
        }
    }

    // --- Clients ---
    fun createClient(name: String, industry: String, contactName: String, email: String, tier: ClientTier) {
        if (name.isBlank()) return
        _uiState.update { state ->
            pushSnapshot(state)
            val client = StudioClient(
                id = "c_${System.currentTimeMillis()}",
                name = name.trim(),
                industry = industry.ifBlank { "Design & Tech" },
                contactName = contactName.ifBlank { "Studio Contact" },
                contactEmail = email.ifBlank { "hello@client.studio" },
                tier = tier,
                satisfactionScore = 96,
                location = "Remote"
            )
            val log = ActivityEntry(
                id = "act_${System.currentTimeMillis()}",
                title = "New client onboarded",
                detail = "${client.name} (${client.tier.label})",
                timestamp = "Just now",
                category = ActivityCategory.COMMS
            )
            state.copy(
                clients = listOf(client) + state.clients,
                activity = listOf(log) + state.activity,
                activeSheet = null,
                canUndo = true,
                snackbarMessage = "Added ${client.name}"
            )
        }
    }

    // --- Invoices & CSV Export ---
    fun setInvoiceFilter(status: InvoiceStatus?) {
        _uiState.update { it.copy(selectedInvoiceFilter = status) }
    }

    fun updateInvoiceStatus(invoiceId: String, newStatus: InvoiceStatus) {
        _uiState.update { state ->
            val inv = state.invoices.find { it.id == invoiceId } ?: return@update state
            if (inv.status == newStatus) return@update state
            pushSnapshot(state)
            val updated = state.invoices.map {
                if (it.id == invoiceId) it.copy(status = newStatus) else it
            }
            val log = ActivityEntry(
                id = "act_${System.currentTimeMillis()}",
                title = "Invoice ${inv.number} → ${newStatus.label}",
                detail = "Amount $${inv.amount}",
                timestamp = "Just now",
                category = ActivityCategory.FINANCE
            )
            state.copy(
                invoices = updated,
                activity = listOf(log) + state.activity,
                canUndo = true,
                snackbarMessage = "${inv.number} marked ${newStatus.label}"
            )
        }
    }

    fun createInvoice(clientId: String, projectId: String, amount: Int, status: InvoiceStatus) {
        _uiState.update { state ->
            pushSnapshot(state)
            val nextNumber = "INV-${2048 + state.invoices.size}"
            val newInv = StudioInvoice(
                id = "i_${System.currentTimeMillis()}",
                number = nextNumber,
                clientId = clientId,
                projectId = projectId,
                amount = amount.coerceAtLeast(500),
                status = status,
                issuedDate = "Dec 06",
                dueDate = "Dec 20"
            )
            val log = ActivityEntry(
                id = "act_${System.currentTimeMillis()}",
                title = "Created $nextNumber",
                detail = "Issued for $${newInv.amount}",
                timestamp = "Just now",
                category = ActivityCategory.FINANCE
            )
            state.copy(
                invoices = listOf(newInv) + state.invoices,
                activity = listOf(log) + state.activity,
                activeSheet = null,
                canUndo = true,
                snackbarMessage = "Issued $nextNumber"
            )
        }
    }

    fun openCsvExport() {
        val state = _uiState.value
        val rows = state.invoices.filter {
            state.selectedInvoiceFilter == null || it.status == state.selectedInvoiceFilter
        }
        val sb = StringBuilder()
        sb.appendLine("Invoice,Client,Project,AmountUSD,Status,Issued,Due")
        rows.forEach { inv ->
            val clientName = state.clients.find { it.id == inv.clientId }?.name ?: "Unknown"
            val projectName = state.projects.find { it.id == inv.projectId }?.title ?: "Studio"
            sb.appendLine("${csvEscape(inv.number)},${csvEscape(clientName)},${csvEscape(projectName)},${inv.amount},${inv.status.label},${inv.issuedDate},${inv.dueDate}")
        }
        val log = ActivityEntry(
            id = "act_${System.currentTimeMillis()}",
            title = "Exported Invoices CSV",
            detail = "${rows.size} ledger records prepared",
            timestamp = "Just now",
            category = ActivityCategory.FINANCE
        )
        _uiState.update {
            it.copy(
                activity = listOf(log) + it.activity,
                activeSheet = ActiveDetailSheet.CsvExportPreview(sb.toString(), rows.size)
            )
        }
    }

    private fun csvEscape(value: String): String {
        val needsQuotes = value.contains(',') || value.contains('"') || value.contains('\n')
        val escaped = value.replace("\"", "\"\"")
        return if (needsQuotes) "\"$escaped\"" else escaped
    }

    // --- Team ---
    fun cycleMemberAvailability(memberId: String) {
        _uiState.update { state ->
            val updated = state.team.map { member ->
                if (member.id == memberId) {
                    val values = AvailabilityStatus.entries
                    val next = values[(values.indexOf(member.status) + 1) % values.size]
                    member.copy(status = next)
                } else member
            }
            state.copy(team = updated)
        }
    }

    // --- Schedule ---
    fun selectScheduleDay(dayIndex: Int) {
        _uiState.update { it.copy(selectedScheduleDay = dayIndex.coerceIn(0, 4)) }
    }

    fun createSession(title: String, dayIndex: Int, timeSlot: String, category: String, room: String) {
        if (title.isBlank()) return
        _uiState.update { state ->
            pushSnapshot(state)
            val session = ScheduleSession(
                id = "s_${System.currentTimeMillis()}",
                title = title.trim(),
                dayIndex = dayIndex.coerceIn(0, 4),
                timeSlot = timeSlot.ifBlank { "16:30" },
                durationLabel = "45m",
                clientId = state.clients.firstOrNull()?.id,
                category = category.ifBlank { "Review" },
                roomOrLink = room.ifBlank { "Glass Room B" }
            )
            val log = ActivityEntry(
                id = "act_${System.currentTimeMillis()}",
                title = "Scheduled ${session.title}",
                detail = "${session.timeSlot} • ${session.roomOrLink}",
                timestamp = "Just now",
                category = ActivityCategory.COMMS
            )
            state.copy(
                schedule = (state.schedule + session).sortedBy { it.timeSlot },
                selectedScheduleDay = session.dayIndex,
                activity = listOf(log) + state.activity,
                activeSheet = null,
                canUndo = true,
                snackbarMessage = "Added ${session.title} to schedule"
            )
        }
    }

    // --- Inbox ---
    fun toggleInboxUnreadOnly() {
        _uiState.update { it.copy(inboxUnreadOnly = !it.inboxUnreadOnly) }
    }

    fun markThreadRead(threadId: String) {
        _uiState.update { state ->
            state.copy(
                inbox = state.inbox.map { if (it.id == threadId) it.copy(unread = false) else it }
            )
        }
    }

    fun sendInboxReply(threadId: String, messageBody: String) {
        if (messageBody.isBlank()) return
        _uiState.update { state ->
            val thread = state.inbox.find { it.id == threadId } ?: return@update state
            pushSnapshot(state)
            val msg = InboxMessage(
                id = "msg_${System.currentTimeMillis()}",
                author = "Aria Chen",
                body = messageBody.trim(),
                time = "Just now",
                isFromStudio = true
            )
            val updatedInbox = state.inbox.map {
                if (it.id == threadId) {
                    it.copy(
                        unread = false,
                        preview = msg.body,
                        timestamp = "Just now",
                        messages = it.messages + msg
                    )
                } else it
            }
            val log = ActivityEntry(
                id = "act_${System.currentTimeMillis()}",
                title = "Replied to ${thread.senderName}",
                detail = msg.body.take(60),
                timestamp = "Just now",
                category = ActivityCategory.COMMS
            )
            state.copy(
                inbox = updatedInbox,
                activity = listOf(log) + state.activity,
                canUndo = true,
                snackbarMessage = "Reply sent to ${thread.senderName}"
            )
        }
    }

    // --- Activity ---
    fun setActivityFilter(category: ActivityCategory) {
        _uiState.update { it.copy(selectedActivityFilter = category) }
    }

    // --- Floating Time Tracker Pill ---
    fun toggleTimerRunning() {
        _uiState.update { it.copy(isTimerRunning = !it.isTimerRunning) }
    }

    fun switchTimerProject(projectId: String) {
        _uiState.update { it.copy(timerProjectId = projectId) }
    }

    fun commitTrackedTime() {
        _uiState.update { state ->
            val proj = state.projects.find { it.id == state.timerProjectId } ?: return@update state
            val hoursAdded = ((state.timerSeconds / 3600.0).coerceAtLeast(0.25) * 10.0).roundToInt() / 10.0
            pushSnapshot(state)
            val updatedProjects = state.projects.map {
                if (it.id == proj.id) it.copy(loggedHours = it.loggedHours + hoursAdded) else it
            }
            val log = ActivityEntry(
                id = "act_${System.currentTimeMillis()}",
                title = "Logged ${hoursAdded}h on ${proj.title}",
                detail = "Committed from floating studio timer",
                timestamp = "Just now",
                category = ActivityCategory.TIME
            )
            state.copy(
                projects = updatedProjects,
                activity = listOf(log) + state.activity,
                timerSeconds = 0L,
                isTimerRunning = false,
                activeSheet = null,
                canUndo = true,
                snackbarMessage = "Committed ${hoursAdded}h to ${proj.title}"
            )
        }
    }

    // --- Settings ---
    fun resetDemoData() {
        undoStack.clear()
        _uiState.value = createInitialState().copy(
            introRevealed = true,
            snackbarMessage = "Workspace restored to default records"
        )
    }
}
