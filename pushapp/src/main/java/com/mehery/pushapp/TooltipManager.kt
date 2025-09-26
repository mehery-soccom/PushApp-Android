package com.mehery.pushapp

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.skydoves.balloon.ArrowOrientation
import com.skydoves.balloon.compose.Balloon
import com.skydoves.balloon.compose.rememberBalloonBuilder
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect




object TooltipManager {

    @Composable
    fun ShowTooltip(
        text: String,
        dismissOnClick: Boolean = true,
        backgroundColor: Color = Color(0xFF051F5C),
        textColor: Color = Color.White,
        fontSize: TextUnit = 14.sp,
        content: @Composable () -> Unit
    ) {
        val builder = rememberBalloonBuilder {
            setArrowSize(10)
            setArrowOrientation(ArrowOrientation.TOP)
            setPadding(8)
            setCornerRadius(8f)
            setBackgroundColor(backgroundColor.value.toInt())
            setDismissWhenClicked(dismissOnClick)
        }

        // Show only after layout is ready
        var showTooltip by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) {
            // small delay to ensure layout
            kotlinx.coroutines.delay(200)
            showTooltip = true
        }

        Balloon(
            builder = builder,
            balloonContent = {
                Text(
                    text = text,
                    color = textColor,
                    fontSize = fontSize
                )
            }
        ) {
            if (showTooltip) {
                content()
            } else {
                content()
            }
        }
    }
}

