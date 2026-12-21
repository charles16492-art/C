package com.docflow.app

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.text.TextStyle
import java.io.File
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DocTheme { AppRoot() } }
    }
}

sealed class Screen {
    data object Home : Screen()
    data object DocCountry : Screen()
    data object DocType : Screen()
    data class DocSteps(val step: Int) : Screen()
    data object DocResult : Screen()
    data class Placeholder(val tool: Tool) : Screen()
}

@Composable
fun AppRoot() {
    var screen by remember { mutableStateOf<Screen>(Screen.Home) }
    var form by remember { mutableStateOf(DocForm()) }
    var country by remember { mutableStateOf(Country.US) }
    var docType by remember { mutableStateOf(DocType.PASSPORT) }

    when (val s = screen) {
        is Screen.Home -> HomeScreen(onTool = { t ->
            screen = if (t == Tool.DOCUMENT) Screen.DocCountry else Screen.Placeholder(t)
        })
        is Screen.DocCountry -> CountryScreen(
            onBack = { screen = Screen.Home },
            onPick = { country = it; screen = Screen.DocType }
        )
        is Screen.DocType -> DocTypeScreen(
            country = country,
            onBack = { screen = Screen.DocCountry },
            onPick = {
                docType = it
                form = DocForm()
                screen = Screen.DocSteps(1)
            }
        )
        is Screen.DocSteps -> StepsScreen(
            step = s.step,
            form = form,
            onForm = { form = it },
            onBack = {
                if (s.step == 1) screen = Screen.DocType
                else screen = Screen.DocSteps(s.step - 1)
            },
            onNext = {
                if (s.step >= 3) screen = Screen.DocResult
                else screen = Screen.DocSteps(s.step + 1)
            }
        )
        is Screen.DocResult -> ResultScreen(
            form = form,
            country = country,
            docType = docType,
            onBack = { screen = Screen.DocSteps(3) },
            onHome = { screen = Screen.Home }
        )
        is Screen.Placeholder -> PlaceholderScreen(s.tool) { screen = Screen.Home }
    }
}

fun Modifier.tap(onClick: () -> Unit) = this.clickable(
    indication = null,
    interactionSource = MutableInteractionSource(),
    onClick = onClick
)

@Composable
fun HomeScreen(onTool: (Tool) -> Unit) {
    val p = pal()
    Column(
        Modifier.fillMaxSize().background(p.bg).statusBarsPadding().padding(20.dp)
    ) {
        Text("DocFlow", color = p.text, fontSize = 26.sp, fontWeight = FontWeight.Bold, fontFamily = Newsreader)
        Spacer(Modifier.height(4.dp))
        Text("Tools for documents and media", color = p.muted, fontSize = 13.sp, fontFamily = DmSans)
        Spacer(Modifier.height(24.dp))
        val tools = listOf(Tool.DOCUMENT, Tool.VIRTUAL_CAMERA, Tool.DEEPFAKE, Tool.OBS_CONNECT)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ToolTile(tools[0], Modifier.weight(1f), enabled = true) { onTool(tools[0]) }
                ToolTile(tools[1], Modifier.weight(1f), enabled = false) { }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ToolTile(tools[2], Modifier.weight(1f), enabled = false) { }
                ToolTile(tools[3], Modifier.weight(1f), enabled = false) { }
            }
        }
    }
}

