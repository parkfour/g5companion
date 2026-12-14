package dev.g5.companion

import org.junit.Assert.assertEquals
import org.junit.Test

class MediaSyncTest {
    @Test
    fun `parses novatek file list and drops unsafe or unknown names`() {
        val xml = """<?xml version="1.0" encoding="UTF-8" ?>
            <LIST><ALLFile>
            <File><NAME>2026_1112_092000_001.JPG</NAME><FPATH>A:\DCIM\100HUNTI\2026_1112_092000_001.JPG</FPATH><SIZE>812345</SIZE></File>
            <File><NAME>A:\DCIM\100HUNTI\clip.MP4</NAME><SIZE>99</SIZE></File>
            <File><NAME>note.opus</NAME></File>
            <File><NAME>REC0001.WAV</NAME><SIZE>160044</SIZE></File>
            <File><NAME>../evil.jpg</NAME><SIZE>1</SIZE></File>
            <File><NAME>readme.txt</NAME><SIZE>1</SIZE></File>
            </ALLFile></LIST>"""
        assertEquals(
            listOf(
                MediaSync.Remote("2026_1112_092000_001.JPG", 812345),
                MediaSync.Remote("clip.MP4", 99),
                MediaSync.Remote("note.opus", -1),
                MediaSync.Remote("REC0001.WAV", 160044),
                MediaSync.Remote("evil.jpg", 1), // path stripped to a bare name
            ),
            MediaSync.parseFileList(xml),
        )
    }

    @Test
    fun `recycled glasses name with a different size is not treated as synced`() {
        // Glasses restart at IMAG0001 after a wipe; the phone still holds the old IMAG0001.JPG.
        assertEquals(false, MediaSync.alreadySynced("IMAG0001.JPG", remoteSize = 900_000, localSizes = listOf(823_176), recordedSize = 823_176))
        // phone copy of the downloaded file was deleted; an unrelated older IMAG0001.JPG must not vouch for it.
        assertEquals(false, MediaSync.alreadySynced("IMAG0001.JPG", remoteSize = 900_000, localSizes = listOf(823_176), recordedSize = 900_000))
        assertEquals(false, MediaSync.alreadySynced("IMAG0001.JPG", remoteSize = 900_000, localSizes = emptyList(), recordedSize = 900_000))
    }

    @Test
    fun `same name and size on the phone is synced`() {
        assertEquals(true, MediaSync.alreadySynced("IMAG0001.JPG", remoteSize = 823_176, localSizes = listOf(823_176), recordedSize = null))
        // opus is re-wrapped on save so the phone size differs; the recorded remote size vouches for it.
        assertEquals(true, MediaSync.alreadySynced("REC0001.opus", remoteSize = 5_000, localSizes = listOf(5_123), recordedSize = 5_000))
        // unknown remote size falls back to the record.
        assertEquals(true, MediaSync.alreadySynced("x.JPG", remoteSize = -1, localSizes = listOf(10), recordedSize = -1))
    }

    @Test
    fun `free name adds a numeric suffix instead of overwriting`() {
        assertEquals("IMAG0001.JPG", MediaSync.freeName("IMAG0001.JPG", emptySet()))
        assertEquals("IMAG0001_2.JPG", MediaSync.freeName("IMAG0001.JPG", setOf("IMAG0001.JPG")))
        assertEquals("IMAG0001_3.JPG", MediaSync.freeName("IMAG0001.JPG", setOf("IMAG0001.JPG", "IMAG0001_2.JPG")))
    }
}
