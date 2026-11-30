package com.lessons.androidpractice

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.lessons.androidpractice.data.FileDownloader
import com.lessons.androidpractice.experiments.A
import com.lessons.androidpractice.experiments.RetainedCounter
import com.lessons.androidpractice.experiments.ScopesViewModel
import com.lessons.androidpractice.experiments.SingletonCounter
import com.lessons.androidpractice.experiments.UnscopedCounter
import com.lessons.androidpractice.logging.Logger
import com.lessons.androidpractice.ui.AppNavHost
import com.lessons.androidpractice.ui.theme.AndroidPracticeTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity()
{
    // Field injection: Android creates activities, so Hilt cannot use the constructor
    @Inject
    lateinit var logger: Logger

    @Inject
    lateinit var fileDownloader: FileDownloader

    // Q9: two fields of the same unscoped type
    @Inject
    lateinit var a: A

    @Inject
    lateinit var secondA: A

    // Q16: scope experiment
    @Inject
    lateinit var unscoped: UnscopedCounter

    @Inject
    lateinit var singleton: SingletonCounter

    @Inject
    lateinit var retained: RetainedCounter

    private val scopesViewModel: ScopesViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?)
    {
        super.onCreate(savedInstanceState)
        logger.log("MainActivity created")
        logger.log("Q9: same A instance? ${a === secondA}")
        logger.log("Q14: download client timeout = ${fileDownloader.timeoutMillis} ms")
        logger.log(
            "Q16 MainActivity: unscoped #${unscoped.number}, singleton #${singleton.number}, " +
                "retained #${retained.number}, viewModel #${scopesViewModel.viewModelCounter.number}"
        )

        enableEdgeToEdge()
        setContent {
            AndroidPracticeTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppNavHost(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}
