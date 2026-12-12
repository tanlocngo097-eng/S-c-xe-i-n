package com.example.ui.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.AppFontChoice
import com.example.data.AppLanguage
import com.example.data.BatteryChemistry
import com.example.data.EvBrand

data class AppStrings(
    val language: AppLanguage,
    val appName: String,
    val splashTagline: String,
    val splashLogoDesc: String,

    // Language Selection Screen
    val langSelectBadge: String,
    val langSelectTitle: String,
    val langSelectSubtitle: String,
    val langContinueButton: String,

    // Navigation
    val navEstimate: String,
    val navCatalog: String,
    val navTimer: String,
    val navSettings: String,

    // Tutorial Guide
    val tutorialHeaderBadge: String,
    val tutorialSwipeHint: String,
    val tutorialNextStep: String,
    val tutorialDoneButton: String,
    val tutorialSteps: List<TutorialSlideText>,

    // Onboarding
    val onboardingWelcomeTitle: String,
    val onboardingWelcomeSubtitle: String,
    val onboardingNameLabel: String,
    val onboardingNameHint: String,
    val onboardingDefaultName: String,
    val onboardingScooterLabel: String,
    val onboardingYearsLabel: String,
    val onboardingYearsUsedLabel: String,
    val onboardingNewChip: String,
    val onboardingYearChip: (Int) -> String,
    val onboardingUsageLabel: String,
    val onboardingHabitLabel: String,
    val onboardingSohTitle: (String) -> String,
    val onboardingDegradationNote: (Int, Int) -> String,
    val onboardingCyclesNote: (Int, Double, Double) -> String,
    val onboardingFinishButton: String,
    val filterAll: String,
    val filterEbike: String,
    val filterStudent16Plus: String,

    // Estimate Screen
    val greetingUser: (String) -> String,
    val changeScooterAction: String,
    val chargerChip: (Int) -> String,
    val fastChargerChip: (Int) -> String,
    val customChip: String,
    val dualBatteryPrompt: String,
    val dualBatterySimultaneousPrefix: String,
    val currentBatteryLabel: String,
    val targetBatteryLabel: String,
    val preset80Recommended: String,
    val preset90Balanced: String,
    val preset100Full: String,
    val barCurrentLabel: (Int) -> String,
    val barAddingLabel: (Int) -> String,
    val barTargetLabel: (Int) -> String,
    val decreaseLabel: (String) -> String,
    val increaseLabel: (String) -> String,
    val estimateCardTitle: String,
    val unplugAtClock: (String) -> String,
    val estimatedCostLine: (String) -> String,
    val startChargingTimer: String,
    val estimateFormulaSummary: (Int, Boolean, String) -> String,
    val detailsTitle: String,
    val detailsSubtitle: (Double, String) -> String,
    val collapseDetails: String,
    val expandDetails: String,
    val estCostCardTitle: String,
    val estCostUnitLabel: String,
    val energyDrawnTitle: String,
    val energyDrawnSub: String,
    val optimalFormulaLabel: String,
    val preChargeBufferLabel: String,
    val batteryCalibrationLabel: String,
    val batteryRemainingLabel: (Int, String) -> String,
    val alarmSoundRowLabel: String,
    val lowSocNoteLeadAcid: String,
    val lowSocNoteLithium: String,
    val taperNoticeBody: String,
    val tipsCardTitle: (String) -> String,
    val percentDialogRangeError: (Int, Int) -> String,
    val confirmAction: String,
    val cancelAction: String,
    val saveAction: String,
    val deleteAction: String,

    // Catalog Screen
    val catalogBackDesc: String,
    val catalogSubtitleCount: (Int) -> String,
    val catalogSearchHint: String,
    val catalogClearSearchDesc: String,
    val catalogEmptyTitle: String,
    val catalogEmptySubtitle: String,
    val catalogAddCustom: String,
    val catalogSelectedDesc: String,
    val badgeEbike: String,
    val badgeStudent16Plus: String,
    val badgeDualBattery: String,
    val fastSuffix: (Int) -> String,

    // Custom Dialogs
    val customDialogTitle: String,
    val customNameLabel: String,
    val customNameHint: String,
    val customCapacityLabel: String,
    val customChargerLabel: String,
    val customChemistryLabel: String,
    val customSaveAction: String,
    val customNameError: String,
    val customCapacityError: String,
    val customChargerError: String,
    val chargerDialogTitle: String,
    val chargerDialogSubtitle: (Int) -> String,
    val chargerPowerLabel: String,
    val chargerPowerError: String,
    val applyAction: String,
    val defaultWattsAction: (Int) -> String,

    // Timer Screen
    val timerTitle: String,
    val timerStatusCharging: String,
    val timerStatusPaused: String,
    val timerStatusIdle: String,
    val timerIdleHint: String,
    val timerGoEstimate: String,
    val timerRemainingLabel: String,
    val timerEstUnplugAt: (String) -> String,
    val timerPause: String,
    val timerResume: String,
    val timerAdd5m: String,
    val timerCancel: String,
    val timerTestRing: String,
    val timerDemo5s: String,
    val notifPermMissingTitle: String,
    val notifPermMissingBody: String,
    val enableAction: String,

    // Alarm Overlay & Notifications
    val alarmOverlayTitle: (Int) -> String,
    val alarmOverlaySubtitle: (String) -> String,
    val alarmSilentBadge: String,
    val alarmStopButton: String,
    val alarmStopSilentButton: String,
    val notifChannelName: String,
    val notifChannelDesc: String,
    val notifOngoingChannelName: String,
    val notifOngoingChannelDesc: String,
    val notifOngoingTitle: (String, Int, Int) -> String,
    val notifOngoingText: (String) -> String,
    val notifAlarmTitle: (String, Int) -> String,
    val notifAlarmBody: String,
    val notifAlarmBodySilent: String,
    val notifActionStop: String,
    val notifActionStopSilent: String,
    val defaultScooterFallback: String,

    // Settings Screen
    val settingsAppearanceSection: String,
    val settingsLanguageSection: String,
    val settingsTextFontSection: String,
    val settingsTextSizeLabel: String,
    val settingsResetSizeAction: String,
    val settingsFontChoiceLabel: String,
    val settingsTextPreviewSample: String,
    val settingsVehicleSection: String,
    val settingsNameTitle: String,
    val settingsNameEmptySubtitle: String,
    val settingsScooterTitle: String,
    val settingsBatteryHealthTitle: String,
    val settingsBatteryHealthSubtitle: (String, Int, Int) -> String,
    val settingsSoundSection: String,
    val settingsSilentTitle: String,
    val settingsSilentSubtitle: String,
    val settingsRingtoneSection: String,
    val settingsRingtoneHint: String,
    val settingsRingtoneSilentSub: String,
    val settingsVoiceRowSub: (Int) -> String,
    val settingsAccountSection: String,
    val logoutAction: String,
    val logoutSubtitle: String,
    val logoutDialogTitle: String,
    val logoutDialogBody: String,
    val batteryHealthSheetTitle: String,
    val batteryHealthNewChip: String,
    val batteryHealthCyclesSummary: (Int, Double, Double) -> String,
    val systemRingtonesLabel: String,
    val ringtonePreview: String,
    val ringtoneStopPreview: String,
    val voiceAlarmTitle: String,
    val voiceRecordingProgress: (Int, Int) -> String,
    val voiceRecordingHint: String,
    val voiceStopAndSave: String,
    val voiceSavedSub: (Int) -> String,
    val voiceRerecord: String,
    val voiceRecordCtaTitle: String,
    val voiceRecordCtaSub: String,
    val voiceStartRecording: String,
    val voiceMicDeniedError: String,
    val saveShortAction: String,
    val silentAlertShortLabel: String,
    val customScooterSpecPrefix: (Int) -> String,

    // Interactive Game Walkthrough
    val tourStepCounter: (Int, Int) -> String,
    val tourSkip: String,
    val tourBack: String,
    val tourNext: String,
    val tourFinish: String,
    val tourActionDoneBadge: String,
    val tourCatalogPausedHint: String,
    val settingsReplayTourTitle: String,
    val settingsReplayTourSub: String,
    val settingsBgmSection: String,
    val settingsBgmCardTitle: String,
    val settingsBgmOnPrefix: String,
    val settingsBgmOffSummary: String,
    val settingsBgmToggleTitle: String,
    val settingsBgmToggleSub: String,
    val settingsBgmVolumeLabel: String,
    val settingsBgmCustomTitle: String,
    val settingsBgmCustomUploadCta: String,
    val settingsBgmCustomEmptySub: String,
    val settingsBgmCustomSavedSub: (String) -> String,
    val settingsBgmCustomImporting: String,
    val settingsBgmCustomChangeAction: String,
    val tourVoiceToggleDesc: String,
    val tourVoiceMutedDesc: String,
    val tourIntroBadge: String,
    val tourIntroTitle: String,
    val tourIntroDesc: String,
    val tourIntroStartButton: String,
    val tourOutroBadge: String,
    val tourOutroTitle: String,
    val tourOutroDesc: String,
    val gameTourSteps: List<GameTourStepText>
) {
    fun fontChoiceLabel(choice: AppFontChoice): String = when (language) {
        AppLanguage.VI -> when (choice) {
            AppFontChoice.AUTO -> "Theo ngôn ngữ"
            AppFontChoice.BE_VIETNAM_PRO -> "Be Vietnam Pro"
            AppFontChoice.PLUS_JAKARTA_SANS -> "Plus Jakarta Sans"
            AppFontChoice.NUNITO -> "Nunito"
            AppFontChoice.SYSTEM -> "Hệ thống"
        }
        AppLanguage.EN -> when (choice) {
            AppFontChoice.AUTO -> "Auto (by language)"
            AppFontChoice.BE_VIETNAM_PRO -> "Be Vietnam Pro"
            AppFontChoice.PLUS_JAKARTA_SANS -> "Plus Jakarta Sans"
            AppFontChoice.NUNITO -> "Nunito"
            AppFontChoice.SYSTEM -> "System"
        }
    }

    fun brandTagline(brand: EvBrand): String = when (language) {
        AppLanguage.VI -> when (brand) {
            EvBrand.VINFAST -> "VinFast Smart EV"
            EvBrand.DAT_BIKE -> "Dat Bike Performance"
            EvBrand.YADEA -> "Yadea Urban EV"
            EvBrand.HONDA -> "Honda Electric"
            EvBrand.YAMAHA -> "Yamaha EV"
            EvBrand.PEGA -> "Pega Electric"
            EvBrand.DIBAO_OSAKAR -> "Dibao · Osakar · DK"
            EvBrand.ESPERO_TAILG_JVC -> "Espero · Tailg · JVC"
            EvBrand.ANBICO_BEFORE_ALL -> "Anbico · Before All · Kazuki"
            EvBrand.EBIKE_CLASSIC -> "Xe đạp điện phổ thông VN"
            EvBrand.MINI_ASSIST_EBIKE -> "Xe đạp điện Mini & Trợ lực"
            EvBrand.SELEX_NUEN -> "Selex · NUEN · Xe điện Việt"
            EvBrand.UNIVERSAL_STANDARD -> "Chuẩn ắc quy & Pin phổ thông"
            EvBrand.OTHER -> "Xe điện tùy chỉnh"
        }
        AppLanguage.EN -> when (brand) {
            EvBrand.VINFAST -> "VinFast Smart EV"
            EvBrand.DAT_BIKE -> "Dat Bike Performance"
            EvBrand.YADEA -> "Yadea Urban EV"
            EvBrand.HONDA -> "Honda Electric"
            EvBrand.YAMAHA -> "Yamaha EV"
            EvBrand.PEGA -> "Pega Electric"
            EvBrand.DIBAO_OSAKAR -> "Dibao · Osakar · DK"
            EvBrand.ESPERO_TAILG_JVC -> "Espero · Tailg · JVC"
            EvBrand.ANBICO_BEFORE_ALL -> "Anbico · Before All · Kazuki"
            EvBrand.EBIKE_CLASSIC -> "Classic Urban E-Bike"
            EvBrand.MINI_ASSIST_EBIKE -> "Mini & Assist E-Bike"
            EvBrand.SELEX_NUEN -> "Selex · NUEN · Vietnam EV"
            EvBrand.UNIVERSAL_STANDARD -> "Universal Battery Pack"
            EvBrand.OTHER -> "Custom Electric Scooter"
        }
    }

    fun chemistryPrimaryTip(chemistry: BatteryChemistry): String = when (language) {
        AppLanguage.VI -> when (chemistry) {
            BatteryChemistry.LFP -> "Pin LFP chịu sạc đầy 100% tốt hơn, nhưng rút ở 80–90% hằng ngày vẫn tối ưu nhiệt độ bộ sạc."
            BatteryChemistry.LITHIUM_ION -> "Pin Lithium-ion bền nhất khi duy trì trong khoảng 20% – 85%, hạn chế cắm sạc qua đêm."
            BatteryChemistry.LEAD_ACID -> "Ắc quy chì/Graphene nên sạc đầy 100% định kỳ nhưng cần rút sạc ngay sau khi đèn báo xanh để tránh phồng bình."
        }
        AppLanguage.EN -> when (chemistry) {
            BatteryChemistry.LFP -> "LFP batteries handle 100% charges well, though unplugging around 80–90% daily keeps charger heat lower."
            BatteryChemistry.LITHIUM_ION -> "Lithium-ion packs last longest between 20% and 85%; avoid leaving them plugged in overnight at 100%."
            BatteryChemistry.LEAD_ACID -> "Lead-acid / Graphene batteries should reach 100% regularly, but unplug soon after the green light turns on."
        }
    }

    fun careTips(chemistry: BatteryChemistry): List<String> = when (language) {
        AppLanguage.VI -> when (chemistry) {
            BatteryChemistry.LFP -> listOf(
                "Hằng ngày nên sạc trong khoảng 20% – 90% để giảm nhiệt cho bộ sạc và pin.",
                "Mỗi 1–2 tuần nên sạc đầy 100% một lần để mạch BMS cân bằng lại các cell pin.",
                "Sau khi chạy đường dài, hãy đợi 10–15 phút cho pin nguội bớt rồi mới cắm sạc."
            )
            BatteryChemistry.LITHIUM_ION -> listOf(
                "Mức sử dụng bền nhất là từ 20% đến 80–85%, hạn chế để pin cạn kiệt dưới 10%.",
                "Không nên cắm sạc qua đêm liên tục khi pin đã đầy 100%.",
                "Luôn đặt xe và bộ sạc ở nơi khô ráo, thoáng mát, tránh ánh nắng trực tiếp."
            )
            BatteryChemistry.LEAD_ACID -> listOf(
                "Nên sạc ngay sau khi đi về, tránh để bình yếu quá lâu gây hiện tượng sunfat hóa.",
                "Rút sạc ngay sau khi đèn báo chuyển xanh 15–30 phút để tránh phồng, chai bình.",
                "Chỉ dùng bộ sạc đúng điện áp và dòng điện theo khuyến nghị của hãng."
            )
        }
        AppLanguage.EN -> when (chemistry) {
            BatteryChemistry.LFP -> listOf(
                "Daily charging between 20% and 90% keeps both the battery and charger cooler.",
                "Charge to 100% once every 1–2 weeks so the BMS can balance all battery cells.",
                "After a long ride, let the battery cool for 10–15 minutes before plugging in."
            )
            BatteryChemistry.LITHIUM_ION -> listOf(
                "For longest lifespan, stay within 20% to 80–85% and avoid draining below 10%.",
                "Avoid leaving the scooter plugged in overnight once it reaches 100%.",
                "Always charge in a dry, well-ventilated spot away from direct sunlight."
            )
            BatteryChemistry.LEAD_ACID -> listOf(
                "Recharge soon after riding instead of leaving lead-acid batteries deeply discharged.",
                "Unplug within 15–30 minutes after the green indicator lights up to prevent swelling.",
                "Only use a charger matching the manufacturer's rated voltage and amperage."
            )
        }
    }

    fun localizeVoltageSpec(raw: String): String {
        if (language == AppLanguage.VI) return raw
        return raw
            .replace("Tùy chỉnh", "Custom")
            .replace("Pin LFP", "LFP")
            .replace("2 Pin LFP", "2× LFP")
            .replace("2 Pin Lithium", "2× Lithium")
            .replace("Ắc quy", "Lead-Acid")
            .replace("Bình", "Battery")
    }

    fun localizeDualNote(rawVi: String, rawEn: String = ""): String {
        if (language == AppLanguage.VI) return rawVi
        if (rawEn.isNotBlank()) return rawEn
        return when {
            rawVi.contains("đồng thời") -> "Charges both Lithium batteries simultaneously through the bike port."
            else -> "Uses 1 standard charger; charge one battery pack at a time."
        }
    }
}

