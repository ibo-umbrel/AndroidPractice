package com.lessons.androidpractice.experiments

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.scopes.ActivityRetainedScoped
import dagger.hilt.android.scopes.ViewModelScoped
import javax.inject.Inject
import javax.inject.Singleton

// Q16: four classes that count how many times they are constructed

class UnscopedCounter @Inject constructor()
{
    val number = ++created

    init
    {
        println("created UnscopedCounter #$number")
    }

    companion object
    {
        var created = 0
    }
}

@Singleton
class SingletonCounter @Inject constructor()
{
    val number = ++created

    init
    {
        println("created SingletonCounter #$number")
    }

    companion object
    {
        var created = 0
    }
}

@ActivityRetainedScoped
class RetainedCounter @Inject constructor()
{
    val number = ++created

    init
    {
        println("created RetainedCounter #$number")
    }

    companion object
    {
        var created = 0
    }
}

@ViewModelScoped
class ViewModelCounter @Inject constructor()
{
    val number = ++created

    init
    {
        println("created ViewModelCounter #$number")
    }

    companion object
    {
        var created = 0
    }
}

@HiltViewModel
class ScopesViewModel @Inject constructor(
    val unscoped: UnscopedCounter,
    val singleton: SingletonCounter,
    val retained: RetainedCounter,
    val viewModelCounter: ViewModelCounter
) : ViewModel()
{
    init
    {
        println(
            "ScopesViewModel got unscoped #${unscoped.number}, singleton #${singleton.number}, " +
                "retained #${retained.number}, viewModel #${viewModelCounter.number}"
        )
    }
}
