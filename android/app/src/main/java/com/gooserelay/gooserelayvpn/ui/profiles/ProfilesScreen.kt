package com.gooserelay.gooserelayvpn.ui.profiles

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.gooserelay.gooserelayvpn.R
import com.gooserelay.gooserelayvpn.data.local.ProfileEntity
import com.gooserelay.gooserelayvpn.data.local.SubscriptionEntity
import com.gooserelay.gooserelayvpn.ui.components.mdv.cards.MdvCardLow
import com.gooserelay.gooserelayvpn.ui.components.mdv.controls.MdvBackTopAppBar
import com.gooserelay.gooserelayvpn.ui.components.mdv.controls.MdvFilterChip
import com.gooserelay.gooserelayvpn.ui.components.mdv.controls.MdvPrimaryActionButton
import com.gooserelay.gooserelayvpn.ui.theme.ConnectedGreen
import com.gooserelay.gooserelayvpn.ui.theme.MdvColor
import com.gooserelay.gooserelayvpn.ui.theme.MdvRadius
import com.gooserelay.gooserelayvpn.ui.theme.MdvSpace
import com.gooserelay.gooserelayvpn.ui.scanner.ScannerActivity
import com.gooserelay.gooserelayvpn.util.ConfigGenerator
import com.gooserelay.gooserelayvpn.util.GooseRelayProtocol
import com.gooserelay.gooserelayvpn.util.QrCodeUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ScriptKeyEntry(
    val id: String = "",
    val account: String = ""
)

fun parseScriptKeysText(text: String): List<ScriptKeyEntry> {
    if (text.isBlank()) return emptyList()
    return text.split("\n")
        .filter { it.isNotBlank() }
        .map { line ->
            if (line.contains("|")) {
                val parts = line.split("|")
                val id = parts[0].trim()
                val account = parts.getOrElse(1) { "" }.trim()
                ScriptKeyEntry(id, account)
            } else {
                val id = line.trim()
                ScriptKeyEntry(id, "")
            }
        }
}

fun scriptKeysToText(entries: List<ScriptKeyEntry>): String {
    val result = entries
        .filter { it.id.isNotBlank() }
        .joinToString("\n") { entry ->
            if (entry.account.isNotBlank()) "${entry.id}|${entry.account}" else entry.id
        }
    return result
}

private fun getFileNameFromUri(context: Context, uri: Uri): String? {
    return context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
        if (cursor.moveToFirst() && nameIndex >= 0) {
            val full = cursor.getString(nameIndex)
            full.substringBeforeLast(".")
        } else null
    }
}

