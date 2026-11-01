package com.abbymedics.app

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

private const val FACILITY_REVIEW_DATE = "2026-10-30"

internal data class HealthFacility(
    val name: String,
    val type: String,
    val region: String,
    val address: String? = null,
    val phone: String? = null,
    val sourceName: String,
    val sourceUrl: String? = null,
    val lastVerifiedDate: String? = null
)

private val healthFacilities = listOf(
    HealthFacility(
        name = "Muhimbili National Hospital (MNH)",
        type = "Hospital",
        region = "Dar es Salaam",
        address = "Upanga, Dar es Salaam",
        phone = "+255 22 215 1367",
        sourceName = "Muhimbili National Hospital",
        sourceUrl = "https://www.mnh.or.tz/social-welfare/medical-social-work-training",
        lastVerifiedDate = FACILITY_REVIEW_DATE
    ),
    HealthFacility(
        name = "Aga Khan Hospital",
        type = "Hospital",
        region = "Dar es Salaam",
        address = "Ocean Road / Barack Obama Road, Dar es Salaam",
        phone = "+255 22 211 5151",
        sourceName = "Aga Khan Health Services, Tanzania",
        sourceUrl = "https://agakhanhospitals.org/en/dar-es-salaam",
        lastVerifiedDate = FACILITY_REVIEW_DATE
    ),
    HealthFacility(
        name = "Benjamin Mkapa Hospital",
        type = "Hospital",
        region = "Dodoma",
        address = "Dodoma",
        phone = "+255 735 000 002",
        sourceName = "Benjamin Mkapa Hospital",
        sourceUrl = "https://www.bmh.or.tz/contact-us",
        lastVerifiedDate = FACILITY_REVIEW_DATE
    ),
    HealthFacility(
        name = "Bugando Medical Centre",
        type = "Hospital",
        region = "Mwanza",
        address = "Wurzburg Road, Mwanza",
        phone = "+255 28 250 0799",
        sourceName = "Bugando Medical Centre",
        sourceUrl = "https://bmc.or.tz/public/",
        lastVerifiedDate = FACILITY_REVIEW_DATE
    ),
    HealthFacility(
        name = "Kilimanjaro Christian Medical Centre (KCMC)",
        type = "Hospital",
        region = "Kilimanjaro",
        address = "Moshi, Kilimanjaro Region",
        phone = "+255 27 275 4377",
        sourceName = "Kilimanjaro Christian Medical Centre",
        sourceUrl = "https://www.kcmc.ac.tz/directorates/management",
        lastVerifiedDate = FACILITY_REVIEW_DATE
    ),
    HealthFacility(
        name = "Mbeya Zonal Referral Hospital",
        type = "Hospital",
        region = "Mbeya",
        address = "Sisimba, Uzunguni Street, Mbeya",
        sourceName = "Mbeya Zonal Referral Hospital",
        sourceUrl = "https://www.mzrh.go.tz/home/",
        lastVerifiedDate = FACILITY_REVIEW_DATE
    ),
    HealthFacility(
        name = "Mnazi Mmoja Hospital",
        type = "Hospital",
        region = "Zanzibar",
        sourceName = "No current authoritative facility contact listing found"
    ),
    HealthFacility(
        name = "City Pharmacy Ltd",
        type = "Pharmacy",
        region = "Dar es Salaam",
        sourceName = "No current authoritative listing found"
    ),
    HealthFacility(
        name = "Good Hope Pharmacy",
        type = "Pharmacy",
        region = "Dar es Salaam",
        address = "Pugu, Gongolamboto, Ilala, Dar es Salaam",
        sourceName = "Tanzania Medicines and Medical Devices Authority (TMDA)",
        sourceUrl = "https://www.tmda.go.tz/pages/eastern-zone-pharmacies",
        lastVerifiedDate = FACILITY_REVIEW_DATE
    ),
    HealthFacility(
        name = "Mwanza Central Pharmacy",
        type = "Pharmacy",
        region = "Mwanza",
        sourceName = "No current authoritative listing found"
    ),
    HealthFacility(
        name = "Dodoma Apex Pharmacy",
        type = "Pharmacy",
        region = "Dodoma",
        sourceName = "No current authoritative listing found"
    )
)

@Composable
internal fun TanzaniaHealthMapScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("All") }

    val filteredFacilities = healthFacilities.filter { facility ->
        val matchesCategory = selectedCategory == "All" ||
            facility.type.equals(selectedCategory, ignoreCase = true)
        val query = searchQuery.trim()
        val matchesQuery = query.isEmpty() || listOfNotNull(
            facility.name,
            facility.region,
            facility.address
        ).any { it.contains(query, ignoreCase = true) }
        matchesCategory && matchesQuery
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Column {
                    Text(
                        text = "Tanzania Facility Directory",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "A fixed list of selected facilities",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                Text(
                    text = "This directory is not a live nearby search. Search filters the 11 saved listings. External maps open only for entries with a verified address; confirm details with the facility before travelling.",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search facility or region") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Hospital", "Pharmacy").forEach { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(category) }
                    )
                }
            }

            Text(
                text = "Showing ${filteredFacilities.size} of ${healthFacilities.size} listings",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            filteredFacilities.forEach { facility ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = facility.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                color = if (facility.type == "Hospital") MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.tertiaryContainer,
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(
                                    text = facility.type,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Text("Region: ${facility.region}", style = MaterialTheme.typography.bodySmall)
                        if (facility.address != null) {
                            Text("Address: ${facility.address}", style = MaterialTheme.typography.bodySmall)
                        } else {
                            Text(
                                "Address, phone and opening hours have not been verified.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        Text(
                            text = facility.lastVerifiedDate?.let { "Last verified: $it" }
                                ?: "Last verified: Not verified",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (facility.sourceUrl != null) {
                            TextButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(
                                            Intent(Intent.ACTION_VIEW, Uri.parse(facility.sourceUrl))
                                        )
                                    }
                                },
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                            ) {
                                Text("Source: ${facility.sourceName}")
                            }
                        } else {
                            Text(
                                text = "Source: ${facility.sourceName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (facility.phone != null) {
                                OutlinedButton(
                                    onClick = {
                                        val number = facility.phone.replace(" ", "")
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number")))
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Call, contentDescription = null)
                                    Text("Call", modifier = Modifier.padding(start = 4.dp))
                                }
                            }
                            if (facility.address != null) {
                                Button(
                                    onClick = {
                                        val query = Uri.encode("${facility.name}, ${facility.address}")
                                        val mapUri = Uri.parse("geo:0,0?q=$query")
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, mapUri))
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.LocationOn, contentDescription = null)
                                    Text("Open in Maps", modifier = Modifier.padding(start = 4.dp))
                                }
                            }
                        }
                    }
                }
            }

            if (filteredFacilities.isEmpty()) {
                Text(
                    text = "No saved listings match this search.",
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
