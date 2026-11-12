package com.example.stokku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.stokku.ui.navigation.StokKuNavGraph
import com.example.stokku.ui.theme.StokKuTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StokKuTheme {
                StokKuNavGraph(app = application as StokKuApp)
            }
        }
    }
}
