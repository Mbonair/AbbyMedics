package com.abbymedics.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private enum class DemoReviewStatus(val title: String, val explanation: String) {
    WAITING(
        title = "Awaiting demo review",
        explanation = "This fictional case is waiting in the sample queue."
    ),
    COMPLETED(
        title = "Demo review complete",
        explanation = "Simulation only — no medication plan was reviewed or approved."
    ),
    CHANGES_REQUESTED(
        title = "Demo changes requested",
        explanation = "Simulation only — nothing was sent to a patient or saved as a real review."
    )
}

@Composable
internal fun PharmacistReviewDemoScreen(
    contentPadding: PaddingValues,
    onBack: () -> Unit
) {
    var statusName by rememberSaveable { mutableStateOf(DemoReviewStatus.WAITING.name) }
    val status = DemoReviewStatus.valueOf(statusName)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Review workspace",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
        item {
            OutlinedButton(onClick = onBack) {
                Text("Back to Profile")
            }
        }
        item { DemoNotice() }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Fictional case AM-001",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text("Sample review request")
                    Text(
                        text = "This case contains no patient identity, medicine, strength, or treatment instructions.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = status.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(status.explanation, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Try the workflow",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "These controls change only the sample status on this screen. They do not approve treatment or contact anyone.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(
                        onClick = { statusName = DemoReviewStatus.COMPLETED.name },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = status != DemoReviewStatus.COMPLETED
                    ) {
                        Text("Mark sample review complete")
                    }
                    OutlinedButton(
                        onClick = { statusName = DemoReviewStatus.CHANGES_REQUESTED.name },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = status != DemoReviewStatus.CHANGES_REQUESTED
                    ) {
                        Text("Request sample changes")
                    }
                    OutlinedButton(
                        onClick = { statusName = DemoReviewStatus.WAITING.name },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = status != DemoReviewStatus.WAITING
                    ) {
                        Text("Reset sample case")
                    }
                }
            }
        }
    }
}