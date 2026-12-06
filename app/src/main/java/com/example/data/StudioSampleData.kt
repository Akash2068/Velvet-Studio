package com.example.data

import com.example.R
import com.example.ui.components.ChartDataPoint

object StudioSampleData {

    val clients = listOf(
        StudioClient(
            id = "c1",
            name = "Atelier Lumina",
            industry = "Luxury Hardware",
            contactName = "Camille Laurent",
            contactEmail = "camille@atelierlumina.co",
            tier = ClientTier.RETAINER,
            satisfactionScore = 98,
            location = "Paris / Remote"
        ),
        StudioClient(
            id = "c2",
            name = "Kuroda Acoustics",
            industry = "Spatial Audio",
            contactName = "Kenji Kuroda",
            contactEmail = "k.kuroda@kuroda.audio",
            tier = ClientTier.ENTERPRISE,
            satisfactionScore = 95,
            location = "Tokyo"
        ),
        StudioClient(
            id = "c3",
            name = "Vespera Capital",
            industry = "Fintech",
            contactName = "Elena Vance",
            contactEmail = "elena@vespera.vc",
            tier = ClientTier.RETAINER,
            satisfactionScore = 94,
            location = "New York"
        ),
        StudioClient(
            id = "c4",
            name = "Solis Mobility",
            industry = "EV Systems",
            contactName = "Marcus Thorne",
            contactEmail = "mthorne@solismobility.io",
            tier = ClientTier.SPRINT,
            satisfactionScore = 91,
            location = "Munich"
        ),
        StudioClient(
            id = "c5",
            name = "Nocturne Editorial",
            industry = "Publishing",
            contactName = "Soren Lindqvist",
            contactEmail = "soren@nocturne.press",
            tier = ClientTier.SPRINT,
            satisfactionScore = 97,
            location = "Stockholm"
        )
    )

    val team = listOf(
        TeamMember("t1", "Aria Chen", "Principal Creative Director", "AC", 88, AvailabilityStatus.AVAILABLE, 195),
        TeamMember("t2", "Julian Vance", "Staff Motion & UI Engineer", "JV", 92, AvailabilityStatus.DEEP_WORK, 175),
        TeamMember("t3", "Nadia Okafor", "Design Systems Lead", "NO", 76, AvailabilityStatus.AVAILABLE, 165),
        TeamMember("t4", "Mateo Silva", "3D & Spatial Artist", "MS", 84, AvailabilityStatus.IN_MEETING, 160),
        TeamMember("t5", "Clara Moreau", "Product Strategist", "CM", 68, AvailabilityStatus.AVAILABLE, 150)
    )

    val projects = listOf(
        StudioProject(
            id = "p1",
            title = "Lumina Flagship OS",
            clientId = "c1",
            leadId = "t1",
            stage = ProjectStage.IN_PROGRESS,
            progress = 0.74f,
            budget = 48000,
            loggedHours = 186.5,
            dueDate = "Dec 18",
            tag = "Design System",
            summary = "End-to-end burgundy glass interface language, micro-motion specs, and interactive prototype deck."
        ),
        StudioProject(
            id = "p2",
            title = "Kuroda DAC Companion",
            clientId = "c2",
            leadId = "t2",
            stage = ProjectStage.REVIEW,
            progress = 0.91f,
            budget = 34500,
            loggedHours = 142.0,
            dueDate = "Dec 11",
            tag = "Mobile App",
            summary = "Native Android & spatial EQ control surface with tactile rotary feedback and firmware OTA."
        ),
        StudioProject(
            id = "p3",
            title = "Vespera LP Portal",
            clientId = "c3",
            leadId = "t3",
            stage = ProjectStage.IN_PROGRESS,
            progress = 0.56f,
            budget = 42000,
            loggedHours = 114.5,
            dueDate = "Dec 24",
            tag = "Web Platform",
            summary = "Real-time capital allocation cockpit featuring rolling odometer metrics and quarterly CSV statements."
        ),
        StudioProject(
            id = "p4",
            title = "Solis Cockpit v2",
            clientId = "c4",
            leadId = "t4",
            stage = ProjectStage.BACKLOG,
            progress = 0.18f,
            budget = 29000,
            loggedHours = 32.0,
            dueDate = "Jan 09",
            tag = "3D & Motion",
            summary = "Ambient cabin lighting shaders and instrument cluster typography system."
        ),
        StudioProject(
            id = "p5",
            title = "Nocturne Monograph",
            clientId = "c5",
            leadId = "t5",
            stage = ProjectStage.SHIPPED,
            progress = 1.0f,
            budget = 21500,
            loggedHours = 98.0,
            dueDate = "Nov 29",
            tag = "Brand & Editorial",
            summary = "Interactive archive experience and bespoke digital typography specimen launched on schedule."
        )
    )

