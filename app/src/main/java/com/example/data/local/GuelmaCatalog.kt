package com.example.data.local

import com.example.model.AlertSeverity
import com.example.model.GuelmaPlace
import com.example.model.InterWilayaCorridor
import com.example.model.InterWilayaStop
import com.example.model.LatLngPoint
import com.example.model.PlaceCategory
import com.example.model.RoadSafetyAlert

object GuelmaCatalog {

    val GUELMA_CENTER = LatLngPoint(36.4621, 7.4261)

    private val maounaAlert = RoadSafetyAlert(
        severity = AlertSeverity.CRITICAL,
        roadCode = "CW162",
        titleAr = "منعرجات جبلية حادة ومنحدر 12%",
        titleDz = "فيراجات واعرة وهبطة حادة 12%",
        titleFr = "Virages en épingle et pente à 12%",
        detailAr = "مسلك جبل ماونة يحتوي على منعرجات متتالية ضيقة وضباب محتمل فوق ارتفاع 1000م. خفف السرعة واستعمل الغيار المنخفض.",
        detailDz = "طريق جبل ماونة ضيقة وفيها فيراجات متتاليين والضباب كي تطلع فوق 1000م. نقّص لا فيتاس ودير دوزيام ولا بروميار.",
        detailFr = "Route sinueuse du Mont Maouna avec virages serrés et brouillard possible au-dessus de 1000 m. Utilisez le frein moteur."
    )

    private val debaghAlert = RoadSafetyAlert(
        severity = AlertSeverity.WARNING,
        roadCode = "RN20",
        titleAr = "حركة سياحية ومنعرجات قبل الحمام",
        titleDz = "غاشي فالويكاند وفيراجات قبل الحمام",
        titleFr = "Trafic touristique et virages à l'approche",
        detailAr = "ازدحام ملحوظ قرب شلالات حمام دباغ مع منعرجات مائية رطبة في الشتاء.",
        detailDz = "كاين السيركولاسيون قدام الشلالات والطريق شوية مزيتة بالشتاء.",
        detailFr = "Affluence fréquente aux abords des cascades et chaussée parfois humide."
    )

    private val nbailAlert = RoadSafetyAlert(
        severity = AlertSeverity.WARNING,
        roadCode = "CW12 / RN80",
        titleAr = "منحدرات وادي النبايل وطريق متعرج",
        titleDz = "هبطة واد النبايل وطريق ملوّية",
        titleFr = "Descente de l'oued N'Bail et route sinueuse",
        detailAr = "مقاطع جبلية متعرجة بين بلخير وحمام النبايل مع جسر ضيق عند المدخل.",
        detailDz = "الطريق فيها فيراجات بين بلخير وحمام النبايل وقنطرة ضيقة.",
        detailFr = "Tronçon vallonné entre Belkheir et Hammam N'Bail avec passage étroit."
    )

    private val rasElAkbaAlert = RoadSafetyAlert(
        severity = AlertSeverity.WARNING,
        roadCode = "RN20",
        titleAr = "ممر رأس العقبة الجبلي وشاحنات ثقيلة",
        titleDz = "كول راس العقبة والكاميوات التقال",
        titleFr = "Col de Ras El Akba & poids lourds",
        detailAr = "منعرجات رأس العقبة على الطريق الوطني رقم 20؛ يُرجى الحذر عند التجاوز.",
        detailDz = "فيراجات راس العقبة فالـ RN20، رد بالك فالدوبلاج.",
        detailFr = "Nombreux virages sur la RN20 au col de Ras El Akba ; prudence lors des dépassements."
    )

    private val machrohaAlert = RoadSafetyAlert(
        severity = AlertSeverity.CRITICAL,
        roadCode = "RN80 / RN16",
        titleAr = "مسلك غابي متعرج (بوشقوف - المشروحة)",
        titleDz = "طريق غابة المشروحة كلها فيراجات",
        titleFr = "Route forestière sinueuse (Bouchegouf - Machroha)",
        detailAr = "منعرجات غابية حادة وغطاء نباتي كثيف مع احتمال ضباب صباحي.",
        detailDz = "طريق غابية صعيبة شوية بالفيراجات والضباب تاع الصباح.",
        detailFr = "Virages forestiers serrés entre Bouchegouf et Machroha avec brouillard matinal fréquent."
    )

