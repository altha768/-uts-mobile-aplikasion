package com.example.utsmobileaplikasion.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val FinCream: Color
    @Composable
    get() = if (LocalDarkTheme.current) Color(0xFF0F172A) else Color(0xFFF4F1EA)

val FinForest: Color
    @Composable
    get() = if (LocalDarkTheme.current) Color(0xFFF8FAFC) else Color(0xFF123524)

val FinForestCardBg: Color
    @Composable
    get() = if (LocalDarkTheme.current) Color(0xFF142E21) else Color(0xFF123524)

val FinGreenPrimary: Color
    @Composable
    get() = if (LocalDarkTheme.current) Color(0xFF10B981) else Color(0xFF123524)

val FinLime = Color(0xFFD4FF5A)

val FinTextMuted: Color
    @Composable
    get() = if (LocalDarkTheme.current) Color(0xFF94A3B8) else Color(0xFF5E6B62)

val FinCardWhite: Color
    @Composable
    get() = if (LocalDarkTheme.current) Color(0xFF1E293B) else Color(0xFFFFFFFF)

val FinBorderInput: Color
    @Composable
    get() = if (LocalDarkTheme.current) Color(0xFF334155) else Color(0xFFD5D9CF)

val FinTextForestSecondary: Color
    @Composable
    get() = if (LocalDarkTheme.current) Color(0xFFCBD5E1) else Color(0xFFB7D0C1)

val FinTextForestPrimary: Color
    @Composable
    get() = Color(0xFFFFFFFF)

val FinInactiveNavIcon = Color(0xFFA9C2B3)

val FinExpense: Color
    @Composable
    get() = if (LocalDarkTheme.current) Color(0xFFF87171) else Color(0xFFC2410C)

val FinIncome: Color
    @Composable
    get() = if (LocalDarkTheme.current) Color(0xFF34D399) else Color(0xFF2F7D32)

val FinProgressTrack: Color
    @Composable
    get() = if (LocalDarkTheme.current) Color(0xFF334155) else Color(0xFFEEF0EA)

val FinWarningBg: Color
    @Composable
    get() = if (LocalDarkTheme.current) Color(0xFF451A03) else Color(0xFFFFF3CD)

val FinWarningText: Color
    @Composable
    get() = if (LocalDarkTheme.current) Color(0xFFFDE047) else Color(0xFF6B4E00)

val FinLunasBg: Color
    @Composable
    get() = if (LocalDarkTheme.current) Color(0xFF064E3B) else Color(0xFFDFF3E6)

val FinLunasText: Color
    @Composable
    get() = if (LocalDarkTheme.current) Color(0xFF6EE7B7) else Color(0xFF14532D)

// Category Colors
val MakanTile = Color(0xFFFFE0CC)
val MakanIcon = Color(0xFFB4501A)
val MakanBar = Color(0xFFE8833A)
val MakanTrack = Color(0xFFFBEADD)

val TransportTile = Color(0xFFE3DCFF)
val TransportIcon = Color(0xFF5B43C9)
val TransportBar = Color(0xFF7C5CF0)
val TransportTrack = Color(0xFFECE8FB)

val HiburanTile = Color(0xFFFFD9D6)
val HiburanIcon = Color(0xFFB3261E)
val HiburanBar = Color(0xFFD9382E)
val HiburanTrack = Color(0xFFFBE3E1)

val KosTile = Color(0xFFDFF3E6)
val KosIcon = Color(0xFF2F7D32)

// Quick Menu Tiles
val QuickCatat = Color(0xFFD4FF5A)
val QuickSplit = Color(0xFFFFE0CC)
val QuickBudget = Color(0xFFE3DCFF)
val QuickMates = Color(0xFFCDE8F6)
