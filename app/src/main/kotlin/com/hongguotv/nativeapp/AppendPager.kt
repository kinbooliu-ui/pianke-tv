// SPDX-License-Identifier: GPL-3.0-only
package com.hongguotv.nativeapp

/** UI-only pagination contract. Network requests and data formats remain in the repository. */
internal class AppendPager<T>(private val key: (T) -> String, private val lastAllowedPage: Int = 100) {
    enum class Phase { READY, LOADING, RETRY, PAUSED, END, LIMIT }
    data class Ticket(val generation: Long, val page: Int)
    data class Added<T>(val fresh: List<T>, val all: List<T>)
    private var generation = 0L
    private var pending: Ticket? = null
    private val records = linkedMapOf<String, T>()
    var page = 1; private set
    var phase = Phase.END; private set
    var hasMore = false; private set
    fun reset(page: Int, items: List<T>, more: Boolean) {
        generation++; pending = null; records.clear()
        items.forEach { records.putIfAbsent(key(it), it) }
        this.page = page; hasMore = more
        phase = when { page >= lastAllowedPage -> Phase.LIMIT; more -> Phase.READY; else -> Phase.END }
    }
    fun begin(retry: Boolean = false): Ticket? {
        if (pending != null || !hasMore || phase == Phase.END || phase == Phase.LIMIT) return null
        if (!retry && phase != Phase.READY) return null
        if (page >= lastAllowedPage) { phase = Phase.LIMIT; return null }
        return Ticket(generation, page + 1).also { pending = it; phase = Phase.LOADING }
    }
    fun complete(ticket: Ticket, items: List<T>, more: Boolean): Added<T>? {
        if (pending != ticket || ticket.generation != generation) return null
        val fresh = items.filter { item ->
            val id = key(item)
            if (records.containsKey(id)) false else { records[id] = item; true }
        }
        pending = null; page = ticket.page; hasMore = more
        phase = when { page >= lastAllowedPage -> Phase.LIMIT; !more -> Phase.END; fresh.isEmpty() -> Phase.PAUSED; else -> Phase.READY }
        return Added(fresh, records.values.toList())
    }
    fun fail(ticket: Ticket): Boolean {
        if (pending != ticket || ticket.generation != generation) return false
        pending = null; phase = Phase.RETRY; return true
    }
}
