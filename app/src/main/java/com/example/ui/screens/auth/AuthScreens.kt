package com.example.ui.screens.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.auth.LocalAuthManager
import com.example.ui.components.ErrorBanner
import com.example.ui.components.PeachPrimaryButton
import com.example.ui.components.PetCareLogoBadge
import com.example.ui.components.PetCarePhoto
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.PeachHeroOverlayDark
import com.example.ui.theme.PeachLight
import com.example.ui.theme.PeachPrimary
import com.example.ui.theme.PeachPrimaryDark
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarmCream
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    onStartOnboarding: () -> Unit,
    onGoToLogin: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        PetCarePhoto(
            photoKey = "hero",
            contentDescription = "PetCare Boutique Pet Hotel",
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            PeachPrimary.copy(alpha = 0.25f),
                            PeachHeroOverlayDark.copy(alpha = 0.55f),
                            PeachHeroOverlayDark.copy(alpha = 0.92f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            PetCareLogoBadge()

            Column {
                Text(
                    text = stringResource(R.string.splash_headline),
                    style = MaterialTheme.typography.displaySmall,
                    color = PureWhite
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.splash_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = PureWhite.copy(alpha = 0.9f)
                )
                Spacer(modifier = Modifier.height(28.dp))

                Button(
                    onClick = onStartOnboarding,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PeachPrimary,
                        contentColor = PureWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("splash_start_button")
                ) {
                    Text(
                        text = stringResource(R.string.btn_start),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onGoToLogin,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, PureWhite.copy(alpha = 0.8f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("splash_login_button")
                ) {
                    Text(
                        text = stringResource(R.string.btn_sign_in),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

private data class OnboardingPageData(
    val photoKey: String,
    val title: String,
    val description: String,
    val badge: String
)

@Composable
fun OnboardingScreen(
    onFinish: () -> Unit
) {
    val pages = remember {
        listOf(
            OnboardingPageData(
                photoKey = "onboarding",
                title = "Pantau hewanmu dari mana saja",
                description = "Lihat foto terbaru, jadwal makan, aktivitas bermain, dan kondisi kesehatan hewan selama dititipkan.",
                badge = "Live Pet Update"
            ),
            OnboardingPageData(
                photoKey = "hero",
                title = "Smart Room Availability anti bentrok",
                description = "Cek ketersediaan kamar Pet Hotel dan kuota Pet Daycare secara real-time sebelum memesan.",
                badge = "Smart Availability"
            ),
            OnboardingPageData(
                photoKey = "cat_mochi",
                title = "Pet Health Record terorganisasi",
                description = "Simpan data vaksinasi, alergi makanan, dan kebutuhan khusus agar staf merawat hewanmu dengan tepat.",
                badge = "Health Record"
            )
        )
    }
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { pageIndex ->
            val page = pages[pageIndex]
            Box(modifier = Modifier.fillMaxSize()) {
                PetCarePhoto(
                    photoKey = page.photoKey,
                    contentDescription = page.title,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    PeachHeroOverlayDark.copy(alpha = 0.45f),
                                    PeachHeroOverlayDark.copy(alpha = 0.92f)
                                )
                            )
                        )
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            PetCareLogoBadge()
            Surface(
                shape = RoundedCornerShape(50),
                color = PureWhite.copy(alpha = 0.25f)
            ) {
                TextButton(
                    onClick = onFinish,
                    modifier = Modifier.testTag("onboarding_skip_button")
                ) {
                    Text(
                        text = stringResource(R.string.btn_skip),
                        style = MaterialTheme.typography.labelLarge,
                        color = PureWhite
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 24.dp)
        ) {
            val current = pages[pagerState.currentPage]
            Surface(
                shape = RoundedCornerShape(50),
                color = PeachPrimary
            ) {
                Text(
                    text = current.badge,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = PureWhite,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = current.title,
                style = MaterialTheme.typography.headlineMedium,
                color = PureWhite
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = current.description,
                style = MaterialTheme.typography.bodyLarge,
                color = PureWhite.copy(alpha = 0.88f)
            )
            Spacer(modifier = Modifier.height(20.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(pages.size) { index ->
                    val selected = index == pagerState.currentPage
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(if (selected) 26.dp else 8.dp)
                            .clip(CircleShape)
                            .background(if (selected) PeachPrimary else PureWhite.copy(alpha = 0.45f))
                    )
                }
            }
            Spacer(modifier = Modifier.height(22.dp))

            PeachPrimaryButton(
                text = if (pagerState.currentPage == pages.lastIndex) "Mulai Sekarang" else stringResource(R.string.btn_next),
                testTag = "onboarding_next_button",
                onClick = {
                    if (pagerState.currentPage < pages.lastIndex) {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    } else {
                        onFinish()
                    }
                }
            )
        }
    }
}

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    onBackToSplash: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isRegisterMode by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
        ) {
            PetCarePhoto(
                photoKey = "hero",
                contentDescription = "PetCare Boarding",
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                PeachPrimary.copy(alpha = 0.35f),
                                PeachHeroOverlayDark.copy(alpha = 0.72f)
                            )
                        )
                    )
            )
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                PetCareLogoBadge()
                if (onBackToSplash != null) {
                    TextButton(onClick = onBackToSplash) {
                        Text("Info", color = PureWhite)
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = WarmCream,
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-24).dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 24.dp)
            ) {
                Text(
                    text = if (isRegisterMode) "Buat Akun PetCare" else stringResource(R.string.auth_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isRegisterMode) {
                        "Daftar untuk menyimpan data hewan dan memesan layanan penitipan."
                    } else {
                        stringResource(R.string.auth_subtitle)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(18.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(4.dp)) {
                        AuthModeTab(
                            label = "Masuk",
                            selected = !isRegisterMode,
                            onClick = {
                                isRegisterMode = false
                                errorMessage = null
                            },
                            modifier = Modifier.weight(1f).testTag("auth_tab_login")
                        )
                        AuthModeTab(
                            label = "Daftar",
                            selected = isRegisterMode,
                            onClick = {
                                isRegisterMode = true
                                errorMessage = null
                            },
                            modifier = Modifier.weight(1f).testTag("auth_tab_register")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (isRegisterMode) {
                    AuthInputField(
                        value = name,
                        onValueChange = { name = it },
                        label = "Nama Lengkap",
                        leadingIcon = Icons.Default.Person,
                        testTag = "auth_name_input"
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    AuthInputField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = "Nomor WhatsApp / Telepon",
                        leadingIcon = Icons.Default.Phone,
                        keyboardType = KeyboardType.Phone,
                        testTag = "auth_phone_input"
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                AuthInputField(
                    value = email,
                    onValueChange = { email = it },
                    label = "Email",
                    leadingIcon = Icons.Default.Email,
                    keyboardType = KeyboardType.Email,
                    testTag = "auth_email_input"
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Kata Sandi") },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = PeachPrimaryDark) },
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Tampilkan sandi",
                                tint = TextSecondary
                            )
                        }
                    },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PeachPrimary,
                        unfocusedBorderColor = BorderSubtle,
                        focusedContainerColor = PureWhite,
                        unfocusedContainerColor = PureWhite
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("auth_password_input")
                )

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    ErrorBanner(message = errorMessage!!)
                }

                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = {
                        errorMessage = null
                        isLoading = true
                        scope.launch {
                            val result = if (isRegisterMode) {
                                LocalAuthManager.registerCustomer(context, name, email, phone, password)
                            } else {
                                LocalAuthManager.signInWithEmail(context, email, password)
                            }
                            isLoading = false
                            result.onSuccess { onAuthSuccess() }
                                .onFailure { err -> errorMessage = err.localizedMessage ?: "Autentikasi gagal." }
                        }
                    },
                    enabled = !isLoading,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PeachPrimary,
                        contentColor = PureWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("auth_submit_button")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = PureWhite,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = if (isRegisterMode) "Daftar Sekarang" else "Masuk",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Masuk menggunakan email dan kata sandi akun PetCare Anda yang terdaftar.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun AuthModeTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) PeachPrimary else Color.Transparent,
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) PureWhite else TextSecondary
            )
        }
    }
}

@Composable
private fun AuthInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text,
    testTag: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        leadingIcon = { Icon(leadingIcon, contentDescription = null, tint = PeachPrimaryDark) },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PeachPrimary,
            unfocusedBorderColor = BorderSubtle,
            focusedContainerColor = PureWhite,
            unfocusedContainerColor = PureWhite
        ),
        modifier = Modifier.fillMaxWidth().testTag(testTag)
    )
}
