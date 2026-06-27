package com.example.utdpmipadang.utils

import android.content.Context
import android.print.PrintManager
import java.io.File

fun printPdf(context: Context, fileName: String) {

    val file = File(context.getExternalFilesDir(null), fileName)

    val printManager =
        context.getSystemService(Context.PRINT_SERVICE) as PrintManager

    printManager.print(
        fileName,
        PdfPrintAdapter(context, file),
        null
    )
}