    val places: List<GuelmaPlace> = listOf(
        GuelmaPlace(
            id = "hammam_debagh",
            nameAr = "حمّام دباغ (المسخوطين)",
            nameDz = "حمّام دباغ (المسخوطين)",
            nameFr = "Hammam Debagh (Meskhoutine)",
            subtitleAr = "شلالات كلسية وينابيع حرارية 98°م — 18 كم غرب قالمة",
            subtitleDz = "الشلالات السخونة المشهورة على بُعد 18 كلم غرب قالمة",
            subtitleFr = "Cascades calcaires et sources à 98°C — 18 km à l'ouest",
            communeAr = "بلدية حمام دباغ",
            communeFr = "Hammam Debagh",
            roadCode = "RN20",
            category = PlaceCategory.THERMAL_SPRING,
            point = LatLngPoint(36.4608, 7.2692),
            elevationMeters = 415,
            roadConditionAr = "طريق وطني معبد ومزدوج جزئياً",
            roadConditionDz = "طريق وطنية مليحة ومخدومة",
            roadConditionFr = "Route nationale RN20 revêtue",
            alerts = listOf(debaghAlert),
            imageKey = "hammam_debagh"
        ),
        GuelmaPlace(
            id = "hammam_nbail",
            nameAr = "حمّام النبايل",
            nameDz = "حمّام النبايل",
            nameFr = "Hammam N'Bail",
            subtitleAr = "محطة معدنية ووادي النبايل — جنوب شرق الولاية",
            subtitleDz = "محطة الحمام المعدني فالشرق الجنوبي تاع قالمة",
            subtitleFr = "Station thermale et vallée de l'oued N'Bail",
            communeAr = "بلدية حمام النبايل",
            communeFr = "Hammam N'Bail",
            roadCode = "RN80 / CW12",
            category = PlaceCategory.THERMAL_SPRING,
            point = LatLngPoint(36.3653, 7.6611),
            elevationMeters = 520,
            roadConditionAr = "طريق ولائي معبد مع مقاطع متعرجة",
            roadConditionDz = "طريق ولائية فيها شوية فيراجات",
            roadConditionFr = "Chemin de wilaya revêtu avec virages",
            alerts = listOf(nbailAlert)
        ),
        GuelmaPlace(
            id = "hammam_ouled_ali",
            nameAr = "حمّام أولاد علي",
            nameDz = "حمّام أولاد علي",
            nameFr = "Hammam Ouled Ali",
            subtitleAr = "منتجع حمامات معدنية شمال هيليوبوليس",
            subtitleDz = "الحمام المعدني لي مور هيليوبوليس",
            subtitleFr = "Complexe thermal au nord d'Héliopolis",
            communeAr = "بلدية هيليوبوليس / بوعاتي محمود",
            communeFr = "Héliopolis / Bouati Mahmoud",
            roadCode = "RN21",
            category = PlaceCategory.THERMAL_SPRING,
            point = LatLngPoint(36.5269, 7.3678),
            elevationMeters = 285,
            roadConditionAr = "طريق سهل ومعبد عبر هيليوبوليس",
            roadConditionDz = "طريق ساهلة ومسوّمة",
            roadConditionFr = "Accès fluide via RN21"
        ),
        GuelmaPlace(
            id = "jebel_maouna",
            nameAr = "قمة جبل ماونة (1411م)",
            nameDz = "جبل ماونة (بن جراح)",
            nameFr = "Mont Maouna (1411 m)",
            subtitleAr = "مسلك جبلي بانورامي وغابات الأرز والبلوط عبر بن جراح",
            subtitleDz = "طريق جبلية شابة فوق بن جراح، فيها غابات ومنظر هايل",
            subtitleFr = "Route panoramique forestière via Ben Djerrah",
            communeAr = "بلدية بن جراح",
            communeFr = "Ben Djerrah",
            roadCode = "CW162",
            category = PlaceCategory.MOUNTAIN_NATURE,
            point = LatLngPoint(36.4044, 7.3947),
            elevationMeters = 1411,
            roadConditionAr = "طريق جبلي شديد الانحدار وكثير المنعرجات",
            roadConditionDz = "طريق جبلية طالعة بزاف وفيها فيراجات صعيبة",
            roadConditionFr = "Route de montagne étroite, forte pente",
            alerts = listOf(maounaAlert),
            imageKey = "jebel_maouna"
        ),
        GuelmaPlace(
            id = "barrage_bouhamdane",
            nameAr = "سد بوحمدان وبحيرة السد",
            nameDz = "براج بوحمدان",
            nameFr = "Barrage de Bouhamdane",
            subtitleAr = "منطقة طبيعية ومطل مائي غرب حمام دباغ",
            subtitleDz = "براج هادئ وطبيعة خضراء مور حمام دباغ",
            subtitleFr = "Plan d'eau et paysages naturels à l'ouest de Hammam Debagh",
            communeAr = "بوحمدان",
            communeFr = "Bouhamdane",
            roadCode = "CW122",
            category = PlaceCategory.MOUNTAIN_NATURE,
            point = LatLngPoint(36.4730, 7.2110),
            elevationMeters = 390,
            roadConditionAr = "طريق ولائي هادئ ذو منعرجات خفيفة",
            roadConditionDz = "طريق ولائية كالم",
            roadConditionFr = "Route de wilaya calme"
        ),
        GuelmaPlace(
            id = "grotte_djebel_taya",
            nameAr = "مغارة جبل طاية (غار الجماعة)",
            nameDz = "غار طاية",
            nameFr = "Grotte de Djebel Taya",
            subtitleAr = "مغارة طبيعية تاريخية ومسلك استكشافي جبلي",
            subtitleDz = "غار طبيعي وتاريخي في جبل طاية",
            subtitleFr = "Grotte naturelle karstique et sentier de randonnée",
            communeAr = "بوحمدان / الركنية",
            communeFr = "Bouhamdane / Roknia",
            roadCode = "CW122",
            category = PlaceCategory.MOUNTAIN_NATURE,
            point = LatLngPoint(36.5011, 7.1219),
            elevationMeters = 960,
            roadConditionAr = "نهاية الطريق تتطلب مشياً جبلياً (1.5 كم)",
            roadConditionDz = "لازم تمشي شوية على رجليك فالمسلك الجبلي",
            roadConditionFr = "Dernier tronçon en sentier pédestre (1,5 km)",
            alerts = listOf(
                RoadSafetyAlert(
                    severity = AlertSeverity.WARNING,
                    roadCode = "CW122",
                    titleAr = "مسلك غير معبد في آخر كيلومترين",
                    titleDz = "بيست فـ آخر 2 كلم قبل الغار",
                    titleFr = "Piste non goudronnée sur les derniers 2 km",
                    detailAr = "يُنصح بركن السيارة عند القرية وإكمال الصعود مشياً بأحذية جبلية.",
                    detailDz = "غارّي الطوموبيل وكمل على رجليك بصباط تاع الجبل.",
                    detailFr = "Stationnez au hameau et poursuivez à pied avec des chaussures adaptées."
                )
            )
        ),
        GuelmaPlace(
            id = "roman_theater",
            nameAr = "المسرح الروماني بقالمة",
            nameDz = "التياتر الروماني قالمة",
            nameFr = "Théâtre Romain de Guelma",
            subtitleAr = "معلم أثري قلب مدينة قالمة — ساحة 19 مارس",
            subtitleDz = "التياتر القديم فوسط المدينة قريب لساحة 19 مارس",
            subtitleFr = "Monument antique au cœur du centre-ville",
            communeAr = "قالمة وسط",
            communeFr = "Guelma Centre",
            roadCode = "Centre",
            category = PlaceCategory.MOUNTAIN_NATURE,
            point = LatLngPoint(36.4648, 7.4292),
            elevationMeters = 290,
            roadConditionAr = "شوارع حضرية معبدة (حركة مرور نشطة)",
            roadConditionDz = "وسط البلاد، كاين شوية غاشي فالسيركولاسيون",
            roadConditionFr = "Voirie urbaine centrale",
            imageKey = "roman_theater"
        ),
        GuelmaPlace(
            id = "gare_routiere_guelma",
            nameAr = "محطة النقل البري قالمة",
            nameDz = "لاكور تاع الكيران (SNTV)",
            nameFr = "Gare Routière de Guelma",
            subtitleAr = "حافلات ما بين الولايات والنقل الحضري",
            subtitleDz = "من هنا يخرجو الكيران لكل الولايات",
            subtitleFr = "Départs bus inter-wilayas et lignes régionales",
            communeAr = "قالمة",
            communeFr = "Guelma",
            roadCode = "RN20",
            category = PlaceCategory.TRANSPORT_HUB,
            point = LatLngPoint(36.4535, 7.4388),
            elevationMeters = 278,
            roadConditionAr = "طريق مزدوج واسع ومهيأ للحافلات",
            roadConditionDz = "طريق عريضة وساهلة",
            roadConditionFr = "Voie urbaine aménagée"
        ),
        GuelmaPlace(
            id = "station_taxis_interwilaya",
            nameAr = "موقف سيارات الأجرة ما بين الولايات",
            nameDz = "سطاسيون الطاكسيات (عنابة / قسنطينة)",
            nameFr = "Station Taxis Inter-Wilayas",
            subtitleAr = "موقف عنابة، قسنطينة، سوق أهراس، والبلديات",
            subtitleDz = "طاكسيات ديريكت لعنابة، قسنطينة وسوق أهراس",
            subtitleFr = "Taxis directs vers Annaba, Constantine et Souk Ahras",
            communeAr = "قالمة",
            communeFr = "Guelma",
            roadCode = "RN21",
            category = PlaceCategory.TRANSPORT_HUB,
            point = LatLngPoint(36.4582, 7.4335),
            elevationMeters = 282,
            roadConditionAr = "مدخل حضري نشط طوال اليوم",
            roadConditionDz = "قريبة لوسط المدينة ومعمّرة بالطاكسيات",
            roadConditionFr = "Accès urbain direct"
        ),
        GuelmaPlace(
            id = "place_19_mars",
            nameAr = "ساحة 19 مارس وموقف النقل الحضري",
            nameDz = "لابلاص 19 مارس وموقف الكوستر",
            nameFr = "Place 19 Mars — Hub Urbain",
            subtitleAr = "مركز المدينة ومواقف الحافلات الحضرية نحو الأحياء",
            subtitleDz = "السنتر فيل، من هنا تطلع للأحياء وهيليوبوليس وبن جراح",
            subtitleFr = "Centre névralgique et arrêts urbains",
            communeAr = "قالمة وسط",
            communeFr = "Guelma Centre",
            roadCode = "Centre",
            category = PlaceCategory.TRANSPORT_HUB,
            point = LatLngPoint(36.4621, 7.4261),
            elevationMeters = 290,
            roadConditionAr = "شوارع وسط المدينة",
            roadConditionDz = "وسط قالمة",
            roadConditionFr = "Centre-ville"
        ),
        GuelmaPlace(
            id = "hopital_hakim_okbi",
            nameAr = "مستشفى الحكيم عقبي",
            nameDz = "سبيطار الحكيم عقبي",
            nameFr = "Hôpital Hakim Okbi",
            subtitleAr = "المؤسسة العمومية الاستشفائية والاستعجالات",
            subtitleDz = "السبيطار الكبير وليزورجونس",
            subtitleFr = "Hôpital central et urgences médico-chirurgicales",
            communeAr = "قالمة",
            communeFr = "Guelma",
            roadCode = "RN20",
            category = PlaceCategory.SERVICES_HEALTH,
            point = LatLngPoint(36.4660, 7.4195),
            elevationMeters = 305,
            roadConditionAr = "طريق رئيسي ممهد لسيارات الإسعاف",
            roadConditionDz = "طريق واضحة ومخدومة",
            roadConditionFr = "Axe principal dégagé"
        ),
        GuelmaPlace(
            id = "univ_8_mai_1945",
            nameAr = "جامعة 8 ماي 1945 قالمة",
            nameDz = "الجامعة (8 ماي 1945)",
            nameFr = "Université 8 Mai 1945",
            subtitleAr = "القطب الجامعي ومواقف حافلات الطلبة",
            subtitleDz = "الجامعة وموقف الكيران تاع الطلبة",
            subtitleFr = "Campus universitaire et lignes étudiantes",
            communeAr = "قالمة",
            communeFr = "Guelma",
            roadCode = "Route de Constantine",
            category = PlaceCategory.SERVICES_HEALTH,
            point = LatLngPoint(36.4510, 7.4205),
            elevationMeters = 285,
            roadConditionAr = "طريق حضري مزدوج",
            roadConditionDz = "طريق مزدوجة ومريحة",
            roadConditionFr = "Boulevard à double voie"
        ),
        GuelmaPlace(
            id = "commune_heliopolis",
            nameAr = "بلدية هيليوبوليس",
            nameDz = "هيليوبوليس",
            nameFr = "Commune d'Héliopolis",
            subtitleAr = "المدخل الشمالي لقالمة على محور RN21 نحو عنابة",
            subtitleDz = "على طريق عنابة RN21، 5 كلم شمال قالمة",
            subtitleFr = "Sortie nord sur l'axe RN21 vers Annaba",
            communeAr = "هيليوبوليس",
            communeFr = "Héliopolis",
            roadCode = "RN21",
            category = PlaceCategory.MUNICIPALITY_NEIGHBORHOOD,
            point = LatLngPoint(36.5042, 7.4425),
            elevationMeters = 245,
            roadConditionAr = "طريق وطني سريع ومزدوج",
            roadConditionDz = "طريق وطنية عريضة",
            roadConditionFr = "Voie express RN21"
        ),
        GuelmaPlace(
            id = "commune_bouchegouf",
            nameAr = "دائرة وبلدية بوشقوف",
            nameDz = "بوشقوف",
            nameFr = "Bouchegouf",
            subtitleAr = "مفترق طرق شرق الولاية نحو سوق أهراس وعنابة",
            subtitleDz = "بلاصة ستراتيجيك بين قالمة وسوق أهراس",
            subtitleFr = "Carrefour est vers Souk Ahras et Annaba",
            communeAr = "بوشقوف",
            communeFr = "Bouchegouf",
            roadCode = "RN16 / RN80",
            category = PlaceCategory.MUNICIPALITY_NEIGHBORHOOD,
            point = LatLngPoint(36.4631, 7.7286),
            elevationMeters = 120,
            roadConditionAr = "طريق وطني معبد على طول وادي سيبوس",
            roadConditionDz = "طريق ملاح مع واد سيبوس",
            roadConditionFr = "RN16/RN80 le long de la Seybouse"
        ),
        GuelmaPlace(
            id = "commune_oued_zenati",
            nameAr = "دائرة وادي الزناتي",
            nameDz = "واد الزناتي",
            nameFr = "Oued Zenati",
            subtitleAr = "أكبر دوائر غرب الولاية على طريق قسنطينة RN20",
            subtitleDz = "على طريق قسنطينة RN20، فيها محطات استراحة وسوق",
            subtitleFr = "Grand pôle ouest sur la RN20 vers Constantine",
            communeAr = "وادي الزناتي",
            communeFr = "Oued Zenati",
            roadCode = "RN20",
            category = PlaceCategory.MUNICIPALITY_NEIGHBORHOOD,
            point = LatLngPoint(36.3144, 7.1636),
            elevationMeters = 635,
            roadConditionAr = "طريق وطني معبد مع منحدرات قبل رأس العقبة",
            roadConditionDz = "طريق وطنية جيدة مع شوية هبطات",
            roadConditionFr = "RN20 revêtue",
            alerts = listOf(rasElAkbaAlert)
        ),
        GuelmaPlace(
            id = "commune_belkheir",
            nameAr = "بلدية بلخير",
            nameDz = "بلخير",
            nameFr = "Belkheir",
            subtitleAr = "الضاحية الشرقية لقالمة ومدخل طريق بوشقوف",
            subtitleDz = "المدخل الشرقي لقالمة نحو بوشقوف وحمام النبايل",
            subtitleFr = "Banlieue est vers Bouchegouf et Hammam N'Bail",
            communeAr = "بلخير",
            communeFr = "Belkheir",
            roadCode = "RN80",
            category = PlaceCategory.MUNICIPALITY_NEIGHBORHOOD,
            point = LatLngPoint(36.4667, 7.4750),
            elevationMeters = 240,
            roadConditionAr = "طريق وطني جيد",
            roadConditionDz = "طريق مخدومة",
            roadConditionFr = "RN80 en bon état"
        )
    )

