package com.example.ui.dialogs

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private enum class WiridCategoryFilter {
    ALL,
    WIRID_DZIKIR,
    DOA
}

private data class SholatWiridDoaItem(
    val id: String,
    val orderNumber: Int,
    val category: WiridCategoryFilter,
    val titleId: String,
    val titleEn: String,
    val repeatBadgeId: String,
    val repeatBadgeEn: String,
    val noteId: String,
    val noteEn: String,
    val arabicText: String,
    val latinText: String,
    val translationId: String,
    val translationEn: String
)

private val SHOLAT_WIRID_DOA_LIST = listOf(
    SholatWiridDoaItem(
        id = "wirid_istighfar",
        orderNumber = 1,
        category = WiridCategoryFilter.WIRID_DZIKIR,
        titleId = "Istighfar Pembuka",
        titleEn = "Opening Istighfar",
        repeatBadgeId = "Dibaca 3x",
        repeatBadgeEn = "Recite 3x",
        noteId = "Dibaca pertama kali tepat setelah salam ke kanan dan ke kiri.",
        noteEn = "Recited right after finishing the prayer with salam.",
        arabicText = "أَسْتَغْفِرُ اللّٰهَ الْعَظِيْمَ الَّذِيْ لَا إِلٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّوْمُ وَأَتُوْبُ إِلَيْهِ",
        latinText = "Astaghfirullāhal-‘aẓīmal-lażī lā ilāha illā huwal-ḥayyul-qayyūmu wa atūbu ilaih.",
        translationId = "Aku memohon ampun kepada Allah Yang Maha Agung, yang tiada Tuhan selain Dia Yang Maha Hidup lagi terus-menerus mengurus makhluk-Nya, dan aku bertaubat kepada-Nya.",
        translationEn = "I seek forgiveness from Allah the Almighty, besides Whom there is no deity, the Ever-Living, the Sustainer of all, and I turn to Him in repentance."
    ),
    SholatWiridDoaItem(
        id = "wirid_antas_salam",
        orderNumber = 2,
        category = WiridCategoryFilter.WIRID_DZIKIR,
        titleId = "Dzikir Mohon Keselamatan",
        titleEn = "Dhikr of Peace & Safety",
        repeatBadgeId = "Dibaca 1x",
        repeatBadgeEn = "Recite 1x",
        noteId = "Memohon keberkahan, kedamaian hati, dan keselamatan dunia akhirat.",
        noteEn = "Seeking peace, blessing, and safety in this life and the hereafter.",
        arabicText = "اَللّٰهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ وَإِلَيْكَ يَعُوْدُ السَّلَامُ، فَحَيِّنَا رَبَّنَا بِالسَّلَامِ وَأَدْخِلْنَا الْجَنَّةَ دَارَ السَّلَامِ، تَبَارَكْتَ رَبَّنَا وَتَعَالَيْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ",
        latinText = "Allāhumma antas-salām wa minkas-salām wa ilaika ya‘ūdus-salām, faḥayyinā rabbanā bis-salām wa adkhilnal-jannata dāras-salām, tabārakta rabbanā wa ta‘ālaita yā żal-jalāli wal-ikrām.",
        translationId = "Ya Allah, Engkau adalah sumber keselamatan dan dari-Mu datang keselamatan serta kepada-Mu kembali keselamatan. Hidupkanlah kami dengan keselamatan dan masukkan kami ke dalam surga negeri keselamatan. Maha Berkah dan Maha Tinggi Engkau wahai Pemilik keagungan dan kemuliaan.",
        translationEn = "O Allah, You are Peace and from You comes peace, and to You returns peace. Grant us a life of peace and admit us into Paradise, the abode of peace. Blessed and Exalted are You, O Possessor of majesty and honor."
    ),
    SholatWiridDoaItem(
        id = "wirid_tahlil_tauhid",
        orderNumber = 3,
        category = WiridCategoryFilter.WIRID_DZIKIR,
        titleId = "Kalimat Tauhid & Peneguh Iman",
        titleEn = "Affirmation of Tawhid",
        repeatBadgeId = "Dibaca 1x / 3x / 10x",
        repeatBadgeEn = "Recite 1x / 3x / 10x",
        noteId = "Sangat dianjurkan dibaca 10x setelah Sholat Subuh dan Maghrib.",
        noteEn = "Recommended 10x especially after Fajr and Maghrib prayers.",
        arabicText = "لَا إِلٰهَ إِلَّا اللّٰهُ وَحْدَهُ لَا شَرِيْكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ يُحْيِيْ وَيُمِيْتُ وَهُوَ عَلٰى كُلِّ شَيْءٍ قَدِيْرٌ",
        latinText = "Lā ilāha illallāhu waḥdahu lā syarīka lah, lahul-mulku wa lahul-ḥamdu yuḥyī wa yumītu wa huwa ‘alā kulli syai’in qadīr.",
        translationId = "Tiada Tuhan selain Allah Yang Maha Esa, tidak ada sekutu bagi-Nya. Milik-Nya segala kerajaan dan bagi-Nya segala puji. Dialah yang menghidupkan dan mematikan, dan Dia Maha Kuasa atas segala sesuatu.",
        translationEn = "There is no deity worthy of worship except Allah alone without any partner. To Him belongs sovereignty and praise. He gives life and causes death, and He has power over all things."
    ),
    SholatWiridDoaItem(
        id = "wirid_ayat_kursi",
        orderNumber = 4,
        category = WiridCategoryFilter.WIRID_DZIKIR,
        titleId = "Ayat Kursi (QS. Al-Baqarah: 255)",
        titleEn = "Ayat Al-Kursi (QS. Al-Baqarah: 255)",
        repeatBadgeId = "Dibaca 1x",
        repeatBadgeEn = "Recite 1x",
        noteId = "Benteng perlindungan diri dan keutamaan besar setiap selesai sholat wajib.",
        noteEn = "A protective shield and immense virtue after every obligatory prayer.",
        arabicText = "اَللّٰهُ لَا إِلٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّوْمُ، لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ، لَهُ مَا فِي السَّمٰوٰتِ وَمَا فِي الْأَرْضِ، مَنْ ذَا الَّذِيْ يَشْفَعُ عِنْدَهُ إِلَّا بِإِذْنِهِ، يَعْلَمُ مَا بَيْنَ أَيْدِيْهِمْ وَمَا خَلْفَهُمْ، وَلَا يُحِيْطُوْنَ بِشَيْءٍ مِنْ عِلْمِهِ إِلَّا بِمَا شَاءَ، وَسِعَ كُرْسِيُّهُ السَّمٰوٰتِ وَالْأَرْضَ، وَلَا يَؤُوْدُهُ حِفْظُهُمَا وَهُوَ الْعَلِيُّ الْعَظِيْمُ",
        latinText = "Allāhu lā ilāha illā huwal-ḥayyul-qayyūm, lā ta’khużuhū sinatuw wa lā naum, lahū mā fis-samāwāti wa mā fil-arḍ, man żal-lażī yasyfa‘u ‘indahū illā bi’iżnih, ya‘lamu mā baina aidīhim wa mā khalfahum, wa lā yuḥīṭūna bisyai’in min ‘ilmihī illā bimā syā’, wasi‘a kursiyyuhus-samāwāti wal-arḍ, wa lā ya’ūduhū ḥifẓuhumā wa huwal-‘aliyyul-‘aẓīm.",
        translationId = "Allah, tidak ada Tuhan selain Dia Yang Maha Hidup lagi terus-menerus mengurus makhluk-Nya. Tidak mengantuk dan tidak tidur. Milik-Nya apa yang di langit dan di bumi. Tidak ada yang dapat memberi syafaat di sisi-Nya tanpa izin-Nya. Dia mengetahui apa yang di hadapan dan di belakang mereka, dan mereka tidak mengetahui sesuatu pun dari ilmu-Nya melainkan apa yang Dia kehendaki. Kursi-Nya meliputi langit dan bumi, dan Dia tidak merasa berat memelihara keduanya. Dialah Yang Maha Tinggi lagi Maha Agung.",
        translationEn = "Allah — there is no deity except Him, the Ever-Living, the Sustainer of existence. Neither drowsiness overtakes Him nor sleep. To Him belongs whatever is in the heavens and on the earth. Who can intercede with Him except by His permission? He knows what is before them and what will be after them, and they encompass nothing of His knowledge except what He wills. His Kursi extends over the heavens and the earth, and their preservation tires Him not. And He is the Most High, the Most Great."
    ),
    SholatWiridDoaItem(
        id = "wirid_tasbih_tahmid_takbir",
        orderNumber = 5,
        category = WiridCategoryFilter.WIRID_DZIKIR,
        titleId = "Tasbih, Tahmid & Takbir",
        titleEn = "Tasbih, Tahmid & Takbir",
        repeatBadgeId = "Masing-masing 33x",
        repeatBadgeEn = "33x Each",
        noteId = "Dibaca berurutan bersama anak asuh: Subhanallah (33x), Alhamdulillah (33x), Allahu Akbar (33x).",
        noteEn = "Recited sequentially: Subhanallah (33x), Alhamdulillah (33x), Allahu Akbar (33x).",
        arabicText = "سُبْحَانَ اللّٰهِ (٣٣×)  •  اَلْحَمْدُ لِلّٰهِ (٣٣×)  •  اَللّٰهُ أَكْبَرُ (٣٣×)",
        latinText = "Subḥānallāh (33x)  •  Alḥamdulillāh (33x)  •  Allāhu Akbar (33x)",
        translationId = "Maha Suci Allah (33 kali) • Segala puji bagi Allah (33 kali) • Allah Maha Besar (33 kali).",
        translationEn = "Glory be to Allah (33x) • Praise be to Allah (33x) • Allah is the Greatest (33x)."
    ),
    SholatWiridDoaItem(
        id = "wirid_penutup_100",
        orderNumber = 6,
        category = WiridCategoryFilter.WIRID_DZIKIR,
        titleId = "Pelengkap Dzikir ke-100",
        titleEn = "100th Dhikr Completion",
        repeatBadgeId = "Dibaca 1x",
        repeatBadgeEn = "Recite 1x",
        noteId = "Menggenapkan hitungan dzikir menjadi 100 sebelum masuk ke doa setelah sholat.",
        noteEn = "Completes the remembrance cycle to 100 before beginning post-prayer supplications.",
        arabicText = "اَللّٰهُ أَكْبَرُ كَبِيْرًا وَالْحَمْدُ لِلّٰهِ كَثِيْرًا وَسُبْحَانَ اللّٰهِ بُكْرَةً وَأَصِيْلًا، لَا إِلٰهَ إِلَّا اللّٰهُ وَحْدَهُ لَا شَرِيْكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلٰى كُلِّ شَيْءٍ قَدِيْرٌ",
        latinText = "Allāhu akbar kabīran wal-ḥamdu lillāhi kaṡīran wa subḥānallāhi bukratan wa aṣīlā. Lā ilāha illallāhu waḥdahu lā syarīka lah, lahul-mulku wa lahul-ḥamdu wa huwa ‘alā kulli syai’in qadīr.",
        translationId = "Allah Maha Besar dengan sebesar-besarnya, segala puji bagi Allah dengan pujian yang banyak, Maha Suci Allah di waktu pagi dan petang. Tiada Tuhan selain Allah Yang Maha Esa, tiada sekutu bagi-Nya, milik-Nya kerajaan dan pujian, dan Dia Maha Kuasa atas segala sesuatu.",
        translationEn = "Allah is the Greatest, and abundant praise belongs to Allah, and glory be to Allah morning and evening. There is no deity except Allah alone without partner; His is the dominion and praise, and He has power over all things."
    ),
    SholatWiridDoaItem(
        id = "doa_pembuka_sholat",
        orderNumber = 7,
        category = WiridCategoryFilter.DOA,
        titleId = "Pembuka Doa (Hamdalah & Shalawat)",
        titleEn = "Opening of Supplication (Hamdalah & Salawat)",
        repeatBadgeId = "Dibaca 1x",
        repeatBadgeEn = "Recite 1x",
        noteId = "Adab mengawali doa dengan memuji Allah dan bershalawat kepada Nabi Muhammad SAW.",
        noteEn = "Etiquette of beginning supplication by praising Allah and sending blessings upon the Prophet.",
        arabicText = "أَعُوْذُ بِاللّٰهِ مِنَ الشَّيْطَانِ الرَّجِيْمِ، بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ، اَلْحَمْدُ لِلّٰهِ رَبِّ الْعَالَمِيْنَ حَمْدًا يُوَافِيْ نِعَمَهُ وَيُكَافِئُ مَزِيْدَهُ، اَللّٰهُمَّ صَلِّ وَسَلِّمْ عَلٰى سَيِّدِنَا مُحَمَّدٍ وَعَلٰى آلِهِ وَصَحْبِهِ أَجْمَعِيْنَ",
        latinText = "A‘ūżu billāhi minasy-syaiṭānir-rajīm, bismillāhir-raḥmānir-raḥīm. Alḥamdulillāhi rabbil-‘ālamīn ḥamdan yuwāfī ni‘amahu wa yukāfi’u mazīdah. Allāhumma ṣalli wa sallim ‘alā sayyidinā Muḥammadin wa ‘alā ālihi wa ṣaḥbihi ajma‘īn.",
        translationId = "Aku berlindung kepada Allah dari godaan setan yang terkutuk. Dengan menyebut nama Allah Yang Maha Pengasih lagi Maha Penyayang. Segala puji bagi Allah Tuhan semesta alam dengan pujian yang sepadan dengan nikmat-Nya dan mencukupi tambahan karunia-Nya. Ya Allah, limpahkanlah shalawat dan salam kepada junjungan kami Nabi Muhammad, keluarga, dan para sahabatnya.",
        translationEn = "I seek refuge in Allah from the accursed devil. In the name of Allah, the Most Gracious, the Most Merciful. All praise belongs to Allah, Lord of all worlds, with praise matching His blessings and equal to His increase. O Allah, send peace and blessings upon Prophet Muhammad, his family, and all his companions."
    ),
    SholatWiridDoaItem(
        id = "doa_kekuatan_ibadah",
        orderNumber = 8,
        category = WiridCategoryFilter.DOA,
        titleId = "Doa Diberi Kekuatan Dzikir, Syukur & Ibadah",
        titleEn = "Prayer for Remembrance, Gratitude & Good Worship",
        repeatBadgeId = "Dibaca 1x",
        repeatBadgeEn = "Recite 1x",
        noteId = "Doa yang diajarkan Rasulullah SAW kepada Mu'adz bin Jabal setiap akhir sholat.",
        noteEn = "Prophetic supplication taught to Mu'adh ibn Jabal at the end of every prayer.",
        arabicText = "اَللّٰهُمَّ أَعِنِّيْ عَلٰى ذِكْرِكَ وَشُكْرِكَ وَحُسْنِ عِبَادَتِكَ",
        latinText = "Allāhumma a‘innī ‘alā żikrika wa syukrika wa ḥusni ‘ibādatik.",
        translationId = "Ya Allah, tolonglah aku agar senantiasa mengingat-Mu, bersyukur kepada-Mu, dan memperindah ibadah kepada-Mu.",
        translationEn = "O Allah, help me to remember You, to give thanks to You, and to worship You in the best of manners."
    ),
    SholatWiridDoaItem(
        id = "doa_ampunan_orangtua",
        orderNumber = 9,
        category = WiridCategoryFilter.DOA,
        titleId = "Doa Ampunan Diri & Kedua Orang Tua",
        titleEn = "Prayer of Forgiveness for Self & Parents",
        repeatBadgeId = "Dibaca 1x",
        repeatBadgeEn = "Recite 1x",
        noteId = "Mengajak anak asuh selalu mendoakan ayah, ibu, dan keluarga mereka di rumah.",
        noteEn = "Guiding students to continually pray for their parents and families at home.",
        arabicText = "اَللّٰهُمَّ اغْفِرْ لِيْ ذُنُوْبِيْ وَلِوَالِدَيَّ وَارْحَمْهُمَا كَمَا رَبَّيَانِيْ صَغِيْرًا، وَلِجَمِيْعِ الْمُسْلِمِيْنَ وَالْمُسْلِمَاتِ",
        latinText = "Allāhummaghfir lī żunūbī wa liwālidayya warḥamhumā kamā rabbayānī ṣaghīrā, wa lijamī‘il-muslimīna wal-muslimāt.",
        translationId = "Ya Allah, ampunilah dosa-dosaku dan dosa kedua orang tuaku, sayangilah mereka berdua sebagaimana mereka menyayangiku di waktu kecil, serta ampunilah seluruh kaum muslimin dan muslimat.",
        translationEn = "O Allah, forgive my sins and those of my parents, and have mercy upon them both just as they raised me when I was small, and forgive all Muslim men and women."
    ),
    SholatWiridDoaItem(
        id = "doa_ilmu_dan_amal",
        orderNumber = 10,
        category = WiridCategoryFilter.DOA,
        titleId = "Doa Ilmu Bermanfaat, Rezeki Halal & Amal Diterima",
        titleEn = "Prayer for Beneficial Knowledge, Lawful Provision & Accepted Deeds",
        repeatBadgeId = "Dibaca 1x",
        repeatBadgeEn = "Recite 1x",
        noteId = "Sangat cocok dibaca bersama anak asuh sekolah agar belajar dan ibadah mereka berkah.",
        noteEn = "Ideal for school foster students seeking blessed learning and accepted worship.",
        arabicText = "اَللّٰهُمَّ إِنِّيْ أَسْأَلُكَ عِلْمًا نَافِعًا وَرِزْقًا طَيِّبًا وَعَمَلًا مُتَقَبَّلًا",
        latinText = "Allāhumma innī as’aluka ‘ilman nāfi‘an wa rizqan ṭayyiban wa ‘amalan mutaqabbalā.",
        translationId = "Ya Allah, sesungguhnya aku memohon kepada-Mu ilmu yang bermanfaat, rezeki yang halal lagi baik, dan amal perbuatan yang Engkau terima.",
        translationEn = "O Allah, I ask You for beneficial knowledge, good and lawful provision, and deeds that are accepted."
    ),
    SholatWiridDoaItem(
        id = "doa_rabbana_penutup",
        orderNumber = 11,
        category = WiridCategoryFilter.DOA,
        titleId = "Doa Sapu Jagat & Penutup Majelis",
        titleEn = "Prayer for Goodness in Both Worlds & Closing",
        repeatBadgeId = "Dibaca 1x",
        repeatBadgeEn = "Recite 1x",
        noteId = "Doa penutup rangkaian wirid dan doa berjamaah setelah sholat fardhu.",
        noteEn = "Closing supplication concluding the post-prayer remembrance session.",
        arabicText = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ، سُبْحَانَ رَبِّكَ رَبِّ الْعِزَّةِ عَمَّا يَصِفُوْنَ وَسَلَامٌ عَلَى الْمُرْسَلِيْنَ وَالْحَمْدُ لِلّٰهِ رَبِّ الْعَالَمِيْنَ",
        latinText = "Rabbanā ātinā fid-dunyā ḥasanatan wa fil-ākhirati ḥasanatan wa qinā ‘ażāban-nār. Subḥāna rabbika rabbil-‘izzati ‘ammā yaṣifūn wa salāmun ‘alal-mursalīn wal-ḥamdu lillāhi rabbil-‘ālamīn.",
        translationId = "Ya Tuhan kami, berilah kami kebaikan di dunia dan kebaikan di akhirat, serta lindungilah kami dari siksa api neraka. Maha Suci Tuhanmu Yang Pemilik keperkasaan dari apa yang mereka sifatkan, salam sejahtera bagi para rasul, dan segala puji bagi Allah Tuhan semesta alam.",
        translationEn = "Our Lord, grant us good in this world and good in the Hereafter, and protect us from the punishment of the Fire. Exalted is your Lord, the Lord of might, above what they describe. Peace be upon the messengers, and praise be to Allah, Lord of the worlds."
    )
)