@Composable
fun ToolTile(tool: Tool, modifier: Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    val p = pal()
    val shape = RoundedCornerShape(16.dp)
    val bg = if (enabled) p.surface else p.soft.copy(alpha = 0.5f)
    val fg = if (enabled) p.text else p.muted
    val sub = if (enabled) p.muted else p.muted.copy(alpha = 0.6f)
    Column(
        modifier
            .aspectRatio(1f)
            .clip(shape)
            .background(bg)
            .border(1.dp, p.border, shape)
            .then(if (enabled) Modifier.tap(onClick) else Modifier)
            .padding(16.dp)
    ) {
        Box(
            Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(if (enabled) p.soft else p.border.copy(alpha = 0.35f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                when (tool) {
                    Tool.DOCUMENT -> "ID"
                    Tool.VIRTUAL_CAMERA -> "CAM"
                    Tool.DEEPFAKE -> "AI"
                    Tool.OBS_CONNECT -> "OBS"
                },
                color = if (enabled) p.ink else p.muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = DmSans
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(tool.title, color = fg, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, fontFamily = DmSans)
        Spacer(Modifier.height(4.dp))
        Text(if (enabled) tool.subtitle else "Unavailable", color = sub, fontSize = 12.sp, lineHeight = 16.sp, fontFamily = DmSans)
    }
}

@Composable
fun TopBar(title: String, onBack: () -> Unit) {
    val p = pal()
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(p.soft).tap(onBack),
            contentAlignment = Alignment.Center
        ) {
            Text("<", color = p.text, fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = DmSans)
        }
        Spacer(Modifier.width(12.dp))
        Text(title, color = p.text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, fontFamily = DmSans)
    }
}

@Composable
fun SoftBox(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val p = pal()
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier
            .clip(shape)
            .background(p.surface)
            .border(1.dp, p.border, shape)
            .then(if (onClick != null) Modifier.tap(onClick) else Modifier)
            .padding(16.dp),
        content = content
    )
}

@Composable
fun CountryScreen(onBack: () -> Unit, onPick: (Country) -> Unit) {
    val p = pal()
    Column(Modifier.fillMaxSize().background(p.bg).statusBarsPadding().padding(20.dp)) {
        TopBar("Select country", onBack)
        Spacer(Modifier.height(8.dp))
        Text("Currently available", color = p.muted, fontSize = 13.sp, fontFamily = DmSans)
        Spacer(Modifier.height(16.dp))
        SoftBox(Modifier.fillMaxWidth(), onClick = { onPick(Country.US) }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(Country.US.flag, fontSize = 22.sp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(Country.US.label, color = p.text, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, fontFamily = DmSans)
                    Text("Passport card & driving licence", color = p.muted, fontSize = 12.sp, fontFamily = DmSans)
                }
                Text(">", color = p.muted, fontSize = 18.sp)
            }
        }
    }
}

@Composable
fun DocTypeScreen(country: Country, onBack: () -> Unit, onPick: (DocType) -> Unit) {
    val p = pal()
    Column(Modifier.fillMaxSize().background(p.bg).statusBarsPadding().padding(20.dp)) {
        TopBar("${country.flag}  Document type", onBack)
        Spacer(Modifier.height(8.dp))
        Text(country.label, color = p.muted, fontSize = 13.sp, fontFamily = DmSans)
        Spacer(Modifier.height(16.dp))
        SoftBox(Modifier.fillMaxWidth(), onClick = { onPick(DocType.PASSPORT) }) {
            Text(DocType.PASSPORT.label, color = p.text, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, fontFamily = DmSans)
            Spacer(Modifier.height(2.dp))
            Text("US passport card layout (not book)", color = p.muted, fontSize = 12.sp, fontFamily = DmSans)
        }
        Spacer(Modifier.height(10.dp))
        SoftBox(Modifier.fillMaxWidth()) {
            Text(DocType.DRIVING_LICENCE.label, color = p.muted, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, fontFamily = DmSans)
            Spacer(Modifier.height(2.dp))
            Text("Unavailable", color = p.muted.copy(alpha = 0.7f), fontSize = 12.sp, fontFamily = DmSans)
        }
    }
}

@Composable
fun StepChip(label: String, active: Boolean, done: Boolean) {
    val p = pal()
    val bg = when {
        active -> p.ink
        done -> p.done
        else -> p.surface
    }
    val fg = when {
        active -> p.onInk
        done -> Color(0xFFB0AFA8)
        else -> p.muted
    }
    Box(
        Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .border(1.dp, if (active) p.ink else if (done) p.done else p.border, RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(label, color = fg, fontSize = 12.sp, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal, fontFamily = DmSans)
    }
}

@Composable
fun PrimaryBtn(text: String, onClick: () -> Unit) {
    val p = pal()
    Box(
        Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(12.dp)).background(p.ink).tap(onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = p.onInk, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, fontFamily = DmSans)
    }
}

@Composable
fun AccentBtn(text: String, onClick: () -> Unit) {
    val p = pal()
    Box(
        Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(12.dp)).background(p.accent).tap(onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = p.onAccent, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, fontFamily = DmSans)
    }
}

