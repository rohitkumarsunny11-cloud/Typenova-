package com.example.data.content

import com.example.model.Difficulty

object PassagesData {

    private val easyPassages = listOf(
        "Typing smoothly every day builds strong finger memory and keeps your focus sharp. Start slow, stay relaxed, and let accuracy guide your speed forward.",
        "The morning light came through the tall window as Mia opened her notebook. She took a deep breath, placed her hands on the home row, and began to write.",
        "Good habits grow one small step at a time. When you read slightly ahead of your fingers, each word flows cleanly into the next without sudden pauses.",
        "Blue waves rolled gently along the quiet coast while gulls glided overhead. A cool breeze carried the scent of pine and salt across the wooden pier.",
        "Practice works best in short, steady sessions. Five calm minutes with clean posture beats an hour of rushed keys and tired wrists."
    )

    private val mediumPassages = listOf(
        "Modern mechanical keyboards translate subtle finger travel into crisp electrical signals within milliseconds. Mastering touch typing lets your thoughts reach the screen before momentum fades.",
        "Deep-space probes navigate across millions of kilometers using star trackers and precise mathematical corrections. Even a tiny change in trajectory early in flight shifts the final arrival point dramatically.",
        "Digital craft relies on deliberate rhythm rather than frantic bursts. Whenever an error interrupts your cadence, resetting calmly for two clean words restores consistency faster than rushing.",
        "Software engineers switch between natural prose, structured logic, and terminal commands throughout the afternoon. Building muscle memory across every key row reduces mental friction during complex work.",
        "Cities transform rapidly after dusk as transit lines pulse beneath glowing glass towers. Courier cyclists weave through intersections while night-shift teams keep communication networks humming."
    )

    private val hardPassages = listOf(
        "Asynchronous telemetry pipelines synchronize heterogeneous sensor streams under strict latency budgets; consequently, deterministic backpressure guarantees prevent cascading queue exhaustion during unpredictable traffic spikes.",
        "Cryptographic zero-knowledge protocols verify mathematical assertions without revealing underlying secrets. By balancing polynomial commitments with succinct verification proofs, distributed ledgers scale securely.",
        "High-frequency typographical cadence demands simultaneous proprioceptive awareness across upper-row numerals, bracket pairs, and alternating-hand digraphs, especially when transitioning between hyphenated clauses and technical syntax.",
        "Quantum error-correction lattices encode fragile logical qubits across redundant physical arrays; even minor thermal fluctuations necessitate continuous syndrome measurement and rapid classical decoding.",
        "Architectural acoustics blends geometric ray-tracing with psychoacoustic resonance modeling. Designers calibrate diffusive timber baffles and suspended absorbers so orchestral harmonics project effortlessly."
    )

    fun randomPassage(difficulty: Difficulty, exclude: String? = null): String {
        val pool = when (difficulty) {
            Difficulty.EASY -> easyPassages
            Difficulty.MEDIUM -> mediumPassages
            Difficulty.HARD -> hardPassages
        }
        val filtered = if (pool.size > 1 && exclude != null) pool.filter { it != exclude } else pool
        return filtered.random()
    }
}
