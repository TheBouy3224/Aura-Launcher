package com.movtery.zalithlauncher.ui.control.mouse

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.movtery.zalithlauncher.setting.ControlSettings
import com.movtery.zalithlauncher.ui.components.LocalFileRevisions
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.zip.ZipInputStream

/**
 * Aura: import a whole Windows cursor set from one .zip (e.g. BLZ "Mita"): Normal.ani, Link.ani, Text.ani ...
 * Each .ani/.cur is turned into a PNG (first frame only) and its click point (hotspot) is kept.
 * Nothing is bundled with the app: the user picks their own zip.
 */
object MouseSetImporter {
    private const val MAX_ENTRY_BYTES = 4 * 1024 * 1024

    private class Slot(val file: File, val hotspot: com.movtery.zalithlauncher.setting.unit.ParcelableSettingUnit<CursorHotspot>)

    // Windows cursor file name (lower case, no extension) -> where it goes
    private fun slots(): Map<String, Slot> = mapOf(
        "normal" to Slot(arrowPointerFile, ControlSettings.arrowMouseHotspot),
        "link" to Slot(linkPointerFile, ControlSettings.linkMouseHotspot),
        "text" to Slot(iBeamPointerFile, ControlSettings.iBeamMouseHotspot),
        "precision" to Slot(crossHairPointerFile, ControlSettings.crossHairMouseHotspot),
        "vertical" to Slot(resizeNSPointerFile, ControlSettings.resizeNSMouseHotspot),
        "horizontal" to Slot(resizeEWPointerFile, ControlSettings.resizeEWMouseHotspot),
        "move" to Slot(resizeAllPointerFile, ControlSettings.resizeAllMouseHotspot),
        "unavailable" to Slot(notAllowedPointerFile, ControlSettings.notAllowedMouseHotspot),
    )

