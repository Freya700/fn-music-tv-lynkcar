package com.fnmusic.tv.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.tv.material3.LocalContentColor

/**
 * 页面与播放页共用的返回箭头。
 *
 * 图形按 20×20 的几何中心绘制，外框墨迹的左右、上下边界关于画布中心对称，
 * 放在圆形按钮中不会像字体字符那样出现视觉偏移。
 */
@Composable
internal fun BackChevron(
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
) {
    val color = if (tint == Color.Unspecified) LocalContentColor.current else tint
    Canvas(modifier) {
        val unit = size.minDimension / 20f
        val path = Path().apply {
            moveTo(13.5f * unit, 4f * unit)
            lineTo(6.5f * unit, 10f * unit)
            lineTo(13.5f * unit, 16f * unit)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(
                width = 2.4f * unit,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )
    }
}
