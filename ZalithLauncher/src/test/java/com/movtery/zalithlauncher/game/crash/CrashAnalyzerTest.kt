package com.movtery.zalithlauncher.game.crash

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CrashAnalyzerTest {
    private fun a(log: String, signal: Boolean = false) = CrashAnalyzer.analyze(log, signal, 2048, 4096)

    @Test fun fabricMissing() {
        val c = a("[main/ERROR]: Incompatible mods found!\n - Mod 'Sodium' (sodium) 0.5.8 requires any version of fabric-api, which is missing!")
        assertTrue(c.cause, c.cause.contains("Sodium") && c.cause.contains("fabric-api"))
        assertTrue(c.beforeWorld)
    }

    @Test fun fabricWrongVersion() {
        val c = a(" - Mod 'Create' (create) 6.0.0 requires version 1.21.1 of Minecraft (minecraft), but only the wrong version is present: 1.20.1!")
        assertTrue(c.cause, c.cause.contains("Create") && c.cause.contains("1.21.1") && c.cause.contains("1.20.1"))
    }

    @Test fun forgeMissing() {
        val c = a("Missing or unsupported mandatory dependencies:\n\tMod ID: 'geckolib', Requested by: 'alexsmobs', Expected range: '[4.0,)'")
        assertTrue(c.cause, c.cause.contains("alexsmobs") && c.cause.contains("geckolib"))
    }

    @Test fun oom() {
        val c = a("java.lang.OutOfMemoryError: Java heap space")
        assertTrue(c.cause.contains("2048"))
        assertTrue(c.fixes[0].contains("4096"))
        assertFalse(c.beforeWorld)
    }

    @Test fun java() {
        val c = a("java.lang.UnsupportedClassVersionError: x has been compiled by a more recent version of the Java Runtime (class file version 65.0)")
        assertTrue(c.cause, c.cause.contains("Java 21"))
    }

    @Test fun signal() = assertTrue(a("nothing", signal = true).known)

    @Test fun unknown() {
        val c = a("hello\nException in thread \"main\" java.lang.RuntimeException: boom")
        assertFalse(c.known)
        assertTrue(c.source!!.contains("RuntimeException"))
    }

    @Test fun ram() = assertEquals(3072, CrashAnalyzer.ramFromLog("args: -Xms3072M -Xmx3072M"))
}
