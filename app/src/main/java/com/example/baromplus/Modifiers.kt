package com.example.baromplus

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

// A thin, soft outline (a darker shade of whatever is behind it) instead of a heavy black frame.
fun Modifier.softBorder(shape: Shape): Modifier =
    this.border(BorderStroke(1.dp, Color(0x33000000)), shape)

// Default ripple/indication from Material3 is used automatically by clickable.
fun Modifier.clickableNoRipple(onClick: () -> Unit): Modifier =
    this.clickable(onClick = onClick)

@OptIn(ExperimentalFoundationApi::class)
fun Modifier.tapOrLong(onClick: () -> Unit, onLongClick: () -> Unit): Modifier =
    this.combinedClickable(onClick = onClick, onLongClick = onLongClick)