@Composable
fun OutlineBtn(text: String, onClick: () -> Unit) {
    val p = pal()
    Box(
        Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(12.dp)).border(1.dp, p.border, RoundedCornerShape(12.dp)).tap(onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = p.text, fontWeight = FontWeight.Medium, fontSize = 15.sp, fontFamily = DmSans)
    }
}

@Composable
fun FieldLabel(text: String, required: Boolean = false) {
    val p = pal()
    Row {
        if (required) Text("* ", color = p.accent, fontSize = 13.sp, fontFamily = DmSans)
        Text(text, color = p.muted, fontSize = 13.sp, fontFamily = DmSans)
    }
}

@Composable
fun TextBox(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    enabled: Boolean = true,
    trailing: @Composable (() -> Unit)? = null
) {
    val p = pal()
    Row(
        Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (enabled) p.soft else p.border.copy(alpha = 0.4f))
            .border(1.dp, p.border, RoundedCornerShape(10.dp))
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (enabled) {
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = TextStyle(color = p.text, fontSize = 15.sp, fontFamily = DmSans),
                    decorationBox = { inner ->
                        if (value.isEmpty()) Text(placeholder, color = p.muted, fontSize = 15.sp, fontFamily = DmSans)
                        inner()
                    }
                )
            } else {
                Text(if (value.isEmpty()) placeholder else value, color = p.text, fontSize = 15.sp, fontFamily = DmSans)
            }
        }
        trailing?.invoke()
    }
}

