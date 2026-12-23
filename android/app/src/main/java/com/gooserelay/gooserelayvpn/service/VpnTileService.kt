package com.gooserelay.gooserelayvpn.service

import android.app.PendingIntent
import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.annotation.RequiresApi
import com.gooserelay.gooserelayvpn.MainActivity
import com.gooserelay.gooserelayvpn.R
import com.gooserelay.gooserelayvpn.data.repository.ProfileRepository
import com.gooserelay.gooserelayvpn.util.VpnManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@RequiresApi(Build.VERSION_CODES.N)
@AndroidEntryPoint
class VpnTileService : TileService() {

    @Inject lateinit var profileRepository: ProfileRepository

    private val tileScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onStartListening() {
        super.onStartListening()
        updateTile()
    }

    override fun onClick() {
        super.onClick()
        val state = VpnManager.state.value
        when (state) {
            VpnManager.VpnState.CONNECTED, VpnManager.VpnState.CONNECTING -> VpnManager.disconnect(this)
            VpnManager.VpnState.DISCONNECTED -> connectFromTileIfReady()
            else -> Unit
        }
        updateTile()
    }

    override fun onDestroy() {
        tileScope.cancel()
        super.onDestroy()
    }

    private fun connectFromTileIfReady() {
        val prepareIntent = VpnService.prepare(this)
        if (prepareIntent != null) {
            launchAndCollapse(prepareIntent, requestCode = 1)
            return
        }

        tileScope.launch {
            // Read the selected profile on a background thread — Room
            // call must not block the system's main thread or ANR the
            // quick-settings shade.
            val selectedProfile = withContext(Dispatchers.IO) {
                profileRepository.getSelectedProfile()
            }

            // If the tile service was torn down while we were reading
            // the DB (user dismissed the shade, or Android killed the
            // service), abandon the connect — tileScope is cancelled
            // in onDestroy, but cancellation is cooperative.
            if (!isActive) return@launch

            // Back on Dispatchers.Main (the scope's default dispatcher).
            if (selectedProfile != null) {
                VpnManager.connect(this@VpnTileService, selectedProfile)
                updateTile()
            } else {
                openApp()
            }
        }
    }

    /**
     * Test-only: returns the action the tile should take given the current
     * selected profile. Pure function — does not touch Android framework.
     */
    internal enum class TileAction { CONNECT, OPEN_APP }

    internal fun tileActionForSelectedProfile(selectedProfile: com.gooserelay.gooserelayvpn.data.local.ProfileEntity?): TileAction =
        if (selectedProfile != null) TileAction.CONNECT else TileAction.OPEN_APP

    private fun openApp() {
        launchAndCollapse(Intent(this, MainActivity::class.java), requestCode = 0)
    }

    private fun launchAndCollapse(intent: Intent, requestCode: Int) {
        val targetIntent = intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val pendingIntent = PendingIntent.getActivity(
                this,
                requestCode,
                targetIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            startActivityAndCollapse(pendingIntent)
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(targetIntent)
        }
    }

    private fun updateTile() {
        val tile = qsTile ?: return
        val state = VpnManager.state.value
        val subtitle: String = when (state) {
            VpnManager.VpnState.CONNECTED -> getString(R.string.home_state_connected)
            VpnManager.VpnState.CONNECTING -> getString(R.string.home_state_connecting)
            else -> getString(R.string.home_state_disconnected)
        }
        tile.state = when (state) {
            VpnManager.VpnState.CONNECTED -> Tile.STATE_ACTIVE
            VpnManager.VpnState.CONNECTING -> Tile.STATE_ACTIVE
            else -> Tile.STATE_INACTIVE
        }
        tile.label = getString(R.string.app_name)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = subtitle // API 29+; on 24–28 the tile shows label only (was a crash on 7/8/9)
        }
        tile.updateTile()
    }
}
