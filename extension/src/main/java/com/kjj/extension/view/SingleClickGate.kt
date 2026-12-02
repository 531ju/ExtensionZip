package com.kjj.extension.view

/** Main-thread-only interval state; [tryAccept] expects monotonic elapsed milliseconds. */
internal class SingleClickGate {
    private var lastAcceptedTime: Long? = null

    fun tryAccept(elapsedMillis: Long): Boolean {
        val previous = lastAcceptedTime
        if (previous != null && elapsedMillis - previous <= 400L) return false
        lastAcceptedTime = elapsedMillis
        return true
    }
}
