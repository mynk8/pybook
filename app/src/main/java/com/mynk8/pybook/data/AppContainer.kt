package com.mynk8.pybook.data

import android.content.Context

interface AppContainer {

}

class AppContainerImpl(private val applicationContext: Context) : AppContainer {

}