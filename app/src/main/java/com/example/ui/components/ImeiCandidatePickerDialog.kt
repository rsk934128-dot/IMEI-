package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ImeiValidator
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StatusInvalidAccent
import com.example.ui.theme.StatusValidAccent

@Composable
fun ImeiCandidatePickerDialog(
    candidates: List<String>,
    title: String = "একাধিক IMEI পাওয়া গেছে",
    onSelectSingle: (String) -> Unit,
    onFillBoth: ((first: String, second: String) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "ছবি থেকে নিচের ১৫-ডিজিট নম্বরগুলো পাওয়া গেছে। যেটি যাচাই করতে চান ট্যাপ করুন:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                candidates.forEachIndexed { idx, digits ->
                    val isValid = ImeiValidator.analyze(digits).isLuhnValid
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(
                            1.dp,
                            if (isValid) StatusValidAccent.copy(alpha = 0.5f)
                            else StatusInvalidAccent.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectSingle(digits) }
                            .testTag("imei_candidate_$idx")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isValid) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline,
                                contentDescription = null,
                                tint = if (isValid) StatusValidAccent else StatusInvalidAccent,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = digits,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    text = if (isValid) "Luhn বৈধ (প্রস্তাবিত)" else "Luhn চেকসাম মেলেনি",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isValid) StatusValidAccent else StatusInvalidAccent
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (onFillBoth != null && candidates.size >= 2) {
                Button(
                    onClick = { onFillBoth(candidates[0], candidates[1]) },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("fill_both_imeis_button")
                ) {
                    Text("দুটিই বসাও (IMEI 1 ও 2)")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল")
            }
        }
    )
}