@Composable
fun StepsScreen(
    step: Int,
    form: DocForm,
    onForm: (DocForm) -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    val p = pal()
    var nameError by remember { mutableStateOf<String?>(null) }
    var validationError by remember { mutableStateOf<String?>(null) }
    var showStatePicker by remember { mutableStateOf(false) }
    var showDobPicker by remember { mutableStateOf(false) }
    var showIssuePicker by remember { mutableStateOf(false) }
    var showAddressPicker by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().background(p.bg).statusBarsPadding().padding(20.dp)) {
        TopBar("Information", onBack)
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (i in 1..3) {
                StepChip("Step $i", active = i == step, done = i < step)
            }
        }
        Spacer(Modifier.height(12.dp))
        OutlineBtn("Auto fill") {
            onForm(DocForm.autoFill())
            nameError = null
        }
        Spacer(Modifier.height(16.dp))

        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            when (step) {
                1 -> {
                    FieldLabel("First name", required = true)
                    TextBox(form.firstName, {
                        if (lettersOnly(it)) {
                            onForm(form.copy(firstName = it))
                            nameError = null
                        } else nameError = "(!) Numbers is not allowed in names"
                    }, "First name")
                    FieldLabel("Last name", required = true)
                    TextBox(form.lastName, {
                        if (lettersOnly(it)) {
                            onForm(form.copy(lastName = it))
                            nameError = null
                        } else nameError = "(!) Numbers is not allowed in names"
                    }, "Last name")
                    nameError?.let { Text(it, color = p.danger, fontSize = 12.sp, fontFamily = DmSans) }

                    FieldLabel("Document number")
                    TextBox(form.docNumber, {}, enabled = false, trailing = {
                        Box(
                            Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)).background(p.surface).border(1.dp, p.border, RoundedCornerShape(8.dp)).tap {
                                onForm(form.copy(docNumber = DocForm.randomDocId()))
                            },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("<>", color = p.ink, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = DmSans)
                        }
                    })

                    FieldLabel("Sex")
                    TextBox(form.sex, {}, enabled = false, trailing = {
                        Box(
                            Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)).background(p.surface).border(1.dp, p.border, RoundedCornerShape(8.dp)).tap {
                                onForm(form.copy(sex = if (form.sex == "M") "F" else "M"))
                            },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("M/F", color = p.ink, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = DmSans)
                        }
                    })
                }
                2 -> {
                    FieldLabel("Date of birth", required = true)
                    TextBox(form.dob.ifEmpty { "Tap to pick" }, {}, enabled = false, trailing = {
                        Box(Modifier.tap { showDobPicker = true }.padding(4.dp)) {
                            Text("Pick", color = p.accent, fontSize = 13.sp, fontFamily = DmSans)
                        }
                    })
                    if (showDobPicker) {
                        SimpleDatePicker(
                            title = "Date of birth",
                            minYear = 1960,
                            maxYear = 2004,
                            onPick = { m, d, y ->
                                onForm(form.copy(dob = DocForm.fmt(m, d, y)))
                                showDobPicker = false
                            },
                            onDismiss = { showDobPicker = false }
                        )
                    }

                    FieldLabel("Date of issue", required = true)
                    TextBox(form.issueDate.ifEmpty { "Tap to pick" }, {}, enabled = false, trailing = {
                        Box(Modifier.tap { showIssuePicker = true }.padding(4.dp)) {
                            Text("Pick", color = p.accent, fontSize = 13.sp, fontFamily = DmSans)
                        }
                    })
                    if (showIssuePicker) {
                        SimpleDatePicker(
                            title = "Date of issue",
                            minYear = 2019,
                            maxYear = LocalDate.now().year,
                            onPick = { m, d, y ->
                                onForm(form.copy(
                                    issueDate = DocForm.fmt(m, d, y),
                                    expiryDate = DocForm.expiryFromIssue(m, d, y)
                                ))
                                showIssuePicker = false
                            },
                            onDismiss = { showIssuePicker = false }
                        )
                    }

                    FieldLabel("Date of expiry")
                    TextBox(form.expiryDate.ifEmpty { "Set after issue date" }, {}, enabled = false)

                    FieldLabel("Address", required = true)
                    TextBox(form.address.ifEmpty { "Tap to select" }, {}, enabled = false, trailing = {
                        Box(Modifier.tap { showAddressPicker = true }.padding(4.dp)) {
                            Text("Pick", color = p.accent, fontSize = 13.sp, fontFamily = DmSans)
                        }
                    })
                    if (showAddressPicker) {
                        AddressPicker(
                            onPick = { a -> onForm(form.copy(address = a)); showAddressPicker = false },
                            onDismiss = { showAddressPicker = false }
                        )
                    }

                    FieldLabel("Place of birth", required = true)
                    TextBox(form.placeOfBirth.ifEmpty { "Tap to select state" }, {}, enabled = false, trailing = {
                        Box(Modifier.tap { showStatePicker = true }.padding(4.dp)) {
                            Text("State", color = p.accent, fontSize = 13.sp, fontFamily = DmSans)
                        }
                    })
                    if (showStatePicker) {
                        StatePicker(
                            onPick = { st -> onForm(form.copy(placeOfBirth = "$st, U.S.A.")); showStatePicker = false },
                            onDismiss = { showStatePicker = false }
                        )
                    }
                }
                3 -> {
                    Text("Review", color = p.text, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, fontFamily = DmSans)
                    SoftBox(Modifier.fillMaxWidth()) {
                        Text("${form.firstName} ${form.lastName}".trim(), color = p.text, fontWeight = FontWeight.Bold, fontSize = 16.sp, fontFamily = DmSans)
                        Spacer(Modifier.height(6.dp))
                        Text("Sex ${form.sex}  ·  ${form.docNumber}", color = p.muted, fontSize = 13.sp, fontFamily = DmSans)
                        Text("DOB ${form.dob}", color = p.muted, fontSize = 13.sp, fontFamily = DmSans)
                        Text("Issue ${form.issueDate}  ·  Exp ${form.expiryDate}", color = p.muted, fontSize = 13.sp, fontFamily = DmSans)
                        Text(form.placeOfBirth, color = p.muted, fontSize = 13.sp, fontFamily = DmSans)
                        Text(form.address, color = p.muted, fontSize = 13.sp, fontFamily = DmSans)
                    }
                    Text("Photo is fixed exemplar for this build. Generate applies your fields to front + back.", color = p.muted, fontSize = 12.sp, lineHeight = 16.sp, fontFamily = DmSans)
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        validationError?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = p.danger, fontSize = 12.sp, fontFamily = DmSans)
        }
        if (step < 3) PrimaryBtn("Continue") {
            val missing = when (step) {
                1 -> when {
                    form.firstName.isBlank() -> "Enter a first name to continue."
                    form.lastName.isBlank() -> "Enter a last name to continue."
                    else -> null
                }
                2 -> when {
                    form.dob.isBlank() -> "Select a date of birth."
                    form.issueDate.isBlank() -> "Select an issue date."
                    form.expiryDate.isBlank() -> "Issue date is required to calculate expiry."
                    form.address.isBlank() -> "Select an address."
                    form.placeOfBirth.isBlank() -> "Select a place of birth."
                    else -> null
                }
                else -> null
            }
            validationError = missing
            if (missing == null) onNext()
        }
        else AccentBtn("Generate", onClick = onNext)
    }
}

