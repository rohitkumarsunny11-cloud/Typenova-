package com.example.data.content

import com.example.model.LeaderboardEntry
import com.example.model.LeaderboardPeriod

/**
 * Clean service interface ready for optional Firebase Firestore integration.
 * Disabled by default so TypeNova runs 100% offline with clearly labeled DEMO DATA.
 */
interface LeaderboardService {
    val isLiveCloudEnabled: Boolean
    fun getDemoEntries(period: LeaderboardPeriod): List<LeaderboardEntry>
}

object OfflineLeaderboardService : LeaderboardService {
    override val isLiveCloudEnabled: Boolean = false

    private val dailyDemo = listOf(
        LeaderboardEntry("d1", 1, "CyberValkyrie", 2, 118, 98, "Speed 60s (Demo)", isDemo = true),
        LeaderboardEntry("d2", 2, "NeonPulse", 4, 109, 97, "Word Test (Demo)", isDemo = true),
        LeaderboardEntry("d3", 3, "QuantumKeys", 1, 102, 96, "Type Attack (Demo)", isDemo = true),
        LeaderboardEntry("d4", 4, "OrbitalDrift", 5, 94, 95, "Speed 30s (Demo)", isDemo = true),
        LeaderboardEntry("d5", 5, "SyntaxFox", 3, 86, 94, "Code Python (Demo)", isDemo = true),
        LeaderboardEntry("d6", 6, "AstroCadence", 0, 78, 93, "Speed 15s (Demo)", isDemo = true)
    )

    private val weeklyDemo = listOf(
        LeaderboardEntry("w1", 1, "HyperionType", 3, 129, 99, "Speed 60s (Demo)", isDemo = true),
        LeaderboardEntry("w2", 2, "CyberValkyrie", 2, 121, 98, "Speed 120s (Demo)", isDemo = true),
        LeaderboardEntry("w3", 3, "PhotonStrike", 4, 112, 97, "Word Test (Demo)", isDemo = true),
        LeaderboardEntry("w4", 4, "NeonPulse", 1, 104, 96, "Survival (Demo)", isDemo = true),
        LeaderboardEntry("w5", 5, "VelocityMint", 5, 95, 95, "Speed 30s (Demo)", isDemo = true)
    )

    private val allTimeDemo = listOf(
        LeaderboardEntry("a1", 1, "NovaGrandmaster", 4, 144, 99, "Speed 60s (Demo)", isDemo = true),
        LeaderboardEntry("a2", 2, "HyperionType", 3, 136, 99, "Word Test (Demo)", isDemo = true),
        LeaderboardEntry("a3", 3, "ZeroLatency", 2, 128, 98, "Code JS (Demo)", isDemo = true),
        LeaderboardEntry("a4", 4, "CyberValkyrie", 1, 122, 98, "Speed 120s (Demo)", isDemo = true),
        LeaderboardEntry("a5", 5, "StarlightKey", 5, 114, 97, "Type Attack (Demo)", isDemo = true)
    )

    override fun getDemoEntries(period: LeaderboardPeriod): List<LeaderboardEntry> = when (period) {
        LeaderboardPeriod.DAILY -> dailyDemo
        LeaderboardPeriod.WEEKLY -> weeklyDemo
        LeaderboardPeriod.ALL_TIME -> allTimeDemo
    }
}
