package com.tanivest.app.ui.screens.news

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.tanivest.app.ui.theme.*

private val newsDetailContent: Map<Int, String> = mapOf(
    1 to """
Harga gabah kering panen (GKP) di wilayah Jawa Tengah mengalami kenaikan signifikan sebesar 12% dalam sebulan terakhir, menurut data Dinas Pertanian setempat. Kenaikan ini dipicu oleh dua faktor utama: curah hujan yang merata sepanjang musim tanam dan penurunan stok nasional akibat ekspor yang meningkat ke beberapa negara ASEAN.

Para petani di Kabupaten Demak, Kudus, dan Grobogan melaporkan harga GKP sudah menyentuh angka Rp5.200 per kilogram, jauh di atas Harga Pembelian Pemerintah (HPP) yang ditetapkan sebesar Rp4.200 per kilogram. Kondisi ini memberikan margin keuntungan yang lebih lebar bagi para petani maupun investor yang menanamkan modal di sektor padi.

Analis pertanian dari Institut Pertanian Bogor (IPB), Dr. Santoso Wibowo, menyatakan bahwa tren kenaikan harga ini berpotensi berlanjut hingga kuartal ketiga tahun ini. "Stok beras di gudang Bulog saat ini berada di titik yang cukup ketat, sementara permintaan domestik terus meningkat seiring pertumbuhan populasi," ujarnya.

Bagi investor yang memiliki portofolio di proyek pertanian padi melalui platform seperti Tanivest, kondisi ini merupakan kabar baik. Proyeksi ROI untuk proyek padi di Jawa Tengah diperkirakan akan melampaui target awal yang ditetapkan di awal musim tanam.

Namun demikian, para ahli mengingatkan agar investor tetap waspada terhadap potensi volatilitas harga di akhir musim panen. Lonjakan produksi yang terlalu besar dalam waktu singkat bisa menekan harga kembali ke level normal atau bahkan di bawahnya. Diversifikasi portofolio ke komoditas lain seperti jagung, kedelai, atau hortikultura tetap menjadi strategi yang disarankan.
    """.trimIndent(),

    2 to """
Ekspor kopi robusta asal Sumatera mencatatkan rekor baru dengan peningkatan volume sebesar 30% dibandingkan periode yang sama tahun lalu. Data dari Asosiasi Eksportir Kopi Indonesia (AEKI) menunjukkan bahwa permintaan dari pasar Eropa, terutama Italia dan Jerman, menjadi pendorong utama lonjakan ini.

Kopi robusta Sumatera dikenal memiliki cita rasa yang kuat dan kadar kafein yang tinggi, membuatnya menjadi bahan baku favorit bagi industri kopi espresso di Eropa. Harga di pasar internasional kini berada di kisaran USD 2,80 per kilogram, naik dari USD 2,15 per kilogram setahun yang lalu.

Petani kopi di Lampung, Bengkulu, dan Sumatera Selatan merasakan dampak positif langsung dari lonjakan permintaan ini. Banyak yang mulai mengadopsi praktik pertanian berkelanjutan (sustainable farming) untuk memenuhi sertifikasi yang disyaratkan pembeli Eropa, seperti Rainforest Alliance dan UTZ Certified.

Platform investasi pertanian seperti Tanivest mencatat peningkatan minat investor terhadap proyek perkebunan kopi robusta. Proyeksi ROI untuk proyek kopi yang didanai tahun ini diperkirakan berada di kisaran 14–18% per tahun, melampaui rata-rata instrumen investasi konvensional.

Para ahli menyarankan investor yang ingin masuk ke sektor ini untuk memperhatikan faktor kualitas lahan, jarak ke jalur logistik, serta rekam jejak pengelola perkebunan. Investasi jangka menengah tiga hingga lima tahun dinilai paling optimal untuk memaksimalkan keuntungan dari siklus panen kopi robusta.
    """.trimIndent(),

    3 to """
Peternakan sapi perah dengan model manajemen modern berbasis teknologi Internet of Things (IoT) semakin diminati oleh investor muda di Indonesia. Model ini memungkinkan pemantauan kondisi sapi secara real-time, mulai dari suhu tubuh, aktivitas gerak, hingga produksi susu harian, melalui aplikasi di smartphone.

Dibandingkan peternakan konvensional, model ini mampu meningkatkan produktivitas susu hingga 40% karena pengelolaan pakan yang lebih presisi dan deteksi dini penyakit yang lebih akurat. Peternakan di Boyolali dan Batu yang telah mengadopsi teknologi ini melaporkan penurunan angka kematian ternak sebesar 60%.

Investor yang berpartisipasi dalam proyek peternakan sapi perah modern di Tanivest mendapatkan keuntungan dari penjualan susu segar ke industri pengolahan dairy, seperti pabrik keju, yoghurt, dan susu pasteurisasi. Permintaan produk dairy premium dalam negeri terus tumbuh seiring meningkatnya kesadaran masyarakat terhadap gaya hidup sehat.

Dr. Agung Prasetyo dari Fakultas Peternakan Universitas Gadjah Mada menjelaskan bahwa tren ini sejalan dengan program pemerintah untuk meningkatkan swasembada susu nasional. Saat ini Indonesia masih mengimpor sekitar 80% kebutuhan susu dari luar negeri, sehingga peluang pasar domestik masih sangat besar.

Modal awal untuk membangun peternakan IoT memang lebih tinggi dibanding konvensional, namun dengan sistem bagi hasil yang transparan dan tenor investasi yang jelas, para investor startup melihat ini sebagai peluang yang menarik dan berkelanjutan.
    """.trimIndent(),

    4 to """
Perkebunan teh organik di kawasan Garut, Jawa Barat, berhasil meraih tonggak sejarah baru dengan mendapatkan sertifikasi organik internasional dari lembaga Ecocert berbasis Prancis. Pencapaian ini membuka pintu ekspor langsung ke pasar Eropa, terutama Jerman dan Belanda, yang merupakan konsumen teh organik terbesar di dunia.

Proses sertifikasi memakan waktu hampir dua tahun dan melibatkan audit ketat terhadap seluruh rantai produksi, mulai dari pengelolaan lahan bebas pestisida, proses pemetikan, hingga metode pengeringan daun teh. Koperasi petani teh Garut yang terlibat kini mampu menjual produknya dengan harga premium, yakni EUR 8–12 per kilogram di pasar Eropa, jauh di atas harga teh konvensional.

Budi Santosa, ketua koperasi petani teh Garut, menyatakan bahwa ekspor perdana sebesar 5 ton dilakukan pada bulan April lalu dan mendapat sambutan positif dari buyer di Hamburg. "Mereka sangat tertarik dengan profil rasa teh hijau organik kami yang unik dan berminat menambah volume pembelian untuk tahun depan," kata Budi.

Bagi investor Tanivest yang memiliki portofolio di proyek perkebunan teh Garut, berita ini menjadi validasi atas keputusan investasi mereka. Proyeksi pendapatan tahunan proyek ini direvisi naik mengikuti harga jual yang lebih tinggi di pasar ekspor.

Pemerintah Kabupaten Garut berencana memfasilitasi proses sertifikasi serupa untuk perkebunan teh lain di kawasan tersebut guna mendorong pertumbuhan ekspor produk pertanian premium dari daerah.
    """.trimIndent(),

    5 to """
Balai Penelitian Tanaman Pangan Kementerian Pertanian resmi merilis varietas jagung manis terbaru bernama "Swadaya Mas 3" yang diklaim mampu menghasilkan panen hingga tiga kali lipat dibandingkan varietas lokal biasa dalam kondisi lahan optimal. Pengujian selama dua musim tanam di tiga provinsi — Jawa Timur, Sulawesi Selatan, dan Nusa Tenggara Barat — menunjukkan hasil yang konsisten.

Varietas ini unggul dalam ketahanan terhadap penyakit bulai (Peronosclerospora maydis), yang selama ini menjadi momok bagi petani jagung di Indonesia. Selain itu, Swadaya Mas 3 memiliki masa panen yang lebih singkat, yakni 65 hari dibanding rata-rata 80 hari varietas konvensional, sehingga petani bisa melakukan tiga kali tanam dalam setahun.

Kepala Balai Penelitian, Dr. Hendra Kurniawan, menjelaskan bahwa varietas ini dikembangkan selama enam tahun melalui program pemuliaan tanaman yang melibatkan kolaborasi dengan universitas pertanian terkemuka di Asia Tenggara. "Kami optimistis varietas ini bisa meningkatkan produksi jagung nasional secara signifikan dalam lima tahun ke depan," ujarnya.

Investor yang menanamkan modal di proyek pertanian jagung manis melalui Tanivest berpotensi menikmati keuntungan berlipat ganda dengan adopsi varietas ini. Beberapa pengelola proyek sudah menyatakan ketertarikan untuk beralih ke Swadaya Mas 3 mulai musim tanam berikutnya.

Benih Swadaya Mas 3 akan mulai tersedia secara komersial melalui jaringan distributor resmi Kementerian Pertanian pada bulan Juli mendatang dengan harga yang terjangkau untuk petani kecil.
    """.trimIndent(),

    6 to """
Teknologi budidaya ikan nila menggunakan sistem bioflok kini semakin banyak diminati oleh para investor dan pembudidaya ikan dari wilayah Jabodetabek. Sistem ini memanfaatkan komunitas mikroorganisme yang ditumbuhkan di dalam air kolam untuk mendaur ulang limbah organik menjadi sumber pakan tambahan bagi ikan, sehingga efisiensi pakan meningkat drastis.

Riset dari Balai Riset Perikanan Budidaya Air Tawar menunjukkan bahwa sistem bioflok mampu menghemat penggunaan pakan komersial hingga 35% dibanding metode konvensional. Selain itu, kepadatan tebar ikan dapat ditingkatkan hingga 200 ekor per meter kubik air, empat kali lebih padat dari sistem tradisional, tanpa mengorbankan kualitas air dan kesehatan ikan.

Pak Andi Nugroho, seorang pembudidaya ikan di Bogor yang sudah menerapkan sistem bioflok selama dua tahun, mengaku pendapatannya meningkat 2,5 kali lipat setelah beralih dari kolam tanah konvensional. "Modal awalnya memang lebih besar untuk instalasi aerator dan persiapan bakteri starter, tapi balik modalnya cepat, sekitar 8–10 bulan," paparnya.

Platform Tanivest memiliki beberapa proyek budidaya ikan nila bioflok yang sedang berjalan dengan target produksi yang menjanjikan. ROI tahunan proyek-proyek ini diproyeksikan berada di kisaran 16–20%, dengan risiko yang relatif terkontrol berkat pengelolaan sistem yang terstandarisasi.

Para ahli perikanan menyarankan calon investor untuk memastikan pengelola proyek memiliki kompetensi teknis yang memadai dalam manajemen kualitas air dan penanganan biosecurity, mengingat kepadatan ikan yang tinggi dalam sistem bioflok memerlukan monitoring intensif.
    """.trimIndent(),

    7 to """
Kementerian Pertanian melalui Badan Pengelola Dana Perkebunan Kelapa Sawit (BPDPKS) resmi memperpanjang program subsidi replanting atau peremajaan sawit rakyat hingga akhir tahun 2026. Anggaran yang dialokasikan mencapai Rp2,4 triliun, meningkat 40% dibanding alokasi periode sebelumnya.

Program ini menyasar petani plasma dan petani mandiri yang memiliki lahan kelapa sawit berusia di atas 25 tahun atau dengan produktivitas tandan buah segar (TBS) di bawah 10 ton per hektare per tahun. Setiap petani yang memenuhi syarat berhak mendapatkan subsidi sebesar Rp30 juta per hektare untuk biaya pembongkaran tanaman tua dan penanaman bibit unggul bersertifikat.

Replanting dengan bibit unggul bersertifikat terbukti mampu meningkatkan produktivitas TBS hingga 25–30 ton per hektare per tahun, dibandingkan 8–12 ton dari tanaman tua yang sudah melampaui usia produktif optimal. Dengan harga TBS saat ini di kisaran Rp2.200 per kilogram, peningkatan produktivitas ini memberikan dampak ekonomi yang sangat signifikan bagi petani.

Investor Tanivest yang memiliki portofolio di proyek perkebunan kelapa sawit di wilayah Sumatera dan Kalimantan dapat memantau apakah proyek yang mereka danai memenuhi syarat untuk mendapatkan subsidi ini. Jika ya, biaya operasional proyek akan turun secara substansial dan berpotensi meningkatkan return yang diterima investor.

Proses pengajuan subsidi dilakukan melalui kantor dinas perkebunan kabupaten setempat dengan membawa dokumen kepemilikan lahan, identitas petani, dan rekomendasi dari kelompok tani atau koperasi terdaftar.
    """.trimIndent(),

    8 to """
Pasokan ayam broiler nasional terpantau dalam kondisi stabil menjelang hari raya, berkat koordinasi yang baik antara perusahaan integrator, peternak mitra, dan pemerintah dalam menjaga keseimbangan antara pasokan dan permintaan. Kementerian Pertanian memastikan tidak akan terjadi kelangkaan seperti yang sempat terjadi dua tahun lalu.

Peternak mitra dari berbagai perusahaan integrator besar melaporkan peningkatan permintaan sekitar 20% dibandingkan bulan normal. Permintaan ini berasal dari sektor restoran, katering, dan rumah tangga yang meningkat tajam menjelang musim mudik dan perayaan hari raya. Harga di tingkat peternak berada di kisaran Rp19.500–Rp20.500 per kilogram hidup, masih dalam batas wajar.

Direktur Jenderal Peternakan dan Kesehatan Hewan, Dr. Nasrullah, menyatakan bahwa stok day-old chick (DOC) untuk periode lebaran sudah diamankan sejak dua bulan lalu. "Kami sudah melakukan koordinasi intensif dengan semua pemangku kepentingan. Pasokan aman dan masyarakat tidak perlu khawatir," tegasnya dalam konferensi pers.

Bagi investor Tanivest yang berpartisipasi dalam proyek peternakan ayam broiler, musim menjelang hari raya secara historis memberikan lonjakan pendapatan yang signifikan. Proyeksi distribusi hasil investasi untuk kuartal ini diharapkan lebih tinggi dari rata-rata kuartal sebelumnya.

Para ekonom pertanian mengingatkan bahwa volatilitas harga ayam broiler cenderung tinggi dan dipengaruhi banyak faktor eksternal seperti harga jagung pakan, nilai tukar rupiah, dan fluktuasi harga DOC global. Diversifikasi tetap menjadi kunci strategi investasi yang prudent di sektor peternakan unggas.
    """.trimIndent()
)

