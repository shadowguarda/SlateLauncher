package com.slate.launcher.core.ui.icons

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slate.launcher.core.model.AppItem
import com.slate.launcher.core.model.IconShape
import com.slate.launcher.core.ui.components.rememberSlateHaptics
import com.slate.launcher.core.ui.components.slatePressScale
import com.slate.launcher.core.ui.theme.LocalAmbientTokens

@Composable
fun SlateAppIcon(
    app: AppItem,
    modifier: Modifier = Modifier,
    size: Dp = 54.dp,
    iconShape: IconShape = IconShape.SQUIRCLE,
    iconPackPackage: String? = null,
    themedMonochrome: Boolean = false,
    badgeCount: Int = 0,
    hapticsEnabled: Boolean = true,
    onClick: () -> Unit = {},
    onLongClick: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val tokens = LocalAmbientTokens.current
    val haptics = rememberSlateHaptics(hapticsEnabled)
    val tintArgb = tokens.primary.toArgb()

    val bitmap by produceState<ImageBitmap?>(
        initialValue = null,
        app.componentKey,
        iconPackPackage,
        themedMonochrome,
        tintArgb,
    ) {
        value = AppIconLoader.loadIcon(
            context = context,
            app = app,
            iconPackPackage = iconPackPackage,
            themedMonochrome = themedMonochrome,
            themedTintArgb = tintArgb,
        )
    }

    var pressed by remember { mutableStateOf(false) }
    val clipShape = remember(iconShape) { IconShapeHelper.toComposeShape(iconShape) }

    Box(
        modifier = modifier
            .size(size)
            .slatePressScale(pressed = pressed)
            .pointerInput(app.componentKey) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        tryAwaitRelease()
                        pressed = false
                    },
                    onTap = {
                        haptics.tap()
                        onClick()
                    },
                    onLongPress = if (onLongClick != null) {
                        {
                            haptics.longPress()
                            onLongClick()
                        }
                    } else {
                        null
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(clipShape)
                .background(tokens.surfaceElevated),
            contentAlignment = Alignment.Center,
        ) {
            val loaded = bitmap
            if (loaded != null) {
                Image(
                    bitmap = loaded,
                    contentDescription = app.displayLabel,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            } else {
                Text(
                    text = app.displayLabel.take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = tokens.onSurface,
                )
            }
        }

        if (badgeCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 3.dp, y = (-3).dp)
                    .clip(CircleShape)
                    .background(tokens.primary)
                    .padding(horizontal = 5.dp, vertical = 1.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                    color = tokens.onPrimary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
