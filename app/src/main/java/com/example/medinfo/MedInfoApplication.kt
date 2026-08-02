package com.example.medinfo

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/** Hilt's dependency graph is rooted here; registered as `android:name` in the manifest. */
@HiltAndroidApp
class MedInfoApplication : Application()
