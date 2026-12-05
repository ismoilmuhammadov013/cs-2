package com.example.data

enum class Team(val labelUz: String, val shortLabelUz: String) {
    ATTACKERS("Hujumchilar", "HUJ"),
    DEFENDERS("Himoyachilar", "HIM")
}

enum class GraphicsQuality(
    val labelUz: String,
    val descriptionUz: String,
    val renderScale: Float,
    val maxParticles: Int,
    val dynamicFlashEnabled: Boolean
) {
    LOW(
        labelUz = "Past",
        descriptionUz = "Zaif telefonlar uchun yuqori tezlik (65% o'lcham)",
        renderScale = 0.65f,
        maxParticles = 24,
        dynamicFlashEnabled = false
    ),
    MEDIUM(
        labelUz = "O'rta",
        descriptionUz = "Muvozanatli sifat va tezlik (85% o'lcham)",
        renderScale = 0.85f,
        maxParticles = 56,
        dynamicFlashEnabled = true
    ),
    HIGH(
        labelUz = "Yuqori",
        descriptionUz = "To'liq HD aniqlik va yorug'lik effektlari",
        renderScale = 1.0f,
        maxParticles = 96,
        dynamicFlashEnabled = true
    )
}

enum class BotDifficulty(
    val labelUz: String,
    val reactionSeconds: Float,
    val aimSpreadDeg: Float,
    val accuracyFactor: Float
) {
    EASY("Oson", 0.55f, 5.2f, 0.45f),
    NORMAL("O'rtacha", 0.34f, 3.0f, 0.70f),
    HARD("Qiyin", 0.18f, 1.5f, 0.90f)
}

enum class MapId(
    val titleUz: String,
    val subtitleUz: String,
    val descriptionUz: String
) {
    DESERT_FORTRESS(
        titleUz = "Qum Qal'a",
        subtitleUz = "Cho'l qo'rg'oni • A / B nuqtalar",
        descriptionUz = "Ochiq markaziy darvoza, tor bozor yo'lagi va baland A maydoni."
    ),
    INDUSTRIAL_PLANT(
        titleUz = "Sanoat Zavodi",
        subtitleUz = "Po'lat ombori • A / B nuqtalar",
        descriptionUz = "Yuk konteynerlari, temir yo'laklar va tez yaqin masofa janglari."
    ),
    ANCIENT_CITY(
        titleUz = "Qadimiy Shahar",
        subtitleUz = "Tosh maydon • A / B nuqtalar",
        descriptionUz = "Qadimiy ravoqlar, ko'p qavatli minora va taktik pistirma burchaklari."
    )
}

enum class WeaponSlot(val labelUz: String) {
    PRIMARY("Asosiy"),
    SECONDARY("To'pponcha"),
    MELEE("Pichoq"),
    BOMB("C4 Bomba")
}

