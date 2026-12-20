package com.example.data.seed

import com.example.data.local.HadithEntity

object HadithSeed {
    val allTopics: List<String> = listOf(
        "İman",
        "İbadet",
        "Ahlak",
        "Aile",
        "Ticaret",
        "Dua",
        "Günlük yaşam",
        "Ahiret",
        "Peygamberimizin hayatı"
    )

    val hadiths: List<HadithEntity> = listOf(
        HadithEntity(
            id = "h_buhari_1",
            book = "Sahih-i Buhari",
            referenceNumber = "Bed'ü'l-Vahy, 1",
            topic = "İman",
            arabicText = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى",
            turkishText = "Ameller ancak niyetlere göredir. Herkes için ancak niyet ettiği şey vardır.",
            narrator = "Hz. Ömer (r.a.)",
            grading = "Sahih (Müttefekun Aleyh)",
            gradingSource = "Buhari & Müslim ittifakı"
        ),
        HadithEntity(
            id = "h_muslim_iman",
            book = "Sahih-i Müslim",
            referenceNumber = "İman, 95",
            topic = "İman",
            arabicText = "لاَ يُؤْمِنُ أَحَدُكُمْ حَتَّى يُحِبَّ لأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ",
            turkishText = "Sizden biriniz kendisi için sevdiğini kardeşi için de sevmedikçe (kâmil manada) iman etmiş olmaz.",
            narrator = "Enes b. Mâlik (r.a.)",
            grading = "Sahih (Müttefekun Aleyh)",
            gradingSource = "Buhari & Müslim ittifakı"
        ),
        HadithEntity(
            id = "h_buhari_namaz",
            book = "Sahih-i Buhari",
            referenceNumber = "Mevâkîtü's-Salât, 5",
            topic = "İbadet",
            arabicText = "الصَّلاَةُ لِوَقْتِهَا",
            turkishText = "Allah'a en sevimli amel, vaktinde kılınan namazdır; ardından anne babaya iyilik gelir.",
            narrator = "Abdullah b. Mes'ûd (r.a.)",
            grading = "Sahih (Müttefekun Aleyh)",
            gradingSource = "Buhari & Müslim ittifakı"
        ),
        HadithEntity(
            id = "h_buhari_misvak",
            book = "Sahih-i Buhari",
            referenceNumber = "Savm, 27",
            topic = "İbadet",
            arabicText = "لَوْلاَ أَنْ أَشُقَّ عَلَى أُمَّتِي لأَمَرْتُهُمْ بِالسِّوَاكِ عِنْدَ كُلِّ صَلاَةٍ",
            turkishText = "Ümmetime zorluk vermeyecek olsaydım, her namaz öncesinde misvak kullanmalarını emrederdim. (Oruçluyken ağız temizliği babında nakledilmiştir.)",
            narrator = "Ebû Hüreyre (r.a.)",
            grading = "Sahih",
            gradingSource = "Sahih-i Buhari"
        ),
        HadithEntity(
            id = "h_buhari_dovme",
            book = "Sahih-i Buhari",
            referenceNumber = "Libâs, 87",
            topic = "Günlük yaşam",
            arabicText = "لَعَنَ اللَّهُ الْوَاشِمَاتِ وَالْمُسْتَوْشِمَاتِ",
            turkishText = "Peygamber (s.a.v.), dövme yapan ve dövme yaptıran kimselerin Allah'ın rahmetinden uzaklaştırıldığını (bunun yasaklandığını) bildirmiştir.",
            narrator = "Abdullah b. Mes'ûd (r.a.)",
            grading = "Sahih (Müttefekun Aleyh)",
            gradingSource = "Buhari & Müslim ittifakı"
        ),
        HadithEntity(
            id = "h_muslim_faiz",
            book = "Sahih-i Müslim",
            referenceNumber = "Müsâkât, 106",
            topic = "Ticaret",
            arabicText = "لَعَنَ رَسُولُ اللَّهِ ﷺ آكِلَ الرِّبَا وَمُوكِلَهُ وَكَاتِبَهُ وَشَاهِدَيْهِ",
            turkishText = "Resûlullah (s.a.v.), faizi yiyene, yedirene, yazana ve buna şahitlik edenlere (yaptıkları işin vebali bakımından) lanet etmiştir ve 'Hepsi eşittir' buyurmuştur.",
            narrator = "Câbir b. Abdullah (r.a.)",
            grading = "Sahih",
            gradingSource = "Sahih-i Müslim"
        ),
        HadithEntity(
            id = "h_tirmizi_ticaret",
            book = "Sünen-i Tirmizi",
            referenceNumber = "Büyû', 4",
            topic = "Ticaret",
            arabicText = "التَّاجِرُ الصَّدُوقُ الأَمِينُ مَعَ النَّبِيِّينَ وَالصِّدِّيقِينَ وَالشُّهَدَاءِ",
            turkishText = "Dürüst ve güvenilir tüccar, (ahirette) peygamberler, sıddıklar ve şehitlerle beraberdir.",
            narrator = "Ebû Saîd el-Hudrî (r.a.)",
            grading = "Hasen Sahih",
            gradingSource = "Tirmizi değerlendirmesi"
        ),
        HadithEntity(
            id = "h_ebudavud_ahlak",
            book = "Sünen-i Ebu Davud",
            referenceNumber = "Edeb, 7",
            topic = "Ahlak",
            arabicText = "إِنَّمَا بُعِثْتُ لأُتَمِّمَ صَالِحَ الأَخْلاَقِ",
            turkishText = "Ben ancak güzel ahlakı tamamlamak için gönderildim.",
            narrator = "Ebû Hüreyre (r.a.)",
            grading = "Sahih",
            gradingSource = "Klasik hadis şerhleri (Ahmed b. Hanbel & Ebu Davud rivayet zinciri)"
        ),
        HadithEntity(
            id = "h_tirmizi_aile",
            book = "Sünen-i Tirmizi",
            referenceNumber = "Radâ', 11",
            topic = "Aile",
            arabicText = "خَيْرُكُمْ خَيْرُكُمْ لأَهْلِهِ وَأَنَا خَيْرُكُمْ لأَهْلِي",
            turkishText = "Sizin en hayırlınız, ailesine karşı en hayırlı olanınızdır. Ben de aileme karşı en hayırlı olanınızım.",
            narrator = "Hz. Âişe (r.anhâ)",
            grading = "Sahih",
            gradingSource = "Tirmizi değerlendirmesi"
        ),
        HadithEntity(
            id = "h_tirmizi_dua",
            book = "Sünen-i Tirmizi",
            referenceNumber = "Deavât, 1",
            topic = "Dua",
            arabicText = "الدُّعَاءُ هُوَ الْعِبَادَةُ",
            turkishText = "Dua ibadetin kendisidir (özüdür).",
            narrator = "Nu'mân b. Beşîr (r.a.)",
            grading = "Hasen Sahih",
            gradingSource = "Tirmizi değerlendirmesi"
        ),
        HadithEntity(
            id = "h_nesai_kolaylik",
            book = "Sünen-i Nesai",
            referenceNumber = "İman, 28",
            topic = "Günlük yaşam",
            arabicText = "إِنَّ الدِّينَ يُسْرٌ",
            turkishText = "Şüphesiz din kolaylıktır. Dini aşırı zorlaştırmaya kalkan kimse ona yenik düşer; orta yolu tutun, yaklaşın ve müjdeleyin.",
            narrator = "Ebû Hüreyre (r.a.)",
            grading = "Sahih",
            gradingSource = "Buhari & Nesai"
        ),
        HadithEntity(
            id = "h_ibnmace_ahiret",
            book = "Sünen-i İbn Mace",
            referenceNumber = "Zühd, 31",
            topic = "Ahiret",
            arabicText = "الْكَيِّسُ مَنْ دَانَ نَفْسَهُ وَعَمِلَ لِمَا بَعْدَ الْمَوْتِ",
            turkishText = "Akıllı kimse, nefsine hâkim olan ve ölümden sonrası için çalışandır.",
            narrator = "Şeddâd b. Evs (r.a.)",
            grading = "Hasen",
            gradingSource = "Tirmizi & İbn Mace şerhleri"
        ),
        HadithEntity(
            id = "h_muslim_siyer",
            book = "Sahih-i Müslim",
            referenceNumber = "Fezâil, 77",
            topic = "Peygamberimizin hayatı",
            arabicText = "مَا خُيِّرَ رَسُولُ اللَّهِ ﷺ بَيْنَ أَمْرَيْنِ إِلاَّ أَخَذَ أَيْسَرَهُمَا مَا لَمْ يَكُنْ إِثْمًا",
            turkishText = "Resûlullah (s.a.v.) iki iş arasında serbest bırakıldığında, günah olmadığı sürece mutlaka en kolay olanını tercih ederdi.",
            narrator = "Hz. Âişe (r.anhâ)",
            grading = "Sahih (Müttefekun Aleyh)",
            gradingSource = "Buhari & Müslim ittifakı"
        ),
        HadithEntity(
            id = "h_buhari_tebessum",
            book = "Sünen-i Tirmizi",
            referenceNumber = "Birr, 36",
            topic = "Ahlak",
            arabicText = "تَبَسُّمُكَ فِي وَجْهِ أَخِيكَ لَكَ صَدَقَةٌ",
            turkishText = "Kardeşinin yüzüne gülümsemen senin için bir sadakadır.",
            narrator = "Ebû Zer el-Gıfârî (r.a.)",
            grading = "Hasen Sahih",
            gradingSource = "Tirmizi değerlendirmesi"
        ),
        HadithEntity(
            id = "h_buhari_anne",
            book = "Sahih-i Buhari",
            referenceNumber = "Edeb, 2",
            topic = "Aile",
            arabicText = "أُمُّكَ، ثُمَّ أُمُّكَ، ثُمَّ أُمُّكَ، ثُمَّ أَبُوكَ",
            turkishText = "İnsanlar arasında en iyi davranılmaya layık olan kimdir diye sorulduğunda Peygamberimiz üç kez 'Annen' sonra 'Baban' buyurdu.",
            narrator = "Ebû Hüreyre (r.a.)",
            grading = "Sahih (Müttefekun Aleyh)",
            gradingSource = "Buhari & Müslim ittifakı"
        ),
        HadithEntity(
            id = "h_muslim_zikir",
            book = "Sahih-i Müslim",
            referenceNumber = "Tahâret, 1",
            topic = "İbadet",
            arabicText = "الطُّهُورُ شَطْرُ الإِيمَانِ",
            turkishText = "Temizlik imanın yarısıdır.",
            narrator = "Ebû Mâlik el-Eş'arî (r.a.)",
            grading = "Sahih",
            gradingSource = "Sahih-i Müslim"
        ),
        HadithEntity(
            id = "h_muslim_dua_hayir",
            book = "Sahih-i Buhari",
            referenceNumber = "Deavât, 55",
            topic = "Dua",
            arabicText = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            turkishText = "Peygamberimizin en çok okuduğu dua: 'Rabbimiz! Bize dünyada da iyilik ver, ahirette de iyilik ver ve bizi ateş azabından koru.'",
            narrator = "Enes b. Mâlik (r.a.)",
            grading = "Sahih (Müttefekun Aleyh)",
            gradingSource = "Buhari & Müslim ittifakı"
        ),
        HadithEntity(
            id = "h_buhari_iyilik",
            book = "Sahih-i Buhari",
            referenceNumber = "Rikâk, 31",
            topic = "Ahiret",
            arabicText = "إِنَّ اللَّهَ كَتَبَ الْحَسَنَاتِ وَالسَّيِّئَاتِ",
            turkishText = "Kim bir iyilik yapmaya niyet eder de yapamazsa, Allah ona tam bir iyilik sevabı yazar; yaparsa on katından yedi yüz katına kadar yazar.",
            narrator = "Abdullah b. Abbâs (r.a.)",
            grading = "Sahih (Müttefekun Aleyh)",
            gradingSource = "Buhari & Müslim ittifakı"
        )
    )
}
