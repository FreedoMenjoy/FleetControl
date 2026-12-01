package com.fleetcontrol.app.data.local

import java.io.File

class JsonFileStore(private val dir: File) {

    fun read(name: String): String? {
        val file = File(dir, name)
        return if (file.exists()) file.readText(Charsets.UTF_8) else null
    }

    fun write(name: String, text: String) {
        val target = File(dir, name)
        val tmp = File(dir, "$name.tmp")
        tmp.writeText(text, Charsets.UTF_8)
        if (!tmp.renameTo(target)) {
            target.writeText(text, Charsets.UTF_8)
            tmp.delete()
        }
    }
}
