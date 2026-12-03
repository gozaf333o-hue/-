package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CellTower
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.IslamicEncyclopediaCatalog
import com.example.data.ProphetStoriesCatalog
import com.example.data.QuranCatalog
import com.example.localization.LocalAppStrings
import com.example.model.EncyclopediaSection
import com.example.model.SavedPilgrimSpot
import com.example.model.ScholarEntry
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.SanctuaryBorder
import com.example.ui.theme.SanctuaryCard
import com.example.ui.theme.SanctuaryDeep
import com.example.ui.theme.SanctuaryElevated
import com.example.ui.theme.SanctuaryEmerald
import com.example.ui.theme.SanctuaryGold
import com.example.ui.theme.SanctuaryGoldBright
import com.example.ui.theme.SanctuaryIvory
import com.example.ui.theme.SanctuarySage

@Composable
fun EncyclopediaHubScreen(
    selectedSection: EncyclopediaSection,
    playingScholarEntryId: String?,
    savedPilgrimSpots: List<SavedPilgrimSpot>,
    onSelectSection: (EncyclopediaSection) -> Unit,
    onToggleScholarAudio: (ScholarEntry) -> Unit,
    onSavePilgrimSpot: (name: String, categoryLabel: String, notes: String, latitude: Double, longitude: Double, photoFileName: String?) -> Unit,
    onDeletePilgrimSpot: (spotId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    Column(modifier = modifier.fillMaxSize()) {
        // Section Selector Bar
        Surface(
            color = SanctuaryCard,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EncyclopediaSection.entries.forEach { section ->
                    val selected = section == selectedSection
                    val icon = when (section) {
                        EncyclopediaSection.NOOR_DARB -> Icons.Rounded.AutoStories
                        EncyclopediaSection.HARAMAIN_MAPS -> Icons.Rounded.Map
                        EncyclopediaSection.MY_LOCATION -> Icons.Rounded.Place
                        EncyclopediaSection.PILGRIM_TRANSLATOR -> Icons.Rounded.Translate
                        EncyclopediaSection.TELECOM_CARRIERS -> Icons.Rounded.CellTower
                        EncyclopediaSection.ADHKAR_SABAH_MASAA -> Icons.Rounded.WbSunny
                        EncyclopediaSection.PROPHETS -> Icons.Rounded.PersonSearch
                        EncyclopediaSection.ANGELS_AND_NATIONS -> Icons.Rounded.Landscape
                        EncyclopediaSection.QURAN_ETHICS_CREATION -> Icons.Rounded.AutoAwesome
                        EncyclopediaSection.UMRAH -> Icons.Rounded.Explore
                        EncyclopediaSection.HAJJ -> Icons.Rounded.Terrain
                        EncyclopediaSection.SEERAH -> Icons.AutoMirrored.Rounded.MenuBook
                        EncyclopediaSection.PRAYER_GUIDES -> Icons.Rounded.Mosque
                        EncyclopediaSection.HUMAN_BODY -> Icons.Rounded.AccessibilityNew
                    }
                    val sectionLabel = when (section) {
                        EncyclopediaSection.NOOR_DARB -> strings.secNoorDarb
                        EncyclopediaSection.HARAMAIN_MAPS -> strings.secHaramainMaps
                        EncyclopediaSection.MY_LOCATION -> strings.secMyLocation
                        EncyclopediaSection.PILGRIM_TRANSLATOR -> strings.secPilgrimTranslator
                        EncyclopediaSection.TELECOM_CARRIERS -> strings.secTelecomCarriers
                        EncyclopediaSection.ADHKAR_SABAH_MASAA -> strings.secAdhkarSabahMasaa
                        EncyclopediaSection.PROPHETS -> strings.secProphets
                        EncyclopediaSection.ANGELS_AND_NATIONS -> strings.secAngelsAndNations
                        EncyclopediaSection.QURAN_ETHICS_CREATION -> strings.secQuranEthicsCreation
                        EncyclopediaSection.UMRAH -> strings.secUmrah
                        EncyclopediaSection.HAJJ -> strings.secHajj
                        EncyclopediaSection.SEERAH -> strings.secSeerah
                        EncyclopediaSection.PRAYER_GUIDES -> strings.secPrayerGuides
                        EncyclopediaSection.HUMAN_BODY -> strings.secHumanBody
                    }
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectSection(section) },
                        leadingIcon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(sectionLabel, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SanctuaryGold,
                            selectedLabelColor = SanctuaryDeep,
                            selectedLeadingIconColor = SanctuaryDeep,
                            containerColor = SanctuaryElevated,
                            labelColor = SanctuaryIvory,
                            iconColor = SanctuaryGoldBright
                        ),
                        modifier = Modifier.testTag("encyclopedia_tab_${section.name.lowercase()}")
                    )
                }
            }
        }

        when (selectedSection) {
            EncyclopediaSection.NOOR_DARB -> {
                NoorAlaAlDarbScreen(
                    playingEntryId = playingScholarEntryId,
                    onToggleAudio = onToggleScholarAudio
                )
            }
            EncyclopediaSection.HARAMAIN_MAPS -> {
                HaramainMapsScreen()
            }
            EncyclopediaSection.MY_LOCATION -> {
                MySavedLocationScreen(
                    savedSpots = savedPilgrimSpots,
                    onSaveSpot = onSavePilgrimSpot,
                    onDeleteSpot = onDeletePilgrimSpot
                )
            }
            EncyclopediaSection.PILGRIM_TRANSLATOR -> {
                PilgrimTranslatorScreen()
            }
            EncyclopediaSection.TELECOM_CARRIERS -> {
                TelecomCarriersScreen()
            }
            EncyclopediaSection.ADHKAR_SABAH_MASAA -> {
                AdhkarSabahMasaaScreen()
            }
            EncyclopediaSection.PROPHETS -> {
                ProphetsSection()
            }
            EncyclopediaSection.ANGELS_AND_NATIONS -> {
                AngelsAndNationsScreen()
            }
            EncyclopediaSection.QURAN_ETHICS_CREATION -> {
                QuranCreationEthicsScreen()
            }
            EncyclopediaSection.UMRAH -> {
                UmrahSection()
            }
            EncyclopediaSection.HAJJ -> {
                HajjSection()
            }
            EncyclopediaSection.SEERAH -> {
                SeerahSection()
            }
            EncyclopediaSection.PRAYER_GUIDES -> {
                PrayerGuidesSection()
            }
            EncyclopediaSection.HUMAN_BODY -> {
                HumanBodySignsSection()
            }
        }
    }
}

