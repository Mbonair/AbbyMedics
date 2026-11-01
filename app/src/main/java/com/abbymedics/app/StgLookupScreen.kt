package com.abbymedics.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abbymedics.app.data.StgQuickReferenceCatalog
import com.abbymedics.app.data.StgQuickReferencePage
import com.abbymedics.app.data.StgQuickReferenceRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Composable
internal fun StgLookupScreen(contentPadding: PaddingValues) {
    val context = LocalContext.current
    var catalog by remember { mutableStateOf<StgQuickReferenceCatalog?>(null) }
    var loadFailed by remember { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedPageNumber by rememberSaveable { mutableStateOf<Int?>(null) }

    LaunchedEffect(Unit) {
        runCatching {
            withContext(Dispatchers.IO) {
                StgQuickReferenceRepository.load(context)
            }
        }.onSuccess {
            catalog = it
        }.onFailure {
            loadFailed = true
        }
    }

    val loadedCatalog = catalog
    if (loadedCatalog == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(contentPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (loadFailed) {
                Text(
                    text = "The STG/NEMLIT reference could not be loaded. Close and reopen this tab.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold
                )
            } else {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().height(6.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Loading Tanzania STG/NEMLIT quick reference...",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    } else {
        val selectedPage = loadedCatalog.pages.firstOrNull {
            it.number == selectedPageNumber
        }
        if (selectedPage != null) {
            StgQuickReferencePageScreen(
                catalog = loadedCatalog,
                page = selectedPage,
                contentPadding = contentPadding,
                onBack = { selectedPageNumber = null },
                onSelectPage = { selectedPageNumber = it }
            )
        } else {
            StgQuickReferenceBrowseScreen(
                catalog = loadedCatalog,
                contentPadding = contentPadding,
                searchQuery = searchQuery,
                onSearchQueryChange = { searchQuery = it },
                onOpenPage = { selectedPageNumber = it }
            )
        }
    }
}

@Composable
private fun StgQuickReferenceBrowseScreen(
    catalog: StgQuickReferenceCatalog,
    contentPadding: PaddingValues,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onOpenPage: (Int) -> Unit
) {
    val terms = searchQuery.trim().lowercase().split(Regex("\\s+")).filter { it.isNotBlank() }
    val matchingPages = if (terms.isEmpty()) {
        emptyList()
    } else {
        catalog.pages.filter { page ->
            val searchableText = page.text.lowercase()
            terms.all { term -> searchableText.contains(term) }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(contentPadding)
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Header Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "STG",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = catalog.title + " • " + catalog.edition,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = catalog.pageCount.toString() + " pages • " +
                            catalog.entryCount + " condition entries • " +
                            catalog.chapterCount + " chapter groups",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                StgHeroIllustration(modifier = Modifier.padding(start = 8.dp))
            }
        }

        // Safety Notice Card
        item {
            val isDark = isSystemInDarkTheme()
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDark) Color(0xFF3E2B18) else Color(0xFFFFF3E0)
                ),
                border = BorderStroke(1.dp, if (isDark) Color(0xFF634323) else Color(0xFFFFE0B2)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = if (isDark) Color(0xFFFFB74D) else Color(0xFFE65100),
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Offline reference only. Abby Medics does not verify pharmacist credentials or authorize prescribing. Use current official guidance and local protocols.\n\n" + catalog.safetyNotice,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isDark) Color(0xFFFFE0B2) else Color(0xFF5D4037)
                    )
                }
            }
        }

        // Search STG Card
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "Search STG Reference",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = {
                            Text(
                                "Search condition, medicine, symptom or treatment...",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        ),
                        singleLine = true
                    )
                }
            }
        }

        if (terms.isNotEmpty()) {
            item {
                Text(
                    text = matchingPages.size.toString() + " source pages matched",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            if (matchingPages.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No matching pages found. Try a shorter medicine name or condition keyword.",
                            modifier = Modifier.padding(18.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(matchingPages, key = { it.number }) { page ->
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenPage(page.number) }
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = page.chapterTitle + " • Page " + page.number,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }

                            Text(
                                text = referenceSnippet(page.text, terms),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 5,
                                overflow = TextOverflow.Ellipsis
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Open source page",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Guide Card
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenPage(2) }
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "How to use this quick reference",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Safety, scope and source notes • pages 2-3",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Browse by chapter",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            items(catalog.chapters, key = { it.number }) { chapter ->
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenPage(chapter.startPage) }
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Chapter " + chapter.number + ": " + chapter.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = chapter.entryCount.toString() + " condition entries • pages " +
                                chapter.startPage + "-" + chapter.endPage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Source: " + catalog.publisher + ", " + catalog.edition +
                        ". Each search result includes its original quick-reference page number.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun StgQuickReferencePageScreen(
    catalog: StgQuickReferenceCatalog,
    page: StgQuickReferencePage,
    contentPadding: PaddingValues,
    onBack: () -> Unit,
    onSelectPage: (Int) -> Unit
) {
    var showSourceLayout by rememberSaveable(page.number) { mutableStateOf(false) }
    var sourceBitmap by remember(page.number) { mutableStateOf<Bitmap?>(null) }
    var sourceLoadFailed by remember(page.number) { mutableStateOf(false) }
    val context = LocalContext.current

    if (showSourceLayout && sourceBitmap == null && !sourceLoadFailed) {
        LaunchedEffect(page.number) {
            runCatching {
                withContext(Dispatchers.IO) {
                    renderStgSourcePage(context, page.number)
                }
            }.onSuccess {
                sourceBitmap = it
            }.onFailure {
                sourceLoadFailed = true
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(contentPadding)
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onBack,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "Back to STG search",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = "Page " + page.number + " of " + catalog.pageCount,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        item {
            Text(
                text = page.chapterTitle,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        item {
            val isDark = isSystemInDarkTheme()
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDark) Color(0xFF3E2B18) else Color(0xFFFFF3E0)
                ),
                border = BorderStroke(1.dp, if (isDark) Color(0xFF634323) else Color(0xFFFFE0B2)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Quick-reference information. Use the full STG/NEMLIT, local protocols, clinical assessment and qualified prescribing authority.",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isDark) Color(0xFFFFE0B2) else Color(0xFF5D4037)
                )
            }
        }

        item {
            Button(
                onClick = { showSourceLayout = !showSourceLayout },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(
                    text = if (showSourceLayout) "Show readable text" else "View original PDF page",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }

        if (showSourceLayout) {
            if (sourceLoadFailed) {
                item {
                    Text(
                        text = "The original page image could not be rendered. The searchable text remains available.",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            } else if (sourceBitmap == null) {
                item {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth().height(6.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            } else {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Image(
                            bitmap = sourceBitmap!!.asImageBitmap(),
                            contentDescription = "Original STG/NEMLIT source page " + page.number,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                                .aspectRatio(
                                    sourceBitmap!!.width.toFloat() / sourceBitmap!!.height.toFloat()
                                ),
                            contentScale = ContentScale.FillBounds
                        )
                    }
                }
            }
        } else {
            item {
                StgStructuredContent(
                    pageText = page.text,
                    pageNumber = page.number,
                    sourceFile = catalog.sourceFile
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(
                    onClick = { onSelectPage(page.number - 1) },
                    enabled = page.number > 1,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Text(
                        "‹ Previous page",
                        color = if (page.number > 1) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = { onSelectPage(page.number + 1) },
                    enabled = page.number < catalog.pageCount,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Next page ›", color = MaterialTheme.colorScheme.onPrimary)
                }
            }
        }
    }
}

@Composable
private fun StgHeroIllustration(
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val circleColor = if (isDark) Color(0xFF1B3D44) else Color(0xFFD8F2F5)
    val cardColor = MaterialTheme.colorScheme.surface

    Box(
        modifier = modifier.size(width = 120.dp, height = 110.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = circleColor,
                radius = size.minDimension / 2.1f,
                center = Offset(size.width * 0.55f, size.height * 0.5f)
            )
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = cardColor,
            shadowElevation = 2.dp,
            modifier = Modifier.size(width = 54.dp, height = 62.dp)
        ) {
            Column(
                modifier = Modifier.padding(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("📖", style = MaterialTheme.typography.headlineMedium)
            }
        }
    }
}

private fun referenceSnippet(text: String, terms: List<String>): String {
    val normalized = text.replace(Regex("\\s+"), " ").trim()
    val firstMatch = terms
        .map { term -> normalized.indexOf(term, ignoreCase = true) }
        .filter { it >= 0 }
        .minOrNull() ?: 0
    val start = (firstMatch - 90).coerceAtLeast(0)
    val end = (firstMatch + 260).coerceAtMost(normalized.length)
    val prefix = if (start > 0) "... " else ""
    val suffix = if (end < normalized.length) " ..." else ""
    return prefix + normalized.substring(start, end) + suffix
}

private fun renderStgSourcePage(context: Context, pageNumber: Int): Bitmap {
    val sourcePdf = File(context.cacheDir, "stg_nemlit_2026_quick_reference.pdf")
    if (!sourcePdf.exists() || sourcePdf.length() == 0L) {
        context.assets.open("stg/stg_nemlit_2026_quick_reference.pdf").use { input ->
            sourcePdf.outputStream().use { output -> input.copyTo(output) }
        }
    }

    val descriptor = ParcelFileDescriptor.open(
        sourcePdf,
        ParcelFileDescriptor.MODE_READ_ONLY
    )
    val renderer = PdfRenderer(descriptor)
    try {
        require(pageNumber in 1..renderer.pageCount)
        val page = renderer.openPage(pageNumber - 1)
        try {
            val maxWidth = context.resources.displayMetrics.widthPixels
            val scale = (maxWidth.toFloat() / page.width).coerceIn(1f, 2f)
            val width = (page.width * scale).toInt().coerceAtLeast(1)
            val height = (page.height * scale).toInt().coerceAtLeast(1)
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            bitmap.eraseColor(android.graphics.Color.WHITE)
            page.render(
                bitmap,
                null,
                null,
                PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY
            )
            return bitmap
        } finally {
            page.close()
        }
    } finally {
        renderer.close()
        descriptor.close()
    }
}

internal data class StgSection(
    val title: String,
    val content: String,
    val type: StgSectionType
)

internal enum class StgSectionType {
    FIRST_LINE,
    SECOND_LINE,
    THIRD_LINE,
    OTHER_MEDICINES,
    BASELINE_TESTS,
    NON_DRUG_CARE,
    CRITICAL_REFERRAL,
    GENERAL_NOTE
}

private fun parseStgPageContent(rawText: String): List<StgSection> {
    val lines = rawText.split("\n").map { it.trim() }.filter { it.isNotBlank() }
    val sections = mutableListOf<StgSection>()

    var currentTitle = "Overview"
    var currentBody = StringBuilder()

    val keywords = listOf(
        "First line", "Second line", "Third line", "Other medicines",
        "Baseline tests", "Non-drug care", "Critical / referral", "Source section"
    )

    for (line in lines) {
        val matchedKeyword = keywords.firstOrNull { line.startsWith(it, ignoreCase = true) }
        if (matchedKeyword != null) {
            if (currentBody.isNotEmpty()) {
                sections.add(StgSection(currentTitle, currentBody.toString().trim(), sectionTypeOf(currentTitle)))
                currentBody = StringBuilder()
            }
            currentTitle = matchedKeyword
            val remainder = line.substring(matchedKeyword.length).trim().removePrefix(":").trim()
            if (remainder.isNotEmpty()) {
                currentBody.append(remainder).append(" ")
            }
        } else {
            currentBody.append(line).append(" ")
        }
    }
    if (currentBody.isNotEmpty()) {
        sections.add(StgSection(currentTitle, currentBody.toString().trim(), sectionTypeOf(currentTitle)))
    }
    return sections
}

private fun sectionTypeOf(title: String): StgSectionType {
    return when {
        title.contains("First line", true) -> StgSectionType.FIRST_LINE
        title.contains("Second line", true) -> StgSectionType.SECOND_LINE
        title.contains("Third line", true) -> StgSectionType.THIRD_LINE
        title.contains("Other medicines", true) -> StgSectionType.OTHER_MEDICINES
        title.contains("Baseline tests", true) -> StgSectionType.BASELINE_TESTS
        title.contains("Non-drug care", true) -> StgSectionType.NON_DRUG_CARE
        title.contains("Critical", true) -> StgSectionType.CRITICAL_REFERRAL
        else -> StgSectionType.GENERAL_NOTE
    }
}

@Composable
private fun StgStructuredContent(pageText: String, pageNumber: Int, sourceFile: String) {
    val sections = remember(pageText) { parseStgPageContent(pageText) }
    val isDark = isSystemInDarkTheme()

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("📚", style = MaterialTheme.typography.titleMedium)
                Column {
                    Text(
                        text = "Source page $pageNumber • $sourceFile",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Structured Clinical Guidelines View",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (sections.isEmpty()) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = pageText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 22.sp,
                    modifier = Modifier.padding(20.dp)
                )
            }
        } else {
            sections.forEach { section ->
                val (cardBg, borderColor, iconEmoji, titleColor) = if (isDark) {
                    when (section.type) {
                        StgSectionType.FIRST_LINE -> Quad(Color(0xFF1B3828), Color(0xFF2C563D), "🟢", Color(0xFF81C784))
                        StgSectionType.SECOND_LINE -> Quad(Color(0xFF182D42), Color(0xFF264566), "🔵", Color(0xFF64B5F6))
                        StgSectionType.THIRD_LINE, StgSectionType.OTHER_MEDICINES -> Quad(Color(0xFF153331), Color(0xFF21524F), "💊", Color(0xFF4DB6AC))
                        StgSectionType.BASELINE_TESTS -> Quad(Color(0xFF281F38), Color(0xFF3F3158), "📊", Color(0xFFB388FF))
                        StgSectionType.NON_DRUG_CARE -> Quad(Color(0xFF1B3828), Color(0xFF2C563D), "🩺", Color(0xFF81C784))
                        StgSectionType.CRITICAL_REFERRAL -> Quad(Color(0xFF3D1B1E), Color(0xFF5E2A2E), "⚠️", Color(0xFFE57373))
                        else -> Quad(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.outlineVariant, "📖", MaterialTheme.colorScheme.onSurface)
                    }
                } else {
                    when (section.type) {
                        StgSectionType.FIRST_LINE -> Quad(Color(0xFFE8F5E9), Color(0xFFCDEAD8), "🟢", Color(0xFF2E7D32))
                        StgSectionType.SECOND_LINE -> Quad(Color(0xFFE3F2FD), Color(0xFFBBDEFB), "🔵", Color(0xFF1565C0))
                        StgSectionType.THIRD_LINE, StgSectionType.OTHER_MEDICINES -> Quad(Color(0xFFE0F2F1), Color(0xFFB2DFDB), "💊", Color(0xFF008099))
                        StgSectionType.BASELINE_TESTS -> Quad(Color(0xFFEDE7F6), Color(0xFFD1C4E9), "📊", Color(0xFF512DA8))
                        StgSectionType.NON_DRUG_CARE -> Quad(Color(0xFFE8F5E9), Color(0xFFCDEAD8), "🩺", Color(0xFF2E7D32))
                        StgSectionType.CRITICAL_REFERRAL -> Quad(Color(0xFFFFEBEE), Color(0xFFFFCDD2), "⚠️", Color(0xFFC62828))
                        else -> Quad(Color.White, Color(0xFFE6EEF2), "📖", Color(0xFF002B36))
                    }
                }

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    border = BorderStroke(1.dp, borderColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(iconEmoji, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = section.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = titleColor
                            )
                        }
                        Text(
                            text = section.content,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 22.sp
                        )
                    }
                }
            }
        }
    }
}

private data class Quad(val bg: Color, val border: Color, val emoji: String, val titleColor: Color)

@Preview(showBackground = true)
@Composable
private fun StgLookupScreenPreview() {
    StgLookupScreen(contentPadding = PaddingValues(0.dp))
}
