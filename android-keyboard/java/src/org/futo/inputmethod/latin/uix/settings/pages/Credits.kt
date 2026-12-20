package org.futo.inputmethod.latin.uix.settings.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import org.futo.inputmethod.latin.R
import org.futo.inputmethod.latin.uix.settings.IOSBadgeIcon
import org.futo.inputmethod.latin.uix.settings.IOSCardDivider
import org.futo.inputmethod.latin.uix.settings.IOSGroupedCard
import org.futo.inputmethod.latin.uix.settings.IOSSettingsScaffold
import org.futo.inputmethod.latin.uix.settings.IOSType
import org.futo.inputmethod.latin.uix.settings.NavigationItem
import org.futo.inputmethod.latin.uix.settings.NavigationItemStyle
import org.futo.inputmethod.latin.uix.settings.Route
import org.futo.inputmethod.latin.uix.settings.SpacedColumn
import org.futo.inputmethod.latin.uix.settings.Tip
import org.futo.inputmethod.latin.uix.settings.UserSettingsMenu
import org.futo.inputmethod.latin.uix.settings.iosPalette
import org.futo.inputmethod.latin.uix.settings.pages.credits.ThirdPartyItem
import org.futo.inputmethod.latin.uix.settings.pages.credits.ThirdPartyList
import org.futo.inputmethod.latin.uix.settings.pages.credits.codeContribs
import org.futo.inputmethod.latin.uix.settings.pages.credits.languageContribs
import org.futo.inputmethod.latin.uix.settings.pages.credits.layoutContribs
import org.futo.inputmethod.latin.uix.settings.pages.credits.text
import org.futo.inputmethod.latin.uix.settings.render
import org.futo.inputmethod.latin.uix.settings.userSettingNavigationItem
import org.futo.inputmethod.updates.openURI

@Composable
@Preview(showBackground = true)
fun ProjectInfoView(
    projectIndex: Int = 1,
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val palette = iosPalette()
    val info = ThirdPartyList[projectIndex]

    IOSSettingsScaffold(
        title = stringResource(R.string.credits_menu_project_information_title, info.name),
        navController = navController,
        showBack = true
    ) {
        Tip(info.description)

        Spacer(Modifier.height(6.dp))

        IOSGroupedCard {
            NavigationItem(
                title = stringResource(R.string.credits_menu_project_url_link),
                subtitle = info.projectUrl,
                style = NavigationItemStyle.ExternalLink,
                navigate = { context.openURI(info.projectUrl) }
            )
        }

        Spacer(Modifier.height(10.dp))

        IOSGroupedCard(title = "License") {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = info.copyright,
                    style = IOSType.Subheadline,
                    color = palette.onSurface
                )
                Text(
                    text = info.license.text(context),
                    style = IOSType.Footnote,
                    color = palette.onSurfaceMuted
                )
            }
        }
    }
}

