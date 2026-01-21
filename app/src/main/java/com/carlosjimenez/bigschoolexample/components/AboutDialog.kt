package com.carlosjimenez.bigschoolexample.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * About Dialog
 *
 * Shows app information
 */
@Composable
fun AboutDialog(
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "🍩 About",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column {
                Text(
                    text = "Simpsons Characters App",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Version: 1.0.0",
                    fontSize = 14.sp,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "A learning project built with:",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "• Jetpack Compose\n" +
                            "• Material 3 Design\n" +
                            "• Paging 3 (Infinite Scroll)\n" +
                            "• Retrofit\n" +
                            "• DataStore\n" +
                            "• Coil (Image Loading)\n" +
                            "• MVVM Architecture",
                    fontSize = 14.sp,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Data from: thesimpsonsapi.com",
                    fontSize = 12.sp,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        },
    )
}
