package bose.ankush.weatherify

import androidx.compose.runtime.Composable
import bose.ankush.home.presentation.screen.SkyCondition
import bose.ankush.home.presentation.screen.SkyConditionBackground

@Composable
fun TmpBlurCheck() = SkyConditionBackground(
    SkyCondition.CLEAR,
    "file:///data/data/bose.ankush.weatherify/files/t_blur.jpg"
)
