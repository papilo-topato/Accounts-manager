package com.example.accounts_manager.ui.projectdetail

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.accounts_manager.data.local.entity.TransactionType
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun AddTransactionDialog(
    transactionType: Int,
    onDismiss: () -> Unit,
    onSave: (title: String, amount: Double, type: Int, dateMillis: Long, notes: String?) -> Unit,
    modifier: Modifier = Modifier,
    initialTitle: String = "",
    initialAmount: Double = 0.0,
    initialDateMillis: Long = System.currentTimeMillis(),
    initialNotes: String? = null
) {
    val context = LocalContext.current
    val calendar = remember { Calendar.getInstance().apply { timeInMillis = initialDateMillis } }

    var selectedType by remember { mutableStateOf(transactionType) }
    var title by remember { mutableStateOf(initialTitle) }
    var amountString by remember { mutableStateOf(if (initialAmount > 0.0) initialAmount.toString() else "") }
    var notes by remember { mutableStateOf(initialNotes ?: "") }
    var dateMillis by remember { mutableStateOf(initialDateMillis) }

    var titleError by remember { mutableStateOf(false) }
    var amountError by remember { mutableStateOf(false) }

    val dateFormatter = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
    val dateDisplay = dateFormatter.format(Date(dateMillis))

    val datePickerDialog = remember {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                calendar.set(Calendar.YEAR, year)
                calendar.set(Calendar.MONTH, month)
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                dateMillis = calendar.timeInMillis
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
    }

    val typeLabel = if (selectedType == TransactionType.INCOME) "Income" else "Expense"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = if (initialTitle.isEmpty()) "Add $typeLabel" else "Edit $typeLabel")
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val expenseSelected = selectedType == TransactionType.EXPENSE
                    Button(
                        onClick = { selectedType = TransactionType.EXPENSE },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (expenseSelected) Color(0xFFC62828) else MaterialTheme.colorScheme.surface,
                            contentColor = if (expenseSelected) Color.White else Color(0xFFC62828)
                        ),
                        border = if (!expenseSelected) BorderStroke(1.dp, Color(0xFFC62828)) else null,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Expense", fontWeight = FontWeight.Bold)
                    }

                    val incomeSelected = selectedType == TransactionType.INCOME
                    Button(
                        onClick = { selectedType = TransactionType.INCOME },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (incomeSelected) Color(0xFF2E7D32) else MaterialTheme.colorScheme.surface,
                            contentColor = if (incomeSelected) Color.White else Color(0xFF2E7D32)
                        ),
                        border = if (!incomeSelected) BorderStroke(1.dp, Color(0xFF2E7D32)) else null,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Income", fontWeight = FontWeight.Bold)
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (titleError && it.isNotBlank()) titleError = false
                    },
                    label = { Text(text = "Title") },
                    isError = titleError,
                    supportingText = {
                        if (titleError) Text(text = "Title cannot be empty")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = amountString,
                    onValueChange = {
                        amountString = it
                        if (amountError && it.toDoubleOrNull() != null && it.toDouble() > 0) amountError = false
                    },
                    label = { Text(text = "Amount") },
                    isError = amountError,
                    supportingText = {
                        if (amountError) Text(text = "Enter a valid amount greater than 0")
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { datePickerDialog.show() }
                ) {
                    OutlinedTextField(
                        value = dateDisplay,
                        onValueChange = {},
                        label = { Text(text = "Date") },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = "Select Date"
                            )
                        },
                        readOnly = true,
                        enabled = false,
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledTextColor = MaterialTheme.colorScheme.onSurface,
                            disabledBorderColor = MaterialTheme.colorScheme.outline,
                            disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(text = "Notes (Optional)") },
                    singleLine = false,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val isTitleValid = title.isNotBlank()
                    val doubleAmount = amountString.toDoubleOrNull()
                    val isAmountValid = doubleAmount != null && doubleAmount > 0.0

                    if (!isTitleValid) titleError = true
                    if (!isAmountValid) amountError = true

                    if (isTitleValid && isAmountValid) {
                        onSave(title.trim(), doubleAmount!!, selectedType, dateMillis, notes.trim().takeIf { it.isNotEmpty() })
                    }
                }
            ) {
                Text(text = "Save")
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
