package com.example.officemind.ui.notes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.outlined.Create
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.officemind.utils.Strings
import dev.jeziellago.compose.markdowntext.MarkdownText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddNoteScreen(
    viewModel: NotesViewModel = hiltViewModel(),
    onSave: () -> Unit,
    initialContent: String = ""
) {
    var title by rememberSaveable { mutableStateOf("") }
    var content by rememberSaveable { mutableStateOf(initialContent) }
    var color by rememberSaveable { mutableStateOf(0xFFFFFFFF) }
    var isPinned by rememberSaveable { mutableStateOf(false) }
    var isPreviewMode by rememberSaveable { mutableStateOf(false) }

    val colors = listOf(
        0xFFFFFFFF, // White
        0xFFFFCCBC, // Light Orange
        0xFFFFF9C4, // Light Yellow
        0xFFC8E6C9, // Light Green
        0xFFB3E5FC, // Light Blue
        0xFFE1BEE7, // Light Purple
        0xFFCFD8DC  // Light Gray
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(Strings.NOTES_NEW_NOTE_TITLE) },
                navigationIcon = {
                    IconButton(onClick = onSave) {
                        Icon(Icons.Default.ArrowBack, null)
                    }
                },
                actions = {
                    // Preview Toggle
                    TextButton(onClick = { isPreviewMode = !isPreviewMode }) {
                        Text(if (isPreviewMode) Strings.NOTES_EDIT_VIEW else Strings.NOTES_PREVIEW_VIEW)
                    }

                    // Pin Button
                    IconButton(onClick = { isPinned = !isPinned }) {
                        Icon(
                            imageVector = if (isPinned) Icons.Filled.Create else Icons.Outlined.Create,
                            contentDescription = Strings.NOTES_PIN_CONTENT_DESCRIPTION,
                            tint = if (isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }

                    TextButton(
                        onClick = {
                            viewModel.addNote(
                                title = title,
                                text = content,
                                color = color,
                                isPinned = isPinned
                            )
                            onSave()
                        },
                        enabled = title.isNotBlank() || content.isNotBlank()
                    ) {
                        Text(Strings.NOTES_SAVE_BUTTON)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .imePadding()
                .background(Color(color))
                .padding(16.dp)
        ) {
            TextField(
                value = title,
                onValueChange = { title = it },
                placeholder = { Text(Strings.NOTES_TITLE_HINT) },
                textStyle = MaterialTheme.typography.titleLarge,
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )

            Spacer(Modifier.height(12.dp))

            // Color Picker
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                colors.forEach { itemColor ->
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .shadow(2.dp, CircleShape)
                            .background(Color(itemColor), CircleShape)
                            .border(
                                width = if (color == itemColor) 2.dp else 0.dp,
                                color = if (color == itemColor) Color.Black else Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable { color = itemColor }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            if (isPreviewMode) {
                Box(modifier = Modifier.fillMaxSize()) {
                    MarkdownText(
                        markdown = content,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            } else {
                TextField(
                    value = content,
                    onValueChange = { content = it },
                    placeholder = { Text(Strings.NOTES_CONTENT_HINT) },
                    modifier = Modifier.fillMaxSize(),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    )
                )
            }
        }
    }
}
