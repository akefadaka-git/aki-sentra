package com.aki.sentra.emergency

object RetentionPolicy {
    fun shouldRetain(createdAtEpochMillis: Long, nowEpochMillis: Long, retentionMillis: Long): Boolean {
        require(createdAtEpochMillis >= 0)
        require(nowEpochMillis >= 0)
        require(retentionMillis >= 0)
        val expiresAt = if (Long.MAX_VALUE - createdAtEpochMillis < retentionMillis) {
            Long.MAX_VALUE
        } else {
            createdAtEpochMillis + retentionMillis
        }
        return nowEpochMillis < expiresAt
    }
}
