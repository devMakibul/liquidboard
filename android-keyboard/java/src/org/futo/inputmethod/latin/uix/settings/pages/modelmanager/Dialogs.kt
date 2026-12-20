package org.futo.inputmethod.latin.uix.settings.pages.modelmanager

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.runBlocking
import org.futo.inputmethod.latin.R
import org.futo.inputmethod.latin.uix.settings.IOSAlertDialog
import org.futo.inputmethod.latin.uix.settings.iosPalette
import org.futo.inputmethod.latin.xlm.ModelPaths
import java.io.File

@Preview
@Composable
fun ModelDeleteConfirmScreen(path: File = File("/example"), navController: NavHostController = rememberNavController()) {
    IOSAlertDialog(
        onDismissRequest = { navController.navigateUp() },
        title = "Delete model \"${path.nameWithoutExtension}\"",
        bodyText = "Are you sure you want to delete this model? You will not be able to recover it. If this model was finetuned, everything it learned will be lost.",
        iconRes = R.drawable.trash,
        iconTint = iosPalette().accentRed,
        confirmText = stringResource(R.string.spoken_description_delete),
        onConfirm = {
            path.delete()
            runBlocking {
                ModelPaths.signalReloadModels()
            }
            navController.navigateUp()
            navController.navigateUp()
        },
        confirmDestructive = true,
        dismissText = stringResource(R.string.cancel),
        onDismiss = { navController.navigateUp() }
    )
}

@Preview
@Composable
fun PrivateModelExportConfirmation(path: File = File("/example"), navController: NavHostController = rememberNavController()) {
    val context = LocalContext.current
    IOSAlertDialog(
        onDismissRequest = { navController.navigateUp() },
        title = "PRIVACY WARNING - \"${path.nameWithoutExtension}\"",
        bodyText = "This model has been tainted with your personal data through finetuning. If you share the exported file, others may be able to reconstruct things you've typed.\n\nExporting is intended for transferring between devices or backup. We do not recommend sharing the exported file with other people.",
        iconRes = R.drawable.sf_exclamationmark_triangle,
        iconTint = iosPalette().accentOrange,
        confirmText = "I understand",
        onConfirm = {
            navController.navigateUp()
            triggerModelExport(context, path)
        },
        dismissText = stringResource(R.string.cancel),
        onDismiss = { navController.navigateUp() }
    )
}
