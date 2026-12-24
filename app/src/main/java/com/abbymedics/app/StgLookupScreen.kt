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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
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
import java.util.Locale

@Composable
internal fun StgLookupScreen(
    contentPadding: PaddingValues,
    initialPageNumber: Int? = null,
    onInitialPageHandled: () -> Unit = {}
) {
    val context = LocalContext.current
    var catalog by remember { mutableStateOf<StgQuickReferenceCatalog?>(null) }
    var loadFailed by remember { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedPageNumber by rememberSaveable { mutableStateOf<Int?>(null) }
    var selectedChapterNumber by rememberSaveable { mutableStateOf<Int?>(null) }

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
    LaunchedEffect(loadedCatalog, initialPageNumber, onInitialPageHandled) {
        val requestedPage = initialPageNumber ?: return@LaunchedEffect
        val currentCatalog = loadedCatalog ?: return@LaunchedEffect
        if (currentCatalog.pages.any { it.number == requestedPage }) {
            selectedChapterNumber = null
            selectedPageNumber = requestedPage
            onInitialPageHandled()
        }
    }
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
                    text = "The STG/NEMLIT index could not be loaded. Close and reopen this tab.",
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
                    text = "Loading the complete Tanzania STG/NEMLIT...",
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
        val selectedChapter = loadedCatalog.chapters.firstOrNull {
            it.number == selectedChapterNumber
        }
        if (selectedPage != null) {
            StgQuickReferencePageScreen(
                catalog = loadedCatalog,
                page = selectedPage,
                contentPadding = contentPadding,
                onBack = { selectedPageNumber = null },
                onSelectPage = { selectedPageNumber = it }
            )
        } else if (selectedChapter != null) {
            StgChapterTopicsScreen(
                catalog = loadedCatalog,
                chapter = selectedChapter,
                contentPadding = contentPadding,
                onBack = { selectedChapterNumber = null },
                onOpenPage = { selectedPageNumber = it }
            )
        } else {
            StgQuickReferenceBrowseScreen(
                catalog = loadedCatalog,
                contentPadding = contentPadding,
                searchQuery = searchQuery,
                onSearchQueryChange = { searchQuery = it },
                onOpenChapter = { selectedChapterNumber = it },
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
    onOpenChapter: (Int) -> Unit,
    onOpenPage: (Int) -> Unit
) {
    val terms = normalizeSearchableText(searchQuery).split(Regex("\\s+")).filter { it.isNotBlank() }
    val chapterTitles = remember(catalog) { catalog.chapters.associate { it.number to it.title } }
    val searchableTopics = remember(catalog) {
        catalog.topics.map { topic ->
            topic to normalizeSearchableText(
                "${topic.code} ${topic.title} ${chapterTitles[topic.chapterNumber].orEmpty()}"
            )
        }
    }
    val searchablePages = remember(catalog) {
        catalog.pages.asSequence()
            .filter { it.number > 30 }
            .map { page -> page to normalizeSearchableText(page.text) }
            .toList()
    }
    val matchingTopics = if (terms.isEmpty()) {
        emptyList()
    } else {
        searchableTopics.filter { (_, searchableText) ->
            terms.all { term -> searchableText.contains(term) }
        }.map { it.first }
    }
    val matchingPages = if (terms.isEmpty()) {
        emptyList()
    } else {
        searchablePages.filter { (_, searchableText) ->
            terms.all { term -> searchableText.contains(term) }
        }.map { it.first }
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
                            catalog.printedPageCount + " numbered pages • " +
                            catalog.entryCount + " condition/subcondition topics • " +
                            catalog.chapterCount + " chapters",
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
                        text = catalog.safetyNotice,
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
                            text = "Search Full STG/NEMLIT",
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
                                "Search any condition, subcondition, medicine, dose or keyword...",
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
                        modifier = Modifier.fillMaxWidth().bringFocusedInputIntoView(),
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
                    text = matchingTopics.size.toString() + " contents topics • " +
                        matchingPages.size + " full-text source pages",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            if (matchingTopics.isEmpty() && matchingPages.isEmpty()) {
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
            }

            if (matchingTopics.isNotEmpty()) {
                item {
                    Text(
                        "Condition and subcondition headings",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                items(matchingTopics, key = { "${it.code}_${it.pdfPage}" }) { topic ->
                    val chapterTitle = catalog.chapters.firstOrNull { it.number == topic.chapterNumber }?.title.orEmpty()
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenPage(topic.pdfPage) }
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${topic.code} • $chapterTitle • STG p. ${topic.printedPage} • PDF p. ${topic.pdfPage}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = topic.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Open original guideline page",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (matchingPages.isNotEmpty()) {
                item {
                    Text(
                        "Full-text source pages",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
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
                                    text = page.chapterTitle +
                                        (page.printedPage?.let { " • STG p. $it" } ?: "") +
                                        " • PDF p. ${page.number}",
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
                            text = "About the official source",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                            text = "7th Edition 2026 • numbered pages map to the original PDF",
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
                        .clickable { onOpenChapter(chapter.number) }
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
                            text = chapter.entryCount.toString() + " topics/subtopics • STG pages " +
                                chapter.printedStartPage + "-" + chapter.printedEndPage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Source: " + catalog.publisher + ", " + catalog.edition +
                        ". Printed STG page numbers and PDF page numbers are shown on results.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun StgChapterTopicsScreen(
    catalog: StgQuickReferenceCatalog,
    chapter: com.abbymedics.app.data.StgQuickReferenceChapter,
    contentPadding: PaddingValues,
    onBack: () -> Unit,
    onOpenPage: (Int) -> Unit
) {
    val topics = catalog.topics.filter { it.chapterNumber == chapter.number }
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(contentPadding)
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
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
                Text("Back to all chapters", color = MaterialTheme.colorScheme.onSurface)
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Chapter ${chapter.number}: ${chapter.title}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${topics.size} official contents headings and subheadings • STG pages ${chapter.printedStartPage}-${chapter.printedEndPage}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        items(topics, key = { "${it.code}_${it.pdfPage}" }) { topic ->
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenPage(topic.pdfPage) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = topic.code,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = topic.title,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "STG page ${topic.printedPage} • PDF page ${topic.pdfPage}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open source page",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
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
    var showSourceLayout by rememberSaveable(page.number) { mutableStateOf(page.text.length < 300) }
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
                        text = page.printedPage?.let { "STG p. $it • PDF p. ${page.number}" }
                            ?: "PDF p. ${page.number} of ${catalog.pageCount}",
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
                    text = "Search uses extracted text, so labels embedded in some diagrams and flowcharts may not appear in results. Open the original PDF page to review the complete layout. This app does not diagnose or authorize prescribing.",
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
                    text = if (showSourceLayout) "Show extracted text" else "View original PDF page",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }

        if (showSourceLayout) {
            if (sourceLoadFailed) {
                item {
                    Text(
                        text = "The original page image could not be rendered. Extracted text may omit image-based diagrams; consult the official PDF or printed STG.",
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
                    printedPage = page.printedPage,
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

private fun normalizeSearchableText(text: String): String = text
    .lowercase(Locale.ROOT)
    .replace("sj�gren�s", "sjogrens")
    .replace("wernicke�s", "wernickes")
    .replace('�', ' ')
    .replace(Regex("[^\\p{L}\\p{N}]+"), " ")
    .trim()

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
    val sourcePdf = File(context.cacheDir, "stg_nemlit_7th_edition_2026.pdf")
    if (!sourcePdf.exists() || sourcePdf.length() == 0L) {
        context.assets.open("stg/stg_nemlit_7th_edition_2026.pdf").use { input ->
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

@Composable
private fun StgStructuredContent(pageText: String, pageNumber: Int, printedPage: Int?, sourceFile: String) {
    val textBlocks = remember(pageText) { parseStgTextBlocks(pageText) }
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
                        text = (printedPage?.let { "STG page $it • " } ?: "") +
                            "PDF page $pageNumber • $sourceFile",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Extracted source text • compare with the original PDF",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (textBlocks.isEmpty()) {
                Text(
                    text = "No selectable text on this page. Open the original PDF page above.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(18.dp)
                )
            } else {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    textBlocks.forEach { block -> StgFormattedTextBlock(block) }
                }
            }
        }
    }
}

private enum class StgTextKind { CHAPTER, TITLE, SECTION, SUBHEADING, BULLET, NOTE, WARNING, PARAGRAPH }

private data class StgTextBlock(
    val text: String,
    val kind: StgTextKind,
    val label: String? = null
)

private val stgChapterPattern = Regex("^CHAPTER\\s+.+$", RegexOption.IGNORE_CASE)
private val stgSectionPattern = Regex("^\\d+(?:\\.\\d+)+\\s+.+$")
private val stgRomanHeadingPattern = Regex("^(?:i{1,3}|iv|v|vi{0,3}|ix|x)\\.\\s+.+$", RegexOption.IGNORE_CASE)
private val stgBulletPattern = Regex("^[•●▪◦*–—-]\\s*(.+)$")
private val stgLabelPattern = Regex("^(NOTE|WARNING|CAUTION|IMPORTANT|CONTRAINDICATIONS?|PRECAUTIONS?)\\b\\s*[:.\\-]?\\s*(.*)$", RegexOption.IGNORE_CASE)
private val stgMedicinePattern = Regex(
    "\\b(?:" + listOf(
        "acetazolamide", "acyclovir", "adrenaline", "albendazole", "amitriptyline", "amlodipine",
        "amoxicillin", "ampicillin", "artemether-lumefantrine", "artesunate", "aspirin", "atenolol",
        "atropine", "azithromycin", "benzathine penicillin", "benzylpenicillin", "calcium gluconate",
        "carbamazepine", "cefadroxil", "cefixime", "cefotaxime", "ceftriaxone", "cefuroxime",
        "chloramphenicol", "chlorhexidine", "chlorpheniramine", "ciprofloxacin", "clindamycin",
        "clotrimazole", "cloxacillin", "co-trimoxazole", "dexamethasone", "diazepam", "diclofenac",
        "digoxin", "doxycycline", "efavirenz", "enalapril", "erythromycin", "ethambutol", "fluconazole",
        "fluoxetine", "folic acid", "furosemide", "gentamicin", "glibenclamide", "glucose", "haloperidol",
        "heparin", "hydralazine", "hydrocortisone", "ibuprofen", "insulin", "isoniazid", "itraconazole",
        "ivermectin", "ketamine", "ketoconazole", "labetalol", "lamivudine", "levetiracetam", "lidocaine",
        "lignocaine", "lithium", "loratadine", "losartan", "magnesium sulfate", "mebendazole", "metformin",
        "methotrexate", "metoclopramide", "metronidazole", "miconazole", "morphine", " naloxone ",
        "nevirapine", "nifedipine", "nitrofurantoin", "omeprazole", "ondansetron", "oxygen", "oxytocin",
        "paracetamol", "penicillin", "phenobarbital", "phenytoin", "prednisolone", "primaquine",
        "promethazine", "propranolol", "pyrazinamide", "quinine", "rifampicin", "salbutamol", "sertraline",
        "sodium bicarbonate", "sodium chloride", "spironolactone", "sulfadoxine-pyrimethamine", "tenofovir",
        "tetracycline", "thiamine", "tramadol", "trimethoprim", "zidovudine", "zinc"
    ).map { Regex.escape(it.trim()) }.sortedByDescending { it.length }.joinToString("|") + ")\\b",
    RegexOption.IGNORE_CASE
)
private val stgNumberPattern = Regex("\\b\\d+(?:[.,]\\d+)?\\b")

private fun parseStgTextBlocks(source: String): List<StgTextBlock> {
    val blocks = mutableListOf<StgTextBlock>()
    val paragraph = StringBuilder()

    fun flushParagraph() {
        if (paragraph.isEmpty()) return
        val text = paragraph.toString().trim()
        if (text.isNotEmpty()) blocks += classifyStgText(text)
        paragraph.clear()
    }

    source.lines().forEach { rawLine ->
        val line = rawLine.replace(Regex("\\s+"), " ").trim()
        if (line.isEmpty()) {
            flushParagraph()
            return@forEach
        }

        val bullet = stgBulletPattern.matchEntire(line)
        val label = stgLabelPattern.matchEntire(line)
        val structural = bullet != null || label != null ||
            stgChapterPattern.matches(line) || stgSectionPattern.matches(line) ||
            stgRomanHeadingPattern.matches(line) || isStgAllCapsHeading(line)

        if (!structural) {
            if (paragraph.isNotEmpty()) paragraph.append(' ')
            paragraph.append(line)
            return@forEach
        }

        flushParagraph()
        when {
            bullet != null -> blocks += StgTextBlock(bullet.groupValues[1].trim(), StgTextKind.BULLET)
            label != null -> {
                val labelText = label.groupValues[1].uppercase(Locale.ROOT)
                val body = label.groupValues[2].trim()
                val kind = if (labelText in setOf("NOTE", "IMPORTANT")) StgTextKind.NOTE else StgTextKind.WARNING
                blocks += StgTextBlock(body, kind, labelText)
            }
            else -> blocks += classifyStgText(line)
        }
    }
    flushParagraph()
    return blocks
}

private fun classifyStgText(text: String): StgTextBlock {
    if (stgChapterPattern.matches(text)) return StgTextBlock(text, StgTextKind.CHAPTER)
    if (stgSectionPattern.matches(text)) return StgTextBlock(text, StgTextKind.SECTION)
    if (isStgAllCapsHeading(text)) return StgTextBlock(text, StgTextKind.TITLE)
    if (stgRomanHeadingPattern.matches(text) || isStgShortHeading(text)) {
        return StgTextBlock(text, StgTextKind.SUBHEADING)
    }
    val warning = Regex("\\b(?:warning|caution|contraindication|precaution|do not|must not|avoid)\\b", RegexOption.IGNORE_CASE)
    if (warning.containsMatchIn(text)) return StgTextBlock(text, StgTextKind.WARNING, "SAFETY NOTE")
    return StgTextBlock(text, StgTextKind.PARAGRAPH)
}

private fun isStgAllCapsHeading(text: String): Boolean =
    text.length <= 110 && text.any(Char::isLetter) && text == text.uppercase(Locale.ROOT) &&
        text.count(Char::isWhitespace) >= 1 && !stgChapterPattern.matches(text)

private fun isStgShortHeading(text: String): Boolean =
    text.length in 3..42 && text.count(Char::isWhitespace) in 1..5 &&
        text.firstOrNull()?.isUpperCase() == true &&
        text.lastOrNull() !in listOf('.', ',', ';', ':', '?', '!') &&
        !text.contains("•")

@Composable
private fun StgFormattedTextBlock(block: StgTextBlock) {
    val scheme = MaterialTheme.colorScheme
    val body = stgAnnotatedText(block.text, scheme.primary, scheme.tertiary)
    when (block.kind) {
        StgTextKind.CHAPTER -> Surface(
            shape = RoundedCornerShape(12.dp),
            color = scheme.primaryContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = block.text,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = scheme.onPrimaryContainer
            )
        }
        StgTextKind.TITLE -> Text(
            text = body,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = scheme.onSurface,
            lineHeight = 29.sp
        )
        StgTextKind.SECTION -> Text(
            text = body,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = scheme.onSurface,
            lineHeight = 28.sp
        )
        StgTextKind.SUBHEADING -> Text(
            text = body,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = scheme.primary,
            lineHeight = 25.sp
        )
        StgTextKind.BULLET -> Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalAlignment = Alignment.Top
        ) {
            Text("•", color = scheme.primary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Text(
                text = body,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge,
                color = scheme.onSurface,
                lineHeight = 25.sp
            )
        }
        StgTextKind.NOTE, StgTextKind.WARNING -> {
            val isWarning = block.kind == StgTextKind.WARNING
            val container = if (isWarning) scheme.errorContainer else scheme.tertiaryContainer
            val content = if (isWarning) scheme.onErrorContainer else scheme.onTertiaryContainer
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = container,
                border = BorderStroke(1.dp, if (isWarning) scheme.error.copy(alpha = 0.35f) else scheme.tertiary.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = block.label ?: if (isWarning) "CAUTION" else "NOTE",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isWarning) scheme.error else scheme.tertiary
                    )
                    if (block.text.isNotBlank()) {
                        Text(
                            text = body,
                            style = MaterialTheme.typography.bodyLarge,
                            color = content,
                            lineHeight = 24.sp
                        )
                    }
                }
            }
        }
        StgTextKind.PARAGRAPH -> Text(
            text = body,
            style = MaterialTheme.typography.bodyLarge,
            color = scheme.onSurface,
            lineHeight = 25.sp
        )
    }
}

private fun stgAnnotatedText(text: String, medicineColor: Color, doseColor: Color) = buildAnnotatedString {
    append(text)
    stgNumberPattern.findAll(text).forEach { match ->
        addStyle(SpanStyle(color = doseColor, fontWeight = FontWeight.SemiBold), match.range.first, match.range.last + 1)
    }
    stgMedicinePattern.findAll(text).forEach { match ->
        addStyle(SpanStyle(color = medicineColor, fontWeight = FontWeight.Bold), match.range.first, match.range.last + 1)
    }
    Regex("^\\d+(?:\\.\\d+)*").find(text)?.let { match ->
        addStyle(SpanStyle(color = medicineColor, fontWeight = FontWeight.ExtraBold), match.range.first, match.range.last + 1)
    }
}

@Preview(showBackground = true)
@Composable
private fun StgLookupScreenPreview() {
    StgLookupScreen(contentPadding = PaddingValues(0.dp))
}