@Composable
fun ProfilesScreen(
    onBack: () -> Unit
) {
    val viewModel: ProfilesViewModel = hiltViewModel()
    val profilesOrNull by viewModel.profiles.collectAsState()
    val profiles = profilesOrNull.orEmpty()
    val isUpdating by viewModel.isUpdating.collectAsState()
    val updateMessage by viewModel.updateMessage.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showEditor by rememberSaveable { mutableStateOf(false) }
    var editingId by rememberSaveable { mutableStateOf<Long?>(null) }
    val editing = profiles.find { it.id == editingId }
    var pendingDeleteId by rememberSaveable { mutableStateOf<Long?>(null) }
    val profilePendingDelete = profiles.find { it.id == pendingDeleteId }
    var showErrorDialog by rememberSaveable { mutableStateOf<String?>(null) }
    var menuExpanded by rememberSaveable { mutableStateOf(false) }
    var exportTargetId by rememberSaveable { mutableStateOf<Long?>(null) }
    var shareQrProfileId by rememberSaveable { mutableStateOf<Long?>(null) }
    val subscriptionsOrNull by viewModel.subscriptions.collectAsState()
    val subscriptions = subscriptionsOrNull.orEmpty()
    val addSubscriptionState by viewModel.addSubscription.collectAsState()
    var selectedSubscriptionId by rememberSaveable { mutableStateOf<Long?>(null) }
    var showManageSubscriptions by rememberSaveable { mutableStateOf(false) }
    var manageSubsSession by rememberSaveable { mutableIntStateOf(0) }
    var manageSubsFeedbackMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var manageSubsFeedbackIsError by rememberSaveable { mutableStateOf(false) }
    var pendingOutsideSnackbar by rememberSaveable { mutableStateOf<String?>(null) }
    val lifecycleOwner = LocalLifecycleOwner.current
    var pendingSubscriptionDelete by rememberSaveable { mutableStateOf<Long?>(null) }
    var showImportProfilesDialog by rememberSaveable { mutableStateOf(false) }
    var initialImportText by rememberSaveable { mutableStateOf("") }
    var importDialogSession by rememberSaveable { mutableIntStateOf(0) }
    val displayedProfiles = remember(profiles, selectedSubscriptionId) {
        selectedSubscriptionId?.let { id -> profiles.filter { it.subscriptionId == id } }
            ?: profiles
    }
    LaunchedEffect(profilesOrNull, selectedSubscriptionId) {
        val loaded = profilesOrNull ?: return@LaunchedEffect
        if (loaded.isEmpty()) selectedSubscriptionId = null
    }
    LaunchedEffect(subscriptionsOrNull, selectedSubscriptionId) {
        val loaded = subscriptionsOrNull ?: return@LaunchedEffect
        if (selectedSubscriptionId != null && loaded.none { it.id == selectedSubscriptionId }) {
            selectedSubscriptionId = null
        }
    }

    val clipboardManager = LocalClipboardManager.current

    LaunchedEffect(updateMessage) {
        val event = updateMessage ?: return@LaunchedEffect
        val msg = when (event) {
            UpdateMessage.SubscriptionAdded -> context.getString(R.string.subscriptions_added)
            is UpdateMessage.SubscriptionUpdated ->
                context.getString(R.string.subscriptions_updated, event.count)
            is UpdateMessage.SubscriptionSyncSummary ->
                context.getString(R.string.subscriptions_sync_summary, event.successes, event.total)
            is UpdateMessage.Error -> context.getString(event.resId)
        }
        viewModel.clearUpdateMessage()
        scope.launch { snackbarHostState.showSnackbar(msg) }
    }

    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.refreshEvents.collect { event ->
                val errRes = event.errorRes
                val isError = errRes != null
                val msg = if (errRes != null) {
                    context.getString(errRes)
                } else {
                    context.getString(R.string.subscriptions_updated, event.count ?: 0)
                }
                if (showManageSubscriptions && manageSubsSession == event.session) {
                    manageSubsFeedbackMessage = msg
                    manageSubsFeedbackIsError = isError
                } else if (showManageSubscriptions) {
                    // User closed and reopened into a newer session; show once dialog closes.
                    pendingOutsideSnackbar = msg
                } else {
                    scope.launch { snackbarHostState.showSnackbar(msg) }
                }
            }
        }
    }

    LaunchedEffect(showManageSubscriptions, pendingOutsideSnackbar) {
        val msg = pendingOutsideSnackbar ?: return@LaunchedEffect
        if (!showManageSubscriptions) {
            pendingOutsideSnackbar = null
            snackbarHostState.showSnackbar(msg)
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri == null) {
            exportTargetId = null
            return@rememberLauncherForActivityResult
        }
        val target = profiles.find { it.id == exportTargetId }
        if (target == null) {
            showErrorDialog = context.getString(R.string.profiles_export_target_missing)
            exportTargetId = null
            return@rememberLauncherForActivityResult
        }
        viewModel.exportProfileToFile(target, uri, context.contentResolver) { exportTargetId = null }
    }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val fileName = getFileNameFromUri(context, uri)
        viewModel.importProfileFromUri(
            uri = uri,
            resolver = context.contentResolver,
            defaultName = fileName,
            onSuccess = {
                selectedSubscriptionId = null
                scope.launch {
                    snackbarHostState.showSnackbar(
                        context.getString(R.string.profiles_json_imported_msg)
                    )
                }
            },
            onInvalid = {
                scope.launch {
                    snackbarHostState.showSnackbar(
                        context.getString(R.string.profiles_import_failed_general)
                    )
                }
            }
        )
    }

    val qrScanLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode != android.app.Activity.RESULT_OK) {
            scope.launch {
                snackbarHostState.showSnackbar(
                    context.getString(R.string.profiles_qr_scan_cancelled)
                )
            }
            return@rememberLauncherForActivityResult
        }
        val text = result.data?.getStringExtra(ScannerActivity.EXTRA_SCAN_RESULT)?.trim()
        if (text.isNullOrBlank()) {
            scope.launch {
                snackbarHostState.showSnackbar(
                    context.getString(R.string.profiles_qr_scan_no_code)
                )
            }
            return@rememberLauncherForActivityResult
        }
        val detectedUrl = ProfilesViewModel.extractWebUrl(text)
        if (!detectedUrl.isNullOrEmpty()) {
            viewModel.openAddSubscriptionDialog(initialUrl = detectedUrl)
            return@rememberLauncherForActivityResult
        }
        val imported = runCatching { GooseRelayProtocol.parseMultiple(text) }.getOrNull()
        if (imported.isNullOrEmpty()) {
            scope.launch {
                snackbarHostState.showSnackbar(
                    context.getString(R.string.profiles_invalid_link_msg)
                )
            }
            return@rememberLauncherForActivityResult
        }
        selectedSubscriptionId = null
        viewModel.addProfiles(imported)
        val message = if (imported.size == 1) {
            context.getString(R.string.profiles_import_deep_link_success, imported.first().name)
        } else {
            context.getString(R.string.profiles_imported_count_msg, imported.size)
        }
        scope.launch { snackbarHostState.showSnackbar(message) }
    }

    Scaffold(
        topBar = {
            MdvBackTopAppBar(
                title = stringResource(R.string.title_profiles),
                onBack = onBack,
                actions = {
                    if (subscriptions.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                manageSubsSession++
                                manageSubsFeedbackMessage = null
                                manageSubsFeedbackIsError = false
                                showManageSubscriptions = true
                            }
                        ) {
                            Icon(
                                Icons.Filled.FolderSpecial,
                                contentDescription = stringResource(R.string.subscriptions_manage)
                            )
                        }
                    }
                    if (isUpdating) {
                        val working = stringResource(R.string.a11y_working)
                        CircularProgressIndicator(
                            modifier = Modifier
                                .size(24.dp)
                                .padding(4.dp)
                                .semantics {
                                    contentDescription = working
                                    liveRegion = LiveRegionMode.Polite
                                },
                            strokeWidth = 2.dp,
                            color = MdvColor.Primary
                        )
                    } else if (subscriptions.isNotEmpty()) {
                        IconButton(onClick = { viewModel.refreshAllSubscriptions() }) {
                            Icon(
                                Icons.Filled.Sync,
                                contentDescription = stringResource(R.string.subscriptions_sync_all)
                            )
                        }
                    }
                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.action_add))
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.subscriptions_add)) },
                                leadingIcon = {
                                    Icon(Icons.Filled.CloudDownload, contentDescription = null)
                                },
                                onClick = {
                                    menuExpanded = false
                                    viewModel.openAddSubscriptionDialog()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.profiles_from_clipboard)) },
                                leadingIcon = {
                                    Icon(Icons.Filled.ContentPaste, contentDescription = null)
                                },
                                onClick = {
                                    menuExpanded = false
                                    val clip = clipboardManager.getText()?.text?.trim().orEmpty()
                                    initialImportText = clip
                                    importDialogSession++
                                    showImportProfilesDialog = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.profiles_add_qr)) },
                                leadingIcon = {
                                    Icon(Icons.Filled.QrCodeScanner, contentDescription = null)
                                },
                                onClick = {
                                    menuExpanded = false
                                    qrScanLauncher.launch(Intent(context, ScannerActivity::class.java))
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.profiles_from_json_file)) },
                                leadingIcon = {
                                    Icon(Icons.Filled.UploadFile, contentDescription = null)
                                },
                                onClick = {
                                    menuExpanded = false
                                    importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.profiles_add_manual)) },
                                leadingIcon = {
                                    Icon(Icons.Filled.Edit, contentDescription = null)
                                },
                                onClick = {
                                    menuExpanded = false
                                    editingId = null
                                    showEditor = true
                                }
                            )
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        if (profiles.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Filled.PersonAdd,
                        contentDescription = null,
                        tint = MdvColor.OnSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(MdvSpace.S3))
                    Text(stringResource(R.string.profiles_empty_title), style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(MdvSpace.S1))
                    Text(
                        stringResource(R.string.profiles_empty_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MdvColor.OnSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(MdvSpace.S2))
                    FilledTonalButton(
                        onClick = {
                            editingId = null
                            showEditor = true
                        }
                    ) {
                        Text(stringResource(R.string.profiles_create))
                    }
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize().padding(padding)) {
                if (subscriptions.isNotEmpty()) {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = MdvSpace.S3, vertical = MdvSpace.S2),
                        horizontalArrangement = Arrangement.spacedBy(MdvSpace.S2)
                    ) {
                        item(key = "all") {
                            MdvFilterChip(
                                selected = selectedSubscriptionId == null,
                                label = stringResource(R.string.subscriptions_all_filter),
                                onClick = { selectedSubscriptionId = null }
                            )
                        }
                        items(subscriptions, key = { it.id }) { subscription ->
                            val count = profiles.count { it.subscriptionId == subscription.id }
                            MdvFilterChip(
                                selected = selectedSubscriptionId == subscription.id,
                                label = "${subscription.name} ($count)",
                                onClick = {
                                    selectedSubscriptionId = if (selectedSubscriptionId == subscription.id) null else subscription.id
                                }
                            )
                        }
                    }
                }
                if (displayedProfiles.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            stringResource(R.string.subscriptions_empty_filtered),
                            color = MdvColor.OnSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = MdvSpace.S3)
                            .selectableGroup(),
                        verticalArrangement = Arrangement.spacedBy(MdvSpace.S2)
                    ) {
                        items(displayedProfiles, key = { it.id }) { profile ->
                            val cardContainer = if (profile.isSelected) {
                                MdvColor.PrimaryContainer.copy(alpha = 0.16f)
                            } else {
                                MdvColor.SurfaceHigh
                            }
                            Card(
                                onClick = { viewModel.selectProfile(profile.id) },
                                enabled = !isUpdating,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .semantics {
                                        selected = profile.isSelected
                                        role = Role.RadioButton
                                    },
                                colors = CardDefaults.cardColors(
                                    containerColor = cardContainer,
                                    contentColor = MdvColor.OnSurface,
                                    disabledContainerColor = cardContainer,
                                    disabledContentColor = MdvColor.OnSurface
                                )
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(MdvSpace.S3),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (profile.isSelected) {
                                        Icon(
                                            Icons.Filled.CheckCircle,
                                            contentDescription = null,
                                            tint = ConnectedGreen,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(profile.name)
                                        Text("${profile.socksHost}:${profile.socksPort}")
                                    }

                                    val profileLabel = profile.name.ifBlank { stringResource(R.string.profiles_dialog_new_title) }
                                    IconButton(
                                        onClick = { editingId = profile.id; showEditor = true },
                                        enabled = !isUpdating
                                    ) {
                                        Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.a11y_profile_edit, profileLabel))
                                    }

                                    var shareMenuExpanded by remember { mutableStateOf(false) }
                                    Box {
                                        IconButton(
                                            onClick = { shareMenuExpanded = true },
                                            enabled = !isUpdating
                                        ) {
                                            Icon(Icons.Filled.Share, contentDescription = stringResource(R.string.a11y_profile_share, profileLabel))
                                        }
                                        DropdownMenu(
                                            expanded = shareMenuExpanded,
                                            onDismissRequest = { shareMenuExpanded = false }
                                        ) {
                                            DropdownMenuItem(
                                                text = { Text(stringResource(R.string.profiles_to_clipboard)) },
                                                onClick = {
                                                    shareMenuExpanded = false
                                                    val json = ConfigGenerator.exportProfileJson(profile)
                                                    val base64 = Base64.encodeToString(json.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
                                                    val protocol = "goose-relay://$base64"
                                                    clipboardManager.setText(AnnotatedString(protocol))
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text(stringResource(R.string.profiles_to_json)) },
                                                onClick = {
                                                    shareMenuExpanded = false
                                                    exportTargetId = profile.id
                                                    exportLauncher.launch("goose_profile_${profile.name}.json")
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text(stringResource(R.string.profiles_share_qr)) },
                                                onClick = {
                                                    shareMenuExpanded = false
                                                    shareQrProfileId = profile.id
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text(stringResource(R.string.profiles_share_sheet)) },
                                                onClick = {
                                                    shareMenuExpanded = false
                                                    val json = ConfigGenerator.exportProfileJson(profile)
                                                    val base64 = Base64.encodeToString(json.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
                                                    val url = "goose-relay://$base64"
                                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                                        type = "text/plain"
                                                        putExtra(Intent.EXTRA_SUBJECT, profile.name)
                                                        putExtra(Intent.EXTRA_TEXT, url)
                                                    }
                                                    val chooser = Intent.createChooser(sendIntent, context.getString(R.string.profiles_share_title))
                                                    try {
                                                        context.startActivity(chooser)
                                                    } catch (_: ActivityNotFoundException) {
                                                        showErrorDialog = context.getString(R.string.profiles_import_failed_general)
                                                    }
                                                }
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = { pendingDeleteId = profile.id },
                                        enabled = !isUpdating
                                    ) {
                                        Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.a11y_profile_delete, profileLabel))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val dialogError = showErrorDialog
    if (dialogError != null) {
        AlertDialog(
            onDismissRequest = { showErrorDialog = null },
            confirmButton = {
                TextButton(onClick = { showErrorDialog = null }) {
                    Text(stringResource(R.string.action_ok))
                }
            },
            title = { Text(stringResource(R.string.common_notification)) },
            text = { Text(dialogError) }
        )
    }

    if (showEditor) {
        ProfileEditorDialog(
            profile = editing,
            onSave = {
                if (editing == null) {
                    viewModel.addProfile(it)
                    selectedSubscriptionId = null
                } else {
                    viewModel.updateProfile(it)
                }
                showEditor = false
                editingId = null
            },
            onDismiss = { showEditor = false; editingId = null }
        )
    }

    val shareQrProfile = profiles.find { it.id == shareQrProfileId }
    if (shareQrProfile != null) {
        ShareProfileDialog(
            profile = shareQrProfile,
            onShareError = {
                showErrorDialog = context.getString(R.string.profiles_import_failed_general)
            },
            onDismiss = { shareQrProfileId = null }
        )
    }

    if (showImportProfilesDialog) {
        key(importDialogSession) {
            ImportProfilesDialog(
                initialText = initialImportText,
                onImport = { imported ->
                    selectedSubscriptionId = null
                    viewModel.addProfiles(imported)
                    showImportProfilesDialog = false
                    initialImportText = ""
                    val message = if (imported.size == 1) {
                        context.getString(
                            R.string.profiles_import_deep_link_success,
                            imported.first().name
                        )
                    } else {
                        context.getString(R.string.profiles_imported_count_msg, imported.size)
                    }
                    scope.launch { snackbarHostState.showSnackbar(message) }
                },
                onSwitchToSubscription = { url ->
                    showImportProfilesDialog = false
                    initialImportText = ""
                    viewModel.openAddSubscriptionDialog(initialUrl = url)
                },
                onDismiss = {
                    showImportProfilesDialog = false
                    initialImportText = ""
                }
            )
        }
    }

    if (addSubscriptionState.visible) {
        AddSubscriptionDialog(
            state = addSubscriptionState,
            onNameChange = viewModel::onSubscriptionNameChange,
            onUrlChange = viewModel::onSubscriptionUrlChange,
            onSubmit = { viewModel.submitSubscription(context.getString(R.string.subscriptions_default_name)) },
            onDismiss = viewModel::dismissAddSubscriptionDialog
        )
    }

    if (showManageSubscriptions) {
        ManageSubscriptionsDialog(
            subscriptions = subscriptions,
            profileCounts = subscriptions.associate { sub ->
                sub.id to profiles.count { it.subscriptionId == sub.id }
            },
            isUpdating = isUpdating,
            feedbackMessage = manageSubsFeedbackMessage,
            feedbackIsError = manageSubsFeedbackIsError,
            onRefresh = { subId ->
                manageSubsFeedbackMessage = null
                manageSubsFeedbackIsError = false
                viewModel.refreshSubscription(subId, manageSubsSession)
            },
            onDelete = {
                showManageSubscriptions = false
                manageSubsSession++
                manageSubsFeedbackMessage = null
                manageSubsFeedbackIsError = false
                pendingSubscriptionDelete = it
            },
            onDismiss = {
                showManageSubscriptions = false
                manageSubsSession++
                manageSubsFeedbackMessage = null
                manageSubsFeedbackIsError = false
            }
        )
    }

    pendingSubscriptionDelete?.let { id ->
        val subscription = subscriptions.find { it.id == id }
        AlertDialog(
            onDismissRequest = { pendingSubscriptionDelete = null },
            title = { Text(stringResource(R.string.subscriptions_delete_confirm_title)) },
            text = {
                Text(
                    stringResource(
                        R.string.subscriptions_delete_confirm_message,
                        subscription?.name ?: stringResource(R.string.subscriptions_default_name)
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteSubscription(id)
                    pendingSubscriptionDelete = null
                }) { Text(stringResource(R.string.subscriptions_delete)) }
            },
            dismissButton = {
                TextButton(onClick = { pendingSubscriptionDelete = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    profilePendingDelete?.let { profile ->
        AlertDialog(
            onDismissRequest = { pendingDeleteId = null },
            title = { Text(stringResource(R.string.profiles_delete_confirm_title)) },
            text = {
                Text(
                    stringResource(
                        R.string.profiles_delete_confirm_message,
                        profile.name.ifBlank { stringResource(R.string.profiles_dialog_new_title) }
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteProfile(profile)
                        pendingDeleteId = null
                    }
                ) {
                    Text(stringResource(R.string.profiles_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteId = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileEditorDialog(
    profile: ProfileEntity?,
    onSave: (ProfileEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val contentTextStyle = LocalTextStyle.current.copy(
        textDirection = TextDirection.Ltr,
        textAlign = TextAlign.Left
    )
    var name by rememberSaveable { mutableStateOf(profile?.name ?: "Default") }
    var debugTiming by rememberSaveable { mutableStateOf(profile?.debugTiming ?: false) }
    var socksHost by rememberSaveable { mutableStateOf(profile?.socksHost ?: "127.0.0.1") }
    var socksPort by rememberSaveable { mutableStateOf((profile?.socksPort ?: 1080).toString()) }
    var socksUser by rememberSaveable { mutableStateOf(profile?.socksUser ?: "") }
    var socksPass by rememberSaveable { mutableStateOf(profile?.socksPass ?: "") }
    var googleHost by rememberSaveable { mutableStateOf(profile?.googleHost ?: "216.239.38.120") }
    var sniCsv by rememberSaveable { mutableStateOf(profile?.sniJson?.replace("[", "")?.replace("]", "")?.replace("\"", "") ?: "www.google.com, mail.google.com, accounts.google.com") }
    var scriptKeyEntries by rememberSaveable(
        saver = Saver<MutableState<List<ScriptKeyEntry>>, Any>(
            save = { scriptKeysToText(it.value) },
            restore = {
                val restored = (it as? String)?.let(::parseScriptKeysText).orEmpty()
                mutableStateOf(restored.ifEmpty { listOf(ScriptKeyEntry()) })
            }
        )
    ) { mutableStateOf(parseScriptKeysText(profile?.scriptKeysText ?: "").ifEmpty { listOf(ScriptKeyEntry()) }) }
    var tunnelKey by rememberSaveable { mutableStateOf(profile?.tunnelKey ?: "") }
    var coalesceStepMs by rememberSaveable { mutableStateOf((profile?.coalesceStepMs ?: 0).toString()) }
    var idleSlotsPerBucket by rememberSaveable { mutableStateOf((profile?.idleSlotsPerBucket ?: 2).toString()) }
    var showErrorDialog by rememberSaveable { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = {
                val error = when {
                    scriptKeyEntries.none { it.id.isNotBlank() } -> context.getString(R.string.profiles_validation_script_keys_required)
                    tunnelKey.isBlank() -> context.getString(R.string.profiles_validation_tunnel_key_required)
                    (socksUser.isBlank()) != (socksPass.isBlank()) -> context.getString(R.string.profiles_validation_auth_mismatch)
                    else -> null
                }
                if (error != null) {
                    showErrorDialog = error
                    return@Button
                }
                val sniJson = sniCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }
                    .joinToString(prefix = "[\"", postfix = "\"]", separator = "\",\"")
                
                val scriptKeysForSave = scriptKeysToText(scriptKeyEntries)
                onSave(
                    ProfileEntity(
                        id = profile?.id ?: 0,
                        name = name,
                        debugTiming = debugTiming,
                        socksHost = socksHost,
                        socksPort = socksPort.toIntOrNull()?.coerceIn(1, 65535) ?: 1080,
                        socksUser = socksUser,
                        socksPass = socksPass,
                        googleHost = googleHost,
                        sniJson = sniJson,
                        scriptKeysText = scriptKeysForSave,
                        tunnelKey = tunnelKey,
                        coalesceStepMs = coalesceStepMs.toIntOrNull() ?: 0,
                        idleSlotsPerBucket = idleSlotsPerBucket.toIntOrNull()?.coerceIn(1, 3) ?: 2,
                        subscriptionId = profile?.subscriptionId,
                        isSelected = profile?.isSelected ?: false,
                        createdAt = profile?.createdAt ?: System.currentTimeMillis()
                    )
                )
            }) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
        title = { Text(stringResource(if (profile == null) R.string.profiles_dialog_new_title else R.string.profiles_dialog_edit_title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(MdvSpace.S2)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(stringResource(R.string.profiles_name)) })
                Row(
                    Modifier
                        .fillMaxWidth()
                        .toggleable(
                            value = debugTiming,
                            role = Role.Switch,
                            onValueChange = { debugTiming = it }
                        ),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(stringResource(R.string.settings_debug_timing))
                    Switch(checked = debugTiming, onCheckedChange = null)
                }
                var socksHostExpanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = socksHostExpanded,
                    onExpandedChange = { socksHostExpanded = it }
                ) {
                    OutlinedTextField(
                        value = socksHost,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.settings_socks_host)) },
                        textStyle = contentTextStyle,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = socksHostExpanded) },
                        modifier = Modifier.menuAnchor(type = MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = socksHostExpanded,
                        onDismissRequest = { socksHostExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.profiles_host_localhost)) },
                            onClick = { socksHost = "127.0.0.1"; socksHostExpanded = false }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.profiles_host_all_interfaces)) },
                            onClick = { socksHost = "0.0.0.0"; socksHostExpanded = false }
                        )
                    }
                }
                OutlinedTextField(value = socksPort, onValueChange = { socksPort = it.filter(Char::isDigit) }, label = { Text(stringResource(R.string.settings_socks_port)) }, textStyle = contentTextStyle)
                OutlinedTextField(value = socksUser, onValueChange = { socksUser = it }, label = { Text(stringResource(R.string.settings_socks_user)) }, textStyle = contentTextStyle)
                OutlinedTextField(value = socksPass, onValueChange = { socksPass = it }, label = { Text(stringResource(R.string.settings_socks_pass)) }, textStyle = contentTextStyle)
                OutlinedTextField(value = googleHost, onValueChange = { googleHost = it }, label = { Text(stringResource(R.string.settings_google_host)) }, textStyle = contentTextStyle)
                OutlinedTextField(value = sniCsv, onValueChange = { sniCsv = it }, label = { Text(stringResource(R.string.settings_sni)) }, textStyle = contentTextStyle)
                ScriptKeysEditor(
                    entries = scriptKeyEntries,
                    onEntriesChanged = { scriptKeyEntries = it },
                    contentTextStyle = contentTextStyle
                )
                OutlinedTextField(value = tunnelKey, onValueChange = { tunnelKey = it }, label = { Text(stringResource(R.string.settings_tunnel_key)) }, textStyle = contentTextStyle)
                OutlinedTextField(value = coalesceStepMs, onValueChange = { coalesceStepMs = it.filter(Char::isDigit) }, label = { Text(stringResource(R.string.profiles_coalesce_step)) }, textStyle = contentTextStyle, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = idleSlotsPerBucket, onValueChange = { idleSlotsPerBucket = it.filter(Char::isDigit) }, label = { Text(stringResource(R.string.profiles_idle_slots)) }, textStyle = contentTextStyle, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(2.dp))
            }
        }
    )

    val dialogError = showErrorDialog
    if (dialogError != null) {
        AlertDialog(
            onDismissRequest = { showErrorDialog = null },
            confirmButton = {
                TextButton(onClick = { showErrorDialog = null }) {
                    Text(stringResource(R.string.action_ok))
                }
            },
            title = { Text(stringResource(R.string.common_error)) },
            text = { Text(dialogError) }
        )
    }
}

@Composable
private fun ScriptKeysEditor(
    entries: List<ScriptKeyEntry>,
    onEntriesChanged: (List<ScriptKeyEntry>) -> Unit,
    modifier: Modifier = Modifier,
    contentTextStyle: androidx.compose.ui.text.TextStyle = LocalTextStyle.current
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(MdvSpace.S2)
    ) {
        Text(
            stringResource(R.string.profiles_script_keys_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MdvColor.OnSurfaceVariant
        )

        entries.forEachIndexed { index, entry ->
            MdvCardLow(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(MdvSpace.S1),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        OutlinedTextField(
                            value = entry.id,
                            onValueChange = { newId ->
                                val newEntries = entries.toMutableList()
                                newEntries[index] = entry.copy(id = newId)
                                onEntriesChanged(newEntries)
                            },
                            label = { Text(stringResource(R.string.profiles_deployment_id)) },
                            textStyle = contentTextStyle,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = entry.account,
                            onValueChange = { newAccount ->
                                val newEntries = entries.toMutableList()
                                newEntries[index] = entry.copy(account = newAccount)
                                onEntriesChanged(newEntries)
                            },
                            label = { Text(stringResource(R.string.profiles_account)) },
                            textStyle = contentTextStyle,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                    val keyLabel = entry.account.ifBlank { (index + 1).toString() }
                    IconButton(
                        onClick = {
                            val newEntries = entries.toMutableList()
                            newEntries.removeAt(index)
                            onEntriesChanged(newEntries)
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = stringResource(R.string.a11y_delete_script_key, keyLabel),
                            tint = MdvColor.Error
                        )
                    }
                }
            }
        }

        OutlinedButton(
            onClick = {
                val newEntries = entries.toMutableList()
                newEntries.add(ScriptKeyEntry())
                onEntriesChanged(newEntries)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.profiles_add_script_key))
        }
    }
}

@Composable
private fun ImportProfilesDialog(
    initialText: String,
    onImport: (List<ProfileEntity>) -> Unit,
    onSwitchToSubscription: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var rawText by rememberSaveable { mutableStateOf(initialText) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var detectedSubscriptionUrl by rememberSaveable { mutableStateOf<String?>(null) }

    val dialogQrScanner = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val scanned = result.data?.getStringExtra(ScannerActivity.EXTRA_SCAN_RESULT)?.trim()
            if (!scanned.isNullOrBlank()) {
                rawText = if (rawText.isBlank()) scanned else "$rawText\n$scanned"
                errorMessage = null
                detectedSubscriptionUrl = null
            } else {
                errorMessage = context.getString(R.string.profiles_qr_scan_no_code)
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.profiles_import_dialog_title)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(MdvSpace.S2)
            ) {
                OutlinedTextField(
                    value = rawText,
                    onValueChange = {
                        rawText = it
                        errorMessage = null
                        detectedSubscriptionUrl = null
                    },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.profiles_import_dialog_hint),
                            style = LocalTextStyle.current.copy(
                                textDirection = TextDirection.ContentOrRtl
                            )
                        )
                    },
                    trailingIcon = if (rawText.isNotEmpty()) {
                        {
                            IconButton(
                                onClick = {
                                    rawText = ""
                                    errorMessage = null
                                    detectedSubscriptionUrl = null
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Clear,
                                    contentDescription = stringResource(R.string.profiles_clear_input_cd)
                                )
                            }
                        }
                    } else {
                        null
                    },
                    isError = errorMessage != null,
                    textStyle = LocalTextStyle.current.copy(
                        textDirection = TextDirection.Ltr,
                        textAlign = TextAlign.Start
                    ),
                    maxLines = 8,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                )
                errorMessage?.let { msg ->
                    Text(
                        text = msg,
                        color = MdvColor.Error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                    )
                }
                detectedSubscriptionUrl?.let { url ->
                    FilledTonalButton(
                        onClick = { onSwitchToSubscription(url) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CloudDownload,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(MdvSpace.S2))
                        Text(stringResource(R.string.profiles_import_switch_to_subscription_btn))
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(MdvSpace.S2)
                ) {
                    OutlinedButton(
                        onClick = {
                            val clip = clipboardManager.getText()?.text?.trim().orEmpty()
                            if (clip.isNotBlank()) {
                                rawText = if (rawText.isBlank()) clip else "$rawText\n$clip"
                                errorMessage = null
                                detectedSubscriptionUrl = null
                            } else {
                                errorMessage = context.getString(R.string.profiles_clipboard_empty_msg)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentPaste,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(MdvSpace.S1))
                        Text(
                            text = stringResource(R.string.profiles_import_dialog_paste),
                            style = MaterialTheme.typography.labelSmall.copy(
                                textDirection = TextDirection.ContentOrRtl
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            dialogQrScanner.launch(Intent(context, ScannerActivity::class.java))
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.QrCodeScanner,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(MdvSpace.S1))
                        Text(
                            text = stringResource(R.string.profiles_import_dialog_scan_qr),
                            style = MaterialTheme.typography.labelSmall.copy(
                                textDirection = TextDirection.ContentOrRtl
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (rawText.isBlank()) {
                        errorMessage = context.getString(R.string.profiles_invalid_link_msg)
                        detectedSubscriptionUrl = null
                        return@Button
                    }
                    val subUrl = ProfilesViewModel.extractWebUrl(rawText)
                    if (!subUrl.isNullOrEmpty()) {
                        errorMessage = context.getString(R.string.profiles_import_is_subscription_error)
                        detectedSubscriptionUrl = subUrl
                        return@Button
                    }
                    runCatching { GooseRelayProtocol.parseMultiple(rawText) }
                        .onSuccess { onImport(it) }
                        .onFailure {
                            errorMessage = it.message ?: context.getString(R.string.profiles_invalid_link_msg)
                            detectedSubscriptionUrl = null
                        }
                }
            ) {
                Text(stringResource(R.string.btn_import))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

@Composable
private fun QrShareDialog(
    title: String,
    url: String,
    qrContentDescription: String,
    clipboardLabel: String,
    subtitle: String? = null,
    onShare: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val qrBitmap by produceState<Bitmap?>(initialValue = null, url) {
        value = withContext(Dispatchers.Default) {
            runCatching { QrCodeUtil.encodeAsBitmap(url, sizePx = 800) }.getOrNull()
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(MdvSpace.S2)
            ) {
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (qrBitmap != null) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(200.dp)
                                .clip(RoundedCornerShape(MdvRadius.Lg))
                                .background(MdvColor.QrBackground)
                                .padding(MdvSpace.S2),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                bitmap = qrBitmap!!.asImageBitmap(),
                                contentDescription = qrContentDescription,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    OutlinedTextField(
                        value = url,
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        maxLines = 4,
                        textStyle = LocalTextStyle.current.copy(
                            textDirection = TextDirection.Ltr,
                            textAlign = TextAlign.Start
                        )
                    )
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(MdvSpace.S2)) {
                TextButton(
                    onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        cm?.setPrimaryClip(ClipData.newPlainText(clipboardLabel, url))
                        Toast.makeText(
                            context,
                            context.getString(R.string.profiles_share_copied),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                ) {
                    Text(stringResource(R.string.btn_copy))
                }
                if (onShare != null) {
                    Button(onClick = onShare) {
                        Text(stringResource(R.string.action_share))
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(if (onShare != null) R.string.action_cancel else R.string.action_close))
            }
        }
    )
}

@Composable
private fun ShareProfileDialog(
    profile: ProfileEntity,
    onShareError: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val shareUrl = remember(profile) {
        val json = ConfigGenerator.exportProfileJson(profile)
        val base64 = Base64.encodeToString(json.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
        "goose-relay://$base64"
    }
    QrShareDialog(
        title = stringResource(R.string.profiles_share_title),
        url = shareUrl,
        subtitle = profile.name,
        qrContentDescription = stringResource(R.string.profiles_share_qr_cd),
        clipboardLabel = profile.name,
        onShare = {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, profile.name)
                putExtra(Intent.EXTRA_TEXT, shareUrl)
            }
            val chooser = Intent.createChooser(sendIntent, context.getString(R.string.profiles_share_title))
            try {
                context.startActivity(chooser)
            } catch (_: ActivityNotFoundException) {
                onShareError()
            }
        },
        onDismiss = onDismiss
    )
}

@Composable
private fun SubscriptionQrDialog(
    subscription: SubscriptionEntity,
    onDismiss: () -> Unit
) {
    val subLabel = subscription.name.ifBlank { stringResource(R.string.subscriptions_default_name) }
    QrShareDialog(
        title = stringResource(R.string.subscriptions_share_qr),
        url = subscription.url,
        subtitle = subLabel,
        qrContentDescription = stringResource(R.string.a11y_subscription_share_qr, subLabel),
        clipboardLabel = subLabel,
        onDismiss = onDismiss
    )
}

@Composable
private fun AddSubscriptionDialog(
    state: ProfilesViewModel.AddSubscriptionState,
    onNameChange: (String) -> Unit,
    onUrlChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val working = stringResource(R.string.a11y_working)
    val subQrLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val scanned = result.data?.getStringExtra(ScannerActivity.EXTRA_SCAN_RESULT)?.trim()
            if (!scanned.isNullOrBlank()) {
                onUrlChange(ProfilesViewModel.extractWebUrl(scanned) ?: scanned)
            }
        }
    }
    AlertDialog(
        onDismissRequest = { if (!state.submitting) onDismiss() },
        title = { Text(stringResource(R.string.subscriptions_add)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(MdvSpace.S2)) {
                OutlinedTextField(
                    value = state.name,
                    onValueChange = onNameChange,
                    label = { Text(stringResource(R.string.subscriptions_name_hint)) },
                    placeholder = { Text(stringResource(R.string.subscriptions_name_placeholder)) },
                    enabled = !state.submitting,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = state.url,
                    onValueChange = onUrlChange,
                    label = { Text(stringResource(R.string.subscriptions_url_hint)) },
                    placeholder = { Text(stringResource(R.string.subscriptions_url_placeholder)) },
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                subQrLauncher.launch(Intent(context, ScannerActivity::class.java))
                            },
                            enabled = !state.submitting
                        ) {
                            Icon(
                                imageVector = Icons.Filled.QrCodeScanner,
                                contentDescription = stringResource(R.string.subscriptions_scan_qr)
                            )
                        }
                    },
                    isError = state.errorRes != null,
                    enabled = !state.submitting,
                    textStyle = LocalTextStyle.current.copy(
                        textDirection = TextDirection.Ltr,
                        textAlign = TextAlign.Left
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                state.errorRes?.let {
                    Text(
                        stringResource(it),
                        color = MdvColor.Error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                    )
                }
                if (state.submitting) {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = MdvSpace.S2)
                            .semantics {
                                contentDescription = working
                                liveRegion = LiveRegionMode.Polite
                            }
                    )
                }
            }
        },
        confirmButton = {
            MdvPrimaryActionButton(
                text = stringResource(R.string.btn_import),
                enabled = state.url.isNotBlank() && !state.submitting,
                onClick = onSubmit
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !state.submitting) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

@Composable
private fun DialogFeedbackBanner(
    message: String,
    isError: Boolean,
    modifier: Modifier = Modifier
) {
    val containerColor = if (isError) MdvColor.ErrorContainer else MdvColor.InfoContainer
    val tint = if (isError) MdvColor.Error else MdvColor.Info
    val icon = if (isError) Icons.Filled.ErrorOutline else Icons.Filled.CheckCircle
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(MdvRadius.Md))
            .background(containerColor)
            .padding(horizontal = MdvSpace.S3, vertical = MdvSpace.S2)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MdvSpace.S2)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = message,
            style = MaterialTheme.typography.labelMedium,
            color = MdvColor.OnSurface
        )
    }
}