enum class WeaponId(
    val displayNameUz: String,
    val categoryUz: String,
    val slot: WeaponSlot,
    val price: Int,
    val damage: Int,
    val headshotMultiplier: Float,
    val fireIntervalSec: Float,
    val isAutomatic: Boolean,
    val magSize: Int,
    val reserveMax: Int,
    val reloadSec: Float,
    val pellets: Int,
    val baseSpreadDeg: Float,
    val moveSpreadDeg: Float,
    val recoilPitchDeg: Float,
    val recoilYawDeg: Float,
    val rangeMeters: Float,
    val moveSpeedMul: Float,
    val hasScope: Boolean,
    val teamRestriction: Team? = null
) {
    KNIFE(
        displayNameUz = "Taktik Pichoq",
        categoryUz = "Yaqin jang",
        slot = WeaponSlot.MELEE,
        price = 0,
        damage = 55,
        headshotMultiplier = 1.6f,
        fireIntervalSec = 0.48f,
        isAutomatic = false,
        magSize = 0,
        reserveMax = 0,
        reloadSec = 0f,
        pellets = 1,
        baseSpreadDeg = 0f,
        moveSpreadDeg = 0f,
        recoilPitchDeg = 0.6f,
        recoilYawDeg = 0.4f,
        rangeMeters = 2.6f,
        moveSpeedMul = 1.15f,
        hasScope = false
    ),
    PISTOL_G18(
        displayNameUz = "Taktik G-18",
        categoryUz = "To'pponcha",
        slot = WeaponSlot.SECONDARY,
        price = 0,
        damage = 28,
        headshotMultiplier = 2.4f,
        fireIntervalSec = 0.19f,
        isAutomatic = false,
        magSize = 18,
        reserveMax = 90,
        reloadSec = 1.45f,
        pellets = 1,
        baseSpreadDeg = 0.9f,
        moveSpreadDeg = 2.2f,
        recoilPitchDeg = 1.3f,
        recoilYawDeg = 0.5f,
        rangeMeters = 65f,
        moveSpeedMul = 1.03f,
        hasScope = false
    ),
    PISTOL_BURGUT(
        displayNameUz = "Burgut .50",
        categoryUz = "Og'ir to'pponcha",
        slot = WeaponSlot.SECONDARY,
        price = 700,
        damage = 52,
        headshotMultiplier = 2.5f,
        fireIntervalSec = 0.34f,
        isAutomatic = false,
        magSize = 7,
        reserveMax = 35,
        reloadSec = 1.75f,
        pellets = 1,
        baseSpreadDeg = 0.6f,
        moveSpreadDeg = 3.2f,
        recoilPitchDeg = 3.2f,
        recoilYawDeg = 1.1f,
        rangeMeters = 85f,
        moveSpeedMul = 0.98f,
        hasScope = false
    ),
    SHOTGUN_KOBRA(
        displayNameUz = "Kobra M870",
        categoryUz = "Drobovik",
        slot = WeaponSlot.PRIMARY,
        price = 1250,
        damage = 19,
        headshotMultiplier = 1.8f,
        fireIntervalSec = 0.78f,
        isAutomatic = false,
        magSize = 6,
        reserveMax = 30,
        reloadSec = 2.25f,
        pellets = 7,
        baseSpreadDeg = 5.4f,
        moveSpreadDeg = 2.0f,
        recoilPitchDeg = 4.2f,
        recoilYawDeg = 1.4f,
        rangeMeters = 28f,
        moveSpeedMul = 0.94f,
        hasScope = false
    ),
    RIFLE_AK74(
        displayNameUz = "AK-74M",
        categoryUz = "Avtomat",
        slot = WeaponSlot.PRIMARY,
        price = 2700,
        damage = 36,
        headshotMultiplier = 3.0f,
        fireIntervalSec = 0.105f,
        isAutomatic = true,
        magSize = 30,
        reserveMax = 90,
        reloadSec = 2.1f,
        pellets = 1,
        baseSpreadDeg = 0.8f,
        moveSpreadDeg = 3.4f,
        recoilPitchDeg = 1.65f,
        recoilYawDeg = 0.85f,
        rangeMeters = 120f,
        moveSpeedMul = 0.90f,
        hasScope = false
    ),
    RIFLE_M4(
        displayNameUz = "M4-Qalqon",
        categoryUz = "Avtomat",
        slot = WeaponSlot.PRIMARY,
        price = 2900,
        damage = 33,
        headshotMultiplier = 2.8f,
        fireIntervalSec = 0.095f,
        isAutomatic = true,
        magSize = 30,
        reserveMax = 90,
        reloadSec = 2.0f,
        pellets = 1,
        baseSpreadDeg = 0.65f,
        moveSpreadDeg = 2.9f,
        recoilPitchDeg = 1.30f,
        recoilYawDeg = 0.65f,
        rangeMeters = 120f,
        moveSpeedMul = 0.92f,
        hasScope = false
    ),
    SNIPER_MERGAN(
        displayNameUz = "Mergan X9",
        categoryUz = "Snayper miltig'i",
        slot = WeaponSlot.PRIMARY,
        price = 4500,
        damage = 112,
        headshotMultiplier = 3.2f,
        fireIntervalSec = 1.25f,
        isAutomatic = false,
        magSize = 5,
        reserveMax = 25,
        reloadSec = 2.65f,
        pellets = 1,
        baseSpreadDeg = 0.12f,
        moveSpreadDeg = 6.0f,
        recoilPitchDeg = 4.8f,
        recoilYawDeg = 1.2f,
        rangeMeters = 180f,
        moveSpeedMul = 0.82f,
        hasScope = true
    )
}

data class GameSettings(
    val graphicsQuality: GraphicsQuality = GraphicsQuality.MEDIUM,
    val touchSensitivity: Float = 1.0f,
    val soundEnabled: Boolean = true,
    val soundVolume: Float = 0.85f,
    val showFps: Boolean = true,
    val autoFireAssist: Boolean = false,
    val botDifficulty: BotDifficulty = BotDifficulty.NORMAL,
    val roundsToWin: Int = 7
)

data class PlayerStats(
    val matchesPlayed: Int = 0,
    val matchesWon: Int = 0,
    val totalKills: Int = 0,
    val totalDeaths: Int = 0,
    val totalHeadshots: Int = 0,
    val bombsPlanted: Int = 0,
    val bombsDefused: Int = 0
) {
    val kdRatio: Float
        get() = if (totalDeaths == 0) totalKills.toFloat() else totalKills.toFloat() / totalDeaths.toFloat()

    val winRatePercent: Int
        get() = if (matchesPlayed == 0) 0 else ((matchesWon * 100f) / matchesPlayed).toInt()

    val headshotPercent: Int
        get() = if (totalKills == 0) 0 else ((totalHeadshots * 100f) / totalKills).toInt()

    val rankTitleUz: String
        get() = when {
            matchesWon >= 25 && totalKills >= 250 -> "General Qalqon"
            matchesWon >= 15 && totalKills >= 140 -> "Polkovnik"
            matchesWon >= 8 && totalKills >= 70 -> "Kapitan"
            matchesWon >= 3 && totalKills >= 25 -> "Leytenant"
            matchesPlayed >= 1 -> "Serjant"
            else -> "Yangi Askar"
        }
}
