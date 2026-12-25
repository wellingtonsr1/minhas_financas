package br.com.minhasfinancas.navigation

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import br.com.minhasfinancas.ui.theme.Dimens

@Composable
fun AdaptiveNavigation(
    currentRoute: String,
    onNavigate: (AppDestination) -> Unit,
    widthSizeClass: WindowWidthSizeClass,
    modifier: Modifier = Modifier,
) {
    if (widthSizeClass == WindowWidthSizeClass.Compact) {
        NavigationBar(modifier = modifier) {
            AppDestination.entries.forEach { destination ->
                NavigationBarItem(
                    selected = currentRoute == destination.route,
                    onClick = { onNavigate(destination) },
                    icon = { Icon(imageVector = destination.icon, contentDescription = null) },
                    label = { Text(text = stringResource(destination.labelRes)) },
                )
            }
        }
    } else {
        NavigationRail(modifier = modifier) {
            Spacer(modifier = Modifier.height(Dimens.SpaceSm))
            AppDestination.entries.forEach { destination ->
                NavigationRailItem(
                    selected = currentRoute == destination.route,
                    onClick = { onNavigate(destination) },
                    icon = { Icon(imageVector = destination.icon, contentDescription = null) },
                    label = { Text(text = stringResource(destination.labelRes)) },
                )
            }
        }
    }
}