@Composable
private fun ManageSubscriptionsDialog(
    subscriptions: List<SubscriptionEntity>,
    profileCounts: Map<Long, Int>,
    isUpdating: Boolean,
    feedbackMessage: String? = null,
    feedbackIsError: Boolean = false,
    onRefresh: (Long) -> Unit,
    onDelete: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val working = stringResource(R.string.a11y_working)
    val dateFormatter = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()) }
    var sharingSub by remember { mutableStateOf<SubscriptionEntity?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.subscriptions_manage)) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (isUpdating) {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = MdvSpace.S2)
                            .semantics {
                                contentDescription = working
                                liveRegion = LiveRegionMode.Polite
                            }
                    )
                }
                feedbackMessage?.let { msg ->
                    DialogFeedbackBanner(
                        message = msg,
                        isError = feedbackIsError,
                        modifier = Modifier.padding(bottom = MdvSpace.S2)
                    )
                }
                if (subscriptions.isEmpty()) {
                    Text(stringResource(R.string.subscriptions_empty))
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 400.dp),
                        verticalArrangement = Arrangement.spacedBy(MdvSpace.S2)
                    ) {
                        items(subscriptions, key = { it.id }) { subscription ->
                            val subLabel = subscription.name.ifBlank {
                                stringResource(R.string.subscriptions_default_name)
                            }
                            val formattedDate = if (subscription.lastUpdated > 0L) {
                                dateFormatter.format(Date(subscription.lastUpdated))
                            } else {
                                "-"
                            }
                            MdvCardLow(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(MdvSpace.S2),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .semantics(mergeDescendants = true) {}
                                    ) {
                                        Text(
                                            text = subLabel,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = subscription.url,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                textDirection = TextDirection.Ltr,
                                                textAlign = TextAlign.Start
                                            ),
                                            color = MdvColor.OnSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = stringResource(
                                                R.string.subscriptions_last_updated,
                                                formattedDate
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MdvColor.OnSurfaceVariant
                                        )
                                        Text(
                                            text = stringResource(
                                                R.string.subscriptions_profile_count,
                                                profileCounts[subscription.id] ?: 0
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MdvColor.OnSurfaceVariant
                                        )
                                    }
                                    IconButton(
                                        onClick = { sharingSub = subscription },
                                        enabled = !isUpdating
                                    ) {
                                        Icon(
                                            Icons.Filled.QrCode2,
                                            contentDescription = stringResource(
                                                R.string.a11y_subscription_share_qr,
                                                subLabel
                                            )
                                        )
                                    }
                                    IconButton(
                                        onClick = { onRefresh(subscription.id) },
                                        enabled = !isUpdating
                                    ) {
                                        Icon(
                                            Icons.Filled.Sync,
                                            contentDescription = stringResource(
                                                R.string.a11y_subscription_refresh,
                                                subLabel
                                            )
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDelete(subscription.id) },
                                        enabled = !isUpdating
                                    ) {
                                        Icon(
                                            Icons.Filled.Delete,
                                            contentDescription = stringResource(
                                                R.string.a11y_profile_delete,
                                                subLabel
                                            ),
                                            tint = MdvColor.Error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_close))
            }
        }
    )

    sharingSub?.let { sub ->
        SubscriptionQrDialog(
            subscription = sub,
            onDismiss = { sharingSub = null }
        )
    }
}
