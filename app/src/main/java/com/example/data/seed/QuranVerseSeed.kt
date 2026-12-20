package com.example.data.seed

import com.example.data.local.DailyVerseEntity
import com.example.data.local.VerseEntity

object QuranVerseSeed {
    private const val SRC_DIYANET = "Diyanet İşleri Başkanlığı Meali"
    private const val SRC_ELMALILI = "Elmalılı Hamdi Yazır (Sadeleştirilmiş)"

    val verses: List<VerseEntity> = listOf(
        // 1 - Fâtiha (complete)
        VerseEntity(
            id = "1:1", surahNumber = 1, ayahNumber = 1, surahNameTr = "Fâtiha",
            arabicText = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّح۪يمِ",
            mealDiyanet = "Rahmân ve Rahîm olan Allah'ın adıyla.",
            mealAlternatif = "Esirgeyen ve bağışlayan Allah'ın adıyla.",
            translationSource = SRC_DIYANET, altTranslationSource = SRC_ELMALILI,
            juz = 1, page = 1, topicTags = "fatiha,besmele,rahmet,baslangic,namaz"
        ),
        VerseEntity(
            id = "1:2", surahNumber = 1, ayahNumber = 2, surahNameTr = "Fâtiha",
            arabicText = "اَلْحَمْدُ لِلّٰهِ رَبِّ الْعَالَم۪ينَ",
            mealDiyanet = "Hamd, âlemlerin Rabbi Allah'a mahsustur.",
            mealAlternatif = "Hamd, bütün âlemlerin Rabbi olan Allah'a özgüdür.",
            translationSource = SRC_DIYANET, altTranslationSource = SRC_ELMALILI,
            juz = 1, page = 1, topicTags = "fatiha,hamd,sukur,namaz"
        ),
        VerseEntity(
            id = "1:3", surahNumber = 1, ayahNumber = 3, surahNameTr = "Fâtiha",
            arabicText = "الرَّحْمٰنِ الرَّح۪يمِۙ",
            mealDiyanet = "O, Rahmân'dır, Rahîm'dir.",
            mealAlternatif = "O, çok esirgeyici ve çok bağışlayıcıdır.",
            translationSource = SRC_DIYANET, altTranslationSource = SRC_ELMALILI,
            juz = 1, page = 1, topicTags = "fatiha,rahmet,namaz"
        ),
        VerseEntity(
            id = "1:4", surahNumber = 1, ayahNumber = 4, surahNameTr = "Fâtiha",
            arabicText = "مَالِكِ يَوْمِ الدّ۪ينِۜ",
            mealDiyanet = "Din (hesap ve ceza) gününün sahibidir.",
            mealAlternatif = "Ceza ve hesap gününün mâlikidir.",
            translationSource = SRC_DIYANET, altTranslationSource = SRC_ELMALILI,
            juz = 1, page = 1, topicTags = "fatiha,ahiret,hesap,namaz"
        ),
        VerseEntity(
            id = "1:5", surahNumber = 1, ayahNumber = 5, surahNameTr = "Fâtiha",
            arabicText = "اِيَّاكَ نَعْبُدُ وَاِيَّاكَ نَسْتَع۪ينُ",
            mealDiyanet = "Yalnız sana ibadet ederiz ve yalnız senden yardım dileriz.",
            mealAlternatif = "Ancak sana kulluk eder ve ancak senden yardım isteriz.",
            translationSource = SRC_DIYANET, altTranslationSource = SRC_ELMALILI,
            juz = 1, page = 1, topicTags = "fatiha,ibadet,dua,tevhid,namaz"
        ),
        VerseEntity(
            id = "1:6", surahNumber = 1, ayahNumber = 6, surahNameTr = "Fâtiha",
            arabicText = "اِهْدِنَا الصِّرَاطَ الْمُسْتَق۪يمَ",
            mealDiyanet = "Bizi doğru yola ilet.",
            mealAlternatif = "Bizi dosdoğru yola eriştir.",
            translationSource = SRC_DIYANET, altTranslationSource = SRC_ELMALILI,
            juz = 1, page = 1, topicTags = "fatiha,hidayet,dua,namaz"
        ),
        VerseEntity(
            id = "1:7", surahNumber = 1, ayahNumber = 7, surahNameTr = "Fâtiha",
            arabicText = "صِرَاطَ الَّذ۪ينَ اَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّٓالّ۪ينَ",
            mealDiyanet = "Kendilerine nimet verdiklerinin yoluna; gazaba uğrayanların ve sapıtanların yoluna değil.",
            mealAlternatif = "Kendilerine nimet verdiğin kimselerin yoluna; gazaba uğramışların ve sapmışlarınkine değil.",
            translationSource = SRC_DIYANET, altTranslationSource = SRC_ELMALILI,
            juz = 1, page = 1, topicTags = "fatiha,hidayet,dua,namaz"
        ),
        // 2 - Bakara (key verified verses)
        VerseEntity(
            id = "2:43", surahNumber = 2, ayahNumber = 43, surahNameTr = "Bakara",
            arabicText = "وَاَق۪يمُوا الصَّلٰوةَ وَاٰتُوا الزَّكٰوةَ وَارْكَعُوا مَعَ الرَّاكِع۪ينَ",
            mealDiyanet = "Namazı kılın, zekâtı verin, rükû edenlerle birlikte rükû edin.",
            mealAlternatif = "Namazı dosdoğru kılın, zekâtı verin ve rükû edenlerle beraber eğilin.",
            translationSource = SRC_DIYANET, altTranslationSource = SRC_ELMALILI,
            juz = 1, page = 7, topicTags = "namaz,zekat,ibadet,cemaat,farz"
        ),
        VerseEntity(
            id = "2:153", surahNumber = 2, ayahNumber = 153, surahNameTr = "Bakara",
            arabicText = "يَٓا اَيُّهَا الَّذ۪ينَ اٰمَنُوا اسْتَع۪ينُوا بِالصَّبْرِ وَالصَّلٰوةِ اِنَّ اللّٰهَ مَعَ الصَّابِر۪ينَ",
            mealDiyanet = "Ey iman edenler! Sabır ve namazla Allah'tan yardım dileyin. Şüphesiz Allah sabredenlerle beraberdir.",
            mealAlternatif = "Ey inananlar! Sabır ve namaz ile yardım isteyin. Allah elbette sabredenlerle birliktedir.",
            translationSource = SRC_DIYANET, altTranslationSource = SRC_ELMALILI,
            juz = 2, page = 23, topicTags = "sabir,namaz,yardim,dua,iman"
        ),
        VerseEntity(
            id = "2:183", surahNumber = 2, ayahNumber = 183, surahNameTr = "Bakara",
            arabicText = "يَٓا اَيُّهَا الَّذ۪ينَ اٰمَنُوا كُتِبَ عَلَيْكُمُ الصِّيَامُ كَمَا كُتِبَ عَلَى الَّذ۪ينَ مِنْ قَبْلِكُمْ لَعَلَّكُمْ تَتَّقُونَ",
            mealDiyanet = "Ey iman edenler! Allah'a karşı gelmekten sakınmanız için oruç, sizden öncekilere farz kılındığı gibi size de farz kılındı.",
            mealAlternatif = "Ey iman edenler! Sakınıp korunmanız için oruç sizden öncekilere yazıldığı gibi size de farz yazıldı.",
            translationSource = SRC_DIYANET, altTranslationSource = SRC_ELMALILI,
            juz = 2, page = 28, topicTags = "oruc,ramazan,takva,ibadet,farz"
        ),
        VerseEntity(
            id = "2:186", surahNumber = 2, ayahNumber = 186, surahNameTr = "Bakara",
            arabicText = "وَاِذَا سَاَلَكَ عِبَاد۪ي عَنّ۪ي فَاِنّ۪ي قَر۪يبٌۜ اُج۪يبُ دَعْوَةَ الدَّاعِ اِذَا دَعَانِ",
            mealDiyanet = "Kullarım sana beni sorduğunda bilsinler ki ben şüphesiz yakınım. Bana dua ettiğinde dua edenin duasına icabet ederim.",
            mealAlternatif = "Kullarım beni sana sorarlarsa, muhakkak ben onlara yakınım; bana dua edince dua edenin çağrısına karşılık veririm.",
            translationSource = SRC_DIYANET, altTranslationSource = SRC_ELMALILI,
            juz = 2, page = 29, topicTags = "dua,yakinlik,tevekkul,oruc,ramazan"
        ),
        VerseEntity(
            id = "2:255", surahNumber = 2, ayahNumber = 255, surahNameTr = "Bakara",
            arabicText = "اَللّٰهُ لَٓا اِلٰهَ اِلَّا هُوَۚ اَلْحَيُّ الْقَيُّومُۚ لَا تَاْخُذُهُ سِنَةٌ وَلَا نَوْمٌ",
            mealDiyanet = "Allah, kendisinden başka hiçbir ilah olmayandır. Diridir, kayyumdur. O'nu ne bir uyuklama tutabilir, ne de bir uyku.",
            mealAlternatif = "Allah O'ndan başka ilah olmayan, daima diri ve her şeyi ayakta tutandır. O'nu ne uyuklama ne de uyku tutar.",
            translationSource = SRC_DIYANET, altTranslationSource = SRC_ELMALILI,
            juz = 3, page = 42, topicTags = "ayetel kursi,tevhid,iman,zikir,korunma"
        ),
        VerseEntity(
            id = "2:275", surahNumber = 2, ayahNumber = 275, surahNameTr = "Bakara",
            arabicText = "وَاَحَلَّ اللّٰهُ الْبَيْعَ وَحَرَّمَ الرِّبٰوا",
            mealDiyanet = "Oysa Allah alışverişi helal, faizi haram kılmıştır.",
            mealAlternatif = "Allah alım satımı helal, ribâyı (faizi) ise haram kılmıştır.",
            translationSource = SRC_DIYANET, altTranslationSource = SRC_ELMALILI,
            juz = 3, page = 47, topicTags = "faiz,riba,ticaret,alisveris,helal,haram,ekonomi"
        ),
        VerseEntity(
            id = "2:278", surahNumber = 2, ayahNumber = 278, surahNameTr = "Bakara",
            arabicText = "يَٓا اَيُّهَا الَّذ۪ينَ اٰمَنُوا اتَّقُوا اللّٰهَ وَذَرُوا مَا بَقِيَ مِنَ الرِّبٰوا اِنْ كُنْتُمْ مُؤْمِن۪ينَ",
            mealDiyanet = "Ey iman edenler! Allah'a karşı gelmekten sakının ve eğer gerçekten iman etmiş kimseler iseniz, faizden kalanı bırakın.",
            mealAlternatif = "Ey iman edenler! Allah'tan korkun ve eğer müminseniz ribâdan geri kalanı terk edin.",
            translationSource = SRC_DIYANET, altTranslationSource = SRC_ELMALILI,
            juz = 3, page = 47, topicTags = "faiz,riba,ticaret,haram,takva"
        ),
        VerseEntity(
            id = "2:286", surahNumber = 2, ayahNumber = 286, surahNameTr = "Bakara",
            arabicText = "لَا يُكَلِّفُ اللّٰهُ نَفْسًا اِلَّا وُسْعَهَا",
            mealDiyanet = "Allah, bir kimseyi ancak gücünün yettiği şeyle yükümlü kılar.",
            mealAlternatif = "Allah hiç kimseye gücünün yeteceğinden başkasını yüklemez.",
            translationSource = SRC_DIYANET, altTranslationSource = SRC_ELMALILI,
            juz = 3, page = 49, topicTags = "kolaylik,merhamet,sorumluluk,dua,amenerrasulu"
        ),
        // 3 - Âl-i İmrân
        VerseEntity(
            id = "3:130", surahNumber = 3, ayahNumber = 130, surahNameTr = "Âl-i İmrân",
            arabicText = "يَٓا اَيُّهَا الَّذ۪ينَ اٰمَنُوا لَا تَاْكُلُوا الرِّبٰٓوا اَضْعَافًا مُضَاعَفَةً وَاتَّقُوا اللّٰهَ لَعَلَّكُمْ تُفْلِحُونَ",
            mealDiyanet = "Ey iman edenler! Kat kat artırılmış olarak faiz yemeyin. Allah'a karşı gelmekten sakının ki kurtuluşa eresiniz.",
            mealAlternatif = "Ey inananlar! Kat kat faiz yemeyin; kurtuluşa ermeniz için Allah'tan sakının.",
            translationSource = SRC_DIYANET, altTranslationSource = SRC_ELMALILI,
            juz = 4, page = 66, topicTags = "faiz,riba,ticaret,haram,kurtulus"
        ),
        VerseEntity(
            id = "3:159", surahNumber = 3, ayahNumber = 159, surahNameTr = "Âl-i İmrân",
            arabicText = "فَاِذَا عَزَمْتَ فَتَوَكَّلْ عَلَى اللّٰهِۜ اِنَّ اللّٰهَ يُحِبُّ الْمُتَوَكِّل۪ينَ",
            mealDiyanet = "Bir kere de karar verip azmettin mi, artık Allah'a tevekkül et. Şüphesiz Allah tevekkül edenleri sever.",
            mealAlternatif = "Artık kararını verdiğin zaman Allah'a güvenip dayan; çünkü Allah kendisine güvenenleri sever.",
            translationSource = SRC_DIYANET, altTranslationSource = SRC_ELMALILI,
            juz = 4, page = 71, topicTags = "tevekkul,karar,istisare,ahlak,guven"
        ),
        // 4 - Nisâ
        VerseEntity(
            id = "4:103", surahNumber = 4, ayahNumber = 103, surahNameTr = "Nisâ",
            arabicText = "اِنَّ الصَّلٰوةَ كَانَتْ عَلَى الْمُؤْمِن۪ينَ كِتَابًا مَوْقُوتًا",
            mealDiyanet = "Şüphesiz namaz, müminler üzerine vakitleri belirlenmiş bir farzdır.",
            mealAlternatif = "Muhakkak ki namaz, müminlere vakitli olarak farz kılınmıştır.",
            translationSource = SRC_DIYANET, altTranslationSource = SRC_ELMALILI,
            juz = 5, page = 95, topicTags = "namaz,vakit,farz,ibadet"
        ),
        VerseEntity(
            id = "4:119", surahNumber = 4, ayahNumber = 119, surahNameTr = "Nisâ",
            arabicText = "وَلَاٰمُرَنَّهُمْ فَلَيُغَيِّرُنَّ خَلْقَ اللّٰهِ",
            mealDiyanet = "Ve onlara mutlaka emredeceğim de Allah'ın yaratışını değiştirecekler.",
            mealAlternatif = "Onlara emredeceğim, mutlaka Allah'ın yarattığını değiştirecekler.",
            translationSource = SRC_DIYANET, altTranslationSource = SRC_ELMALILI,
            juz = 5, page = 97, topicTags = "dovme,fitrat,yaratilis,helal,haram,estetik"
        ),
        // 13 - Ra'd
        VerseEntity(
            id = "13:28", surahNumber = 13, ayahNumber = 28, surahNameTr = "Ra'd",
            arabicText = "اَلَا بِذِكْرِ اللّٰهِ تَطْمَئِنُّ الْقُلُوبُ",
            mealDiyanet = "Bilesiniz ki kalpler ancak Allah'ı anmakla huzur bulur.",
            mealAlternatif = "İyi bilin ki gönüller yalnızca Allah'ın zikriyle dinginliğe kavuşur.",
            translationSource = SRC_DIYANET, altTranslationSource = SRC_ELMALILI,
            juz = 13, page = 252, topicTags = "zikir,huzur,kalp,dua,iman"
        ),
        // 16 - Nahl
        VerseEntity(
            id = "16:90", surahNumber = 16, ayahNumber = 90, surahNameTr = "Nahl",
            arabicText = "اِنَّ اللّٰهَ يَاْمُرُ بِالْعَدْلِ وَالْاِحْسَانِ وَا۪يتَٓائِ ذِي الْقُرْبٰى",
            mealDiyanet = "Şüphesiz Allah, adaleti, iyilik yapmayı, yakınlara yardım etmeyi emreder.",
            mealAlternatif = "Muhakkak ki Allah adaleti, ihsanı ve akrabaya vermeyi emreder.",
            translationSource = SRC_DIYANET, altTranslationSource = SRC_ELMALILI,
            juz = 14, page = 277, topicTags = "adalet,ihsan,ahlak,aile,iyilik"
        ),
        // 17 - İsrâ
        VerseEntity(
            id = "17:23", surahNumber = 17, ayahNumber = 23, surahNameTr = "İsrâ",
            arabicText = "وَقَضٰى رَبُّكَ اَلَّا تَعْبُدُٓوا اِلَّٓا اِيَّاهُ وَبِالْوَالِدَيْنِ اِحْسَانًا",
            mealDiyanet = "Rabbin, sadece kendisine kulluk etmenizi ve anne babanıza iyi davranmanızı emretti.",
            mealAlternatif = "Rabbin kendisinden başkasına kulluk etmemenizi ve ana babaya iyilikte bulunmanızı hükmetti.",
            translationSource = SRC_DIYANET, altTranslationSource = SRC_ELMALILI,
            juz = 15, page = 284, topicTags = "anne,baba,aile,ahlak,tevhid"
        ),
        // 29 - Ankebût
        VerseEntity(
            id = "29:45", surahNumber = 29, ayahNumber = 45, surahNameTr = "Ankebût",
            arabicText = "اِنَّ الصَّلٰوةَ تَنْهٰى عَنِ الْفَحْشَٓاءِ وَالْمُنْكَرِ",
            mealDiyanet = "Şüphesiz namaz, hayâsızlıktan ve kötülükten alıkoyar.",
            mealAlternatif = "Muhakkak ki namaz, insanı edepsizlikten ve her türlü kötülükten men eder.",
            translationSource = SRC_DIYANET, altTranslationSource = SRC_ELMALILI,
            juz = 20, page = 401, topicTags = "namaz,ibadet,ahlak,kotuluk,hikmet"
        ),
        // 30 - Rûm
        VerseEntity(
            id = "30:39", surahNumber = 30, ayahNumber = 39, surahNameTr = "Rûm",
            arabicText = "وَمَٓا اٰتَيْتُمْ مِنْ رِبًا لِيَرْبُوَا۬ ف۪ٓي اَمْوَالِ النَّاسِ فَلَا يَرْبُوا عِنْدَ اللّٰهِ",
            mealDiyanet = "İnsanların mallarında artış olsun diye verdiğiniz herhangi bir faiz, Allah katında artmaz.",
            mealAlternatif = "İnsanların malları içinde artsın diye faizle verdiğiniz şey Allah katında bereketlenmez.",
            translationSource = SRC_DIYANET, altTranslationSource = SRC_ELMALILI,
            juz = 21, page = 408, topicTags = "faiz,riba,zekat,bereket,ticaret"
        ),
        // 39 - Zümer
        VerseEntity(
            id = "39:53", surahNumber = 39, ayahNumber = 53, surahNameTr = "Zümer",
            arabicText = "لَا تَقْنَطُوا مِنْ رَحْمَةِ اللّٰهِۜ اِنَّ اللّٰهَ يَغْفِرُ الذُّنُوبَ جَم۪يعًا",
            mealDiyanet = "Allah'ın rahmetinden ümit kesmeyin! Şüphesiz Allah bütün günahları bağışlar.",
            mealAlternatif = "Allah'ın rahmetinden ümidinizi kesmeyin; çünkü Allah bütün günahları affeder.",
            translationSource = SRC_DIYANET, altTranslationSource = SRC_ELMALILI,
            juz = 24, page = 464, topicTags = "rahmet,tovbe,bagislanma,umit,gunah,dovme"
        ),
        // 49 - Hucurât
        VerseEntity(
            id = "49:12", surahNumber = 49, ayahNumber = 12, surahNameTr = "Hucurât",
            arabicText = "يَٓا اَيُّهَا الَّذ۪ينَ اٰمَنُوا اجْتَنِبُوا كَث۪يرًا مِنَ الظَّنِّ اِنَّ بَعْضَ الظَّنِّ اِثْمٌ",
            mealDiyanet = "Ey iman edenler! Zannın birçoğundan sakının. Çünkü zannın bir kısmı günahtır.",
            mealAlternatif = "Ey iman edenler! Zannın çoğundan kaçının; zira zannın bir kısmı günahtır.",
            translationSource = SRC_DIYANET, altTranslationSource = SRC_ELMALILI,
            juz = 26, page = 517, topicTags = "zan,giybet,ahlak,kardeslik,toplum"
        ),
        // 94 - İnşirâh
        VerseEntity(
            id = "94:5", surahNumber = 94, ayahNumber = 5, surahNameTr = "İnşirâh",
            arabicText = "فَاِنَّ مَعَ الْعُسْرِ يُسْرًا",
            mealDiyanet = "Şüphesiz, zorlukla beraber bir kolaylık vardır.",
            mealAlternatif = "Demek ki zorlukla beraber mutlaka bir kolaylık vardır.",
            translationSource = SRC_DIYANET, altTranslationSource = SRC_ELMALILI,
            juz = 30, page = 596, topicTags = "zorluk,kolaylik,sabir,umit,insirah"
        ),
        VerseEntity(
            id = "94:6", surahNumber = 94, ayahNumber = 6, surahNameTr = "İnşirâh",
            arabicText = "اِنَّ مَعَ الْعُسْرِ يُسْرًا",
            mealDiyanet = "Gerçekten, zorlukla beraber bir kolaylık vardır.",
            mealAlternatif = "Elbette güçlükle birlikte bir kolaylık vardır.",
            translationSource = SRC_DIYANET, altTranslationSource = SRC_ELMALILI,
            juz = 30, page = 596, topicTags = "zorluk,kolaylik,sabir,umit,insirah"
        ),
        // 103 - Asr
        VerseEntity(
            id = "103:1", surahNumber = 103, ayahNumber = 1, surahNameTr = "Asr",
            arabicText = "وَالْعَصْرِۙ",
            mealDiyanet = "Asra (zamana) yemin olsun ki,",
            mealAlternatif = "Andolsun zamana ki,",
            translationSource = SRC_DIYANET, altTranslationSource = SRC_ELMALILI,
            juz = 30, page = 601, topicTags = "zaman,asr,iman,amel,ahlak"
        ),
        VerseEntity(
            id = "103:2", surahNumber = 103, ayahNumber = 2, surahNameTr = "Asr",
            arabicText = "اِنَّ الْاِنْسَانَ لَف۪ي خُسْرٍۙ",
            mealDiyanet = "İnsan gerçekten ziyan içindedir.",
            mealAlternatif = "Muhakkak insan hüsran içindedir.",
            translationSource = SRC_DIYANET, altTranslationSource = SRC_ELMALILI,
            juz = 30, page = 601, topicTags = "zaman,asr,iman,ahiret"
        ),
        VerseEntity(
            id = "103:3", surahNumber = 103, ayahNumber = 3, surahNameTr = "Asr",
            arabicText = "اِلَّا الَّذ۪ينَ اٰمَنُوا وَعَمِلُوا الصَّالِحَاتِ وَتَوَاصَوْا بِالْحَقِّ وَتَوَاصَوْا بِالصَّبْرِ",
            mealDiyanet = "Bundan ancak iman edip salih ameller işleyenler, birbirlerine hakkı tavsiye edenler ve sabrı tavsiye edenler müstesnadır.",
            mealAlternatif = "Ancak iman edip iyi işler yapanlar, birbirine hakkı ve sabrı tavsiye edenler bunun dışındadır.",
            translationSource = SRC_DIYANET, altTranslationSource = SRC_ELMALILI,
            juz = 30, page = 601, topicTags = "iman,salih amel,hak,sabir,asr,ahlak"
        ),
        // 112 - İhlâs
        VerseEntity(
            id = "112:1", surahNumber = 112, ayahNumber = 1, surahNameTr = "İhlâs",
            arabicText = "قُلْ هُوَ اللّٰهُ اَحَدٌۚ",
            mealDiyanet = "De ki: O, Allah'tır, bir tektir.",
            mealAlternatif = "De ki: O Allah tektir.",
            translationSource = SRC_DIYANET, altTranslationSource = SRC_ELMALILI,
            juz = 30, page = 604, topicTags = "tevhid,ihlas,iman,allah"
        ),
        VerseEntity(
            id = "112:2", surahNumber = 112, ayahNumber = 2, surahNameTr = "İhlâs",
            arabicText = "اَللّٰهُ الصَّمَدُۚ",
            mealDiyanet = "Allah Samed'dir (her şey O'na muhtaçtır, O hiçbir şeye muhtaç değildir).",
            mealAlternatif = "Allah her şeyin kendisine muhtaç olduğu, kendisi hiçbir şeye muhtaç olmayandır.",
            translationSource = SRC_DIYANET, altTranslationSource = SRC_ELMALILI,
            juz = 30, page = 604, topicTags = "tevhid,ihlas,iman"
        ),
        VerseEntity(
            id = "112:3", surahNumber = 112, ayahNumber = 3, surahNameTr = "İhlâs",
            arabicText = "لَمْ يَلِدْ وَلَمْ يُولَدْۙ",
            mealDiyanet = "O doğurmamış ve doğurulmamıştır.",
            mealAlternatif = "O doğurmamıştır ve doğurulmamıştır.",
            translationSource = SRC_DIYANET, altTranslationSource = SRC_ELMALILI,
            juz = 30, page = 604, topicTags = "tevhid,ihlas,iman"
        ),
        VerseEntity(
            id = "112:4", surahNumber = 112, ayahNumber = 4, surahNameTr = "İhlâs",
            arabicText = "وَلَمْ يَكُنْ لَهُ كُفُوًا اَحَدٌ",
            mealDiyanet = "O'na hiçbir şey denk değildir.",
            mealAlternatif = "Ve hiçbir şey O'na denk olmamıştır.",
            translationSource = SRC_DIYANET, altTranslationSource = SRC_ELMALILI,
            juz = 30, page = 604, topicTags = "tevhid,ihlas,iman"
        )
    )

    val dailyVersePool: List<DailyVerseEntity> = listOf(
        DailyVerseEntity("94:5", 1),
        DailyVerseEntity("13:28", 2),
        DailyVerseEntity("2:153", 3),
        DailyVerseEntity("2:186", 4),
        DailyVerseEntity("39:53", 5),
        DailyVerseEntity("2:286", 6),
        DailyVerseEntity("3:159", 7),
        DailyVerseEntity("16:90", 8),
        DailyVerseEntity("29:45", 9),
        DailyVerseEntity("103:3", 10),
        DailyVerseEntity("17:23", 11),
        DailyVerseEntity("49:12", 12)
    )
}
