package org.futo.inputmethod.latin.uix

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import org.futo.inputmethod.latin.R
import org.futo.inputmethod.latin.uix.settings.IOSAlertDialog
import org.futo.inputmethod.latin.uix.settings.iosPalette

@Composable
fun ErrorDialog(title: String, body: String, navController: NavHostController = rememberNavController()) {
    IOSAlertDialog(
        onDismissRequest = { navController.navigateUp() },
        title = title,
        bodyText = body,
        iconRes = R.drawable.sf_exclamationmark_triangle,
        iconTint = iosPalette().accentRed,
        dismissText = stringResource(R.string.autoupdater_dismiss_update),
        onDismiss = { navController.navigateUp() }
    )
}

@Composable
fun InfoDialog(title: String, body: String, navController: NavHostController = rememberNavController()) {
    IOSAlertDialog(
        onDismissRequest = { navController.navigateUp() },
        title = title,
        bodyText = body,
        iconRes = R.drawable.help_circle,
        iconTint = iosPalette().accentBlue,
        dismissText = stringResource(R.string.autoupdater_dismiss_update),
        onDismiss = { navController.navigateUp() }
    )
}
