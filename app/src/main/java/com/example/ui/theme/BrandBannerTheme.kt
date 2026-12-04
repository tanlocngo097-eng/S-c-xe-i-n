package com.example.ui.theme

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.data.EvBrand

data class BrandBannerStyle(
    @param:DrawableRes val bannerResId: Int,
    val scrimLeft: Color,
    val scrimMid: Color,
    val scrimRight: Color,
    val badgeBg: Color,
    val badgeText: Color,
    val subtitleColor: Color,
    val taglineVi: String
)

fun EvBrand.bannerStyle(): BrandBannerStyle = when (this) {
    EvBrand.VINFAST -> BrandBannerStyle(
        bannerResId = R.drawable.img_hero_vinfast_1796389622425,
        scrimLeft = Color(0xEC071D2E),
        scrimMid = Color(0xAD071D2E),
        scrimRight = Color(0x38071D2E),
        badgeBg = Color(0xFF00B87C),
        badgeText = Color(0xFFFFFFFF),
        subtitleColor = Color(0xFFCDEEE2),
        taglineVi = "VinFast Smart EV"
    )
    EvBrand.DAT_BIKE -> BrandBannerStyle(
        bannerResId = R.drawable.img_hero_datbike_1796389622276,
        scrimLeft = Color(0xEE181310),
        scrimMid = Color(0xB3181310),
        scrimRight = Color(0x38181310),
        badgeBg = Color(0xFFF97316),
        badgeText = Color(0xFFFFFFFF),
        subtitleColor = Color(0xFFFED7AA),
        taglineVi = "Dat Bike Performance"
    )
    EvBrand.YADEA -> BrandBannerStyle(
        bannerResId = R.drawable.img_hero_yadea_1796389623326,
        scrimLeft = Color(0xEC08222B),
        scrimMid = Color(0xAD08222B),
        scrimRight = Color(0x3808222B),
        badgeBg = Color(0xFF06B6D4),
        badgeText = Color(0xFFFFFFFF),
        subtitleColor = Color(0xFFCFFAFE),
        taglineVi = "Yadea Urban EV"
    )
    EvBrand.HONDA -> BrandBannerStyle(
        bannerResId = R.drawable.img_hero_japan_ev_1796389638599,
        scrimLeft = Color(0xEE220B10),
        scrimMid = Color(0xB3220B10),
        scrimRight = Color(0x38220B10),
        badgeBg = Color(0xFFDC2626),
        badgeText = Color(0xFFFFFFFF),
        subtitleColor = Color(0xFFFECACA),
        taglineVi = "Honda Electric"
    )
    EvBrand.YAMAHA -> BrandBannerStyle(
        bannerResId = R.drawable.img_hero_japan_ev_1796389638599,
        scrimLeft = Color(0xEE0B1836),
        scrimMid = Color(0xB30B1836),
        scrimRight = Color(0x380B1836),
        badgeBg = Color(0xFF2563EB),
        badgeText = Color(0xFFFFFFFF),
        subtitleColor = Color(0xFFDBEAFE),
        taglineVi = "Yamaha EV"
    )
    EvBrand.PEGA -> BrandBannerStyle(
        bannerResId = R.drawable.img_hero_student_ev_1796389636680,
        scrimLeft = Color(0xE80A2322),
        scrimMid = Color(0xA60A2322),
        scrimRight = Color(0x300A2322),
        badgeBg = Color(0xFF10B981),
        badgeText = Color(0xFFFFFFFF),
        subtitleColor = Color(0xFFD1FAE5),
        taglineVi = "Pega Electric"
    )
    EvBrand.DIBAO_OSAKAR -> BrandBannerStyle(
        bannerResId = R.drawable.img_hero_student_ev_1796389636680,
        scrimLeft = Color(0xE8161934),
        scrimMid = Color(0xA6161934),
        scrimRight = Color(0x30161934),
        badgeBg = Color(0xFF6366F1),
        badgeText = Color(0xFFFFFFFF),
        subtitleColor = Color(0xFFE0E7FF),
        taglineVi = "Dibao · Osakar · DK"
    )
    EvBrand.ESPERO_TAILG_JVC -> BrandBannerStyle(
        bannerResId = R.drawable.img_hero_student_ev_1796389636680,
        scrimLeft = Color(0xE80E2236),
        scrimMid = Color(0xA60E2236),
        scrimRight = Color(0x300E2236),
        badgeBg = Color(0xFF0EA5E9),
        badgeText = Color(0xFFFFFFFF),
        subtitleColor = Color(0xFFE0F2FE),
        taglineVi = "Espero · Tailg · JVC"
    )
    EvBrand.ANBICO_BEFORE_ALL -> BrandBannerStyle(
        bannerResId = R.drawable.img_hero_student_ev_1796389636680,
        scrimLeft = Color(0xE8092623),
        scrimMid = Color(0xA6092623),
        scrimRight = Color(0x30092623),
        badgeBg = Color(0xFF0D9488),
        badgeText = Color(0xFFFFFFFF),
        subtitleColor = Color(0xFFCCFBF1),
        taglineVi = "Anbico · Before All · Kazuki"
    )
    EvBrand.EBIKE_CLASSIC -> BrandBannerStyle(
        bannerResId = R.drawable.img_hero_student_ev_1796389636680,
        scrimLeft = Color(0xEA261A0A),
        scrimMid = Color(0xAA261A0A),
        scrimRight = Color(0x34261A0A),
        badgeBg = Color(0xFFD97706),
        badgeText = Color(0xFFFFFFFF),
        subtitleColor = Color(0xFFFEF3C7),
        taglineVi = "Xe đạp điện phổ thông VN"
    )
    EvBrand.MINI_ASSIST_EBIKE -> BrandBannerStyle(
        bannerResId = R.drawable.img_hero_yadea_1796389623326,
        scrimLeft = Color(0xEC1B1136),
        scrimMid = Color(0xAD1B1136),
        scrimRight = Color(0x381B1136),
        badgeBg = Color(0xFF7C3AED),
        badgeText = Color(0xFFFFFFFF),
        subtitleColor = Color(0xFFEDE9FE),
        taglineVi = "Xe đạp điện Mini & Trợ lực"
    )
    EvBrand.SELEX_NUEN -> BrandBannerStyle(
        bannerResId = R.drawable.img_hero_datbike_1796389622276,
        scrimLeft = Color(0xEE220C14),
        scrimMid = Color(0xB3220C14),
        scrimRight = Color(0x38220C14),
        badgeBg = Color(0xFFE11D48),
        badgeText = Color(0xFFFFFFFF),
        subtitleColor = Color(0xFFFFE4E6),
        taglineVi = "Selex · NUEN · Xe điện Việt"
    )
    EvBrand.UNIVERSAL_STANDARD -> BrandBannerStyle(
        bannerResId = R.drawable.img_ev_hero_1796377279703,
        scrimLeft = Color(0xEC081C2E),
        scrimMid = Color(0xAD081C2E),
        scrimRight = Color(0x38081C2E),
        badgeBg = Color(0xFF0284C7),
        badgeText = Color(0xFFFFFFFF),
        subtitleColor = Color(0xFFE0F2FE),
        taglineVi = "Chuẩn Ắc quy & Pin phổ thông"
    )
    EvBrand.OTHER -> BrandBannerStyle(
        bannerResId = R.drawable.img_ev_hero_1796377279703,
        scrimLeft = Color(0xEC09131C),
        scrimMid = Color(0xAD09131C),
        scrimRight = Color(0x3809131C),
        badgeBg = Color(0xFF009160),
        badgeText = Color(0xFFFFFFFF),
        subtitleColor = Color(0xFFD5E3EC),
        taglineVi = "Xe điện tùy chỉnh"
    )
}