@Composable
fun SimpleDatePicker(title: String, minYear: Int, maxYear: Int, onPick: (Int, Int, Int) -> Unit, onDismiss: () -> Unit) {
    val p = pal()
    var m by remember { mutableStateOf(6) }
    var d by remember { mutableStateOf(15) }
    var y by remember { mutableStateOf((minYear + maxYear) / 2) }
    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0x99000000))
            .tap(onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(20.dp))
                .background(p.surface)
                .border(1.dp, p.border, RoundedCornerShape(20.dp))
                .tap { /* absorb */ }
                .padding(20.dp)
        ) {
            Text(title, color = p.text, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, fontFamily = Newsreader)
            Spacer(Modifier.height(6.dp))
            Text("Scroll values then confirm", color = p.muted, fontSize = 12.sp, fontFamily = DmSans)
            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                WheelColumn("Month", m, 1, 12) { m = it }
                WheelColumn("Day", d, 1, 28) { d = it }
                WheelColumn("Year", y, minYear, maxYear) { y = it }
            }
            Spacer(Modifier.height(20.dp))
            PrimaryBtn("Confirm") { onPick(m, d, y) }
            Spacer(Modifier.height(8.dp))
            OutlineBtn("Cancel", onDismiss)
        }
    }
}

@Composable
fun WheelColumn(label: String, value: Int, min: Int, max: Int, onChange: (Int) -> Unit) {
    val p = pal()
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = p.muted, fontSize = 11.sp, fontFamily = DmSans)
        Spacer(Modifier.height(8.dp))
        Box(
            Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(p.soft)
                .tap { if (value < max) onChange(value + 1) },
            contentAlignment = Alignment.Center
        ) { Text("+", color = p.ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = DmSans) }
        Spacer(Modifier.height(8.dp))
        Text(
            if (label == "Year") "$value" else "%02d".format(value),
            color = p.text,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            fontFamily = DmSans
        )
        Spacer(Modifier.height(8.dp))
        Box(
            Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(p.soft)
                .tap { if (value > min) onChange(value - 1) },
            contentAlignment = Alignment.Center
        ) { Text("-", color = p.ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = DmSans) }
    }
}

@Composable
fun StatePicker(onPick: (String) -> Unit, onDismiss: () -> Unit) {
    val p = pal()
    Box(
        Modifier.fillMaxSize().background(Color(0x99000000)).tap(onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.7f)
                .clip(RoundedCornerShape(20.dp))
                .background(p.surface)
                .border(1.dp, p.border, RoundedCornerShape(20.dp))
                .tap { }
                .padding(16.dp)
        ) {
            Text("Place of birth", color = p.text, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, fontFamily = Newsreader)
            Spacer(Modifier.height(4.dp))
            Text("Select a state", color = p.muted, fontSize = 12.sp, fontFamily = DmSans)
            Spacer(Modifier.height(12.dp))
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                US_STATES.forEach { st ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .tap { onPick(st) }
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(st, color = p.text, fontSize = 15.sp, fontFamily = DmSans, modifier = Modifier.weight(1f))
                        Text(">", color = p.muted, fontSize = 14.sp)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlineBtn("Cancel", onDismiss)
        }
    }
}

val SAMPLE_ADDRESSES = listOf(
    "1247 Oak Street, Austin, TX 78701",
    "88 Maple Avenue, Brooklyn, NY 11201",
    "301 Pine Road, Seattle, WA 98101",
    "15 Cedar Lane, Chicago, IL 60614",
    "420 Elm Court, Denver, CO 80203",
    "9 Birch Boulevard, Miami, FL 33101",
    "77 Willow Way, Boston, MA 02108",
    "512 Spruce Street, Portland, OR 97201"
)