    /** @return how many of the 8 cursors were imported (0 = the zip had none of the expected files) */
    fun import(context: Context, uri: Uri): Int {
        val slots = slots()
        var count = 0
        val input = context.contentResolver.openInputStream(uri) ?: error("Cannot open the file")
        ZipInputStream(input.buffered()).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                if (entry.isDirectory) continue
                val base = entry.name.substringAfterLast('/').substringBeforeLast('.').lowercase()
                val ext = entry.name.substringAfterLast('.', "").lowercase()
                val slot = slots[base]
                if (slot == null || (ext != "ani" && ext != "cur")) continue

                val out = java.io.ByteArrayOutputStream()
                val buf = ByteArray(8192)
                while (true) {
                    val n = zip.read(buf)
                    if (n < 0) break
                    out.write(buf, 0, n)
                    if (out.size() > MAX_ENTRY_BYTES) error("File too big: ${entry.name}")
                }
                val decoded = decodeCursor(out.toByteArray(), isAni = ext == "ani") ?: continue
                slot.file.parentFile?.mkdirs()
                slot.file.outputStream().use { o ->
                    if (decoded.frames.size > 1) o.write(GifWriter.encode(decoded.frames, decoded.delaysCs))
                    else decoded.bitmap.compress(Bitmap.CompressFormat.PNG, 100, o)
                }
                LocalFileRevisions.notifyChanged(slot.file)
                slot.hotspot.save(
                    CursorHotspot(
                        xPercent = (decoded.hotX * 100 / decoded.bitmap.width).coerceIn(0, 100),
                        yPercent = (decoded.hotY * 100 / decoded.bitmap.height).coerceIn(0, 100)
                    )
                )
                count++
            }
        }
        return count
    }

    private class Decoded(val frames: List<Bitmap>, val delaysCs: List<Int>, val hotX: Int, val hotY: Int) {
        val bitmap get() = frames[0]
    }

    private fun decodeCursor(data: ByteArray, isAni: Boolean): Decoded? {
        if (!isAni) {
            val one = decodeCur(data) ?: return null
            return Decoded(listOf(one.bitmap), listOf(10), one.hotX, one.hotY)
        }
        val (raw, rates) = framesOfAni(data)
        val list = raw.mapNotNull { decodeCur(it) }
        if (list.isEmpty()) return null
        val w = list[0].bitmap.width; val h = list[0].bitmap.height
        val same = list.indices.filter { list[it].bitmap.width == w && list[it].bitmap.height == h }
        return Decoded(same.map { list[it].bitmap }, same.map { rates.getOrElse(it) { rates.lastOrNull() ?: 10 } }, list[0].hotX, list[0].hotY)
    }

    private class Dec1(val bitmap: Bitmap, val hotX: Int, val hotY: Int)

    /** all "icon" frames + delay of each in 1/100 s (from "rate" chunk or anih jifRate, 1 jiffy = 1/60 s) */
    private fun framesOfAni(d: ByteArray): Pair<List<ByteArray>, List<Int>> {
        if (d.size < 12 || String(d, 0, 4) != "RIFF" || String(d, 8, 4) != "ACON") return emptyList<ByteArray>() to emptyList()
        val bb = ByteBuffer.wrap(d).order(ByteOrder.LITTLE_ENDIAN)
        val frames = ArrayList<ByteArray>()
        var jif = 6
        val rates = ArrayList<Int>()
        fun walk(start: Int, end: Int) {
            var p = start
            while (p + 8 <= end) {
                val id = String(d, p, 4)
                val size = bb.getInt(p + 4)
                if (size < 0 || p + 8 + size > d.size) return
                when (id) {
                    "LIST" -> walk(p + 12, p + 8 + size)
                    "icon" -> if (frames.size < 200) frames.add(d.copyOfRange(p + 8, p + 8 + size))
                    "anih" -> if (size >= 32) jif = bb.getInt(p + 8 + 28)
                    "rate" -> for (i in 0 until size / 4) rates.add(bb.getInt(p + 8 + i * 4))
                }
                p += 8 + size + (size and 1)
            }
        }
        walk(12, d.size)
        val cs = (0 until frames.size).map { i -> ((rates.getOrNull(i) ?: jif).coerceAtLeast(1) * 100 / 60).coerceAtLeast(2) }
        return frames to cs
    }

    /** One .cur: ICONDIR + entry, image data is a PNG or a BMP (DIB without file header) */
    private fun decodeCur(d: ByteArray): Dec1? {
        if (d.size < 22) return null
        val bb = ByteBuffer.wrap(d).order(ByteOrder.LITTLE_ENDIAN)
        val type = bb.getShort(2).toInt()
        val count = bb.getShort(4).toInt()
        if ((type != 1 && type != 2) || count < 1) return null
        val hotX = bb.getShort(10).toInt() and 0xFFFF
        val hotY = bb.getShort(12).toInt() and 0xFFFF
        val size = bb.getInt(14)
        val offset = bb.getInt(18)
        if (offset < 0 || size <= 0 || offset + size > d.size) return null

        // PNG inside
        if (size > 8 && d[offset] == 0x89.toByte() && d[offset + 1] == 'P'.code.toByte()) {
            val bmp = BitmapFactory.decodeByteArray(d, offset, size) ?: return null
            return Dec1(bmp, hotX, hotY)
        }
        // BMP (DIB): 1/4/8 bit palette, 24 or 32 bit, + 1-bit AND mask (1 = transparent)
        val headerSize = bb.getInt(offset)
        val w = bb.getInt(offset + 4)
        val h2 = bb.getInt(offset + 8)
        val bits = bb.getShort(offset + 14).toInt()
        val h = h2 / 2
        if (headerSize < 40 || w <= 0 || h <= 0 || w > 512 || h > 512) return null
        if (bits != 1 && bits != 4 && bits != 8 && bits != 24 && bits != 32) return null
        val colorsUsed = bb.getInt(offset + 32)
        val palCount = if (bits <= 8) (if (colorsUsed > 0) colorsUsed else 1 shl bits) else 0
        val palStart = offset + headerSize
        val pixStart = palStart + palCount * 4
        val rowBytes = (w * bits + 31) / 32 * 4
        val pixels = IntArray(w * h)
        var anyAlpha = false
        for (y in 0 until h) {
            val srcRow = pixStart + (h - 1 - y) * rowBytes
            for (x in 0 until w) {
                var b: Int; var g: Int; var r: Int; var a = 0xFF
                if (bits <= 8) {
                    val bitPos = x * bits
                    val i = srcRow + bitPos / 8
                    if (i >= d.size) return null
                    val idx = ((d[i].toInt() and 0xFF) shr (8 - bits - bitPos % 8)) and ((1 shl bits) - 1)
                    if (idx >= palCount) return null
                    val pe = palStart + idx * 4
                    b = d[pe].toInt() and 0xFF; g = d[pe + 1].toInt() and 0xFF; r = d[pe + 2].toInt() and 0xFF
                } else {
                    val bytesPer = bits / 8
                    val s0 = srcRow + x * bytesPer
                    if (s0 + bytesPer > d.size) return null
                    b = d[s0].toInt() and 0xFF; g = d[s0 + 1].toInt() and 0xFF; r = d[s0 + 2].toInt() and 0xFF
                    if (bits == 32) { a = d[s0 + 3].toInt() and 0xFF; if (a != 0) anyAlpha = true }
                }
                pixels[y * w + x] = (a shl 24) or (r shl 16) or (g shl 8) or b
            }
        }
        // no real alpha channel -> use the AND mask
        if (bits != 32 || !anyAlpha) {
            val maskStart = pixStart + rowBytes * h
            val maskRow = (w + 31) / 32 * 4
            for (y in 0 until h) {
                for (x in 0 until w) {
                    val i = maskStart + (h - 1 - y) * maskRow + x / 8
                    val transparent = i < d.size && ((d[i].toInt() shr (7 - x % 8)) and 1) == 1
                    val px = pixels[y * w + x]
                    pixels[y * w + x] = if (transparent) 0 else (px or (0xFF shl 24))
                }
            }
        }
        val bmp = Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888)
        return Dec1(bmp, hotX, hotY)
    }
}

