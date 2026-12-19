package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.theme.FrauncesDisplay

@Composable
fun InDevelopmentBanner(modifier: Modifier = Modifier) {
  Surface(
    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f),
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f)),
    modifier = modifier.fillMaxWidth().testTag("in_development_banner"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = Icons.Filled.Construction,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.tertiary,
        modifier = Modifier.size(20.dp),
      )
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = stringResource(R.string.in_development_label),
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onTertiaryContainer,
          fontWeight = FontWeight.SemiBold,
        )
        Text(
          text = stringResource(R.string.in_development_note),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.88f),
        )
      }
    }
  }
}

@Composable
fun LokuTameScriptCard(
  modifier: Modifier = Modifier,
  compact: Boolean = false,
) {
  var showFullScreen by remember { mutableStateOf(false) }

  Surface(
    onClick = { showFullScreen = true },
    color = MaterialTheme.colorScheme.surfaceContainerLowest,
    shape = RoundedCornerShape(20.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier.fillMaxWidth().testTag("loku_tame_script_card"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Loku-Tame Script Chart",
            style =
              if (compact) MaterialTheme.typography.titleMedium
              else MaterialTheme.typography.titleLarge.copy(fontFamily = FrauncesDisplay),
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "23 glyphs · voicing dots · y combines i + u · tap to zoom",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Spacer(Modifier.width(8.dp))
        SmallBadge(text = "Tap to zoom")
      }

      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .let { if (compact) it.aspectRatio(1.2f) else it.aspectRatio(1f) }
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF233B24)),
      ) {
        Image(
          painter = painterResource(R.drawable.loku_tame_script),
          contentDescription = "Talamik Loku-Tame 23-letter script chart",
          contentScale = ContentScale.Fit,
          modifier = Modifier.fillMaxSize(),
        )
        Surface(
          color = Color.Black.copy(alpha = 0.55f),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.ZoomIn,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = "Inspect",
              style = MaterialTheme.typography.labelSmall,
              color = Color.White,
            )
          }
        }
      }
    }
  }

  if (showFullScreen) {
    LokuTameFullScreenDialog(onDismiss = { showFullScreen = false })
  }
}

@Composable
private fun LokuTameFullScreenDialog(onDismiss: () -> Unit) {
  var scale by remember { mutableFloatStateOf(1f) }
  var offsetX by remember { mutableFloatStateOf(0f) }
  var offsetY by remember { mutableFloatStateOf(0f) }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .background(Color(0xFF0E160E))
          .pointerInput(Unit) {
            detectTransformGestures { _, pan, zoom, _ ->
              val nextScale = (scale * zoom).coerceIn(1f, 4f)
              scale = nextScale
              if (nextScale > 1f) {
                offsetX += pan.x
                offsetY += pan.y
              } else {
                offsetX = 0f
                offsetY = 0f
              }
            }
          }
          .pointerInput(Unit) {
            detectTapGestures(
              onDoubleTap = {
                if (scale > 1.2f) {
                  scale = 1f
                  offsetX = 0f
                  offsetY = 0f
                } else {
                  scale = 2.2f
                }
              }
            )
          },
    ) {
      Image(
        painter = painterResource(R.drawable.loku_tame_script),
        contentDescription = "Full screen zoomable Talamik Loku-Tame script chart",
        contentScale = ContentScale.Fit,
        modifier =
          Modifier
            .fillMaxSize()
            .graphicsLayer {
              scaleX = scale
              scaleY = scale
              translationX = offsetX
              translationY = offsetY
            },
      )

      Row(
        modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter).padding(horizontal = 16.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          color = Color.Black.copy(alpha = 0.6f),
          shape = RoundedCornerShape(12.dp),
        ) {
          Text(
            text = "Talamik Loku-Tame · Pinch or double-tap to zoom",
            style = MaterialTheme.typography.labelMedium,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          )
        }
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.testTag("close_script_viewer_button"),
        ) {
          Surface(
            color = Color.Black.copy(alpha = 0.6f),
            shape = RoundedCornerShape(50),
            modifier = Modifier.size(40.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Close script chart",
                tint = Color.White,
                modifier = Modifier.size(22.dp),
              )
            }
          }
        }
      }
    }
  }
}