@Composable
fun NewsDetailScreen(navController: NavController, newsId: Int) {
    val news    = staticNewsList.find { it.id == newsId }
    val content = newsDetailContent[newsId] ?: "Konten artikel tidak tersedia."

    Scaffold(
        containerColor = OffWhite,
        topBar = {
            Row(
                modifier          = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Kembali", tint = TextPrimary)
                }
                Text(
                    text       = "Detail Berita",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize   = 17.sp,
                    color      = TextPrimary
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            // Gambar / Hero banner
            Box(
                modifier         = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .background(GreenSurface),
                contentAlignment = Alignment.Center
            ) {
                Text(news?.emoji ?: "📰", fontSize = 80.sp)
                // Badge kategori
                if (news != null) {
                    Surface(
                        modifier = Modifier.align(Alignment.TopStart).padding(16.dp),
                        shape    = RoundedCornerShape(8.dp),
                        color    = GreenPrimary
                    ) {
                        Text(
                            text       = news.category,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize   = 11.sp,
                            color      = White,
                            modifier   = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(20.dp)) {
                // Judul
                Text(
                    text       = news?.title ?: "Judul tidak tersedia",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize   = 20.sp,
                    color      = TextPrimary,
                    lineHeight = 28.sp
                )

                Spacer(Modifier.height(10.dp))

                // Tanggal
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = GreenMint
                    ) {
                        Text(
                            text       = news?.date ?: "",
                            fontFamily = Poppins,
                            fontSize   = 11.sp,
                            color      = GreenPrimary,
                            modifier   = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                Divider(color = OffWhite, thickness = 1.dp)

                Spacer(Modifier.height(16.dp))

                // Teks artikel panjang
                Text(
                    text       = content,
                    fontFamily = Poppins,
                    fontSize   = 14.sp,
                    color      = TextPrimary,
                    lineHeight = 24.sp
                )

                Spacer(Modifier.height(32.dp))
            }
        }
    }
}