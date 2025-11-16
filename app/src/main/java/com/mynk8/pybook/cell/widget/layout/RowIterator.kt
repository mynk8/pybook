package com.mynk8.pybook.cell.widget.layout

import androidx.annotation.NonNull

interface RowIterator {
    @NonNull
    fun next();

    fun hasNext(): Boolean;

    fun reset()
}