@Composable
internal fun SholatWiridDzikirDoaTabContent(
    isEn: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    var selectedFilter by remember { mutableStateOf(WiridCategoryFilter.ALL) }

    val filteredItems = remember(selectedFilter) {
        when (selectedFilter) {
            WiridCategoryFilter.ALL -> SHOLAT_WIRID_DOA_LIST
            WiridCategoryFilter.WIRID_DZIKIR -> SHOLAT_WIRID_DOA_LIST.filter { it.category == WiridCategoryFilter.WIRID_DZIKIR }
            WiridCategoryFilter.DOA -> SHOLAT_WIRID_DOA_LIST.filter { it.category == WiridCategoryFilter.DOA }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .testTag("list_sholat_wirid_doa"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 18.dp)
    ) {
        item(key = "wirid_hero_banner") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF064E3B), Color(0xFF047857), Color(0xFF0D9488))
                        )
                    )
                    .padding(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.16f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MenuBook,
                            contentDescription = null,
                            tint = Color(0xFFFDE68A),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isEn) {
                                "Wirid, Dhikr & Post-Prayer Supplications"
                            } else {
                                "Wirid, Dzikir & Doa Setelah Sholat"
                            },
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp,
                            color = Color.White
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (isEn) {
                                "Structured Arabic, transliteration & translation to guide students cleanly after prayer."
                            } else {
                                "Panduan bacaan runtut Arab, Latin & terjemahan untuk membimbing anak asuh selepas salam."
                            },
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp,
                            color = Color(0xFFD1FAE5)
                        )
                    }
                }
            }
        }

        item(key = "wirid_filter_row") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WiridFilterPill(
                    label = if (isEn) "All (${SHOLAT_WIRID_DOA_LIST.size})" else "Semua (${SHOLAT_WIRID_DOA_LIST.size})",
                    selected = selectedFilter == WiridCategoryFilter.ALL,
                    onClick = { selectedFilter = WiridCategoryFilter.ALL },
                    testTag = "chip_wirid_filter_all",
                    modifier = Modifier.weight(1f)
                )
                WiridFilterPill(
                    label = if (isEn) "Wirid & Dhikr" else "Wirid & Dzikir",
                    selected = selectedFilter == WiridCategoryFilter.WIRID_DZIKIR,
                    onClick = { selectedFilter = WiridCategoryFilter.WIRID_DZIKIR },
                    testTag = "chip_wirid_filter_dzikir",
                    modifier = Modifier.weight(1f)
                )
                WiridFilterPill(
                    label = if (isEn) "Post-Prayer Dua" else "Doa Sholat",
                    selected = selectedFilter == WiridCategoryFilter.DOA,
                    onClick = { selectedFilter = WiridCategoryFilter.DOA },
                    testTag = "chip_wirid_filter_doa",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        items(filteredItems, key = { it.id }) { item ->
            SholatWiridDoaCard(
                item = item,
                isEn = isEn,
                onCopy = {
                    val title = if (isEn) item.titleEn else item.titleId
                    val tr = if (isEn) item.translationEn else item.translationId
                    clipboard.setText(
                        AnnotatedString("$title\n\n${item.arabicText}\n\n${item.latinText}\n\n\"$tr\"")
                    )
                    Toast.makeText(
                        context,
                        if (isEn) "Copied to clipboard" else "Bacaan disalin ke clipboard",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            )
        }
    }
}

@Composable
private fun WiridFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                fontSize = 11.5.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        shape = RoundedCornerShape(12.dp),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Color(0xFF047857),
            selectedLabelColor = Color.White,
            containerColor = Color(0xFFF8FAFC),
            labelColor = Color(0xFF334155)
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = Color(0xFFE2E8F0),
            selectedBorderColor = Color(0xFF047857)
        ),
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(testTag)
    )
}

