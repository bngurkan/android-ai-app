package com.example.data.seed

import com.example.data.local.FiqhTopicEntity
import com.example.data.local.TafsirEntity

object TafsirAndFiqhSeed {
    val tafsirEntries: List<TafsirEntity> = listOf(
        TafsirEntity(
            id = "t_insirah_5",
            surahNumber = 94,
            ayahRange = "5-6",
            surahNameTr = "İnşirâh",
            mufassir = "Elmalılı Muhammed Hamdi Yazır",
            workTitle = "Hak Dini Kur'an Dili",
            topic = "Zorluk ve Kolaylık",
            verseMealSnippet = "Şüphesiz, zorlukla beraber bir kolaylık vardır. Gerçekten, zorlukla beraber bir kolaylık vardır.",
            tafsirText = "Ayetlerde 'zorluk' kelimesi belirli (marife: el-usr), 'kolaylık' kelimesi ise belirsiz (nekre: yüsr) olarak tekrarlanmıştır. Arapça belagat geleneğinde müfessirler bunu, tek bir zorluğun karşısında birden çok kolaylığın ve çıkış yolunun bulunduğu şeklinde açıklamışlardır. Üstelik 'ba'de' (sonra) yerine 'mea' (beraber) edatı kullanılmıştır; bu da ferahlığın zorluğun bitiminden ayrı değil, onun içinde ve hemen yanı başında olduğunu ifade eder.",
            editorialNote = "Not: Yukarıdaki açıklama tefsir geleneğinden özetlenmiş olup ayet mealinden ayrı sunulmuştur.",
            licenseInfo = "Hak Dini Kur'an Dili (Kamu Malı Klasik Eser – Editoryal Özet)"
        ),
        TafsirEntity(
            id = "t_bakara_275",
            surahNumber = 2,
            ayahRange = "275",
            surahNameTr = "Bakara",
            mufassir = "İmam Taberî & Diyanet Kur'an Yolu",
            workTitle = "Câmiu'l-Beyân / Kur'an Yolu Tefsiri",
            topic = "Alışveriş ve Faiz",
            verseMealSnippet = "Oysa Allah alışverişi helal, faizi haram kılmıştır.",
            tafsirText = "İslamiyet öncesi cahiliye toplumunda bazı kimseler 'Alışveriş de tıpkı faiz gibidir' diyerek her ikisini de kazanç elde etme yolu saymaktaydı. Ayet bu kıyası açıkça reddeder. Alışverişte iki tarafın rızası, gerçek bir mal/hizmet değişimi ve ticari risk paylaşımı vardır; ribâ (faiz) ise emek ve reel mal karşılığı olmaksızın borç üzerinden tek taraflı fazlalık doğuran bir kazanç biçimidir.",
            editorialNote = "Günümüz finansal sözleşmelerinin niteliği için fıkıh kurullarınca ayrıca değerlendirme yapılır.",
            licenseInfo = "Klasik Tefsir Literatürü – Editoryal Özet"
        ),
        TafsirEntity(
            id = "t_bakara_186",
            surahNumber = 2,
            ayahRange = "186",
            surahNameTr = "Bakara",
            mufassir = "İbn Kesîr",
            workTitle = "Tefsîru'l-Kur'âni'l-Azîm",
            topic = "Dua ve Yakınlık",
            verseMealSnippet = "Kullarım sana beni sorduğunda bilsinler ki ben şüphesiz yakınım.",
            tafsirText = "Kur'an'da Peygamberimize yöneltilen pek çok soruya 'De ki...' (kul) ifadesiyle cevap verildiği hâlde, bu ayette araya aracı konulmaksızın doğrudan 'Ben yakınım' buyurulmuştur. Bu incelik, oruç ayetlerinin hemen ortasında yer almasıyla da dikkat çeker: İbadet hâlindeki müminin Rabbiyle doğrudan ve samimi bir bağ kurabileceği vurgulanır.",
            editorialNote = "Meal ile müfessir değerlendirmesi okuyucunun ayırt edebilmesi için ayrı kartlarda gösterilmektedir.",
            licenseInfo = "Klasik Tefsir Literatürü – Editoryal Özet"
        ),
        TafsirEntity(
            id = "t_nisa_119",
            surahNumber = 4,
            ayahRange = "119",
            surahNameTr = "Nisâ",
            mufassir = "Kurtubî",
            workTitle = "el-Câmi' li-Ahkâmi'l-Kur'ân",
            topic = "Fıtratı Değiştirme",
            verseMealSnippet = "Onlara mutlaka emredeceğim de Allah'ın yaratışını değiştirecekler.",
            tafsirText = "Klasik müfessirler 'Allah'ın yaratışını değiştirme' ifadesini iki boyutta değerlendirmiştir: Birincisi fıtrat ve tevhid inancından sapma; ikincisi ise bedenin tabii yapısında kalıcı ve gereksiz değişiklikler yapma. Kurtubî ve diğer hadis şârihleri, Buhari ve Müslim'de yer alan dövme yasağına ilişkin rivayetleri bu ayetin bedenle ilgili uygulaması kapsamında ele almışlardır.",
            editorialNote = "Tıbbi zorunluluk veya rekonstrüktif amaçlı işlemler bu kapsamdan ayrı değerlendirilir.",
            licenseInfo = "Klasik Tefsir Literatürü – Editoryal Özet"
        ),
        TafsirEntity(
            id = "t_fatiha_5",
            surahNumber = 1,
            ayahRange = "5",
            surahNameTr = "Fâtiha",
            mufassir = "Fahreddin er-Râzî",
            workTitle = "Mefâtîhu'l-Gayb",
            topic = "Tevhid ve İbadet",
            verseMealSnippet = "Yalnız sana ibadet ederiz ve yalnız senden yardım dileriz.",
            tafsirText = "Bu ayet Fâtiha Suresi'nin kalbi sayılır. 'İyyâke' (yalnız sana) zamirinin fiilden önce getirilmesi Arapça dilinde tahsis (özgüleme) ifade eder. İbadetin önce, yardım dilemenin sonra gelmesi ise kulluğun önceliğini ve insanın bütün çabasında Allah'ın yardımına muhtaç oluşunu anlatır.",
            editorialNote = "Fâtiha Suresi'nin tamamı namazların her rekâtında okunmaktadır.",
            licenseInfo = "Klasik Tefsir Literatürü – Editoryal Özet"
        ),
        TafsirEntity(
            id = "t_bakara_255",
            surahNumber = 2,
            ayahRange = "255",
            surahNameTr = "Bakara",
            mufassir = "Elmalılı Muhammed Hamdi Yazır",
            workTitle = "Hak Dini Kur'an Dili",
            topic = "Ayetel Kürsî ve Tevhid",
            verseMealSnippet = "Allah, kendisinden başka hiçbir ilah olmayandır. Diridir, kayyumdur. O'nu ne bir uyuklama tutabilir, ne de bir uyku.",
            tafsirText = "Ayetel Kürsî, tevhid inancının özü sayılır. 'el-Hayy' Allah'ın ezeli ve ebedi diri oluşunu, 'el-Kayyûm' ise bütün varlığı ayakta tutan ve gözeten kudretini ifade eder. 'Uyuklama ve uyku tutmaması', yaratılmışlara özgü eksikliklerin O'nun için söz konusu olmadığını gösterir.",
            editorialNote = "Ayet meali üst kutuda, klasik müfessir şerhi ise bu bölümde ayrı olarak sunulmaktadır.",
            licenseInfo = "Hak Dini Kur'an Dili (Kamu Malı Klasik Eser – Editoryal Özet)"
        ),
        TafsirEntity(
            id = "t_nisa_103",
            surahNumber = 4,
            ayahRange = "103",
            surahNameTr = "Nisâ",
            mufassir = "Diyanet Kur'an Yolu",
            workTitle = "Kur'an Yolu Tefsiri",
            topic = "Namaz ve Vakit Bilinci",
            verseMealSnippet = "Şüphesiz namaz, müminler üzerine vakitleri belirlenmiş bir farzdır.",
            tafsirText = "Nisâ Suresi'nin 101-103. ayetleri korku ve sefer hâllerinde dahi namazın terk edilmediğini, ancak kolaylaştırıldığını bildirir. 'Kitâben mevkûtâ' ifadesi, namazın gelişigüzel değil belirli vakitlere bağlanmış disiplinli bir ibadet olduğunu ve müminde zaman bilinci inşa ettiğini vurgular.",
            editorialNote = "Bu açıklama tefsir literatüründen özetlenmiştir.",
            licenseInfo = "Klasik ve Çağdaş Tefsir Özeti"
        ),
        TafsirEntity(
            id = "t_asr_1_3",
            surahNumber = 103,
            ayahRange = "1-3",
            surahNameTr = "Asr",
            mufassir = "İmam Şâfiî (nakil) & İbn Kesîr",
            workTitle = "Tefsîru'l-Kur'âni'l-Azîm",
            topic = "Zaman ve Kurtuluş Yolu",
            verseMealSnippet = "Asra yemin olsun ki insan gerçekten ziyan içindedir. Bundan ancak iman edip salih ameller işleyenler, birbirlerine hakkı ve sabrı tavsiye edenler müstesnadır.",
            tafsirText = "Sure, insan ömrünün hızla tükenen bir sermaye olduğuna dikkat çeker. Kurtuluşun dört şartını özetler: doğru iman, faydalı ve güzel amel, hakkı/doğruluğu birbirine öğütlemek ve sabrı/metaneti birbirine tavsiye etmek.",
            editorialNote = "İmam Şâfiî'nin bu sure hakkında 'Kur'an'da başka sure nazil olmasaydı bu sure insanlara yeterdi' şeklindeki değerlendirmesi kaynaklarda nakledilir.",
            licenseInfo = "Klasik Tefsir Literatürü – Editoryal Özet"
        ),
        TafsirEntity(
            id = "t_ihlas_1_4",
            surahNumber = 112,
            ayahRange = "1-4",
            surahNameTr = "İhlâs",
            mufassir = "İmam Mâtürîdî",
            workTitle = "Te'vîlâtü'l-Kur'ân",
            topic = "Tevhid İnancı",
            verseMealSnippet = "De ki: O, Allah'tır, bir tektir. Allah Samed'dir. Doğurmamış ve doğurulmamıştır. O'na hiçbir şey denk değildir.",
            tafsirText = "İhlâs Suresi, İslam'ın Allah tasavvurunu en yalın biçimde ortaya koyar. 'Ehad' O'nun tek ve bölünmez oluşunu, 'Samed' her şeyin O'na muhtaç olup O'nun hiçbir şeye muhtaç olmamasını bildirir. Son iki ayet ise Allah'ı doğurma, doğurulma ve yaratılmışlara benzerlikten tenzih eder.",
            editorialNote = "Meal ile müfessir yorumu birbirinden ayrılmıştır.",
            licenseInfo = "Klasik Tefsir Literatürü – Editoryal Özet"
        )
    )

