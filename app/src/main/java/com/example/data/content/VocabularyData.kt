package com.example.data.content

import com.example.model.WordCategory

object VocabularyData {

    val easyWords = listOf(
        "time", "work", "play", "home", "hand", "good", "make", "look", "life", "word",
        "fast", "slow", "blue", "star", "ship", "code", "type", "jump", "wind", "rain",
        "fire", "tree", "road", "book", "page", "line", "note", "desk", "lamp", "door",
        "wall", "room", "city", "town", "park", "lake", "hill", "rock", "sand", "wave",
        "moon", "sun", "dark", "glow", "beam", "ring", "key", "lock", "open", "move",
        "step", "turn", "push", "pull", "lift", "drop", "hold", "keep", "give", "take",
        "find", "show", "tell", "read", "talk", "hear", "feel", "know", "mind", "hope",
        "wish", "plan", "goal", "team", "game", "win", "best", "next", "last", "high",
        "low", "near", "far", "soft", "hard", "cool", "warm", "true", "real", "pure"
    )

    val mediumWords = listOf(
        "planet", "rocket", "signal", "galaxy", "screen", "button", "stream", "memory",
        "rhythm", "steady", "focus", "spark", "bright", "shadow", "tunnel", "bridge",
        "mirror", "window", "garden", "forest", "harbor", "beacon", "compass", "voyage",
        "engine", "system", "module", "packet", "switch", "filter", "canvas", "vector",
        "sprint", "target", "shield", "lasers", "charge", "thrust", "orbit", "meteor",
        "nebula", "cosmos", "photon", "arcade", "trophy", "streak", "master", "skill",
        "ladder", "flight", "anchor", "spirit", "energy", "motion", "balance", "clarity",
        "silver", "violet", "cobalt", "amber", "velvet", "summit", "canyon", "meadow",
        "breeze", "thunder", "winter", "autumn", "future", "wisdom", "craft", "design"
    )

    val advancedWords = listOf(
        "velocity", "precision", "momentum", "telemetry", "trajectory", "resonance",
        "frequency", "harmonic", "gradient", "spectrum", "cybernetic", "algorithm",
        "synchronize", "calibrate", "accelerate", "illuminated", "crystalline", "quantum",
        "nebulae", "constellation", "hyperdrive", "atmosphere", "chronicle", "architect",
        "framework", "interface", "throughput", "concurrency", "resilience", "equinox",
        "labyrinth", "zenith", "horizon", "kinetic", "turbulence", "phosphor", "obsidian",
        "titanium", "paradox", "symbiosis", "catalyst", "benchmark", "milestone", "pioneer",
        "fortress", "vanguard", "sentinel", "overdrive", "starlight", "eclipse"
    )

    val academicWords = listOf(
        "hypothesis", "empirical", "methodology", "synthesis", "paradigm", "inference",
        "correlation", "criterion", "taxonomy", "discourse", "heuristic", "axiom",
        "theorem", "corollary", "epistemology", "ontology", "phenomenon", "semantics",
        "syntax", "morphology", "cognition", "perception", "abstraction", "deduction",
        "induction", "equilibrium", "entropy", "isomorphism", "orthogonal", "asymptotic",
        "stochastic", "deterministic", "recursive", "iteration", "polymorphism",
        "encapsulation", "validation", "verification", "calibration", "spectroscopy",
        "thermodynamics", "electromagnetism", "relativity", "topology", "calculus",
        "bibliography", "dissertation", "symposium", "monograph", "quantitative"
    )

    fun wordsForCategory(category: WordCategory): List<String> = when (category) {
        WordCategory.EASY -> easyWords
        WordCategory.MEDIUM -> mediumWords
        WordCategory.ADVANCED -> advancedWords
        WordCategory.ACADEMIC -> academicWords
    }

    fun generateWordQueue(category: WordCategory, count: Int = 80): List<String> {
        val bank = wordsForCategory(category)
        return List(count) { bank.random() }
    }

    fun randomArcadeWord(level: Int): String {
        return when {
            level <= 2 -> easyWords.random()
            level <= 5 -> (easyWords + mediumWords).random()
            level <= 8 -> (mediumWords + advancedWords).random()
            else -> (advancedWords + academicWords).random()
        }
    }
}
