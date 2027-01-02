package com.example.shiftly.utils

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.core.content.pm.PackageInfoCompat
import androidx.core.net.toUri
import com.example.shiftly.BuildConfig
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.RandomAccessFile
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException
import javax.net.ssl.SSLException
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.concurrent.atomic.AtomicLong
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class AppReleaseInfo(
    val tagName: String,
    val versionName: String,
    val releaseNotes: String,
    val changelogBullets: List<String>,
    val downloadUrl: String,
    val sizeBytes: Long
)

data class ReleaseLogEntry(
    val versionName: String,
    val publishedDate: String,
    val changes: List<String>
)

data class DownloadProgress(
    val downloadedBytes: Long,
    val totalBytes: Long,
    val percent: Int,
    val speedBytesPerSec: Long
)

object AppUpdateManager {

    private const val REPO_PATH = "Jeysi2405/Shiftly"
    private const val GITHUB_WEB_BASE = "https://github.com/$REPO_PATH"
    private const val GITHUB_WEB_LATEST_URL = "$GITHUB_WEB_BASE/releases/latest"
    private const val GITHUB_WEB_RELEASES_URL = "$GITHUB_WEB_BASE/releases"
    private const val GITHUB_WEB_EXPANDED_ASSETS_BASE_URL =
        "$GITHUB_WEB_BASE/releases/expanded_assets"
    private const val GITHUB_API_LATEST_RELEASE_URL =
        "https://api.github.com/repos/$REPO_PATH/releases/latest"
    private const val GITHUB_API_TAG_RELEASE_BASE_URL =
        "https://api.github.com/repos/$REPO_PATH/releases/tags"
    private const val GITHUB_API_RELEASES_LIST_URL =
        "https://api.github.com/repos/$REPO_PATH/releases?per_page=10"

    private const val USER_AGENT = "Shifty-Android/${BuildConfig.VERSION_NAME}"
    private const val ACCEPT_HTML =
        "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8"
    private const val ACCEPT_GITHUB_API = "application/vnd.github+json"
    private const val ACCEPT_BINARY = "*/*"

    private const val HEAD_CONNECT_TIMEOUT_MS = 4_000
    private const val HEAD_READ_TIMEOUT_MS = 4_000
    private const val METADATA_CONNECT_TIMEOUT_MS = 5_000
    private const val METADATA_READ_TIMEOUT_MS = 6_000
    private const val CONNECT_TIMEOUT_MS = 8_000
    private const val READ_TIMEOUT_MS = 10_000
    private const val BUFFER_SIZE = 128 * 1024
    private const val PARALLEL_STREAM_COUNT = 6
    private const val PROGRESS_EMIT_INTERVAL_MS = 100L
    private const val UPDATE_APK_FILE_NAME = "ShiftPay-update.apk"

