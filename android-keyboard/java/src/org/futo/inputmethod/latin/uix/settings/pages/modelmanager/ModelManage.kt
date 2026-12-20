package org.futo.inputmethod.latin.uix.settings.pages.modelmanager

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import org.futo.inputmethod.latin.uix.USE_TRANSFORMER_FINETUNING
import org.futo.inputmethod.latin.uix.settings.NavigationItem
import org.futo.inputmethod.latin.uix.settings.NavigationItemStyle
import org.futo.inputmethod.latin.uix.settings.ScreenTitle
import org.futo.inputmethod.latin.uix.settings.ScrollableList
import org.futo.inputmethod.latin.uix.settings.Tip
import org.futo.inputmethod.latin.uix.settings.useDataStore
import org.futo.inputmethod.latin.uix.theme.Typography
import org.futo.inputmethod.latin.uix.urlEncode
import org.futo.inputmethod.latin.xlm.MODEL_OPTION_KEY
import org.futo.inputmethod.latin.xlm.ModelInfo
import org.futo.inputmethod.latin.xlm.ModelInfoLoader
import org.futo.inputmethod.latin.xlm.ModelPaths
import org.futo.inputmethod.updates.openURI
import java.io.File


@Composable
fun DamagedModelScreen(model: ModelInfoLoader, navController: NavHostController = rememberNavController()) {
    val context = LocalContext.current

    org.futo.inputmethod.latin.uix.settings.IOSSettingsScaffold(
        title = model.name,
        navController = navController,
        showBack = true
    ) {
        Tip("This model is damaged, its metadata could not be loaded. It may be corrupt or it may not be a valid model file.")

        Spacer(Modifier.height(8.dp))

        org.futo.inputmethod.latin.uix.settings.IOSGroupedCard {
            NavigationItem(
                title = "Visit FAQ",
                style = NavigationItemStyle.ExternalLink,
                navigate = {
                    context.openURI("https://gitlab.futo.org/alex/futo-keyboard-lm-docs/-/blob/main/README.md")
                }
            )
            org.futo.inputmethod.latin.uix.settings.IOSCardDivider(insetStart = 16.dp)
            NavigationItem(
                title = "Export to file",
                style = NavigationItemStyle.Misc,
                navigate = { triggerModelExport(context, model.path) }
            )
            org.futo.inputmethod.latin.uix.settings.IOSCardDivider(insetStart = 16.dp)
            NavigationItem(
                title = "Delete",
                style = NavigationItemStyle.Misc,
                navigate = {
                    navController.navigate("modelDelete/${model.path.absolutePath.urlEncode()}")
                }
            )
        }
    }
}


@Preview(showBackground = true)
@Composable
fun ManageModelScreen(model: ModelInfo = PreviewModels[0], navController: NavHostController = rememberNavController()) {
    val name = remember {
        if (model.finetune_count > 0) {
            model.name.trim() + " (local finetune)"
        } else {
            model.name.trim()
        }
    }

    val context = LocalContext.current

    val file = remember { File(model.path) }

    val fileSize = remember {
        humanReadableByteCountSI(file.length())
    }

    val coroutineScope = LocalLifecycleOwner.current

    val modelOptions = useDataStore(key = MODEL_OPTION_KEY.key, default = MODEL_OPTION_KEY.default)

    val finetuningEnabled = useDataStore(key = USE_TRANSFORMER_FINETUNING.key, default = USE_TRANSFORMER_FINETUNING.default)

    org.futo.inputmethod.latin.uix.settings.IOSSettingsScaffold(
        title = name,
        navController = navController,
        showBack = true
    ) {
        val palette = org.futo.inputmethod.latin.uix.settings.iosPalette()

        if (model.finetune_count > 0) {
            Tip("This is a version of the model fine-tuned on your private typing data. Avoid sharing the exported file with other people!")
        }

        if (model.features.isEmpty() || model.tokenizer_type == "None" || model.languages.isEmpty()) {
            Tip("This model does not appear to be supported, you may not be able to use it.")
        }

        val data = listOf(
            "Name" to model.name,
            "Filename" to file.name,
            "Size" to fileSize,
            "Description" to model.description,
            "Author" to model.author,
            "License" to model.license,
            "Languages" to model.languages.joinToString(" "),
            "Features" to model.features.joinToString(" "),
            "Tokenizer" to model.tokenizer_type,
            "Finetuning runs" to model.finetune_count.toString(),
        )

        org.futo.inputmethod.latin.uix.settings.IOSGroupedCard(title = "Details") {
            data.forEachIndexed { idx, (label, value) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = label,
                        style = org.futo.inputmethod.latin.uix.settings.IOSType.Body,
                        color = palette.onSurface
                    )
                    Text(
                        text = value,
                        style = org.futo.inputmethod.latin.uix.settings.IOSType.Subheadline,
                        color = palette.onSurfaceMuted,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f).padding(start = 16.dp)
                    )
                }
                if (idx < data.lastIndex) {
                    org.futo.inputmethod.latin.uix.settings.IOSCardDivider(insetStart = 16.dp)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        org.futo.inputmethod.latin.uix.settings.IOSGroupedCard(title = "Defaults") {
            model.languages.forEachIndexed { idx, lang ->
                val isDefaultOption = modelOptions.value.firstOrNull {
                    it.startsWith("$lang:")
                }?.split(":", limit = 2)?.get(1) == file.nameWithoutExtension

                val text = if (isDefaultOption) {
                    "Model is set to default for $lang"
                } else {
                    "Set default model for $lang"
                }

                val style = if (isDefaultOption) {
                    NavigationItemStyle.MiscNoArrow
                } else {
                    NavigationItemStyle.Misc
                }

                NavigationItem(
                    title = text,
                    style = style,
                    navigate = {
                        coroutineScope.lifecycleScope.launch {
                            ModelPaths.updateModelOption(context, lang, file)
                        }
                    }
                )
                if (idx < model.languages.lastIndex) {
                    org.futo.inputmethod.latin.uix.settings.IOSCardDivider(insetStart = 16.dp)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        org.futo.inputmethod.latin.uix.settings.IOSGroupedCard(title = "Actions") {
            NavigationItem(
                title = "Export to file",
                style = NavigationItemStyle.Misc,
                navigate = {
                    if (model.finetune_count > 0) {
                        navController.navigate("modelExport/${model.path.urlEncode()}")
                    } else {
                        triggerModelExport(context, file)
                    }
                }
            )

            if (finetuningEnabled.value) {
                org.futo.inputmethod.latin.uix.settings.IOSCardDivider(insetStart = 16.dp)
                NavigationItem(
                    title = "Finetune model",
                    style = NavigationItemStyle.Misc,
                    navigate = {
                        navController.navigate("finetune/${model.path.urlEncode()}")
                    }
                )
            }

            org.futo.inputmethod.latin.uix.settings.IOSCardDivider(insetStart = 16.dp)

            NavigationItem(
                title = "Delete",
                style = NavigationItemStyle.Misc,
                navigate = {
                    navController.navigate("modelDelete/${model.path.urlEncode()}")
                }
            )
        }
    }
}