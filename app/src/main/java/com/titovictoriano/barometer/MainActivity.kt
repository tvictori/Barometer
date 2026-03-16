package com.titovictoriano.barometer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.titovictoriano.barometer.ui.BarometerScreen
import com.titovictoriano.barometer.ui.BarometerViewModel
import com.titovictoriano.barometer.ui.theme.BarometerTheme

class MainActivity : ComponentActivity() {

    private val viewModel: BarometerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BarometerTheme {
                BarometerScreen(viewModel = viewModel)
            }
        }
    }
}