    val invoices = listOf(
        StudioInvoice("i1", "INV-2048", "c1", "p1", 24000, InvoiceStatus.PAID, "Nov 18", "Dec 02"),
        StudioInvoice("i2", "INV-2049", "c2", "p2", 18500, InvoiceStatus.PENDING, "Nov 25", "Dec 10"),
        StudioInvoice("i3", "INV-2050", "c3", "p3", 21000, InvoiceStatus.PAID, "Nov 12", "Nov 26"),
        StudioInvoice("i4", "INV-2051", "c4", "p4", 12500, InvoiceStatus.OVERDUE, "Nov 02", "Nov 22"),
        StudioInvoice("i5", "INV-2052", "c5", "p5", 21500, InvoiceStatus.PAID, "Nov 29", "Dec 04"),
        StudioInvoice("i6", "INV-2053", "c1", "p1", 24000, InvoiceStatus.DRAFT, "Dec 05", "Dec 20")
    )

    val schedule = listOf(
        ScheduleSession("s1", "Lumina Motion Crit", 0, "10:00", "45m", "c1", "Design Review", "Studio Glass Room A"),
        ScheduleSession("s2", "Kuroda QA Sign-off", 1, "11:30", "60m", "c2", "Engineering", "Tokyo Bridge"),
        ScheduleSession("s3", "Weekly Studio Sync", 1, "14:00", "30m", null, "Internal", "Main Lounge"),
        ScheduleSession("s4", "Vespera Data Architecture", 2, "09:30", "60m", "c3", "Strategy", "Zoom Studio"),
        ScheduleSession("s5", "Solis 3D Material Pass", 3, "15:00", "90m", "c4", "3D Lab", "Render Bay 2"),
        ScheduleSession("s6", "Q4 Cashflow Retrospective", 4, "16:00", "45m", null, "Finance", "Boardroom")
    )

    val inbox = listOf(
        InboxThread(
            id = "m1",
            senderName = "Camille Laurent",
            senderRole = "VP Brand, Atelier Lumina",
            clientId = "c1",
            subject = "Glass refraction tokens & final deck",
            preview = "Loved the updated burgundy specular pass—can we lock v4 before Thursday's board?",
            timestamp = "12m ago",
            unread = true,
            messages = listOf(
                InboxMessage("msg1", "Camille Laurent", "Hi Aria, the latest motion study for Lumina Flagship OS looks extraordinary.", "09:14", false),
                InboxMessage("msg2", "Aria Chen", "Thank you Camille! We tuned the spring stiffness and glass border contrast overnight.", "09:28", true),
                InboxMessage("msg3", "Camille Laurent", "Loved the updated burgundy specular pass—can we lock v4 before Thursday's board?", "10:05", false)
            )
        ),
        InboxThread(
            id = "m2",
            senderName = "Kenji Kuroda",
            senderRole = "Founder, Kuroda Acoustics",
            clientId = "c2",
            subject = "DAC Companion rotary haptic build",
            preview = "Hardware team confirmed latency is under 8ms on the new Android build.",
            timestamp = "2h ago",
            unread = true,
            messages = listOf(
                InboxMessage("msg4", "Kenji Kuroda", "Hardware team confirmed latency is under 8ms on the new Android build.", "08:10", false)
            )
        ),
        InboxThread(
            id = "m3",
            senderName = "Elena Vance",
            senderRole = "Partner, Vespera Capital",
            clientId = "c3",
            subject = "INV-2050 settlement confirmation",
            preview = "Wire cleared this morning. Ready to kick off Milestone 2 on the LP portal.",
            timestamp = "Yesterday",
            unread = false,
            messages = listOf(
                InboxMessage("msg5", "Elena Vance", "Wire cleared this morning. Ready to kick off Milestone 2 on the LP portal.", "Yesterday", false)
            )
        ),
        InboxThread(
            id = "m4",
            senderName = "Marcus Thorne",
            senderRole = "Head of HMI, Solis Mobility",
            clientId = "c4",
            subject = "Invoice INV-2051 PO update",
            preview = "Procurement updated the PO number—resending payment authorization today.",
            timestamp = "2d ago",
            unread = false,
            messages = listOf(
                InboxMessage("msg6", "Marcus Thorne", "Procurement updated the PO number—resending payment authorization today.", "2d ago", false)
            )
        )
    )

