package com.gooserelay.gooserelayvpn.ui.components.mdv.controls

import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.gooserelay.gooserelayvpn.ui.theme.MdvColor

@Composable
fun MdvPrimaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(
            containerColor = MdvColor.PrimaryContainer,
            contentColor = MdvColor.OnPrimaryContainer
        )
    ) {
        Text(text)
    }
}
