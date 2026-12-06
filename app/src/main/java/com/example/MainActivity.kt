package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.local.RoyalFashionDatabase
import com.example.data.repository.FashionRepository
import com.example.ui.RoyalFashionApp
import com.example.ui.theme.RoyalFashionTheme
import com.example.ui.viewmodel.RoyalFashionViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: RoyalFashionViewModel by lazy {
        val db = RoyalFashionDatabase.getInstance(applicationContext)
        val repository = FashionRepository(db.fashionDao())
        ViewModelProvider(this, RoyalFashionViewModel.Factory(repository))[RoyalFashionViewModel::class.java]
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RoyalFashionTheme {
                RoyalFashionApp(viewModel = viewModel)
            }
        }
    }
}
