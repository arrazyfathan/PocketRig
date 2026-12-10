package com.arrazyfathan.pocketrig.presentation.adaptive

import androidx.compose.ui.tooling.preview.Preview

/**
 * Multi-form-factor Compose Preview annotation covering folded phone cover screens,
 * unfolded portrait/landscape foldables, and tablet windows.
 */
@Preview(
    name = "1. Phone / Cover",
    group = "FormFactors",
    widthDp = 411,
    heightDp = 891,
    showBackground = true
)
@Preview(
    name = "2. Foldable Portrait",
    group = "FormFactors",
    widthDp = 673,
    heightDp = 841,
    showBackground = true
)
@Preview(
    name = "3. Foldable Landscape",
    group = "FormFactors",
    widthDp = 841,
    heightDp = 673,
    showBackground = true
)
@Preview(
    name = "4. Tablet",
    group = "FormFactors",
    widthDp = 1280,
    heightDp = 800,
    showBackground = true
)
annotation class PreviewFormFactors
