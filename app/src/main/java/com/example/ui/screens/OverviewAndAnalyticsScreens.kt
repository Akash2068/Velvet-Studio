package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActiveDetailSheet
import com.example.data.InvoiceStatus
import com.example.data.ProjectStage
import com.example.data.StudioSection
import com.example.data.StudioUiState
import com.example.data.TimeframeRange
import com.example.ui.components.DonutSlice
import com.example.ui.components.GlassCard
import com.example.ui.components.OdometerText
import com.example.ui.components.RevenueBezierChart
import com.example.ui.components.StatusPill
import com.example.ui.components.StudioRingChart
import com.example.ui.theme.LocalStudioGlass
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

fun formatUsd(amount: Int): String =
    "$" + NumberFormat.getNumberInstance(Locale.US).format(amount)

@Composable
fun OverviewScreen(
    state: StudioUiState,
    isWideScreen: Boolean,
    onSelectTimeframe: (TimeframeRange) -> Unit,
    onNavigate: (StudioSection) -> Unit,
    onOpenSheet: (ActiveDetailSheet) -> Unit,
    onExportCsv: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalStudioGlass.current
    val paidRevenue = state.invoices.filter { it.status == InvoiceStatus.PAID }.sumOf { it.amount }
    val pendingRevenue = state.invoices.filter { it.status == InvoiceStatus.PENDING || it.status == InvoiceStatus.OVERDUE }.sumOf { it.amount }
    val timeframeFactor = when (state.timeframe) {
        TimeframeRange.D7 -> 0.28
        TimeframeRange.D30 -> 1.0
        TimeframeRange.D90 -> 2.75
        TimeframeRange.Y1 -> 8.4
    }
    val displayRevenue = (paidRevenue * timeframeFactor).roundToInt()
    val totalHours = (state.projects.sumOf { it.loggedHours } * timeframeFactor).roundToInt()
    val activeProjectsCount = state.projects.count { it.stage != ProjectStage.SHIPPED }
    val totalBilled = (paidRevenue + pendingRevenue).coerceAtLeast(1)
    val collectionRate = ((paidRevenue.toFloat() / totalBilled.toFloat()) * 100f).roundToInt()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Burgundy Glass Studio Card
        item {
            AnimatedVisibility(
                visible = state.introRevealed,
                enter = fadeIn() + slideInVertically(
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                ) { it / 6 }
            ) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    border = BorderStroke(1.dp, glass.glassBorder),
                    shadowElevation = 12.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_studio_hero_1796556673194),
                            contentDescription = "Burgundy glass studio backdrop",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color(0xCC18080E),
                                            Color(0xE816070D)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusPill(
                                    label = "STUDIO PULSE • LIVE",
                                    color = glass.positive
                                )
                                TimeframePillStrip(
                                    selected = state.timeframe,
                                    onSelect = onSelectTimeframe
                                )
                            }

                            Column {
                                Text(
                                    text = "Collected Studio Volume (${state.timeframe.label})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFD6B8C1)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    OdometerText(
                                        text = formatUsd(displayRevenue),
                                        style = MaterialTheme.typography.displayLarge,
                                        color = Color(0xFFFDF2F4),
                                        animateRoll = state.odometerEnabled
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = glass.positive.copy(alpha = 0.16f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.TrendingUp,
                                                contentDescription = null,
                                                tint = glass.positive,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "+18.4%",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = glass.positive
                                            )
                                        }
                                    }
                                }
                            }

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                item {
                                    Button(
                                        onClick = { onOpenSheet(ActiveDetailSheet.NewProjectForm) },
                                        shape = CircleShape,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        modifier = Modifier.testTag("hero_new_project_btn")
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("New Project")
                                    }
                                }
                                item {
                                    OutlinedButton(
                                        onClick = { onOpenSheet(ActiveDetailSheet.NewInvoiceForm) },
                                        shape = CircleShape,
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFDF2F4))
                                    ) {
                                        Icon(Icons.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Issue Invoice")
                                    }
                                }
                                item {
                                    OutlinedButton(
                                        onClick = onExportCsv,
                                        shape = CircleShape,
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFDF2F4))
                                    ) {
                                        Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Export CSV")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Odometer KPI Grid
        item {
            AnimatedVisibility(
                visible = state.introRevealed,
                enter = fadeIn() + slideInVertically(
                    animationSpec = spring(stiffness = Spring.StiffnessLow)
                ) { it / 5 }
            ) {
                val kpis = listOf(
                    KpiItem("Active Projects", "$activeProjectsCount", "${state.projects.size} total", glass.champagne) {
                        onNavigate(StudioSection.PROJECTS)
                    },
                    KpiItem("Billable Hours", "${totalHours}h", "${state.timeframe.label} tracked", MaterialTheme.colorScheme.primary) {
                        onOpenSheet(ActiveDetailSheet.TimeTrackerControl)
                    },
                    KpiItem("Collection Rate", "$collectionRate%", "${formatUsd(pendingRevenue)} pending", glass.positive) {
                        onNavigate(StudioSection.INVOICES)
                    },
                    KpiItem("Unread Inbox", "${state.inbox.count { it.unread }}", "${state.inbox.size} threads", glass.sky) {
                        onNavigate(StudioSection.INBOX)
                    }
                )

                if (isWideScreen) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        kpis.forEach { kpi ->
                            KpiOdometerCard(
                                item = kpi,
                                animateRoll = state.odometerEnabled,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            KpiOdometerCard(kpis[0], state.odometerEnabled, Modifier.weight(1f))
                            KpiOdometerCard(kpis[1], state.odometerEnabled, Modifier.weight(1f))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            KpiOdometerCard(kpis[2], state.odometerEnabled, Modifier.weight(1f))
                            KpiOdometerCard(kpis[3], state.odometerEnabled, Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Cashflow Preview + Pipeline Ring
        item {
            val points = state.chartByTimeframe[state.timeframe].orEmpty()
            if (isWideScreen) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    GlassCard(modifier = Modifier.weight(1.3f)) {
                        RevenueBezierChart(points = points)
                    }
                    GlassCard(
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(StudioSection.PROJECTS) }
                    ) {
                        Text(
                            text = "Pipeline Breakdown",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        PipelineDonutContent(state)
                    }
                }
            } else {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Revenue Trajectory",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Full Analytics →",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { onNavigate(StudioSection.ANALYTICS) }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    RevenueBezierChart(points = points)
                }
            }
        }

        // Active Projects Snapshot
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Active Studio Projects",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Open Board",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { onNavigate(StudioSection.PROJECTS) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        items(state.projects.take(3), key = { it.id }) { project ->
            val clientName = state.clients.find { it.id == project.clientId }?.name ?: "Studio"
            val animatedProgress by animateFloatAsState(
                targetValue = project.progress,
                animationSpec = spring(stiffness = Spring.StiffnessLow),
                label = "overview_proj_progress"
            )
            GlassCard(
                onClick = { onOpenSheet(ActiveDetailSheet.ProjectDetail(project.id)) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = project.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$clientName • Due ${project.dueDate}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    StatusPill(
                        label = project.stage.label,
                        color = stageColor(project.stage)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.outlineVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${(project.progress * 100).roundToInt()}% complete",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${formatUsd(project.budget)} • ${project.loggedHours}h",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        // Recent Activity Pulse
        item {
            GlassCard(
                onClick = { onNavigate(StudioSection.ACTIVITY) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Studio Activity",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "View all activity",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                state.activity.take(3).forEachIndexed { idx, entry ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = entry.detail,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = entry.timestamp,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (idx < 2) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AnalyticsScreen(
    state: StudioUiState,
    onSelectTimeframe: (TimeframeRange) -> Unit,
    onNavigate: (StudioSection) -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalStudioGlass.current
    val points = state.chartByTimeframe[state.timeframe].orEmpty()
    val totalForecast = points.sumOf { it.revenue.toDouble() }.roundToInt()
    val avgTicket = if (state.invoices.isEmpty()) 0 else state.invoices.sumOf { it.amount } / state.invoices.size
    val totalUtilization = if (state.team.isEmpty()) 0 else state.team.sumOf { it.utilizationPercent } / state.team.size

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Performance & Cashflow",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Tap any point on the curve to scrub revenue",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TimeframePillStrip(selected = state.timeframe, onSelect = onSelectTimeframe)
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                KpiOdometerCard(
                    item = KpiItem("Period Volume", formatUsd(totalForecast), "${points.size} intervals", MaterialTheme.colorScheme.primary) {},
                    animateRoll = state.odometerEnabled,
                    modifier = Modifier.weight(1f)
                )
                KpiOdometerCard(
                    item = KpiItem("Avg Invoice", formatUsd(avgTicket), "$totalUtilization% team load", glass.champagne) {},
                    animateRoll = state.odometerEnabled,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            GlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
                RevenueBezierChart(points = points)
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Project Stage Distribution",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Projects →",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { onNavigate(StudioSection.PROJECTS) }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                PipelineDonutContent(state)
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Revenue by Client",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(12.dp))
                val maxClientRev = state.clients.maxOfOrNull { cl ->
                    state.invoices.filter { it.clientId == cl.id }.sumOf { it.amount }
                }?.coerceAtLeast(1) ?: 1

                state.clients.forEach { client ->
                    val billed = state.invoices.filter { it.clientId == client.id }.sumOf { it.amount }
                    val ratio by animateFloatAsState(
                        targetValue = billed.toFloat() / maxClientRev.toFloat(),
                        animationSpec = spring(stiffness = Spring.StiffnessLow),
                        label = "client_rev_bar"
                    )
                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = client.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = formatUsd(billed),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { ratio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(CircleShape),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.outlineVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PipelineDonutContent(state: StudioUiState) {
    val glass = LocalStudioGlass.current
    val slices = ProjectStage.entries.map { stage ->
        DonutSlice(
            label = stage.label,
            value = state.projects.count { it.stage == stage }.toFloat(),
            color = stageColor(stage)
        )
    }
    StudioRingChart(
        slices = slices,
        centerLabel = "PROJECTS",
        centerValue = state.projects.size.toString()
    )
}

@Composable
fun stageColor(stage: ProjectStage): Color {
    val glass = LocalStudioGlass.current
    return when (stage) {
        ProjectStage.BACKLOG -> glass.violet
        ProjectStage.IN_PROGRESS -> MaterialTheme.colorScheme.primary
        ProjectStage.REVIEW -> glass.champagne
        ProjectStage.SHIPPED -> glass.positive
    }
}

@Composable
fun TimeframePillStrip(
    selected: TimeframeRange,
    onSelect: (TimeframeRange) -> Unit
) {
    val glass = LocalStudioGlass.current
    Surface(
        shape = CircleShape,
        color = glass.dockBackground,
        border = BorderStroke(1.dp, glass.glassBorder)
    ) {
        Row(modifier = Modifier.padding(3.dp)) {
            TimeframeRange.entries.forEach { range ->
                val active = range == selected
                Surface(
                    shape = CircleShape,
                    color = if (active) MaterialTheme.colorScheme.primary else Color.Transparent,
                    modifier = Modifier
                        .testTag("timeframe_${range.label.lowercase()}")
                        .clip(CircleShape)
                        .clickable { onSelect(range) }
                ) {
                    Text(
                        text = range.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

data class KpiItem(
    val title: String,
    val value: String,
    val subtitle: String,
    val accent: Color,
    val onClick: () -> Unit
)

@Composable
fun KpiOdometerCard(
    item: KpiItem,
    animateRoll: Boolean,
    modifier: Modifier = Modifier
) {
    GlassCard(
        onClick = item.onClick,
        modifier = modifier
    ) {
        Text(
            text = item.title,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(6.dp))
        OdometerText(
            text = item.value,
            style = MaterialTheme.typography.headlineMedium,
            color = item.accent,
            animateRoll = animateRoll
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = item.subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
