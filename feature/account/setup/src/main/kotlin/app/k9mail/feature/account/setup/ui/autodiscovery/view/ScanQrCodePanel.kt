package app.k9mail.feature.account.setup.ui.autodiscovery.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import app.k9mail.feature.account.setup.R
import net.thunderbird.components.ui.bolt.atom.DividerHorizontal
import net.thunderbird.components.ui.bolt.atom.button.ButtonOutlined
import net.thunderbird.components.ui.bolt.atom.icon.Icons
import net.thunderbird.components.ui.bolt.atom.text.TextBodySmall
import net.thunderbird.components.ui.bolt.theme.BoltTheme

/** Offers to import the accounts of Thunderbird on a computer, from the QR code it shows. */
@Composable
internal fun ScanQrCodePanel(
    onScanQrCodeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(BoltTheme.spacings.quadruple),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ButtonOutlined(
            text = stringResource(R.string.account_setup_auto_discovery_scan_qr_code),
            onClick = onScanQrCodeClick,
            icon = Icons.Outlined.QrCode,
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(BoltTheme.spacings.quarter),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DividerHorizontal(modifier = Modifier.weight(weight = 1f))
            TextBodySmall(
                text = stringResource(R.string.account_setup_auto_discovery_or),
                modifier = Modifier.weight(weight = 0.25f),
                textAlign = TextAlign.Center,
            )
            DividerHorizontal(modifier = Modifier.weight(weight = 1f))
        }
    }
}
