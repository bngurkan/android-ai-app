package com.example.data.seed

data class DuaItem(
    val id: String,
    val category: String,
    val title: String,
    val arabicText: String,
    val transliteration: String,
    val turkishMeaning: String,
    val source: String,
    val authenticityNote: String,
    val occasionNote: String
)

object DuaSeed {
    const val CAT_SIFA = "Şifa & Hastalık"
    const val CAT_RIZIK = "Rızık & Bereket"
    const val CAT_YAGMUR = "Yağmur & Rahmet"
    const val CAT_SIKINTI = "Sıkıntı & Huzur"
    const val CAT_ILIM = "İlim & Hidayet"
    const val CAT_AILE = "Aile & Korunma"
    const val CAT_TOVBE = "Tövbe & Bağışlanma"
    const val CAT_SABAH = "Sabah & Akşam"
    const val CAT_GUNLUK = "Yolculuk & Günlük"

    val allCategories: List<String> = listOf(
        CAT_SIFA,
        CAT_RIZIK,
        CAT_YAGMUR,
        CAT_SIKINTI,
        CAT_ILIM,
        CAT_AILE,
        CAT_TOVBE,
        CAT_SABAH,
        CAT_GUNLUK
    )

    val allDuas: List<DuaItem> = listOf(
        // --- Şifa & Hastalık ---
        DuaItem(
            id = "dua_sifa_1",
            category = CAT_SIFA,
            title = "Hastalık ve Şifa Duası",
            arabicText = "اللَّهُمَّ رَبَّ النَّاسِ أَذْهِبِ الْبَأْسَ، اشْفِهِ وَأَنْتَ الشَّافِي، لَا شِفَاءَ إِلَّا شِفَاؤُكَ، شِفَاءً لَا يُغَادِرُ سَقَمًا",
            transliteration = "Allâhümme Rabbe'n-nâsi ezhibi'l-be'se, işfihi ve ente'ş-şâfî, lâ şifâe illâ şifâük, şifâen lâ yuğâdiru sekamâ.",
            turkishMeaning = "Ey insanların Rabbi olan Allah'ım! Bu hastalığı gider, şifa ver; şifa veren ancak Sensin. Senin şifandan başka şifa yoktur. Öyle bir şifa ver ki hiçbir hastalık izi bırakmasın.",
            source = "Buhârî, Tıb 38; Müslim, Selâm 46",
            authenticityNote = "Sahih Hadis",
            occasionNote = "Kendisi veya bir yakını hasta olduğunda tıbbî tedaviyle birlikte şifa niyetiyle okunur."
        ),
        DuaItem(
            id = "dua_sifa_2",
            category = CAT_SIFA,
            title = "Hz. Eyyûb'ün (a.s.) Şifa ve Rahmet Duası",
            arabicText = "أَنِّي مَسَّنِيَ الضُّرُّ وَأَنْتَ أَرْحَمُ الرَّاحِمِينَ",
            transliteration = "Ennî messeniye'd-durru ve ente erhamü'r-râhimîn.",
            turkishMeaning = "Rabbim! Şüphesiz bana bir hastalık (sıkıntı) dokundu. Sen ise merhametlilerin en merhametlisisin.",
            source = "Enbiyâ Suresi, 83. ayet",
            authenticityNote = "Kur'an-ı Kerim",
            occasionNote = "Uzun süren hastalık, bedensel veya ruhsal imtihanlarda sabır ve rahmet dileğiyle okunur."
        ),
        DuaItem(
            id = "dua_sifa_3",
            category = CAT_SIFA,
            title = "Ağrı ve Sızı İçin Okunan Dua",
            arabicText = "بِسْمِ اللَّهِ، أَعُوذُ بِاللَّهِ وَقُدْرَتِهِ مِنْ شَرِّ مَا أَجِدُ وَأُحَاذِرُ",
            transliteration = "Bismillâh (3 defa). Eûzü billâhi ve kudretihî min şerri mâ ecidü ve uhâzir (7 defa).",
            turkishMeaning = "Allah'ın adıyla. Hissettiğim ve çekindiğim bu ağrının şerrinden Allah'a ve O'nun kudretine sığınırım.",
            source = "Müslim, Selâm 67",
            authenticityNote = "Sahih Hadis",
            occasionNote = "El ağrıyan yerin üzerine konularak önce 3 kere Besmele, ardından 7 kere bu dua okunur."
        ),
        DuaItem(
            id = "dua_sifa_4",
            category = CAT_SIFA,
            title = "Hasta Ziyaretinde Okunan Dua",
            arabicText = "أَسْأَلُ اللَّهَ الْعَظِيمَ رَبَّ الْعَرْشِ الْعَظِيمِ أَنْ يَشْفِيَكَ",
            transliteration = "Es'elullâhe'l-azîm Rabbe'l-arşi'l-azîm en yeşfiyek.",
            turkishMeaning = "Yüce Arş'ın Rabbi olan yüce Allah'tan sana şifa vermesini dilerim.",
            source = "Ebû Dâvûd, Cenâiz 8; Tirmizî, Tıb 32",
            authenticityNote = "Sahih Hadis",
            occasionNote = "Hasta ziyaretine gidildiğinde hastaya moral vermek ve dua etmek için 7 defa okunması tavsiye edilir."
        ),
        DuaItem(
            id = "dua_sifa_5",
            category = CAT_SIFA,
            title = "Beden, Kulak ve Göz Sağlığı Duası",
            arabicText = "اللَّهُمَّ عَافِنِي فِي بَدَنِي، اللَّهُمَّ عَافِنِي فِي سَمْعِي، اللَّهُمَّ عَافِنِي فِي بَصَرِي، لَا إِلَهَ إِلَّا أَنْتَ",
            transliteration = "Allâhümme âfinî fî bedenî, Allâhümme âfinî fî sem'î, Allâhümme âfinî fî basarî, lâ ilâhe illâ ent.",
            turkishMeaning = "Allah'ım! Bedenime afiyet ver. Allah'ım! Kulağıma afiyet ver. Allah'ım! Gözüme afiyet ver. Senden başka ilâh yoktur.",
            source = "Ebû Dâvûd, Edeb 101",
            authenticityNote = "Hasen Hadis",
            occasionNote = "Sabah ve akşam üçer defa sağlık ve sıhhatin korunması için okunur."
        ),

        // --- Rızık & Bereket ---
        DuaItem(
            id = "dua_rizik_1",
            category = CAT_RIZIK,
            title = "Helal ve Bereketli Rızık Duası",
            arabicText = "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا، وَرِزْقًا طَيِّبًا، وَعَمَلًا مُتَقَبَّلًا",
            transliteration = "Allâhümme innî es'elüke ilmen nâfiâ, ve rızkan tayyibâ, ve amelen mütekabbelâ.",
            turkishMeaning = "Allah'ım! Senden faydalı ilim, helal ve temiz rızık ve makbul olacak salih amel dilerim.",
            source = "İbn Mâce, İkāme 32",
            authenticityNote = "Sahih Hadis",
            occasionNote = "Sabah namazının ardından güne başlarken okunması sünnet olan dualardandır."
        ),
        DuaItem(
            id = "dua_rizik_2",
            category = CAT_RIZIK,
            title = "Borçtan ve Darlıktan Kurtulma Duası",
            arabicText = "اللَّهُمَّ اكْفِنِي بِحَلَالِكَ عَنْ حَرَامِكَ، وَأَغْنِنِي بِفَضْلِكَ عَمَّنْ سِوَاكَ",
            transliteration = "Allâhümmekfinî bihalâlike an harâmik, ve ağninî bifadlike ammen sivâk.",
            turkishMeaning = "Allah'ım! Helal rızkınla beni harama düşmekten koru ve lütfunla beni Senden başkasına muhtaç etme.",
            source = "Tirmizî, Deavât 110",
            authenticityNote = "Hasen Hadis",
            occasionNote = "Borç yükü ağırlaştığında, rızık darlığı hissedildiğinde ve haramdan sakınmak için okunur."
        ),
        DuaItem(
            id = "dua_rizik_3",
            category = CAT_RIZIK,
            title = "Hz. Mûsâ'nın (a.s.) Rızık ve Hayır Duası",
            arabicText = "رَبِّ إِنِّي لِمَا أَنْزَلْتَ إِلَيَّ مِنْ خَيْرٍ فَقِيرٌ",
            transliteration = "Rabbi innî limâ enzelte ileyye min hayrin fakîr.",
            turkishMeaning = "Rabbim! Doğrusu bana indireceğin her hayra (ve rızka) muhtacım.",
            source = "Kasas Suresi, 24. ayet",
            authenticityNote = "Kur'an-ı Kerim",
            occasionNote = "İş ararken, yeni bir rızık kapısı beklerken ve Allah'tan hayır umarken okunur."
        ),
        DuaItem(
            id = "dua_rizik_4",
            category = CAT_RIZIK,
            title = "Gönül Zenginliği ve İffet Duası",
            arabicText = "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْهُدَى وَالتُّقَى وَالْعَفَافَ وَالْغِنَى",
            transliteration = "Allâhümme innî es'elüke'l-hüdâ ve't-tukâ ve'l-afâfe ve'l-ğınâ.",
            turkishMeaning = "Allah'ım! Senden hidayet, takva, iffet (haramlardan uzak durma) ve gönül zenginliği isterim.",
            source = "Müslim, Zikir 72",
            authenticityNote = "Sahih Hadis",
            occasionNote = "Hem maddî yeterlilik hem de kanaat ve mânevî zenginlik istemek için okunur."
        ),
        DuaItem(
            id = "dua_rizik_5",
            category = CAT_RIZIK,
            title = "Borç Yükü ve Tembellikten Sığınma",
            arabicText = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْهَمِّ وَالْحَزَنِ، وَالْعَجْزِ وَالْكَسَلِ، وَالْبُخْلِ وَالْجُبْنِ، وَضَلَعِ الدَّيْنِ وَغَلَبَةِ الرِّجَالِ",
            transliteration = "Allâhümme innî eûzü bike mine'l-hemmi ve'l-hazen, ve'l-aczi ve'l-kesel, ve'l-buhli ve'l-cübn, ve dalai'd-deyni ve ğalebeti'r-ricâl.",
            turkishMeaning = "Allah'ım! Üzüntü ve kederden, âcizlik ve tembellikten, cimrilik ve korkaklıktan, borcun ağır yükü altında kalmaktan ve insanların baskısından Sana sığınırım.",
            source = "Buhârî, Deavât 36",
            authenticityNote = "Sahih Hadis",
            occasionNote = "Çalışma azmi, bereket ve borç baskısından kurtuluş niyetiyle sabah-akşam okunur."
        ),

        // --- Yağmur & Rahmet ---
        DuaItem(
            id = "dua_yagmur_1",
            category = CAT_YAGMUR,
            title = "Yağmur İsteme (İstiskâ) Duası",
            arabicText = "اللَّهُمَّ اسْقِنَا غَيْثًا مُغِيثًا مَرِيئًا مَرِيعًا، نَافِعًا غَيْرَ ضَارٍّ، عَاجِلًا غَيْرَ آجِلٍ",
            transliteration = "Allâhümmeskınâ ğaysen muğîsen merîen merîâ, nâfian ğayra dârr, âcilen ğayra âcil.",
            turkishMeaning = "Allah'ım! Bize imdadımıza yetişen, içimizi ferahlatan, toprağı yeşerten, zararlı değil faydalı, gecikmeden hemen gelen bir yağmur nasip eyle.",
            source = "Ebû Dâvûd, İstiskâ 2",
            authenticityNote = "Sahih Hadis",
            occasionNote = "Kuraklık dönemlerinde yağmur duasına (istiskâ) çıkıldığında veya bireysel olarak rahmet isterken okunur."
        ),
        DuaItem(
            id = "dua_yagmur_2",
            category = CAT_YAGMUR,
            title = "Kuraklıkta Rahmet Yağmuru Duası",
            arabicText = "اللَّهُمَّ أَغِثْنَا، اللَّهُمَّ أَغِثْنَا، اللَّهُمَّ أَغِثْنَا",
            transliteration = "Allâhümme eğisnâ, Allâhümme eğisnâ, Allâhümme eğisnâ.",
            turkishMeaning = "Allah'ım! Bize yağmur ver (imdadımıza yetiş). Allah'ım! Bize yağmur ver. Allah'ım! Bize yağmur ver.",
            source = "Buhârî, İstiskâ 7; Ebû Dâvûd, İstiskâ 2",
            authenticityNote = "Sahih Hadis",
            occasionNote = "Hz. Peygamber'in (s.a.v.) Cuma hutbesinde ellerini açarak yaptığı kısa ve öz yağmur duasıdır."
        ),
        DuaItem(
            id = "dua_yagmur_3",
            category = CAT_YAGMUR,
            title = "Yağmur Yağarken Okunan Dua",
            arabicText = "اللَّهُمَّ صَيِّبًا نَافِعًا",
            transliteration = "Allâhümme sayyiben nâfiâ.",
            turkishMeaning = "Allah'ım! Bu yağmuru faydalı ve bereketli kıl.",
            source = "Buhârî, İstiskâ 23",
            authenticityNote = "Sahih Hadis",
            occasionNote = "Yağmur başladığında ve yağarken bereket ve hayır dileğiyle okunur."
        ),
        DuaItem(
            id = "dua_yagmur_4",
            category = CAT_YAGMUR,
            title = "Aşırı Yağış ve Sel Tehlikesinde Dua",
            arabicText = "اللَّهُمَّ حَوَالَيْنَا وَلَا عَلَيْنَا، اللَّهُمَّ عَلَى الْآكَامِ وَالظِّرَابِ، وَبُطُونِ الْأَوْدِيَةِ وَمَنَابِتِ الشَّجَرِ",
            transliteration = "Allâhümme havâleynâ ve lâ aleynâ. Allâhümme ale'l-âkâmi ve'z-zırâbi ve butûni'l-evdiyeti ve menâbiti'ş-şecer.",
            turkishMeaning = "Allah'ım! Üzerimize (zarar verecek şekilde) değil, çevremize yağdır. Allah'ım! Tepelere, dağlara, vadi içlerine ve ağaçların yetiştiği yerlere yağdır.",
            source = "Buhârî, İstiskâ 7",
            authenticityNote = "Sahih Hadis",
            occasionNote = "Şiddetli yağış, fırtına veya sel riski oluştuğunda zarar vermemesi için okunur."
        ),

        // --- Sıkıntı & Huzur ---
        DuaItem(
            id = "dua_sikinti_1",
            category = CAT_SIKINTI,
            title = "Hz. Yûnus'un (a.s.) Sıkıntı Duası",
            arabicText = "لَا إِلَهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ",
            transliteration = "Lâ ilâhe illâ ente sübhâneke innî küntü mine'z-zâlimîn.",
            turkishMeaning = "Senden başka hiçbir ilâh yoktur. Seni tüm noksanlıklardan tenzih ederim. Gerçekten ben nefsine zulmedenlerden oldum.",
            source = "Enbiyâ Suresi, 87. ayet",
            authenticityNote = "Kur'an-ı Kerim",
            occasionNote = "Çaresizlik, darlık ve ağır ruhsal sıkıntı anlarında kalbi ferahlatmak için okunur."
        ),
        DuaItem(
            id = "dua_sikinti_2",
            category = CAT_SIKINTI,
            title = "Büyük Keder Anında Okunan Dua",
            arabicText = "لَا إِلَهَ إِلَّا اللَّهُ الْعَظِيمُ الْحَلِيمُ، لَا إِلَهَ إِلَّا اللَّهُ رَبُّ الْعَرْشِ الْعَظِيمِ، لَا إِلَهَ إِلَّا اللَّهُ رَبُّ السَّمَاوَاتِ وَرَبُّ الْأَرْضِ وَرَبُّ الْعَرْشِ الْكَرِيمِ",
            transliteration = "Lâ ilâhe illallâhu'l-azîmü'l-halîm, lâ ilâhe illallâhu Rabbu'l-arşi'l-azîm, lâ ilâhe illallâhu Rabbu's-semâvâti ve Rabbu'l-ardi ve Rabbu'l-arşi'l-kerîm.",
            turkishMeaning = "Yüce ve Halîm olan Allah'tan başka ilâh yoktur. Yüce Arş'ın Rabbi olan Allah'tan başka ilâh yoktur. Göklerin, yerin ve şerefli Arş'ın Rabbi olan Allah'tan başka ilâh yoktur.",
            source = "Buhârî, Deavât 27; Müslim, Zikir 83",
            authenticityNote = "Sahih Hadis",
            occasionNote = "Üzüntü, bunalım ve ağır bir imtihanla karşılaşıldığında gönül huzuru için okunur."
        ),
        DuaItem(
            id = "dua_sikinti_3",
            category = CAT_SIKINTI,
            title = "Göğüs Genişliği ve İş Kolaylığı Duası",
            arabicText = "رَبِّ اشْرَحْ لِي صَدْرِي وَيَسِّرْ لِي أَمْرِي وَاحْلُلْ عُقْدَةً مِنْ لِسَانِي يَفْقَهُوا قَوْلِي",
            transliteration = "Rabbişrah lî sadrî, ve yessir lî emrî, vahlül ukdeten min lisânî, yefkahû kavlî.",
            turkishMeaning = "Rabbim! Göğsüme genişlik ver, işimi kolaylaştır, dilimden bağı çöz ki sözümü iyi anlasınlar.",
            source = "Tâhâ Suresi, 25–28. ayetler",
            authenticityNote = "Kur'an-ı Kerim",
            occasionNote = "Önemli bir konuşma, görüşme, sınav veya zor bir işe başlamadan önce okunur."
        ),
        DuaItem(
            id = "dua_sikinti_4",
            category = CAT_SIKINTI,
            title = "Korku ve Endişe Anında Tevekkül Duası",
            arabicText = "حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ",
            transliteration = "Hasbünallâhü ve ni'me'l-vekîl.",
            turkishMeaning = "Allah bize yeter; O ne güzel vekildir.",
            source = "Âl-i İmrân Suresi, 173. ayet",
            authenticityNote = "Kur'an-ı Kerim",
            occasionNote = "Korku, tehdit ve gelecek kaygısı duyulduğunda Allah'a güven ve teslimiyet için okunur."
        ),

        // --- İlim & Hidayet ---
        DuaItem(
            id = "dua_ilim_1",
            category = CAT_ILIM,
            title = "İlim Artırma Duası",
            arabicText = "رَبِّ زِدْنِي عِلْمًا",
            transliteration = "Rabbi zidnî ilmâ.",
            turkishMeaning = "Rabbim! Benim ilmimi artır.",
            source = "Tâhâ Suresi, 114. ayet",
            authenticityNote = "Kur'an-ı Kerim",
            occasionNote = "Ders çalışırken, kitap okurken ve araştırma yaparken zihin açıklığı ve anlayış için okunur."
        ),
        DuaItem(
            id = "dua_ilim_2",
            category = CAT_ILIM,
            title = "Hidayet Üzere Sebat Duası",
            arabicText = "رَبَّنَا لَا تُزِغْ قُلُوبَنَا بَعْدَ إِذْ هَدَيْتَنَا وَهَبْ لَنَا مِنْ لَدُنْكَ رَحْمَةً إِنَّكَ أَنْتَ الْوَهَّابُ",
            transliteration = "Rabbenâ lâ tüziğ kulûbenâ ba'de iz hedeytenâ ve heb lenâ min ledünke rahmeh, inneke ente'l-vehhâb.",
            turkishMeaning = "Rabbimiz! Bizi doğru yola ilettikten sonra kalplerimizi eğriltme. Bize tarafından bir rahmet bağışla; şüphesiz Sen çok bağışlayansın.",
            source = "Âl-i İmrân Suresi, 8. ayet",
            authenticityNote = "Kur'an-ı Kerim",
            occasionNote = "İman ve doğruluk üzere kalmak, şüphe ve sapmalardan korunmak için okunur."
        ),
        DuaItem(
            id = "dua_ilim_3",
            category = CAT_ILIM,
            title = "Faydasız İlimden Sığınma Duası",
            arabicText = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنْ عِلْمٍ لَا يَنْفَعُ، وَمِنْ قَلْبٍ لَا يَخْشَعُ، وَمِنْ نَفْسٍ لَا تَشْبَعُ، وَمِنْ دَعْوَةٍ لَا يُسْتَجَابُ لَهَا",
            transliteration = "Allâhümme innî eûzü bike min ilmin lâ yenfa', ve min kalbin lâ yahşa', ve min nefsin lâ teşba', ve min da'vetin lâ yüstecâbü lehâ.",
            turkishMeaning = "Allah'ım! Fayda vermeyen ilimden, ürpermeyen kalpten, doymayan nefisten ve kabul olunmayan duadan Sana sığınırım.",
            source = "Müslim, Zikir 73",
            authenticityNote = "Sahih Hadis",
            occasionNote = "Öğrenilen ilmin hayırlı ve amelî olması niyetiyle okunur."
        ),
        DuaItem(
            id = "dua_ilim_4",
            category = CAT_ILIM,
            title = "Zor İşleri ve Sınavları Kolaylaştırma Duası",
            arabicText = "اللَّهُمَّ لَا سَهْلَ إِلَّا مَا جَعَلْتَهُ سَهْلًا، وَأَنْتَ تَجْعَلُ الْحَزْنَ إِذَا شِئْتَ سَهْلًا",
            transliteration = "Allâhümme lâ sehle illâ mâ cealtehû sehlâ, ve ente tec'alü'l-hazne izâ şi'te sehlâ.",
            turkishMeaning = "Allah'ım! Senin kolay kıldığından başka kolaylık yoktur. Sen dilersen zor olanı da kolay kılarsın.",
            source = "İbn Hibbân, Sahîh 970",
            authenticityNote = "Sahih Hadis",
            occasionNote = "Sınav öncesi, karmaşık meseleler ve çözülmesi güç işler için okunur."
        ),

        // --- Aile & Korunma ---
        DuaItem(
            id = "dua_aile_1",
            category = CAT_AILE,
            title = "Hayırlı Eş ve Evlat Duası",
            arabicText = "رَبَّنَا هَبْ لَنَا مِنْ أَزْوَاجِنَا وَذُرِّيَّاتِنَا قُرَّةَ أَعْيُنٍ وَاجْعَلْنَا لِلْمُتَّقِينَ إِمَامًا",
            transliteration = "Rabbenâ heb lenâ min ezvâcinâ ve zürriyyâtinâ kurrate a'yünin vec'alnâ li'l-müttekîne imâmâ.",
            turkishMeaning = "Rabbimiz! Bize eşlerimizden ve nesillerimizden göz aydınlığı olacak kimseler bağışla ve bizi takva sahiplerine önder kıl.",
            source = "Furkân Suresi, 74. ayet",
            authenticityNote = "Kur'an-ı Kerim",
            occasionNote = "Aile huzuru, hayırlı evlilik ve salih evlat niyetiyle okunur."
        ),
        DuaItem(
            id = "dua_aile_2",
            category = CAT_AILE,
            title = "Anne ve Baba İçin Rahmet Duası",
            arabicText = "رَبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا",
            transliteration = "Rabbirhamhümâ kemâ rabbeyânî sağîrâ.",
            turkishMeaning = "Rabbim! Küçükken beni sevgiyle büyütüp yetiştirdikleri gibi Sen de onlara merhamet eyle.",
            source = "İsrâ Suresi, 24. ayet",
            authenticityNote = "Kur'an-ı Kerim",
            occasionNote = "Hayatta olan veya vefat etmiş anne ve baba için her vakit okunur."
        ),
        DuaItem(
            id = "dua_aile_3",
            category = CAT_AILE,
            title = "Nazar ve Kötülüklerden Korunma Duası",
            arabicText = "أُعِيذُكُمَا بِكَلِمَاتِ اللَّهِ التَّامَّةِ مِنْ كُلِّ شَيْطَانٍ وَهَامَّةٍ، وَمِنْ كُلِّ عَيْنٍ لَامَّةٍ",
            transliteration = "Uîzükümâ bikelimâtillâhi't-tâmmeti min külli şeytânin ve hâmmeh, ve min külli aynin lâmmeh.",
            turkishMeaning = "Sizi her türlü şeytandan, zararlı canlılardan ve her kötü gözden (nazardan) Allah'ın eksiksiz kelimelerine sığındırırım.",
            source = "Buhârî, Ehâdîsü'l-Enbiyâ 10",
            authenticityNote = "Sahih Hadis",
            occasionNote = "Hz. Peygamber'in torunları için okuduğu dua; tek kişi için 'uîzüke' şeklinde de okunabilir."
        ),
        DuaItem(
            id = "dua_aile_4",
            category = CAT_AILE,
            title = "Evden Çıkarken Korunma Duası",
            arabicText = "بِسْمِ اللَّهِ تَوَكَّلْتُ عَلَى اللَّهِ، وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
            transliteration = "Bismillâh tevekkeltü alallâh, ve lâ havle ve lâ kuvvete illâ billâh.",
            turkishMeaning = "Allah'ın adıyla, Allah'a tevekkül ettim. Güç ve kuvvet ancak Allah'ın yardımıyladır.",
            source = "Ebû Dâvûd, Edeb 103; Tirmizî, Deavât 34",
            authenticityNote = "Sahih Hadis",
            occasionNote = "Evden çıkarken gün boyu korunma ve doğru yola iletilme niyetiyle okunur."
        ),

        // --- Tövbe & Bağışlanma ---
        DuaItem(
            id = "dua_tovbe_1",
            category = CAT_TOVBE,
            title = "Seyyidü'l-İstiğfâr (İstiğfarların Efendisi)",
            arabicText = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي، فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            transliteration = "Allâhümme ente Rabbî lâ ilâhe illâ ent. Halaktenî ve ene abdüke ve ene alâ ahdike ve va'dike me'steta'tü. Eûzü bike min şerri mâ sana'tü. Ebû'ü leke bini'metike aleyye ve ebû'ü bizenbî, fağfir lî feinnehû lâ yağfiru'z-zünûbe illâ ent.",
            turkishMeaning = "Allah'ım! Sen benim Rabbimsin, Senden başka ilâh yoktur. Beni Sen yarattın ve ben Senin kulunum. Gücüm yettiğince Sana verdiğim söz ve ahit üzereyim. Yaptıklarımın şerrinden Sana sığınırım. Üzerimdeki nimetlerini itiraf ediyorum, günahlarımı da itiraf ediyorum. Beni bağışla; şüphesiz günahları Senden başka bağışlayacak yoktur.",
            source = "Buhârî, Deavât 2",
            authenticityNote = "Sahih Hadis",
            occasionNote = "Sabah ve akşam samimiyetle inanarak okunması tavsiye edilen en faziletli tövbe duasıdır."
        ),
        DuaItem(
            id = "dua_tovbe_2",
            category = CAT_TOVBE,
            title = "Hz. Âdem'in (a.s.) Tövbe Duası",
            arabicText = "رَبَّنَا ظَلَمْنَا أَنْفُسَنَا وَإِنْ لَمْ تَغْفِرْ لَنَا وَتَرْحَمْنَا لَنَكُونَنَّ مِنَ الْخَاسِرِينَ",
            transliteration = "Rabbenâ zalemnâ enfüsenâ ve in lem tağfir lenâ ve terhamnâ lenekûnenne mine'l-hâsirîn.",
            turkishMeaning = "Rabbimiz! Biz kendimize zulmettik. Eğer bizi bağışlamaz ve bize merhamet etmezsen muhakkak hüsrana uğrayanlardan oluruz.",
            source = "A'râf Suresi, 23. ayet",
            authenticityNote = "Kur'an-ı Kerim",
            occasionNote = "Hata ve günah fark edildiğinde samimi pişmanlık ve af dileğiyle okunur."
        ),
        DuaItem(
            id = "dua_tovbe_3",
            category = CAT_TOVBE,
            title = "Ailece ve Tüm Müminler İçin Mağfiret",
            arabicText = "رَبَّنَا اغْفِرْ لِي وَلِوَالِدَيَّ وَلِلْمُؤْمِنِينَ يَوْمَ يَقُومُ الْحِسَابُ",
            transliteration = "Rabbenağfir lî ve livâlideyye ve li'l-mü'minîne yevme yekûmü'l-hisâb.",
            turkishMeaning = "Rabbimiz! Hesap görüleceği gün beni, anne babamı ve bütün müminleri bağışla.",
            source = "İbrâhîm Suresi, 41. ayet",
            authenticityNote = "Kur'an-ı Kerim",
            occasionNote = "Namazların son oturuşunda ve genel bağışlanma dualarında sıkça okunur."
        ),
        DuaItem(
            id = "dua_tovbe_4",
            category = CAT_TOVBE,
            title = "Affedilme ve Kadir Gecesi Duası",
            arabicText = "اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي",
            transliteration = "Allâhümme inneke afüvvün tuhibbü'l-afve fa'fu annî.",
            turkishMeaning = "Allah'ım! Şüphesiz Sen çok affedicisin, affetmeyi seversin; beni de affet.",
            source = "Tirmizî, Deavât 84",
            authenticityNote = "Sahih Hadis",
            occasionNote = "Özellikle Kadir Gecesi'nde ve affedilme umuduyla her gece okunması tavsiye edilmiştir."
        ),

        // --- Sabah & Akşam ---
        DuaItem(
            id = "dua_sabah_1",
            category = CAT_SABAH,
            title = "Her Türlü Zarardan Korunma Duası",
            arabicText = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            transliteration = "Bismillâhillezî lâ yedurru measmihî şey'ün fi'l-ardi ve lâ fi's-semâi ve hüve's-semîu'l-alîm.",
            turkishMeaning = "O Allah'ın adıyla ki, O'nun adıyla birlikte ne yerde ne de gökte hiçbir şey zarar verebilir. O, her şeyi işiten ve bilendir.",
            source = "Ebû Dâvûd, Edeb 101; Tirmizî, Deavât 13",
            authenticityNote = "Sahih Hadis",
            occasionNote = "Sabah ve akşam üçer defa her türlü kaza, bela ve görünmez zarardan korunmak için okunur."
        ),
        DuaItem(
            id = "dua_sabah_2",
            category = CAT_SABAH,
            title = "Dünya ve Ahirette Afiyet Duası",
            arabicText = "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْعَفْوَ وَالْعَافِيَةَ فِي الدُّنْيَا وَالْآخِرَةِ",
            transliteration = "Allâhümme innî es'elüke'l-afve ve'l-âfiyete fi'd-dünyâ ve'l-âhirah.",
            turkishMeaning = "Allah'ım! Senden dünya ve ahirette af ve afiyet (sağlık, huzur ve esenlik) dilerim.",
            source = "Ebû Dâvûd, Edeb 101",
            authenticityNote = "Sahih Hadis",
            occasionNote = "Sabah-akşam zikirlerinde ve namaz sonrası düzenli olarak okunur."
        ),
        DuaItem(
            id = "dua_sabah_3",
            category = CAT_SABAH,
            title = "Uyanınca Okunan Şükür Duası",
            arabicText = "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ",
            transliteration = "Elhamdülillâhillezî ahyânâ ba'de mâ emâtenâ ve ileyhi'n-nüşûr.",
            turkishMeaning = "Bizi öldürdükten (uyuttuktan) sonra dirilten Allah'a hamdolsun; dönüş de ancak O'nadır.",
            source = "Buhârî, Deavât 7",
            authenticityNote = "Sahih Hadis",
            occasionNote = "Sabah uykudan uyanıldığında yeni bir günün şükrü olarak okunur."
        ),
        DuaItem(
            id = "dua_sabah_4",
            category = CAT_SABAH,
            title = "Yatmadan Önce Okunan Dua",
            arabicText = "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا",
            transliteration = "Bismike Allâhümme emûtü ve ahyâ.",
            turkishMeaning = "Allah'ım! Senin adınla ölürüm (uyurum) ve Senin adınla dirilirim (uyanırım).",
            source = "Buhârî, Deavât 7",
            authenticityNote = "Sahih Hadis",
            occasionNote = "Gece uyumak üzere yatağa girildiğinde huzurlu bir uyku için okunur."
        ),

        // --- Yolculuk & Günlük ---
        DuaItem(
            id = "dua_gunluk_1",
            category = CAT_GUNLUK,
            title = "Dünya ve Ahiret İyiliği (Rabbenâ Âtinâ)",
            arabicText = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            transliteration = "Rabbenâ âtinâ fi'd-dünyâ haseneten ve fi'l-âhirati haseneten ve kınâ azâbe'n-nâr.",
            turkishMeaning = "Rabbimiz! Bize dünyada da iyilik ver, ahirette de iyilik ver ve bizi ateş azabından koru.",
            source = "Bakara Suresi, 201. ayet",
            authenticityNote = "Kur'an-ı Kerim",
            occasionNote = "Hz. Peygamber'in (s.a.v.) en sık okuduğu kapsamlı hayır ve esenlik duasıdır."
        ),
        DuaItem(
            id = "dua_gunluk_2",
            category = CAT_GUNLUK,
            title = "Yolculuk ve Taşıta Binme Duası",
            arabicText = "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ، وَإِنَّا إِلَى رَبِّنَا لَمُنْقَلِبُونَ",
            transliteration = "Sübhânellezî sehhara lenâ hâzâ ve mâ künnâ lehû mukrinîn, ve innâ ilâ Rabbinâ lemünkalibûn.",
            turkishMeaning = "Bunu bizim hizmetimize veren Allah her türlü eksiklikten münezzehtir. Yoksa biz buna güç yetiremezdik. Şüphesiz biz Rabbimize döneceğiz.",
            source = "Zuhruf Suresi, 13–14. ayetler; Müslim, Hac 425",
            authenticityNote = "Kur'an-ı Kerim & Sahih Hadis",
            occasionNote = "Araca binildiğinde ve güvenli bir yolculuk dileğiyle sefere çıkarken okunur."
        ),
        DuaItem(
            id = "dua_gunluk_3",
            category = CAT_GUNLUK,
            title = "Yemekten Sonra Şükür Duası",
            arabicText = "الْحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنِي هَذَا وَرَزَقَنِيهِ مِنْ غَيْرِ حَوْلٍ مِنِّي وَلَا قُوَّةٍ",
            transliteration = "Elhamdülillâhillezî et'amenî hâzâ ve razakanîhi min ğayri havlin minnî ve lâ kuvveh.",
            turkishMeaning = "Bana hiçbir gücüm ve kuvvetim olmaksızın bu yemeği yediren ve rızık olarak veren Allah'a hamdolsun.",
            source = "Ebû Dâvûd, Et'ime 52; Tirmizî, Deavât 55",
            authenticityNote = "Hasen Hadis",
            occasionNote = "Yemek bitiminde nimete şükür ve hamd etmek için okunur."
        ),
        DuaItem(
            id = "dua_gunluk_4",
            category = CAT_GUNLUK,
            title = "Nimetlere Şükür Duası",
            arabicText = "رَبِّ أَوْزِعْنِي أَنْ أَشْكُرَ نِعْمَتَكَ الَّتِي أَنْعَمْتَ عَلَيَّ وَعَلَى وَالِدَيَّ وَأَنْ أَعْمَلَ صَالِحًا تَرْضَاهُ",
            transliteration = "Rabbi evzi'nî en eşküra ni'metekelletî en'amte aleyye ve alâ vâlideyye ve en a'mele sâlihan terdâh.",
            turkishMeaning = "Rabbim! Bana ve anne babama verdiğin nimetlere şükretmemi ve razı olacağın salih ameller işlememi bana nasip eyle.",
            source = "Neml Suresi, 19. ayet",
            authenticityNote = "Kur'an-ı Kerim",
            occasionNote = "Bir güzellik, başarı veya hayırlı haber alındığında şükür niyetiyle okunur."
        )
    )

    fun getById(id: String): DuaItem? = allDuas.firstOrNull { it.id == id }
}