@Composable
fun AddressPicker(onPick: (String) -> Unit, onDismiss: () -> Unit) {
    val p = pal()
    Box(
        Modifier.fillMaxSize().background(Color(0x99000000)).tap(onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.65f)
                .clip(RoundedCornerShape(20.dp))
                .background(p.surface)
                .border(1.dp, p.border, RoundedCornerShape(20.dp))
                .tap { }
                .padding(16.dp)
        ) {
            Text("Address", color = p.text, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, fontFamily = Newsreader)
            Spacer(Modifier.height(4.dp))
            Text("Pick one", color = p.muted, fontSize = 12.sp, fontFamily = DmSans)
            Spacer(Modifier.height(12.dp))
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                SAMPLE_ADDRESSES.forEach { addr ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .tap { onPick(addr) }
                            .padding(vertical = 12.dp, horizontal = 8.dp)
                    ) {
                        Text(addr, color = p.text, fontSize = 14.sp, fontFamily = DmSans, lineHeight = 18.sp)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlineBtn("Cancel", onDismiss)
        }
    }
}

@Composable
fun ResultScreen(
    form: DocForm,
    country: Country,
    docType: DocType,
    onBack: () -> Unit,
    onHome: () -> Unit
) {
    val p = pal()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val frontLayer = rememberGraphicsLayer()
    val backLayer = rememberGraphicsLayer()
    var exporting by remember { mutableStateOf(false) }
    var exportResult by remember { mutableStateOf<Exporter.Result?>(null) }
    var exportError by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier.fillMaxSize().background(p.bg).statusBarsPadding().padding(20.dp).verticalScroll(rememberScrollState())
    ) {
        TopBar("Result", onBack)
        Spacer(Modifier.height(16.dp))
        Text("${country.flag}  ${docType.label}", color = p.muted, fontSize = 13.sp, fontFamily = DmSans)
        Spacer(Modifier.height(12.dp))

        PassportFront(
            form = form,
            modifier = Modifier.drawWithContent {
                frontLayer.record { this@drawWithContent.drawContent() }
                drawLayer(frontLayer)
            }
        )
        Spacer(Modifier.height(16.dp))
        PassportBack(
            form = form,
            modifier = Modifier.drawWithContent {
                backLayer.record { this@drawWithContent.drawContent() }
                drawLayer(backLayer)
            }
        )

        Spacer(Modifier.height(16.dp))

        if (exporting) {
            Text("Exporting…", color = p.muted, fontSize = 12.sp, fontFamily = DmSans)
            Spacer(Modifier.height(8.dp))
        }

        AccentBtn(if (exporting) "Exporting…" else "Export PNG + PDF") {
            if (exporting) return@AccentBtn
            exporting = true
            exportError = null
            scope.launch {
                try {
                    // toImageBitmap returns a hardware-backed bitmap on API 26+; copy to ARGB_8888
                    // so PNG/PDF compress and canvas.drawBitmap both work.
                    val frontBitmap = frontLayer.toImageBitmap().asAndroidBitmap()
                        .copy(Bitmap.Config.ARGB_8888, false)
                        ?: error("front bitmap copy failed")
                    val backBitmap = backLayer.toImageBitmap().asAndroidBitmap()
                        .copy(Bitmap.Config.ARGB_8888, false)
                        ?: error("back bitmap copy failed")
                    exportResult = withContext(Dispatchers.IO) {
                        Exporter.save(context, frontBitmap, backBitmap, form)
                    }
                } catch (e: Exception) {
                    exportError = e.message ?: e.javaClass.simpleName
                } finally {
                    exporting = false
                }
            }
        }

        exportError?.let {
            Spacer(Modifier.height(10.dp))
            Text("Export failed: $it", color = p.danger, fontSize = 12.sp, fontFamily = DmSans)
        }

        exportResult?.let { r ->
            Spacer(Modifier.height(14.dp))
            SoftBox(Modifier.fillMaxWidth()) {
                Text("Saved", color = p.text, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, fontFamily = DmSans)
                Spacer(Modifier.height(8.dp))
                Text(r.front.absolutePath, color = p.muted, fontSize = 10.sp, fontFamily = DmSans, lineHeight = 14.sp)
                Text(r.back.absolutePath, color = p.muted, fontSize = 10.sp, fontFamily = DmSans, lineHeight = 14.sp)
                Text(r.pdf.absolutePath, color = p.muted, fontSize = 10.sp, fontFamily = DmSans, lineHeight = 14.sp)
            }
            Spacer(Modifier.height(10.dp))
            OutlineBtn("Share PDF") { sharePdf(context, r.pdf) }
        }

        Spacer(Modifier.height(10.dp))
        OutlineBtn("Back to home", onHome)
    }
}

