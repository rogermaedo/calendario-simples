package br.com.maedodeam.calendariosimples.holidays

import java.io.File

/** Lê os mesmos arquivos embarcados no APK (src/main/assets/holidays) e registra cada leitura. */
class AssetReader {
    val dir = File("src/main/assets/holidays")
    val reads = mutableListOf<String>()
    val read: (String) -> String? = { path ->
        reads += path
        File(dir, path).takeIf { it.exists() }?.readText()
    }
    fun loader() = HolidayLoader(read)
}
