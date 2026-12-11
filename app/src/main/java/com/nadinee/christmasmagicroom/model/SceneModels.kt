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
        imageUrl = "https://lh3.googleusercontent.com/aida/ALJJyrAz3_R7JC9-RyMAI4ueoUFNfR-z1XFhMxyU7HXlcgCdRjKH8iHx2tYsI0wKqsQYIrq9VV81IZ_eI-BzS1r3gQ4hvsfRcnhkOabUwifmVzSpnT0BXP_9iZtSUTzjpFKLcqZWFdLLS5KyOQhsq3PSqLHHewL2vXjEd8_Sl8ePzKMszORp-oZnlEexwtjU0xZkW1VmNlxDKoWdgG9U2gSW6wNkIoYC3hNOgP0DAeMJgyGzullno5D53XoSVSBefsj4KRA86XdnqA",
        fallbackImageUrl = "https://lh3.googleusercontent.com/aida/ALJJyrC5KL-k088NGAEB81k2cR4rQW3RuHBFLlDMsNyr-NQO5YzTcln9QnHQk_KAHvIv8IBIw2cQuQxoUBe_lIMF0_vkgeheHZtgku9PkGNvEYQ4fK1JMiytgOrkm2YBSVtToAuG2-7bbWv0otXiWUG4vac6l1abzD4bpSGjQGbE-CyVTr8a8zqODZEVzbJAQGyZkzQq4yiy6c0qZ5iFH41qOeD7_J-iYJEBGrIuidzunsuf3HR7aoZaQG_iQrIqdZ3iSsc5PYoKgw",
        customFileName = "custom_room_portrait.jpg",
        windowSnowBox = NormRect(0.165f, 0.105f, 0.665f, 0.415f),
        hearthGlowBox = NormRect(0.88f, 0.53f, 0.20f, 0.20f),
        hearthEmbersBox = NormRect(0.92f, 0.54f, 0.08f, 0.15f),
        candleHalos = listOf(
            CandlePoint(0.762f, 0.552f, 0),
            CandlePoint(0.810f, 0.576f, 400),
            CandlePoint(0.958f, 0.318f, 750)
        ),
        candleSizeDp = 22f to 28f,
        bulbSizeDp = 9f,
        snowCount = 34,
        emberCount = 8,
        mosyaHotspotBox = NormRect(0.50f, 0.62f, 0.38f, 0.27f),
        mosyaPurrPoint = NormPoint(0.70f, 0.59f),
        bulbGroups = mapOf(
            BulbGroupName.TREE_TOP to listOf(
                NormPoint(0.015f, 0.20f), NormPoint(0.055f, 0.23f), NormPoint(0.025f, 0.27f),
                NormPoint(0.085f, 0.30f), NormPoint(0.045f, 0.34f), NormPoint(0.105f, 0.36f)
            ),
            BulbGroupName.TREE_MID to listOf(
                NormPoint(0.020f, 0.40f), NormPoint(0.085f, 0.42f), NormPoint(0.150f, 0.44f),
                NormPoint(0.030f, 0.48f), NormPoint(0.105f, 0.50f), NormPoint(0.185f, 0.52f),
                NormPoint(0.060f, 0.54f)
            ),
            BulbGroupName.TREE_BASE to listOf(
                NormPoint(0.025f, 0.58f), NormPoint(0.115f, 0.60f), NormPoint(0.205f, 0.62f),
                NormPoint(0.040f, 0.66f), NormPoint(0.145f, 0.68f), NormPoint(0.245f, 0.69f),
                NormPoint(0.080f, 0.72f)
            ),
            BulbGroupName.WINDOW_SWAG to listOf(
                NormPoint(0.140f, 0.052f), NormPoint(0.220f, 0.072f), NormPoint(0.310f, 0.086f),
                NormPoint(0.410f, 0.062f), NormPoint(0.500f, 0.044f), NormPoint(0.590f, 0.064f),
                NormPoint(0.690f, 0.086f), NormPoint(0.790f, 0.072f), NormPoint(0.880f, 0.052f)
            ),
            BulbGroupName.WINDOW_SIDES to listOf(
                NormPoint(0.135f, 0.13f), NormPoint(0.135f, 0.21f), NormPoint(0.135f, 0.29f),
                NormPoint(0.135f, 0.37f), NormPoint(0.855f, 0.13f), NormPoint(0.855f, 0.21f),
                NormPoint(0.855f, 0.29f), NormPoint(0.855f, 0.37f)
            ),
            BulbGroupName.MANTEL to listOf(
                NormPoint(0.880f, 0.16f), NormPoint(0.915f, 0.23f),
                NormPoint(0.950f, 0.30f), NormPoint(0.980f, 0.35f)
            )
        )
    )

    val LandscapeConfig = SceneLayoutConfig(
        drawableName = "christmas_room_mosya",
        imageUrl = "https://lh3.googleusercontent.com/aida/ALJJyrCZQ-mFJYqTu8J-T6wNvNVKWXuZTQe66sW-gPnr3WOK3vqHewEhyBPfwXERCVI4yC3h7G1-gxFi7BhpWWswQofVjwUwgieq5ILrLGsqDy_PExHRrenTpNOk12rMbZ52hLkmt6GT1gfUXQXU4LonjZZ5Ya5pXI2_M6oAIO3-WiKzVmS-XcROhZWPFcx9RPX2PifLohnk8HLIHlW9X6mCRNejTmjqcvDracuNxRaKHxcqhePD8eK9o5j6NwOW0qFi",
        fallbackImageUrl = "https://lh3.googleusercontent.com/aida/ALJJyrDwvEkDeS8hbrlKDoUb0i-PW3zBHR00Jp1otK_L87QIMK1BgUEMMCIywOzqXhwwvB_tIKpzuBTumy6nH-He-5xZfxk3bAOIRUJoJqIjD1_W7ukCHyK1IhPjnJv910KKt-9ZTttUVVUdxB-sTKSS2vOYvmkBY8g7_1DLg_VHB1JE9M10qiklpoF0pxt16lCk5VLbzFiw0Ihx5Rw46o9a5V7QG_dDbpcRji93cyTT1L2zXAMbOwg-qKwcM-O0H678",
        customFileName = "custom_room_landscape.jpg",
        windowSnowBox = NormRect(0.26f, 0.105f, 0.45f, 0.50f),
        hearthGlowBox = NormRect(0.84f, 0.53f, 0.20f, 0.34f),
        hearthEmbersBox = NormRect(0.90f, 0.58f, 0.09f, 0.22f),
        candleHalos = listOf(
            CandlePoint(0.585f, 0.618f, 0),
            CandlePoint(0.615f, 0.638f, 400),
            CandlePoint(0.858f, 0.276f, 750),
            CandlePoint(0.892f, 0.284f, 300)
        ),
        candleSizeDp = 26f to 32f,
        bulbSizeDp = 10f,
        snowCount = 36,
        emberCount = 10,
        mosyaHotspotBox = NormRect(0.63f, 0.55f, 0.20f, 0.39f),
        mosyaPurrPoint = NormPoint(0.73f, 0.52f),
        bulbGroups = mapOf(
            BulbGroupName.TREE_TOP to listOf(
                NormPoint(0.035f, 0.13f), NormPoint(0.075f, 0.17f), NormPoint(0.115f, 0.22f),
                NormPoint(0.050f, 0.26f), NormPoint(0.135f, 0.29f), NormPoint(0.085f, 0.33f)
            ),
            BulbGroupName.TREE_MID to listOf(
                NormPoint(0.030f, 0.38f), NormPoint(0.095f, 0.40f), NormPoint(0.165f, 0.42f),
                NormPoint(0.045f, 0.47f), NormPoint(0.115f, 0.49f), NormPoint(0.185f, 0.51f),
                NormPoint(0.060f, 0.55f)
            ),
            BulbGroupName.TREE_BASE to listOf(
                NormPoint(0.035f, 0.60f), NormPoint(0.115f, 0.62f), NormPoint(0.205f, 0.64f),
                NormPoint(0.055f, 0.68f), NormPoint(0.145f, 0.70f), NormPoint(0.235f, 0.71f),
                NormPoint(0.090f, 0.74f)
            ),
            BulbGroupName.WINDOW_SWAG to listOf(
                NormPoint(0.240f, 0.050f), NormPoint(0.300f, 0.082f), NormPoint(0.370f, 0.102f),
                NormPoint(0.440f, 0.088f), NormPoint(0.510f, 0.062f), NormPoint(0.580f, 0.092f),
                NormPoint(0.650f, 0.106f), NormPoint(0.710f, 0.082f), NormPoint(0.760f, 0.060f)
            ),
            BulbGroupName.WINDOW_SIDES to listOf(
                NormPoint(0.228f, 0.13f), NormPoint(0.228f, 0.22f), NormPoint(0.228f, 0.31f),
                NormPoint(0.228f, 0.40f), NormPoint(0.228f, 0.49f), NormPoint(0.746f, 0.13f),
                NormPoint(0.746f, 0.22f), NormPoint(0.746f, 0.31f), NormPoint(0.746f, 0.40f),
                NormPoint(0.746f, 0.49f)
            ),
            BulbGroupName.MANTEL to listOf(
                NormPoint(0.795f, 0.310f), NormPoint(0.840f, 0.325f), NormPoint(0.890f, 0.338f),
                NormPoint(0.945f, 0.325f), NormPoint(0.985f, 0.310f)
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