    private val DISPLAY_DATE_FORMATTER: DateTimeFormatter =
        DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US)

    private val TAG_FROM_URL_REGEX = Regex("/releases/tag/([^\"'/?#\\s]+)")
    private val APK_HREF_REGEX = Regex("href=\"([^\"]*\\.apk)\"", RegexOption.IGNORE_CASE)
    private val DATETIME_ATTR_REGEX = Regex("datetime=\"([^\"]+)\"")
    private val SECTION_TAG_REGEX = Regex("<section\\b", RegexOption.IGNORE_CASE)
    private val MARKDOWN_BODY_REGEX = Regex("<div[^>]*class=\"[^\"]*markdown-body[^\"]*\"[^>]*>", RegexOption.IGNORE_CASE)
    private val DIV_TAG_REGEX = Regex("<(/?)div\\b[^>]*>", RegexOption.IGNORE_CASE)
    private val LI_OPEN_REGEX = Regex("<li[^>]*>", RegexOption.IGNORE_CASE)
    private val LI_CLOSE_REGEX = Regex("</li>", RegexOption.IGNORE_CASE)
    private val BR_TAG_REGEX = Regex("<br\\s*/?>", RegexOption.IGNORE_CASE)
    private val BLOCK_CLOSE_REGEX = Regex("</p>|</div>|</h[1-6]>", RegexOption.IGNORE_CASE)
    private val HTML_TAG_REGEX = Regex("<[^>]+>")
    private val MD_LINK_REGEX = Regex("\\[([^\\]]+)]\\([^)]+\\)")
    private val ESCAPED_PUNCT_REGEX = Regex("\\\\([`*_~+\\-()\\[\\]{}#!.])")
    private val BULLET_PREFIX_REGEX = Regex("^[\\-*+•>\\s]+")
    private val NUMBERED_PREFIX_REGEX = Regex("^\\d+[.)]\\s+")
    private val WHITESPACE_REGEX = Regex("\\s+")

    private val IGNORED_SECTION_HEADERS = setOf(
        "what's changed",
        "whats changed",
        "changelog",
        "changes",
        "release notes",
        "new features",
        "bug fixes",
        "improvements",
        "highlights",
        "summary",
        "updates"
    )

    val LOCAL_FALLBACK_RELEASE_LOG: List<ReleaseLogEntry> = listOf(
        ReleaseLogEntry(
            versionName = "4.50.3",
            publishedDate = "Current Release",
            changes = listOf(
                "Added a smooth zoom-in animation when opening the app",
                "Added crisp framed input boxes for hero price and amount fields in Quick Add, Wallets, and Loan payments",
                "Restored the Add note placeholder in Quick Add and fixed text field placeholder alignment across the app",
                "Improved app speed and scroll smoothness by caching motion settings, skipping offscreen blur recording when unscrolled, and throttling redundant startup and resume tasks"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.49.7",
            publishedDate = "Previous Release",
            changes = listOf(
                "Added full editing for saved split bills so title, amount, split mode, people count, and custom shares can be updated anytime",
                "Removed the default participant name chips at the bottom of the Add Split Bill sheet",
                "Restored rounded pill styling on all buttons while keeping icon badges as rounded squares",
                "Added optimistic spring tap animations to clickable icons across navigation, buttons, cards, and list rows"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.49.1",
            publishedDate = "Previous Release",
            changes = listOf(
                "Removed hint text and placeholder clutter across inputs, cards, settings, tools, and empty states for cleaner typography",
                "Changed icon badge and icon button outlines across the app from circles to rounded squares",
                "Added clean labels above bill, split, IOU, and category text fields in place of inline hints"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.48.4",
            publishedDate = "Previous Release",
            changes = listOf(
                "Replaced all app icons with Material Symbols and Material Icons across every screen",
                "Removed colored icon badges and colored icons app-wide in favor of a clean monochrome icon style",
                "Removed the Cash Flow card from the Home screen for a cleaner layout",
                "Upgraded the Home card wallet stack so the next card peeks out immediately with its bank name and balance visible",
                "Fixed the price and amount input clipping bug in Quick Add, Wallet balance, and Loan payment sheets when typing multi-digit values"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.47.2",
            publishedDate = "Previous Release",
            changes = listOf(
                "Redesigned the Tools screen with clean hairline cards, editorial section headers, circular tinted icon badges, live subtitles, and inset dividers",
                "Redesigned the Home screen with editorial section headers, hairline cards, a circular notification button with unread indicator, and bullet privacy masks",
                "Upgraded the Home Cash Flow card with a Gain vs Loss ratio bar, tonal breakdown pill, and hero decimal typography",
                "Upgraded the Home Work Shifts calendar card with a cutoff earnings footer, refreshed Loans and IOU summary tiles, and circular reminder badges",
                "Polished the Home card wallet with a modern empty card prompt, animated pager indicator dots, and subtle card edge highlights"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.46.1",
            publishedDate = "Previous Release",
            changes = listOf(
                "Removed the duplicate month and year selector pill from the Work Shift top bar",
                "Redesigned the Settings screen with clean hairline cards and editorial section headers",
                "Upgraded Settings rows with circular tinted icon badges, visible live value subtitles, and subtle inset dividers",
                "Refined the Appearance selector, inline App Updates status pills, and version footer"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.45.3",
            publishedDate = "Previous Release",
            changes = listOf(
                "Redesigned the Work Shift screen with clean hairline cards, editorial section headers, and a capsule month picker in the top bar",
                "Upgraded the Monthly Pay hero card with a calm monochrome Gross and Net switcher, tappable hourly rate pill, and tonal hours breakdown strip",
                "Redesigned the Cutoffs section into dual hairline cards with tinted Deposit and Undo action pills",
                "Upgraded the Schedule calendar with a Today jump pill, logged dot indicator on today, and compact cutoff legend",
                "Redesigned the collapsible monthly shift list with circular cutoff-tinted date badges, micro status badges, modern empty state, and bullet privacy masks"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.44.2",
            publishedDate = "Previous Release",
            changes = listOf(
                "Revised the repository README to cover all current Shifty features, privacy guarantees, and tech stack",
                "Removed the Feedback feature and replaced it with a new App Info screen under Settings",
                "Added app version, build number, one-tap copy, full feature overview, and repository link inside App Info",
                "Updated Terms and Privacy notes to match the removal of email feedback"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.43.5",
            publishedDate = "Previous Release",
            changes = listOf(
                "Redesigned the Add Loan and Edit Loan screens with clean hairline section cards, hero monthly installment input, quick term preset pills, circular schedule badges, and a live total payable preview",
                "Redesigned the 13th Month and Deductions screen with an accrual progress hero card, capsule year picker, monthly circular badges, bullet privacy masks, and a live deduction preview in the editor sheet",
                "Redesigned the Changelog screen with a frosted top bar, current release banner, version pills, and crisp bullet formatting",
                "Added the MIT License screen under Settings and redesigned Disclaimer, Privacy, Terms and Conditions, and MIT License with frosted headers, topic hero cards, numbered clauses, updated 2027 legal text, and one-tap license copy"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.41.3",
            publishedDate = "Previous Release",
            changes = listOf(
                "Redesigned the Loans and Loan Detail screens with a total remaining hero card, payoff progress bar, circular icon badges, cleaner due reminders, and upgraded payment rows",
                "Redesigned the IOU Tracker screen with a net balance hero card showing owed to me vs I owe totals, circular initial avatars, cleaner status pills, and compact pay buttons",
                "Redesigned the Split Bill screen with a pending share progress hero card, unified month filter pill, collapsible monthly sections, circular participant avatars, and refined share and delete actions",
                "Replaced heavy folder cards with clean hairline-framed cards, modern empty states, and bullet privacy masks across all three screens"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.39.0",
            publishedDate = "Previous Release",
            changes = listOf(
                "Redesigned the Wallets screen with a total balance hero card, wallets vs cards breakdown, clean transfer pill, circular tinted account badges, and upgraded transfer rows",
                "Redesigned the Expenses screen with a spend summary hero card, category breakdown bar, pill search bar, calm monochrome category filters, unified month filter pill, and two-line expense rows",
                "Redesigned the Recurring Bills screen with a monthly bills progress hero card, remaining due vs paid summary, circular category badges, compact pay and paid pills, and clean editorial sections",
                "Replaced heavy folder tabs with clean collapsible section headers, subtle hairline cards, and bullet privacy masks across all three screens"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.37.2",
            publishedDate = "Previous Release",
            changes = listOf(
                "Redesigned all bottom sheets across the app with a subtle top edge highlight, refined drag handles, and unified headers",
                "Upgraded sheet inputs, selector boxes, and grouped cards with crisp hairline borders and focus-reactive accents",
                "Replaced bright segmented toggles with calm monochrome capsule switchers so primary blue stays focused on main actions",
                "Redesigned option pickers, month and year pickers, category pickers, and loan due-day grids with softer selection states and circular badges",
                "Modernized wallet, cash on hand, transfer, loan payment, shift detail, feedback, notifications, recurring bill, and IOU bottom sheets"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.35.1",
            publishedDate = "Previous Release",
            changes = listOf(
                "Redesigned the Activity screen with a clean net flow summary card showing earned and spent totals",
                "Replaced the filter chips and search box with a sleek pill search bar and monochrome segmented filter tabs",
                "Replaced heavy folder tabs with clean collapsible monthly sections showing monthly totals",
                "Upgraded activity rows with circular tinted icons, two-line details, and cleaner spacing",
                "Redesigned the Activity detail bottom sheet with a centered hero amount, cleaner details card, and fixed a duplicate close button"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.34.4",
            publishedDate = "Previous Release",
            changes = listOf(
                "Added a clean circular close button to all bottom sheets across the app",
                "Kept destructive actions and close buttons cleanly separated in sheet headers"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.34.1",
            publishedDate = "Previous Release",
            changes = listOf(
                "Added the Quick add title label back to the Quick Add bottom sheet",
                "Redesigned the Date picker with a live selected date subtitle, clean framed calendar, circular month arrows, and Today and Yesterday pills",
                "Redesigned the Time picker and Shift time range picker with a modern snapping wheel picker, open-canvas digital time readout, and clean keyboard mode"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.33.5",
            publishedDate = "Previous Release",
            changes = listOf(
                "Redesigned Quick Add with an open-canvas hero amount, floating note pill, and a calm monochrome tab switcher",
                "Replaced scrolling expense pills with balanced Category and Pay from tiles plus quick Date, Time, and Details pills",
                "Refined Quick Add Shift and Loan with borderless open-canvas summaries and cleaner hairline cards",
                "Redesigned the Category picker with circular icon badges and clean selection states",
                "Polished the Wallet picker, Day type picker, Shift templates, and Date and Time pickers with softer tonal styling"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.32.2",
            publishedDate = "Previous Release",
            changes = listOf(
                "Redesigned Quick Add with a centered amount display and inline pills for category, wallet, date, and details",
                "Replaced the expense category dropdown with a new category picker sheet and quick suggestions",
                "Upgraded Quick Add Shift with cleaner shift cards, duration badges, and an improved estimated pay preview",
                "Upgraded Quick Add Loan with progress bars, due status cues, and quick Monthly and Full payment presets",
                "Polished the wallet picker, standalone add expense and log shift sheets, day type picker, and date and time pickers"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.30.6",
            publishedDate = "Previous Release",
            changes = listOf(
                "Display Already logged with the full pay breakdown when the selected date in Quick Add Shift is already logged",
                "Fixed Estimated pay visibility after selecting a date in Quick Add Shift so the estimated pay price always shows before logging"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.30.3",
            publishedDate = "Previous Release",
            changes = listOf(
                "Updated Quick Add Shift to show all logged shift times first",
                "Added date selection right after picking a shift time in Quick Add with today selected by default",
                "Show only Already logged when the selected date already has a shift, or show only the estimated pay price without the full breakdown"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.29.8",
            publishedDate = "Previous Release",
            changes = listOf(
                "Automatically save every logged shift time as a selectable choice for future shifts",
                "Show saved shift time choices across Log Shift, Edit Shift, Repeat Shifts, and Quick Add Shift",
                "Added previous and next month navigation buttons to the Home mini calendar card and Work Shift calendar card"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.29.3",
            publishedDate = "Previous Release",
            changes = listOf(
                "Automatically save the logged shift time as the saved time for the next shift log",
                "Increased the month and year text size on the Home mini calendar card",
                "Added Split Bill settings to set permanent person names for new split bills",
                "Added the specific day below each Split Bill title",
                "Updated the Split Bill Pending card to show and list only your unpaid shares"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.28.6",
            publishedDate = "Previous Release",
            changes = listOf(
                "Made Quick Add content fill the sheet space cleanly and adjusted the height so selected loan payment details fit in full",
                "Moved the current month and year to the left side of the Home Log Shifts card",
                "Updated monthly history sections across Activity, Expenses, Split Bill, and Work Shift to use folder-style cards with month and year in the top left",
                "Removed the collapsible meal break header in Repeat Shifts and changed the third meal break option to custom minutes",
                "Removed preset time chips when logging shifts and removed the hourly rate control from the Monthly Pay card on Work Shift",
                "Added a smooth circular reveal animation expanding from the tapped theme button when switching Dark, Light, or System theme"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.27.8",
            publishedDate = "Previous Release",
            changes = listOf(
                "Removed bluish scroll shadows and edge glow by using pure neutral surfaces, neutral shadows, and transparent overscroll edge effects",
                "Separated folder-tab headers from the card body with a lighter tab shade",
                "Changed all folder-tab section labels to uppercase",
                "Removed the divider on the Home mini calendar card"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.27.3",
            publishedDate = "Previous Release",
            changes = listOf(
                "Moved Quick Add Loan Pay from, Time, and Date into a Details button and bottom sheet matching Expense",
                "Tightened the fixed Quick Add bottom sheet height so all three tabs fit snugly",
                "Added seamless curved folder-tab section labels to cards across Home, Tools, Settings, and Tools sub-screens"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.26.4",
            publishedDate = "Previous Release",
            changes = listOf(
                "Made the glass bars accurately match the live background behind them with pure black over black backgrounds and clearer translucency",
                "Placed the Quick Add Expense category selector beside the Details button on the right",
                "Made Quick Add tab switching smoother with pre-loaded sliding pages and a linked tab indicator",
                "Made all three Quick Add tabs use the same height with each primary action button shown right away"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.25.9",
            publishedDate = "Previous Release",
            changes = listOf(
                "Stopped the keyboard from automatically opening when tapping Quick Add",
                "Made the Home Loans and IOU cards two columns, removed IOU card hint text, added arrows, and showed loan name, monthly pay, and months left",
                "Removed the background color behind the Home notifications icon",
                "Made the Shifty logo and name on Home tap to fetch and check for app updates",
                "Made the Quick Add Expense category dropdown fit the category name, right-aligned, with spacing between the button and menu"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.25.2",
            publishedDate = "Previous Release",
            changes = listOf(
                "Moved Expense category to a top dropdown menu in Quick Add",
                "Added a Custom time button in Quick Add Shift that prompts for time and date",
                "Displayed Quick Add loans in two columns",
                "Restored dividers across the app"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.24.7",
            publishedDate = "Previous Release",
            changes = listOf(
                "Simplified Quick Add Expense to Amount, Note, and Category with a Details button opening another bottom sheet for Pay from, Date, Time, and Receipt",
                "Added Opening, Mid, Closing, and Graveyard options in Shift Templates with automatic name selection from time and numbering from 2 for duplicate shift names",
                "Updated Quick Add Shift to show multiple templates in two columns and open the shift name, time, and expandable estimated pay on tap",
                "Updated Quick Add Loan to show loan name, price, due date, and months left, then open editable monthly pay with Pay from, Time, and Date"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.24.0",
            publishedDate = "Previous Release",
            changes = listOf(
                "Added 59 bundled clean bank and wallet logos with official card colors and color variants",
                "Added a quick bank strip and searchable bank picker in Add card",
                "Removed all dividers across the app"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.23.2",
            publishedDate = "Previous Release",
            changes = listOf(
                "Changed the Home shift card header value to Log Shifts",
                "Displayed Active loans and IOU cards in a two-column row on the Home screen",
                "Removed hint text from the IOU card",
                "Replaced hairline outlines with soft card elevations across the app"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.22.6",
            publishedDate = "Previous Release",
            changes = listOf(
                "Simplified Quick Add Shift to show only your saved Shift Templates for 1-tap logging with Undo",
                "Updated Repeat Shifts to schedule upcoming shifts and prompt to confirm, edit, or skip when each shift ends",
                "Cleaned up update download and CSV export bottom sheets and removed hint text"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.22.0",
            publishedDate = "",
            changes = listOf(
                "Added named Shift Templates with custom name and hours in Log Shift, Repeat Shifts, and Settings",
                "Added Payday Auto-Split to divide payday deposits across wallets and bank cards using fixed amounts, percentages of total pay, and an auto-remainder wallet",
                "Added Single wallet and Auto-split mode switching in Deposit Payday with live split preview and shortfall protection",
                "Added 1-tap Undo for full split payday deposits and backup/restore support for templates and split rules"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.20.2",
            publishedDate = "",
            changes = listOf(
                "Removed hint text from Notifications, IOU Tracker, and Active Loans",
                "Removed duplicate section headers, banners, and status labels on IOU Tracker and Active Loans",
                "Simplified loan cards and details to show only essential information"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.19.8",
            publishedDate = "",
            changes = listOf(
                "Removed hint text from the Add to wallets bottom sheet",
                "Removed section labels across screens and bottom sheets",
                "Made confirmation prompts shorter and simpler across the app"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.19.2",
            publishedDate = "",
            changes = listOf(
                "Used the Quick Add expense sheet for editing expenses across Expenses and Activity",
                "Moved the detected PH holiday indicator directly below the shift sheet header label",
                "Made option button rows fill the full bottom sheet width across the app",
                "Removed quick preset and quick suggestion pills across the app",
                "Removed hint text from 13th month and Fixed/Auto deductions sheets",
                "Grouped Split Bill history into collapsible monthly sections",
                "Unified Add note toggles directly into clean inline note input fields"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.18.3",
            publishedDate = "",
            changes = listOf(
                "Removed hint text across Repeat shifts, Deposit payday, Edit card, Active loans, Recurring bills, Work shift, Expense categories, Default meal break, and Send feedback",
                "Removed the pay comparison card below the calendar on the Work shift screen",
                "Applied the frosted glass effect to the Edit card top bar and bottom bar",
                "Added the Quick add title label to the Quick add bottom sheet",
                "Updated the Expenses screen to match the Activity screen with collapsible monthly sections, category icon badges, and dates beside amounts"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.17.6",
            publishedDate = "",
            changes = listOf(
                "Unified the month and year selector across the app to match Quick Add's month and year picker",
                "Removed the background fill behind the year and month text on month and year selectors",
                "Centered bottom sheet titles across all screens",
                "Removed the X close button from all bottom sheets",
                "Added smooth fade-in animation when switching months and years"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.16.9",
            publishedDate = "",
            changes = listOf(
                "Replaced Light mode card and nav bar shadows with a crisp thin outline (Light mode only)",
                "Added Cash flow label in the top right corner of the Home Cash Flow card",
                "Removed the version line from the Settings footer and moved the app version beside App updates",
                "Removed hint text from the Shift reminder time and Cutoff schedule sheets",
                "Grouped Activity into collapsible monthly sections showing the month (plus year only when multiple years exist) and log count number on the right",
                "Displayed each transaction date beside its amount in Activity rows"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.16.0",
            publishedDate = "",
            changes = listOf(
                "Updated Light mode card shadows to a 50% hardness bottom-left directional shadow",
                "Switched Activity expense icons to category icons with blue Shift, red Expense, and green Loan icon badges, and removed hint text",
                "Removed the Total balance card and account hint text from Wallets",
                "Increased circular FAB sizes and styled the Repeat FAB to match the + button",
                "Removed hint text from the Default hourly rate bottom sheet",
                "Moved the Work Shift month and year selector to the top right",
                "Removed shift logged, day, and hours text from the Home Pay mini calendar and placed the current month and year at the top right of the Pay card"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.14.2",
            publishedDate = "",
            changes = listOf(
                "Removed the summary card above the search bar on the Expenses screen",
                "Replaced Tools floating bottom bars with circular icon-only FAB buttons (with Repeat stacked above Log Shift on Work Shift) that show labels when held",
                "Moved Take photo and From gallery inside the Details card in Add Expense",
                "Applied the frosted glass top bar across Home, Activity, and Settings screens",
                "Removed outlines from cards and search bars on Tools and Activity screens",
                "Added rounded separation backgrounds behind icons across Tools, Settings, Activity, and Quick Add",
                "Removed hint text below labels on Tools and Settings rows for a cleaner layout"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.13.1",
            publishedDate = "",
            changes = listOf(
                "Increased Light mode card and section shadows to a medium shadow",
                "Added a Light mode shadow along the bottom navigation bar",
                "Removed outlines from all Settings screen cards",
                "Updated the Settings footer to Shifty by Jeysi and added a 2026 all rights reserved notice",
                "Removed the duplicate No shifts logged label and increased the height of the mini calendar on the Home Pay card"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.12.5",
            publishedDate = "",
            changes = listOf(
                "Removed the top outline from the bottom navigation bar",
                "Removed outlines from cards and the calendar today ring on the Home screen"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.12.3",
            publishedDate = "",
            changes = listOf(
                "Changed the Home Pay card calendar day indicator to a circle",
                "Removed section labels across Quick Add",
                "Expanded Quick Shift buttons to fill the full width of the bottom sheet",
                "Removed outlines from all cards in Quick Add"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.12.2",
            publishedDate = "",
            changes = listOf(
                "Improved scrolling smoothness by moving frosted glass top-bar animations into the GPU draw phase and caching blur effects",
                "Eliminated redundant scroll-frame recompositions on Home and Tools cards and removed unused timeline recomputation in Home state updates",
                "Made tab switching, screen transitions, and bottom sheets faster and snappier across the app",
                "Sped up in-app update checking and APK downloads with single-pass redirect probing, 6 parallel streams, larger buffers, and a smart silent-check cooldown"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.12.1",
            publishedDate = "",
            changes = listOf(
                "Combined Repeat and Log Shift into one shadowed frosted floating bottom bar on the Work Shift screen",
                "Added soft light-mode shadows around cards and sections across the app",
                "Added a compact current-month shift calendar inside the Home screen Pay card",
                "Hid the Home screen Loans card automatically when there are no active loans",
                "Moved the Hide balances eye toggle from the Home top bar into Settings",
                "Removed redundant on-screen add buttons, Activity empty-state action buttons, active bottom-nav tab background highlight, and outer card/section labels for a cleaner layout"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.11.3",
            publishedDate = "",
            changes = listOf(
                "Moved all Tools + add buttons into borderless frosted-glass floating bottom bars positioned higher for easier one-hand reach",
                "Updated Expenses so logging a new expense uses the Quick Add expense sheet with the Save expense button pinned above the keyboard",
                "Applied the Work Shift frosted glass effect across all Tools top bars and the main bottom navigation bar"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.10.8",
            publishedDate = "",
            changes = listOf(
                "Pinned the Save expense button directly above the keyboard in Quick Add and Add Expense",
                "Added a dedicated floating navigation bar with + Add Bill in Recurring Bills for easier access"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.10.6",
            publishedDate = "",
            changes = listOf(
                "Added an Add amount option to all wallets and bank cards, matching Cash on hand",
                "Removed the quick-add amount pills from Cash on hand"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.10.3",
            publishedDate = "",
            changes = listOf(
                "Added an automatic earnings-based Philippine deductions option (SSS, PhilHealth, Pag-IBIG, and tax) alongside fixed deductions, with per-cutoff split or 2nd cutoff only and a tax-exempt toggle",
                "Changed the Home screen Pay and Loans cards from two columns into a single stacked column",
                "Removed outlines from buttons, action pills, chips, and segmented toggles across the app",
                "Updated amount and rate inputs and displays to accept up to three digits after the decimal point"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.9.1",
            publishedDate = "",
            changes = listOf(
                "Added an Estimated vs. Actual pay comparison sheet before depositing payday to a wallet so you can enter your exact pay received",
                "Added a positive and negative pay variance card below the Work Shift calendar to compare actual and estimated pay",
                "Added a frosted glass effect to the Work Shift top bar",
                "Removed the outline around the center + quick-add button"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.8.5",
            publishedDate = "",
            changes = listOf(
                "Removed the outline around bank and e-wallet logos across Home cards, Wallets, and wallet pickers"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.8.2",
            publishedDate = "",
            changes = listOf(
                "Removed the arrow icons beside Pay and Loans and removed the outline around the app logo on the Home screen",
                "Added updated bank and e-wallet logos fetched live from the internet across Wallets, bank cards, and wallet pickers",
                "Applied dedicated official brand colors automatically for every bank card, while keeping color options customizable for banks with multiple card colors"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.7.33",
            publishedDate = "",
            changes = listOf(
                "Moved shift note and workday cost inside the Details card and unified Estimated pay and its breakdown into a single card",
                "Simplified meal break to three clear options (None, 30 min, 1 hr)",
                "Updated app update checks to always fetch live from the internet without stale cache",
                "Applied clean, snappy fade animations across the app"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.7.32",
            publishedDate = "",
            changes = listOf(
                "Moved the \"Shift already logged\" notice directly onto the bottom action button so it no longer takes extra space on the shift sheet",
                "Made meal break collapsible in both the Shift and Bulk Log sheets, showing your current break length at a glance"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.7.31",
            publishedDate = "",
            changes = listOf(
                "Moved the Home top bar update badge beside the eye icon and set it to show \"New Update\" only when a new app update is available",
                "Tuned all animations across the app to feel faster, snappier, and more polished"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.7.30",
            publishedDate = "",
            changes = listOf(
                "Removed drop shadows and depth effects from all cards across the app in both light and dark themes",
                "Restored a clean, flat card look with crisp thin outlines"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.7.29",
            publishedDate = "",
            changes = listOf(
                "Added live app version and update status pill on the Home top bar",
                "Moved Pay and Loans card labels outside above their cards and made the Home wallet card taller",
                "Swapped Activity and Tools tabs, removed the outline on the active bottom nav pill, and added Work shift inside Tools",
                "Added top-lit obsidian depth and shadows across dark theme and made the Settings notification bell neutral",
                "Added card expand-zoom animations on Home and map/focus zoom animations when opening Tools",
                "Unified month and year selection with consistent year stepping and quick This month / This year buttons across the app",
                "Redesigned the Quick Add sheet with clear labeled rows so every option is easy to understand"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.7.28",
            publishedDate = "",
            changes = listOf(
                "Replaced the Home top bar mark with the exact Shifty app logo",
                "Made corners softly rounded across the entire app — cards, inputs, chips, switches, dialogs, bottom sheets, calendar cells, and home widget"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.7.27",
            publishedDate = "",
            changes = listOf(
                "Matched the app's accent colors and style directly to the Shifty logo with its azure-to-cobalt gradient and frosted blue active pills",
                "Added the Shifty logo mark to the Home header and updated primary buttons, quick-add button, bottom bar active tabs, segmented switches, progress bars, and widget accent"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.7.26",
            publishedDate = "",
            changes = listOf(
                "Increased soft shadow depth on all cards in light theme while keeping the thin card outline clearly visible",
                "Made all cards more rounded (22dp corners) across the app"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.7.25",
            publishedDate = "",
            changes = listOf(
                "Added subtle shadow and edge depth to all cards in light theme so cards stand out softly from the background"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.7.24",
            publishedDate = "",
            changes = listOf(
                "Limited work shifts to one per day so you can't accidentally log a duplicate shift",
                "Locked payday wallet deposits once deposited so the same cutoff can't be sent to another wallet until undone",
                "Added collapsible headers across all history and transaction lists",
                "Expanded Expense Categories into a full-screen manager",
                "Added a full-screen CSV preview with Table and Raw views before exporting Shifts or Expenses",
                "Cleaned up the Default Meal Break sheet and updated currency dots to ×"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.7.23",
            publishedDate = "",
            changes = listOf(
                "Made cutoff schedules, shift reminder times, expense categories, and default meal breaks fully customizable",
                "Replaced all bullet dots with × across balances, cards, and labels",
                "Updated Terms, Privacy Policy, and Disclaimer to match all current features",
                "Upgraded app animations with smoother springs, transitions, and swipe physics"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.7.22",
            publishedDate = "",
            changes = listOf(
                "Cleaned up dark and light color layers so inputs, segmented toggles, cards, outlines, and dividers each have clear contrast and can be customized from one place"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.7.21",
            publishedDate = "",
            changes = listOf(
                "Highlighted the Appearance theme toggle background in dark mode so Dark, Light, and Auto options stand out clearly against the Settings card"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.7.20",
            publishedDate = "",
            changes = listOf(
                "Added smooth sliding pill indicators across IOU, Split Bill, 13th Month, and Settings theme switches",
                "Added smooth list item animations when adding, deleting, or filtering across Activity, Expenses, Recurring Bills, Split Bill, Work Shift, and Notifications",
                "Added animated currency totals and smooth balance hide/show transitions across Home, Wallets, Work Shift, Expenses, and 13th Month",
                "Added directional month slide animations on the Work Shift calendar, animated category bars, smooth chip color transitions, and slide-down notification banners",
                "Removed outer outlines from all bottom sheets for a cleaner look"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.7.19",
            publishedDate = "",
            changes = listOf(
                "Upgraded Add & Edit IOU with a unified amount and person card, 1-tap due-date shortcuts, and a collapsible note",
                "Streamlined Split Bill creation with quick presets, a unified amount and label card, and instant 1-tap paid toggles with Undo",
                "Simplified 13th Month deductions into a clean summary card with a dedicated Edit Deductions sheet",
                "Unified Edit Shift with the faster Quick Add Shift chip sheet",
                "Shortened first-time setup to 2 quick steps and added direct Add buttons inside empty states"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.7.18",
            publishedDate = "",
            changes = listOf(
                "Fixed in-app update checks on slower or mobile connections with longer timeouts, automatic web fallbacks when GitHub limits API requests, and clearer error messages",
                "Fixed the fallback APK download link so updates always point to the current Shifty release file"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.7.17",
            publishedDate = "",
            changes = listOf(
                "Redesigned Add & Edit Recurring Bill with quick bill presets, a unified amount and name card, one-tap due-day and category chips, and a collapsible note",
                "Redesigned the Notifications bottom sheet with a clean grouped list, unboxed icons, subtle unread count, and a lighter empty state"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.7.16",
            publishedDate = "",
            changes = listOf(
                "Auto-detects Philippine regular and special non-working holidays when logging shifts so holiday pay is pre-selected automatically",
                "Upgraded Split Bill with Equal vs. Custom shares, wallet selection when paying your share, and 1-tap breakdown sharing",
                "Upgraded the IOU tracker to clear English (Owed to me / I owe) with partial payments, optional due dates and reminders, and optional wallet sync",
                "Added custom expense categories you can create and remove from Quick Add, Expenses, and Settings (saved in backups)",
                "Added Repeat / Bulk-Log shifts on Work Shift and a backup freshness indicator with a gentle Home reminder when overdue"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.7.15",
            publishedDate = "",
            changes = listOf(
                "Added a Shifty Home Screen Widget showing your live total balance, current cutoff pay, and 1-tap + Shift and + Expense buttons",
                "Added app icon long-press shortcuts to jump straight into Log shift, Add expense, Work shift, or Wallets",
                "Reorganized the app's largest UI files into smaller, cleaner screens and components for faster maintenance"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.7.14",
            publishedDate = "",
            changes = listOf(
                "Added real due-date reminders for upcoming and overdue bills and loans, with tap-to-open directly to the right screen",
                "Added customizable cutoff schedules (1st & 15th, 5th & 20th, 10th & 25th, or Weekly) plus a 1-tap Deposit to wallet button on payday",
                "Added unpaid meal break deductions and split-shift support so you can log multiple shifts on the same day",
                "Added a Basic vs. Total pay switch on the 13th Month tracker for accurate Philippine basic-pay estimates",
                "Added App Lock with fingerprint or PIN and new Settings controls for currency, hourly rate, cutoff schedule, default meal break, and reminder time"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.7.13",
            publishedDate = "",
            changes = listOf(
                "Unified wallet and bank card balances so Home, Tools, Wallets, and wallet pickers always show the exact same live balance",
                "Upgraded Export Backup to a complete ZIP file that includes receipt photos, government deductions, and bank cards with balances across devices",
                "Added an Edit button inside Activity details so you can edit shifts, expenses, and loan payments directly",
                "Added a wallet picker when marking a recurring bill paid so the payment deducts from the right account"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.7.12",
            publishedDate = "",
            changes = listOf(
                "Removed boxed icon frames across Tools, Settings, Activity, Wallets, and notifications for a lighter, cleaner look",
                "Replaced filler hints and duplicate buttons across Home, Work Shift, Active Loans, Wallets, and Quick Add with shorter, clearer labels",
                "Removed double outlines on toggles and chips inside cards",
                "Unified Expenses, Recurring Bills, Split Bill, Utang, and 13th Month with matching outside top-left labels, grouped cards, and thin dividers",
                "Updated the Split Bill linked-expense delete prompt to match the flat confirmation layout"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.7.11",
            publishedDate = "",
            changes = listOf(
                "Moved section labels outside cards at the top-left across Work Shift, Home, Active Loans, Wallets, Activity, Tools, and Settings",
                "Removed dot indicators across the app for a cleaner, simpler look",
                "Redesigned Active Loans with 1-tap Log payment on each card, plus cleaner Log Payment and Payoff Simulator bottom sheets",
                "Redesigned all confirmation and delete prompts with a clean, simple flat layout",
                "Redesigned Tools, Activity, and Settings with cleaner icon tiles, dividers, direct theme switching, and simpler filters"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.7.10",
            publishedDate = "",
            changes = listOf(
                "Added clear labels to every card on the Work Shift screen so each section is easy to spot",
                "Redesigned Active Loans with a cleaner summary card, simpler loan cards, and separate Active and Completed sections",
                "Redesigned Add Loan as a full-screen page with grouped fields, 1-tap term buttons, and a quick 0% monthly payment fill",
                "Redesigned Wallets with a cleaner balance card, compact Transfer and Add actions, and neatly divided accounts and transfers",
                "Simplified Add to Wallets, Add Wallet, and Cash on Hand with direct choices, a single Add/Set balance toggle, and 1-tap quick-add amounts"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.7.9",
            publishedDate = "",
            changes = listOf(
                "Redesigned Add Card as a cleaner, simpler full-screen page with a live card preview, direct color swatches, and grouped fields",
                "Updated Log Shift in Work Shift to use the faster Quick Add shift form with 1-tap schedules, quick dates, and a live pay summary",
                "Simplified the Work Shift screen with flat thin-outlined cards, a cleaner monthly pay and cutoff split, and an easier-to-read calendar and shift history"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.7.8",
            publishedDate = "",
            changes = listOf(
                "Redesigned Quick Add for Expenses, Shifts, and Loans so logging takes fewer taps and feels faster",
                "Made Expense amount entry bigger and clearer with 1-tap category chips, optional notes, and compact wallet, date, time, and receipt controls",
                "Added 1-tap saved schedule chips, Today/Yesterday quick dates, and a live pay summary to Quick Shift so regular shifts can be saved in one tap",
                "Added 1-tap loan switcher chips, pre-filled payment amounts, and Monthly/Full quick-fill buttons to Quick Loan payments"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.7.7",
            publishedDate = "",
            changes = listOf(
                "Added a clean thin outline around cards, group boxes, inputs, buttons, sheets, and dialogs across the entire app",
                "Removed drop shadows and heavy borders everywhere for a cleaner, truly flat look in both Dark and Light modes",
                "Unified rounded corners, calmer card tones, and balanced screen headers across Home, Tools, Activity, Settings, and all tools",
                "Added simple arrow indicators to Tools and Settings rows and refined the bottom bar for a cleaner layout"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.7.6",
            publishedDate = "",
            changes = listOf(
                "Redesigned the Home screen with pure flat cards, removing card borders, outlines, and drop shadows",
                "Moved the hide-balances eye button to the top bar beside notifications for a cleaner Cash flow card",
                "Simplified Cash flow, Pay, and Loans cards with uniform corners, balanced spacing, and quiet arrow indicators",
                "Grouped due bills and pending split reminders into one clean flat card"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.7.5",
            publishedDate = "",
            changes = listOf(
                "Updated the app icon to the new vibrant blue Shifty logo with crisp white and frosted glass S tiles",
                "Added a matching themed icon so the logo adapts cleanly to Material You home screens",
                "Updated all square, round, and adaptive app icons across every screen size"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.7.4",
            publishedDate = "",
            changes = listOf(
                "Redesigned outlines across cards, group boxes, bottom sheets, dialogs, and input boxes with an ultra-subtle hairline rim",
                "Calibrated Google Sans text sizing, spacing, and alignment across every screen for cleaner readability",
                "Unified section headers across all screens to a larger crisp white style",
                "Increased tiny labels, badges, and subtitles to a clear minimum size so everything is easy to read"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.7.3",
            publishedDate = "",
            changes = listOf(
                "Made all icons across the app crisp white while keeping the bottom navigation bar icons as they are",
                "Added smooth micro-animations when screens, bottom sheets, dialogs, and icons open or respond",
                "Added a thin top-lit depth outline to cards and group boxes while keeping inputs and pickers clean and flat"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.7.2",
            publishedDate = "",
            changes = listOf(
                "Switched all app fonts to Google Sans and removed DM Sans",
                "Changed icons to crisp white across Tools, Settings, and Quick Add",
                "Made Tools section titles larger and white",
                "Made Home card labels larger and moved View closer to the top-right corner",
                "Placed Description beside Amount in Quick Add Expenses and Shift note beside Workday cost",
                "Increased input label sizes in Quick Add and grouped Select wallet options into one clean box"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.7.1",
            publishedDate = "",
            changes = listOf(
                "Made Gross and Net a smooth animated sliding toggle on Work Shift",
                "Put Regular, Night diff, Overtime, and Cutoff salary totals in their own clean cards and spelled out /hour",
                "Simplified the Work Shift calendar by removing arrows, using the Year-to-Month picker, and starting Shift history closed",
                "Made Log Shift identical in Work Shift and Quick Add with Date beside Day type and Scheduled time beside Manual time",
                "Upgraded manual time entry to slide smoothly from Start time (Next) to End time (Done)",
                "Unified Day type options into one clean card without multiplier badges and simplified the date picker"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.7.0",
            publishedDate = "",
            changes = listOf(
                "Fixed the active nav bar highlight box and added small labels under each icon",
                "Grouped Wallets accounts into one clean card without dividers or icon boxes",
                "Put the monthly Expenses summary at the top with labeled category buttons and day-grouped history cards",
                "Updated date and month-year pickers to a single calendar icon with smooth Year-to-Month fade",
                "Redesigned Add Split Bill with a bigger amount input and matching People and Per Person cards",
                "Upgraded Split Bill cards with tap-to-edit names, green/red paid states, check/X icons with firework burst, and auto-logging your share to Expenses"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.6.9",
            publishedDate = "",
            changes = listOf(
                "Made #0057E7 the single primary blue color across the whole app",
                "Unified all text and headings to DM Sans with matching title sizes",
                "Matched top headers, back buttons, and New buttons across every screen",
                "Standardized bottom sheets, popup dialogs, cards, and section spacing",
                "Cleaned up unused fonts, icons, old files, and leftover code for a lighter app"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.6.8",
            publishedDate = "",
            changes = listOf(
                "Made every bottom sheet use the same #0e1111 background and #222222 flat boxes",
                "Unified headers, close buttons, drag handles, spacing, and bottom padding across all sheets",
                "Matched input box sizes, text sizes, ₱0 placeholders, and (optional) labels",
                "Unified picker tiles, toggles, and Paid/Unpaid badges with one blue highlight",
                "Matched primary, muted disabled, and red delete button styles across all sheets",
                "Shortened Est. savings / reduced to Est. saved and kept tap targets at least 48dp"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.6.7",
            publishedDate = "",
            changes = listOf(
                "Updated box color to #222222 and changed the plus button to #0057E7",
                "Removed hint text from Tools rows and icon boxes from Select category",
                "Made icons across the app a uniform gray",
                "Simplified the card color picker and Edit card screen",
                "Changed the View label color on Home cards to gray"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.6.6",
            publishedDate = "Dec 21, 2026",
            changes = listOf(
                "Updated box contrast to #333333 and switched all fonts to DM Sans",
                "Removed hint text from Settings rows",
                "Added View labels to Pay and Loans cards on Home",
                "Made the plus button larger in #000080",
                "Grouped Activity by day, removed shift day type and duration, and added a top-right month calendar button",
                "Simplified the color picker to standard solid colors only",
                "Removed Quick Add amount pills, matched Category and Wallet box sizes, cleaned up Select wallet, and added wallet switch animation"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.6.5",
            publishedDate = "Dec 21, 2026",
            changes = listOf(
                "Made today's date and shift days stand out clearly on the calendar",
                "Simplified the bottom bar to icons only, made the active box smaller, and shifted icons up slightly",
                "Removed the date next to the category preview in the Activity list"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.6.4",
            publishedDate = "Dec 21, 2026",
            changes = listOf(
                "Fixed spacing, top drag handle, and labels on the Log shift sheet",
                "Removed the \"h\" after the hours numbers on the Work shift month summary card",
                "Removed the rounded boxes behind icons in Settings and Expenses for a cleaner look"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.6.3",
            publishedDate = "Dec 21, 2026",
            changes = listOf(
                "Made cards stand out more across the app in both Dark and Light modes",
                "Made the bottom navigation bar taller with a slightly larger + button",
                "Moved saved shift presets and + Save preset directly onto the Quick Add Shift tab",
                "Matched the height of Expense, Shift, and Loan tabs in Quick Add so it stays steady",
                "Grouped Tools into three clean card boxes (Money, Debt & splits, Pay) with no dividers"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.6.2",
            publishedDate = "Dec 21, 2026",
            changes = listOf(
                "Updated the app icon to the new crisp white and blue logo on pitch black",
                "Changed the center + button in the bottom bar to a dark blue gradient",
                "Removed the shift timer from the Home screen",
                "Renamed the Profile tab back to Settings with the gear icon",
                "Made Appearance options in Settings stay collapsed until tapped",
                "Removed the + Add button next to Wallet and the small logo on Home"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.6.1",
            publishedDate = "Dec 21, 2026",
            changes = listOf(
                "Redesigned the bottom bar with Home, Tools, a center + button, Activity, and Profile",
                "Moved Recent Activity from Home into its own Activity tab",
                "Made the Wallet cards on Home smaller so they take up less space",
                "Added swipe up and down on the card stack to switch cards (or tap a peeking card)"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.6.0",
            publishedDate = "Dec 21, 2026",
            changes = listOf(
                "Made Light mode cards crisp white with soft shadows and refined Dark mode sheets",
                "Fixed unreadable selected months and low-contrast buttons in pickers and menus",
                "Removed leftover borders and divider lines on Work shift, Recent activity, and onboarding",
                "Synced the balance privacy eye toggle on Work shift, Recent activity, and Home alerts",
                "Unified fonts, Sentence case labels, 2-decimal amounts, and larger tap targets across the app",
                "Cleaned up unused legacy screens and added smooth top scroll fades everywhere"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.5.9",
            publishedDate = "Previous Release",
            changes = listOf(
                "Switched app icons from Iconsax Bulk to Phosphor Regular and Fill",
                "Used solid filled icons on active tabs and clean outlines elsewhere",
                "Cleaned up unused old icon files"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.5.8",
            publishedDate = "Previous Release",
            changes = listOf(
                "Brought Settings back to the bottom bar and separated the plus button",
                "Added a soft black fade behind the bottom bar and removed the top gear icon",
                "Switched app fonts to Space Grotesk and DM Sans",
                "Updated app icons to the rounded Iconsax Bulk style",
                "Cleaned up unused old icon and font files"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.5.7",
            publishedDate = "Previous Release",
            changes = listOf(
                "Turned Utang into a full screen matching other tools",
                "Made Split bill, Recurring bills, and Wallets flat and uniform",
                "Fixed Wallets so cards added on Home show up right away",
                "Reused shared pickers for category, month, year, and due day",
                "Removed borders and divider lines across all tool screens"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.5.6",
            publishedDate = "Previous Release",
            changes = listOf(
                "Added a full custom color picker for bank cards",
                "Added a live card preview while adding or editing",
                "Supported solid colors, gradients, and card finishes",
                "Cleaned up card inputs with auto formatting and CVV toggle",
                "Moved delete away from Save with a confirmation prompt"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.5.5",
            publishedDate = "Previous Release",
            changes = listOf(
                "Redesigned 13th month, Expenses, and Notifications with flat cards",
                "Fixed 3-decimal amounts and tucked empty months in a toggle",
                "Reused Quick Add form, category grid, and wallet picker in Expenses",
                "Added search, Undo deletes, and clickable category filters",
                "Cleaned up Notifications with tap actions and swipe dismiss"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.5.4",
            publishedDate = "Previous Release",
            changes = listOf(
                "Fixed the top black fade so it no longer cuts or dims top cards",
                "Only shows the top fade after you start scrolling down",
                "Applied the fix across Tools, Settings, Loans, Changelog, and Legal"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.5.3",
            publishedDate = "Previous Release",
            changes = listOf(
                "Cleaned up Loans screens with flat cards and no outlines",
                "Fixed wrapped interest rate and added clearer due labels",
                "Put Pay loan and Simulator side by side with wallet history",
                "Turned Due day picker into a sheet and fixed the slider",
                "Connected Log payment to the shared wallet picker"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.5.2",
            publishedDate = "Previous Release",
            changes = listOf(
                "Cleaned up Export CSV, Changelog, Feedback, and Legal screens",
                "Removed borders and divider lines for a cleaner look",
                "Made CSV options tap to export right away",
                "Matched Feedback picker to the Settings theme bar",
                "Updated privacy and terms notes for wallets and card details"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.5.1",
            publishedDate = "Previous Release",
            changes = listOf(
                "Cleaned up Settings with flat cards and no outlines",
                "Added a back arrow and smooth fades around Settings",
                "Matched labels and softer icons to Home and Tools",
                "Improved theme picker, backup prompts, and update row",
                "Added a simple Shifty version footer at the bottom"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.5.0",
            publishedDate = "Previous Release",
            changes = listOf(
                "Made all Quick Add pickers match as clean rounded bottom sheets",
                "Changed Category picker into a compact 2-column grid with a new Bills icon",
                "Merged Expense and Loan wallets with bank cards, balances, and Add wallet",
                "Added Today, Yesterday, and Tomorrow chips to the date picker",
                "Refreshed the time picker with a Now chip, softer blocks, and AM/PM pill",
                "Unified Day type pay badges and showed hourly rate and shift pay previews"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.4.9",
            publishedDate = "Previous Release",
            changes = listOf(
                "Cleaned up Quick Add with flat boxes and matched labels",
                "Kept the tab bar steady when switching Expense, Shift, and Loan",
                "Added a wallet picker and new icon for loan payments",
                "Combined Shift time options with a live hours and pay preview",
                "Made Expense entry faster with quick amount chips and Undo"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.4.8",
            publishedDate = "Previous Release",
            changes = listOf(
                "Cleaned up Tools tiles with flat cards and compact empty rows",
                "Fixed wallet wording, icons, and labels to match Home",
                "Synced Tools balances with your wallet total and eye toggle",
                "Added smooth fades under the header and behind the bottom bar",
                "Showed next due dates and opened add flows on empty tools"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.4.7",
            publishedDate = "Previous Release",
            changes = listOf(
                "Joined Home, Tools, and plus into one floating bar",
                "Added a soft black fade behind the bottom bar",
                "Moved Settings to a gear icon beside the top bell",
                "Matched labels, decimals, and text sizes on Home",
                "Added space so Recent activity never gets cut off"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.4.6",
            publishedDate = "Previous Release",
            changes = listOf(
                "Moved card wallet to the top above cash flow",
                "Removed borders and dividers for a cleaner Home screen",
                "Put pay and loans side by side in two columns",
                "Trimmed extra text and unboxed recent activity"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.4.5",
            publishedDate = "Previous Release",
            changes = listOf(
                "Tap Home cards to open shifts, loans, or activity",
                "Hide or show balances with an eye button",
                "Quick strip for live shifts and bills due soon",
                "Stacked card wallet for bank balances and locked card details",
                "Cleaner Home text after your first entry"
            )
        ),
        ReleaseLogEntry(
            versionName = "4.4.4",
            publishedDate = "Previous Release",
            changes = listOf(
                "Made the Tools and Settings icons and labels in the bottom bar clearer and easier to read outdoors, with balanced spacing and full 48dp tap areas.",
                "Replaced blank Home messages with short starter previews, including a muted ₱0 balance and a two-step setup prompt in Cash Flow.",
                "Kept empty Loans and Recent Activity rows compact while displaying the Shifty app name throughout."
            )
        ),
        ReleaseLogEntry(
            versionName = "4.4.3",
            publishedDate = "Previous Release",
            changes = listOf(
                "Made the Cash Flow card stand out more as the main top card with extra padding and stronger contrast.",
                "Shrunk empty Loans and Recent Activity cards into slim single-line rows until you add entries.",
                "Removed the duplicate Log shift button inside Estimated Pay so the bottom-right + button is the single main action for logging shifts and expenses.",
                "Hid the View link on empty Estimated Pay, Loans, and Recent Activity cards.",
                "Changed cutoff date ranges like Dec 16–31 to plain wording (Dec 16 to 31) and aligned date and View labels cleanly across Home cards."
            )
        ),
        ReleaseLogEntry(
            versionName = "4.4.2",
            publishedDate = "Previous Release",
            changes = listOf(
                "Renamed the app to Shifty on the home header, welcome screens, settings, legal text, backup sharing, and feedback emails.",
                "Switched the app font to TikTok Sans across all screens and text styles while keeping numbers neatly aligned.",
                "Kept existing saved data, backups, and in-app updates working smoothly."
            )
        ),
        ReleaseLogEntry(
            versionName = "4.4.1",
            publishedDate = "Previous Release",
            changes = listOf(
                "Added a soft, eye-friendly Light Mode designed to reduce glare and keep text easy to read.",
                "Added an Appearance option in Settings so you can switch between Dark, Light, or Auto (matches your phone).",
                "Updated every screen, popup, and button across the app—including status bar icons—for clear readability in both themes.",
                "Your chosen theme is now saved and included when you back up or restore your data."
            )
        ),
        ReleaseLogEntry(
            versionName = "4.4.0",
            publishedDate = "Previous Release",
            changes = listOf(
                "Renamed the default Cash wallet to Cash In Hand and removed automatic deductions from expenses and loan payments.",
                "Added an Add Cash In Hand input and button directly inside the Cash In Hand bottom sheet alongside direct balance editing.",
                "Replaced oversized top Close buttons on bottom sheets with a clean X icon button across Wallets, Recurring Bills, Payoff Simulator, and Recent Activity."
            )
        ),
        ReleaseLogEntry(
            versionName = "4.3.9",
            publishedDate = "Previous Release",
            changes = listOf(
                "Added a 1st and 2nd Cutoff Salary Income card below the Work Shift month summary card, respecting the Gross / Net Pay toggle.",
                "Color-coded the Work Shift calendar shift indicators and cutoff income card (blue for 1st cutoff, green for 2nd cutoff) to clearly differentiate both cutoffs.",
                "Made the Shift History section collapsible so you can expand or hide monthly shift entries with a single tap."
            )
        ),
        ReleaseLogEntry(
            versionName = "4.3.8",
            publishedDate = "Previous Release",
            changes = listOf(
                "Renamed the app from Shiftly to ShiftPay across the app, onboarding, settings, and exports.",
                "Kept the existing package ID and backup compatibility so current users can upgrade smoothly."
            )
        ),
        ReleaseLogEntry(
            versionName = "4.3.7",
            publishedDate = "Previous Release",
            changes = listOf(
                "Redesigned the OLED fintech Ascend S app logo."
            )
        ),
        ReleaseLogEntry(
            versionName = "4.3.6",
            publishedDate = "Previous Release",
            changes = listOf(
                "Added the 13th Month & Deductions tracker in Tools to calculate year-to-date 13th month accrual and save SSS, PhilHealth, Pag-IBIG, Tax, and custom deductions.",
                "Added a Gross / Net Pay toggle on the Work Shift summary card and optional Workday Cost deductions on shifts to show Net Shift Profit.",
                "Added a read-only Loan Payoff Simulator in Loan Details with extra monthly and lump-sum inputs plus Snowball vs. Avalanche order comparison.",
                "Added Multi-Wallet Balances (Cash, GCash, Maya, Bank, and custom wallets) with transfers and wallet pickers in Expenses, Loan Payments, and Quick Add."
            )
        ),
        ReleaseLogEntry(
            versionName = "4.3.5",
            publishedDate = "Previous Release",
            changes = listOf(
                "Added Recurring Bills in Tools to track monthly bills like rent, Wi-Fi, electricity, and subscriptions with a Day-of-Month due picker.",
                "Added one-tap Mark Paid on recurring bills to log payments directly into Expenses and Recent Activity.",
                "Added full offline Room persistence and JSON backup/restore support for recurring bills."
            )
        ),
        ReleaseLogEntry(
            versionName = "4.3.4",
            publishedDate = "Previous Release",
            changes = listOf(
                "Moved the Pay Loan button directly below the Financial Breakdown section in Loan Details.",
                "Restyled all + New top-bar buttons with a subtle outline border and toned-down background fill.",
                "Converted Edit Loan from a bottom sheet into a full-screen editor with back navigation and keyboard-aware scrolling.",
                "Added the current month label to the Home Cash Flow card."
            )
        ),
        ReleaseLogEntry(
            versionName = "4.3.3",
            publishedDate = "Previous Release",
            changes = listOf(
                "Replaced the Loan Due Date calendar picker with a Day of Month picker (e.g. Every 15th) and ensured Avail Date displays without truncation.",
                "Added End of Contract date display to the Loan Preview and Loan Details breakdown.",
                "Separated Total Interest and Interest Rate onto clean non-colliding rows in the Loan Preview.",
                "Improved Legal Agreements spacing and placed each View link on its own line below the summary text.",
                "Added a subtle animated ambient dark-blue backdrop behind the onboarding setup sheets."
            )
        ),
        ReleaseLogEntry(
            versionName = "4.3.2",
            publishedDate = "Previous Release",
            changes = listOf(
                "Removed manual interest rate entry in Add and Edit Loan and auto-calculated Total Payable, Total Interest, and derived monthly and total interest rates from Monthly Installment and Terms.",
                "Added an optional multi-line Note field to loans with text selection and a one-tap Copy button in Loan Details.",
                "Added a Skip button to the onboarding hourly rate and schedule step so new users can enter the app immediately."
            )
        ),
        ReleaseLogEntry(
            versionName = "4.3.1",
            publishedDate = "Previous Release",
            changes = listOf(
                "Added a dedicated Recent Activity screen to view and filter all shifts, expenses, and transactions separately from Expenses.",
                "Updated all currency and decimal formatting to support up to 3 decimal places without rounding up.",
                "Updated amount inputs across the app to accept up to 3 decimal places."
            )
        ),
        ReleaseLogEntry(
            versionName = "4.3.0",
            publishedDate = "Previous Release",
            changes = listOf(
                "Added + New to the Work Shift header, moved the monthly summary label inside the card, and replaced nested breakdown boxes with a clean 3-column strip.",
                "Appended clear hour units on Regular, Night Diff, and Overtime metrics, removed red from Overtime, and kept zero earnings neutral.",
                "Streamlined the Work Shift calendar header with previous and next month arrows around a tappable month-year label, removed red date highlights, and placed shift dots beneath logged dates.",
                "Tightened Shift History cards onto a single date and weekday line with inline Night Diff and Overtime hour tags and muted pay decimals.",
                "Added a close button and daily rate helper to Edit Hourly Rate, and replaced the scrolling month list with a zero-scroll 3x4 Month picker grid."
            )
        ),
        ReleaseLogEntry(
            versionName = "4.2.9",
            publishedDate = "Previous Release",
            changes = listOf(
                "Unified category colors across the Expenses summary bar, legend, and list rows, switched separators to middle dots, and moved receipt tags inline.",
                "Upgraded the Receipt Preview dialog with a top-right close button, muted date styling, clean framing, and pinch or tap-to-zoom support.",
                "Replaced bottom Close pills on Select Category and Day Type with top-right close icons, subtle active row highlights, outlined category icons, and clear pay multiplier pills.",
                "Flattened manual shift time entry inline inside the Shift sheet with live duration readout and hid background drag handles when pickers open.",
                "Unified Date and Time picker dialogs with matching headers, quiet Cancel and Done actions, Today quick-jump, today ring indicator, and keyboard time input."
            )
        ),
        ReleaseLogEntry(
            versionName = "4.2.8",
            publishedDate = "Previous Release",
            changes = listOf(
                "Fixed changelog formatting and sentence truncation, added a Latest badge, and updated the header to match other sub-screens.",
                "Streamlined Send Feedback with a shorter intro, inline type chips, and a single full-width Send Feedback button.",
                "Redesigned Add Split Bill with a prominent Total Amount field, flat person rows, a clean Per Person summary, and a Save Split button.",
                "Toned down red accents on Expenses, moved delete into the Edit Expense sheet to prevent accidental taps, and aligned list count typography.",
                "Removed extra spacing after the peso sign in loan currency inputs, added muted tabular decimals to the loan summary, and clarified Add Loan and Save Changes actions."
            )
        ),
        ReleaseLogEntry(
            versionName = "4.2.7",
            publishedDate = "Previous Release",
            changes = listOf(
                "Added + New to Expenses, standardized short month dropdowns across Expenses and Split Bill, and upgraded empty states with quick inline actions.",
                "Added a Total Remaining summary strip to Active Loans, fixed monthly spacing, and added paid progress and next due date context.",
                "Fixed Start Date clipping in Edit Loan, balanced the summary grid with Estimated End Date below, and added a close button.",
                "Added a close button to Utang, emphasized Amount with larger numerals, and simplified the primary Save button.",
                "Converted Terms, Privacy, and Disclaimer to full-screen views with top-left back navigation and easier-to-read spacing."
            )
        ),
        ReleaseLogEntry(
            versionName = "4.2.6",
            publishedDate = "Previous Release",
            changes = listOf(
                "Updated form inputs and pickers in bottom sheets with rounded rectangles while keeping pill shapes for segmented tabs and primary Save buttons.",
                "Moved Expense Amount to a full-width field at the top of the sheet and updated the description placeholder.",
                "Reordered the Shift sheet with Date and Scheduled Time at the top, followed by Day Type and Shift Note.",
                "Clarified the Loan payment sheet with Log Payment labeling and a Loan selector for multiple loans.",
                "Added smoother tab transitions, bottom sheet entrance animations, press feedback, and light haptics."
            )
        ),
        ReleaseLogEntry(
            versionName = "4.2.5",
            publishedDate = "Previous Release",
            changes = listOf(
                "Improved Home empty and zero states with shift-aware copy, a quick Log shift action, and clearer labels for untouched loans.",
                "Replaced default midnight timestamps under Duty Shift rows in Recent Activity with real shift details like Regular and duration.",
                "Toned down Home card View links to a quiet muted label with a subtle chevron.",
                "Upgraded the Tools grid into live summary cards and refreshed the Loans icon.",
                "Moved Feedback into the App section in Settings, scaled down the Notifications switch, and improved bottom scroll clearance."
            )
        ),
        ReleaseLogEntry(
            versionName = "4.2.4",
            publishedDate = "Previous Release",
            changes = listOf(
                "Removed nested inner boxes on Home cards and separated metrics and rows with clean 1px hairline dividers.",
                "Unified accent colors to a single brand blue for navigation and CTAs, muted all Home section headers, and reserved green and red strictly for money movement.",
                "Softened the active bottom navigation pill to a translucent blue tint with crisp accented icon and label.",
                "Standardized Home section header casing and enforced consistent thousands commas on all peso values across screens and bottom sheets.",
                "Applied tabular numerals across currency figures and styled Hero balance decimals smaller and muted."
            )
        ),
        ReleaseLogEntry(
            versionName = "4.2.3",
            publishedDate = "Previous Release",
            changes = listOf(
                "Unified the dark OLED color palette with deeper, consistent surfaces and accents across all screens.",
                "Made the Quick Add + button flat like the navigation bar and kept the navigation bar fixed on all top-level screens.",
                "Changed the Quick Add tab switcher to a single uniform blue color.",
                "Added an immediate Shift Preview bottom sheet when tapping a logged date on the Work Shift calendar.",
                "Removed Enter Manually from the Edit Shift time button so it shows only the shift time.",
                "Made Scheduled Time presets pill-rounded, unified the Utang note placeholder to Note, and changed Hours worked from h to hours."
            )
        ),
        ReleaseLogEntry(
            versionName = "4.2.2",
            publishedDate = "Previous Release",
            changes = listOf(
                "Changed the app font to Sora from Google Fonts across all screens and components."
            )
        ),
        ReleaseLogEntry(
            versionName = "4.2.1",
            publishedDate = "Previous Release",
            changes = listOf(
                "Removed unused features, icons, fonts, and legacy code to shrink app size and simplify maintenance.",
                "Fixed editing expense time so changes save properly.",
                "Fixed editing a work shift so the button shows Update Shift and hides scheduled time presets.",
                "Fixed dismissing the update sheet so active checks and downloads clean up properly.",
                "Fixed duplicate shift reminder inbox entries in the daily background worker."
            )
        ),
        ReleaseLogEntry(
            versionName = "4.1.5",
            publishedDate = "Previous Release",
            changes = listOf(
                "Fixed loan interest math so 0% interest stays at zero.",
                "Updated Edit Loan with 2-column fields and a color-coded summary.",
                "Refreshed the Loan Details sheet layout."
            )
        ),
        ReleaseLogEntry(
            versionName = "4.1.4",
            publishedDate = "Previous Release",
            changes = listOf(
                "Switched Home cards to a clean flat dark look.",
                "Redesigned Tools into a centered 2x2 grid.",
                "Renamed Duties to Work Shift and simplified Settings."
            )
        ),
        ReleaseLogEntry(
            versionName = "4.0.8",
            publishedDate = "Previous Release",
            changes = listOf(
                "Refined dark OLED colors for better eye comfort.",
                "Improved spacing and touch targets across all screens.",
                "Fixed slow loading when checking for updates."
            )
        )
    )

    fun getInstalledVersionName(context: Context): String {
        return runCatching {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull()?.takeIf { it.isNotBlank() } ?: BuildConfig.VERSION_NAME
    }

    fun getInstalledVersionCode(context: Context): Long {
        return runCatching {
            @Suppress("DEPRECATION")
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            PackageInfoCompat.getLongVersionCode(info)
        }.getOrNull()?.takeIf { it > 0L } ?: BuildConfig.VERSION_CODE.toLong()
    }

    fun getDownloadedApkFile(context: Context): File {
        val updatesDir = File(context.cacheDir, "updates")
        return File(updatesDir, UPDATE_APK_FILE_NAME)
    }

    private class HttpStatusException(val code: Int) : IOException("HTTP $code")

    internal fun defaultApkDownloadUrl(tagName: String): String {
        val cleanVersion = cleanVersionTag(tagName)
        return "$GITHUB_WEB_BASE/releases/download/$tagName/Shifty.$cleanVersion-release.apk"
    }

    internal fun formatUpdateErrorMessage(error: Throwable?): String {
        return when (error) {
            is UnknownHostException -> "No internet connection"
            is SocketTimeoutException -> "Connection timed out"
            is SSLException -> "Secure connection failed"
            is HttpStatusException -> when (error.code) {
                403, 429 -> "GitHub limit reached, try again soon"
                in 500..599 -> "GitHub is temporarily unavailable"
                else -> "Unable to check for updates (HTTP ${error.code})"
            }
            else -> "Unable to check for updates"
        }
    }

    internal fun extractApkUrlFromExpandedAssetsHtml(html: String): String? {
        val href = APK_HREF_REGEX.find(html)?.groupValues?.getOrNull(1)?.trim().orEmpty()
        if (href.isBlank()) return null
        return when {
            href.startsWith("https://", ignoreCase = true) ||
                href.startsWith("http://", ignoreCase = true) -> href
            href.startsWith("/") -> "https://github.com$href"
            else -> "https://github.com/$href"
        }
    }

    /**
     * Multi-layer resilient version check:
     * 1. Lightweight HEAD (then GET without redirects) to /releases/latest to read the Location tag
     *    without consuming GitHub API rate limits.
     * 2. If up to date, returns immediately.
     * 3. If a newer version exists, fetches release metadata from the GitHub tags API,
     *    falling back to GitHub's public expanded_assets page and direct APK URL if API is rate-limited.
     * 4. If redirect probing fails, falls back to the GitHub API and public releases web page.
     */
    suspend fun checkForUpdate(currentVersion: String): Result<AppReleaseInfo?> = withContext(Dispatchers.IO) {
        var lastError: Throwable? = null

        val headResult = runCatching { fetchLatestTagViaRedirect(method = "HEAD") }
        headResult.exceptionOrNull()?.let { lastError = it }

        val redirectTag = headResult.getOrNull()?.takeIf { it.isNotBlank() }
            ?: runCatching { fetchLatestTagViaRedirect(method = "GET") }
                .onFailure { lastError = it }
                .getOrNull()
                ?.takeIf { it.isNotBlank() }

        if (!redirectTag.isNullOrBlank()) {
            val latestVersion = cleanVersionTag(redirectTag)
            if (!isUpdateAvailable(currentVersion, latestVersion)) {
                return@withContext Result.success(null)
            }
            return@withContext Result.success(fetchReleaseMetadataForTag(redirectTag))
        }

        val apiResult = runCatching { checkLatestReleaseViaApi() }
        if (apiResult.isSuccess) {
            val release = apiResult.getOrThrow()
            return@withContext if (isUpdateAvailable(currentVersion, release.versionName)) {
                Result.success(release)
            } else {
                Result.success(null)
            }
        }
        apiResult.exceptionOrNull()?.let { lastError = it }

        val webHistoryResult = runCatching { fetchReleaseHistoryViaWeb() }
        val newestWebEntry = webHistoryResult.getOrNull()?.firstOrNull()
        if (newestWebEntry != null && newestWebEntry.versionName.isNotBlank()) {
            if (!isUpdateAvailable(currentVersion, newestWebEntry.versionName)) {
                return@withContext Result.success(null)
            }
            val inferredTag = "v${newestWebEntry.versionName}"
            val resolvedUrl = runCatching { fetchApkDownloadUrlViaWeb(inferredTag) }.getOrNull()
                ?.takeIf { it.isNotBlank() }
                ?: defaultApkDownloadUrl(inferredTag)
            return@withContext Result.success(
                AppReleaseInfo(
                    tagName = inferredTag,
                    versionName = newestWebEntry.versionName,
                    releaseNotes = newestWebEntry.changes.joinToString("\n"),
                    changelogBullets = newestWebEntry.changes.ifEmpty {
                        listOf("Version ${newestWebEntry.versionName} is available to download.")
                    },
                    downloadUrl = resolvedUrl,
                    sizeBytes = 0L
                )
            )
        }
        webHistoryResult.exceptionOrNull()?.let { if (lastError == null) lastError = it }

        Result.failure(IOException(formatUpdateErrorMessage(lastError), lastError))
    }

    /**
     * Fetches recent release history via GitHub API with short timeout,
     * falling back to the public releases page if needed.
     */
    suspend fun fetchReleaseHistory(): Result<List<ReleaseLogEntry>> = withContext(Dispatchers.IO) {
        val apiResult = runCatching { fetchReleaseHistoryViaApi() }
        if (apiResult.isSuccess && apiResult.getOrNull()?.isNotEmpty() == true) {
            return@withContext apiResult
        }

        val webResult = runCatching { fetchReleaseHistoryViaWeb() }
        if (webResult.isSuccess && webResult.getOrNull()?.isNotEmpty() == true) {
            return@withContext webResult
        }

        Result.failure(
            IOException("Could not load online release history right now.")
        )
    }

    private fun cacheBustedUrl(urlString: String): String {
        val separator = if (urlString.contains('?')) '&' else '?'
        return "$urlString${separator}_ts=${System.currentTimeMillis()}"
    }

    private fun fetchLatestTagViaRedirect(method: String): String {
        var connection: HttpURLConnection? = null
        try {
            connection = openShiftlyConnection(
                urlString = cacheBustedUrl(GITHUB_WEB_LATEST_URL),
                method = method,
                accept = "*/*",
                followRedirects = false,
                connectTimeoutMs = HEAD_CONNECT_TIMEOUT_MS,
                readTimeoutMs = HEAD_READ_TIMEOUT_MS
            )
            val code = connection.responseCode
            val location = connection.getHeaderField("Location").orEmpty()
            if (code in listOf(301, 302, 303, 307, 308) && location.isNotBlank()) {
                val tag = TAG_FROM_URL_REGEX.find(location)?.groupValues?.getOrNull(1)?.trim()
                if (!tag.isNullOrBlank()) {
                    return tag
                }
            }
            if (code in 200..299) {
                val finalUrl = connection.url?.toString().orEmpty()
                val tag = TAG_FROM_URL_REGEX.find(finalUrl)?.groupValues?.getOrNull(1)?.trim()
                if (!tag.isNullOrBlank()) {
                    return tag
                }
            }
            throw HttpStatusException(code)
        } finally {
            connection?.disconnect()
        }
    }

    private fun fetchApkDownloadUrlViaWeb(latestTag: String): String? {
        val html = fetchTextDirect(
            urlString = "$GITHUB_WEB_EXPANDED_ASSETS_BASE_URL/$latestTag",
            accept = ACCEPT_HTML,
            connectTimeoutMs = METADATA_CONNECT_TIMEOUT_MS,
            readTimeoutMs = METADATA_READ_TIMEOUT_MS
        )
        return extractApkUrlFromExpandedAssetsHtml(html)
    }

    private fun fetchReleaseMetadataForTag(latestTag: String): AppReleaseInfo {
        val cleanVersion = cleanVersionTag(latestTag)
        val fallbackUrl = defaultApkDownloadUrl(latestTag)

        return runCatching {
            val responseText = fetchTextDirect(
                urlString = cacheBustedUrl("$GITHUB_API_TAG_RELEASE_BASE_URL/$latestTag"),
                accept = ACCEPT_GITHUB_API,
                connectTimeoutMs = METADATA_CONNECT_TIMEOUT_MS,
                readTimeoutMs = METADATA_READ_TIMEOUT_MS
            )
            val json = JSONObject(responseText)
            val tagName = json.optString("tag_name", latestTag).trim().ifBlank { latestTag }
            val versionName = cleanVersionTag(tagName).ifBlank { cleanVersion }
            val body = json.optString("body", "").trim()
            val assets = json.optJSONArray("assets")

            var downloadUrl = ""
            var sizeBytes = 0L

            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.getJSONObject(i)
                    val assetName = asset.optString("name", "")
                    val assetUrl = asset.optString("browser_download_url", "")
                    if (assetName.endsWith(".apk", ignoreCase = true) ||
                        assetUrl.endsWith(".apk", ignoreCase = true)
                    ) {
                        downloadUrl = assetUrl
                        sizeBytes = asset.optLong("size", 0L)
                        break
                    }
                }
            }

            val resolvedUrl = downloadUrl.ifBlank {
                runCatching { fetchApkDownloadUrlViaWeb(tagName) }.getOrNull().orEmpty()
                    .ifBlank { defaultApkDownloadUrl(tagName) }
            }

            AppReleaseInfo(
                tagName = tagName,
                versionName = versionName,
                releaseNotes = body,
                changelogBullets = parseReleaseNotes(body),
                downloadUrl = resolvedUrl,
                sizeBytes = sizeBytes
            )
        }.getOrElse {
            val webUrl = runCatching { fetchApkDownloadUrlViaWeb(latestTag) }.getOrNull()
                ?.takeIf { it.isNotBlank() }
                ?: fallbackUrl
            AppReleaseInfo(
                tagName = latestTag,
                versionName = cleanVersion,
                releaseNotes = "",
                changelogBullets = listOf("Version $cleanVersion is available to download."),
                downloadUrl = webUrl,
                sizeBytes = 0L
            )
        }
    }

    private fun checkLatestReleaseViaApi(): AppReleaseInfo {
        val responseText = fetchTextDirect(
            urlString = cacheBustedUrl(GITHUB_API_LATEST_RELEASE_URL),
            accept = ACCEPT_GITHUB_API,
            connectTimeoutMs = METADATA_CONNECT_TIMEOUT_MS,
            readTimeoutMs = METADATA_READ_TIMEOUT_MS
        )
        val json = JSONObject(responseText)
        val tagName = json.optString("tag_name", "").trim()
        val versionName = cleanVersionTag(tagName)
        val body = json.optString("body", "").trim()
        val assets = json.optJSONArray("assets")

        var downloadUrl = ""
        var sizeBytes = 0L

        if (assets != null) {
            for (i in 0 until assets.length()) {
                val asset = assets.getJSONObject(i)
                val assetName = asset.optString("name", "")
                val assetUrl = asset.optString("browser_download_url", "")
                if (assetName.endsWith(".apk", ignoreCase = true) ||
                    assetUrl.endsWith(".apk", ignoreCase = true)
                ) {
                    downloadUrl = assetUrl
                    sizeBytes = asset.optLong("size", 0L)
                    break
                }
            }
        }

        if (tagName.isBlank()) {
            throw IOException("Unable to check for updates")
        }

        val resolvedUrl = downloadUrl.ifBlank {
            runCatching { fetchApkDownloadUrlViaWeb(tagName) }.getOrNull().orEmpty()
                .ifBlank { defaultApkDownloadUrl(tagName) }
        }

        return AppReleaseInfo(
            tagName = tagName,
            versionName = versionName,
            releaseNotes = body,
            changelogBullets = parseReleaseNotes(body),
            downloadUrl = resolvedUrl,
            sizeBytes = sizeBytes
        )
    }

    private fun fetchReleaseHistoryViaWeb(): List<ReleaseLogEntry> {
        val html = fetchTextDirect(
            urlString = cacheBustedUrl(GITHUB_WEB_RELEASES_URL),
            accept = ACCEPT_HTML,
            connectTimeoutMs = METADATA_CONNECT_TIMEOUT_MS,
            readTimeoutMs = METADATA_READ_TIMEOUT_MS
        )
        val sectionStarts = SECTION_TAG_REGEX
            .findAll(html)
            .map { it.range.first }
            .toList()

        val chunks = if (sectionStarts.isNotEmpty()) {
            sectionStarts.mapIndexed { idx, start ->
                val end = if (idx + 1 < sectionStarts.size) sectionStarts[idx + 1] else html.length
                html.substring(start, end)
            }
        } else {
            listOf(html)
        }

        val entries = mutableListOf<ReleaseLogEntry>()
        val seenVersions = mutableSetOf<String>()

        for (chunk in chunks) {
            if (entries.size >= 10) break
            val tagMatch = TAG_FROM_URL_REGEX.find(chunk) ?: continue
            val tagName = tagMatch.groupValues[1].trim()
            val versionName = cleanVersionTag(tagName)
            if (versionName.isBlank() || !seenVersions.add(versionName)) continue

            val isoDate = DATETIME_ATTR_REGEX.find(chunk)?.groupValues?.getOrNull(1).orEmpty()
            val publishedDate = formatPublishedDate(isoDate)
            val bodyHtml = extractFirstMarkdownBodyHtml(chunk)
            val bullets = parseReleaseNotes(htmlToPlainLines(bodyHtml))

            entries.add(
                ReleaseLogEntry(
                    versionName = versionName,
                    publishedDate = publishedDate,
                    changes = bullets
                )
            )
        }

        return entries
    }

    private fun fetchReleaseHistoryViaApi(): List<ReleaseLogEntry> {
        val responseText = fetchTextDirect(
            urlString = cacheBustedUrl(GITHUB_API_RELEASES_LIST_URL),
            accept = ACCEPT_GITHUB_API,
            connectTimeoutMs = METADATA_CONNECT_TIMEOUT_MS,
            readTimeoutMs = METADATA_READ_TIMEOUT_MS
        )
        val array = JSONArray(responseText)
        val entries = mutableListOf<ReleaseLogEntry>()

        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue
            if (item.optBoolean("draft", false)) continue

            val tagName = item.optString("tag_name", "").trim()
            val rawName = item.optString("name", "").trim()
            val versionName = cleanVersionTag(tagName.ifBlank { rawName })
            if (versionName.isBlank()) continue

            val publishedRaw = item.optString("published_at", "").trim()
            val publishedDate = formatPublishedDate(publishedRaw)
            val body = item.optString("body", "").trim()

            entries.add(
                ReleaseLogEntry(
                    versionName = versionName,
                    publishedDate = publishedDate,
                    changes = parseReleaseNotes(body)
                )
            )
        }

        return entries
    }

    private fun extractFirstMarkdownBodyHtml(html: String): String {
        if (html.isBlank()) return ""
        val startMatch = MARKDOWN_BODY_REGEX.find(html) ?: return ""
        val contentStart = startMatch.range.last + 1

        var depth = 1
        for (match in DIV_TAG_REGEX.findAll(html, startIndex = contentStart)) {
            val isClosing = match.groupValues[1] == "/"
            if (isClosing) {
                depth--
                if (depth == 0) {
                    return html.substring(contentStart, match.range.first)
                }
            } else {
                depth++
            }
        }
        return ""
    }

    private fun htmlToPlainLines(htmlFragment: String): String {
        if (htmlFragment.isBlank()) return ""
        val withNewlines = htmlFragment
            .replace(LI_OPEN_REGEX, "\n- ")
            .replace(LI_CLOSE_REGEX, "\n")
            .replace(BR_TAG_REGEX, "\n")
            .replace(BLOCK_CLOSE_REGEX, "\n")
            .replace(HTML_TAG_REGEX, " ")

        return decodeHtmlEntities(withNewlines)
    }

    private fun decodeHtmlEntities(text: String): String {
        return text
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&nbsp;", " ")
            .replace("&mdash;", ", ")
            .replace("&ndash;", "-")
            .replace("&#8212;", ", ")
            .replace("&#8211;", "-")
    }

    fun parseReleaseNotes(body: String): List<String> {
        if (body.isBlank()) {
            return listOf("General improvements and bug fixes.")
        }

        val bullets = mutableListOf<String>()
        body.lineSequence().forEach { rawLine ->
            val trimmed = rawLine.trim()
            if (trimmed.isEmpty()) return@forEach
            if (trimmed.startsWith("```")) return@forEach
            if (trimmed.all { it == '-' || it == '=' || it == '_' || it == '*' }) return@forEach

            val isMarkdownHeader = trimmed.startsWith("#")
            val cleaned = sanitizeReleaseLine(trimmed)
            if (cleaned.isBlank()) return@forEach

            val lower = cleaned.lowercase(Locale.US)
            if (lower.startsWith("full changelog")) return@forEach
            if (lower.startsWith("http://") || lower.startsWith("https://")) return@forEach
            if (isMarkdownHeader && (lower in IGNORED_SECTION_HEADERS || cleaned.length <= 28)) {
                return@forEach
            }
            if (lower in IGNORED_SECTION_HEADERS) return@forEach

            if (cleaned !in bullets) {
                bullets.add(cleaned)
            }
        }

        return bullets.ifEmpty { listOf("General improvements and bug fixes.") }
    }

    private fun sanitizeReleaseLine(rawLine: String): String {
        val withoutBomAndMojibake = rawLine
            .replace("\uFEFF", "")
            .replace("\u00E2\u20AC\u00A2", "•")
            .replace("\u00C2\u00B7", "·")
            .replace("\u00E2\u201A\u00B1", "₱")
            .replace("\u00E2\u20AC\u201D", ", ")
            .replace("\u00E2\u20AC\u201C", "-")

        val withoutMarkdownLinks = withoutBomAndMojibake.replace(MD_LINK_REGEX, "$1")
        val withoutDashes = withoutMarkdownLinks
            .replace(" \u2014 ", ", ")
            .replace(" \u2013 ", ", ")
            .replace("\u2014", ", ")
            .replace("\u2013", "-")

        val noEmojis = StringBuilder(withoutDashes.length)
        var offset = 0
        while (offset < withoutDashes.length) {
            val codePoint = withoutDashes.codePointAt(offset)
            val charCount = Character.charCount(codePoint)
            if (!isEmojiOrSymbol(codePoint)) {
                noEmojis.appendCodePoint(codePoint)
            }
            offset += charCount
        }

        val cleaned = noEmojis.toString()
            .replace(ESCAPED_PUNCT_REGEX, "$1")
            .replace("\\", "")
            .replace("#", "")
            .replace("**", "")
            .replace("__", "")
            .replace("`", "")
            .replace(BULLET_PREFIX_REGEX, "")
            .replace(NUMBERED_PREFIX_REGEX, "")
            .replace(WHITESPACE_REGEX, " ")
            .trim()
            .trimEnd(':')
            .trim()

        if (cleaned.isBlank()) return ""
        return simplifyReleaseSentence(cleaned)
    }

    private fun simplifyReleaseSentence(sentence: String): String {
        val capitalized = sentence.replaceFirstChar { ch ->
            if (ch.isLowerCase()) ch.titlecase(Locale.US) else ch.toString()
        }
        return if (capitalized.endsWith('.') || capitalized.endsWith('!') || capitalized.endsWith('?')) {
            capitalized
        } else {
            "$capitalized."
        }
    }

    private fun isEmojiOrSymbol(codePoint: Int): Boolean {
        if (codePoint == 0x200D || codePoint in 0xFE00..0xFE0F || codePoint in 0x1F000..0x1FFFF) {
            return true
        }
        if (codePoint in 0x2600..0x27BF || codePoint in 0x2300..0x23FF) {
            return true
        }
        val type = Character.getType(codePoint)
        return type == Character.OTHER_SYMBOL.toInt() ||
            type == Character.MODIFIER_SYMBOL.toInt()
    }

    private fun cleanVersionTag(tag: String): String {
        return tag.trim().trimStart('v', 'V').trim()
    }

    private fun formatPublishedDate(isoString: String): String {
        if (isoString.isBlank()) return ""
        return runCatching {
            Instant.parse(isoString)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
                .format(DISPLAY_DATE_FORMATTER)
        }.getOrElse { "" }
    }

    private fun openShiftlyConnection(
        urlString: String,
        method: String = "GET",
        accept: String = ACCEPT_BINARY,
        followRedirects: Boolean = true,
        connectTimeoutMs: Int = CONNECT_TIMEOUT_MS,
        readTimeoutMs: Int = READ_TIMEOUT_MS
    ): HttpURLConnection {
        return (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            instanceFollowRedirects = followRedirects
            useCaches = false
            defaultUseCaches = false
            connectTimeout = connectTimeoutMs
            readTimeout = readTimeoutMs
            setRequestProperty("User-Agent", USER_AGENT)
            setRequestProperty("Accept", accept)
            setRequestProperty("Cache-Control", "no-cache, no-store, must-revalidate")
            setRequestProperty("Pragma", "no-cache")
            setRequestProperty("Expires", "0")
        }
    }

    private fun fetchTextDirect(
        urlString: String,
        accept: String,
        connectTimeoutMs: Int = METADATA_CONNECT_TIMEOUT_MS,
        readTimeoutMs: Int = METADATA_READ_TIMEOUT_MS
    ): String {
        var connection: HttpURLConnection? = null
        return try {
            connection = openShiftlyConnection(
                urlString = urlString,
                method = "GET",
                accept = accept,
                followRedirects = true,
                connectTimeoutMs = connectTimeoutMs,
                readTimeoutMs = readTimeoutMs
            )
            val responseCode = connection.responseCode
            if (responseCode !in 200..299) {
                throw HttpStatusException(responseCode)
            }
            connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection?.disconnect()
        }
    }

    fun isUpdateAvailable(currentVersion: String, latestVersion: String): Boolean {
        val currentClean = cleanVersionTag(currentVersion)
        val latestClean = cleanVersionTag(latestVersion)

        val currentParts = currentClean.split(".").mapNotNull { it.toIntOrNull() }
        val latestParts = latestClean.split(".").mapNotNull { it.toIntOrNull() }

        val maxLength = maxOf(currentParts.size, latestParts.size)
        for (i in 0 until maxLength) {
            val curr = currentParts.getOrElse(i) { 0 }
            val lat = latestParts.getOrElse(i) { 0 }
            if (lat > curr) return true
            if (lat < curr) return false
        }
        return false
    }

    fun cleanUpStaleApks(context: Context) {
        val updatesDir = File(context.cacheDir, "updates")
        if (updatesDir.exists()) {
            updatesDir.listFiles()?.forEach { it.delete() }
        }
    }

    private data class ProbedDownloadTarget(
        val finalUrl: String,
        val contentLength: Long,
        val supportsRanges: Boolean
    )

    private fun resolveFinalUrlAndProbe(
        initialUrl: String,
        expectedSizeBytes: Long,
        accept: String = ACCEPT_BINARY
    ): ProbedDownloadTarget {
        var currentUrl = initialUrl
        var redirectCount = 0
        var acceptRanges: String? = null
        var probedLength = expectedSizeBytes
        var lastCode = -1

        while (redirectCount < 5) {
            var conn: HttpURLConnection? = null
            try {
                conn = openShiftlyConnection(
                    urlString = currentUrl,
                    method = "HEAD",
                    accept = accept,
                    followRedirects = false,
                    connectTimeoutMs = HEAD_CONNECT_TIMEOUT_MS,
                    readTimeoutMs = HEAD_READ_TIMEOUT_MS
                )
                val code = conn.responseCode
                lastCode = code
                if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                    val loc = conn.getHeaderField("Location")
                    if (!loc.isNullOrBlank()) {
                        currentUrl = URL(URL(currentUrl), loc).toString()
                        redirectCount++
                        continue
                    }
                }
                acceptRanges = conn.getHeaderField("Accept-Ranges")
                val headerLength = conn.getHeaderField("Content-Length")?.toLongOrNull()
                if (headerLength != null && headerLength > 0L) {
                    probedLength = headerLength
                }
                break
            } catch (_: IOException) {
                break
            } finally {
                conn?.disconnect()
            }
        }

        val totalSize = if (probedLength > 0L) probedLength else expectedSizeBytes
        val supportsRanges = (acceptRanges.equals("bytes", ignoreCase = true) || lastCode == 206) &&
            totalSize > 524_288L
        return ProbedDownloadTarget(
            finalUrl = currentUrl,
            contentLength = totalSize,
            supportsRanges = supportsRanges
        )
    }

    fun downloadApk(
        context: Context,
        downloadUrl: String,
        expectedSizeBytes: Long
    ): Flow<DownloadProgress> = flow {
        cleanUpStaleApks(context)
        val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
        val apkFile = File(updatesDir, UPDATE_APK_FILE_NAME)

        try {
            val probed = resolveFinalUrlAndProbe(
                initialUrl = downloadUrl,
                expectedSizeBytes = expectedSizeBytes,
                accept = ACCEPT_BINARY
            )
            val finalUrl = probed.finalUrl
            val totalSize = probed.contentLength
            val supportsRanges = probed.supportsRanges

            val downloadedBytesCounter = AtomicLong(0L)
            var completedParallel = false

            if (supportsRanges) {
                try {
                    downloadParallelRanges(
                        finalUrl = finalUrl,
                        apkFile = apkFile,
                        totalSize = totalSize,
                        downloadedBytesCounter = downloadedBytesCounter,
                        emitProgress = { emit(it) }
                    )
                    completedParallel = true
                } catch (ce: CancellationException) {
                    throw ce
                } catch (_: IOException) {
                    if (apkFile.exists()) apkFile.delete()
                    downloadedBytesCounter.set(0L)
                    completedParallel = false
                }
            }

            if (!completedParallel) {
                downloadSingleStream(
                    finalUrl = finalUrl,
                    apkFile = apkFile,
                    totalSize = totalSize,
                    downloadedBytesCounter = downloadedBytesCounter,
                    emitProgress = { emit(it) }
                )
            }

            val finalDownloaded = apkFile.length()
            if (finalDownloaded <= 0L || (totalSize > 0L && finalDownloaded < totalSize)) {
                apkFile.delete()
                throw IOException("Download incomplete. Please try again.")
            }

            emit(
                DownloadProgress(
                    downloadedBytes = finalDownloaded,
                    totalBytes = if (totalSize > 0L) totalSize else finalDownloaded,
                    percent = 100,
                    speedBytesPerSec = 0L
                )
            )
        } catch (ce: CancellationException) {
            if (apkFile.exists()) apkFile.delete()
            throw ce
        } catch (t: Throwable) {
            if (apkFile.exists()) apkFile.delete()
            throw t
        }
    }.flowOn(Dispatchers.IO)

    private suspend fun downloadParallelRanges(
        finalUrl: String,
        apkFile: File,
        totalSize: Long,
        downloadedBytesCounter: AtomicLong,
        emitProgress: suspend (DownloadProgress) -> Unit
    ) {
        val chunkSize = totalSize / PARALLEL_STREAM_COUNT
        RandomAccessFile(apkFile, "rw").use { it.setLength(totalSize) }

        var lastEmittedTime = System.currentTimeMillis()
        var lastEmittedBytes = 0L

        coroutineScope {
            val chunkJobs = (0 until PARALLEL_STREAM_COUNT).map { index ->
                val startByte = index * chunkSize
                val endByte = if (index == PARALLEL_STREAM_COUNT - 1) {
                    totalSize - 1
                } else {
                    startByte + chunkSize - 1
                }
                async(Dispatchers.IO) {
                    var chunkConn: HttpURLConnection? = null
                    try {
                        chunkConn = openShiftlyConnection(
                            urlString = finalUrl,
                            method = "GET",
                            accept = ACCEPT_BINARY
                        ).apply {
                            setRequestProperty("Range", "bytes=$startByte-$endByte")
                        }
                        val chunkCode = chunkConn.responseCode
                        if (chunkCode != 206) {
                            throw IOException("Range download unavailable.")
                        }

                        chunkConn.inputStream.use { input ->
                            RandomAccessFile(apkFile, "rw").use { raf ->
                                raf.seek(startByte)
                                val buffer = ByteArray(BUFFER_SIZE)
                                var bytesRead: Int
                                while (input.read(buffer).also { bytesRead = it } != -1) {
                                    if (!coroutineContext.isActive) {
                                        throw CancellationException("Download cancelled")
                                    }
                                    raf.write(buffer, 0, bytesRead)
                                    downloadedBytesCounter.addAndGet(bytesRead.toLong())
                                }
                            }
                        }
                    } finally {
                        chunkConn?.disconnect()
                    }
                }
            }

            while (chunkJobs.any { it.isActive }) {
                val currentDownloaded = downloadedBytesCounter.get().coerceAtMost(totalSize)
                val now = System.currentTimeMillis()
                val timeDiff = (now - lastEmittedTime).coerceAtLeast(1L)
                val bytesDiff = (currentDownloaded - lastEmittedBytes).coerceAtLeast(0L)
                val speed = (bytesDiff * 1000L) / timeDiff
                val percent = if (totalSize > 0L) {
                    ((currentDownloaded * 100L) / totalSize).toInt().coerceIn(0, 99)
                } else {
                    0
                }

                emitProgress(
                    DownloadProgress(
                        downloadedBytes = currentDownloaded,
                        totalBytes = totalSize,
                        percent = percent,
                        speedBytesPerSec = speed
                    )
                )

                lastEmittedTime = now
                lastEmittedBytes = currentDownloaded
                delay(PROGRESS_EMIT_INTERVAL_MS)
            }

            chunkJobs.awaitAll()
        }
    }

    private suspend fun downloadSingleStream(
        finalUrl: String,
        apkFile: File,
        totalSize: Long,
        downloadedBytesCounter: AtomicLong,
        emitProgress: suspend (DownloadProgress) -> Unit
    ) {
        var conn: HttpURLConnection? = null
        try {
            conn = openShiftlyConnection(
                urlString = finalUrl,
                method = "GET",
                accept = ACCEPT_BINARY
            )
            if (conn.responseCode !in 200..299) {
                throw IOException("Download failed. Please try again.")
            }

            val resolvedTotal = conn.contentLengthLong.takeIf { it > 0L } ?: totalSize
            var lastEmittedTime = System.currentTimeMillis()
            var lastEmittedBytes = 0L

            conn.inputStream.use { input ->
                BufferedOutputStream(FileOutputStream(apkFile), BUFFER_SIZE).use { output ->
                    val buffer = ByteArray(BUFFER_SIZE)
                    var bytesRead: Int
                    while (input.read(buffer).also { bytesRead = it } != -1) {
                        if (!coroutineContext.isActive) {
                            throw CancellationException("Download cancelled")
                        }
                        output.write(buffer, 0, bytesRead)
                        val currentDownloaded = downloadedBytesCounter.addAndGet(bytesRead.toLong())
                            .let { if (resolvedTotal > 0L) it.coerceAtMost(resolvedTotal) else it }

                        val now = System.currentTimeMillis()
                        if (now - lastEmittedTime >= PROGRESS_EMIT_INTERVAL_MS) {
                            val timeDiff = (now - lastEmittedTime).coerceAtLeast(1L)
                            val bytesDiff = (currentDownloaded - lastEmittedBytes).coerceAtLeast(0L)
                            val speed = (bytesDiff * 1000L) / timeDiff
                            val percent = if (resolvedTotal > 0L) {
                                ((currentDownloaded * 100L) / resolvedTotal).toInt().coerceIn(0, 99)
                            } else {
                                0
                            }

                            emitProgress(
                                DownloadProgress(
                                    downloadedBytes = currentDownloaded,
                                    totalBytes = resolvedTotal,
                                    percent = percent,
                                    speedBytesPerSec = speed
                                )
                            )
                            lastEmittedTime = now
                            lastEmittedBytes = currentDownloaded
                        }
                    }
                    output.flush()
                }
            }
        } finally {
            conn?.disconnect()
        }
    }

    fun canRequestPackageInstalls(context: Context): Boolean {
        return context.packageManager.canRequestPackageInstalls()
    }

    fun openUnknownAppSourcesSettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            "package:${context.packageName}".toUri()
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun installApk(context: Context, apkFile: File): Boolean {
        if (!canRequestPackageInstalls(context)) {
            openUnknownAppSourcesSettings(context)
            return false
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        return true
    }
}
