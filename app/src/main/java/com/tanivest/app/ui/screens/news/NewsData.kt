package com.tanivest.app.ui.screens.news

data class NewsItem(
    val id: Int,
    val emoji: String,
    val title: String,
    val summary: String,
    val date: String,
    val category: String
)

val staticNewsList = listOf(
    NewsItem(
        id       = 1,
        emoji    = "🌾",
        title    = "Harga Gabah Naik 12% di Jawa Tengah",
        summary  = "Petani padi di Jawa Tengah menikmati kenaikan harga gabah kering panen yang signifikan berkat cuaca yang mendukung dan penurunan stok nasional.",
        date     = "28 Mei 2025",
        category = "Pertanian"
    ),
    NewsItem(
        id       = 2,
        emoji    = "🫐",
        title    = "Ekspor Kopi Robusta Meningkat 30%",
        summary  = "Permintaan pasar internasional terhadap kopi robusta asal Sumatera terus meningkat. Para investor perkebunan kopi diprediksi menikmati ROI di atas rata-rata.",
        date     = "25 Mei 2025",
        category = "Perkebunan"
    ),
    NewsItem(
        id       = 3,
        emoji    = "🐄",
        title    = "Peternakan Sapi Perah Modern Jadi Tren",
        summary  = "Model peternakan sapi perah modern dengan teknologi IoT mulai menarik minat investor muda. Produktivitas susu meningkat hingga 40% dibanding metode konvensional.",
        date     = "22 Mei 2025",
        category = "Peternakan"
    ),
    NewsItem(
        id       = 4,
        emoji    = "🌿",
        title    = "Teh Organik Garut Tembus Pasar Eropa",
        summary  = "Perkebunan teh organik di Garut berhasil mendapatkan sertifikasi internasional dan mulai mengekspor ke Jerman dan Belanda, membuka peluang investasi baru.",
        date     = "20 Mei 2025",
        category = "Perkebunan"
    ),
    NewsItem(
        id       = 5,
        emoji    = "🌽",
        title    = "Jagung Manis Varietas Unggul Hasilkan 3x Lipat",
        summary  = "Balai Penelitian Tanaman Pangan merilis varietas jagung manis terbaru yang mampu menghasilkan panen hingga tiga kali lipat dibanding varietas biasa dalam kondisi lahan optimal.",
        date     = "17 Mei 2025",
        category = "Pertanian"
    ),
    NewsItem(
        id       = 6,
        emoji    = "🐟",
        title    = "Budidaya Ikan Nila di Sistem Bioflok Kian Diminati",
        summary  = "Sistem bioflok pada budidaya ikan nila terbukti menghemat pakan 35% dan meningkatkan kepadatan tebar. Investor dari Jabodetabek mulai melirik sektor ini.",
        date     = "14 Mei 2025",
        category = "Peternakan"
    ),
    NewsItem(
        id       = 7,
        emoji    = "🥥",
        title    = "Kelapa Sawit Rakyat Terima Subsidi Replanting",
        summary  = "Pemerintah memperpanjang program subsidi replanting kelapa sawit rakyat hingga 2026 dengan anggaran Rp2,4 triliun. Petani plasma dan mandiri bisa mengajukan melalui BPDPKS.",
        date     = "11 Mei 2025",
        category = "Perkebunan"
    ),
    NewsItem(
        id       = 8,
        emoji    = "🐔",
        title    = "Harga Ayam Broiler Stabil Jelang Lebaran",
        summary  = "Pasokan ayam broiler nasional terpantau stabil menjelang hari raya. Peternak mitra integrator melaporkan peningkatan permintaan 20% dibanding bulan lalu.",
        date     = "8 Mei 2025",
        category = "Peternakan"
    )
)