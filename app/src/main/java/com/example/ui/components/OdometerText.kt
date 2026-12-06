package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import com.example.ui.theme.JetBrainsMonoFontFamily

/**
 * Signature Dashboard v63 rolling odometer text component.
 * Animates numeric characters vertically with spring physics whenever the formatted value changes.
 */
@Composable
fun OdometerText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    animateRoll: Boolean = true
) {
    if (!animateRoll) {
        Text(
            text = text,
            modifier = modifier,
            style = style.copy(fontFamily = JetBrainsMonoFontFamily),
            color = color,
            maxLines = 1
        )
        return
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        text.forEachIndexed { index, ch ->
            AnimatedContent(
                targetState = ch,
                transitionSpec = {
                    val rollIn = slideInVertically(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    ) { height -> height } + fadeIn()
                    val rollOut = slideOutVertically(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    ) { height -> -height } + fadeOut()
                    (rollIn togetherWith rollOut).using(SizeTransform(clip = true))
                },
                label = "odometer_char_$index"
            ) { targetChar ->
                Text(
                    text = targetChar.toString(),
                    style = style.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = style.fontWeight ?: FontWeight.Bold
                    ),
                    color = color,
                    maxLines = 1
                )
            }
        }
    }
}
