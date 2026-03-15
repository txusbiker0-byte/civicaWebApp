package com.example.civica.ui.login

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.civica.R
import com.example.civica.ui.theme.CivicaTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrationScreen(
    onBackClick: () -> Unit,
    onRegisterSubmit: (String, String, String, String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var fullName by remember { mutableStateOf("") }
    var idType by remember { mutableStateOf("") }
    var idNumber by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    
    var documentUri by remember { mutableStateOf<Uri?>(null) }
    var documentError by remember { mutableStateOf<String?>(null) }
    
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri: Uri? ->
        documentUri = uri
        if (uri != null) documentError = null
    }

    var fullNameError by remember { mutableStateOf<String?>(null) }
    var idNumberError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var phoneNumberError by remember { mutableStateOf<String?>(null) }

    val idTypes = listOf(
        stringResource(R.string.id_type_cc),
        stringResource(R.string.id_type_ce),
        stringResource(R.string.id_type_passport),
        stringResource(R.string.id_type_ti),
    )
    
    LaunchedEffect(idTypes) {
        if (idType.isEmpty()) {
            idType = idTypes[0]
        }
    }

    var expanded by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    val nameRequiredErr = stringResource(R.string.error_name_required)
    val idRequiredErr = stringResource(R.string.error_id_required)
    val emailRequiredErr = stringResource(R.string.error_email_required)
    val emailInvalidErr = stringResource(R.string.error_email_invalid)
    val phoneRequiredErr = stringResource(R.string.error_phone_required)
    val phoneShortErr = stringResource(R.string.error_phone_short)
    val photoRequiredErr = stringResource(R.string.error_photo_required)

    fun validateForm(): Boolean {
        var isValid = true
        
        if (fullName.isBlank()) {
            fullNameError = nameRequiredErr
            isValid = false
        } else {
            fullNameError = null
        }

        if (idNumber.isBlank()) {
            idNumberError = idRequiredErr
            isValid = false
        } else {
            idNumberError = null
        }

        val emailPattern = android.util.Patterns.EMAIL_ADDRESS
        if (email.isBlank()) {
            emailError = emailRequiredErr
            isValid = false
        } else if (!emailPattern.matcher(email).matches()) {
            emailError = emailInvalidErr
            isValid = false
        } else {
            emailError = null
        }

        if (phoneNumber.isBlank()) {
            phoneNumberError = phoneRequiredErr
            isValid = false
        } else if (phoneNumber.length < 7) {
            phoneNumberError = phoneShortErr
            isValid = false
        } else {
            phoneNumberError = null
        }

        if (documentUri == null) {
            documentError = photoRequiredErr
            isValid = false
        } else {
            documentError = null
        }

        return isValid
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.registration_title)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.registration_back))
                    }
                },
            )
        },
        modifier = modifier,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.registration_header),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Start),
            )
            
            Text(
                text = stringResource(R.string.registration_subtitle),
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(vertical = 8.dp).align(Alignment.Start),
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = fullName,
                onValueChange = { 
                    fullName = it
                    if (fullNameError != null) fullNameError = null
                },
                label = { Text(stringResource(R.string.registration_full_name)) },
                isError = fullNameError != null,
                supportingText = { fullNameError?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(16.dp))

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth(),
            ) {
                OutlinedTextField(
                    value = idType,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(R.string.registration_id_type)) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor(type = ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = true).fillMaxWidth(),
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                ) {
                    idTypes.forEach { type ->
                        DropdownMenuItem(
                            text = { Text(type) },
                            onClick = {
                                idType = type
                                expanded = false
                            },
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = idNumber,
                onValueChange = { 
                    idNumber = it
                    if (idNumberError != null) idNumberError = null
                },
                label = { Text(stringResource(R.string.registration_id_number)) },
                isError = idNumberError != null,
                supportingText = { idNumberError?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (documentError != null) 
                        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f) 
                    else 
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                ),
                border = if (documentError != null) 
                    BorderStroke(1.dp, MaterialTheme.colorScheme.error) 
                else null,
            ) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.registration_document_photo),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                        )
                        Text(
                            text = if (documentUri != null) stringResource(R.string.registration_photo_success) else stringResource(R.string.registration_photo_hint),
                            fontSize = 12.sp,
                            color = if (documentUri != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (documentError != null) {
                            Text(
                                text = documentError!!,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                    
                    if (documentUri != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(
                                model = documentUri,
                                contentDescription = "Vista previa",
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(MaterialTheme.shapes.small),
                                contentScale = ContentScale.Crop,
                            )
                            Spacer(Modifier.width(12.dp))
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = "Cargado",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    } else {
                        Button(
                            onClick = { imagePicker.launch("image/*") },
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            shape = MaterialTheme.shapes.small,
                        ) {
                            Icon(Icons.Default.FileUpload, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.registration_upload))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { 
                    email = it
                    if (emailError != null) emailError = null
                },
                label = { Text(stringResource(R.string.registration_email)) },
                isError = emailError != null,
                supportingText = { emailError?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { 
                    phoneNumber = it
                    if (phoneNumberError != null) phoneNumberError = null
                },
                label = { Text(stringResource(R.string.registration_phone)) },
                isError = phoneNumberError != null,
                supportingText = { phoneNumberError?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { 
                    if (validateForm()) {
                        onRegisterSubmit(fullName, idType, idNumber, email, phoneNumber)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
            ) {
                Text(stringResource(R.string.registration_submit), fontSize = 16.sp)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = stringResource(R.string.registration_terms),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.outline,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RegistrationScreenPreview() {
    CivicaTheme {
        RegistrationScreen(
            onBackClick = {},
            onRegisterSubmit = { _, _, _, _, _ -> },
        )
    }
}