@Composable
private fun SholatWiridDoaCard(
    item: SholatWiridDoaItem,
    isEn: Boolean,
    onCopy: () -> Unit
) {
    val isDoa = item.category == WiridCategoryFilter.DOA
    val accentColor = if (isDoa) Color(0xFF4338CA) else Color(0xFF047857)
    val badgeBg = if (isDoa) Color(0xFFEEF2FF) else Color(0xFFECFDF5)
    val cardBorder = if (isDoa) Color(0xFFC7D2FE) else Color(0xFFA7F3D0)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_${item.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                ) {
                    Text(
                        text = item.orderNumber.toString(),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isEn) item.titleEn else item.titleId,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(top = 3.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = badgeBg
                        ) {
                            Text(
                                text = if (isDoa) {
                                    if (isEn) "Supplication" else "Doa Setelah Sholat"
                                } else {
                                    if (isEn) "Wirid & Dhikr" else "Wirid & Dzikir"
                                },
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = accentColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color(0xFFFEF3C7)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color(0xFFB45309),
                                    modifier = Modifier.size(11.dp)
                                )
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = if (isEn) item.repeatBadgeEn else item.repeatBadgeId,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFB45309)
                                )
                            }
                        }
                    }
                }

                IconButton(
                    onClick = onCopy,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("btn_copy_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = if (isEn) "Copy recitation" else "Salin bacaan",
                        tint = Color(0xFF64748B),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isDoa) Color(0xFFF8FAFF) else Color(0xFFF5FBF8),
                border = BorderStroke(1.dp, if (isDoa) Color(0xFFE0E7FF) else Color(0xFFD1FAE5)),
                modifier = Modifier.fillMaxWidth()
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = item.arabicText,
                        fontSize = 20.sp,
                        lineHeight = 35.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF0F172A),
                        textAlign = TextAlign.Start,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp)
                    )
                }
            }

            Text(
                text = item.latinText,
                fontSize = 12.5.sp,
                lineHeight = 18.5.sp,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Medium,
                color = accentColor
            )

            HorizontalDivider(color = Color(0xFFE2E8F0))

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (isEn) item.translationEn else item.translationId,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = Color(0xFF334155)
                )
                Text(
                    text = if (isEn) item.noteEn else item.noteId,
                    fontSize = 11.sp,
                    lineHeight = 15.5.sp,
                    color = Color(0xFF64748B)
                )
            }
        }
    }
}
