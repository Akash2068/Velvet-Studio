package com.example.data

import androidx.annotation.DrawableRes
import com.example.ui.components.ChartDataPoint
import com.example.ui.theme.StudioThemePreset

enum class StudioSection(val title: String, val shortLabel: String) {
    OVERVIEW("Overview", "Overview"),
    ANALYTICS("Analytics", "Analytics"),
    PROJECTS("Projects", "Projects"),
    CLIENTS("Clients", "Clients"),
    INVOICES("Invoices", "Invoices"),
    TEAM("Team", "Team"),
    SCHEDULE("Schedule", "Schedule"),
    INBOX("Inbox", "Inbox"),
    MEDIA("Media", "Media"),
    ACTIVITY("Activity", "Activity"),
    SETTINGS("Settings", "Settings")
}

enum class TimeframeRange(val label: String) {
    D7("7D"),
    D30("30D"),
    D90("90D"),
    Y1("1Y")
}

enum class ProjectStage(val label: String) {
    BACKLOG("Backlog"),
    IN_PROGRESS("In Progress"),
    REVIEW("Review"),
    SHIPPED("Shipped")
}

enum class InvoiceStatus(val label: String) {
    PAID("Paid"),
    PENDING("Pending"),
    OVERDUE("Overdue"),
    DRAFT("Draft")
}

enum class ClientTier(val label: String) {
    RETAINER("Retainer"),
    ENTERPRISE("Enterprise"),
    SPRINT("Sprint")
}

enum class AvailabilityStatus(val label: String) {
    AVAILABLE("Available"),
    DEEP_WORK("Deep Work"),
    IN_MEETING("In Review")
}

enum class ActivityCategory(val label: String) {
    ALL("All"),
    PROJECT("Projects"),
    FINANCE("Finance"),
    TIME("Time"),
    COMMS("Inbox")
}

data class StudioProject(
    val id: String,
    val title: String,
    val clientId: String,
    val leadId: String,
    val stage: ProjectStage,
    val progress: Float,
    val budget: Int,
    val loggedHours: Double,
    val dueDate: String,
    val tag: String,
    val summary: String
)

data class StudioClient(
    val id: String,
    val name: String,
    val industry: String,
    val contactName: String,
    val contactEmail: String,
    val tier: ClientTier,
    val satisfactionScore: Int,
    val location: String
)

data class StudioInvoice(
    val id: String,
    val number: String,
    val clientId: String,
    val projectId: String,
    val amount: Int,
    val status: InvoiceStatus,
    val issuedDate: String,
    val dueDate: String
)

data class TeamMember(
    val id: String,
    val name: String,
    val role: String,
    val initials: String,
    val utilizationPercent: Int,
    val status: AvailabilityStatus,
    val hourlyRate: Int
)

data class ScheduleSession(
    val id: String,
    val title: String,
    val dayIndex: Int, // 0..4 (Mon..Fri)
    val timeSlot: String,
    val durationLabel: String,
    val clientId: String?,
    val category: String,
    val roomOrLink: String
)

data class InboxThread(
    val id: String,
    val senderName: String,
    val senderRole: String,
    val clientId: String?,
    val subject: String,
    val preview: String,
    val timestamp: String,
    val unread: Boolean,
    val messages: List<InboxMessage>
)

data class InboxMessage(
    val id: String,
    val author: String,
    val body: String,
    val time: String,
    val isFromStudio: Boolean
)

data class MediaAsset(
    val id: String,
    val title: String,
    val projectId: String,
    val format: String,
    val sizeLabel: String,
    val dimensions: String,
    @DrawableRes val drawableRes: Int?,
    val accentTag: String,
    val updatedAt: String
)

data class ActivityEntry(
    val id: String,
    val title: String,
    val detail: String,
    val timestamp: String,
    val category: ActivityCategory
)

sealed interface ActiveDetailSheet {
    data class ProjectDetail(val projectId: String) : ActiveDetailSheet
    data class ClientDetail(val clientId: String) : ActiveDetailSheet
    data class InvoiceDetail(val invoiceId: String) : ActiveDetailSheet
    data class ThreadDetail(val threadId: String) : ActiveDetailSheet
    data class MediaPreview(val assetId: String) : ActiveDetailSheet
    data object NewProjectForm : ActiveDetailSheet
    data object NewInvoiceForm : ActiveDetailSheet
    data object NewClientForm : ActiveDetailSheet
    data object NewSessionForm : ActiveDetailSheet
    data object TimeTrackerControl : ActiveDetailSheet
    data class CsvExportPreview(val csvContent: String, val rowCount: Int) : ActiveDetailSheet
}

data class StudioSnapshot(
    val projects: List<StudioProject>,
    val clients: List<StudioClient>,
    val invoices: List<StudioInvoice>,
    val team: List<TeamMember>,
    val schedule: List<ScheduleSession>,
    val inbox: List<InboxThread>,
    val activity: List<ActivityEntry>
)

data class StudioUiState(
    val currentSection: StudioSection = StudioSection.OVERVIEW,
    val backStack: List<StudioSection> = listOf(StudioSection.OVERVIEW),
    val timeframe: TimeframeRange = TimeframeRange.D30,
    val themePreset: StudioThemePreset = StudioThemePreset.BURGUNDY_GLASS,
    val odometerEnabled: Boolean = true,
    val compactDensity: Boolean = false,
    val introRevealed: Boolean = false,
    val projects: List<StudioProject> = emptyList(),
    val clients: List<StudioClient> = emptyList(),
    val invoices: List<StudioInvoice> = emptyList(),
    val team: List<TeamMember> = emptyList(),
    val schedule: List<ScheduleSession> = emptyList(),
    val inbox: List<InboxThread> = emptyList(),
    val media: List<MediaAsset> = emptyList(),
    val activity: List<ActivityEntry> = emptyList(),
    val selectedScheduleDay: Int = 1,
    val selectedInvoiceFilter: InvoiceStatus? = null,
    val selectedProjectStageFilter: ProjectStage? = null,
    val selectedActivityFilter: ActivityCategory = ActivityCategory.ALL,
    val inboxUnreadOnly: Boolean = false,
    val isCommandPaletteOpen: Boolean = false,
    val commandQuery: String = "",
    val activeSheet: ActiveDetailSheet? = null,
    val isTimerRunning: Boolean = true,
    val timerProjectId: String = "p1",
    val timerSeconds: Long = 5078L, // 01:24:38
    val snackbarMessage: String? = null,
    val canUndo: Boolean = false,
    val chartByTimeframe: Map<TimeframeRange, List<ChartDataPoint>> = emptyMap()
)
