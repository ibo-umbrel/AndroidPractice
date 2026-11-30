package com.lessons.androidpractice

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lessons.androidpractice.experiments.RetainedCounter
import com.lessons.androidpractice.experiments.SingletonCounter
import com.lessons.androidpractice.experiments.UnscopedCounter
import com.lessons.androidpractice.logging.Logger
import com.lessons.androidpractice.ui.theme.AndroidPracticeTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

// Q16: second activity that receives the same counters as MainActivity
@AndroidEntryPoint
class SecondActivity : ComponentActivity()
{
    @Inject
    lateinit var logger: Logger

    @Inject
    lateinit var unscoped: UnscopedCounter

    @Inject
    lateinit var singleton: SingletonCounter

    @Inject
    lateinit var retained: RetainedCounter

    override fun onCreate(savedInstanceState: Bundle?)
    {
        super.onCreate(savedInstanceState)
        val summary = "unscoped #${unscoped.number}, singleton #${singleton.number}, retained #${retained.number}"
        logger.log("Q16 SecondActivity: $summary")

        setContent {
            AndroidPracticeTheme {
                Column(modifier = Modifier.padding(32.dp)) {
                    Text("Second activity")
                    Text(summary)
                    Button(onClick = { finish() }) { Text("Back") }
                }
            }
        }
    }
}