    val corridors: List<InterWilayaCorridor> = listOf(
        InterWilayaCorridor(
            id = "guelma_annaba",
            wilayaCode = "23",
            nameAr = "قالمة ← عنابة",
            nameDz = "قالمة ← عنابة (23)",
            nameFr = "Guelma → Annaba (23)",
            roadBadge = "RN21",
            isHighway = false,
            distanceKm = 65,
            durationMinutes = 65,
            destinationPoint = LatLngPoint(36.9000, 7.7667),
            conditionAr = "طريق وطني معبد ومزدوج في أغلبه، حركة متوسطة",
            conditionDz = "طريق وطنية عريضة ومريحة، برك رد بالك عند النشماية",
            conditionFr = "RN21 majoritairement en 2x2 voies, trafic modéré",
            alerts = listOf(
                RoadSafetyAlert(
                    severity = AlertSeverity.INFO,
                    roadCode = "RN21",
                    titleAr = "كثافة مرور عند محور الحجار - عنابة",
                    titleDz = "السيركولاسيون تزيد عند الحجار",
                    titleFr = "Ralentissements fréquents à El Hadjar",
                    detailAr = "ممر مزدحم في ساعات الذروة الصباحية والمسائية عند مدخل الحجار.",
                    detailDz = "الصباح والعشية كاين شوية بوشون فالحجار.",
                    detailFr = "Trafic dense aux heures de pointe à l'entrée d'El Hadjar."
                )
            ),
            stops = listOf(
                InterWilayaStop("محطة نفطال هيليوبوليس", "Station Naftal Héliopolis", "وقود ومقهى", "Carburant & Café", 6, LatLngPoint(36.5042, 7.4425)),
                InterWilayaStop("نقطة استراحة النشماية", "Halte Nechmaya", "استراحة وخدمات", "Aire de repos", 25, LatLngPoint(36.6150, 7.5150)),
                InterWilayaStop("محول عين الباردة", "Carrefour Ain Berda", "وقود وإصلاح", "Station & Services", 41, LatLngPoint(36.6880, 7.5900)),
                InterWilayaStop("مدخل الحجار", "Jonction El Hadjar", "نقطة عبور نحو عنابة", "Accès Annaba", 54, LatLngPoint(36.8010, 7.7340))
            ),
            fallbackWaypoints = listOf(
                GUELMA_CENTER,
                LatLngPoint(36.5042, 7.4425),
                LatLngPoint(36.6150, 7.5150),
                LatLngPoint(36.6880, 7.5900),
                LatLngPoint(36.8010, 7.7340),
                LatLngPoint(36.9000, 7.7667)
            )
        ),
        InterWilayaCorridor(
            id = "guelma_constantine",
            wilayaCode = "25",
            nameAr = "قالمة ← قسنطينة",
            nameDz = "قالمة ← قسنطينة (25)",
            nameFr = "Guelma → Constantine (25)",
            roadBadge = "RN20 → A1",
            isHighway = true,
            distanceKm = 112,
            durationMinutes = 105,
            destinationPoint = LatLngPoint(36.3650, 6.6147),
            conditionAr = "طريق وطني RN20 ثم التقاء بالطريق السيار شرق-غرب قرب الخروب",
            conditionDz = "طريق RN20 مروراً بواد الزناتي ومن بعد تدخل للطوروت A1",
            conditionFr = "RN20 via Oued Zenati puis connexion autoroute A1 près d'El Khroub",
            alerts = listOf(rasElAkbaAlert),
            stops = listOf(
                InterWilayaStop("مفترق حمام دباغ", "Carrefour Hammam Debagh", "استراحة ومطاعم", "Restauration", 18, LatLngPoint(36.4608, 7.2692)),
                InterWilayaStop("مدينة وادي الزناتي", "Oued Zenati", "وقود، صيدلية، خدمات", "Carburant & Services", 42, LatLngPoint(36.3144, 7.1636)),
                InterWilayaStop("نقطة استراحة عين عبيد", "Halte Ain Abid", "وقود ومقهى", "Carburant & Café", 73, LatLngPoint(36.2330, 6.9430)),
                InterWilayaStop("محول الخروب (A1)", "Échangeur El Khroub A1", "التحاق بالطريق السيار", "Accès Autoroute A1", 98, LatLngPoint(36.2630, 6.6930))
            ),
            fallbackWaypoints = listOf(
                GUELMA_CENTER,
                LatLngPoint(36.4608, 7.2692),
                LatLngPoint(36.3850, 7.2100),
                LatLngPoint(36.3144, 7.1636),
                LatLngPoint(36.2330, 6.9430),
                LatLngPoint(36.2630, 6.6930),
                LatLngPoint(36.3650, 6.6147)
            )
        ),
        InterWilayaCorridor(
            id = "guelma_skikda",
            wilayaCode = "21",
            nameAr = "قالمة ← سكيكدة",
            nameDz = "قالمة ← سكيكدة (21)",
            nameFr = "Guelma → Skikda (21)",
            roadBadge = "RN21 → RN44",
            isHighway = true,
            distanceKm = 95,
            durationMinutes = 90,
            destinationPoint = LatLngPoint(36.8762, 6.9092),
            conditionAr = "عبر الركنية وعزابة ثم الطريق السريع/الوطني نحو سكيكدة",
            conditionDz = "عبر عزابة والطوروت نحو سكيكدة، طريق مليحة",
            conditionFr = "Via Roknia, Azzaba puis axe rapide vers Skikda",
            alerts = listOf(
                RoadSafetyAlert(
                    severity = AlertSeverity.WARNING,
                    roadCode = "CW / RN44",
                    titleAr = "منعرجات تلال الركنية باتجاه عزابة",
                    titleDz = "فيراجات بين الركنية وعزابة",
                    titleFr = "Collines et virages entre Roknia et Azzaba",
                    detailAr = "تجنب السرعة الزائدة في المنحدر المؤدي إلى سهل عزابة.",
                    detailDz = "نقص السرعة فالهبطة جيهة عزابة.",
                    detailFr = "Modérez votre vitesse dans la descente vers la plaine d'Azzaba."
                )
            ),
            stops = listOf(
                InterWilayaStop("الركنية", "Roknia", "نقطة توقف محلية", "Halte locale", 28, LatLngPoint(36.5650, 7.2150)),
                InterWilayaStop("محطة خدمات عزابة", "Station Azzaba", "وقود وطريق سيار", "Carburant & A1", 56, LatLngPoint(36.7390, 7.1050)),
                InterWilayaStop("الحروش / رمضان جمال", "Ramdane Djamel", "مفترق سكيكدة", "Carrefour Skikda", 80, LatLngPoint(36.7980, 6.9520))
            ),
            fallbackWaypoints = listOf(
                GUELMA_CENTER,
                LatLngPoint(36.5269, 7.3678),
                LatLngPoint(36.5650, 7.2150),
                LatLngPoint(36.7390, 7.1050),
                LatLngPoint(36.7980, 6.9520),
                LatLngPoint(36.8762, 6.9092)
            )
        ),
        InterWilayaCorridor(
            id = "guelma_souk_ahras",
            wilayaCode = "41",
            nameAr = "قالمة ← سوق أهراس",
            nameDz = "قالمة ← سوق أهراس (41)",
            nameFr = "Guelma → Souk Ahras (41)",
            roadBadge = "RN80 → RN16",
            isHighway = false,
            distanceKm = 68,
            durationMinutes = 75,
            destinationPoint = LatLngPoint(36.2864, 7.9511),
            conditionAr = "طريق وطني عبر بوشقوف ثم صعود غابي متعرج عبر المشروحة",
            conditionDz = "على بوشقوف ومورها طلعة المشروحة في الغابة",
            conditionFr = "Via Bouchegouf puis montée forestière par Machroha",
            alerts = listOf(machrohaAlert),
            stops = listOf(
                InterWilayaStop("بلخير", "Belkheir", "خدمات قريبة", "Services", 7, LatLngPoint(36.4667, 7.4750)),
                InterWilayaStop("محطة بوشقوف", "Station Bouchegouf", "وقود ومقهى واستراحة", "Carburant & Pause", 31, LatLngPoint(36.4631, 7.7286)),
                InterWilayaStop("غابة المشروحة", "Forêt de Machroha", "منطقة جبلية باردة", "Halte forestière", 50, LatLngPoint(36.3560, 7.8350))
            ),
            fallbackWaypoints = listOf(
                GUELMA_CENTER,
                LatLngPoint(36.4667, 7.4750),
                LatLngPoint(36.4631, 7.7286),
                LatLngPoint(36.3560, 7.8350),
                LatLngPoint(36.2864, 7.9511)
            )
        ),
        InterWilayaCorridor(
            id = "guelma_algiers",
            wilayaCode = "16",
            nameAr = "قالمة ← الجزائر العاصمة",
            nameDz = "قالمة ← العاصمة (16)",
            nameFr = "Guelma → Alger (16)",
            roadBadge = "RN20 → الطريق السيار A1",
            isHighway = true,
            distanceKm = 515,
            durationMinutes = 340,
            destinationPoint = LatLngPoint(36.7538, 3.0588),
            conditionAr = "عبر RN20 إلى قسنطينة ثم الطريق السيار شرق-غرب (A1) نحو العاصمة",
            conditionDz = "تطلع على قسنطينة ومن بعد تشد الطوروت شرق-غرب طول للعاصمة",
            conditionFr = "RN20 jusqu'à Constantine puis Autoroute Est-Ouest (A1)",
            alerts = listOf(
                rasElAkbaAlert,
                RoadSafetyAlert(
                    severity = AlertSeverity.WARNING,
                    roadCode = "A1 - الأخضرية",
                    titleAr = "منعرجات وأنفاق مضيق الأخضرية",
                    titleDz = "تونيلات وفيراجات الأخضرية",
                    titleFr = "Tunnels & gorges de Lakhdaria",
                    detailAr = "التزم بالسرعة المحددة 80 كم/سا داخل الأنفاق والمنحدرات.",
                    detailDz = "احترام 80 كلم/سا داخل التونيلات تاع الأخضرية.",
                    detailFr = "Respectez 80 km/h dans les tunnels et descentes de Lakhdaria."
                )
            ),
            stops = listOf(
                InterWilayaStop("وادي الزناتي", "Oued Zenati", "وقود واستراحة", "Carburant", 42, LatLngPoint(36.3144, 7.1636)),
                InterWilayaStop("محطة خدمات العلمة (A1)", "Aire El Eulma A1", "وقود، مطعم، مسجد", "Aire complète A1", 215, LatLngPoint(36.1650, 5.6900)),
                InterWilayaStop("استراحة برج بوعريريج", "Aire BBA (A1)", "وقود وخدمات", "Services A1", 295, LatLngPoint(36.0730, 4.7610)),
                InterWilayaStop("محطة البويرة (A1)", "Aire Bouira A1", "استراحة قبل الأخضرية", "Pause avant Lakhdaria", 395, LatLngPoint(36.3740, 3.9010))
            ),
            fallbackWaypoints = listOf(
                GUELMA_CENTER,
                LatLngPoint(36.3144, 7.1636),
                LatLngPoint(36.2630, 6.6930),
                LatLngPoint(36.1650, 5.6900),
                LatLngPoint(36.0730, 4.7610),
                LatLngPoint(36.3740, 3.9010),
                LatLngPoint(36.5880, 3.5880),
                LatLngPoint(36.7538, 3.0588)
            )
        ),
        InterWilayaCorridor(
            id = "guelma_oran",
            wilayaCode = "31",
            nameAr = "قالمة ← وهران",
            nameDz = "قالمة ← وهران (31)",
            nameFr = "Guelma → Oran (31)",
            roadBadge = "RN20 → الطريق السيار A1",
            isHighway = true,
            distanceKm = 935,
            durationMinutes = 585,
            destinationPoint = LatLngPoint(35.6971, -0.6308),
            conditionAr = "مسار طويل عبر الطريق السيار شرق-غرب (قسنطينة ← سطيف ← البليدة ← الشلف ← وهران)",
            conditionDz = "سفر طويل فالطوروت A1 على سطيف، البليدة، الشلف حتى لوهران",
            conditionFr = "Grand axe Autoroute Est-Ouest A1 (Constantine - Sétif - Chlef - Oran)",
            alerts = listOf(
                rasElAkbaAlert,
                RoadSafetyAlert(
                    severity = AlertSeverity.INFO,
                    roadCode = "A1",
                    titleAr = "يُوصى باستراحة كل ساعتين",
                    titleDz = "ريّح كل ساعتين فالطوروت",
                    titleFr = "Pause recommandée toutes les 2 heures",
                    detailAr = "المسافة تتجاوز 900 كم؛ استخدم محطات الخدمات على طول الطريق السيار A1.",
                    detailDz = "طريق طويلة بزاف (+900 كلم)، استعمل محطات الخدمات تاع الطوروت.",
                    detailFr = "Trajet longue distance (+900 km) : privilégiez les aires d'autoroute A1."
                )
            ),
            stops = listOf(
                InterWilayaStop("محطة خدمات العلمة (A1)", "Aire El Eulma A1", "وقود ومطاعم", "Aire complète", 215, LatLngPoint(36.1650, 5.6900)),
                InterWilayaStop("محطة خميس مليانة (A1)", "Aire Khemis Miliana", "وقود واستراحة", "Carburant & Repos", 615, LatLngPoint(36.2610, 2.2210)),
                InterWilayaStop("محطة الشلف (A1)", "Aire Chlef A1", "وقود وخدمات", "Services", 715, LatLngPoint(36.1650, 1.3340)),
                InterWilayaStop("محطة غليزان (A1)", "Aire Relizane A1", "استراحة قبل وهران", "Pause avant Oran", 815, LatLngPoint(35.7370, 0.5560))
            ),
            fallbackWaypoints = listOf(
                GUELMA_CENTER,
                LatLngPoint(36.3144, 7.1636),
                LatLngPoint(36.2630, 6.6930),
                LatLngPoint(36.1650, 5.6900),
                LatLngPoint(36.3740, 3.9010),
                LatLngPoint(36.4700, 2.8300),
                LatLngPoint(36.1650, 1.3340),
                LatLngPoint(35.7370, 0.5560),
                LatLngPoint(35.6971, -0.6308)
            )
        )
    )
}