data class TutorialSlideText(
    val stepLabel: String,
    val title: String,
    val description: String
)

data class GameTourStepText(
    val badge: String,
    val title: String,
    val description: String,
    val actionHint: String,
    val nextLabel: String? = null
)

private val VietnameseStrings = AppStrings(
    language = AppLanguage.VI,
    appName = "Sạc Xe Điện",
    splashTagline = "Tính thời gian sạc & hẹn giờ thông minh",
    splashLogoDesc = "Logo ứng dụng Sạc Xe Điện",

    langSelectBadge = "Chào mừng",
    langSelectTitle = "Chọn ngôn ngữ",
    langSelectSubtitle = "Hãy chọn ngôn ngữ bạn muốn dùng cho hướng dẫn và toàn bộ ứng dụng.",
    langContinueButton = "Tiếp tục",

    navEstimate = "Sạc xe",
    navCatalog = "Chọn xe",
    navTimer = "Đồng hồ",
    navSettings = "Cài đặt",

    tutorialHeaderBadge = "Hướng dẫn sử dụng",
    tutorialSwipeHint = "Lướt sang phải để xem tiếp",
    tutorialNextStep = "Tiếp",
    tutorialDoneButton = "Đã rõ",
    tutorialSteps = listOf(
        TutorialSlideText(
            stepLabel = "Bước 1 / 5",
            title = "Chọn xe & công suất sạc",
            description = "Chọn đúng mẫu xe của bạn và công suất bộ sạc đang dùng. Bạn có thể chuyển đổi qua lại giữa các xe rất dễ dàng."
        ),
        TutorialSlideText(
            stepLabel = "Bước 2 / 5",
            title = "Chọn mức pin muốn sạc",
            description = "Kéo thanh trượt hoặc bấm dấu + / - để chỉnh phần trăm pin hiện tại và mức pin bạn muốn sạc vào."
        ),
        TutorialSlideText(
            stepLabel = "Bước 3 / 5",
            title = "Bắt đầu sạc & đếm ngược",
            description = "Xem ngay thời gian sạc dự kiến và giờ đầy pin rồi bấm Bắt đầu sạc để ứng dụng tự đếm ngược giúp bạn."
        ),
        TutorialSlideText(
            stepLabel = "Bước 4 / 5",
            title = "Chọn nhạc & ghi âm giọng nói",
            description = "Trong phần Cài đặt, bạn có thể chọn nhạc chuông báo đầy pin, bật chỉ rung hoặc tự ghi âm giọng nói của chính bạn."
        ),
        TutorialSlideText(
            stepLabel = "Bước 5 / 5",
            title = "Tùy chỉnh trong Cài đặt",
            description = "Mở Cài đặt bất cứ lúc nào để chuyển giao diện Sáng / Tối, đổi cỡ chữ, chọn kiểu chữ, đổi xe hoặc bấm Đăng xuất."
        )
    ),

    onboardingWelcomeTitle = "Thiết lập xe của bạn",
    onboardingWelcomeSubtitle = "Cá nhân hóa thời gian sạc chính xác theo độ tuổi pin và dòng xe bạn đang đi.",
    onboardingNameLabel = "Tên của bạn",
    onboardingNameHint = "VD: Minh, Lan, Tùng...",
    onboardingDefaultName = "Bạn",
    onboardingScooterLabel = "Xe máy điện bạn đang sử dụng",
    onboardingYearsLabel = "Pin / Ắc quy đã đi được mấy năm?",
    onboardingYearsUsedLabel = "Thời gian đã sử dụng",
    onboardingNewChip = "Mới mua",
    onboardingYearChip = { yr -> "$yr năm" },
    onboardingUsageLabel = "Tần suất di chuyển hằng ngày",
    onboardingHabitLabel = "Thói quen sạc pin",
    onboardingSohTitle = { chem -> "Sức khỏe pin ($chem)" },
    onboardingDegradationNote = { deg, wh -> "Ước tính chai ~$deg% · Dung lượng thực còn $wh Wh" },
    onboardingCyclesNote = { cycles, cal, cyc -> "~$cycles chu kỳ · Lão hóa thời gian: -${String.format(java.util.Locale.US, "%.1f", cal)}% · Chu kỳ sạc: -${String.format(java.util.Locale.US, "%.1f", cyc)}%" },
    onboardingFinishButton = "Hoàn tất & Bắt đầu",
    filterAll = "Tất cả",
    filterEbike = "Xe đạp điện",
    filterStudent16Plus = "Học sinh 16+",

    greetingUser = { name -> "Xin chào, $name!" },
    changeScooterAction = "Đổi xe",
    chargerChip = { w -> "Sạc ${w}W" },
    fastChargerChip = { w -> "Nhanh ${w}W" },
    customChip = "Tùy chỉnh",
    dualBatteryPrompt = "Bạn đang sạc cục pin nào?",
    dualBatterySimultaneousPrefix = "Sạc đồng thời 2 pin · ",
    currentBatteryLabel = "Pin hiện tại",
    targetBatteryLabel = "Dừng sạc ở",
    preset80Recommended = "80% · Bền pin",
    preset90Balanced = "90% · Cân bằng",
    preset100Full = "100% · Đầy pin",
    barCurrentLabel = { pct -> "Hiện có $pct%" },
    barAddingLabel = { pct -> "Nạp +$pct%" },
    barTargetLabel = { pct -> "Đích $pct%" },
    decreaseLabel = { label -> "Giảm $label" },
    increaseLabel = { label -> "Tăng $label" },
    estimateCardTitle = "Thời gian sạc ước tính",
    unplugAtClock = { clock -> "Rút $clock" },
    estimatedCostLine = { cost -> "Ước tính $cost" },
    startChargingTimer = "Bắt đầu sạc & Đếm ngược",
    estimateFormulaSummary = { delta, preCharge, sound ->
        val suffix = if (preCharge) " (gồm kích dòng <20%)" else ""
        "Nạp +$delta%$suffix · Báo bằng $sound"
    },
    detailsTitle = "Chi tiết sạc & Mẹo bền pin",
    detailsSubtitle = { kwh, chem -> "+${String.format(java.util.Locale.US, "%.2f", kwh)} kWh · Công thức tính & Khuyến nghị $chem" },
    collapseDetails = "Thu gọn chi tiết",
    expandDetails = "Mở rộng chi tiết",
    estCostCardTitle = "Tiền điện ước tính",
    estCostUnitLabel = "Đơn giá ~2.500 đ/kWh",
    energyDrawnTitle = "Điện năng tiêu thụ",
    energyDrawnSub = "Gồm hao hụt bộ sạc",
    optimalFormulaLabel = "Công thức vùng tối ưu",
    preChargeBufferLabel = "Đệm kích dòng dưới 20%",
    batteryCalibrationLabel = "Hiệu chỉnh chai pin",
    batteryRemainingLabel = { soh, whStr -> "Còn $soh% ($whStr Wh)" },
    alarmSoundRowLabel = "Âm thanh báo",
    lowSocNoteLeadAcid = "Dưới 20% ắc quy chì có nội trở tăng & dễ sunfat hóa nên dòng nạp chậm hơn ~30%–50%. Từ 20% trở lên tính theo công thức chuẩn.",
    lowSocNoteLithium = "Dưới 20% mạch BMS giảm dòng để kích áp và ổn định nhiệt cell pin (chậm hơn ~1,3–2 lần, nhất là dưới 5%–10%). Từ 20% trở lên giữ nguyên công thức tối ưu.",
    taperNoticeBody = "Công thức tính trực tiếp theo dung lượng nạp và công suất sạc; thực tế một số bộ BMS có thể giảm nhẹ dòng ở giai đoạn cuối để cân bằng cell.",
    tipsCardTitle = { chem -> "Lời khuyên sạc bền $chem" },
    percentDialogRangeError = { min, max -> "Nhập phần trăm từ $min% đến $max%." },
    confirmAction = "Xác nhận",
    cancelAction = "Hủy",
    saveAction = "Lưu cấu hình",
    deleteAction = "Xóa",

    catalogBackDesc = "Quay lại",
    catalogSubtitleCount = { count -> "$count dòng xe & bộ sạc tại Việt Nam" },
    catalogSearchHint = "Tìm hãng, tên xe, 48V/60V, xe đạp điện...",
    catalogClearSearchDesc = "Xóa tìm kiếm",
    catalogEmptyTitle = "Không tìm thấy mẫu xe phù hợp",
    catalogEmptySubtitle = "Thử từ khóa khác hoặc thêm thông số xe tùy chỉnh của bạn.",
    catalogAddCustom = "Thêm xe tùy chỉnh",
    catalogSelectedDesc = "Đang chọn",
    badgeEbike = "Xe đạp điện",
    badgeStudent16Plus = "Học sinh 16+",
    badgeDualBattery = "2 pin",
    fastSuffix = { w -> " (nhanh ${w}W)" },

    customDialogTitle = "Thêm xe hoặc bộ sạc tùy chỉnh",
    customNameLabel = "Tên xe / Ghi chú",
    customNameHint = "VD: Dat Bike Weaver 200",
    customCapacityLabel = "Dung lượng pin (Wh)",
    customChargerLabel = "Công suất bộ sạc (W)",
    customChemistryLabel = "Loại pin / Ắc quy",
    customSaveAction = "Lưu cấu hình",
    customNameError = "Vui lòng nhập tên xe.",
    customCapacityError = "Dung lượng pin hợp lệ từ 200 – 20.000 Wh.",
    customChargerError = "Công suất sạc hợp lệ từ 50 – 5.000 W.",
    chargerDialogTitle = "Điều chỉnh công suất sạc",
    chargerDialogSubtitle = { defW -> "Mặc định của hãng là ${defW}W. Nhập công suất bộ sạc thực tế bạn đang cắm (W):" },
    chargerPowerLabel = "Công suất (W)",
    chargerPowerError = "Nhập công suất từ 50W đến 5.000W.",
    applyAction = "Áp dụng",
    defaultWattsAction = { defW -> "Mặc định (${defW}W)" },

    timerTitle = "Đồng hồ đếm ngược sạc",
    timerStatusCharging = "Đang sạc · Nhắc rút sạc khi xong",
    timerStatusPaused = "Đã tạm dừng đếm ngược",
    timerStatusIdle = "Chưa có phiên sạc nào đang chạy",
    timerIdleHint = "Chọn xe và mức pin ở mục Sạc xe để bắt đầu hẹn giờ rút sạc.",
    timerGoEstimate = "Đi đến Sạc xe",
    timerRemainingLabel = "Thời gian sạc còn lại",
    timerEstUnplugAt = { clock -> "Dự kiến rút sạc lúc $clock" },
    timerPause = "Tạm dừng",
    timerResume = "Tiếp tục",
    timerAdd5m = "+5 phút",
    timerCancel = "Hủy hẹn giờ",
    timerTestRing = "Thử chuông báo",
    timerDemo5s = "Đếm thử 5 giây",
    notifPermMissingTitle = "Chưa bật quyền thông báo",
    notifPermMissingBody = "Bật thông báo để thanh trạng thái hiện nhắc nhở khi sạc xong.",
    enableAction = "Bật",

    alarmOverlayTitle = { pct -> "Đã đạt $pct% pin!" },
    alarmOverlaySubtitle = { name -> "Đã đến thời điểm rút sạc hợp lý cho $name để bảo vệ pin và an toàn điện." },
    alarmSilentBadge = "Chế độ chỉ rung · Đã tắt nhạc chuông",
    alarmStopButton = "Tắt chuông & Rút sạc",
    alarmStopSilentButton = "Tắt rung & Rút sạc",
    notifChannelName = "Báo rút sạc xe điện",
    notifChannelDesc = "Thông báo và chuông báo khi xe máy điện sạc đạt mức pin mong muốn",
    notifOngoingChannelName = "Tiến trình đếm ngược sạc",
    notifOngoingChannelDesc = "Hiển thị thời gian dự kiến rút sạc trên thanh thông báo",
    notifOngoingTitle = { name, start, target -> "Đang sạc $name ($start% → $target%)" },
    notifOngoingText = { clock -> "Dự kiến rút sạc lúc $clock" },
    notifAlarmTitle = { name, target -> "Đã sạc xong $name ($target%)" },
    notifAlarmBody = "Đã đến giờ rút sạc hợp lý. Nhấn để tắt chuông báo.",
    notifAlarmBodySilent = "Đã đến giờ rút sạc hợp lý (Chế độ im lặng · Đang rung).",
    notifActionStop = "Tắt chuông",
    notifActionStopSilent = "Đã hiểu",
    defaultScooterFallback = "Xe máy điện",

    settingsAppearanceSection = "Giao diện hiển thị",
    settingsLanguageSection = "Ngôn ngữ",
    settingsTextFontSection = "Cỡ chữ & Kiểu chữ",
    settingsTextSizeLabel = "Kích cỡ chữ",
    settingsResetSizeAction = "Mặc định (100%)",
    settingsFontChoiceLabel = "Phông chữ",
    settingsTextPreviewSample = "Ví dụ hiển thị chữ trong ứng dụng · 01:45:00",
    settingsVehicleSection = "Xe & Hồ sơ pin",
    settingsNameTitle = "Tên của bạn",
    settingsNameEmptySubtitle = "Chưa đặt tên · Nhấn để nhập",
    settingsScooterTitle = "Xe đang sử dụng",
    settingsBatteryHealthTitle = "Độ chai & Tuổi thọ pin",
    settingsBatteryHealthSubtitle = { yearsStr, soh, wh -> "$yearsStr · Sức khỏe $soh% ($wh Wh)" },
    settingsSoundSection = "Âm thanh & Thông báo",
    settingsSilentTitle = "Tắt nhạc chuông thông báo",
    settingsSilentSubtitle = "Khi sạc xong chỉ hiện thông báo và rung, không phát nhạc chuông",
    settingsRingtoneSection = "Nhạc chuông & Giọng nói báo sạc",
    settingsRingtoneHint = "Chọn nhạc chuông hệ thống hoặc tự ghi âm giọng nói của bạn",
    settingsRingtoneSilentSub = "Đang tắt nhạc chuông · Vẫn có thể chọn sẵn âm báo",
    settingsVoiceRowSub = { sec -> "Giọng nói của bạn ($sec giây) · Tự ghi âm nhắc rút sạc" },
    settingsAccountSection = "Tài khoản & Phiên sử dụng",
    logoutAction = "Đăng xuất",
    logoutSubtitle = "Quay về màn hình chọn ngôn ngữ, hướng dẫn và thiết lập lại",
    logoutDialogTitle = "Đăng xuất hồ sơ?",
    logoutDialogBody = "Ứng dụng sẽ đặt lại tên, hồ sơ pin và dừng đồng hồ hẹn giờ hiện tại (nếu có) để bạn quay về màn hình thiết lập mới.",
    batteryHealthSheetTitle = "Hồ sơ độ chai pin",
    batteryHealthNewChip = "Mới",
    batteryHealthCyclesSummary = { cycles, cal, cyc -> "~$cycles chu kỳ · Thời gian: -${String.format(java.util.Locale.US, "%.1f", cal)}% · Chu kỳ sạc: -${String.format(java.util.Locale.US, "%.1f", cyc)}%" },
    systemRingtonesLabel = "Nhạc chuông hệ thống",
    ringtonePreview = "Nghe thử",
    ringtoneStopPreview = "Dừng",
    voiceAlarmTitle = "Giọng nói của bạn",
    voiceRecordingProgress = { cur, max -> "Đang ghi âm · 00:${String.format(java.util.Locale.US, "%02d", cur)} / 00:${String.format(java.util.Locale.US, "%02d", max)}" },
    voiceRecordingHint = "Nói lời nhắc của bạn (VD: \"Xe đầy pin rồi, rút sạc ngay nhé!\")",
    voiceStopAndSave = "Dừng & Lưu",
    voiceSavedSub = { sec -> "Bản ghi âm $sec giây · Phát lặp lại khi báo sạc" },
    voiceRerecord = "Ghi âm lại",
    voiceRecordCtaTitle = "Tự ghi âm giọng nói báo sạc",
    voiceRecordCtaSub = "Thu âm lời nhắc của chính bạn (tối đa 30 giây) để phát khi xe sạc xong.",
    voiceStartRecording = "Bắt đầu ghi âm giọng nói",
    voiceMicDeniedError = "Bạn cần cấp quyền Micro để ghi âm giọng nói làm chuông báo rút sạc.",
    saveShortAction = "Lưu",
    silentAlertShortLabel = "Chỉ thông báo & rung (Tắt chuông)",
    customScooterSpecPrefix = { wh -> "Tùy chỉnh · ${wh}Wh" },

    tourStepCounter = { cur, total -> "Bước $cur / $total" },
    tourSkip = "Bỏ qua",
    tourBack = "Quay lại",
    tourNext = "Tiếp theo",
    tourFinish = "Bắt đầu dùng app!",
    tourActionDoneBadge = "Đã thao tác xong!",
    tourCatalogPausedHint = "Chọn xong xe để quay lại hướng dẫn",
    settingsReplayTourTitle = "Hướng dẫn từng bước",
    settingsReplayTourSub = "Xem lại chỉ dẫn có giọng hướng dẫn từ Sạc xe đến Cài đặt",
    settingsBgmSection = "Nhạc nền ứng dụng",
    settingsBgmCardTitle = "Nhạc nền",
    settingsBgmOnPrefix = "Đang bật",
    settingsBgmOffSummary = "Đang tắt · Chạm để mở tùy chọn",
    settingsBgmToggleTitle = "Phát nhạc nền",
    settingsBgmToggleSub = "Chạy liên tục nhẹ nhàng khi bạn mở app",
    settingsBgmVolumeLabel = "Âm lượng nhạc nền",
    settingsBgmCustomTitle = "Nhạc của bạn (Video / Âm thanh)",
    settingsBgmCustomUploadCta = "Tải Video hoặc Âm thanh lên",
    settingsBgmCustomEmptySub = "Chọn tệp nhạc (.mp3, .m4a...) hoặc video (.mp4...) từ máy để làm nhạc nền",
    settingsBgmCustomSavedSub = { durationStr -> "Tệp của bạn · $durationStr · Phát lặp liên tục" },
    settingsBgmCustomImporting = "Đang tách & tải âm thanh từ tệp...",
    settingsBgmCustomChangeAction = "Đổi tệp",
    tourVoiceToggleDesc = "Đang bật giọng hướng dẫn",
    tourVoiceMutedDesc = "Đã tắt giọng hướng dẫn",
    tourIntroBadge = "Mở đầu",
    tourIntroTitle = "Chào mừng đến với Sạc Xe Điện!",
    tourIntroDesc = "Ngay sau đây mình sẽ hướng dẫn nhanh từng thao tác chính trên ứng dụng để bạn sử dụng dễ dàng nhé.",
    tourIntroStartButton = "Bắt đầu hướng dẫn",
    tourOutroBadge = "Kết thúc",
    tourOutroTitle = "Hướng dẫn hoàn tất!",
    tourOutroDesc = "Chúc bạn sử dụng ứng dụng thật hiệu quả và bảo vệ pin xe luôn bền bỉ!",
    gameTourSteps = listOf(
        GameTourStepText(
            badge = "Sạc xe",
            title = "Mục Sạc xe",
            description = "Trung tâm chọn xe, công suất sạc và tính giờ rút pin. Chạm tab Sạc xe hoặc Tiếp theo.",
            actionHint = "Chạm tab Sạc xe"
        ),
        GameTourStepText(
            badge = "Xe & Sạc",
            title = "Chọn xe & Công suất sạc",
            description = "Bấm Đổi xe hoặc chọn nhanh mức công suất đúng với bộ sạc bạn đang dùng.",
            actionHint = "Có thể chạm trực tiếp"
        ),
        GameTourStepText(
            badge = "Mức pin",
            title = "Chỉnh mức pin muốn sạc",
            description = "Kéo thanh trượt hoặc bấm 80% · Bền pin để đặt mức pin sạc mong muốn.",
            actionHint = "Thử kéo hoặc bấm 80%"
        ),
        GameTourStepText(
            badge = "Hẹn giờ",
            title = "Lướt xuống để bấm đồng hồ sạc",
            description = "Xem giờ đầy pin dự kiến rồi bấm \"Bắt đầu sạc & Đếm ngược\".",
            actionHint = "Bấm Bắt đầu sạc hoặc Tiếp theo"
        ),
        GameTourStepText(
            badge = "Đồng hồ",
            title = "Chuyển qua mục Đồng hồ",
            description = "Chạm tab Đồng hồ đang sáng để xem đếm ngược và báo rút sạc.",
            actionHint = "Chạm tab Đồng hồ"
        ),
        GameTourStepText(
            badge = "Đồng hồ",
            title = "Chức năng của Đồng hồ",
            description = "Xem % pin chạy trực tiếp, Tạm dừng, +5 phút, Hủy hẹn giờ, Đếm thử 5 giây và Thử chuông.",
            actionHint = "Thử bấm hoặc nhấn Tiếp theo"
        ),
        GameTourStepText(
            badge = "Cài đặt",
            title = "Chuyển qua mục Cài đặt",
            description = "Chạm tab Cài đặt đang sáng để tùy chỉnh giao diện, nhạc nền và âm báo.",
            actionHint = "Chạm tab Cài đặt"
        ),
        GameTourStepText(
            badge = "Giao diện",
            title = "Giao diện Sáng / Tối",
            description = "Chuyển nhanh chế độ Sáng, Tối hoặc Theo hệ thống.",
            actionHint = "Thử chạm đổi màu ngay"
        ),
        GameTourStepText(
            badge = "Chữ viết",
            title = "Chỉnh cỡ chữ & Phông chữ",
            description = "Mở thẻ này để kéo cỡ chữ (85% – 130%) và chọn phông chữ dễ đọc.",
            actionHint = "Chạm thẻ để mở rộng"
        ),
        GameTourStepText(
            badge = "Hồ sơ xe",
            title = "Đổi tên, Đổi xe & Độ chai pin",
            description = "Đổi tên, đổi xe hoặc chỉnh tuổi pin để app tính thời gian sạc chính xác.",
            actionHint = "Chạm từng dòng để chỉnh"
        ),
        GameTourStepText(
            badge = "Nhạc nền",
            title = "Thẻ Nhạc nền ứng dụng",
            description = "Bấm vào thẻ Nhạc nền để mở rộng, bật nhạc Trap 142 BPM hoặc tự tải tệp âm thanh, video yêu thích.",
            actionHint = "Chạm thẻ để mở rộng"
        ),
        GameTourStepText(
            badge = "Âm báo",
            title = "Tắt chuông, Nhạc & Ghi âm",
            description = "Tắt nhạc chuông để chỉ rung, chọn nhạc báo hoặc tự ghi âm giọng nói của bạn.",
            actionHint = "Chạm để thử âm thanh"
        ),
        GameTourStepText(
            badge = "Hoàn tất",
            title = "Đăng xuất tài khoản",
            description = "Bấm tại đây khi muốn đặt lại hồ sơ và thiết lập mới từ đầu.",
            actionHint = "Đã xong hướng dẫn!"
        )
    )
)

