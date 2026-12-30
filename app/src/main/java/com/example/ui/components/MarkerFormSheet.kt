package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddLocationAlt
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditLocationAlt
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.model.PlaceCategory
import com.example.model.formatCoordinates
import com.example.ui.MarkerFormState
import com.example.ui.theme.CoordinateTextStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarkerFormSheet(
    formState: MarkerFormState,
    onLanguageSelected: (AppLanguage) -> Unit,
    onDraftDescription: (
        title: String,
        category: PlaceCategory,
        latitude: Double,
        longitude: Double,
        onReady: (String) -> Unit,
        onError: (String) -> Unit
    ) -> Unit,
    onDismiss: () -> Unit,
    onSaveNew: (title: String, description: String, category: PlaceCategory) -> Unit,
    onUpdateExisting: (title: String, description: String, category: PlaceCategory) -> Unit
) {
    val strings = LocalAppStrings.current
    val currentLanguage = LocalAppLanguage.current
    var showLanguageMenu by remember { mutableStateOf(false) }

    val isEditing = formState is MarkerFormState.Edit
    val latitude = when (formState) {
        is MarkerFormState.Create -> formState.latitude
        is MarkerFormState.Edit -> formState.existing.latitude
        MarkerFormState.Hidden -> 0.0
    }
    val longitude = when (formState) {
        is MarkerFormState.Create -> formState.longitude
        is MarkerFormState.Edit -> formState.existing.longitude
        MarkerFormState.Hidden -> 0.0
    }

    var title by remember(formState) {
        mutableStateOf(
            when (formState) {
                is MarkerFormState.Edit -> formState.existing.title
                else -> ""
            }
        )
    }
    var description by remember(formState) {
        mutableStateOf(
            when (formState) {
                is MarkerFormState.Edit -> formState.existing.description
                else -> ""
            }
        )
    }
    var selectedCategory by remember(formState) {
        mutableStateOf(
            when (formState) {
                is MarkerFormState.Create -> formState.initialCategory
                is MarkerFormState.Edit -> formState.existing.category
                MarkerFormState.Hidden -> PlaceCategory.LANDMARK
            }
        )
    }
    var showTitleError by remember(formState) { mutableStateOf(false) }
    var isDraftingNote by remember(formState) { mutableStateOf(false) }
    var draftError by remember(formState) { mutableStateOf<String?>(null) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    fun submit() {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) {
            showTitleError = true
            return
        }
        if (isEditing) {
            onUpdateExisting(trimmed, description, selectedCategory)
        } else {
            onSaveNew(trimmed, description, selectedCategory)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        modifier = Modifier.testTag("marker_form_modal")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 20.dp)
        ) {
            // Header row with inline language switcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(selectedCategory.accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isEditing) {
                            Icons.Rounded.EditLocationAlt
                        } else {
                            Icons.Rounded.AddLocationAlt
                        },
                        contentDescription = null,
                        tint = selectedCategory.accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isEditing) strings.modalEditTitle else strings.modalAddTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = formatCoordinates(latitude, longitude),
                            style = CoordinateTextStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Box {
                    IconButton(
                        onClick = { showLanguageMenu = true },
                        modifier = Modifier.testTag("marker_form_language_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = strings.languageSectionTitle,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    DropdownMenu(
                        expanded = showLanguageMenu,
                        onDismissRequest = { showLanguageMenu = false }
                    ) {
                        AppLanguage.entries.forEach { language ->
                            val isCurrent = language == currentLanguage
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = language.nativeLabel,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                                        ),
                                        color = if (isCurrent) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                },
                                onClick = {
                                    showLanguageMenu = false
                                    onLanguageSelected(language)
                                }
                            )
                        }
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("marker_form_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = strings.actionClose,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            // Title input
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    if (showTitleError && it.isNotBlank()) showTitleError = false
                },
                label = { Text(strings.fieldTitleLabel) },
                placeholder = { Text(strings.fieldTitlePlaceholder) },
                isError = showTitleError,
                supportingText = if (showTitleError) {
                    { Text(strings.fieldTitleRequired) }
                } else {
                    null
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = selectedCategory.accentColor,
                    focusedLabelColor = selectedCategory.accentColor,
                    cursorColor = selectedCategory.accentColor
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("marker_title_input")
            )

            Spacer(Modifier.height(12.dp))

            // Description input with AI Draft button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = strings.fieldDescriptionLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                TextButton(
                    onClick = {
                        if (title.isBlank()) {
                            showTitleError = true
                            return@TextButton
                        }
                        draftError = null
                        isDraftingNote = true
                        onDraftDescription(
                            title,
                            selectedCategory,
                            latitude,
                            longitude,
                            { drafted ->
                                description = drafted
                                isDraftingNote = false
                            },
                            { errorMsg ->
                                draftError = errorMsg
                                isDraftingNote = false
                            }
                        )
                    },
                    enabled = !isDraftingNote,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("marker_ai_draft_button")
                ) {
                    if (isDraftingNote) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(15.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (isDraftingNote) "Drafting…" else "AI Draft",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                placeholder = { Text(strings.fieldDescriptionPlaceholder) },
                isError = draftError != null,
                supportingText = draftError?.let { msg -> { Text(msg) } },
                minLines = 3,
                maxLines = 5,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { submit() }),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = selectedCategory.accentColor,
                    focusedLabelColor = selectedCategory.accentColor,
                    cursorColor = selectedCategory.accentColor
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("marker_description_input")
            )

            Spacer(Modifier.height(16.dp))

            // Category selector (local service categories shown first)
            Text(
                text = strings.fieldCategoryLabel,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(8.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(PlaceCategory.entries, key = { it.name }) { category ->
                    val isSelected = selectedCategory == category
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategory = category },
                        label = {
                            Text(
                                text = strings.categoryLabel(category),
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = category.icon,
                                contentDescription = null,
                                tint = if (isSelected) Color.White else category.accentColor,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = category.accentColor,
                            selectedLabelColor = Color.White,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            labelColor = MaterialTheme.colorScheme.onSurface
                        ),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) {
                                category.accentColor
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            }
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("category_option_${category.name.lowercase()}")
                    )
                }
            }

            Spacer(Modifier.height(22.dp))

            // Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("marker_form_cancel_button")
                ) {
                    Text(
                        text = strings.actionCancel,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                Button(
                    onClick = { submit() },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = selectedCategory.accentColor,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1.4f)
                        .height(50.dp)
                        .testTag("marker_form_save_button")
                ) {
                    Text(
                        text = if (isEditing) strings.actionUpdateMarker else strings.actionSaveMarker,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