private fun sharePdf(context: Context, file: File) {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Share PDF"))
}

@Composable
fun PassportFront(form: DocForm, modifier: Modifier = Modifier) {
    val navy = Color(0xFF0B2E6B)
    val label = Color(0xFF5C6B7A)
    val cream = Color(0xFFF4F0E4)
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(cream)
            .border(1.dp, Color(0xFFC4BBA8), RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            "UNITED STATES OF AMERICA",
            color = navy,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
            fontFamily = DmSans,
            letterSpacing = 0.6.sp
        )
        Text(
            "*  PASSPORT CARD  *",
            color = navy,
            fontSize = 10.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
            fontFamily = DmSans
        )
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth()) {
            Box(
                Modifier
                    .width(78.dp)
                    .height(98.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color(0xFFD6D0C2))
                    .border(0.5.dp, Color(0xFFA8A090), RoundedCornerShape(3.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("PHOTO", color = Color(0xFF8A8476), fontSize = 10.sp, fontFamily = DmSans)
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Row(Modifier.fillMaxWidth()) {
                    Column(Modifier.weight(1.2f)) {
                        Text("Surname", color = label, fontSize = 8.sp, fontFamily = DmSans)
                        Text(form.lastName.uppercase().ifEmpty { "—" }, color = navy, fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = DmSans, maxLines = 1)
                        Spacer(Modifier.height(3.dp))
                        Text("Given Names", color = label, fontSize = 8.sp, fontFamily = DmSans)
                        Text(form.firstName.uppercase().ifEmpty { "—" }, color = navy, fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = DmSans, maxLines = 1)
                    }
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                        Text("Nationality", color = label, fontSize = 8.sp, fontFamily = DmSans)
                        Text("USA", color = navy, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = DmSans)
                        Spacer(Modifier.height(3.dp))
                        Text("Passport Card no.", color = label, fontSize = 8.sp, fontFamily = DmSans)
                        Text(form.docNumber, color = navy, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = DmSans)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row {
                    Column(Modifier.weight(0.5f)) {
                        Text("Sex", color = label, fontSize = 8.sp, fontFamily = DmSans)
                        Text(form.sex.ifEmpty { "—" }, color = navy, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = DmSans)
                    }
                    Column(Modifier.weight(1f)) {
                        Text("Date of Birth", color = label, fontSize = 8.sp, fontFamily = DmSans)
                        Text(prettyDate(form.dob), color = navy, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = DmSans)
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text("Place of Birth", color = label, fontSize = 8.sp, fontFamily = DmSans)
                Text(form.placeOfBirth.ifEmpty { "—" }, color = navy, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = DmSans)
                Spacer(Modifier.height(4.dp))
                Row {
                    Column(Modifier.weight(1f)) {
                        Text("Issued on", color = label, fontSize = 8.sp, fontFamily = DmSans)
                        Text(prettyDate(form.issueDate), color = navy, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = DmSans)
                    }
                    Column(Modifier.weight(1f)) {
                        Text("Expires on", color = label, fontSize = 8.sp, fontFamily = DmSans)
                        Text(prettyDate(form.expiryDate), color = navy, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = DmSans)
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "UNITED STATES DEPARTMENT OF STATE",
            color = navy,
            fontSize = 8.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
            fontFamily = DmSans,
            letterSpacing = 0.4.sp
        )
    }
}

@Composable
fun PassportBack(form: DocForm, modifier: Modifier = Modifier) {
    val teal = Color(0xFF2A6B7C)
    val paper = Color(0xFFE8F0F2)
    val mrzYellow = Color(0xFFF5E6A3)
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(paper)
            .border(1.dp, Color(0xFFB8C9CE), RoundedCornerShape(12.dp))
    ) {
        Box(Modifier.fillMaxWidth().padding(12.dp)) {
            Text(
                form.cornerCode,
                color = teal,
                fontSize = 10.sp,
                fontFamily = DmSans,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.TopStart)
            )
            Text(
                form.backCode,
                color = teal,
                fontSize = 10.sp,
                fontFamily = DmSans,
                modifier = Modifier.align(Alignment.TopEnd)
            )
            Column(Modifier.padding(top = 28.dp)) {
                Text("UNITED STATES DEPARTMENT OF STATE", color = teal, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = DmSans)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Valid only for international land and sea travel between United States, Canada, Mexico, the Caribbean and Bermuda.",
                    color = teal,
                    fontSize = 9.sp,
                    lineHeight = 12.sp,
                    fontFamily = DmSans
                )
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Row(Modifier.width(130.dp).height(30.dp), horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                            val pattern = listOf(2,1,3,1,2,1,1,3,2,1,2,1,3,1,2,1,1,2,3,1,2,1,3,1,1,2)
                            pattern.forEach { w ->
                                Box(Modifier.width(w.dp).fillMaxHeight().background(Color(0xFF111111)))
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(form.docNumber.drop(1), color = teal, fontSize = 8.sp, fontFamily = DmSans)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(form.passSystemNum, color = Color(0xFF1A1A1A), fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = DmSans)
                        Spacer(Modifier.height(4.dp))
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF8B7355))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text("PASS SYSTEM", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold, fontFamily = DmSans)
                        }
                    }
                }
            }
        }
        Column(
            Modifier
                .fillMaxWidth()
                .background(mrzYellow)
                .padding(10.dp)
        ) {
            val mrz = buildMrz(form)
            mrz.forEach { line ->
                Text(line, color = Color(0xFF1A1A1A), fontSize = 11.sp, fontFamily = DmSans, letterSpacing = 0.5.sp)
            }
        }
    }
}