    val media = listOf(
        MediaAsset(
            id = "a1",
            title = "V63 Glass Refraction Hero",
            projectId = "p1",
            format = "PNG • 4K",
            sizeLabel = "14.2 MB",
            dimensions = "3840 × 2160",
            drawableRes = R.drawable.img_studio_hero_1796556673194,
            accentTag = "Key Visual",
            updatedAt = "Today"
        ),
        MediaAsset(
            id = "a2",
            title = "Kuroda Reference DAC Render",
            projectId = "p2",
            format = "JPG • RAW",
            sizeLabel = "9.8 MB",
            dimensions = "3200 × 2400",
            drawableRes = R.drawable.img_media_showcase_one_1796556673175,
            accentTag = "Hardware",
            updatedAt = "2h ago"
        ),
        MediaAsset(
            id = "a3",
            title = "Kinetic Ruby Ribbon Study",
            projectId = "p5",
            format = "EXR • 3D",
            sizeLabel = "22.4 MB",
            dimensions = "3200 × 2400",
            drawableRes = R.drawable.img_media_showcase_two_1796556673937,
            accentTag = "Sculpture",
            updatedAt = "Yesterday"
        ),
        MediaAsset(
            id = "a4",
            title = "Studio Token Spec v6.3",
            projectId = "p3",
            format = "FIG • Tokens",
            sizeLabel = "4.1 MB",
            dimensions = "Vector Kit",
            drawableRes = null,
            accentTag = "System",
            updatedAt = "3d ago"
        )
    )

    val activity = listOf(
        ActivityEntry("act1", "Invoice INV-2052 settled", "Nocturne Editorial paid $21,500", "18m ago", ActivityCategory.FINANCE),
        ActivityEntry("act2", "Stage updated: Kuroda DAC", "Moved from In Progress → Review", "1h ago", ActivityCategory.PROJECT),
        ActivityEntry("act3", "Camille Laurent replied", "Thread: Glass refraction tokens & final deck", "2h ago", ActivityCategory.COMMS),
        ActivityEntry("act4", "Time logged on Lumina OS", "Aria Chen committed 3.5 hrs", "4h ago", ActivityCategory.TIME),
        ActivityEntry("act5", "Asset uploaded: Reference DAC", "Mateo Silva added 3200×2400 studio render", "Yesterday", ActivityCategory.PROJECT)
    )

    val chartByTimeframe = mapOf(
        TimeframeRange.D7 to listOf(
            ChartDataPoint("Mon", 11200f, 3.2f),
            ChartDataPoint("Tue", 14800f, 4.1f),
            ChartDataPoint("Wed", 13400f, 3.8f),
            ChartDataPoint("Thu", 18900f, 5.0f),
            ChartDataPoint("Fri", 21500f, 4.4f),
            ChartDataPoint("Sat", 16200f, 2.9f),
            ChartDataPoint("Sun", 24000f, 3.6f)
        ),
        TimeframeRange.D30 to listOf(
            ChartDataPoint("W1", 34500f, 12.4f),
            ChartDataPoint("W2", 41200f, 14.0f),
            ChartDataPoint("W3", 38900f, 11.8f),
            ChartDataPoint("W4", 52400f, 15.6f),
            ChartDataPoint("W5", 66500f, 16.2f)
        ),
        TimeframeRange.D90 to listOf(
            ChartDataPoint("Sep", 78000f, 28.0f),
            ChartDataPoint("Oct", 92400f, 31.5f),
            ChartDataPoint("Nov", 118500f, 34.2f),
            ChartDataPoint("Dec", 136800f, 36.8f)
        ),
        TimeframeRange.Y1 to listOf(
            ChartDataPoint("Q1", 214000f, 82.0f),
            ChartDataPoint("Q2", 268000f, 94.0f),
            ChartDataPoint("Q3", 312000f, 102.0f),
            ChartDataPoint("Q4", 384500f, 114.0f)
        )
    )
}
