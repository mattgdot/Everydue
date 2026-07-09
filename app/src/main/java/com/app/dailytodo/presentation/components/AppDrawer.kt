package com.app.dailytodo.presentation.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.outlined.ContactSupport
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.QuestionMark
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.app.dailytodo.R

sealed class DrawerItem(val route: String, val titleRes: Int, val icon: ImageVector) {
    object MyLists : DrawerItem("lists", R.string.my_lists, Icons.AutoMirrored.Filled.List)
    object Settings : DrawerItem("settings", R.string.settings, Icons.Outlined.Settings)
    object ContactUs :
        DrawerItem("contact", R.string.contact_us, Icons.AutoMirrored.Outlined.ContactSupport)

    object PrivacyPolicy : DrawerItem("privacy", R.string.privacy_policy, Icons.Outlined.PrivacyTip)
    object FAQ : DrawerItem("faq", R.string.faq, Icons.Outlined.QuestionMark)
}

@Composable
fun AppDrawer(
    currentRoute: String, onItemClick: (DrawerItem) -> Unit
) {
    val items = listOf(
        DrawerItem.MyLists,
        DrawerItem.Settings,
        DrawerItem.ContactUs,
        DrawerItem.PrivacyPolicy,
        DrawerItem.FAQ
    )

    ModalDrawerSheet(
        modifier = Modifier
            .fillMaxHeight()
    ) {
        Spacer(Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        Spacer(Modifier.height(16.dp))
        items.forEach { item ->
            NavigationDrawerItem(
                label = { Text(text = stringResource(item.titleRes)) },
                selected = currentRoute == item.route,
                onClick = { onItemClick(item) },
                icon = { Icon(imageVector = item.icon, contentDescription = null) },
                modifier = Modifier.padding(4.dp)
            )
        }
    }

}