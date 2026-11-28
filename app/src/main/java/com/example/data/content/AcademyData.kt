package com.example.data.content

import com.example.model.LessonItem
import com.example.model.LessonTrack

object AcademyData {

    val lessons: List<LessonItem> = listOf(
        // BEGINNER TRACK
        LessonItem(
            id = "beg_finger_placement",
            title = "1. Finger Placement & Posture",
            category = "Finger Placement",
            track = LessonTrack.BEGINNER,
            instructions = "Rest your left fingers on A-S-D-F and right fingers on J-K-L-;. Keep both thumbs lightly over the Spacebar. Use the color-coded finger zones below as learning guidance.",
            drillText = "asdf jkl; asdf jkl; fjdk slaj fjdk slaj",
            targetWpm = 18,
            targetAccuracy = 92
        ),
        LessonItem(
            id = "beg_home_row",
            title = "2. Home Row Anchor Drill",
            category = "Home Row",
            track = LessonTrack.BEGINNER,
            instructions = "Build steady home-row muscle memory without looking down. Return every finger to its anchor key after each stroke.",
            drillText = "sad lad ask fall flask glad dash half hall all",
            targetWpm = 22,
            targetAccuracy = 93
        ),
        LessonItem(
            id = "beg_top_row",
            title = "3. Top Row Reach (QWERTYUIOP)",
            category = "Top Row",
            track = LessonTrack.BEGINNER,
            instructions = "Extend one finger upward to strike top-row keys cleanly, then snap back to the home row.",
            drillText = "type quiet power write route top you your trip wire",
            targetWpm = 24,
            targetAccuracy = 92
        ),
        LessonItem(
            id = "beg_bottom_row",
            title = "4. Bottom Row Control (ZXCVBNM)",
            category = "Bottom Row",
            track = LessonTrack.BEGINNER,
            instructions = "Curl fingers downward cleanly to hit bottom-row letters while keeping your wrists level.",
            drillText = "zoom cave next bold move calm zone ban van mix",
            targetWpm = 24,
            targetAccuracy = 92
        ),
        // INTERMEDIATE TRACK
        LessonItem(
            id = "int_individual_letters",
            title = "5. Full Alphabet Precision",
            category = "Individual Letters",
            track = LessonTrack.INTERMEDIATE,
            instructions = "Combine all three rows with alternating hand patterns to eliminate hesitation on uncommon letters.",
            drillText = "quartz sphinx black jived cozy warm glyph box",
            targetWpm = 34,
            targetAccuracy = 94
        ),
        LessonItem(
            id = "int_common_words",
            title = "6. High-Frequency Words",
            category = "Common Words",
            track = LessonTrack.INTERMEDIATE,
            instructions = "Read whole words as single visual chunks rather than letter by letter.",
            drillText = "about there which their would make time work just know people into year good",
            targetWpm = 42,
            targetAccuracy = 95
        ),
        LessonItem(
            id = "int_sentences",
            title = "7. Smooth Sentence Cadence",
            category = "Sentences",
            track = LessonTrack.INTERMEDIATE,
            instructions = "Maintain even spacing and steady rhythm across capitalization and punctuation.",
            drillText = "Every great typist builds speed by valuing rhythm and clean accuracy first.",
            targetWpm = 45,
            targetAccuracy = 95
        ),
        // ADVANCED TRACK
        LessonItem(
            id = "adv_accuracy",
            title = "8. Zero-Error Accuracy Run",
            category = "Accuracy Exercises",
            track = LessonTrack.ADVANCED,
            instructions = "Aim for 98%+ accuracy through tricky letter combinations, double letters, and punctuation.",
            drillText = "Accommodate parallel rhythm; precision supersedes reckless acceleration.",
            targetWpm = 52,
            targetAccuracy = 97
        ),
        LessonItem(
            id = "adv_speed",
            title = "9. Hyper-Velocity Sprint",
            category = "Speed Exercises",
            track = LessonTrack.ADVANCED,
            instructions = "Push your peak burst speed using rolling finger transitions across common English bigrams.",
            drillText = "bright starlight streams through the silent cosmos while swift engines ignite",
            targetWpm = 65,
            targetAccuracy = 94
        )
    )
}
