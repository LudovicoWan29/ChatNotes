package com.chatnotes.app.ui.about

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.chatnotes.app.R
import com.mikepenz.aboutlibraries.Libs
import com.mikepenz.aboutlibraries.entity.Library

/** Open-source libraries list (name, version, license), generated at build time by the AboutLibraries plugin. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LicensesScreen(onBack: () -> Unit) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current

    val libraries = remember {
        runCatching {
            val data = context.resources.openRawResource(R.raw.aboutlibraries)
                .bufferedReader()
                .use { it.readText() }
            Libs.Builder()
                .withJson(data)
                .build()
                .libraries
                .sortedBy { it.name.lowercase() }
        }.getOrDefault(emptyList())
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { AboutTopBar(title = "Open-source libraries", onBack = onBack, scrollBehavior = scrollBehavior) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            GroupCard(bottomPadding = 32) {
                libraries.forEachIndexed { index, library ->
                    if (index > 0) RowDivider()
                    LibraryLicenseRow(library = library, onOpenUrl = { uriHandler.openUri(it) })
                }
            }
        }
    }
}

@Composable
private fun LibraryLicenseRow(library: Library, onOpenUrl: (String) -> Unit) {
    val metadata = remember(library.uniqueId, library.artifactVersion) {
        buildString {
            library.artifactVersion?.takeIf { it.isNotBlank() }?.let { append(it) }
            val licenseNames = library.licenses
                .mapNotNull { license -> license.name.takeIf { it.isNotBlank() } }
            if (licenseNames.isNotEmpty()) {
                if (isNotEmpty()) append("  •  ")
                append(licenseNames.joinToString(", "))
            }
        }
    }
    val linkUrl = remember(library.uniqueId) {
        library.website?.takeIf { it.isNotBlank() }
            ?: library.scm?.url?.takeIf { it.isNotBlank() }
            ?: library.licenses.firstNotNullOfOrNull { it.url?.takeIf { url -> url.isNotBlank() } }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (linkUrl != null) Modifier.clickable { onOpenUrl(linkUrl) } else Modifier)
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Text(
            text = library.name.ifBlank { library.uniqueId },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = metadata,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
