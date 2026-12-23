package com.gooserelay.gooserelayvpn.ui.settings

import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.Saver
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gooserelay.gooserelayvpn.R
import com.gooserelay.gooserelayvpn.ui.components.mdv.cards.MdvCardHigh
import com.gooserelay.gooserelayvpn.ui.components.mdv.cards.MdvCardLow
import com.gooserelay.gooserelayvpn.ui.components.mdv.controls.MdvFilterChip
import com.gooserelay.gooserelayvpn.ui.components.mdv.controls.MdvTopAppBar
import com.gooserelay.gooserelayvpn.ui.theme.MdvColor
import com.gooserelay.gooserelayvpn.ui.theme.MdvRadius
import com.gooserelay.gooserelayvpn.ui.theme.MdvSpace
import com.gooserelay.gooserelayvpn.util.GlobalSettings
import com.gooserelay.gooserelayvpn.util.SplitTunnelMode
import com.gooserelay.gooserelayvpn.util.parseImportedSettings
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.layout.height
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.runtime.LaunchedEffect

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobalSettingsScreen(vm: GlobalSettingsViewModel = viewModel()) {
    val context = LocalContext.current
    val contentTextStyle = LocalTextStyle.current.copy(
        textDirection = TextDirection.Ltr,
        textAlign = TextAlign.Left
    )
    val current by vm.settings.collectAsState()
    val installedApps by vm.installedApps.collectAsState()
    var draft by remember(current) { mutableStateOf(current) }
    var sharingSocksPortText by remember(current.internetSharingSocksPort) {
        mutableStateOf(current.internetSharingSocksPort.toString())
    }
    var sharingHttpPortText by remember(current.internetSharingHttpPort) {
        mutableStateOf(current.internetSharingHttpPort.toString())
    }
    var modeExpanded by remember(current) { mutableStateOf(false) }
    var showAppPicker by rememberSaveable(current) { mutableStateOf(false) }
    var availableQuery by rememberSaveable(current) { mutableStateOf("") }
    var selectedQuery by rememberSaveable(current) { mutableStateOf("") }
    var activeTab by rememberSaveable(current) { mutableStateOf("AVAILABLE") }
    var draftAppSelection by rememberSaveable(
        current,
        saver = Saver<MutableState<MutableSet<String>>, Any>(
            save = { it.value.toList() },
            restore = {
                val restored = (it as? List<*>)?.filterIsInstance<String>().orEmpty().toMutableSet()
                mutableStateOf(restored)
            }
        )
    ) { mutableStateOf(parseCsv(current.splitPackagesCsv).toMutableSet()) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current
    val showMessage: (String) -> Unit = { message ->
        keyboardController?.hide()
        scope.launch { snackbarHostState.showSnackbar(message) }
    }
    val socksPortValue = sharingSocksPortText.toIntOrNull()
    val httpPortValue = sharingHttpPortText.toIntOrNull()
    val socksPortMissing = sharingSocksPortText.isBlank()
    val httpPortMissing = sharingHttpPortText.isBlank()
    val socksPortRequiresRoot = socksPortValue != null && socksPortValue in 1..1024
    val httpPortRequiresRoot = httpPortValue != null && httpPortValue in 1..1024
    val sharingPortsEqual = sharingPortCollision(socksPortValue, httpPortValue, draft.internetSharingEnabled)
    val splitPackagesCount by remember(draft.splitPackagesCsv) {
        derivedStateOf { parseCsv(draft.splitPackagesCsv).size }
    }
    val clipboardManager = LocalClipboardManager.current
    val gson = remember { com.google.gson.Gson() }
    var menuExpanded by remember { mutableStateOf(false) }

    val flushAutosave = {
        val normalized = normalize(draft)
        if (normalized != current) {
            vm.save(normalized)
        }
    }
    val currentFlushAutosave by rememberUpdatedState(flushAutosave)

    LaunchedEffect(draft) {
        flushAutosave()
    }

    DisposableEffect(Unit) {
        onDispose {
            currentFlushAutosave()
        }
    }

    Scaffold(
        containerColor = MdvColor.Background,
        topBar = {
            MdvTopAppBar(
                title = stringResource(R.string.settings_title),
                actions = {
                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(imageVector = Icons.Filled.MoreVert, contentDescription = stringResource(R.string.action_more))
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.global_export_clipboard)) },
                                onClick = {
                                    menuExpanded = false
                                    // ponytail: never export credentials. AGENTS.md forbids
                                    // leaking socksUser/socksPass/tunnelKey/scriptKeysText; the
                                    // sharing creds are in the same class — strip before serialize.
                                    val redacted = draft.copy(
                                        internetSharingUser = "",
                                        internetSharingPass = ""
                                    )
                                    val json = gson.toJson(redacted)
                                    clipboardManager.setText(AnnotatedString(json))
                                    showMessage(context.getString(R.string.global_settings_copied_msg))
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.global_import_clipboard)) },
                                onClick = {
                                    menuExpanded = false
                                    val text = clipboardManager.getText()?.text
                                    if (!text.isNullOrBlank()) {
                                        val imported = parseImportedSettings(text)
                                        if (imported != null) {
                                            draft = imported
                                            showMessage(context.getString(R.string.global_settings_imported_msg))
                                        } else {
                                            showMessage(context.getString(R.string.global_settings_parse_failed_msg))
                                        }
                                    } else {
                                        showMessage(context.getString(R.string.global_clipboard_empty_msg))
                                    }
                                }
                            )
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            val maxContentWidth = when {
                maxWidth >= 1200.dp -> 980.dp
                maxWidth >= 840.dp -> 840.dp
                else -> Dp.Unspecified
            }

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = maxContentWidth),
                    contentPadding = PaddingValues(MdvSpace.S4),
                    verticalArrangement = Arrangement.spacedBy(MdvSpace.S3)
                ) {
                    item { LanguagePickerCard() }
                    item {
                        MdvCardHigh(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(MdvSpace.S3), verticalArrangement = Arrangement.spacedBy(MdvSpace.S3)) {
                        ExposedDropdownMenuBox(
                            expanded = modeExpanded,
                            onExpandedChange = { modeExpanded = !modeExpanded }
                        ) {
                            OutlinedTextField(
                                value = draft.connectionMode,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text(stringResource(R.string.global_connection_mode)) },
                                textStyle = contentTextStyle,
                                supportingText = { Text(stringResource(R.string.global_connection_mode_help)) },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.ArrowDropDown,
                                        contentDescription = null
                                    )
                                },
                                modifier = Modifier.menuAnchor(type = MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                            )
                            DropdownMenu(expanded = modeExpanded, onDismissRequest = { modeExpanded = false }) {
                                listOf("VPN", "PROXY").forEach { mode ->
                                    DropdownMenuItem(
                                        text = { Text(mode) },
                                        onClick = {
                                            draft = draft.copy(connectionMode = mode)
                                            modeExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        RowSwitch(
                            title = stringResource(R.string.global_split_tunneling),
                            checked = draft.splitTunnelingEnabled,
                            onChecked = { draft = draft.copy(splitTunnelingEnabled = it) }
                        )

                        if (draft.splitTunnelingEnabled) {
                            SingleChoiceSegmentedButtonRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = MdvSpace.S3)
                            ) {
                                SegmentedButton(
                                    selected = draft.splitTunnelMode == SplitTunnelMode.INCLUDE,
                                    onClick = { draft = draft.copy(splitTunnelMode = SplitTunnelMode.INCLUDE) },
                                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                                    icon = {},
                                    colors = SegmentedButtonDefaults.colors(
                                        activeContainerColor = MdvColor.PrimaryContainer.copy(alpha = 0.22f),
                                        activeContentColor = MdvColor.Primary,
                                        inactiveContainerColor = MdvColor.SurfaceHigh,
                                        inactiveContentColor = MdvColor.OnSurfaceVariant
                                    ),
                                    label = {
                                        Text(
                                            text = stringResource(R.string.split_tunnel_mode_include),
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                )
                                SegmentedButton(
                                    selected = draft.splitTunnelMode == SplitTunnelMode.EXCLUDE,
                                    onClick = { draft = draft.copy(splitTunnelMode = SplitTunnelMode.EXCLUDE) },
                                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                                    icon = {},
                                    colors = SegmentedButtonDefaults.colors(
                                        activeContainerColor = MdvColor.PrimaryContainer.copy(alpha = 0.22f),
                                        activeContentColor = MdvColor.Primary,
                                        inactiveContainerColor = MdvColor.SurfaceHigh,
                                        inactiveContentColor = MdvColor.OnSurfaceVariant
                                    ),
                                    label = {
                                        Text(
                                            text = stringResource(R.string.split_tunnel_mode_exclude),
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                )
                            }
                            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(MdvSpace.S2))
                            MdvCardLow(
                                onClick = {
                                    draftAppSelection = parseCsv(draft.splitPackagesCsv).toMutableSet()
                                    availableQuery = ""
                                    selectedQuery = ""
                                    activeTab = "AVAILABLE"
                                    vm.loadInstalledAppsIfNeeded()
                                    showAppPicker = true
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(MdvSpace.S3)) {
                                    Text(stringResource(R.string.split_tunnel_apps_title))
                                    Text(
                                        stringResource(R.string.split_tunnel_apps_selected_count, splitPackagesCount),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MdvColor.OnSurfaceVariant
                                    )
                                    if (draft.splitTunnelingEnabled && splitPackagesCount == 0) {
                                        Text(
                                            stringResource(R.string.split_tunnel_empty_apps_warning),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MdvColor.Error,
                                            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                                        )
                                    }
                                }
                            }
                        }

                        androidx.compose.material3.HorizontalDivider(
                            modifier = Modifier.padding(vertical = MdvSpace.S1),
                            color = MdvColor.OutlineVariant.copy(alpha = 0.5f)
                        )
                        RowSwitch(
                            title = stringResource(R.string.global_notification_speed),
                            subtitle = stringResource(R.string.global_notification_speed_desc),
                            checked = draft.notificationSpeedEnabled,
                            onChecked = { draft = draft.copy(notificationSpeedEnabled = it) }
                        )
                    }
                }
            }
            item {
                MdvCardHigh(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(MdvSpace.S3),
                        verticalArrangement = Arrangement.spacedBy(MdvSpace.S3)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .toggleable(
                                    value = draft.internetSharingEnabled,
                                    role = Role.Switch,
                                    onValueChange = { draft = draft.copy(internetSharingEnabled = it) }
                                ),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(stringResource(R.string.global_sharing_internet), style = MaterialTheme.typography.titleMedium)
                            Switch(
                                checked = draft.internetSharingEnabled,
                                onCheckedChange = null
                            )
                        }

                        if (draft.internetSharingEnabled) {
                            var localIp by remember { mutableStateOf(getSystemLocalIp()) }
                            LaunchedEffect(Unit) { localIp = withContext(Dispatchers.IO) { getSystemLocalIp() } }

                            val ip = localIp
                            if (ip != null) {
                                Text(
                                    stringResource(R.string.global_local_ip, ip),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = MdvColor.PrimaryContainer
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(MdvSpace.S2)
                            ) {
                                OutlinedTextField(
                                    value = sharingSocksPortText,
                                    onValueChange = {
                                        if (it.any { ch -> !ch.isDigit() } || it.length > 5) {
                                            return@OutlinedTextField
                                        }
                                        sharingSocksPortText = it
                                        val port = it.toIntOrNull()
                                        if (port != null && port in 1025..65535) {
                                            draft = draft.copy(internetSharingSocksPort = port)
                                        }
                                    },
                                    label = { Text(stringResource(R.string.global_socks5_port)) },
                                    isError = socksPortMissing || socksPortRequiresRoot || sharingPortsEqual,
                                    supportingText = {
                                        when {
                                            sharingPortsEqual -> Text(stringResource(R.string.global_sharing_ports_equal), color = MaterialTheme.colorScheme.error)
                                            socksPortMissing -> Text(stringResource(R.string.global_socks5_port_required))
                                            socksPortRequiresRoot -> Text(stringResource(R.string.global_port_root_warning))
                                        }
                                    },
                                    textStyle = contentTextStyle,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = sharingHttpPortText,
                                    onValueChange = {
                                        if (it.any { ch -> !ch.isDigit() } || it.length > 5) {
                                            return@OutlinedTextField
                                        }
                                        sharingHttpPortText = it
                                        val port = it.toIntOrNull()
                                        if (port != null && port in 1025..65535) {
                                            draft = draft.copy(internetSharingHttpPort = port)
                                        }
                                    },
                                    label = { Text(stringResource(R.string.global_http_port)) },
                                    isError = httpPortMissing || httpPortRequiresRoot || sharingPortsEqual,
                                    supportingText = {
                                        when {
                                            sharingPortsEqual -> Text(stringResource(R.string.global_sharing_ports_equal), color = MaterialTheme.colorScheme.error)
                                            httpPortMissing -> Text(stringResource(R.string.global_http_port_required))
                                            httpPortRequiresRoot -> Text(stringResource(R.string.global_port_root_warning))
                                        }
                                    },
                                    textStyle = contentTextStyle,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            val userBlank = draft.internetSharingUser.isBlank()
                            val passBlank = draft.internetSharingPass.isBlank()
                            val mismatch = userBlank xor passBlank

                            OutlinedTextField(
                                value = draft.internetSharingUser,
                                onValueChange = { draft = draft.copy(internetSharingUser = it) },
                                label = { Text(stringResource(R.string.global_username)) },
                                textStyle = contentTextStyle,
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                                isError = mismatch && userBlank,
                                supportingText = {
                                    if (mismatch && userBlank) {
                                        Text(stringResource(R.string.global_username_missing), color = MaterialTheme.colorScheme.error)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = draft.internetSharingPass,
                                onValueChange = { draft = draft.copy(internetSharingPass = it) },
                                label = { Text(stringResource(R.string.global_password)) },
                                textStyle = contentTextStyle,
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                isError = mismatch && passBlank,
                                supportingText = {
                                    if (mismatch && passBlank) {
                                        Text(stringResource(R.string.global_password_missing), color = MaterialTheme.colorScheme.error)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            )

                            if (mismatch) {
                                Text(
                                    stringResource(R.string.global_auth_mismatch),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                                )
                            } else {
                                Text(
                                    stringResource(R.string.global_sharing_help),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MdvColor.OnSurfaceVariant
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

    if (showAppPicker) {
        val selectedApps by remember(installedApps, draftAppSelection) {
            derivedStateOf { installedApps.filter { draftAppSelection.contains(it.packageName) } }
        }
        val availableApps by remember(installedApps, draftAppSelection) {
            derivedStateOf { installedApps.filterNot { draftAppSelection.contains(it.packageName) } }
        }

        val selectedFiltered by remember(selectedApps, selectedQuery) {
            derivedStateOf {
                val q = selectedQuery.trim().lowercase()
                selectedApps.filter {
                    q.isEmpty() ||
                        it.label.lowercase().contains(q) ||
                        it.packageName.lowercase().contains(q)
                }.sortedWith(compareBy({ it.label.lowercase() }, { it.packageName }))
            }
        }

        val availableFiltered by remember(availableApps, availableQuery) {
            derivedStateOf {
                val q = availableQuery.trim().lowercase()
                availableApps.filter {
                    q.isEmpty() ||
                        it.label.lowercase().contains(q) ||
                        it.packageName.lowercase().contains(q)
                }.sortedWith(compareBy({ it.label.lowercase() }, { it.packageName }))
            }
        }

        Dialog(onDismissRequest = { showAppPicker = false }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 640.dp),
                shape = RoundedCornerShape(MdvRadius.Lg),
                color = MdvColor.Surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 640.dp)
                        .padding(MdvSpace.S3),
                    verticalArrangement = Arrangement.spacedBy(MdvSpace.S3)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(MdvSpace.S3)
                    ) {
                        Text(stringResource(R.string.split_tunnel_dialog_title), style = MaterialTheme.typography.titleMedium)
                        Text(
                            stringResource(
                                if (draft.splitTunnelMode == SplitTunnelMode.INCLUDE)
                                    R.string.split_tunnel_dialog_desc_include
                                else R.string.split_tunnel_dialog_desc_exclude
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MdvColor.OnSurfaceVariant
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(MdvSpace.S2)) {
                            MdvFilterChip(
                                selected = activeTab == "SELECTED",
                                onClick = { activeTab = "SELECTED" },
                                label = stringResource(R.string.split_tunnel_selected_count, selectedApps.size)
                            )
                            MdvFilterChip(
                                selected = activeTab == "AVAILABLE",
                                onClick = { activeTab = "AVAILABLE" },
                                label = stringResource(R.string.split_tunnel_available_count, availableApps.size)
                            )
                        }

                        if (activeTab == "SELECTED") {
                            OutlinedTextField(
                                value = selectedQuery,
                                onValueChange = { selectedQuery = it },
                                label = { Text(stringResource(R.string.split_tunnel_search_selected)) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            OutlinedTextField(
                                value = availableQuery,
                                onValueChange = { availableQuery = it },
                                label = { Text(stringResource(R.string.split_tunnel_search_available)) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(MdvSpace.S2)) {
                            OutlinedButton(
                                onClick = {
                                    draftAppSelection = draftAppSelection.toMutableSet().apply {
                                        addAll(availableFiltered.map { it.packageName })
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(stringResource(R.string.split_tunnel_select_visible))
                            }
                            OutlinedButton(
                                onClick = { draftAppSelection = mutableSetOf() },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(stringResource(R.string.split_tunnel_select_none))
                            }
                        }

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(MdvRadius.Md),
                            color = MdvColor.SurfaceHigh
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp)
                            ) {
                                val appsToShow = if (activeTab == "SELECTED") selectedFiltered else availableFiltered
                                val emptyText = if (activeTab == "SELECTED") {
                                    stringResource(R.string.split_tunnel_empty_selected)
                                } else {
                                    stringResource(R.string.split_tunnel_empty_available)
                                }

                                Text(
                                    if (activeTab == "SELECTED") {
                                        stringResource(R.string.split_tunnel_selected_apps)
                                    } else {
                                        stringResource(R.string.split_tunnel_available_apps)
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MdvColor.PrimaryContainer
                                )

                                if (appsToShow.isEmpty()) {
                                    Text(
                                        emptyText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MdvColor.OnSurfaceVariant,
                                        modifier = Modifier.padding(top = MdvSpace.S2)
                                    )
                                } else {
                                    LazyColumn(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 220.dp, max = 340.dp)
                                    ) {
                                        items(appsToShow, key = { it.packageName }) { app ->
                                            AppRow(
                                                app = app,
                                                checked = draftAppSelection.contains(app.packageName),
                                                onToggle = {
                                                    draftAppSelection = draftAppSelection.toMutableSet().apply {
                                                        if (!add(app.packageName)) remove(app.packageName)
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showAppPicker = false }) {
                            Text(stringResource(R.string.action_cancel))
                        }
                        Button(
                            onClick = {
                                draft = draft.copy(splitPackagesCsv = draftAppSelection.sorted().joinToString(","))
                                showAppPicker = false
                            }
                        ) {
                            Text(stringResource(R.string.action_apply))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppRow(
    app: GlobalSettingsViewModel.AppEntry,
    checked: Boolean,
    onToggle: () -> Unit
) {
    val context = LocalContext.current
    var appIconBitmap by remember(app.packageName) { mutableStateOf<android.graphics.Bitmap?>(null) }
    
    LaunchedEffect(app.packageName) {
        withContext(Dispatchers.IO) {
            appIconBitmap = runCatching {
                context.packageManager.getApplicationIcon(app.packageName).toBitmap(32, 32)
            }.getOrNull()
        }
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = checked,
                role = Role.Checkbox,
                onValueChange = { onToggle() }
            )
            .padding(vertical = MdvSpace.S1),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val bitmap = appIconBitmap
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.ArrowDropDown,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.size(MdvSpace.S2))
            Column {
                Text(text = app.label)
                Text(text = app.packageName)
            }
        }
        Checkbox(
            checked = checked,
            onCheckedChange = null
        )
    }
}

@Composable
private fun RowSwitch(
    title: String,
    checked: Boolean,
    enabled: Boolean = true,
    subtitle: String? = null,
    onChecked: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onChecked
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .padding(end = MdvSpace.S2)
        ) {
            Text(
                title,
                color = if (enabled) LocalContentColor.current else LocalContentColor.current.copy(alpha = 0.38f)
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (enabled) MdvColor.OnSurfaceVariant else MdvColor.OnSurfaceVariant.copy(alpha = 0.38f)
                )
            }
        }
        Switch(checked = checked, onCheckedChange = null, enabled = enabled)
    }
}

private fun parseCsv(value: String): Set<String> {
    return value.split(",")
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .toSet()
}

internal fun sharingPortCollision(socks: Int?, http: Int?, sharingEnabled: Boolean): Boolean =
    socks != null && http != null && socks == http && sharingEnabled

private fun normalize(settings: GlobalSettings): GlobalSettings {
    fun clampPort(p: Int, default: Int): Int =
        if (p in 1025..65535) p else default
    return settings.copy(
        connectionMode = settings.connectionMode.uppercase(),
        internetSharingSocksPort = clampPort(settings.internetSharingSocksPort, 8090),
        internetSharingHttpPort = clampPort(settings.internetSharingHttpPort, 8091),
        splitPackagesCsv = settings.splitPackagesCsv
            .split(",")
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString(",")
    )
}

private fun getSystemLocalIp(): String? {
    return try {
        val interfaces = java.net.NetworkInterface.getNetworkInterfaces()
        while (interfaces.hasMoreElements()) {
            val iface = interfaces.nextElement()
            val addresses = iface.inetAddresses
            while (addresses.hasMoreElements()) {
                val addr = addresses.nextElement()
                if (!addr.isLoopbackAddress && addr is java.net.Inet4Address) {
                    return addr.hostAddress
                }
            }
        }
        null
    } catch (_: Exception) {
        null
    }
}

private data class LanguageOption(
    val tag: String?,
    @StringRes val labelRes: Int,
    val nativeName: String
)

@Composable
private fun LanguagePickerCard() {
    val currentLocales = AppCompatDelegate.getApplicationLocales()
    val current = if (currentLocales.isEmpty) null else currentLocales.toLanguageTags()
    val options = listOf(
        LanguageOption(null, R.string.language_system, stringResource(R.string.language_system)),
        LanguageOption("en", R.string.language_english, "English"),
        LanguageOption("fa", R.string.language_persian, "فارسی"),
        LanguageOption("zh-CN", R.string.language_chinese, "简体中文"),
        LanguageOption("ru", R.string.language_russian, "Русский")
    )
    val selectedOption = options.firstOrNull { option ->
        when (option.tag) {
            null -> current == null
            "zh-CN" -> current != null && (current == "zh-CN" || current.startsWith("zh"))
            else -> current != null && current.startsWith(option.tag)
        }
    } ?: options.first()

    var expanded by remember { mutableStateOf(false) }
    val langExpandedState = stringResource(
        if (expanded) R.string.a11y_expanded else R.string.a11y_collapsed
    )

    MdvCardHigh(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button) { expanded = !expanded }
                    .semantics { stateDescription = langExpandedState }
                    .padding(MdvSpace.S3),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Language,
                    contentDescription = null,
                    tint = MdvColor.Primary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(MdvSpace.S3))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.language_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = selectedOption.nativeName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MdvColor.OnSurfaceVariant
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MdvColor.OnSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = MdvSpace.S2, vertical = MdvSpace.S1)
                        .selectableGroup()
                ) {
                    options.forEach { option ->
                        val isSelected = option == selectedOption
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .selectable(
                                    selected = isSelected,
                                    role = Role.RadioButton
                                ) {
                                    expanded = false
                                    AppCompatDelegate.setApplicationLocales(
                                        if (option.tag == null) LocaleListCompat.getEmptyLocaleList()
                                        else LocaleListCompat.forLanguageTags(option.tag)
                                    )
                                }
                                .padding(horizontal = MdvSpace.S3, vertical = MdvSpace.S2),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = option.nativeName,
                                color = if (isSelected) MdvColor.Primary else MdvColor.OnSurface,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = MdvColor.Primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
