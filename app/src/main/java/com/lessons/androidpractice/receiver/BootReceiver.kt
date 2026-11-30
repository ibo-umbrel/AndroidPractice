package com.lessons.androidpractice.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.annotation.CallSuper
import com.lessons.androidpractice.logging.Logger
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

// BroadcastReceiver.onReceive is abstract, so Kotlin refuses super.onReceive() on it directly.
// This base class gives it a body that Hilt's generated parent class can hook into.
abstract class HiltBroadcastReceiver : BroadcastReceiver()
{
    @CallSuper
    override fun onReceive(context: Context, intent: Intent)
    {
    }
}

// The system creates receivers, not Hilt, so Hilt injects the fields inside onReceive
@AndroidEntryPoint
class BootReceiver : HiltBroadcastReceiver()
{
    @Inject
    lateinit var logger: Logger

    override fun onReceive(context: Context, intent: Intent)
    {
        super.onReceive(context, intent)
        logger.log("BootReceiver got ${intent.action}")
    }
}
