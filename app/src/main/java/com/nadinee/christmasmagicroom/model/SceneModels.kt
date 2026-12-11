package com.nadinee.christmasmagicroom.model

enum class LightingMode {
    EVENING,
    FESTIVE
}

enum class MusicMode(val label: String, val beatMs: Long) {
    CLASSIC("Режим: Классика", 430L),
    WALTZ("Режим: Праздничный вальс", 365L),
    GENTLE("Режим: Мягкий перелив", 500L)
}

enum class BulbGroupName(val awakeningThreshold: Float) {
    TREE_BASE(0.36f),
    TREE_MID(0.48f),
    TREE_TOP(0.58f),
    WINDOW_SIDES(0.68f),
    WINDOW_SWAG(0.78f),
    MANTEL(0.86f)
}

sealed interface MelodyAccentGroup {
    data object All : MelodyAccentGroup
    data class Zone(val group: BulbGroupName) : MelodyAccentGroup
}

data class MelodyNote(
    val freqHz: Float,
    val bassFreqHz: Float? = null,
    val beats: Float,
    val group: MelodyAccentGroup,
    val intensity: Float
)

data class ChristmasTrack(
    val id: String,
    val title: String,
    val notes: List<MelodyNote>
)

data class NormRect(
    val left: Float,
    val top: Float,
    val width: Float,
    val height: Float
)

data class NormPoint(
    val x: Float,
    val y: Float
)

data class CandlePoint(
    val x: Float,
    val y: Float,
    val delayMs: Int
)

data class SceneLayoutConfig(
    val drawableName: String,
    val imageUrl: String,
    val fallbackImageUrl: String,
    val customFileName: String,
    val windowSnowBox: NormRect,
    val hearthGlowBox: NormRect,
    val hearthEmbersBox: NormRect,
    val candleHalos: List<CandlePoint>,
    val candleSizeDp: Pair<Float, Float>,
    val bulbSizeDp: Float,
    val snowCount: Int,
    val emberCount: Int,
    val mosyaHotspotBox: NormRect,
    val mosyaPurrPoint: NormPoint,
    val bulbGroups: Map<BulbGroupName, List<NormPoint>>
)

