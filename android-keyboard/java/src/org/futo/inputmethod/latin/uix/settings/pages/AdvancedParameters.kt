package org.futo.inputmethod.latin.uix.settings.pages

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import org.futo.inputmethod.latin.R
import org.futo.inputmethod.latin.uix.settings.IOSCardDivider
import org.futo.inputmethod.latin.uix.settings.IOSGroupedCard
import org.futo.inputmethod.latin.uix.settings.IOSSettingsScaffold
import org.futo.inputmethod.latin.uix.settings.SettingSlider
import org.futo.inputmethod.latin.uix.settings.Tip
import org.futo.inputmethod.latin.xlm.AutocorrectThresholdSetting
import org.futo.inputmethod.latin.xlm.BinaryDictTransformerWeightSetting

@Preview
@Composable
fun AdvancedParametersScreen(navController: NavHostController = rememberNavController()) {
    val resources = LocalResources.current
    IOSSettingsScaffold(
        title = stringResource(R.string.prediction_settings_transformer_advanced_params),
        navController = navController,
        showBack = true
    ) {
        Tip(stringResource(R.string.prediction_settings_transformer_advanced_params_experimental_notice))

        Spacer(Modifier.height(6.dp))

        IOSGroupedCard {
            SettingSlider(
                title = stringResource(R.string.prediction_settings_transformer_advanced_params_transformer_lm_strength),
                subtitle = stringResource(
                    R.string.prediction_settings_transformer_advanced_params_transformer_lm_strength_subtitle,
                    "${BinaryDictTransformerWeightSetting.default}"
                ),
                setting = BinaryDictTransformerWeightSetting,
                range = 0.0f..100.0f,
                transform = {
                    if (it > 99.9f) {
                        Float.POSITIVE_INFINITY
                    } else if (it < 0.0001f) {
                        Float.NEGATIVE_INFINITY
                    } else {
                        it
                    }
                },
                indicator = {
                    when {
                        it == Float.POSITIVE_INFINITY -> {
                            resources.getString(R.string.prediction_settings_transformer_advanced_params_transformer_lm_strength_always_transformer)
                        }
                        it == Float.NEGATIVE_INFINITY -> {
                            resources.getString(R.string.prediction_settings_transformer_advanced_params_transformer_lm_strength_always_binarydictionary)
                        }
                        (it > 0.1f) -> {
                            "a = ${String.format("%.1f", it)}"
                        }
                        else -> {
                            "a = $it"
                        }
                    }
                },
                power = 2.5f
            )

            IOSCardDivider(insetStart = 16.dp)

            SettingSlider(
                title = stringResource(R.string.prediction_settings_transformer_advanced_params_autocorrect_threshold),
                subtitle = stringResource(
                    R.string.prediction_settings_transformer_advanced_params_autocorrect_threshold_subtitle,
                    AutocorrectThresholdSetting.default
                ),
                setting = AutocorrectThresholdSetting,
                range = 0.0f..25.0f,
                hardRange = 0.0f..25.0f,
                transform = { it },
                indicator = {
                    "T = ${String.format("%.1f", it)}"
                },
                power = 2.5f
            )
        }
    }
}
