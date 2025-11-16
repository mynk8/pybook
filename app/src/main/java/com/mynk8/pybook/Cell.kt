package com.mynk8.pybook

import android.view.RoundedCorner
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp

sealed class Cell {
    data class CodeCell(
        val id: String,
        val code: String,
        val outputs: List<String>,
        val isRunning: Boolean = false
    )

    data class MarkupCell(
        val id: String,
        val markdown: String
    )
}

@Composable
fun PyCodeEditor(code: String, onChange: (String)->Unit) {
    TextField(
        value = code,
        onValueChange = onChange,
        textStyle = LocalTextStyle.current.copy(
            fontFamily = FontFamily.Monospace
        ),
        modifier = Modifier.fillMaxWidth().background(Color.Black)
    )
}

@Composable
fun CodeCellUI(cell: Cell.CodeCell) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .border(3.dp, Color.Gray, shape = RoundedCornerShape(16.dp))
            .padding(12.dp)
            .background(Color.Black)
    ) {
        PyCodeEditor(cell.code, onChange = { /* TODO: state update */ })

        Button(
            onClick = { /* TODO: run code */ },
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text(if (cell.isRunning) "Running…" else "Run")
        }

        // (Optional) show outputs
        cell.outputs.forEach { output ->
            Text(
                text = output,
                modifier = Modifier.padding(top = 8.dp),
                fontFamily = FontFamily.Monospace
            )
        }
    }
}