object ScenePresets {
    val PortraitConfig = SceneLayoutConfig(
        drawableName = "christmas_room_mosya_mobile",
        imageUrl = "https://lh3.googleusercontent.com/aida/ALJJyrC5KL-k088NGAEB81k2cR4rQW3RuHBFLlDMsNyr-NQO5YzTcln9QnHQk_KAHvIv8IBIw2cQuQxoUBe_lIMF0_vkgeheHZtgku9PkGNvEYQ4fK1JMiytgOrkm2YBSVtToAuG2-7bbWv0otXiWUG4vac6l1abzD4bpSGjQGbE-CyVTr8a8zqODZEVzbJAQGyZkzQq4yiy6c0qZ5iFH41qOeD7_J-iYJEBGrIuidzunsuf3HR7aoZaQG_iQrIqdZ3iSsc5PYoKgw",
        fallbackImageUrl = "https://lh3.googleusercontent.com/aida/ALJJyrB7ZOet8WsvoaoVc8TBWkVyAn-nKNC2F_XsNIx11pdTvKOwDfnGwe2oyv-y6Fiq-TA-9yaPQHg0cBvj632WwCYJottDg3wTECzYxZcXFC6KMZBvjP_z3xX75o3QR965Du-3A5h4bzUMpcVKAgDvw8ENtbY5KryrQQr4XjmqJhnEt_bDY23Rb12l_yBxgt9cxeeibRDmV361MbR3O_Y_8ngR6tkW5oMI-1o8zb6zgXACmvn_aD4j7Eb9koLJhuERFEyXkXbkjg",
        customFileName = "custom_room_portrait.jpg",
        windowSnowBox = NormRect(0.24f, 0.105f, 0.525f, 0.45f),
        hearthGlowBox = NormRect(0.88f, 0.53f, 0.22f, 0.22f),
        hearthEmbersBox = NormRect(0.91f, 0.54f, 0.09f, 0.16f),
        candleHalos = listOf(
            CandlePoint(0.858f, 0.298f, 0),
            CandlePoint(0.908f, 0.298f, 450),
            CandlePoint(0.712f, 0.552f, 800)
        ),
        candleSizeDp = 22f to 28f,
        bulbSizeDp = 9f,
        snowCount = 32,
        emberCount = 8,
        mosyaHotspotBox = NormRect(0.52f, 0.61f, 0.32f, 0.25f),
        mosyaPurrPoint = NormPoint(0.68f, 0.58f),
        bulbGroups = mapOf(
            BulbGroupName.TREE_TOP to listOf(
                NormPoint(0.035f, 0.14f), NormPoint(0.065f, 0.18f), NormPoint(0.025f, 0.22f),
                NormPoint(0.090f, 0.25f), NormPoint(0.050f, 0.29f), NormPoint(0.115f, 0.32f)
            ),
            BulbGroupName.TREE_MID to listOf(
                NormPoint(0.030f, 0.37f), NormPoint(0.095f, 0.39f), NormPoint(0.160f, 0.41f),
                NormPoint(0.025f, 0.46f), NormPoint(0.100f, 0.48f), NormPoint(0.185f, 0.50f),
                NormPoint(0.250f, 0.52f)
            ),
            BulbGroupName.TREE_BASE to listOf(
                NormPoint(0.030f, 0.56f), NormPoint(0.120f, 0.59f), NormPoint(0.210f, 0.61f),
                NormPoint(0.290f, 0.63f), NormPoint(0.040f, 0.67f), NormPoint(0.140f, 0.69f),
                NormPoint(0.240f, 0.70f)
            ),
            BulbGroupName.WINDOW_SWAG to listOf(
                NormPoint(0.180f, 0.045f), NormPoint(0.250f, 0.065f), NormPoint(0.330f, 0.082f),
                NormPoint(0.410f, 0.088f), NormPoint(0.490f, 0.072f), NormPoint(0.560f, 0.052f),
                NormPoint(0.640f, 0.075f), NormPoint(0.720f, 0.092f), NormPoint(0.790f, 0.082f),
                NormPoint(0.840f, 0.052f)
            ),
            BulbGroupName.WINDOW_SIDES to listOf(
                NormPoint(0.190f, 0.13f), NormPoint(0.185f, 0.21f), NormPoint(0.180f, 0.29f),
                NormPoint(0.180f, 0.37f), NormPoint(0.790f, 0.13f), NormPoint(0.795f, 0.21f),
                NormPoint(0.795f, 0.29f), NormPoint(0.795f, 0.37f)
            ),
            BulbGroupName.MANTEL to listOf(
                NormPoint(0.800f, 0.36f), NormPoint(0.860f, 0.35f),
                NormPoint(0.920f, 0.34f), NormPoint(0.970f, 0.33f)
            )
        )
    )

