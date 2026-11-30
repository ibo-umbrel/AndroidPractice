package com.lessons.androidpractice

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

// Starting point of the Hilt graph: Hilt generates Hilt_App and the SingletonComponent from here
@HiltAndroidApp
class App : Application()
