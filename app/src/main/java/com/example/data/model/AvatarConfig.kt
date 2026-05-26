package com.example.data.model

enum class GenderType {
    MALE, FEMALE, ROBOT
}

enum class SkinTone(val displayName: String, val hexColor: String) {
    LIGHT("فاتح", "#FFF0E0"),
    NATURAL("طبيعي", "#F5D1B3"),
    TAN("قمحي", "#D9A07D"),
    BROWN("أسمر", "#8C5E3C"),
    DARK("داكن", "#442116"),
    ROYAL_BLUE("روبوت ذكي", "#90A4AE")
}

enum class Hairstyle(val displayName: String) {
    SHORT("شعر قصير"),
    LONG("شعر مجعد عالي"),
    TRA_SHEMAGH("غترة وشماغ عربي"),
    TRA_HIJAB("حجاب وقار"),
    CAP("قبعة شبابية"),
    NONE("أصلع / كلاسيكي")
}

enum class OutfitType(val displayName: String) {
    THOBE("ثوب تقليدي"),
    CASUAL("سترة كاجوال (هودي)"),
    SUIT("بدلة رسمية أنيقة"),
    SPORT("ملابس رياضية")
}

enum class EyesStyle(val displayName: String, val hexColor: String) {
    CALM("هادئة", "#404040"),
    BLUE("زرقاء ذكية", "#1E88E5"),
    GREEN("خضراء غامضة", "#4CAF50"),
    AMBER("عسلية دافئة", "#FFB300")
}

enum class BackgroundTheme(val displayName: String, val startHex: String, val endHex: String) {
    STUDIO("أستوديو إخباري", "#1A237E", "#070B19"),
    NATURE("طبيعة ريفية", "#1B5E20", "#0B2D0E"),
    NEON_CITY("أضواء النيون", "#212121", "#4A148C"),
    OFFICE("مكتب عمل هادئ", "#3E2723", "#1A0F0D"),
    ROYAL_PLATFORM("منصة ملكية", "#BF953F", "#1D1912")
}

data class AvatarConfig(
    val id: Long = 0,
    val name: String = "راوي",
    val gender: GenderType = GenderType.MALE,
    val skinTone: SkinTone = SkinTone.TAN,
    val hairstyle: Hairstyle = Hairstyle.TRA_SHEMAGH,
    val outfit: OutfitType = OutfitType.THOBE,
    val outfitColorHex: String = "#FFFFFF",
    val eyesStyle: EyesStyle = EyesStyle.CALM,
    val beardStyle: String = "LIGHT", // NONE, LIGHT, FULL
    val backgroundTheme: BackgroundTheme = BackgroundTheme.STUDIO,
    val wearGlasses: Boolean = false,
    val voiceSpeed: Float = 1.0f,
    val voicePitch: Float = 1.0f
)
