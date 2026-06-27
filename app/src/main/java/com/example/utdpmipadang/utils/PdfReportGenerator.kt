package com.example.utdpmipadang.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.widget.Toast
import com.example.utdpmipadang.R
import com.example.utdpmipadang.data.remote.AdminLog
import com.example.utdpmipadang.data.remote.AdminUser
import com.example.utdpmipadang.data.remote.BloodDistribution
import com.example.utdpmipadang.data.remote.BloodStock
import com.example.utdpmipadang.data.remote.BloodStockHistory
import com.example.utdpmipadang.data.remote.DistributionReportItem
import com.example.utdpmipadang.data.remote.Donor
import com.example.utdpmipadang.data.remote.UrgentRequest
import com.example.utdpmipadang.data.remote.User
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.utdpmipadang.data.remote.PMIHistoryItem
import com.example.utdpmipadang.data.remote.DonorActivityReportResponse
import com.example.utdpmipadang.utils.PdfExporter.sharePdf
import kotlin.collections.mapIndexed
import com.example.utdpmipadang.data.remote.StockHistory


object PdfReportGenerator {

    // =========================
    // 🔧 CONFIG
    // =========================
    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842

    private const val MARGIN = 32f
    private const val ROW_HEIGHT = 28f
    private const val HEADER_HEIGHT = 30f

