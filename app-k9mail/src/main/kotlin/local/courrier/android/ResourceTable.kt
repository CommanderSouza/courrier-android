// SPDX-License-Identifier: GPL-3.0-or-later
package local.courrier.android

import android.content.res.Resources
import android.os.ParcelFileDescriptor
import android.system.Os
import android.util.TypedValue
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

/** Writes a small compiled resource table (`resources.arsc`) with new values for some colours and dimensions. */
internal object ResourceTable {
    class Value(val id: Int, val type: Int, val data: Int)

    fun color(id: Int, argb: Int) = Value(id, TypedValue.TYPE_INT_COLOR_ARGB8, argb)

    fun dp(id: Int, dp: Int) =
        Value(id, TypedValue.TYPE_DIMENSION, (dp shl TypedValue.COMPLEX_MANTISSA_SHIFT) or TypedValue.COMPLEX_UNIT_DIP)

    /** The table as a file in memory; the caller closes it. */
    fun create(resources: Resources, packageName: String, values: List<Value>): ParcelFileDescriptor {
        val bytes = table(resources, packageName, values)
        val memory = Os.memfd_create("escale.arsc", 0)
        try {
            // The stream does not own the descriptor, so it needs no closing of its own.
            FileOutputStream(memory).write(bytes)
            return ParcelFileDescriptor.dup(memory)
        } finally {
            Os.close(memory)
        }
    }

    private fun table(resources: Resources, packageName: String, values: List<Value>): ByteArray {
        val byType = values.groupBy { it.id ushr 16 and 0xFF }.toSortedMap()
        val typeNames = (1..byType.lastKey()).map { type ->
            byType[type]?.let { resources.getResourceTypeName(it.first().id) } ?: "?$type"
        }
        val keys = values.map { resources.getResourceEntryName(it.id) }
        val keyOf = values.withIndex().associate { (index, value) -> value.id to index }

        val typePool = stringPool(typeNames)
        val keyPool = stringPool(keys)
        val types = byType.map { (type, entries) -> typeSpec(type, entries) + type(type, entries, keyOf) }
        val body = PACKAGE_HEADER + typePool.size + keyPool.size + types.sumOf { it.size }
        val globalPool = stringPool(emptyList())

        return buffer(12 + globalPool.size + body) {
            header(RES_TABLE, 12, capacity())
            putInt(1)
            put(globalPool)

            header(RES_PACKAGE, PACKAGE_HEADER, body)
            putInt(values.first().id ushr 24)
            val name = position()
            packageName.take(127).forEach { putChar(it) }
            position(name + 256)
            putInt(PACKAGE_HEADER)
            putInt(0)
            putInt(PACKAGE_HEADER + typePool.size)
            putInt(0)
            putInt(0)
            put(typePool)
            put(keyPool)
            types.forEach { put(it) }
        }
    }

    private fun typeSpec(type: Int, entries: List<Value>): ByteArray {
        val count = entries.maxOf { it.id and 0xFFFF } + 1
        return buffer(16 + 4 * count) {
            header(RES_TYPE_SPEC, 16, capacity())
            putInt(type)
            putInt(count)
            // No entry has variants, so every flag stays zero.
        }
    }

    private fun type(type: Int, entries: List<Value>, keyOf: Map<Int, Int>): ByteArray {
        val count = entries.maxOf { it.id and 0xFFFF } + 1
        val start = TYPE_HEADER + 4 * count
        return buffer(start + ENTRY * entries.size) {
            header(RES_TYPE, TYPE_HEADER, capacity())
            putInt(type)
            putInt(count)
            putInt(start)
            putInt(CONFIG)
            position(TYPE_HEADER)
            repeat(count) { putInt(NO_ENTRY) }
            entries.forEachIndexed { index, value ->
                putInt(TYPE_HEADER + 4 * (value.id and 0xFFFF), ENTRY * index)
                position(start + ENTRY * index)
                putShort(8)
                putShort(ENTRY_PUBLIC)
                putInt(keyOf.getValue(value.id))
                putShort(8)
                put(0)
                put(value.type.toByte())
                putInt(value.data)
            }
        }
    }

    private fun stringPool(strings: List<String>): ByteArray {
        // Resource names are short ASCII, so both lengths fit in one byte each.
        val encoded = strings.map { it.encodeToByteArray() }.map { byteArrayOf(it.size.toByte(), it.size.toByte()) + it + 0 }
        val start = 28 + 4 * strings.size
        val size = start + (encoded.sumOf { it.size } + 3) / 4 * 4
        return buffer(size) {
            header(RES_STRING_POOL, 28, size)
            putInt(strings.size)
            putInt(0)
            putInt(UTF8)
            putInt(if (strings.isEmpty()) 0 else start)
            putInt(0)
            encoded.runningFold(0) { offset, string -> offset + string.size }.dropLast(1).forEach { putInt(it) }
            encoded.forEach { put(it) }
        }
    }

    private fun buffer(size: Int, fill: ByteBuffer.() -> Unit): ByteArray =
        ByteBuffer.allocate(size).order(ByteOrder.LITTLE_ENDIAN).apply(fill).array()

    private fun ByteBuffer.header(type: Int, headerSize: Int, size: Int) {
        putShort(type.toShort())
        putShort(headerSize.toShort())
        putInt(size)
    }

    private const val RES_STRING_POOL = 0x0001
    private const val RES_TABLE = 0x0002
    private const val RES_PACKAGE = 0x0200
    private const val RES_TYPE = 0x0201
    private const val RES_TYPE_SPEC = 0x0202

    private const val PACKAGE_HEADER = 288
    private const val CONFIG = 64
    private const val TYPE_HEADER = 20 + CONFIG
    private const val ENTRY = 16
    private const val ENTRY_PUBLIC: Short = 2
    private const val NO_ENTRY = -1
    private const val UTF8 = 1 shl 8
}