@Composable
private fun SeerahSection() {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        val q = query.trim()
        if (q.isBlank()) {
            IslamicEncyclopediaCatalog.seerahChapters
        } else {
            IslamicEncyclopediaCatalog.seerahChapters.filter {
                it.eraTitle.contains(q) ||
                    it.summary.contains(q) ||
                    it.keyEvents.any { ev -> ev.contains(q) }
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("ابحث في السيرة النبوية (حراء، الهجرة، بدر، فتح مكة، حجة الوداع...)") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "بحث في السيرة النبوية",
                    tint = SanctuaryGold
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SanctuaryGold,
                unfocusedBorderColor = SanctuaryBorder,
                focusedTextColor = SanctuaryIvory,
                unfocusedTextColor = SanctuaryIvory,
                focusedContainerColor = SanctuaryCard,
                unfocusedContainerColor = SanctuaryCard
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .testTag("seerah_search_input")
        )

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SanctuaryEmerald,
                    border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "السيرة النبوية الشريفة كاملة ﷺ",
                            fontFamily = AmiriFontFamily,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold,
                            color = SanctuaryGoldBright
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "من المولد المبارك والنشأة إلى البعثة والهجرة والغزوات وفتح مكة وحجة الوداع والوفاة وشمائله ﷺ.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SanctuaryIvory
                        )
                    }
                }
            }

            items(filtered, key = { it.number }) { chapter ->
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SanctuaryCard,
                    border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(SanctuaryGold.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = QuranCatalog.toArabicDigits(chapter.number),
                                    color = SanctuaryGoldBright,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.size(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = chapter.eraTitle,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SanctuaryGoldBright
                                )
                                Text(
                                    text = chapter.periodLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SanctuarySage
                                )
                            }
                        }

                        HorizontalDivider(color = SanctuaryBorder)

                        Text(
                            text = chapter.summary,
                            fontFamily = AmiriFontFamily,
                            fontSize = 18.sp,
                            lineHeight = 30.sp,
                            color = SanctuaryIvory
                        )

                        Text(
                            text = "أبرز المحطات والأحداث:",
                            style = MaterialTheme.typography.labelMedium,
                            color = SanctuaryGoldBright,
                            fontWeight = FontWeight.Bold
                        )
                        chapter.keyEvents.forEach { event ->
                            Text(
                                text = event,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SanctuaryIvory
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SanctuaryEmerald.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = chapter.lessonsAndEvidence,
                                fontFamily = AmiriFontFamily,
                                fontSize = 17.sp,
                                lineHeight = 27.sp,
                                color = SanctuaryGoldBright,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrayerGuidesSection() {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "تعليم صفة الصلوات (الفريضة، الميت، الاستسقاء، العيد)",
                style = MaterialTheme.typography.titleMedium,
                color = SanctuaryGoldBright,
                fontWeight = FontWeight.Bold
            )
        }
        items(IslamicEncyclopediaCatalog.prayerGuides, key = { it.id }) { guide ->
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SanctuaryCard,
                border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = guide.title,
                        fontFamily = AmiriFontFamily,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = SanctuaryGoldBright
                    )
                    Text(
                        text = guide.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SanctuarySage
                    )
                    HorizontalDivider(color = SanctuaryBorder)
                    guide.steps.forEach { step ->
                        Text(
                            text = step,
                            fontFamily = AmiriFontFamily,
                            fontSize = 18.sp,
                            lineHeight = 29.sp,
                            color = SanctuaryIvory
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SanctuaryEmerald.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = guide.rulingNote,
                            style = MaterialTheme.typography.labelMedium,
                            color = SanctuaryGoldBright,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProphetsSection() {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        val q = query.trim()
        if (q.isBlank()) {
            IslamicEncyclopediaCatalog.all25Prophets
        } else {
            IslamicEncyclopediaCatalog.all25Prophets.filter { prophet ->
                val detail = ProphetStoriesCatalog.detailsByNumber[prophet.number]
                prophet.name.contains(q) ||
                    prophet.commandFromAllah.contains(q) ||
                    prophet.title.contains(q) ||
                    (detail?.craftOrProfession?.contains(q) == true) ||
                    (detail?.storyNarrative?.contains(q) == true)
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("ابحث باسم النبي أو قصته أو صناعته (إدريس الخياطة، داود، نوح...)") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "بحث في قصص الأنبياء وصناعاتهم",
                    tint = SanctuaryGold
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SanctuaryGold,
                unfocusedBorderColor = SanctuaryBorder,
                focusedTextColor = SanctuaryIvory,
                unfocusedTextColor = SanctuaryIvory,
                focusedContainerColor = SanctuaryCard,
                unfocusedContainerColor = SanctuaryCard
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .testTag("prophets_search_input")
        )

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SanctuaryEmerald,
                    border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "أسماء الرسل والأنبياء الـ ٢٥ في القرآن بالكامل وقصصهم وصناعاتهم",
                            fontFamily = AmiriFontFamily,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                            color = SanctuaryGoldBright
                        )
                        Text(
                            text = "أولو العزم الخمسة من الرسل: ${ProphetStoriesCatalog.uluAlAzmMessengers.joinToString(" • ")}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SanctuaryIvory,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "القائمة الكاملة: " + IslamicEncyclopediaCatalog.all25Prophets.joinToString("، ") {
                                it.name.substringBefore(" عليه").substringBefore(" صلى")
                            },
                            style = MaterialTheme.typography.labelMedium,
                            lineHeight = 20.sp,
                            color = SanctuaryGoldBright
                        )
                    }
                }
            }

            items(filtered, key = { it.number }) { prophet ->
                val storyDetail = ProphetStoriesCatalog.detailsByNumber[prophet.number]
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SanctuaryCard,
                    border = BorderStroke(1.dp, SanctuaryBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(SanctuaryGold.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = QuranCatalog.toArabicDigits(prophet.number),
                                    color = SanctuaryGoldBright,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.size(10.dp))
                            Column {
                                Text(
                                    text = prophet.name,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SanctuaryGoldBright
                                )
                                Text(
                                    text = prophet.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SanctuarySage
                                )
                            }
                        }

                        if (storyDetail != null) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SanctuaryElevated,
                                border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Build,
                                        contentDescription = null,
                                        tint = SanctuaryGoldBright,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "صناعته ومهنته: ${storyDetail.craftOrProfession}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = SanctuaryGoldBright,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = SanctuaryBorder)

                        if (storyDetail != null) {
                            Text(
                                text = "قصته في القرآن:",
                                style = MaterialTheme.typography.labelMedium,
                                color = SanctuaryGoldBright,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = storyDetail.storyNarrative,
                                fontFamily = AmiriFontFamily,
                                fontSize = 18.sp,
                                lineHeight = 29.sp,
                                color = SanctuaryIvory
                            )
                        }

                        Text(
                            text = "رسالته وأمر الله له:",
                            style = MaterialTheme.typography.labelMedium,
                            color = SanctuaryGoldBright,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = prophet.commandFromAllah,
                            style = MaterialTheme.typography.bodyMedium,
                            lineHeight = 22.sp,
                            color = SanctuarySage
                        )

                        if (storyDetail != null) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SanctuaryEmerald.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "العبرة المستفادة: ${storyDetail.keyLesson}",
                                    style = MaterialTheme.typography.labelMedium,
                                    lineHeight = 20.sp,
                                    color = SanctuaryGoldBright,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        Text(
                            text = "المرجع: ${prophet.quranReference}",
                            style = MaterialTheme.typography.labelMedium,
                            color = SanctuarySage
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HumanBodySignsSection() {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SanctuaryEmerald,
                border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "آيات الله في خلق الإنسان وعدد أعضائه",
                        fontFamily = AmiriFontFamily,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        color = SanctuaryGoldBright
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "﴿وَفِي أَنفُسِكُمْ ۚ أَفَلَا تُبْصِرُونَ﴾ — تأمل عظمة الخالق في أرقام وتفاصيل جسم الإنسان.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SanctuaryIvory
                    )
                }
            }
        }

        items(IslamicEncyclopediaCatalog.humanBodySigns, key = { it.id }) { sign ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SanctuaryCard,
                border = BorderStroke(1.dp, SanctuaryBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = sign.organTitle,
                            fontFamily = AmiriFontFamily,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = SanctuaryGoldBright
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SanctuaryGold.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = sign.countLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = SanctuaryGoldBright,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = sign.detail,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SanctuaryIvory
                    )
                    HorizontalDivider(color = SanctuaryBorder)
                    Text(
                        text = sign.quranOrHadith,
                        fontFamily = AmiriFontFamily,
                        fontSize = 17.sp,
                        lineHeight = 27.sp,
                        color = SanctuarySage
                    )
                }
            }
        }
    }
}