/** Aura: tiny GIF89a writer for cursor animations (transparent index 0, loops forever) */
private object GifWriter {
    fun encode(frames: List<Bitmap>, delaysCs: List<Int>): ByteArray {
        val w = frames[0].width; val h = frames[0].height
        val argb = frames.map { b -> IntArray(w * h).also { b.getPixels(it, 0, w, 0, 0, w, h) } }
        var shift = 0
        var palette: Map<Int, Int>
        while (true) {
            val m = HashMap<Int, Int>()
            for (f in argb) for (c in f) {
                if ((c ushr 24) < 128) continue
                m.getOrPut(quant(c, shift)) { m.size + 1 }
            }
            palette = m
            if (m.size <= 255 || shift >= 7) break
            shift++
        }
        val colors = minOf(palette.size, 255) + 1
        var bits = 2
        while ((1 shl bits) < colors) bits++
        val out = java.io.ByteArrayOutputStream()
        fun u16(v: Int) { out.write(v and 0xFF); out.write((v shr 8) and 0xFF) }
        out.write("GIF89a".toByteArray())
        u16(w); u16(h); out.write(0x80 or 0x70 or (bits - 1)); out.write(0); out.write(0)
        val pal = ByteArray((1 shl bits) * 3)
        for ((c, i) in palette) if (i < (1 shl bits)) {
            pal[i * 3] = (c shr 16).toByte(); pal[i * 3 + 1] = (c shr 8).toByte(); pal[i * 3 + 2] = c.toByte()
        }
        out.write(pal)
        out.write(byteArrayOf(0x21, 0xFF.toByte(), 11)); out.write("NETSCAPE2.0".toByteArray()); out.write(byteArrayOf(3, 1, 0, 0, 0))
        for ((n, f) in argb.withIndex()) {
            out.write(byteArrayOf(0x21, 0xF9.toByte(), 4, 0x09)); u16(delaysCs.getOrElse(n) { 10 }); out.write(0); out.write(0)
            out.write(0x2C); u16(0); u16(0); u16(w); u16(h); out.write(0)
            val idx = ByteArray(w * h) { k ->
                val c = f[k]
                if ((c ushr 24) < 128) 0 else (palette[quant(c, shift)] ?: 1).coerceAtMost((1 shl bits) - 1).toByte()
            }
            out.write(bits)
            val data = lzw(idx, bits)
            var p = 0
            while (p < data.size) { val n2 = minOf(255, data.size - p); out.write(n2); out.write(data, p, n2); p += n2 }
            out.write(0)
        }
        out.write(0x3B)
        return out.toByteArray()
    }

    private fun quant(c: Int, shift: Int): Int {
        val m = (0xFF shl shift) and 0xFF
        return (((c shr 16) and m) shl 16) or (((c shr 8) and m) shl 8) or (c and m)
    }

    private fun lzw(px: ByteArray, minBits: Int): ByteArray {
        val clear = 1 shl minBits; val eoi = clear + 1
        val out = java.io.ByteArrayOutputStream()
        var cur = 0; var nb = 0
        fun put(code: Int, width: Int) {
            cur = cur or (code shl nb); nb += width
            while (nb >= 8) { out.write(cur and 0xFF); cur = cur ushr 8; nb -= 8 }
        }
        var width = minBits + 1
        var dict = HashMap<Int, Int>(); var next = eoi + 1
        put(clear, width)
        var prefix = px[0].toInt() and 0xFF
        for (i in 1 until px.size) {
            val c = px[i].toInt() and 0xFF
            val key = (prefix shl 8) or c
            val e = dict[key]
            if (e != null) { prefix = e; continue }
            put(prefix, width)
            dict[key] = next++
            if (next > (1 shl width) && width < 12) width++
            if (next >= 4096) { put(clear, width); dict = HashMap(); next = eoi + 1; width = minBits + 1 }
            prefix = c
        }
        put(prefix, width); put(eoi, width)
        if (nb > 0) out.write(cur and 0xFF)
        return out.toByteArray()
    }
}
