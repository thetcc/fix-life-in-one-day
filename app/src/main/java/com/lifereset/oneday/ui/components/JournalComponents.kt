package com.lifereset.oneday.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.lifereset.oneday.ui.theme.PaperColors
import com.lifereset.oneday.util.HandwritingPhotoHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun PaperCard(
    modifier: Modifier = Modifier,
    containerColor: Color = PaperColors.PaperCard,
    borderColor: Color = PaperColors.PaperBorder,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun JournalPromptField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    minLines: Int = 2,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = PaperColors.InkCharcoal
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                if (placeholder.isNotEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PaperColors.InkSepia.copy(alpha = 0.65f)
                    )
                }
            },
            minLines = minLines,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PaperColors.ForestSage,
                unfocusedBorderColor = PaperColors.PaperBorder,
                focusedContainerColor = PaperColors.PaperCard,
                unfocusedContainerColor = PaperColors.IvoryBackground
            )
        )
    }
}

@Composable
fun CompactPhotoButton(
    photoCount: Int,
    onCaptureClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(PaperColors.ParchmentSurface)
            .clickable(onClick = onCaptureClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.CameraAlt,
            contentDescription = "拍照留档",
            tint = PaperColors.ForestSage,
            modifier = Modifier.size(16.dp)
        )
        if (photoCount > 0) {
            Text(
                text = "$photoCount",
                style = MaterialTheme.typography.labelMedium,
                color = PaperColors.ForestSage
            )
        }
    }
}

@Composable
fun PhotoThumbnailRow(
    photoPaths: List<String>,
    modifier: Modifier = Modifier
) {
    if (photoPaths.isEmpty()) return
    var previewPath by remember { mutableStateOf<String?>(null) }
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(photoPaths) { path ->
            HandwritingThumbnail(
                path = path,
                onClick = { previewPath = path }
            )
        }
    }
    previewPath?.let { path ->
        FullScreenPhotoDialog(
            path = path,
            onDismiss = { previewPath = null }
        )
    }
}

@Composable
fun HandwritingPhotoStrip(
    photoPaths: List<String>,
    onCaptureClick: () -> Unit,
    buttonLabel: String = "拍照保存手写纸张",
    modifier: Modifier = Modifier
) {
    var previewPath by remember { mutableStateOf<String?>(null) }

    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = onCaptureClick,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, PaperColors.ForestSage),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = PaperColors.ForestSage)
        ) {
            Icon(
                imageVector = Icons.Outlined.CameraAlt,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = buttonLabel)
        }

        if (photoPaths.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(photoPaths) { path ->
                    HandwritingThumbnail(
                        path = path,
                        onClick = { previewPath = path }
                    )
                }
            }
        }
    }

    previewPath?.let { path ->
        FullScreenPhotoDialog(
            path = path,
            onDismiss = { previewPath = null }
        )
    }
}

@Composable
fun HandwritingThumbnail(
    path: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bitmap by produceState<Bitmap?>(initialValue = null, key1 = path) {
        value = withContext(Dispatchers.IO) {
            HandwritingPhotoHelper.decodeSampledBitmap(path, maxSizePx = 320)
        }
    }

    Box(
        modifier = modifier
            .size(84.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(PaperColors.ParchmentSurface)
            .border(1.dp, PaperColors.PaperBorder, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!.asImageBitmap(),
                contentDescription = "手写笔记照片",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = "手写页",
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

@Composable
fun FullScreenPhotoDialog(
    path: String,
    onDismiss: () -> Unit
) {
    val bitmap by produceState<Bitmap?>(initialValue = null, key1 = path) {
        value = withContext(Dispatchers.IO) {
            HandwritingPhotoHelper.decodeSampledBitmap(path, maxSizePx = 1600)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.88f))
                .padding(16.dp)
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap!!.asImageBitmap(),
                    contentDescription = "手写笔记大图",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .align(Alignment.Center)
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "关闭",
                    tint = Color.White
                )
            }
        }
    }
}