    // =========================
    // 🔴 HISTORY REPORT
    // =========================
    fun generateHistoryPdf(
        context: Context,
        history: List<PMIHistoryItem>
    ): File {

        val pdfDocument = PdfDocument()

        val pageInfo = PdfDocument.PageInfo.Builder(842, 595, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        val titlePaint = Paint().apply {
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
        }

        val headerPaint = Paint().apply {
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
        }

        val normalPaint = Paint().apply {
            textSize = 10f
        }

        val linePaint = Paint().apply {
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }

        // ================= HEADER =================
        canvas.drawText("REKAP DATA PMI", 320f, 50f, titlePaint)

        val dateNow = SimpleDateFormat(
            "dd MMM yyyy HH:mm",
            Locale.getDefault()
        ).format(Date())

        canvas.drawText("Tanggal Cetak: $dateNow", 30f, 90f, normalPaint)

        var y = 130f

        // =========================================================
        // 🩸 TABLE A - STOCK DARAH
        // =========================================================

        canvas.drawText("A. STOCK DARAH", 30f, y, headerPaint)
        y += 20f

        val stockHeaders = listOf(
            "No",
            "Gol Darah",
            "Jumlah",
            "Keterangan",
            "Waktu",
            "Petugas",
            "Alasan"
        )

        val stockWidths = listOf(
            35f, 80f, 70f, 90f, 120f, 90f, 120f
        )

        val stockData = history.filter {
            it.type.equals("stock", true)
        }

        val stockRows = stockData.mapIndexed { index, item ->

            val golDarah = item.title // asumsi title = gol darah (sesuai UI kamu sebelumnya)
            val jumlah = item.description // asumsi jumlah ada di description
            val keterangan = item.status // add / subtract
            val waktu = item.created_at
            val petugas = item.handled_by
            val alasan = item.reason ?: "-"

            listOf(
                (index + 1).toString(),
                golDarah,
                jumlah,
                keterangan,
                waktu,
                petugas,
                alasan
            )
        }

        y = drawSimpleTable(
            canvas,
            y,
            stockHeaders,
            stockRows,
            stockWidths,
            headerPaint,
            normalPaint,
            linePaint
        )

        y += 30f

        // =========================================================
        // 🚚 TABLE B - DISTRIBUSI DARAH
        // =========================================================

        canvas.drawText("B. DISTRIBUSI DARAH", 30f, y, headerPaint)
        y += 20f

        val distHeaders = listOf(
            "No",
            "RS Tujuan",
            "Gol Darah",
            "Jumlah",
            "Waktu"
        )

        val distWidths = listOf(
            40f, 180f, 100f, 80f, 140f
        )

        val distData = history.filter {
            it.type.equals("distribution", true)
        }

        val distRows = distData.mapIndexed { index, item ->

            val rsTujuan = item.title
            val golDarah = item.description
            val jumlah = item.status // kalau kamu simpan jumlah di status / adjust jika beda
            val waktu = item.created_at

            listOf(
                (index + 1).toString(),
                rsTujuan,
                golDarah,
                jumlah,
                waktu
            )
        }

        drawSimpleTable(
            canvas,
            y,
            distHeaders,
            distRows,
            distWidths,
            headerPaint,
            normalPaint,
            linePaint
        )

        pdfDocument.finishPage(page)

        val file = File(
            context.getExternalFilesDir(null),
            "laporan_pmi.pdf"
        )

        pdfDocument.writeTo(FileOutputStream(file))
        pdfDocument.close()

        return file
    }

    // =========================
    // 👤 USER REPORT
    // =========================
    fun generateUserReport(
        context: Context,
        users: List<User>
    ): File {

        val headers = listOf(
            "No",
            "Nama",
            "Role"
        )

        val rows = users.mapIndexed { index, user ->

            listOf(
                (index + 1).toString(),
                user.name,
                user.role_id.toString()

            )
        }

        val columnWidths = listOf(
            50f,
            280f,
            180f
        )

        return generateTablePdf(
            context = context,
            fileName = "laporan_user.pdf",
            title = "LAPORAN DATA USER",
            headers = headers,
            rows = rows,
            columnWidths = columnWidths
        )
    }

    // =========================
    // 🩸 DONOR REPORT
    // =========================
    fun generateDonorReport(
        context: Context,
        donors: List<Donor>
    ): File {

        val headers = listOf(
            "No",
            "Nama",
            "Golongan",
            "Status"
        )

        val rows = donors.mapIndexed { index, donor ->

            listOf(
                (index + 1).toString(),
                donor.name,
                donor.blood_type,
                donor.status
            )
        }

        val columnWidths = listOf(
            50f,
            240f,
            120f,
            120f
        )

        return generateTablePdf(
            context = context,
            fileName = "laporan_donor.pdf",
            title = "LAPORAN DONOR DARAH",
            headers = headers,
            rows = rows,
            columnWidths = columnWidths
        )
    }

    // =========================
    // 🔥 CORE ENGINE
    // =========================
    private fun generateTablePdf(
        context: Context,
        fileName: String,
        title: String,
        headers: List<String>,
        rows: List<List<String>>,
        columnWidths: List<Float>
    ): File {

        val pdfDocument = PdfDocument()

        val normalPaint = Paint().apply {
            textSize = 9f
            isAntiAlias = true
        }

        val boldPaint = Paint().apply {
            textSize = 10f
            typeface = Typeface.DEFAULT_BOLD
            isAntiAlias = true
        }

        val titlePaint = Paint().apply {
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            isAntiAlias = true
        }

        val smallPaint = Paint().apply {
            textSize = 10f
            isAntiAlias = true
        }

        val borderPaint = Paint().apply {
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }

        val dateNow = SimpleDateFormat(
            "dd MMM yyyy HH:mm",
            Locale.getDefault()
        ).format(Date())

        var currentPage = 1
        var yPosition = 0f

        lateinit var page: PdfDocument.Page
        lateinit var canvas: Canvas

        fun createNewPage() {

            val pageInfo = PdfDocument.PageInfo.Builder(
                PAGE_WIDTH,
                PAGE_HEIGHT,
                currentPage
            ).create()

            page = pdfDocument.startPage(pageInfo)
            canvas = page.canvas

            yPosition = MARGIN

            // 🔴 DRAW HEADER
            drawHeader(
                context = context,
                canvas = canvas,
                title = title,
                date = dateNow,
                titlePaint = titlePaint,
                smallPaint = smallPaint
            )

            // 🔥 TANGGAL DI ATAS TABEL
            canvas.drawText(
                "Tanggal Cetak : $dateNow",
                MARGIN,
                135f,
                smallPaint
            )

            yPosition = 150f

            // 🔥 TABLE HEADER
            drawTableHeader(
                canvas = canvas,
                headers = headers,
                columnWidths = columnWidths,
                paint = boldPaint,
                borderPaint = borderPaint,
                y = yPosition
            )

            yPosition += HEADER_HEIGHT
        }

        createNewPage()

        rows.forEach { row ->

            // 🔥 PAGE BREAK
            if (yPosition > PAGE_HEIGHT - 60f) {

                pdfDocument.finishPage(page)

                currentPage++

                createNewPage()
            }

            var xPosition = MARGIN

            row.forEachIndexed { index, cell ->

                val width = columnWidths[index]

                canvas.drawRect(
                    xPosition,
                    yPosition,
                    xPosition + width,
                    yPosition + ROW_HEIGHT,
                    borderPaint
                )

                canvas.drawText(
                    cell.take(35),
                    xPosition + 4f,
                    yPosition + 18f,
                    normalPaint
                )

                xPosition += width
            }

            yPosition += ROW_HEIGHT
        }

        pdfDocument.finishPage(page)

        val file = File(
            context.getExternalFilesDir(null),
            fileName
        )

        pdfDocument.writeTo(FileOutputStream(file))
        pdfDocument.close()

        return file
    }

    // =========================
    // 🟥 HEADER
    // =========================
    private fun drawHeader(
        context: Context,
        canvas: Canvas,
        title: String,
        date: String,
        titlePaint: Paint,
        smallPaint: Paint
    ) {

        // 🔴 LOGO PMI
        val logo = BitmapFactory.decodeResource(
            context.resources,
            R.drawable.logo_pmi
        )

        val scaledLogo = Bitmap.createScaledBitmap(
            logo,
            70,
            70,
            false
        )

        canvas.drawBitmap(
            scaledLogo,
            MARGIN,
            20f,
            null
        )

        // 🔥 TITLE TENGAH
        val titleWidth = titlePaint.measureText(title)

        canvas.drawText(
            title,
            (PAGE_WIDTH / 2f) - (titleWidth / 2f),
            55f,
            titlePaint
        )

        // 🔥 GARIS
        canvas.drawLine(
            MARGIN,
            95f,
            PAGE_WIDTH - MARGIN,
            95f,
            smallPaint
        )
    }

    // =========================
    // 📊 TABLE HEADER
    // =========================
    private fun drawTableHeader(
        canvas: Canvas,
        headers: List<String>,
        columnWidths: List<Float>,
        paint: Paint,
        borderPaint: Paint,
        y: Float
    ) {

        var xPosition = MARGIN

        headers.forEachIndexed { index, header ->

            val width = columnWidths[index]

            canvas.drawRect(
                xPosition,
                y,
                xPosition + width,
                y + HEADER_HEIGHT,
                borderPaint
            )

            canvas.drawText(
                header,
                xPosition + 4f,
                y + 18f,
                paint
            )

            xPosition += width
        }
    }


    fun generateRSHistoryPdf(

        context: Context,

        hospitalName: String,

        requests: List<UrgentRequest>,

        distributions: List<BloodDistribution>

    ): File {

        val headers = listOf(

            "Jenis",

            "Nama",

            "Gol",

            "Jumlah",

            "Status"
        )

        val rows = mutableListOf<List<String>>()

        requests.forEach { item ->

            rows.add(

                listOf(

                    "Request",

                    item.patient_name,

                    item.blood_type,

                    item.amount?.toString() ?: "0",

                    item.status.uppercase()
                )
            )
        }

        distributions.forEach { item ->

            rows.add(

                listOf(

                    "Distribusi",

                    item.hospital_name,

                    item.blood_type,

                    item.amount.toString(),

                    item.status.uppercase()
                )
            )
        }

        val columnWidths = listOf(

            80f,   // Jenis

            170f,  // Nama

            80f,   // Gol

            80f,   // Jumlah

            120f   // Status
        )

        return generateTablePdf(

            context = context,

            fileName = "riwayat_rumah_sakit.pdf",

            title = "RIWAYAT RUMAH SAKIT - $hospitalName",

            headers = headers,

            rows = rows,

            columnWidths = columnWidths
        )
    }

    fun generateAdminLogPdf(
        context: Context,
        logs: List<AdminLog>
    ): File {

        val headers = listOf(
            "No",
            "Aksi",
            "Deskripsi",
            "Tanggal"
        )

        val rows = logs.mapIndexed { index, log ->

            listOf(
                (index + 1).toString(),
                log.action ?: "-",
                log.description ?: "-",
                log.created_at ?: "-"
            )
        }

        val columnWidths = listOf(
            40f,   // No
            100f,  // Aksi
            240f,  // Deskripsi
            160f   // Tanggal
        )

        return generateTablePdf(
            context = context,
            fileName = "laporan_aktivitas_admin.pdf",
            title = "LAPORAN AKTIVITAS SUPER ADMIN",
            headers = headers,
            rows = rows,
            columnWidths = columnWidths
        )
    }

    private fun estimateTableHeight(
        rowCount: Int
    ): Float {

        return 15f +          // judul section
                25f +         // header tabel
                (rowCount * 25f) +
                20f           // jarak bawah
    }
    fun generateDonorActivityPdf(
        context: Context,
        report: DonorActivityReportResponse
    ): File {

        val pdfDocument = PdfDocument()

        val headerPaint = Paint().apply {
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
            isAntiAlias = true
        }

        val normalPaint = Paint().apply {
            textSize = 10f
            isAntiAlias = true
        }

        val linePaint = Paint().apply {
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }

        val dateNow = SimpleDateFormat(
            "dd MMM yyyy HH:mm",
            Locale.getDefault()
        ).format(Date())

        var pageNumber = 1

        lateinit var page: PdfDocument.Page
        lateinit var canvas: Canvas

        var y = 0f

        fun startNewPage() {

            val pageInfo = PdfDocument.PageInfo.Builder(
                842,
                595,
                pageNumber
            ).create()

            page = pdfDocument.startPage(pageInfo)

            canvas = page.canvas

            y = drawLandscapeHeader(
                context = context,
                canvas = canvas,
                title = "LAPORAN AKTIVITAS DONOR DARAH",
                date = dateNow
            )
        }

        startNewPage()

        // ========================================
// DONOR RUTIN
// ========================================

        val routineRows = report.routine.mapIndexed { index, donor ->

            listOf(
                (index + 1).toString(),
                donor.name,
                donor.blood_type,
                donor.completed_at,
                "Donor Rutin"
            )
        }

        val routineHeight =
            estimateTableHeight(routineRows.size)

        if (y + routineHeight > 470f) {

            drawLandscapeFooter(canvas)

            pdfDocument.finishPage(page)

            pageNumber++

            startNewPage()
        }

        y = drawActivityTable(

            canvas = canvas,

            startY = y,

            title = "DONOR RUTIN",

            headers = listOf(
                "No",
                "Nama",
                "Gol Darah",
                "Tanggal Donor",
                "Keterangan"
            ),

            rows = routineRows,

            headerPaint = headerPaint,

            normalPaint = normalPaint,

            linePaint = linePaint
        )


        val eventRows = report.event.mapIndexed { index, donor ->

            listOf(
                (index + 1).toString(),
                donor.name,
                donor.blood_type,
                donor.title,
                donor.completed_at
            )
        }

        val eventHeight =
            estimateTableHeight(eventRows.size)

        if (y + eventHeight > 470f) {

            drawLandscapeFooter(canvas)

            pdfDocument.finishPage(page)

            pageNumber++

            startNewPage()
        }

        y = drawActivityTable(

            canvas = canvas,

            startY = y,

            title = "DONOR EVENT",

            headers = listOf(
                "No",
                "Nama",
                "Gol Darah",
                "Event",
                "Tanggal Donor"
            ),

            rows = eventRows,

            headerPaint = headerPaint,

            normalPaint = normalPaint,

            linePaint = linePaint
        )


        val urgentRows = report.urgent.mapIndexed { index, donor ->

            listOf(
                (index + 1).toString(),
                donor.name,
                donor.blood_type,
                donor.patient_name,
                donor.completed_at
            )
        }

        val urgentHeight =
            estimateTableHeight(urgentRows.size)

        if (y + urgentHeight > 470f) {

            drawLandscapeFooter(canvas)

            pdfDocument.finishPage(page)

            pageNumber++

            startNewPage()
        }

        y = drawActivityTable(

            canvas = canvas,

            startY = y,

            title = "DONOR URGENT",

            headers = listOf(
                "No",
                "Nama",
                "Gol Darah",
                "Pasien",
                "Tanggal Donor"
            ),

            rows = urgentRows,

            headerPaint = headerPaint,

            normalPaint = normalPaint,

            linePaint = linePaint
        )

        drawLandscapeFooter(canvas)

        pdfDocument.finishPage(page)

        val file = File(
            context.getExternalFilesDir(null),
            "laporan_aktivitas_donor.pdf"
        )

        pdfDocument.writeTo(
            FileOutputStream(file)
        )

        pdfDocument.close()

        return file
    }
    private fun drawActivityTable(
        canvas: Canvas,
        startY: Float,
        title: String,
        headers: List<String>,
        rows: List<List<String>>,
        headerPaint: Paint,
        normalPaint: Paint,
        linePaint: Paint
    ): Float {

        var y = startY

        canvas.drawText(
            title,
            30f,
            y,
            headerPaint
        )

        y += 15f

        val columnWidths = listOf(
            40f,
            170f,
            90f,
            200f,
            180f
        )

        var x = 30f

        headers.forEachIndexed { index, header ->

            canvas.drawRect(
                x,
                y,
                x + columnWidths[index],
                y + 25f,
                linePaint
            )

            canvas.drawText(
                header,
                x + 5f,
                y + 17f,
                headerPaint
            )

            x += columnWidths[index]
        }

        y += 25f

        rows.forEach { row ->

            x = 30f

            row.forEachIndexed { index, cell ->

                canvas.drawRect(
                    x,
                    y,
                    x + columnWidths[index],
                    y + 25f,
                    linePaint
                )

                canvas.drawText(
                    cell.take(25),
                    x + 5f,
                    y + 17f,
                    normalPaint
                )

                x += columnWidths[index]
            }

            y += 25f
        }

        return y + 20f
    }


    fun generateRsDistributionPdf(
        context: Context,
        list: List<BloodDistribution>
    ): File {

        val headers = listOf(
            "No",
            "Tgl Distribusi",
            "Tgl Diterima",
            "Penerima",
            "Gol",
            "Jml"
        )

        val rows = list.mapIndexed { index, item ->

            listOf(
                (index + 1).toString(),
                item.distributed_at ?: "-",
                item.received_at ?: "-",
                item.receiver_name ?: "-",
                item.blood_type,
                item.amount.toString()
            )
        }

        val columnWidths = listOf(
            40f,
            140f,
            140f,
            180f,
            80f,
            60f
        )

        return generateLandscapeTablePdf(

            context = context,

            fileName = "laporan_distribusi_rs.pdf",

            title = "LAPORAN DISTRIBUSI DARAH",

            headers = headers,

            rows = rows,

            columnWidths = columnWidths
        )
    }


    fun generatePmiReportPdf(
        context: Context,
        bloodStocks: List<BloodStock>,
        distributions: List<BloodDistribution>
    ): File {

        val pdfDocument = PdfDocument()

        val headerPaint = Paint().apply {
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
            isAntiAlias = true
        }

        val normalPaint = Paint().apply {
            textSize = 10f
            isAntiAlias = true
        }

        val linePaint = Paint().apply {
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }

        val dateNow = SimpleDateFormat(
            "dd MMM yyyy HH:mm",
            Locale.getDefault()
        ).format(Date())

        var pageNumber = 1

        lateinit var page: PdfDocument.Page
        lateinit var canvas: Canvas

        var y = 0f

        fun startNewPage() {

            val pageInfo = PdfDocument.PageInfo.Builder(
                842,
                595,
                pageNumber
            ).create()

            page = pdfDocument.startPage(pageInfo)

            canvas = page.canvas

            y = drawLandscapeHeader(
                context = context,
                canvas = canvas,
                title = "REKAP DATA STOK DARAH DAN DISTRIBUSI DARAH PMI",
                date = dateNow
            )
        }

        startNewPage()

        // =====================================================
        // RINGKASAN
        // =====================================================

        val totalBloodTypes = bloodStocks.size

        val totalBags = bloodStocks.sumOf {
            it.stock
        }

        canvas.drawText(
            "Ringkasan",
            30f,
            y,
            headerPaint
        )

        y += 22f

        canvas.drawText(
            "Total Golongan Darah : $totalBloodTypes",
            45f,
            y,
            normalPaint
        )

        y += 18f

        canvas.drawText(
            "Total Kantong Darah : $totalBags",
            45f,
            y,
            normalPaint
        )

        y += 35f

        // =====================================================
        // A. STOK DARAH
        // =====================================================

        canvas.drawText(
            "A. STOK DARAH SAAT INI",
            30f,
            y,
            headerPaint
        )

        y += 20f

        val stockHeaders = listOf(
            "No",
            "Golongan Darah",
            "Jumlah Kantong"
        )

        val stockWidths = listOf(
            60f,
            220f,
            160f
        )

        val stockRows =
            bloodStocks.mapIndexed { index, item ->

                listOf(
                    (index + 1).toString(),
                    item.blood_type,
                    item.stock.toString()
                )
            }

        y = drawSimpleTable(
            canvas = canvas,
            startY = y,
            headers = stockHeaders,
            rows = stockRows,
            columnWidths = stockWidths,
            headerPaint = headerPaint,
            normalPaint = normalPaint,
            linePaint = linePaint
        )

        // =====================================================
        // HALAMAN BARU
        // =====================================================

        if (y < 430f) {
            y = 430f
        }
        drawLandscapeFooter(canvas)
        pdfDocument.finishPage(page)

        pageNumber++

        startNewPage()

        // =====================================================
        // B. DISTRIBUSI
        // =====================================================

        canvas.drawText(
            "B. DISTRIBUSI DARAH KE RUMAH SAKIT",
            30f,
            y,
            headerPaint
        )

        y += 20f

        val distHeaders = listOf(
            "No",
            "RS Tujuan",
            "Gol Darah",
            "Jumlah",
            "Tanggal"
        )

        val distWidths = listOf(
            40f,
            230f,
            90f,
            90f,
            250f
        )

        val distRows =
            distributions.mapIndexed { index, item ->

                listOf(
                    (index + 1).toString(),
                    item.hospital_name,
                    item.blood_type,
                    item.amount.toString(),
                    item.received_at ?: "-"
                )
            }

        var currentY = y

        distRows.chunked(9).forEachIndexed { pageIndex, pageRows ->

            if (pageIndex > 0) {

                drawLandscapeFooter(
                    canvas)

                pdfDocument.finishPage(page)

                pageNumber++

                startNewPage()

                canvas.drawText(
                    "B. DISTRIBUSI DARAH KE RUMAH SAKIT",
                    30f,
                    y,
                    headerPaint
                )

                y += 20f

                currentY = y
            }

            currentY = drawSimpleTable(
                canvas = canvas,
                startY = currentY,
                headers = distHeaders,
                rows = pageRows,
                columnWidths = distWidths,
                headerPaint = headerPaint,
                normalPaint = normalPaint,
                linePaint = linePaint
            )
        }

        drawLandscapeFooter(
            canvas
        )

        pdfDocument.finishPage(page)

        val file = File(
            context.getExternalFilesDir(null),
            "laporan_pmi.pdf"
        )

        pdfDocument.writeTo(
            FileOutputStream(file)
        )

        pdfDocument.close()

        return file
    }

    private fun drawSimpleTable(
        canvas: Canvas,
        startY: Float,
        headers: List<String>,
        rows: List<List<String>>,
        columnWidths: List<Float>,
        headerPaint: Paint,
        normalPaint: Paint,
        linePaint: Paint
    ): Float {

        var y = startY

        // HEADER
        var x = 30f

        headers.forEachIndexed { i, h ->

            canvas.drawRect(
                x,
                y,
                x + columnWidths[i],
                y + 25f,
                linePaint
            )

            canvas.drawText(
                h,
                x + 5f,
                y + 17f,
                headerPaint
            )

            x += columnWidths[i]
        }

        y += 25f

        // ROWS
        rows.forEach { row ->

            x = 30f

            row.forEachIndexed { i, cell ->

                canvas.drawRect(
                    x,
                    y,
                    x + columnWidths[i],
                    y + 25f,
                    linePaint
                )

                canvas.drawText(
                    cell.take(30),
                    x + 5f,
                    y + 17f,
                    normalPaint
                )

                x += columnWidths[i]
            }

            y += 25f
        }

        return y + 20f
    }

    fun generateUserInformationPdf(
        context: Context,
        title: String,
        fileName: String,
        users: List<AdminUser>,
        showBloodType: Boolean = false
    ): File {

        val nameHeader = when {

            title.contains("RUMAH SAKIT", true) ->
                "Nama RS"

            title.contains("PETUGAS PMI", true) ->
                "Nama Petugas"

            else ->
                "Nama Pengguna"
        }

        val headers =
            if (showBloodType) {

                listOf(
                    "No",
                    nameHeader,
                    "Gol Darah",
                    "No HP/Telepon",
                    "Alamat",
                    "Email"
                )

            } else {

                listOf(
                    "No",
                    nameHeader,
                    "No HP/Telepon",
                    "Alamat",
                    "Email"
                )
            }

        val rows = users.mapIndexed { index, user ->

            if (showBloodType) {

                listOf(
                    (index + 1).toString(),
                    user.name ?: "-",
                    user.blood_type ?: "-",
                    user.phone ?: "-",
                    user.address ?: "-",
                    user.email ?: "-"
                )

            } else {

                listOf(
                    (index + 1).toString(),
                    user.name ?: "-",
                    user.phone ?: "-",
                    user.address ?: "-",
                    user.email ?: "-"
                )
            }
        }

        val columnWidths =
            if (showBloodType) {

                listOf(
                    40f,   // No
                    130f,  // Nama
                    80f,   // Gol Darah
                    120f,  // No HP
                    170f,  // Alamat
                    210f   // Email
                )

            } else {

                listOf(
                    40f,   // No
                    170f,  // Nama
                    130f,  // No HP
                    200f,  // Alamat
                    200f   // Email
                )
            }

        return generateLandscapeTablePdf(
            context = context,
            fileName = fileName,
            title = title,
            headers = headers,
            rows = rows,
            columnWidths = columnWidths
        )
    }
    private fun generateLandscapeTablePdf(
        context: Context,
        fileName: String,
        title: String,
        headers: List<String>,
        rows: List<List<String>>,
        columnWidths: List<Float>
    ): File {

        val pdfDocument = PdfDocument()

        val normalPaint = Paint().apply {
            textSize = 9f
            isAntiAlias = true
        }

        val boldPaint = Paint().apply {
            textSize = 10f
            typeface = Typeface.DEFAULT_BOLD
            isAntiAlias = true
        }

        val borderPaint = Paint().apply {
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }

        val pageWidth = 842
        val pageHeight = 595

        var pageNumber = 1

        lateinit var page: PdfDocument.Page
        lateinit var canvas: Canvas

        val dateNow = SimpleDateFormat(
            "dd MMM yyyy HH:mm",
            Locale.getDefault()
        ).format(Date())

        var y = 0f

        fun startNewPage() {

            val pageInfo = PdfDocument.PageInfo.Builder(
                pageWidth,
                pageHeight,
                pageNumber
            ).create()

            page = pdfDocument.startPage(pageInfo)

            canvas = page.canvas

            y = drawLandscapeHeader(
                context,
                canvas,
                title,
                dateNow
            )

            var x = 30f

            headers.forEachIndexed { index, header ->

                canvas.drawRect(
                    x,
                    y,
                    x + columnWidths[index],
                    y + 30f,
                    borderPaint
                )

                canvas.drawText(
                    header,
                    x + 5f,
                    y + 20f,
                    boldPaint
                )

                x += columnWidths[index]
            }

            y += 30f
        }

        startNewPage()

        rows.forEach { row ->

            if (y + 28f > 470f) {

                drawLandscapeFooter(canvas)

                pdfDocument.finishPage(page)

                pageNumber++

                startNewPage()
            }

            var x = 30f

            row.forEachIndexed { index, value ->

                canvas.drawRect(
                    x,
                    y,
                    x + columnWidths[index],
                    y + 28f,
                    borderPaint
                )

                val text = when (index) {

                    headers.lastIndex ->
                        value.take(45)

                    1 ->
                        value.take(28)

                    3 ->
                        value.take(28)

                    else ->
                        value.take(20)
                }

                canvas.drawText(
                    text,
                    x + 5f,
                    y + 18f,
                    normalPaint
                )

                x += columnWidths[index]
            }

            y += 28f
        }

        drawLandscapeFooter(canvas)

        pdfDocument.finishPage(page)

        val file = File(
            context.getExternalFilesDir(null),
            fileName
        )

        pdfDocument.writeTo(
            FileOutputStream(file)
        )

        pdfDocument.close()

        return file
    }
    private fun drawLandscapeHeader(
        context: Context,
        canvas: Canvas,
        title: String,
        date: String
    ): Float {

        val logo = BitmapFactory.decodeResource(
            context.resources,
            R.drawable.logo_pmi
        )

        val scaledLogo = Bitmap.createScaledBitmap(
            logo,
            80,
            80,
            false
        )

        canvas.drawBitmap(
            scaledLogo,
            30f,
            20f,
            null
        )

        val unitPaint = Paint().apply {
            textSize = 17f
            isFakeBoldText = true
            isAntiAlias = true
        }

        val pmiPaint = Paint().apply {
            textSize = 21f
            isFakeBoldText = true
            isAntiAlias = true
        }

        val cityPaint = Paint().apply {
            textSize = 23f
            isFakeBoldText = true
            isAntiAlias = true
        }

        val addressPaint = Paint().apply {
            textSize = 10f
            isAntiAlias = true
        }

        val center = (110f + 812f) / 2f

        fun centerText(text: String, paint: Paint) =
            center - paint.measureText(text) / 2

        canvas.drawText(
            "UNIT TRANSFUSI DARAH",
            centerText("UNIT TRANSFUSI DARAH", unitPaint),
            45f,
            unitPaint
        )

        canvas.drawText(
            "PALANG MERAH INDONESIA",
            centerText("PALANG MERAH INDONESIA", pmiPaint),
            70f,
            pmiPaint
        )

        canvas.drawText(
            "KOTA PADANG",
            centerText("KOTA PADANG", cityPaint),
            98f,
            cityPaint
        )

        canvas.drawText(
            "Sawahan Tim., Kec. Padang Timur, Kota Padang",
            centerText(
                "Sawahan Tim., Kec. Padang Timur, Kota Padang",
                addressPaint
            ),
            118f,
            addressPaint
        )

        canvas.drawText(
            "Sumatera Barat 25171",
            centerText(
                "Sumatera Barat 25171",
                addressPaint
            ),
            133f,
            addressPaint
        )

        val thick = Paint().apply {
            strokeWidth = 2.5f
        }

        val thin = Paint().apply {
            strokeWidth = 0.8f
        }

        canvas.drawLine(
            30f,
            145f,
            812f,
            145f,
            thick
        )

        canvas.drawLine(
            30f,
            149f,
            812f,
            149f,
            thin
        )

        val titlePaint = Paint().apply {
            textSize = 17f
            isFakeBoldText = true
            isAntiAlias = true
        }

        canvas.drawText(
            title,
            421f - titlePaint.measureText(title) / 2,
            175f,
            titlePaint
        )

        val datePaint = Paint().apply {
            textSize = 10f
        }

        canvas.drawText(
            "Tanggal Cetak : $date",
            30f,
            195f,
            datePaint
        )

        return 220f
    }
    private fun drawLandscapeFooter(
        canvas: Canvas
    ) {

        val monthYear = SimpleDateFormat(
            "MMMM yyyy",
            Locale("id", "ID")
        ).format(Date())

        val paint = Paint().apply {
            textSize = 11f
            isAntiAlias = true
        }

        val bold = Paint().apply {
            textSize = 11f
            isFakeBoldText = true
            isAntiAlias = true
        }

        val center = 690f

        canvas.drawText(
            "Padang, $monthYear",
            center - paint.measureText("Padang, $monthYear") / 2,
            500f,
            paint
        )

        canvas.drawText(
            "Kepala UTD PMI Kota Padang",
            center - paint.measureText(
                "Kepala UTD PMI Kota Padang"
            ) / 2,
            520f,
            paint
        )

        canvas.drawText(
            "Dr. Widyarman",
            center - bold.measureText(
                "Dr. Widyarman"
            ) / 2,
            570f,
            bold
        )
    }

}