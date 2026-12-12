package com.example.data

object VietnamScooterCatalog {

    val defaultScooter: ElectricScooter
        get() = builtInScooters.first()

    val builtInScooters: List<ElectricScooter> = listOf(
        // ==================== VINFAST ====================
        ElectricScooter(
            id = "vf_evo200",
            brand = EvBrand.VINFAST,
            name = "VinFast Evo200",
            batteryCapacityWh = 3500,
            voltageSpec = "Pin LFP 3.5 kWh",
            chemistry = BatteryChemistry.LFP,
            defaultChargerWatts = 400,
            optionalFastChargerWatts = 1000
        ),
        ElectricScooter(
            id = "vf_evo200_lite",
            brand = EvBrand.VINFAST,
            name = "VinFast Evo200 Lite (Không cần bằng)",
            nameEn = "VinFast Evo200 Lite (No License)",
            batteryCapacityWh = 3500,
            voltageSpec = "Pin LFP 3.5 kWh",
            chemistry = BatteryChemistry.LFP,
            defaultChargerWatts = 400,
            optionalFastChargerWatts = 1000,
            isStudent16Plus = true
        ),
        ElectricScooter(
            id = "vf_evo_grand",
            brand = EvBrand.VINFAST,
            name = "VinFast Evo / Evo Grand (2.4 kWh)",
            batteryCapacityWh = 2400,
            voltageSpec = "Pin LFP 2.4 kWh",
            chemistry = BatteryChemistry.LFP,
            defaultChargerWatts = 400,
            optionalFastChargerWatts = 1000
        ),
        ElectricScooter(
            id = "vf_evo_grand_2pin",
            brand = EvBrand.VINFAST,
            name = "VinFast Evo Grand (2 Pin LFP 4.8 kWh)",
            nameEn = "VinFast Evo Grand (2 LFP Packs 4.8 kWh)",
            batteryCapacityWh = 4800,
            voltageSpec = "2 Pin LFP 2.4 + 2.4 kWh",
            chemistry = BatteryChemistry.LFP,
            defaultChargerWatts = 400,
            optionalFastChargerWatts = 1000,
            dualBatteryConfig = DualBatteryConfig(
                packs = listOf(
                    BatteryPackOption("main", "Pin chính (dưới sàn)", 2400, "2.4 kWh", labelEn = "Main battery (floor)"),
                    BatteryPackOption("aux", "Pin phụ (trong cốp)", 2400, "2.4 kWh", labelEn = "Aux battery (trunk)")
                ),
                chargesSimultaneously = false,
                noteVi = "Dùng 1 bộ sạc chuẩn sạc từng cục một.",
                noteEn = "Uses 1 standard charger; charge each battery pack one at a time."
            )
        ),
        ElectricScooter(
            id = "vf_evo_grand_lite",
            brand = EvBrand.VINFAST,
            name = "VinFast Evo Grand Lite (1 Pin 1.2 kWh)",
            nameEn = "VinFast Evo Grand Lite (1 Pack 1.2 kWh)",
            batteryCapacityWh = 1200,
            voltageSpec = "Pin LFP 1.2 kWh (64V · 20Ah)",
            chemistry = BatteryChemistry.LFP,
            defaultChargerWatts = 210,
            optionalFastChargerWatts = 400,
            isStudent16Plus = true
        ),
        ElectricScooter(
            id = "vf_evo_grand_lite_2pin",
            brand = EvBrand.VINFAST,
            name = "VinFast Evo Grand Lite (2 Pin 3.6 kWh)",
            nameEn = "VinFast Evo Grand Lite (2 Packs 3.6 kWh)",
            batteryCapacityWh = 3600,
            voltageSpec = "2 Pin LFP 1.2 + 2.4 kWh",
            chemistry = BatteryChemistry.LFP,
            defaultChargerWatts = 210,
            optionalFastChargerWatts = 400,
            isStudent16Plus = true,
            dualBatteryConfig = DualBatteryConfig(
                packs = listOf(
                    BatteryPackOption("main", "Pin chính (dưới sàn)", 1200, "1.2 kWh", labelEn = "Main battery (floor)"),
                    BatteryPackOption("aux", "Pin phụ (trong cốp)", 2400, "2.4 kWh", labelEn = "Aux battery (trunk)")
                ),
                chargesSimultaneously = false,
                noteVi = "Dùng 1 bộ sạc, cần chọn đúng pin chính 1.2 kWh hoặc pin phụ 2.4 kWh.",
                noteEn = "Uses 1 charger; choose either the 1.2 kWh floor pack or 2.4 kWh trunk pack."
            )
        ),
        ElectricScooter(
            id = "vf_evo_neo",
            brand = EvBrand.VINFAST,
            name = "VinFast Evo Neo",
            batteryCapacityWh = 2000,
            voltageSpec = "Pin LFP 2.0 kWh",
            chemistry = BatteryChemistry.LFP,
            defaultChargerWatts = 400
        ),
        ElectricScooter(
            id = "vf_evo_lite_neo",
            brand = EvBrand.VINFAST,
            name = "VinFast Evo Lite Neo",
            batteryCapacityWh = 1260,
            voltageSpec = "Ắc quy 60V · 21Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 180,
            isStudent16Plus = true
        ),
        ElectricScooter(
            id = "vf_flazz",
            brand = EvBrand.VINFAST,
            name = "VinFast Flazz (1 Pin LFP 1.2 kWh)",
            nameEn = "VinFast Flazz (1 LFP Pack 1.2 kWh)",
            batteryCapacityWh = 1200,
            voltageSpec = "Pin LFP 1.2 kWh",
            chemistry = BatteryChemistry.LFP,
            defaultChargerWatts = 250,
            optionalFastChargerWatts = 400,
            isStudent16Plus = true,
            isEbike = true
        ),
        ElectricScooter(
            id = "vf_flazz_2pin",
            brand = EvBrand.VINFAST,
            name = "VinFast Flazz (2 Pin LFP 2.4 kWh)",
            nameEn = "VinFast Flazz (2 LFP Packs 2.4 kWh)",
            batteryCapacityWh = 2400,
            voltageSpec = "2 Pin LFP 2.4 kWh",
            chemistry = BatteryChemistry.LFP,
            defaultChargerWatts = 250,
            optionalFastChargerWatts = 400,
            isStudent16Plus = true,
            isEbike = true,
            dualBatteryConfig = DualBatteryConfig(
                packs = listOf(
                    BatteryPackOption("main", "Pin chính (dưới sàn)", 1200, "1.2 kWh", labelEn = "Main battery (floor)"),
                    BatteryPackOption("aux", "Pin phụ (trong cốp)", 1200, "1.2 kWh", labelEn = "Aux battery (trunk)")
                ),
                chargesSimultaneously = false,
                noteVi = "Dùng 1 bộ sạc chuẩn sạc lần lượt từng cục pin 1.2 kWh.",
                noteEn = "Uses 1 standard charger; charge each 1.2 kWh pack sequentially."
            )
        ),
        ElectricScooter(
            id = "vf_zgoo",
            brand = EvBrand.VINFAST,
            name = "VinFast ZGoo",
            batteryCapacityWh = 1200,
            voltageSpec = "Pin LFP 1.2 kWh",
            chemistry = BatteryChemistry.LFP,
            defaultChargerWatts = 250,
            isStudent16Plus = true,
            isEbike = true
        ),
        ElectricScooter(
            id = "vf_tempest",
            brand = EvBrand.VINFAST,
            name = "VinFast Tempest",
            batteryCapacityWh = 1260,
            voltageSpec = "Ắc quy 60V · 21Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 180,
            isStudent16Plus = true
        ),
        ElectricScooter(
            id = "vf_motio",
            brand = EvBrand.VINFAST,
            name = "VinFast Motio",
            batteryCapacityWh = 1260,
            voltageSpec = "Ắc quy 60V · 21Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 180,
            isStudent16Plus = true
        ),
        ElectricScooter(
            id = "vf_ludo_impes",
            brand = EvBrand.VINFAST,
            name = "VinFast Ludo / Impes",
            batteryCapacityWh = 1100,
            voltageSpec = "Lithium 50.4V · 22Ah",
            chemistry = BatteryChemistry.LITHIUM_ION,
            defaultChargerWatts = 250,
            isStudent16Plus = true,
            isEbike = true
        ),
        ElectricScooter(
            id = "vf_feliz_s",
            brand = EvBrand.VINFAST,
            name = "VinFast Feliz S",
            batteryCapacityWh = 3500,
            voltageSpec = "Pin LFP 3.5 kWh",
            chemistry = BatteryChemistry.LFP,
            defaultChargerWatts = 400,
            optionalFastChargerWatts = 1000
        ),
        ElectricScooter(
            id = "vf_feliz_neo",
            brand = EvBrand.VINFAST,
            name = "VinFast Feliz Neo",
            batteryCapacityWh = 2000,
            voltageSpec = "Pin LFP 2.0 kWh",
            chemistry = BatteryChemistry.LFP,
            defaultChargerWatts = 400
        ),
        ElectricScooter(
            id = "vf_feliz_acquy",
            brand = EvBrand.VINFAST,
            name = "VinFast Feliz (Bản Ắc quy)",
            nameEn = "VinFast Feliz (Lead-Acid Edition)",
            batteryCapacityWh = 1320,
            voltageSpec = "Ắc quy 60V · 22Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 180
        ),
        ElectricScooter(
            id = "vf_klara_s_lfp",
            brand = EvBrand.VINFAST,
            name = "VinFast Klara S (Pin LFP 3.5 kWh)",
            nameEn = "VinFast Klara S (LFP Battery 3.5 kWh)",
            batteryCapacityWh = 3500,
            voltageSpec = "Pin LFP 3.5 kWh",
            chemistry = BatteryChemistry.LFP,
            defaultChargerWatts = 400,
            optionalFastChargerWatts = 1000
        ),
        ElectricScooter(
            id = "vf_klara_s_li",
            brand = EvBrand.VINFAST,
            name = "VinFast Klara S (2 Pin Lithium 2019–2021)",
            nameEn = "VinFast Klara S (2 Lithium Packs 2019–2021)",
            batteryCapacityWh = 2400,
            voltageSpec = "2 Pin Lithium 2.4 kWh",
            chemistry = BatteryChemistry.LITHIUM_ION,
            defaultChargerWatts = 400,
            dualBatteryConfig = DualBatteryConfig(
                packs = listOf(
                    BatteryPackOption("main", "Pin 1 (1.2 kWh)", 1200, "1.2 kWh", labelEn = "Pack 1 (1.2 kWh)"),
                    BatteryPackOption("aux", "Pin 2 (1.2 kWh)", 1200, "1.2 kWh", labelEn = "Pack 2 (1.2 kWh)")
                ),
                chargesSimultaneously = false,
                noteVi = "Dùng 1 bộ sạc cho từng viên pin 1.2 kWh.",
                noteEn = "Uses 1 charger; charge each 1.2 kWh battery pack separately."
            )
        ),
        ElectricScooter(
            id = "vf_klara_a1",
            brand = EvBrand.VINFAST,
            name = "VinFast Klara A1 (Lithium 2018)",
            batteryCapacityWh = 1140,
            voltageSpec = "Lithium 50.4V · 22.6Ah",
            chemistry = BatteryChemistry.LITHIUM_ION,
            defaultChargerWatts = 250,
            optionalFastChargerWatts = 400
        ),
        ElectricScooter(
            id = "vf_klara_neo",
            brand = EvBrand.VINFAST,
            name = "VinFast Klara Neo",
            batteryCapacityWh = 2000,
            voltageSpec = "Pin LFP 2.0 kWh",
            chemistry = BatteryChemistry.LFP,
            defaultChargerWatts = 400
        ),
        ElectricScooter(
            id = "vf_klara_a2",
            brand = EvBrand.VINFAST,
            name = "VinFast Klara A2 (Ắc quy)",
            nameEn = "VinFast Klara A2 (Lead-Acid)",
            batteryCapacityWh = 1320,
            voltageSpec = "Ắc quy 60V · 22Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 180
        ),
        ElectricScooter(
            id = "vf_vento_s",
            brand = EvBrand.VINFAST,
            name = "VinFast Vento S",
            batteryCapacityWh = 3500,
            voltageSpec = "Pin LFP 3.5 kWh",
            chemistry = BatteryChemistry.LFP,
            defaultChargerWatts = 400,
            optionalFastChargerWatts = 1000
        ),
        ElectricScooter(
            id = "vf_vento_neo",
            brand = EvBrand.VINFAST,
            name = "VinFast Vento Neo",
            batteryCapacityWh = 3500,
            voltageSpec = "Pin LFP 3.5 kWh",
            chemistry = BatteryChemistry.LFP,
            defaultChargerWatts = 400,
            optionalFastChargerWatts = 1000
        ),
        ElectricScooter(
            id = "vf_vento_2pin",
            brand = EvBrand.VINFAST,
            name = "VinFast Vento / Theon (2 Pin Lithium 2021)",
            nameEn = "VinFast Vento / Theon (2 Lithium Packs 2021)",
            batteryCapacityWh = 2480,
            voltageSpec = "2 Pin Lithium 2.48 kWh",
            chemistry = BatteryChemistry.LITHIUM_ION,
            defaultChargerWatts = 400,
            optionalFastChargerWatts = 1000,
            dualBatteryConfig = DualBatteryConfig(
                packs = listOf(
                    BatteryPackOption("main", "Pin 1 (1.24 kWh)", 1240, "1.24 kWh", labelEn = "Pack 1 (1.24 kWh)"),
                    BatteryPackOption("aux", "Pin 2 (1.24 kWh)", 1240, "1.24 kWh", labelEn = "Pack 2 (1.24 kWh)")
                ),
                chargesSimultaneously = true,
                noteVi = "Sạc đồng thời 2 viên pin Lithium qua cổng sạc trên xe.",
                noteEn = "Charges both Lithium packs simultaneously through the vehicle port."
            )
        ),
        ElectricScooter(
            id = "vf_theon_s",
            brand = EvBrand.VINFAST,
            name = "VinFast Theon S",
            batteryCapacityWh = 3500,
            voltageSpec = "Pin LFP 3.5 kWh",
            chemistry = BatteryChemistry.LFP,
            defaultChargerWatts = 400,
            optionalFastChargerWatts = 1000
        ),

        // ==================== DAT BIKE ====================
        ElectricScooter(
            id = "db_quantum_s1",
            brand = EvBrand.DAT_BIKE,
            name = "Dat Bike Quantum S1",
            batteryCapacityWh = 6400,
            voltageSpec = "Pin LFP 6.4 kWh",
            chemistry = BatteryChemistry.LFP,
            defaultChargerWatts = 900,
            optionalFastChargerWatts = 1800
        ),
        ElectricScooter(
            id = "db_quantum_s2",
            brand = EvBrand.DAT_BIKE,
            name = "Dat Bike Quantum S2",
            batteryCapacityWh = 6400,
            voltageSpec = "Pin LFP 6.4 kWh",
            chemistry = BatteryChemistry.LFP,
            defaultChargerWatts = 900,
            optionalFastChargerWatts = 1800
        ),
        ElectricScooter(
            id = "db_quantum_s3",
            brand = EvBrand.DAT_BIKE,
            name = "Dat Bike Quantum S3",
            batteryCapacityWh = 4300,
            voltageSpec = "Pin LFP 4.3 kWh",
            chemistry = BatteryChemistry.LFP,
            defaultChargerWatts = 900,
            optionalFastChargerWatts = 1800
        ),
        ElectricScooter(
            id = "db_quantum_2023",
            brand = EvBrand.DAT_BIKE,
            name = "Dat Bike Quantum (Đời 2023)",
            nameEn = "Dat Bike Quantum (2023 Edition)",
            batteryCapacityWh = 7000,
            voltageSpec = "Lithium 7.0 kWh",
            chemistry = BatteryChemistry.LITHIUM_ION,
            defaultChargerWatts = 900,
            optionalFastChargerWatts = 1800
        ),
        ElectricScooter(
            id = "db_weaver_pp",
            brand = EvBrand.DAT_BIKE,
            name = "Dat Bike Weaver++",
            batteryCapacityWh = 4900,
            voltageSpec = "Lithium 72V · 68Ah",
            chemistry = BatteryChemistry.LITHIUM_ION,
            defaultChargerWatts = 900,
            optionalFastChargerWatts = 1800
        ),
        ElectricScooter(
            id = "db_weaver_200",
            brand = EvBrand.DAT_BIKE,
            name = "Dat Bike Weaver 200",
            batteryCapacityWh = 4900,
            voltageSpec = "Lithium 72V · 68Ah",
            chemistry = BatteryChemistry.LITHIUM_ION,
            defaultChargerWatts = 1200,
            optionalFastChargerWatts = 1800
        ),

        // ==================== YADEA ====================
        ElectricScooter(
            id = "yd_xmen_neo",
            brand = EvBrand.YADEA,
            name = "Yadea Xmen Neo",
            batteryCapacityWh = 1320,
            voltageSpec = "Graphene 60V · 22Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 200,
            isStudent16Plus = true
        ),
        ElectricScooter(
            id = "yd_m6i",
            brand = EvBrand.YADEA,
            name = "Yadea M6i",
            batteryCapacityWh = 1320,
            voltageSpec = "Graphene 60V · 22Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 200,
            isStudent16Plus = true
        ),
        ElectricScooter(
            id = "yd_xbull",
            brand = EvBrand.YADEA,
            name = "Yadea X-Bull / X-Zone",
            batteryCapacityWh = 1056,
            voltageSpec = "Graphene 48V · 22Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 160,
            isStudent16Plus = true,
            isEbike = true
        ),
        ElectricScooter(
            id = "yd_i8_vekoo",
            brand = EvBrand.YADEA,
            name = "Yadea i8 / i6 / Vekoo",
            batteryCapacityWh = 1056,
            voltageSpec = "Graphene 48V · 22Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 160,
            isStudent16Plus = true,
            isEbike = true
        ),
        ElectricScooter(
            id = "yd_ifun_igo",
            brand = EvBrand.YADEA,
            name = "Yadea iFun / iGo / i5S (Xe đạp điện Lithium)",
            nameEn = "Yadea iFun / iGo / i5S (Lithium E-Bike)",
            batteryCapacityWh = 576,
            voltageSpec = "Lithium 48V · 12Ah",
            chemistry = BatteryChemistry.LITHIUM_ION,
            defaultChargerWatts = 110,
            optionalFastChargerWatts = 150,
            isStudent16Plus = true,
            isEbike = true
        ),
        ElectricScooter(
            id = "yd_odora_s",
            brand = EvBrand.YADEA,
            name = "Yadea Odora S / S2 / Ocean",
            batteryCapacityWh = 1320,
            voltageSpec = "Graphene 60V · 22Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 200,
            isStudent16Plus = true
        ),
        ElectricScooter(
            id = "yd_orla",
            brand = EvBrand.YADEA,
            name = "Yadea Orla P",
            batteryCapacityWh = 1320,
            voltageSpec = "Graphene 60V · 22Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 200,
            isStudent16Plus = true
        ),
        ElectricScooter(
            id = "yd_buye_ulike",
            brand = EvBrand.YADEA,
            name = "Yadea BuyE / Ulike / E3",
            batteryCapacityWh = 1440,
            voltageSpec = "Ắc quy 72V · 20Ah / 60V · 24Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 220
        ),
        ElectricScooter(
            id = "yd_g5_s3pro",
            brand = EvBrand.YADEA,
            name = "Yadea G5 / S3 Pro (Lithium 60V-32Ah)",
            batteryCapacityWh = 1920,
            voltageSpec = "Lithium 60V · 32Ah",
            chemistry = BatteryChemistry.LITHIUM_ION,
            defaultChargerWatts = 350,
            optionalFastChargerWatts = 500
        ),
        ElectricScooter(
            id = "yd_oris_ossy",
            brand = EvBrand.YADEA,
            name = "Yadea Oris / Ossy",
            batteryCapacityWh = 1584,
            voltageSpec = "Graphene 72V · 22Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 240
        ),
        ElectricScooter(
            id = "yd_oris_h",
            brand = EvBrand.YADEA,
            name = "Yadea Oris H (Pin LFP)",
            nameEn = "Yadea Oris H (LFP Battery)",
            batteryCapacityWh = 2160,
            voltageSpec = "Pin LFP 72V · 30Ah",
            chemistry = BatteryChemistry.LFP,
            defaultChargerWatts = 450
        ),
        ElectricScooter(
            id = "yd_voltguard_p",
            brand = EvBrand.YADEA,
            name = "Yadea Voltguard P (72V-38Ah)",
            batteryCapacityWh = 2736,
            voltageSpec = "Graphene 72V · 38Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 450
        ),
        ElectricScooter(
            id = "yd_voltguard_u50",
            brand = EvBrand.YADEA,
            name = "Yadea Voltguard U50 (Pin LFP)",
            nameEn = "Yadea Voltguard U50 (LFP Battery)",
            batteryCapacityWh = 3600,
            voltageSpec = "Pin LFP 72V · 50Ah",
            chemistry = BatteryChemistry.LFP,
            defaultChargerWatts = 750
        ),
        ElectricScooter(
            id = "yd_velax_p",
            brand = EvBrand.YADEA,
            name = "Yadea Velax P",
            batteryCapacityWh = 2160,
            voltageSpec = "Pin LFP 72V · 30Ah",
            chemistry = BatteryChemistry.LFP,
            defaultChargerWatts = 500
        ),
        ElectricScooter(
            id = "yd_velax_u",
            brand = EvBrand.YADEA,
            name = "Yadea Velax U (2 Pin Lithium)",
            nameEn = "Yadea Velax U (2 Lithium Packs)",
            batteryCapacityWh = 3996,
            voltageSpec = "2 Pin 74V · 54Ah",
            chemistry = BatteryChemistry.LITHIUM_ION,
            defaultChargerWatts = 750,
            dualBatteryConfig = DualBatteryConfig(
                packs = listOf(
                    BatteryPackOption("main", "Pin 1 (2.0 kWh)", 1998, "2.0 kWh", labelEn = "Pack 1 (2.0 kWh)"),
                    BatteryPackOption("aux", "Pin 2 (2.0 kWh)", 1998, "2.0 kWh", labelEn = "Pack 2 (2.0 kWh)")
                ),
                chargesSimultaneously = true,
                noteVi = "Cổng sạc trên xe hỗ trợ nạp đồng thời cả 2 pin cùng lúc.",
                noteEn = "Vehicle charging port charges both battery packs simultaneously."
            )
        ),

        // ==================== HONDA & YAMAHA ====================
        ElectricScooter(
            id = "hd_icon_e",
            brand = EvBrand.HONDA,
            name = "Honda ICON e:",
            batteryCapacityWh = 1469,
            voltageSpec = "Lithium 48V · 30.6Ah",
            chemistry = BatteryChemistry.LITHIUM_ION,
            defaultChargerWatts = 230,
            isStudent16Plus = true
        ),
        ElectricScooter(
            id = "hd_cuv_e",
            brand = EvBrand.HONDA,
            name = "Honda CUV e: (2 Pin MPP)",
            nameEn = "Honda CUV e: (2 MPP Packs)",
            batteryCapacityWh = 2623,
            voltageSpec = "2 Pin 50.26V · 52.2Ah",
            chemistry = BatteryChemistry.LITHIUM_ION,
            defaultChargerWatts = 480,
            dualBatteryConfig = DualBatteryConfig(
                packs = listOf(
                    BatteryPackOption("main", "Pin 1 (1.31 kWh)", 1312, "1.31 kWh", labelEn = "Pack 1 (1.31 kWh)"),
                    BatteryPackOption("aux", "Pin 2 (1.31 kWh)", 1311, "1.31 kWh", labelEn = "Pack 2 (1.31 kWh)")
                ),
                chargesSimultaneously = true,
                noteVi = "Dùng bộ đôi 2 dock sạc riêng, sạc đồng thời cả 2 pin cùng lúc.",
                noteEn = "Uses dual charging docks to charge both battery packs simultaneously."
            )
        ),
        ElectricScooter(
            id = "hd_m6_m8_ebike",
            brand = EvBrand.HONDA,
            name = "Honda M6 / M7 / M8 / H12 (Xe đạp điện)",
            nameEn = "Honda M6 / M7 / M8 / H12 (E-Bike)",
            batteryCapacityWh = 576,
            voltageSpec = "Ắc quy / Pin 48V · 12Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 100,
            optionalFastChargerWatts = 150,
            isStudent16Plus = true,
            isEbike = true
        ),
        ElectricScooter(
            id = "hd_mono_jokey",
            brand = EvBrand.HONDA,
            name = "Honda Mono / Jokey / V-Sun",
            batteryCapacityWh = 1200,
            voltageSpec = "Ắc quy 60V · 20Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 180,
            isStudent16Plus = true
        ),
        ElectricScooter(
            id = "ym_neos_1",
            brand = EvBrand.YAMAHA,
            name = "Yamaha NEO's (1 Pin)",
            nameEn = "Yamaha NEO's (1 Battery)",
            batteryCapacityWh = 1185,
            voltageSpec = "Lithium 51.1V · 23.2Ah",
            chemistry = BatteryChemistry.LITHIUM_ION,
            defaultChargerWatts = 175,
            isStudent16Plus = true
        ),
        ElectricScooter(
            id = "ym_neos_2",
            brand = EvBrand.YAMAHA,
            name = "Yamaha NEO's (2 Pin)",
            nameEn = "Yamaha NEO's (2 Batteries)",
            batteryCapacityWh = 2370,
            voltageSpec = "2 Pin 51.1V · 46.4Ah",
            chemistry = BatteryChemistry.LITHIUM_ION,
            defaultChargerWatts = 175,
            isStudent16Plus = true,
            dualBatteryConfig = DualBatteryConfig(
                packs = listOf(
                    BatteryPackOption("main", "Pin 1 (1.18 kWh)", 1185, "1.18 kWh", labelEn = "Pack 1 (1.18 kWh)"),
                    BatteryPackOption("aux", "Pin 2 (1.18 kWh)", 1185, "1.18 kWh", labelEn = "Pack 2 (1.18 kWh)")
                ),
                chargesSimultaneously = false,
                noteVi = "Xe đi kèm 1 bộ sạc chuẩn, sạc lần lượt từng cục pin.",
                noteEn = "Includes 1 standard charger; charge each battery pack one at a time."
            )
        ),
        ElectricScooter(
            id = "ym_icats_h4_n2",
            brand = EvBrand.YAMAHA,
            name = "Yamaha Icats H4 / N2 / Metis (Xe đạp điện)",
            nameEn = "Yamaha Icats H4 / N2 / Metis (E-Bike)",
            batteryCapacityWh = 576,
            voltageSpec = "Ắc quy 48V · 12Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 100,
            isStudent16Plus = true,
            isEbike = true
        ),

        // ==================== PEGA (HKBIKE) ====================
        ElectricScooter(
            id = "pg_newtech",
            brand = EvBrand.PEGA,
            name = "Pega NewTech / Pega-S",
            batteryCapacityWh = 2304,
            voltageSpec = "Ắc quy 72V · 32Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 350
        ),
        ElectricScooter(
            id = "pg_esh",
            brand = EvBrand.PEGA,
            name = "Pega eSH",
            batteryCapacityWh = 2304,
            voltageSpec = "Ắc quy 72V · 32Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 350
        ),
        ElectricScooter(
            id = "pg_auras",
            brand = EvBrand.PEGA,
            name = "Pega AuraS+ / Xmen+",
            batteryCapacityWh = 1200,
            voltageSpec = "Ắc quy 60V · 20Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 180,
            isStudent16Plus = true
        ),
        ElectricScooter(
            id = "pg_cap_as",
            brand = EvBrand.PEGA,
            name = "Pega Cap-AS / Zinger+ (48V-20Ah)",
            batteryCapacityWh = 960,
            voltageSpec = "Ắc quy 48V · 20Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 150,
            isStudent16Plus = true,
            isEbike = true
        ),
        ElectricScooter(
            id = "pg_cap_a_12ah",
            brand = EvBrand.PEGA,
            name = "Pega Cap A / A2 / A3 / Zinger Color (48V-12Ah)",
            batteryCapacityWh = 576,
            voltageSpec = "Ắc quy 48V · 12Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 100,
            isStudent16Plus = true,
            isEbike = true
        ),

        // ==================== DIBAO / OSAKAR / DK BIKE ====================
        ElectricScooter(
            id = "db_pansy_s3",
            brand = EvBrand.DIBAO_OSAKAR,
            name = "Dibao Pansy S3 / S4 / XS / Tesla Chic",
            batteryCapacityWh = 1260,
            voltageSpec = "Ắc quy 60V · 21Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 180,
            isStudent16Plus = true
        ),
        ElectricScooter(
            id = "db_gogo_cross",
            brand = EvBrand.DIBAO_OSAKAR,
            name = "Dibao Gogo Cross / Creer E",
            batteryCapacityWh = 1200,
            voltageSpec = "Ắc quy 60V · 20Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 180,
            isStudent16Plus = true
        ),
        ElectricScooter(
            id = "db_jeek_one",
            brand = EvBrand.DIBAO_OSAKAR,
            name = "Dibao Jeek One / Jeek Man / Xmen Leo",
            batteryCapacityWh = 1260,
            voltageSpec = "Ắc quy 60V · 21Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 180,
            isStudent16Plus = true
        ),
        ElectricScooter(
            id = "db_ninja_nami",
            brand = EvBrand.DIBAO_OSAKAR,
            name = "Dibao Ninja / Nami / M133 (Xe đạp điện)",
            nameEn = "Dibao Ninja / Nami / M133 (E-Bike)",
            batteryCapacityWh = 576,
            voltageSpec = "Ắc quy 48V · 12Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 100,
            optionalFastChargerWatts = 150,
            isStudent16Plus = true,
            isEbike = true
        ),
        ElectricScooter(
            id = "os_nispa_vera",
            brand = EvBrand.DIBAO_OSAKAR,
            name = "Osakar Nispa Vera / Lumia / Classy / Xmen Pro",
            batteryCapacityWh = 1200,
            voltageSpec = "Ắc quy 60V · 20Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 180,
            isStudent16Plus = true
        ),
        ElectricScooter(
            id = "os_rova_heidi",
            brand = EvBrand.DIBAO_OSAKAR,
            name = "Osakar Rova / Heidi / Gogo / Sunoo",
            batteryCapacityWh = 1200,
            voltageSpec = "Ắc quy 60V · 20Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 180,
            isStudent16Plus = true
        ),
        ElectricScooter(
            id = "os_star_alpha",
            brand = EvBrand.DIBAO_OSAKAR,
            name = "Osakar Star / Alpha / A8 / Win (Xe đạp điện)",
            nameEn = "Osakar Star / Alpha / A8 / Win (E-Bike)",
            batteryCapacityWh = 576,
            voltageSpec = "Ắc quy 48V · 12Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 100,
            optionalFastChargerWatts = 150,
            isStudent16Plus = true,
            isEbike = true
        ),
        ElectricScooter(
            id = "dk_roma_sx",
            brand = EvBrand.DIBAO_OSAKAR,
            name = "DK Bike Roma SX / Gogo S / Xman One",
            batteryCapacityWh = 1200,
            voltageSpec = "Ắc quy 60V · 20Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 180,
            isStudent16Plus = true
        ),
        ElectricScooter(
            id = "dk_miku_max",
            brand = EvBrand.DIBAO_OSAKAR,
            name = "DK Bike Miku Max / 133M (48V-20Ah)",
            batteryCapacityWh = 960,
            voltageSpec = "Ắc quy 48V · 20Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 150,
            isStudent16Plus = true,
            isEbike = true
        ),
        ElectricScooter(
            id = "dk_sparta_tron",
            brand = EvBrand.DIBAO_OSAKAR,
            name = "DK Bike Sparta / Tron / Samurai / S1 (Xe đạp điện)",
            nameEn = "DK Bike Sparta / Tron / Samurai / S1 (E-Bike)",
            batteryCapacityWh = 576,
            voltageSpec = "Ắc quy 48V · 12Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 100,
            optionalFastChargerWatts = 150,
            isStudent16Plus = true,
            isEbike = true
        ),

        // ==================== ESPERO / TAILG / JVC ====================
        ElectricScooter(
            id = "es_xmen_cpi",
            brand = EvBrand.ESPERO_TAILG_JVC,
            name = "Espero Xmen CPI / Classic SE / Diamond / Velia",
            batteryCapacityWh = 1200,
            voltageSpec = "Ắc quy 60V · 20Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 180,
            isStudent16Plus = true
        ),
        ElectricScooter(
            id = "es_enigma",
            brand = EvBrand.ESPERO_TAILG_JVC,
            name = "Espero Enigma / Weezee / Gogo F1 (48V-20Ah)",
            batteryCapacityWh = 960,
            voltageSpec = "Ắc quy 48V · 20Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 150,
            isStudent16Plus = true
        ),
        ElectricScooter(
            id = "es_trex_133h",
            brand = EvBrand.ESPERO_TAILG_JVC,
            name = "Espero T-Rex / 133H / Bejoy (Xe đạp điện 48V-12Ah)",
            nameEn = "Espero T-Rex / 133H / Bejoy (E-Bike 48V-12Ah)",
            batteryCapacityWh = 576,
            voltageSpec = "Ắc quy 48V · 12Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 100,
            isStudent16Plus = true,
            isEbike = true
        ),
        ElectricScooter(
            id = "tg_t71_doris",
            brand = EvBrand.ESPERO_TAILG_JVC,
            name = "Tailg T71 / X51 / Doris / GR55",
            batteryCapacityWh = 1200,
            voltageSpec = "Ắc quy 60V · 20Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 180,
            isStudent16Plus = true
        ),
        ElectricScooter(
            id = "tg_princess",
            brand = EvBrand.ESPERO_TAILG_JVC,
            name = "Tailg Princess / R51 / Nolan (48V-20Ah)",
            batteryCapacityWh = 960,
            voltageSpec = "Ắc quy 48V · 20Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 150,
            isStudent16Plus = true,
            isEbike = true
        ),
        ElectricScooter(
            id = "tg_jy31_f52",
            brand = EvBrand.ESPERO_TAILG_JVC,
            name = "Tailg JY31 / JY32 / GX30 / F52 (Xe đạp điện)",
            nameEn = "Tailg JY31 / JY32 / GX30 / F52 (E-Bike)",
            batteryCapacityWh = 576,
            voltageSpec = "Ắc quy 48V · 12Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 100,
            optionalFastChargerWatts = 150,
            isStudent16Plus = true,
            isEbike = true
        ),
        ElectricScooter(
            id = "jvc_vespa_xmen",
            brand = EvBrand.ESPERO_TAILG_JVC,
            name = "JVC Vespa / Xmen F1 / Jeek F1",
            batteryCapacityWh = 1200,
            voltageSpec = "Ắc quy 60V · 20Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 180,
            isStudent16Plus = true
        ),
        ElectricScooter(
            id = "jvc_g9_133s",
            brand = EvBrand.ESPERO_TAILG_JVC,
            name = "JVC G9 / Eco S6 / 133S (4 Bình lớn 48V-20Ah)",
            nameEn = "JVC G9 / Eco S6 / 133S (4 Large Batteries 48V-20Ah)",
            batteryCapacityWh = 960,
            voltageSpec = "Ắc quy 48V · 20Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 150,
            isStudent16Plus = true,
            isEbike = true
        ),
        ElectricScooter(
            id = "jvc_q7_12ah",
            brand = EvBrand.ESPERO_TAILG_JVC,
            name = "JVC Q7 / Winter / S500i (Xe đạp điện 48V-12Ah)",
            nameEn = "JVC Q7 / Winter / S500i (E-Bike 48V-12Ah)",
            batteryCapacityWh = 576,
            voltageSpec = "Ắc quy 48V · 12Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 100,
            isStudent16Plus = true,
            isEbike = true
        ),

        // ==================== ANBICO / BEFORE ALL / KAZUKI / HÃNG NỘI ĐỊA VN ====================
        ElectricScooter(
            id = "ab_valerio_ls",
            brand = EvBrand.ANBICO_BEFORE_ALL,
            name = "Anbico Valerio LS / GS / Gogo Cross",
            batteryCapacityWh = 1200,
            voltageSpec = "Ắc quy 60V · 20Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 180,
            isStudent16Plus = true
        ),
        ElectricScooter(
            id = "ab_xmen_boss",
            brand = EvBrand.ANBICO_BEFORE_ALL,
            name = "Anbico Xmen Boss / Bat X / Dina",
            batteryCapacityWh = 1200,
            voltageSpec = "Ắc quy 60V · 20Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 180,
            isStudent16Plus = true
        ),
        ElectricScooter(
            id = "ba_latina_bf",
            brand = EvBrand.ANBICO_BEFORE_ALL,
            name = "Before All Latina S / BF / Faro / Live",
            batteryCapacityWh = 1200,
            voltageSpec = "Ắc quy 60V · 20Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 180,
            isStudent16Plus = true
        ),
        ElectricScooter(
            id = "ba_133f_capa",
            brand = EvBrand.ANBICO_BEFORE_ALL,
            name = "Before All 133F / S3 / CapA (Xe đạp điện)",
            nameEn = "Before All 133F / S3 / CapA (E-Bike)",
            batteryCapacityWh = 576,
            voltageSpec = "Ắc quy 48V · 12Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 100,
            optionalFastChargerWatts = 150,
            isStudent16Plus = true,
            isEbike = true
        ),
        ElectricScooter(
            id = "kz_canely_xmen",
            brand = EvBrand.ANBICO_BEFORE_ALL,
            name = "Kazuki Canely / Xmen Z3 / Jeek / Gogo",
            batteryCapacityWh = 1200,
            voltageSpec = "Ắc quy 60V · 20Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 180,
            isStudent16Plus = true
        ),
        ElectricScooter(
            id = "al_vegas_a5",
            brand = EvBrand.ANBICO_BEFORE_ALL,
            name = "Ally Vegas / Autosun / A5 / Ely",
            batteryCapacityWh = 1200,
            voltageSpec = "Ắc quy 60V · 20Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 180,
            isStudent16Plus = true
        ),
        ElectricScooter(
            id = "ns_nioshima_f1",
            brand = EvBrand.ANBICO_BEFORE_ALL,
            name = "Nioshima F1 / Plus / S / Xmen",
            batteryCapacityWh = 1200,
            voltageSpec = "Ắc quy 60V · 20Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 180,
            isStudent16Plus = true
        ),
        ElectricScooter(
            id = "vc_victoria_at88",
            brand = EvBrand.ANBICO_BEFORE_ALL,
            name = "Victoria AT88 / V38 / Vespa",
            batteryCapacityWh = 1200,
            voltageSpec = "Ắc quy 60V · 20Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 180,
            isStudent16Plus = true
        ),
        ElectricScooter(
            id = "hl_halim_takuda",
            brand = EvBrand.ANBICO_BEFORE_ALL,
            name = "Halim / Takuda / Suzika / Fuji (Xe đạp điện)",
            nameEn = "Halim / Takuda / Suzika / Fuji (E-Bike)",
            batteryCapacityWh = 576,
            voltageSpec = "Ắc quy 48V · 12Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 100,
            optionalFastChargerWatts = 150,
            isStudent16Plus = true,
            isEbike = true
        ),

        // ==================== XE ĐẠP ĐIỆN TRUYỀN THỐNG: ASAMA / MARTIN / HITASA / NIJIA / M133 ====================
        ElectricScooter(
            id = "as_ebk_002",
            brand = EvBrand.EBIKE_CLASSIC,
            name = "Asama EBK 002 / ASG / ASF / A48",
            batteryCapacityWh = 576,
            voltageSpec = "Ắc quy 48V · 12Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 100,
            isStudent16Plus = true,
            isEbike = true
        ),
        ElectricScooter(
            id = "mt_martin_107",
            brand = EvBrand.EBIKE_CLASSIC,
            name = "Martin 107 EBM A1 / MT107 / S1",
            batteryCapacityWh = 576,
            voltageSpec = "Ắc quy 48V · 12Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 100,
            isStudent16Plus = true,
            isEbike = true
        ),
        ElectricScooter(
            id = "ht_hitasa_n18",
            brand = EvBrand.EBIKE_CLASSIC,
            name = "Hitasa IM / N18 / Bomeli / 18S",
            batteryCapacityWh = 576,
            voltageSpec = "Ắc quy 48V · 12Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 100,
            isStudent16Plus = true,
            isEbike = true
        ),
        ElectricScooter(
            id = "ss_sonsu_bike",
            brand = EvBrand.EBIKE_CLASSIC,
            name = "Sonsu Bike / Ruby / Super 18 inch",
            batteryCapacityWh = 576,
            voltageSpec = "Ắc quy 48V · 12Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 100,
            isStudent16Plus = true,
            isEbike = true
        ),
        ElectricScooter(
            id = "nj_nijia_12ah",
            brand = EvBrand.EBIKE_CLASSIC,
            name = "Nijia Phanh Đĩa / Maxbike (48V-12Ah)",
            nameEn = "Nijia Disc Brake / Maxbike (48V-12Ah)",
            batteryCapacityWh = 576,
            voltageSpec = "Ắc quy 48V · 12Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 100,
            isStudent16Plus = true,
            isEbike = true
        ),
        ElectricScooter(
            id = "nj_nijia_20ah",
            brand = EvBrand.EBIKE_CLASSIC,
            name = "Nijia Plus / Nijia S (4 Bình lớn 48V-20Ah)",
            nameEn = "Nijia Plus / Nijia S (4 Large Batteries 48V-20Ah)",
            batteryCapacityWh = 960,
            voltageSpec = "Ắc quy 48V · 20Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 150,
            isStudent16Plus = true,
            isEbike = true
        ),
        ElectricScooter(
            id = "gn_m133_12ah",
            brand = EvBrand.EBIKE_CLASSIC,
            name = "Xe bò điên M133 / Momentum (4 Bình nhỏ 48V-12Ah)",
            nameEn = "M133 / Momentum Classic E-Bike (4 Small Batteries 48V-12Ah)",
            batteryCapacityWh = 576,
            voltageSpec = "Ắc quy 48V · 12Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 100,
            isStudent16Plus = true,
            isEbike = true
        ),
        ElectricScooter(
            id = "gn_m133s_20ah",
            brand = EvBrand.EBIKE_CLASSIC,
            name = "Giant M133S / M133DS / M133P+ (48V-20Ah)",
            batteryCapacityWh = 960,
            voltageSpec = "Ắc quy 48V · 20Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 150,
            isStudent16Plus = true,
            isEbike = true
        ),
        ElectricScooter(
            id = "am_aima_133",
            brand = EvBrand.EBIKE_CLASSIC,
            name = "Aima Jeek / Proud / Mine / Mocha / 133AM",
            batteryCapacityWh = 960,
            voltageSpec = "Ắc quy 48V · 20Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 150,
            optionalFastChargerWatts = 180,
            isStudent16Plus = true,
            isEbike = true
        ),

        // ==================== XE ĐẠP ĐIỆN MINI / THỜI TRANG / TRỢ LỰC ĐIỆN ====================
        ElectricScooter(
            id = "mn_lihaze_12ah",
            brand = EvBrand.MINI_ASSIST_EBIKE,
            name = "Lihaze / VC / Q8 / K1 (Bản Ắc quy 48V-12Ah)",
            nameEn = "Lihaze / VC / Q8 / K1 (Lead-Acid 48V-12Ah)",
            batteryCapacityWh = 576,
            voltageSpec = "Ắc quy 48V · 12Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 100,
            isStudent16Plus = true,
            isEbike = true
        ),
        ElectricScooter(
            id = "mn_lihaze_15ah_li",
            brand = EvBrand.MINI_ASSIST_EBIKE,
            name = "Lihaze / VC / Hotgirl (Pin Lithium 48V-15Ah)",
            nameEn = "Lihaze / VC / Hotgirl (Lithium 48V-15Ah)",
            batteryCapacityWh = 720,
            voltageSpec = "Lithium 48V · 15Ah",
            chemistry = BatteryChemistry.LITHIUM_ION,
            defaultChargerWatts = 110,
            optionalFastChargerWatts = 160,
            isStudent16Plus = true,
            isEbike = true
        ),
        ElectricScooter(
            id = "mn_lihaze_20ah_li",
            brand = EvBrand.MINI_ASSIST_EBIKE,
            name = "Lihaze / VC Type 2–3 (Pin Lithium 48V-20Ah)",
            nameEn = "Lihaze / VC Type 2–3 (Lithium 48V-20Ah)",
            batteryCapacityWh = 960,
            voltageSpec = "Lithium 48V · 20Ah",
            chemistry = BatteryChemistry.LITHIUM_ION,
            defaultChargerWatts = 160,
            optionalFastChargerWatts = 250,
            isStudent16Plus = true,
            isEbike = true
        ),
        ElectricScooter(
            id = "mn_lihaze_30ah_li",
            brand = EvBrand.MINI_ASSIST_EBIKE,
            name = "Lihaze / Type 3 Pin lớn (Lithium 48V-30Ah)",
            nameEn = "Lihaze / Type 3 High-Capacity (Lithium 48V-30Ah)",
            batteryCapacityWh = 1440,
            voltageSpec = "Lithium 48V · 30Ah",
            chemistry = BatteryChemistry.LITHIUM_ION,
            defaultChargerWatts = 180,
            optionalFastChargerWatts = 300,
            isStudent16Plus = true,
            isEbike = true
        ),
        ElectricScooter(
            id = "mn_gforce_c14",
            brand = EvBrand.MINI_ASSIST_EBIKE,
            name = "G-Force C14 / G14 / Dylexe K1 (Gấp gọn)",
            nameEn = "G-Force C14 / G14 / Dylexe K1 (Folding)",
            batteryCapacityWh = 480,
            voltageSpec = "Lithium 48V · 10Ah",
            chemistry = BatteryChemistry.LITHIUM_ION,
            defaultChargerWatts = 110,
            optionalFastChargerWatts = 150,
            isStudent16Plus = true,
            isEbike = true
        ),
        ElectricScooter(
            id = "eb_himo_z20",
            brand = EvBrand.MINI_ASSIST_EBIKE,
            name = "Xiaomi Himo Z20 / C20 / Z16 (Trợ lực)",
            nameEn = "Xiaomi Himo Z20 / C20 / Z16 (Pedal-Assist)",
            batteryCapacityWh = 360,
            voltageSpec = "Lithium 36V · 10Ah",
            chemistry = BatteryChemistry.LITHIUM_ION,
            defaultChargerWatts = 75,
            isStudent16Plus = true,
            isEbike = true
        ),
        ElectricScooter(
            id = "eb_ado_fiido",
            brand = EvBrand.MINI_ASSIST_EBIKE,
            name = "Ado A20 / D30C / Fiido D11 / Phoenix",
            batteryCapacityWh = 374,
            voltageSpec = "Lithium 36V · 10.4Ah",
            chemistry = BatteryChemistry.LITHIUM_ION,
            defaultChargerWatts = 75,
            optionalFastChargerWatts = 110,
            isStudent16Plus = true,
            isEbike = true
        ),
        ElectricScooter(
            id = "eb_engwe_ep2",
            brand = EvBrand.MINI_ASSIST_EBIKE,
            name = "Engwe EP-2 Pro / L20 / C20 Pro (Trợ lực)",
            nameEn = "Engwe EP-2 Pro / L20 / C20 Pro (Pedal-Assist)",
            batteryCapacityWh = 624,
            voltageSpec = "Lithium 48V · 13Ah",
            chemistry = BatteryChemistry.LITHIUM_ION,
            defaultChargerWatts = 110,
            optionalFastChargerWatts = 160,
            isStudent16Plus = true,
            isEbike = true
        ),
        ElectricScooter(
            id = "eb_engwe_pro",
            brand = EvBrand.MINI_ASSIST_EBIKE,
            name = "Engwe Engine Pro / L20 2.0 (Pin 48V-16Ah)",
            nameEn = "Engwe Engine Pro / L20 2.0 (48V-16Ah Pack)",
            batteryCapacityWh = 768,
            voltageSpec = "Lithium 48V · 16Ah",
            chemistry = BatteryChemistry.LITHIUM_ION,
            defaultChargerWatts = 160,
            optionalFastChargerWatts = 220,
            isStudent16Plus = true,
            isEbike = true
        ),

        // ==================== SELEX / NUEN / HÃNG MỚI ====================
        ElectricScooter(
            id = "sx_camel_1pin",
            brand = EvBrand.SELEX_NUEN,
            name = "Selex Camel / Camel 2 (Sạc rời 1 Pin)",
            nameEn = "Selex Camel / Camel 2 (1 Removable Pack)",
            batteryCapacityWh = 1500,
            voltageSpec = "Lithium 1.5 kWh / pack",
            chemistry = BatteryChemistry.LITHIUM_ION,
            defaultChargerWatts = 350,
            optionalFastChargerWatts = 600
        ),
        ElectricScooter(
            id = "sx_camel_3pin",
            brand = EvBrand.SELEX_NUEN,
            name = "Selex Camel / Camel 2 (Bộ 3 Pin 4.5 kWh)",
            nameEn = "Selex Camel / Camel 2 (3-Pack 4.5 kWh)",
            batteryCapacityWh = 4500,
            voltageSpec = "3 Pin Lithium 4.5 kWh",
            chemistry = BatteryChemistry.LITHIUM_ION,
            defaultChargerWatts = 600,
            optionalFastChargerWatts = 1200,
            dualBatteryConfig = DualBatteryConfig(
                packs = listOf(
                    BatteryPackOption("pack1", "1 Viên pin (1.5 kWh)", 1500, "1.5 kWh", labelEn = "1 Battery Pack (1.5 kWh)"),
                    BatteryPackOption("pack3", "Cả bộ 3 Pin (4.5 kWh)", 4500, "4.5 kWh", labelEn = "Full 3-Pack (4.5 kWh)")
                ),
                chargesSimultaneously = false,
                noteVi = "Chọn sạc lẻ 1 viên tại nhà hoặc sạc đủ bộ 3 viên qua bộ sạc công suất cao.",
                noteEn = "Charge 1 pack separately at home or all 3 packs via high-power charger."
            )
        ),
        ElectricScooter(
            id = "nu_n1s",
            brand = EvBrand.SELEX_NUEN,
            name = "NUEN N1-S (Mô tô điện Việt)",
            nameEn = "NUEN N1-S (Electric Motorcycle)",
            batteryCapacityWh = 8000,
            voltageSpec = "Lithium 8.0 kWh",
            chemistry = BatteryChemistry.LITHIUM_ION,
            defaultChargerWatts = 1800,
            optionalFastChargerWatts = 3300
        ),

        // ==================== CHUẨN ẮC QUY / PIN PHỔ THÔNG (MỌI HÃNG XE ĐIỆN) ====================
        ElectricScooter(
            id = "std_36v_10ah_ebike",
            brand = EvBrand.UNIVERSAL_STANDARD,
            name = "Xe đạp trợ lực chuẩn 36V · 10Ah (Sạc 36V-2A)",
            nameEn = "Standard Pedal-Assist E-Bike 36V · 10Ah (36V-2A Charger)",
            batteryCapacityWh = 360,
            voltageSpec = "Lithium 36V · 10Ah",
            chemistry = BatteryChemistry.LITHIUM_ION,
            defaultChargerWatts = 75,
            isStudent16Plus = true,
            isEbike = true
        ),
        ElectricScooter(
            id = "std_48v_12ah_ebike",
            brand = EvBrand.UNIVERSAL_STANDARD,
            name = "Xe đạp điện 4 bình nhỏ 48V · 12Ah (Sạc 100W)",
            nameEn = "Standard E-Bike · 4 Small Batteries 48V · 12Ah (100W)",
            batteryCapacityWh = 576,
            voltageSpec = "Ắc quy 48V · 12Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 100,
            isStudent16Plus = true,
            isEbike = true
        ),
        ElectricScooter(
            id = "std_48v_14ah_ebike",
            brand = EvBrand.UNIVERSAL_STANDARD,
            name = "Xe đạp điện 4 bình trung 48V · 14Ah (Sạc 110W)",
            nameEn = "Standard E-Bike · 4 Medium Batteries 48V · 14Ah (110W)",
            batteryCapacityWh = 672,
            voltageSpec = "Ắc quy 48V · 14Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 110,
            isStudent16Plus = true,
            isEbike = true
        ),
        ElectricScooter(
            id = "std_48v_20ah_ebike",
            brand = EvBrand.UNIVERSAL_STANDARD,
            name = "Xe điện 4 bình lớn 48V · 20Ah (Sạc 150W)",
            nameEn = "Standard E-Bike · 4 Large Batteries 48V · 20Ah (150W)",
            batteryCapacityWh = 960,
            voltageSpec = "Ắc quy 48V · 20Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 150,
            isStudent16Plus = true,
            isEbike = true
        ),
        ElectricScooter(
            id = "std_60v_20ah_scooter",
            brand = EvBrand.UNIVERSAL_STANDARD,
            name = "Xe máy điện 5 bình 60V · 20Ah (Sạc 180W)",
            nameEn = "Standard E-Scooter · 5 Batteries 60V · 20Ah (180W)",
            batteryCapacityWh = 1200,
            voltageSpec = "Ắc quy 60V · 20Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 180,
            isStudent16Plus = true
        ),
        ElectricScooter(
            id = "std_72v_20ah_scooter",
            brand = EvBrand.UNIVERSAL_STANDARD,
            name = "Xe máy điện 6 bình 72V · 20Ah (Sạc 220W)",
            nameEn = "Standard E-Scooter · 6 Batteries 72V · 20Ah (220W)",
            batteryCapacityWh = 1440,
            voltageSpec = "Ắc quy 72V · 20Ah",
            chemistry = BatteryChemistry.LEAD_ACID,
            defaultChargerWatts = 220
        ),
        ElectricScooter(
            id = "std_48v_24ah_lithium",
            brand = EvBrand.UNIVERSAL_STANDARD,
            name = "Xe đạp điện độ Pin Lithium 48V · 24Ah",
            nameEn = "Upgraded Lithium E-Bike 48V · 24Ah",
            batteryCapacityWh = 1152,
            voltageSpec = "Lithium 48V · 24Ah",
            chemistry = BatteryChemistry.LITHIUM_ION,
            defaultChargerWatts = 180,
            optionalFastChargerWatts = 300,
            isStudent16Plus = true,
            isEbike = true
        ),
        ElectricScooter(
            id = "std_60v_30ah_lithium",
            brand = EvBrand.UNIVERSAL_STANDARD,
            name = "Xe máy điện độ Pin Lithium / LFP 60V · 30Ah",
            nameEn = "Upgraded Lithium / LFP E-Scooter 60V · 30Ah",
            batteryCapacityWh = 1800,
            voltageSpec = "Lithium / LFP 60V · 30Ah",
            chemistry = BatteryChemistry.LFP,
            defaultChargerWatts = 300,
            optionalFastChargerWatts = 500
        )
    )
}
