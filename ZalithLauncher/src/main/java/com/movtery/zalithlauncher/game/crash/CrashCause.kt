package com.movtery.zalithlauncher.game.crash

import com.movtery.zalithlauncher.utils.auraTr

/**
 * Aura: reads a game log and guesses why the game closed, in plain Thai.
 * shortcut: keyword rules only (Fabric/Forge/JVM messages seen most often); add rules as new crash logs show up.
 */
data class CrashCause(
    /** true = a known rule matched */
    val known: Boolean,
    /** cause sentence; text inside ** ** is highlighted */
    val cause: String,
    /** the log line the cause came from */
    val source: String?,
    val fixes: List<String>,
    /** true = the game never reached a world, nothing could be lost */
    val beforeWorld: Boolean
)

object CrashAnalyzer {

    fun analyze(
        log: String,
        isSignal: Boolean,
        ramMb: Int?,
        maxRamMb: Int?
    ): CrashCause {
        val lines = log.lines()
        fun lineOf(r: Regex) = lines.firstOrNull { r.containsMatchIn(it) }?.trim()?.take(240)

        // Fabric: a mod needs another mod that is not installed
        Regex("""Mod '([^']+)' \(([^)]+)\) \S+ requires (?:any version|version \S+(?: or later)?|.*?) of (?:mod )?'?([\w\-. ]+?)'?(?: \([\w\-.]+\))?, which is missing""").find(log)?.let { m ->
            val (mod, _, need) = m.destructured
            return CrashCause(true, auraTr("ม็อด **$mod** ต้องใช้ม็อด **${need.trim()}** แต่ยังไม่ได้ลง", "Mod **$mod** needs mod **${need.trim()}**, but it is not installed"), m.value.trim().take(240),
                listOf(auraTr("ลง ${need.trim()} ให้เกมนี้ (หน้าม็อด > ค้นหา)", "Install ${need.trim()} for this game (Mods > Search)"), auraTr("หรือปิดม็อด $mod", "Or turn off mod $mod")), true)
        }
        // Fabric: a mod made for another game version
        Regex("""Mod '([^']+)' \(([^)]+)\) \S+ requires (?:version )?(.+?) of (?:Minecraft|minecraft)[^,]*, but only the wrong version is present: (\S+?)!?$""", RegexOption.MULTILINE).find(log)?.let { m ->
            val (mod, _, want, have) = m.destructured
            return CrashCause(true, auraTr("ม็อด **$mod** ทำมาสำหรับเกม **$want** แต่เกมนี้เป็น $have", "Mod **$mod** was made for game **$want**, but this game is $have"), m.value.trim().take(240),
                listOf(auraTr("ลบ $mod ตัวนี้ แล้วลงตัวที่ทำมาสำหรับ $have", "Remove $mod, then install the one made for $have"), auraTr("หรือสร้างเกมเวอร์ชันที่ม็อดนี้รองรับแยกไว้", "Or create a separate game version this mod supports")), true)
        }
        // Forge / NeoForge: missing dependency
        Regex("""Mod ID: '([\w\-]+)', Requested by: '([\w\-]+)'""").find(log)?.let { m ->
            val (need, mod) = m.destructured
            return CrashCause(true, auraTr("ม็อด **$mod** ต้องใช้ม็อด **$need** แต่ยังไม่ได้ลง หรือเวอร์ชันไม่ตรง", "Mod **$mod** needs mod **$need**, but it is not installed or the version does not match"), m.value,
                listOf(auraTr("ลง $need ให้เกมนี้ (หน้าม็อด > ค้นหา)", "Install $need for this game (Mods > Search)"), auraTr("หรือปิดม็อด $mod", "Or turn off mod $mod")), true)
        }
        // Wrong Java
        Regex("""UnsupportedClassVersionError.*?class file version (\d+)""").find(log)?.let { m ->
            val java = (m.groupValues[1].toIntOrNull() ?: 0) - 44
            val need = if (java > 0) "Java $java" else auraTr("Java ที่ใหม่กว่า", "a newer Java")
            return CrashCause(true, auraTr("เกมหรือม็อดต้องใช้ **$need** แต่เกมนี้ตั้งไว้เป็นตัวที่เก่ากว่า", "The game or a mod needs **$need**, but this game is set to an older one"), m.value.take(240),
                listOf(auraTr("ตั้งค่าเกม > Java > เลือก \"อัตโนมัติ\"", "Game settings > Java > choose \"Automatic\"")), true)
        }
        // Out of memory
        lineOf(Regex("""OutOfMemoryError"""))?.let { src ->
            val ram = if (ramMb != null) auraTr("แรมที่ให้เกมไว้ **$ramMb MB** ไม่พอ", "The RAM given to the game (**$ramMb MB**) is not enough") else auraTr("แรมที่ให้เกมไว้ไม่พอ", "The RAM given to the game is not enough")
            val more = if (maxRamMb != null) auraTr(" (เครื่องนี้ให้ได้ถึง $maxRamMb MB)", " (this device can give up to $maxRamMb MB)") else ""
            return CrashCause(true, auraTr("$ram เกมใช้หมดระหว่างเล่น", "$ram. The game ran out while playing"), src,
                listOf(auraTr("เพิ่มแรมให้เกมในตั้งค่า > เกม$more", "Give the game more RAM in Settings > Game$more"), auraTr("ปิดม็อดที่ไม่ได้ใช้", "Turn off mods you do not use"), auraTr("ลดระยะการมองเห็นในเกม", "Lower the render distance in the game")), false)
        }
        // A mod broke while the game was starting
        Regex("""provided by '([\w\-]+)'""").find(log)?.let { m ->
            val mod = m.groupValues[1]
            return CrashCause(true, auraTr("ม็อด **$mod** ทำงานพังตอนเปิดเกม", "Mod **$mod** crashed while the game was starting"), lineOf(Regex("""provided by '""")),
                listOf(auraTr("อัปเดตหรือปิดม็อด $mod", "Update or turn off mod $mod"), auraTr("เช็กว่าม็อดนี้ทำมาสำหรับเวอร์ชันเกมนี้", "Check that this mod was made for this game version")), true)
        }
        Regex("""Mixin apply(?: for mod ([\w\-]+))? failed""").find(log)?.let { m ->
            val mod = m.groupValues[1].ifBlank { null }
            val cause = if (mod != null) auraTr("ม็อด **$mod** ไม่เข้ากับเกมหรือม็อดตัวอื่น", "Mod **$mod** is not compatible with the game or another mod") else auraTr("มีม็อดที่ไม่เข้ากับเกมหรือม็อดตัวอื่น", "A mod is not compatible with the game or another mod")
            return CrashCause(true, cause, m.value,
                listOfNotNull(mod?.let { auraTr("อัปเดตหรือปิดม็อด $it", "Update or turn off mod $it") }, auraTr("ปิดม็อดที่เพิ่งลงล่าสุด แล้วลองใหม่", "Turn off the most recently installed mod, then try again")), true)
        }
        if (Regex("""Incompatible mods? found|Mod resolution failed""").containsMatchIn(log)) {
            return CrashCause(true, auraTr("มีม็อดที่ไม่เข้ากัน", "Incompatible mods found"), lineOf(Regex("""Incompatible mods? found|Mod resolution failed""")),
                listOf(auraTr("กด \"ดูข้อความทั้งหมด\" เพื่อดูชื่อม็อดที่มีปัญหา", "Tap \"View full text\" to see which mod has the problem"), auraTr("ปิดม็อดที่เพิ่งลงล่าสุด แล้วลองใหม่", "Turn off the most recently installed mod, then try again")), true)
        }
        // Killed by the system
        if (isSignal) {
            return CrashCause(true, auraTr("ตัวแสดงผลทำงานพังบนเครื่องนี้ หรือแรมของเครื่องเต็ม", "The renderer crashed on this device, or the device ran out of RAM"), lineOf(Regex("""(?i)fatal signal|SIGSEGV|SIGABRT""")),
                listOf(auraTr("ตั้งค่า > กราฟิก > เปลี่ยนตัวแสดงผลเป็นตัวอื่น", "Settings > Renderer > switch to a different renderer"), auraTr("ลดระยะการมองเห็นในเกม", "Lower the render distance in the game"), auraTr("ปิดแอปอื่นที่เปิดค้างไว้", "Close other apps left open")), false)
        }
        val last = lines.lastOrNull { Regex("""(Exception|Error)\b""").containsMatchIn(it) }?.trim()?.take(240)
        return CrashCause(false, auraTr("ไม่เจอสาเหตุที่รู้จักในบันทึก", "No known cause found in the log"), last?.let { auraTr("บรรทัดที่ผิดพลาด: $it", "Error line: $it") },
            listOf(auraTr("ลองปิดม็อดที่เพิ่งลงล่าสุด", "Try turning off the most recently installed mod"), auraTr("ส่งลิงก์บันทึกให้คนที่ช่วยแก้ดู", "Send the log link to someone who can help")), false)
    }

    /** -Xmx value written in the log, if any */
    fun ramFromLog(log: String): Int? = Regex("""-Xmx(\d+)[mM]""").find(log)?.groupValues?.get(1)?.toIntOrNull()
}
