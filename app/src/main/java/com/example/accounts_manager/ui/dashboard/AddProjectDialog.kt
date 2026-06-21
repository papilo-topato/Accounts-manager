package com.example.accounts_manager.ui.dashboard

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

@Composable
fun AddProjectDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
    modifier: Modifier = Modifier,
    initialName: String = ""
) {
    var projectName by remember { mutableStateOf(initialName) }
    var isError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = if (initialName.isEmpty()) "New Project" else "Edit Project")
        },
        text = {
            OutlinedTextField(
                value = projectName,
                onValueChange = {
                    projectName = it
                    if (isError && it.isNotBlank()) {
                        isError = false
                    }
                },
                label = { Text(text = "Project Name") },
                isError = isError,
                supportingText = {
                    if (isError) {
                        Text(text = "Project name cannot be empty")
                    }
                },
                singleLine = true
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    if (projectName.isNotBlank()) {
                        onConfirm(projectName)
                    } else {
                        isError = true
                    }
                }
            ) {
                Text(text = if (initialName.isEmpty()) "Create" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancel")
            }
        },
        modifier = modifier
    )
}