    val LandscapeConfig = SceneLayoutConfig(
        drawableName = "christmas_room_mosya",
        imageUrl = "https://lh3.googleusercontent.com/aida/ALJJyrCZQ-mFJYqTu8J-T6wNvNVKWXuZTQe66sW-gPnr3WOK3vqHewEhyBPfwXERCVI4yC3h7G1-gxFi7BhpWWswQofVjwUwgieq5ILrLGsqDy_PExHRrenTpNOk12rMbZ52hLkmt6GT1gfUXQXU4LonjZZ5Ya5pXI2_M6oAIO3-WiKzVmS-XcROhZWPFcx9RPX2PifLohnk8HLIHlW9X6mCRNejTmjqcvDracuNxRaKHxcqhePD8eK9o5j6NwOW0qFi",
        fallbackImageUrl = "https://lh3.googleusercontent.com/aida/ALJJyrDwvEkDeS8hbrlKDoUb0i-PW3zBHR00Jp1otK_L87QIMK1BgUEMMCIywOzqXhwwvB_tIKpzuBTumy6nH-He-5xZfxk3bAOIRUJoJqIjD1_W7ukCHyK1IhPjnJv910KKt-9ZTttUVVUdxB-sTKSS2vOYvmkBY8g7_1DLg_VHB1JE9M10qiklpoF0pxt16lCk5VLbzFiw0Ihx5Rw46o9a5V7QG_dDbpcRji93cyTT1L2zXAMbOwg-qKwcM-O0H678",
        customFileName = "custom_room_landscape.jpg",
        windowSnowBox = NormRect(0.305f, 0.12f, 0.375f, 0.48f),
        hearthGlowBox = NormRect(0.74f, 0.53f, 0.24f, 0.34f),
        hearthEmbersBox = NormRect(0.81f, 0.56f, 0.14f, 0.22f),
        candleHalos = listOf(
            CandlePoint(0.781f, 0.282f, 0),
            CandlePoint(0.807f, 0.295f, 400),
            CandlePoint(0.923f, 0.268f, 900),
            CandlePoint(0.951f, 0.230f, 200),
            CandlePoint(0.565f, 0.615f, 700)
        ),
        candleSizeDp = 26f to 32f,
        bulbSizeDp = 10f,
        snowCount = 36,
        emberCount = 10,
        mosyaHotspotBox = NormRect(0.61f, 0.55f, 0.17f, 0.32f),
        mosyaPurrPoint = NormPoint(0.695f, 0.52f),
        bulbGroups = mapOf(
            BulbGroupName.TREE_TOP to listOf(
                NormPoint(0.115f, 0.16f), NormPoint(0.135f, 0.20f), NormPoint(0.100f, 0.23f),
                NormPoint(0.155f, 0.25f), NormPoint(0.125f, 0.29f), NormPoint(0.085f, 0.31f),
                NormPoint(0.165f, 0.32f)
            ),
            BulbGroupName.TREE_MID to listOf(
                NormPoint(0.070f, 0.38f), NormPoint(0.110f, 0.40f), NormPoint(0.150f, 0.41f),
                NormPoint(0.185f, 0.43f), NormPoint(0.055f, 0.48f), NormPoint(0.095f, 0.50f),
                NormPoint(0.140f, 0.51f), NormPoint(0.195f, 0.52f), NormPoint(0.220f, 0.54f)
            ),
            BulbGroupName.TREE_BASE to listOf(
                NormPoint(0.040f, 0.58f), NormPoint(0.085f, 0.61f), NormPoint(0.135f, 0.62f),
                NormPoint(0.180f, 0.64f), NormPoint(0.230f, 0.65f), NormPoint(0.035f, 0.69f),
                NormPoint(0.090f, 0.71f), NormPoint(0.150f, 0.72f), NormPoint(0.210f, 0.73f),
                NormPoint(0.265f, 0.73f)
            ),
            BulbGroupName.WINDOW_SWAG to listOf(
                NormPoint(0.285f, 0.045f), NormPoint(0.320f, 0.080f), NormPoint(0.365f, 0.105f),
                NormPoint(0.415f, 0.112f), NormPoint(0.465f, 0.095f), NormPoint(0.515f, 0.065f),
                NormPoint(0.565f, 0.092f), NormPoint(0.615f, 0.115f), NormPoint(0.665f, 0.102f),
                NormPoint(0.705f, 0.060f)
            ),
            BulbGroupName.WINDOW_SIDES to listOf(
                NormPoint(0.282f, 0.16f), NormPoint(0.280f, 0.24f), NormPoint(0.279f, 0.32f),
                NormPoint(0.278f, 0.40f), NormPoint(0.277f, 0.48f), NormPoint(0.698f, 0.16f),
                NormPoint(0.700f, 0.24f), NormPoint(0.702f, 0.32f), NormPoint(0.704f, 0.40f),
                NormPoint(0.706f, 0.48f)
            ),
            BulbGroupName.MANTEL to listOf(
                NormPoint(0.745f, 0.345f), NormPoint(0.785f, 0.330f), NormPoint(0.830f, 0.315f),
                NormPoint(0.875f, 0.298f), NormPoint(0.920f, 0.280f), NormPoint(0.965f, 0.265f)
            )
        )
    )

    val PurrPhrases = listOf(
        "Мур-р-р...",
        "Мося греется у огня",
        "Уютного Рождества!",
        "Мяу! Ждём чудес"
    )
}

object ChristmasCatalog {
    private const val G3 = 196.00f
    private const val A3 = 220.00f
    private const val B3 = 246.94f
    private const val C4 = 261.63f
    private const val D4 = 293.66f
    private const val E4 = 329.63f
    private const val F4 = 349.23f
    private const val F4S = 369.99f
    private const val G4 = 392.00f
    private const val A4 = 440.00f
    private const val B4 = 493.88f
    private const val C5 = 523.25f
    private const val D5 = 587.33f

    private fun z(group: BulbGroupName) = MelodyAccentGroup.Zone(group)