fun prettyDate(mmddyyyy: String): String {
    if (mmddyyyy.length < 10) return mmddyyyy.ifEmpty { "—" }
    val parts = mmddyyyy.split("/")
    if (parts.size != 3) return mmddyyyy
    val months = listOf("", "JAN", "FEB", "MAR", "APR", "MAY", "JUN", "JUL", "AUG", "SEP", "OCT", "NOV", "DEC")
    val m = parts[0].toIntOrNull() ?: return mmddyyyy
    val d = parts[1]
    val y = parts[2]
    val mon = months.getOrElse(m) { "???" }
    return "$d $mon $y"
}

/**
 * TD1 MRZ for the US passport card layout. Lines are 30 chars each.
 * Surname and given names come from the form; optional data is the
 * pass-system number if present.
 */
fun buildMrz(form: DocForm): List<String> {
    val docNumber = form.docNumber.take(9)
    val dob = yymmdd(form.dob)
    val expiry = yymmdd(form.expiryDate)
    val sex = form.sex.ifEmpty { "M" }
    val optional = form.passSystemNum.take(11)
    return Mrz.td1(
        docNumber = docNumber,
        dob = dob,
        sex = sex,
        expiry = expiry,
        nationality = "USA",
        surname = form.lastName,
        givenNames = form.firstName,
        optionalData = optional,
    )
}

private fun yymmdd(mmddyyyy: String): String {
    val p = mmddyyyy.split("/")
    if (p.size != 3 || p[2].length != 4) return "000000"
    return p[2].takeLast(2) + p[0].padStart(2, '0') + p[1].padStart(2, '0')
}

@Composable
fun PlaceholderScreen(tool: Tool, onBack: () -> Unit) {
    val p = pal()
    Column(Modifier.fillMaxSize().background(p.bg).statusBarsPadding().padding(20.dp)) {
        TopBar(tool.title, onBack)
        Spacer(Modifier.height(24.dp))
        SoftBox(Modifier.fillMaxWidth()) {
            Text(tool.title, color = p.text, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, fontFamily = DmSans)
            Spacer(Modifier.height(6.dp))
            Text("Reserved. Document is the active tool.", color = p.muted, fontSize = 13.sp, fontFamily = DmSans)
        }
    }
}
