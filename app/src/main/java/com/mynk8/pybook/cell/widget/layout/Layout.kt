package com.mynk8.pybook.cell.widget.layout

import android.util.SparseArray
import androidx.annotation.NonNull
import androidx.annotation.Nullable

interface Layout {
    fun destroyLayout();

    fun getLineNumberFromRow(): Int;

    @NonNull
    fun obtainRowIterator(initialRow: Int): RowIterator

    fun obtainRowIterator(
        initialRow: Int,
        @Nullable preloadedLines: SparseArray<ContentLine>
    ): RowIterator

    fun getLayoutWidth(): Int

    fun getLayoutHeight(): Int

    fun getRowCount(): Int

    fun getRowCountForLine(line: Int): Int

    fun getDownPosition(line: Int, row: Int): Int

    fun invalidateLines()
}