@Composable
fun <T> VerticalGrid(
    modifier: Modifier = Modifier,
    items: List<T>,
    columns: Int,
    reverseLayout: Boolean = false,
    verticalArrangement: Arrangement.Vertical = if (!reverseLayout) Arrangement.Top else Arrangement.Bottom,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    content: @Composable (item: T) -> Unit
) {
    val rows = items.chunked(columns)
    Column(modifier = modifier, verticalArrangement = verticalArrangement) {
        rows.forEachIndexed { rowindex, rowItems ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = horizontalArrangement) {
                rowItems.forEachIndexed { index, item ->
                    Box(modifier = Modifier.weight(1f)) {
                        content(item)
                    }
                    if (index == rowItems.lastIndex && rowindex == rows.lastIndex) {
                        for (i in 0 until (columns - rowItems.size)) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CreditCategorySection(
    icon: Int,
    title: String,
    names: List<String>,
    color: Color,
    columns: Int = 2,
    thirdPartyInformation: List<ThirdPartyItem>? = null,
    navController: NavHostController? = null
) {
    val palette = iosPalette()

    IOSGroupedCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(color.copy(alpha = if (palette.isDark) 0.16f else 0.10f))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IOSBadgeIcon(iconRes = icon, backgroundColor = color)
            Spacer(Modifier.width(12.dp))
            Text(
                text = title,
                style = IOSType.BodySemibold,
                color = palette.onSurface
            )
        }

        IOSCardDivider(insetStart = 0.dp)

        if (thirdPartyInformation != null) {
            names.indices.forEach { i ->
                val thirdPartyInfo = thirdPartyInformation[i]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { navController!!.navigate(Route.ThirdPartyInfo(i)) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = thirdPartyInfo.description,
                            style = IOSType.Body,
                            color = palette.onSurface
                        )
                        Text(
                            text = thirdPartyInfo.copyright,
                            style = IOSType.Footnote,
                            color = palette.onSurfaceMuted
                        )
                    }
                    Icon(
                        painterResource(R.drawable.sf_chevron_right),
                        contentDescription = null,
                        tint = palette.onSurfaceMuted.copy(alpha = 0.65f),
                        modifier = Modifier.size(14.dp)
                    )
                }
                if (i < names.lastIndex) {
                    IOSCardDivider(insetStart = 16.dp)
                }
            }
        } else {
            VerticalGrid(
                items = names,
                columns = columns,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(16.dp)
            ) { name ->
                Text(
                    text = name,
                    style = IOSType.Subheadline,
                    color = palette.onSurface
                )
            }
        }
    }
}

val CreditsScreenLite = UserSettingsMenu(
    title = R.string.credits_menu_title,
    navPath = "credits", registerNavPath = false,
    settings = listOf(
        userSettingNavigationItem(
            title = R.string.credits_menu_contribute_translations_button,
            style = NavigationItemStyle.ExternalLink,
            navigate = { it.context.openURI("https://i18n-keyboard.futo.org/") }
        ),
        userSettingNavigationItem(
            title = R.string.credits_menu_contribute_keyboard_layouts_button,
            style = NavigationItemStyle.ExternalLink,
            navigate = { it.context.openURI("https://github.com/futo-org/futo-keyboard-layouts") }
        ),
        userSettingNavigationItem(
            title = R.string.credits_menu_contribute_code_button,
            style = NavigationItemStyle.ExternalLink,
            navigate = { it.context.openURI("https://github.com/futo-org/android-keyboard/") }
        ),
    )
)

@Preview(showBackground = true, heightDp = 1600)
@Composable
fun CreditsScreen(navController: NavHostController = rememberNavController()) {
    val palette = iosPalette()

    IOSSettingsScaffold(
        title = stringResource(R.string.credits_menu_title),
        navController = navController,
        showBack = true
    ) {
        Text(
            text = stringResource(R.string.credits_menu_header_text),
            style = IOSType.Subheadline,
            color = palette.onSurfaceMuted,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp)
        )

        SpacedColumn(14.dp, modifier = Modifier.fillMaxWidth()) {
            CreditCategorySection(
                icon = R.drawable.file_text,
                title = stringResource(R.string.credits_menu_team_translators_title),
                names = languageContribs,
                color = palette.accentBlue
            )

            CreditCategorySection(
                icon = R.drawable.sf_globe,
                title = stringResource(R.string.credits_menu_team_keyboard_layouts_title),
                names = layoutContribs,
                color = palette.accentGreen
            )

            CreditCategorySection(
                icon = R.drawable.code,
                title = stringResource(R.string.credits_menu_team_code_title),
                names = codeContribs,
                color = palette.accentOrange
            )

            CreditCategorySection(
                icon = R.drawable.cpu,
                title = stringResource(R.string.credits_menu_team_third_party_libraries_title2),
                columns = 1,
                names = ThirdPartyList.map { it.description },
                thirdPartyInformation = ThirdPartyList,
                navController = navController,
                color = palette.accentPurple
            )

            Text(
                text = stringResource(R.string.credits_menu_nonaffiliation_notice),
                style = IOSType.Footnote,
                color = palette.onSurfaceMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            )
        }

        Spacer(Modifier.height(10.dp))
        CreditsScreenLite.render(showTitle = false)
    }
}
