package com.mynk8.pybook.cell.widget.layout

import android.text.GetChars
import androidx.annotation.NonNull

class ContentLine() : CharSequence, GetChars {

    private var value: CharArray = CharArray(32)
    private var len: Int = 0

    constructor(text: CharSequence?) : this() {
        if (text != null) insert(0, text)
    }

    constructor(src: ContentLine) : this(src.length + 16) {
        len = src.length
        System.arraycopy(src.value, 0, value, 0, length)
    }

    constructor(size: Int) : this() {
        value = CharArray(size)
        len = 0
    }

    private fun checkIndex(index: Int) {
        if (index < 0 || index > len) {
            throw StringIndexOutOfBoundsException("index=$index length=$len")
        }
    }

    private fun ensureCapacity(cap: Int) {
        if (value.size < cap) {
            val newSize = if (value.size * 2 < cap) cap + 2 else value.size * 2
            value = value.copyOf(newSize)
        }
    }

    @NonNull
    fun insert(dstOffset: Int, s: CharSequence?): ContentLine {
        return insert(dstOffset, s ?: "null", 0, (s ?: "null").length)
    }

    @NonNull
    fun insert(dstOffset: Int, s: CharSequence, start: Int, end: Int): ContentLine {
        if (dstOffset < 0 || dstOffset > length) throw IndexOutOfBoundsException("dstOffset=$dstOffset")

        if (start < 0 || end < start || end > s.length) throw IndexOutOfBoundsException("start=$start end=$end length=${s.length}")

        val count = end - start
        ensureCapacity(len + count)

        System.arraycopy(value, dstOffset, value, dstOffset + count, len - dstOffset)

        for (i in start until end) {
            value[dstOffset + (i - start)] = s[i]
        }

        len += count
        return this
    }

    @NonNull
    fun insert(offset: Int, c: Char): ContentLine {
        checkIndex(offset)
        ensureCapacity(length + 1)

        System.arraycopy(value, offset, value, offset + 1, len - offset)
        value[offset] = c
        len++
        return this
    }

    @NonNull
    fun delete(start: Int, end: Int): ContentLine {
        if (start < 0 || start > len) throw StringIndexOutOfBoundsException()
        val realEnd = end.coerceAtMost(len)
        if (realEnd < start) throw StringIndexOutOfBoundsException()
        val count = realEnd - start
        if (count > 0) {
            System.arraycopy(value, realEnd, value, start, len - realEnd)
            len -= count
        }
        return this
    }

    override val length: Int
        get() = this.len

    fun charAt(index: Int): Char {
        checkIndex(index)
        return value[index]
    }

    override operator fun get(index: Int): Char {
        return charAt(index)
    }

    override fun subSequence(start: Int, end: Int): CharSequence {
        checkIndex(start)
        checkIndex(end)
        if (end < start) throw StringIndexOutOfBoundsException()
        return String(value, start, end - start)
    }

    override fun getChars(srcBegin: Int, srcEnd: Int, dst: CharArray, dstBegin: Int) {
        if (srcBegin < 0 || srcEnd > length || srcBegin > srcEnd) throw StringIndexOutOfBoundsException()

        System.arraycopy(value, srcBegin, dst, dstBegin, srcEnd - srcBegin)
    }

    fun append(text: CharSequence): ContentLine {
        return insert(length, text)
    }

    fun getBackingCharArray(): CharArray = value

    override fun toString(): String = String(value, 0, length)

    fun copy(): ContentLine = ContentLine(this)
}