private val EnglishStrings = AppStrings(
    language = AppLanguage.EN,
    appName = "EV Charge Timer",
    splashTagline = "Smart EV charging estimator & alarm",
    splashLogoDesc = "EV Charge Timer app logo",

    langSelectBadge = "Welcome",
    langSelectTitle = "Choose your language",
    langSelectSubtitle = "Select your preferred language for the user guide and the entire app.",
    langContinueButton = "Continue",

    navEstimate = "Charge",
    navCatalog = "Scooters",
    navTimer = "Timer",
    navSettings = "Settings",

    tutorialHeaderBadge = "Quick Guide",
    tutorialSwipeHint = "Swipe left to continue",
    tutorialNextStep = "Next",
    tutorialDoneButton = "Got it",
    tutorialSteps = listOf(
        TutorialSlideText(
            stepLabel = "Step 1 / 5",
            title = "Pick your EV & charger power",
            description = "Choose your electric scooter model and charger wattage. You can switch between vehicles anytime."
        ),
        TutorialSlideText(
            stepLabel = "Step 2 / 5",
            title = "Set battery levels",
            description = "Drag the sliders or tap + / - to set your current battery percentage and target charge level."
        ),
        TutorialSlideText(
            stepLabel = "Step 3 / 5",
            title = "Start charging countdown",
            description = "Check your estimated charging time and unplug clock, then tap Start Charging to run the timer."
        ),
        TutorialSlideText(
            stepLabel = "Step 4 / 5",
            title = "Choose ringtones & voice alerts",
            description = "In Settings, pick an alarm ringtone, switch to vibrate-only mode, or record your own voice reminder."
        ),
        TutorialSlideText(
            stepLabel = "Step 5 / 5",
            title = "Customize in Settings",
            description = "Open Settings anytime to toggle Light / Dark mode, adjust text size & font, switch EVs, or log out."
        )
    ),

    onboardingWelcomeTitle = "Set up your EV",
    onboardingWelcomeSubtitle = "Personalize charging estimates based on your electric scooter and battery age.",
    onboardingNameLabel = "Your name",
    onboardingNameHint = "e.g. Alex, Minh, Sam...",
    onboardingDefaultName = "Friend",
    onboardingScooterLabel = "Which EV are you riding?",
    onboardingYearsLabel = "How old is your battery?",
    onboardingYearsUsedLabel = "Time in use",
    onboardingNewChip = "Brand new",
    onboardingYearChip = { yr -> if (yr == 1) "1 yr" else "$yr yrs" },
    onboardingUsageLabel = "Daily riding frequency",
    onboardingHabitLabel = "Charging habit",
    onboardingSohTitle = { chem -> "Battery health ($chem)" },
    onboardingDegradationNote = { deg, wh -> "Est. wear ~$deg% · Usable capacity: $wh Wh" },
    onboardingCyclesNote = { cycles, cal, cyc -> "~$cycles cycles · Calendar aging: -${String.format(java.util.Locale.US, "%.1f", cal)}% · Cycle fade: -${String.format(java.util.Locale.US, "%.1f", cyc)}%" },
    onboardingFinishButton = "Finish & Start",
    filterAll = "All",
    filterEbike = "E-Bike",
    filterStudent16Plus = "Students 16+",

    greetingUser = { name -> "Hello, $name!" },
    changeScooterAction = "Switch EV",
    chargerChip = { w -> "${w}W" },
    fastChargerChip = { w -> "Fast ${w}W" },
    customChip = "Custom",
    dualBatteryPrompt = "Which battery pack are you charging?",
    dualBatterySimultaneousPrefix = "Dual-pack simultaneous · ",
    currentBatteryLabel = "Current battery",
    targetBatteryLabel = "Stop charging at",
    preset80Recommended = "80% · Longevity",
    preset90Balanced = "90% · Balanced",
    preset100Full = "100% · Full",
    barCurrentLabel = { pct -> "Current $pct%" },
    barAddingLabel = { pct -> "Adding +$pct%" },
    barTargetLabel = { pct -> "Target $pct%" },
    decreaseLabel = { label -> "Decrease $label" },
    increaseLabel = { label -> "Increase $label" },
    estimateCardTitle = "Estimated charging time",
    unplugAtClock = { clock -> "Unplug $clock" },
    estimatedCostLine = { cost -> "Est. $cost" },
    startChargingTimer = "Start Charging & Timer",
    estimateFormulaSummary = { delta, preCharge, sound ->
        val suffix = if (preCharge) " (incl. <20% slow phase)" else ""
        "Charge +$delta%$suffix · Alert: $sound"
    },
    detailsTitle = "Charging Details & Battery Tips",
    detailsSubtitle = { kwh, chem -> "+${String.format(java.util.Locale.US, "%.2f", kwh)} kWh · Calculation & $chem tips" },
    collapseDetails = "Collapse details",
    expandDetails = "Expand details",
    estCostCardTitle = "Estimated power cost",
    estCostUnitLabel = "Rate ~2,500 VND/kWh",
    energyDrawnTitle = "Energy drawn",
    energyDrawnSub = "Includes charger loss",
    optimalFormulaLabel = "Base formula",
    preChargeBufferLabel = "Low-battery buffer (<20%)",
    batteryCalibrationLabel = "Battery wear adjustment",
    batteryRemainingLabel = { soh, whStr -> "$soh% health ($whStr Wh)" },
    alarmSoundRowLabel = "Alert sound",
    lowSocNoteLeadAcid = "Below 20%, lead-acid batteries have higher internal resistance and charge ~30%–50% slower. Above 20% uses standard rate.",
    lowSocNoteLithium = "Below 20%, the BMS gently reduces current to stabilize cell temperature (~1.3–2x slower, especially under 10%). Above 20% uses full rate.",
    taperNoticeBody = "Time is calculated from added Wh and charger wattage; some BMS units slightly taper current near 100% to balance cells.",
    tipsCardTitle = { chem -> "Tips for $chem care" },
    percentDialogRangeError = { min, max -> "Enter a percentage from $min% to $max%." },
    confirmAction = "Confirm",
    cancelAction = "Cancel",
    saveAction = "Save",
    deleteAction = "Delete",

    catalogBackDesc = "Back",
    catalogSubtitleCount = { count -> "$count EV models & chargers" },
    catalogSearchHint = "Search brand, model, 48V/60V, e-bike...",
    catalogClearSearchDesc = "Clear search",
    catalogEmptyTitle = "No matching EV found",
    catalogEmptySubtitle = "Try a different keyword or add your own custom EV specs.",
    catalogAddCustom = "Add custom EV",
    catalogSelectedDesc = "Selected",
    badgeEbike = "E-Bike",
    badgeStudent16Plus = "Students 16+",
    badgeDualBattery = "Dual pack",
    fastSuffix = { w -> " (fast ${w}W)" },

    customDialogTitle = "Add custom EV or charger",
    customNameLabel = "EV name / Note",
    customNameHint = "e.g. Dat Bike Weaver 200",
    customCapacityLabel = "Battery (Wh)",
    customChargerLabel = "Charger (W)",
    customChemistryLabel = "Battery chemistry",
    customSaveAction = "Save profile",
    customNameError = "Please enter a vehicle name.",
    customCapacityError = "Battery capacity must be between 200 and 20,000 Wh.",
    customChargerError = "Charger wattage must be between 50 and 5,000 W.",
    chargerDialogTitle = "Set charger power",
    chargerDialogSubtitle = { defW -> "Factory default is ${defW}W. Enter the wattage of the charger you're using (W):" },
    chargerPowerLabel = "Power (W)",
    chargerPowerError = "Enter wattage between 50W and 5,000W.",
    applyAction = "Apply",
    defaultWattsAction = { defW -> "Default (${defW}W)" },

    timerTitle = "Charging Countdown",
    timerStatusCharging = "Charging · Will alert when done",
    timerStatusPaused = "Countdown paused",
    timerStatusIdle = "No active charging timer",
    timerIdleHint = "Pick your EV and target battery percentage in the Charge tab to start.",
    timerGoEstimate = "Go to Charge",
    timerRemainingLabel = "Time remaining",
    timerEstUnplugAt = { clock -> "Estimated unplug at $clock" },
    timerPause = "Pause",
    timerResume = "Resume",
    timerAdd5m = "+5 min",
    timerCancel = "Cancel timer",
    timerTestRing = "Test alarm",
    timerDemo5s = "5s Demo timer",
    notifPermMissingTitle = "Notifications disabled",
    notifPermMissingBody = "Enable notifications so you receive unplug alerts when charging completes.",
    enableAction = "Enable",

    alarmOverlayTitle = { pct -> "Reached $pct% battery!" },
    alarmOverlaySubtitle = { name -> "Time to unplug $name to protect battery life and stay safe." },
    alarmSilentBadge = "Vibrate only · Sound muted",
    alarmStopButton = "Stop Alarm & Unplug",
    alarmStopSilentButton = "Stop Vibration & Unplug",
    notifChannelName = "EV Charging Alarm",
    notifChannelDesc = "Alarms and alerts when your electric scooter reaches target battery level",
    notifOngoingChannelName = "Charging Countdown Progress",
    notifOngoingChannelDesc = "Shows estimated unplug time in the status bar",
    notifOngoingTitle = { name, start, target -> "Charging $name ($start% → $target%)" },
    notifOngoingText = { clock -> "Estimated unplug at $clock" },
    notifAlarmTitle = { name, target -> "$name charged to $target%" },
    notifAlarmBody = "Time to unplug your charger. Tap to stop alarm.",
    notifAlarmBodySilent = "Time to unplug your charger (Silent mode · Vibrating).",
    notifActionStop = "Stop alarm",
    notifActionStopSilent = "Got it",
    defaultScooterFallback = "Electric Scooter",

    settingsAppearanceSection = "Appearance",
    settingsLanguageSection = "Language",
    settingsTextFontSection = "Text Size & Font",
    settingsTextSizeLabel = "Text size",
    settingsResetSizeAction = "Reset (100%)",
    settingsFontChoiceLabel = "Font style",
    settingsTextPreviewSample = "Sample preview text in app · 01:45:00",
    settingsVehicleSection = "EV & Battery Profile",
    settingsNameTitle = "Your name",
    settingsNameEmptySubtitle = "Not set · Tap to enter",
    settingsScooterTitle = "Current EV",
    settingsBatteryHealthTitle = "Battery wear & health",
    settingsBatteryHealthSubtitle = { yearsStr, soh, wh -> "$yearsStr · $soh% health ($wh Wh)" },
    settingsSoundSection = "Sound & Alerts",
    settingsSilentTitle = "Mute alarm ringtone",
    settingsSilentSubtitle = "Show notification and vibrate only without sound when charging completes",
    settingsRingtoneSection = "Ringtone & Voice Reminder",
    settingsRingtoneHint = "Pick a built-in ringtone or record your own voice alert",
    settingsRingtoneSilentSub = "Muted · Selected sound stays saved",
    settingsVoiceRowSub = { sec -> "Your voice (${sec}s) · Custom recorded alert" },
    settingsAccountSection = "Account & Session",
    logoutAction = "Log out",
    logoutSubtitle = "Return to language selection, quick guide, and EV setup",
    logoutDialogTitle = "Log out profile?",
    logoutDialogBody = "This resets your name, battery profile, and stops any active timer so you can start fresh.",
    batteryHealthSheetTitle = "Battery wear profile",
    batteryHealthNewChip = "New",
    batteryHealthCyclesSummary = { cycles, cal, cyc -> "~$cycles cycles · Calendar: -${String.format(java.util.Locale.US, "%.1f", cal)}% · Cycles: -${String.format(java.util.Locale.US, "%.1f", cyc)}%" },
    systemRingtonesLabel = "Built-in ringtones",
    ringtonePreview = "Preview",
    ringtoneStopPreview = "Stop",
    voiceAlarmTitle = "Your voice",
    voiceRecordingProgress = { cur, max -> "Recording · 00:${String.format(java.util.Locale.US, "%02d", cur)} / 00:${String.format(java.util.Locale.US, "%02d", max)}" },
    voiceRecordingHint = "Speak your reminder (e.g. \"Battery is full, time to unplug!\")",
    voiceStopAndSave = "Stop & Save",
    voiceSavedSub = { sec -> "${sec}s recording · Loops when alarm triggers" },
    voiceRerecord = "Re-record",
    voiceRecordCtaTitle = "Record custom voice alert",
    voiceRecordCtaSub = "Record your own reminder (up to 30s) to play when charging finishes.",
    voiceStartRecording = "Start voice recording",
    voiceMicDeniedError = "Microphone permission is required to record a custom voice reminder.",
    saveShortAction = "Save",
    silentAlertShortLabel = "Notification & vibrate only (Muted)",
    customScooterSpecPrefix = { wh -> "Custom · ${wh}Wh" },

    tourStepCounter = { cur, total -> "Step $cur / $total" },
    tourSkip = "Skip",
    tourBack = "Back",
    tourNext = "Next",
    tourFinish = "Start using app!",
    tourActionDoneBadge = "Action completed!",
    tourCatalogPausedHint = "Pick an EV to resume the guide",
    settingsReplayTourTitle = "Step-by-Step Interactive Guide",
    settingsReplayTourSub = "Replay the voice-guided walkthrough across all tabs",
    settingsBgmSection = "Background Music",
    settingsBgmCardTitle = "Background Music",
    settingsBgmOnPrefix = "On",
    settingsBgmOffSummary = "Off · Tap to expand",
    settingsBgmToggleTitle = "Play Background Music",
    settingsBgmToggleSub = "Continuous music while using the app",
    settingsBgmVolumeLabel = "Music volume",
    settingsBgmCustomTitle = "Your Music (Video / Audio)",
    settingsBgmCustomUploadCta = "Upload Video or Audio File",
    settingsBgmCustomEmptySub = "Pick any audio (.mp3, .m4a...) or video (.mp4...) file from your device",
    settingsBgmCustomSavedSub = { durationStr -> "Your file · $durationStr · Loops continuously" },
    settingsBgmCustomImporting = "Extracting & loading audio...",
    settingsBgmCustomChangeAction = "Change file",
    tourVoiceToggleDesc = "Voice guide enabled",
    tourVoiceMutedDesc = "Voice guide muted",
    tourIntroBadge = "Intro",
    tourIntroTitle = "Welcome to EV Charge Timer!",
    tourIntroDesc = "Here is a quick walkthrough of the main controls so you can manage charging with ease.",
    tourIntroStartButton = "Start Guide",
    tourOutroBadge = "Completed",
    tourOutroTitle = "You're All Set!",
    tourOutroDesc = "Wishing you smooth rides and long-lasting EV battery health!",
    gameTourSteps = listOf(
        GameTourStepText(
            badge = "Charge",
            title = "Charge Hub",
            description = "Pick your EV, charger power, and estimate charging time. Tap Charge or Next.",
            actionHint = "Tap Charge tab"
        ),
        GameTourStepText(
            badge = "EV & Power",
            title = "Select EV & Charger",
            description = "Tap Switch EV or pick the charger wattage matching your adapter.",
            actionHint = "Tap directly inside"
        ),
        GameTourStepText(
            badge = "Battery %",
            title = "Set Target Battery %",
            description = "Slide or tap 80% · Longevity to choose your target charge.",
            actionHint = "Try moving the slider"
        ),
        GameTourStepText(
            badge = "Start Timer",
            title = "Scroll Down to Start Timer",
            description = "Check the unplug clock, then tap \"Start Charging & Timer\".",
            actionHint = "Tap Start or Next"
        ),
        GameTourStepText(
            badge = "Timer",
            title = "Open the Timer Tab",
            description = "Tap the glowing Timer icon to view countdown and alarm controls.",
            actionHint = "Tap Timer tab"
        ),
        GameTourStepText(
            badge = "Timer",
            title = "Timer Controls",
            description = "Track live %, Pause, +5 min, Cancel, or test sound with 5s Demo & Test alarm.",
            actionHint = "Try a button or tap Next"
        ),
        GameTourStepText(
            badge = "Settings",
            title = "Open Settings",
            description = "Tap Settings to customize theme, background music, and alerts.",
            actionHint = "Tap Settings tab"
        ),
        GameTourStepText(
            badge = "Theme",
            title = "Light / Dark Mode",
            description = "Switch between Light, Dark, or System appearance anytime.",
            actionHint = "Tap to preview theme"
        ),
        GameTourStepText(
            badge = "Text Size",
            title = "Text Size & Font",
            description = "Expand to scale text (85% – 130%) and switch font families.",
            actionHint = "Tap card to expand"
        ),
        GameTourStepText(
            badge = "Profile",
            title = "Name, EV & Battery Age",
            description = "Update your name, swap EVs, or adjust battery age for accurate estimates.",
            actionHint = "Tap any row to edit"
        ),
        GameTourStepText(
            badge = "Music",
            title = "Background Music",
            description = "Tap Background Music to expand, toggle the 142 BPM Trap beat, or upload your own audio or video file.",
            actionHint = "Tap card to expand"
        ),
        GameTourStepText(
            badge = "Alerts",
            title = "Mute, Ringtone & Voice",
            description = "Mute ringtone for vibrate-only, pick an alarm, or record your own voice alert.",
            actionHint = "Tap inside to customize"
        ),
        GameTourStepText(
            badge = "Done",
            title = "Log Out & Reset",
            description = "Tap here anytime to reset your profile and start fresh.",
            actionHint = "Guide complete!"
        )
    )
)

fun stringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.VI -> VietnameseStrings
    AppLanguage.EN -> EnglishStrings
}

val LocalAppStrings = staticCompositionLocalOf { VietnameseStrings }

val appStrings: AppStrings
    @Composable
    @ReadOnlyComposable
    get() = LocalAppStrings.current