    val Tracks = listOf(
        ChristmasTrack(
            id = "we-wish",
            title = "We Wish You a Merry Christmas",
            notes = listOf(
                MelodyNote(D4, G3, 1f, z(BulbGroupName.TREE_BASE), 0.40f),
                MelodyNote(G4, G3, 1f, z(BulbGroupName.TREE_MID), 0.50f),
                MelodyNote(G4, null, 0.5f, z(BulbGroupName.TREE_MID), 0.45f),
                MelodyNote(A4, null, 0.5f, z(BulbGroupName.TREE_TOP), 0.55f),
                MelodyNote(G4, null, 0.5f, z(BulbGroupName.TREE_MID), 0.50f),
                MelodyNote(F4S, null, 0.5f, z(BulbGroupName.WINDOW_SIDES), 0.55f),
                MelodyNote(E4, C4, 1f, z(BulbGroupName.WINDOW_SWAG), 0.65f),
                MelodyNote(E4, null, 1f, z(BulbGroupName.WINDOW_SWAG), 0.60f),
                MelodyNote(E4, null, 1f, z(BulbGroupName.MANTEL), 0.65f),

                MelodyNote(A4, A3, 1f, z(BulbGroupName.TREE_TOP), 0.72f),
                MelodyNote(A4, null, 0.5f, z(BulbGroupName.TREE_TOP), 0.65f),
                MelodyNote(B4, null, 0.5f, z(BulbGroupName.WINDOW_SWAG), 0.78f),
                MelodyNote(A4, null, 0.5f, z(BulbGroupName.TREE_TOP), 0.70f),
                MelodyNote(G4, null, 0.5f, z(BulbGroupName.TREE_MID), 0.68f),
                MelodyNote(F4S, D4 / 2f, 1f, z(BulbGroupName.MANTEL), 0.75f),
                MelodyNote(D4, null, 1f, z(BulbGroupName.TREE_BASE), 0.62f),
                MelodyNote(D4, null, 1f, z(BulbGroupName.TREE_BASE), 0.62f),

                MelodyNote(B4, B3, 1f, z(BulbGroupName.WINDOW_SWAG), 0.85f),
                MelodyNote(B4, null, 0.5f, z(BulbGroupName.WINDOW_SWAG), 0.80f),
                MelodyNote(C5, null, 0.5f, z(BulbGroupName.TREE_TOP), 0.90f),
                MelodyNote(B4, null, 0.5f, z(BulbGroupName.WINDOW_SWAG), 0.85f),
                MelodyNote(A4, null, 0.5f, z(BulbGroupName.TREE_MID), 0.80f),
                MelodyNote(G4, G3, 1f, MelodyAccentGroup.All, 1.00f),
                MelodyNote(E4, null, 1f, z(BulbGroupName.WINDOW_SIDES), 0.78f),
                MelodyNote(D4, null, 0.5f, z(BulbGroupName.TREE_BASE), 0.70f),
                MelodyNote(D4, null, 0.5f, z(BulbGroupName.TREE_BASE), 0.72f),

                MelodyNote(E4, C4, 1f, z(BulbGroupName.MANTEL), 0.82f),
                MelodyNote(A4, D4, 1f, z(BulbGroupName.TREE_TOP), 0.88f),
                MelodyNote(F4S, null, 1f, z(BulbGroupName.WINDOW_SWAG), 0.84f),
                MelodyNote(G4, G3, 2f, MelodyAccentGroup.All, 1.00f)
            )
        ),
        ChristmasTrack(
            id = "jingle-bells",
            title = "Jingle Bells",
            notes = listOf(
                MelodyNote(E4, C4, 0.75f, z(BulbGroupName.TREE_BASE), 0.55f),
                MelodyNote(E4, null, 0.75f, z(BulbGroupName.TREE_MID), 0.60f),
                MelodyNote(E4, null, 1.5f, z(BulbGroupName.TREE_TOP), 0.72f),
                MelodyNote(E4, C4, 0.75f, z(BulbGroupName.WINDOW_SIDES), 0.62f),
                MelodyNote(E4, null, 0.75f, z(BulbGroupName.WINDOW_SWAG), 0.68f),
                MelodyNote(E4, null, 1.5f, z(BulbGroupName.MANTEL), 0.78f),
                MelodyNote(E4, G3, 0.75f, z(BulbGroupName.TREE_TOP), 0.78f),
                MelodyNote(G4, null, 0.75f, z(BulbGroupName.WINDOW_SWAG), 0.85f),
                MelodyNote(C4, C4, 1.0f, z(BulbGroupName.TREE_BASE), 0.72f),
                MelodyNote(D4, null, 0.5f, z(BulbGroupName.TREE_MID), 0.76f),
                MelodyNote(E4, C4, 2.0f, MelodyAccentGroup.All, 0.96f),

                MelodyNote(F4, F4 / 2f, 0.75f, z(BulbGroupName.WINDOW_SIDES), 0.75f),
                MelodyNote(F4, null, 0.75f, z(BulbGroupName.WINDOW_SWAG), 0.78f),
                MelodyNote(F4, null, 1.0f, z(BulbGroupName.MANTEL), 0.82f),
                MelodyNote(F4, null, 0.5f, z(BulbGroupName.MANTEL), 0.76f),
                MelodyNote(F4, C4, 0.75f, z(BulbGroupName.TREE_MID), 0.78f),
                MelodyNote(E4, null, 0.75f, z(BulbGroupName.TREE_BASE), 0.74f),
                MelodyNote(E4, null, 0.75f, z(BulbGroupName.TREE_TOP), 0.78f),
                MelodyNote(E4, null, 0.75f, z(BulbGroupName.WINDOW_SWAG), 0.80f),
                MelodyNote(G4, G3, 0.75f, z(BulbGroupName.MANTEL), 0.90f),
                MelodyNote(G4, null, 0.75f, z(BulbGroupName.WINDOW_SWAG), 0.92f),
                MelodyNote(F4, null, 0.75f, z(BulbGroupName.TREE_MID), 0.84f),
                MelodyNote(D4, null, 0.75f, z(BulbGroupName.TREE_BASE), 0.80f),
                MelodyNote(C4, C4, 2.0f, MelodyAccentGroup.All, 1.00f)
            )
        ),
        ChristmasTrack(
            id = "silent-night",
            title = "Silent Night",
            notes = listOf(
                MelodyNote(G4, C4, 1.5f, z(BulbGroupName.MANTEL), 0.45f),
                MelodyNote(A4, null, 0.5f, z(BulbGroupName.WINDOW_SIDES), 0.50f),
                MelodyNote(G4, null, 1.0f, z(BulbGroupName.TREE_MID), 0.48f),
                MelodyNote(E4, C4, 2.5f, z(BulbGroupName.TREE_BASE), 0.42f),

                MelodyNote(G4, C4, 1.5f, z(BulbGroupName.WINDOW_SWAG), 0.55f),
                MelodyNote(A4, null, 0.5f, z(BulbGroupName.TREE_TOP), 0.60f),
                MelodyNote(G4, null, 1.0f, z(BulbGroupName.WINDOW_SIDES), 0.55f),
                MelodyNote(E4, C4, 2.5f, z(BulbGroupName.MANTEL), 0.50f),

                MelodyNote(D5, G3, 2.0f, z(BulbGroupName.TREE_TOP), 0.88f),
                MelodyNote(D5, null, 1.0f, z(BulbGroupName.WINDOW_SWAG), 0.85f),
                MelodyNote(B4, G3, 2.5f, MelodyAccentGroup.All, 0.95f),

                MelodyNote(C5, C4, 2.0f, z(BulbGroupName.TREE_TOP), 0.85f),
                MelodyNote(C5, null, 1.0f, z(BulbGroupName.WINDOW_SWAG), 0.80f),
                MelodyNote(G4, C4, 2.5f, z(BulbGroupName.TREE_MID), 0.68f),

                MelodyNote(A4, F4 / 2f, 2.0f, z(BulbGroupName.MANTEL), 0.72f),
                MelodyNote(A4, null, 1.0f, z(BulbGroupName.WINDOW_SIDES), 0.65f),
                MelodyNote(C5, null, 1.5f, z(BulbGroupName.TREE_TOP), 0.82f),
                MelodyNote(B4, null, 0.5f, z(BulbGroupName.WINDOW_SWAG), 0.75f),
                MelodyNote(A4, null, 1.0f, z(BulbGroupName.TREE_MID), 0.68f),
                MelodyNote(G4, C4, 1.5f, z(BulbGroupName.TREE_BASE), 0.58f),
                MelodyNote(A4, null, 0.5f, z(BulbGroupName.TREE_MID), 0.54f),
                MelodyNote(G4, null, 1.0f, z(BulbGroupName.MANTEL), 0.50f),
                MelodyNote(E4, C4, 2.5f, MelodyAccentGroup.All, 0.75f)
            )
        )
    )
}
