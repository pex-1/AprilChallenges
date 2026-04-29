//import AppColors.FocusedColor
//import AppColors.InputInactive
//import androidx.compose.foundation.background
//import androidx.compose.foundation.border
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.foundation.text.KeyboardOptions
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.focus.FocusRequester
//import androidx.compose.ui.focus.focusRequester
//import androidx.compose.ui.focus.onFocusChanged
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.text.input.ImeAction
//import androidx.compose.ui.text.input.KeyboardType
//import androidx.compose.ui.text.style.TextAlign
//import androidx.compose.ui.tooling.preview.Preview
//import androidx.compose.ui.unit.dp
//import com.example.aprilminichallenges.ui.theme.TextSecondary
//import kotlinx.coroutines.delay
//
//private const val CORRECT_PIN = "2580"
//private const val PIN_LENGTH = 4
//
//private enum class PinState { Inactive, Success, Error }
//
//@Composable
//fun PinScreen() {
//    AppTheme {
//        PinScreenContent()
//    }
//}
//
//@Preview
//@Composable
//private fun PinScreenPreview() {
//    AppTheme {
//        PinScreenContent()
//    }
//}
//@Composable
//private fun PinScreenContent() {
//    val typography = LocalTypography.current
//    val spacing = LocalSpacing.current
//
//    val digits = remember { mutableStateListOf("", "", "", "") }
//    var pinState by remember { mutableStateOf(PinState.Inactive) }
//
//    val focusRequesters = remember { List(PIN_LENGTH) { FocusRequester() } }
//
//    // Auto-focus first field on launch
//    LaunchedEffect(Unit) {
//        focusRequesters[0].requestFocus()
//    }
//
//    // Evaluate PIN when all 4 digits are entered
//    LaunchedEffect(digits.toList()) {
//        if (digits.all { it.isNotEmpty() }) {
//            val entered = digits.joinToString("")
//            pinState = if (entered == CORRECT_PIN) PinState.Success else PinState.Error
//
//            if (pinState == PinState.Error) {
//                delay(700)
//                digits.indices.forEach { digits[it] = "" }
//                pinState = PinState.Inactive
//                focusRequesters[0].requestFocus()
//            }
//        }
//    }
//
//    Surface(
//        modifier = Modifier.fillMaxSize(),
//        color = MaterialTheme.colorScheme.background
//    ) {
//        Column(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(spacing.large),
//            verticalArrangement = Arrangement.Center,
//            horizontalAlignment = Alignment.CenterHorizontally
//        ) {
//            Text(
//                text = "Secure Vault",
//                style = typography.title,
//                color = MaterialTheme.colorScheme.onPrimary
//            )
//
//            Spacer(modifier = Modifier.height(spacing.small))
//
//            Text(
//                text = "Unlock your vault using your 4-digit PIN",
//                style = typography.body,
//                color = TextSecondary,
//                textAlign = TextAlign.Center
//            )
//
//            Spacer(modifier = Modifier.height(spacing.large))
//
//            PinInputRow(
//                digits = digits,
//                focusRequesters = focusRequesters,
//                enabled = pinState != PinState.Success,
//                onDigitChanged = { index, value ->
//                    digits[index] = value
//                    if (value.isNotEmpty() && index < PIN_LENGTH - 1) {
//                        focusRequesters[index + 1].requestFocus()
//                    }
//                },
//                onBackspace = { index ->
//                    if (digits[index].isNotEmpty()) {
//                        digits[index] = ""
//                    } else if (index > 0) {
//                        digits[index - 1] = ""
//                        focusRequesters[index - 1].requestFocus()
//                    }
//                }
//            )
//
//            Spacer(modifier = Modifier.height(spacing.medium))
//
//            ConfirmationIndicator(state = pinState)
//        }
//    }
//}
//
//@Composable
//private fun PinInputRow(
//    digits: List<String>,
//    focusRequesters: List<FocusRequester>,
//    enabled: Boolean,
//    onDigitChanged: (Int, String) -> Unit,
//    onBackspace: (Int) -> Unit,
//) {
//    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
//        digits.indices.forEach { i ->
//            PinField(
//                value = digits[i],
//                focusRequester = focusRequesters[i],
//                enabled = enabled,
//                onValueChange = { newVal ->
//                    // Take only the last char in case system pastes more
//                    val clean = newVal.filter { it.isDigit() }.takeLast(1)
//                    if (clean.isNotEmpty()) onDigitChanged(i, clean)
//                },
//                onBackspace = { onBackspace(i) }
//            )
//        }
//    }
//}
//
//@Composable
//private fun PinField(
//    value: String,
//    focusRequester: FocusRequester,
//    enabled: Boolean,
//    onValueChange: (String) -> Unit,
//    onBackspace: () -> Unit,
//) {
//    var isFocused by remember { mutableStateOf(false) }
//
//    val borderColor = when {
//        isFocused -> FocusedColor
//        else -> AppColors.Outline
//    }
//    val borderWidth = if (isFocused) 2.dp else 1.dp
//
//    OutlinedTextField(
//        value = value,
//        onValueChange = { new ->
//            if (new.isEmpty()) onBackspace()
//            else onValueChange(new)
//        },
//        placeholder = {
//            Box(
//                modifier = Modifier.fillMaxSize(),
//                contentAlignment = Alignment.Center
//            ) {
//                Text("0")
//            }
//        },
//        modifier = Modifier
//            .size(64.dp)
//            .background(InputInactive)
//            .focusRequester(focusRequester)
//            .onFocusChanged { isFocused = it.isFocused }
//            .border(borderWidth, borderColor, RoundedCornerShape(12.dp)),
//        enabled = enabled,
//        singleLine = true,
//        textStyle = LocalTypography.current.title.copy(textAlign = TextAlign.Center),
//        keyboardOptions = KeyboardOptions(
//            keyboardType = KeyboardType.NumberPassword,
//            imeAction = ImeAction.Next
//        ),
//        shape = RoundedCornerShape(12.dp),
//        colors = OutlinedTextFieldDefaults.colors(
//            focusedBorderColor = Color.Transparent,
//            unfocusedBorderColor = Color.Transparent,
//            disabledBorderColor = Color.Transparent,
//            focusedTextColor = Color.White,
//            unfocusedTextColor = Color.White,
//            disabledTextColor = Color.White,
//            cursorColor = Color.Transparent
//        )
//    )
//}
//
//@Composable
//private fun ConfirmationIndicator(state: PinState) {
//    val typography = LocalTypography.current
//
//    val (text, color) = when (state) {
//        PinState.Inactive -> "Enter PIN" to AppColors.Subtle
//        PinState.Success  -> "✓ Unlocked successfully" to AppColors.Success
//        PinState.Error    -> "✗ Wrong PIN" to AppColors.Error
//    }
//
//    Text(
//        text = text,
//        style = typography.caption,
//        color = color,
//        textAlign = TextAlign.Center
//    )
//}