    val allFiqhCategories: List<String> = listOf(
        "Abdest",
        "Gusül",
        "Namaz",
        "Oruç",
        "Zekât",
        "Hac",
        "Aile hayatı",
        "Alışveriş",
        "Ticaret",
        "Helal ve haram",
        "Günlük yaşam"
    )

    val fiqhTopics: List<FiqhTopicEntity> = listOf(
        FiqhTopicEntity(
            id = "f_dovme",
            category = "Helal ve haram",
            title = "Dövme yaptırmak günah mı? Abdeste engel olur mu?",
            summary = "İslam âlimlerinin büyük çoğunluğu kalıcı dövme yaptırmayı hadis ve ayet delilleri ışığında caiz görmemiştir. Ancak dövme derinin alt katmanında yer aldığından, suyun deriye temasını engellemediği için sonradan alınan abdest ve guslü geçerli sayılmıştır.",
            hanefi = "Dövme yaptırmak tahrimen mekruh/haram kapsamında değerlendirilir. Dövme derinin altında kaldığından, üzeri iyileşip kan akmıyorsa abdeste ve gusle engel değildir. Sağlığa ciddi zarar vermeden sildirme imkânı varsa sildirilmesi tavsiye edilir; zarar veriyorsa tövbe edilir.",
            safii = "Kalıcı dövme yaptırmak haramdır. Ancak tedavi amaçlı bir zorunluluk söz konusu değilse ve eziyet vermeden giderilebiliyorsa çıkarılması istenir. Deriye su ulaşmasını engellemediği sürece abdest ve gusül sahihtir.",
            maliki = "Kalıcı dövme haramdır; geçici kına gibi deriyi zedelemeyen süslemeler bu hükmün dışındadır. Önceden yaptırmış kişi tövbe eder ve namazları geçerlidir.",
            hanbeli = "Dövme yaptırmak haram kabul edilir. Zarar veya ağır acı vermeyecekse çıkarılması, aksi hâlde tövbe edilip ibadetlere devam edilmesi esastır.",
            evidenceSources = "Nisâ Suresi 4:119; Sahih-i Buhari, Libâs 87; Sahih-i Müslim, Libâs 119; Zümer Suresi 39:53 (tövbe ve ümit).",
            editorialCaution = "Önceden dövme yaptırmış olmak ibadete veya tövbeye engel değildir. Tıbbi/sağlık amaçlı kalıcı işaretlemeler uzman fıkıh değerlendirmesine tabidir."
        ),
        FiqhTopicEntity(
            id = "f_dis_fircalama",
            category = "Oruç",
            title = "Oruçluyken diş fırçalamak orucu bozar mı?",
            summary = "Boğaza macun, köpük veya su kaçırmamak şartıyla oruçluyken diş fırçalamak orucu bozmaz. Ancak macunun tadının veya köpüğünün yutulma riski nedeniyle ihtiyatlı davranılması önerilir.",
            hanefi = "Diş macunsuz misvak/fırça kullanmak caizdir. Macun kullanıldığında tadı veya parçacıkları boğaza ulaşırsa oruç bozulur; yutulmazsa bozulmaz. Gün içinde macun kullanmak mekruh (ihtiyata aykırı) görülmüştür.",
            safii = "Zevaliden (öğleden) önce misvak ve fırça kullanmak caiz, öğleden sonra mekruh sayılmıştır. Su veya macunun boğaza kaçmaması esastır.",
            maliki = "Kuru veya tadı olmayan araçla ağız temizliği caizdir; tadı olan macun kullanıp yutma tehlikesi doğurmak mekruh sayılır, yutulursa kaza gerekir.",
            hanbeli = "İmsaktan sonra boğaza bir şey kaçırmadan diş temizliği yapılabilir; tadı yoğun macunların sahurdan sonra ve iftardan sonra kullanılması daha uygun görülür.",
            evidenceSources = "Bakara Suresi 2:183-187; Sahih-i Buhari, Savm 27; Diyanet Din İşleri Yüksek Kurulu Oruç Fetvaları.",
            editorialCaution = "En güvenli uygulama, macunlu fırçalamayı imsak öncesi ve iftar sonrasına bırakmaktır."
        ),
        FiqhTopicEntity(
            id = "f_faiz",
            category = "Ticaret",
            title = "Faiz (Ribâ) Kur'an'da nasıl açıklanıyor?",
            summary = "Kur'an-ı Kerim faizi (ribâ) kademeli olarak ele almış ve nihai hüküm olarak kesin biçimde yasaklamıştır. Alışveriş ile faiz birbirinden açıkça ayrılmıştır.",
            hanefi = "Paraya veya tartılan/ölçülen benzer mallara dayalı borç işlemlerinde şart koşulan her türlü karşılıksız fazlalık ribâdır ve haramdır.",
            safii = "Aynı cinsten altın, gümüş, para veya temel gıda ürünlerinin değişiminde hem fazlalık hem vade farkı ribâ kapsamında değerlendirilir.",
            maliki = "Kur'an'ın 'Allah alışverişi helal, faizi haram kıldı' ilkesi uyarınca karşılıksız borç fazlalığı kesinlikle yasaktır.",
            hanbeli = "Borçta menfaat sağlayan şartlı fazlalık ribâ kabul edilir. Reel ticaret ve kâr-zarar ortaklığına dayalı yöntemler caiz alternatiflerdir.",
            evidenceSources = "Rûm Suresi 30:39; Âl-i İmrân Suresi 3:130; Bakara Suresi 2:275-279; Sahih-i Müslim, Müsâkât 106.",
            editorialCaution = "Güncel bankacılık, enflasyon farkı ve katılım finans ürünleri hakkında bağlayıcı değerlendirme için yetkin fıkıh kurullarına başvurulmalıdır."
        ),
        FiqhTopicEntity(
            id = "f_namaz_temel",
            category = "Namaz",
            title = "Namazla ilgili temel hükümler nelerdir?",
            summary = "Beş vakit namaz, akıl sağlığı yerinde ve ergenlik çağına ulaşmış her Müslümana farzdır. Namazın geçerli olması için dışındaki (şartlar) ve içindeki (rükünler) farzların yerine getirilmesi gerekir.",
            hanefi = "Dışındaki şartlar: Hadesten taharet, necasetten taharet, setr-i avret, istikbâl-i kıble, vakit, niyet. İçindeki rükünler: İftitah tekbiri, kıyam, kıraat, rükû, secde, ka'de-i ahîre. Fâtiha okumak vaciptir.",
            safii = "Niyet ve iftitah tekbiri rükün sayılır. Fâtiha suresini her rekâtta okumak farzdır. Rükû, secde ve oturuşlarda ta'dîl-i erkân farzdır.",
            maliki = "Fâtiha okumak, rükûdan kalkışta ve secdelerde itidal (sükûnet) üzere durmak farz kabul edilir.",
            hanbeli = "Namazın sıhhati için niyet, kıble, vakit, örtünme ve temizlik şarttır. Her rekâtta Fâtiha ve selam rükündür.",
            evidenceSources = "Bakara Suresi 2:43; Nisâ Suresi 4:103; Ankebût Suresi 29:45; Sahih-i Buhari, Mevâkît 5.",
            editorialCaution = "Yolculuk, hastalık veya olağanüstü hâllerde namazın kısaltılması ve kılınış kolaylıkları için mezhep ilmihallerine başvurulabilir."
        ),
        FiqhTopicEntity(
            id = "f_abdest",
            category = "Abdest",
            title = "Abdestin farzları ve abdesti bozan hâller",
            summary = "Namaz kılmak ve Kur'an'a abdestli dokunmak için abdest gerekir. Dört temel uzuv Kur'an'da açıkça belirtilmiştir.",
            hanefi = "Mâide 5:6'ya göre yüzü yıkamak, kolları dirseklerle yıkamak, başın dörtte birini meshetmek, ayakları topuklarla yıkamak farzdır. Ağza-burna su vermek sünnettir. Deriden kan çıkması ve akması abdesti bozar.",
            safii = "Niyet, yüz, kollar, başın bir kısmını meshetmek, ayaklar ve tertip (sıra) farzdır. Deriden çıkan kan abdesti bozar sayılmaz.",
            maliki = "Niyet, başın tamamını meshetmek, ovalamak (delk) ve ara vermemek (muvalat) farzlar arasındadır.",
            hanbeli = "Ağza ve burna su vermek de yüz yıkamanın parçası olarak farz kabul edilir. Tertip ve muvalat şarttır.",
            evidenceSources = "Mâide Suresi 5:6; klasik dört mezhep fıkıh metinleri.",
            editorialCaution = "Mest üzerine mesh ve özür sahibi (daimi akıntı vb.) durumları ayrıca incelenmelidir."
        ),
        FiqhTopicEntity(
            id = "f_gusul",
            category = "Gusül",
            title = "Guslün farzları ve yapılışı",
            summary = "Cünüplük, hayız veya nifas hâlinden temizlenmek için tüm bedenin kuru yer kalmayacak şekilde yıkanmasıdır.",
            hanefi = "Üç farzı vardır: Ağza su vermek (mazmaza), burna su vermek (istinşak) ve bütün bedeni yıkamak.",
            safii = "Niyet etmek ve bütün bedeni (saç dipleri dâhil) su ile kaplamak farzdır; ağız ve burun sünnettir.",
            maliki = "Niyet, bütün bedeni ovalayarak yıkamak ve ara vermemek (muvalat) farzdır.",
            hanbeli = "Niyet, besmele (bazı rivayetlerde vacip), ağız-burun dâhil tüm bedeni yıkamak farzdır.",
            evidenceSources = "Mâide Suresi 5:6; Nisâ Suresi 4:43; Sahih-i Müslim, Hayz 3.",
            editorialCaution = "Diş dolgusu ve kaplama gibi tıbbi zorunluluklar konusunda kolaylaştırıcı fetvalar mevcuttur."
        ),
        FiqhTopicEntity(
            id = "f_zekat",
            category = "Zekât",
            title = "Zekât kimlere farzdır ve oranı nedir?",
            summary = "Nisap miktarı (80,18 g altın veya muadili) artırıcı mala sahip olan ve üzerinden bir kamerî yıl geçen Müslümanın malının kırkta birini (%2,5) Tevbe 60'ta belirtilen ihtiyaç sahiplerine vermesidir.",
            hanefi = "Altın, gümüş, nakit, ticaret malları için oran %2,5'tir. Kişinin aslî ihtiyaçları ve borçları düşülür.",
            safii = "Nisap hesabında yıl boyunca malın nisabın altına düşmemesi dikkate alınır; kadınların ziynet eşyaları çoğunluk görüşe göre zekâttan muaftır.",
            maliki = "Ticaret ve nakit mallarda yıllık oran %2,5'tir; temel kullanım altınları genellikle zekâta tabi tutulmaz.",
            hanbeli = "Nisaba ulaşan ve bir yıl geçen ticari ve nakdi birikimlerin kırkta biri ihtiyaç sahiplerine verilir.",
            evidenceSources = "Bakara Suresi 2:43; Tevbe Suresi 9:60; Diyanet Zekât Rehberi.",
            editorialCaution = "Güncel para birimleri ve altın nisap değeri için her yıl güncel kur üzerinden hesaplama yapılır."
        ),
        FiqhTopicEntity(
            id = "f_hac",
            category = "Hac",
            title = "Haccın farz oluş şartları ve rükünleri",
            summary = "Maddi imkânı, sağlığı ve yol güvenliği olan her Müslümanın ömründe bir kez hacca gitmesi farzdır.",
            hanefi = "Rükünleri iki tanedir: Arafat'ta vakfe ve ziyaret tavafı. İhram ise şarttır.",
            safii = "İhram, Arafat vakfesi, ziyaret tavafı, sa'y, tıraş/kısaltma ve tertip rükündür.",
            maliki = "İhram, Arafat vakfesi, ziyaret tavafı ve sa'y haccın temel rükünleridir.",
            hanbeli = "İhram, Arafat vakfesi, ziyaret tavafı ve sa'y rükün kabul edilir.",
            evidenceSources = "Âl-i İmrân Suresi 3:97; Bakara Suresi 2:196-197.",
            editorialCaution = "Kadınların mahrem şartı ve vekâletle (bedel) hac hükümleri için uzman görüşüne başvurulur."
        ),
        FiqhTopicEntity(
            id = "f_aile",
            category = "Aile hayatı",
            title = "Ailede sevgi, saygı ve sorumluluk paylaşımı",
            summary = "Kur'an evliliği sevgi (meveddet) ve merhamet üzerine kurulu bir sükûnet yuvası olarak tanımlar.",
            hanefi = "Eşlerin birbirine iyi davranması (muaşeret-i bi'l-ma'rûf), ailenin geçim ve eğitim sorumluluğunun gözetilmesi esastır.",
            safii = "Evlilikte karşılıklı haklar gözetilir; nafaka ve barınma sorumluluğu erkeğe, karşılıklı hürmet her iki tarafa aittir.",
            maliki = "Eşler arasındaki anlaşmazlıklarda önce konuşma, ardından aile hakemleriyle ıslah önerilir.",
            hanbeli = "Aile içi adalet, şefkat ve anne babaya iyilik temel ahlaki yükümlülüklerdir.",
            evidenceSources = "Rûm Suresi 30:21; İsrâ Suresi 17:23; Sünen-i Tirmizi, Radâ' 11.",
            editorialCaution = "Hukuki ihtilaflarda hem fıkıh danışmanlığı hem yürürlükteki aile hukuku dikkate alınır."
        ),
        FiqhTopicEntity(
            id = "f_alisveris",
            category = "Alışveriş",
            title = "Alışverişte doğruluk, ayıp bildirimi ve şeffaflık",
            summary = "İslam ticaret hukukunda karşılıklı rıza, malın kusurunu gizlememe ve ölçü-tartıda dürüstlük temel ilkelerdir.",
            hanefi = "Alıcının bilmediği bir kusur varsa muhayyerlik (iade/indirim) hakkı doğar.",
            safii = "Belirsizlik (garar) ve aldatma içeren satışlar caiz değildir; malın niteliği açıkça belirtilmelidir.",
            maliki = "Eksik tartma, gerçeğe aykırı reklam ve kusuru gizleme haksız kazanç sayılır.",
            hanbeli = "Karşılıklı rızaya ve açık bilgiye dayanan her meşru alım satım sahihtir.",
            evidenceSources = "Bakara Suresi 2:275; Nisâ Suresi 4:29; Sünen-i Tirmizi, Büyû' 4.",
            editorialCaution = "Online mesafeli satış ve cayma hakları güncel tüketici haklarıyla uyumludur."
        ),
        FiqhTopicEntity(
            id = "f_gunluk",
            category = "Günlük yaşam",
            title = "Yeme-içmede helal ölçüsü ve israftan kaçınma",
            summary = "Dinimiz temiz ve helal rızıktan faydalanmayı emrederken israfı ve sağlığa zarar veren şeyleri yasaklar.",
            hanefi = "Haram olduğu açıkça belirtilen maddeler dışında eşyada asıl olan mübahlıktır (helal oluşudur).",
            safii = "Şüpheli gıda ve katkı maddelerinde araştırma yapılır; kesin haram yoksa tüketim caiz görülür.",
            maliki = "Doğal, temiz ve insan sağlığına zarar vermeyen rızıklar helaldir; ölçülü tüketim esastır.",
            hanbeli = "İsraf etmeden helal ve tayyib (temiz/faydalı) gıdalarla beslenmek sünnet ve ayet gereğidir.",
            evidenceSources = "A'râf Suresi 7:31; Bakara Suresi 2:168; Sünen-i Nesai, İman 28.",
            editorialCaution = "Şüpheli katkı maddeleri için güvenilir helal sertifikasyon kurumları referans alınır."
        )
    )
}
