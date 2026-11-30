package com.lessons.androidpractice.experiments

import javax.inject.Inject

// Q9: constructor injection chain A -> B -> C. Hilt must build C first, then B, then A.

class C @Inject constructor()
{
    init
    {
        println("created C")
    }
}

class B @Inject constructor(val c: C)
{
    init
    {
        println("created B")
    }
}

class A @Inject constructor(val b: B)
{
    init
    {
        println("created A")
    }
}
