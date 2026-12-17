package com.nangalsanjh.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore

private data class ReviewItem(
    val seekerName: String,
    val rating: Float,
    val comment: String,
    val timeStamp: Long
)

/** Latest reviews of a worker (from the "reviews" collection). Shows nothing if there are none. */
@Composable
fun WorkerReviewsSection(workerUid: String) {
    var reviews by remember(workerUid) { mutableStateOf<List<ReviewItem>>(emptyList()) }

    LaunchedEffect(workerUid) {
        if (workerUid.isEmpty()) return@LaunchedEffect
        FirebaseFirestore.getInstance().collection("reviews")
            .whereEqualTo("workerUid", workerUid)
            .limit(30)
            .get()
            .addOnSuccessListener { snap ->
                reviews = snap.documents.map { d ->
                    ReviewItem(
                        seekerName = d.getString("seekerName") ?: "",
                        rating = (d.getDouble("rating") ?: 0.0).toFloat(),
                        comment = d.getString("comment") ?: "",
                        timeStamp = d.getLong("timeStamp") ?: 0L
                    )
                }.sortedByDescending { it.timeStamp }.take(5)
            }
    }

    if (reviews.isEmpty()) return

    Column {
        Text(
            tr("Reviews"),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
        Spacer(Modifier.height(6.dp))
        reviews.forEach { r ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    repeat(5) { i ->
                        Icon(
                            Icons.Default.Star,
                            contentDescription = null,
                            tint = if (i < r.rating.toInt()) Color(0xFFF59F00)
                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        r.seekerName.ifEmpty { "Customer" },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.weight(1f))
                    if (r.timeStamp > 0L) {
                        Text(
                            getTimeAgo(r.timeStamp),
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }
                if (r.comment.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    TranslatableText(r.comment, fontSize = 12.sp)
                }
            }
        }
    }
}
