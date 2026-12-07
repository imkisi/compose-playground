package com.example.composeplayground.code_screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.composeplayground.core.model.PlaygroundExperiment
import kotlinx.coroutines.delay

@Composable
fun CodeScreenContainer(
    experiment: PlaygroundExperiment,
    onBackToHome: () -> Unit,
    onPlayExperiment: (Offset) -> Unit
) {
    var playButtonCenter by remember { mutableStateOf(Offset.Unspecified) }
    var isCopied by remember { mutableStateOf(false) }
    val clipboardManager = LocalClipboardManager.current

    // Reset ikon checklist tombol copy setelah 1.5 detik
    LaunchedEffect(isCopied) {
        if (isCopied) {
            delay(1500)
            isCopied = false
        }
    }

    // Highlight sintaks di-cache agar tidak dihitung ulang tiap recomposition
    val highlightedCode = remember(experiment.sourceCode) {
        highlightKotlinSyntax(experiment.sourceCode)
    }
    val lineCount = remember(experiment.sourceCode) {
        experiment.sourceCode.lines().size
    }

    Scaffold(
        containerColor = Color(0xFF0F1117),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackToHome) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Column {
                    Text(
                        text = experiment.indexLabel,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = Color(0xFF7B849B)
                    )
                    Text(
                        text = experiment.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onPlayExperiment(playButtonCenter) },
                containerColor = Color(0xFF0051FF),
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.onGloballyPositioned { coords ->
                    val pos = coords.positionInRoot()
                    playButtonCenter = Offset(
                        x = pos.x + coords.size.width / 2f,
                        y = pos.y + coords.size.height / 2f
                    )
                }
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "PLAY PREVIEW",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            color = Color(0xFF151821),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFF262B38))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // Header panel kode + tombol Copy
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "// ${experiment.id.uppercase()}.KT",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF82AAFF)
                    )

                    Surface(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(experiment.sourceCode))
                            isCopied = true
                        },
                        color = Color(0xFF1F2430),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, Color(0xFF2D3343))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isCopied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                contentDescription = "Copy Code",
                                tint = if (isCopied) Color(0xFFC3E88D) else Color(0xFF9BA3B8),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (isCopied) "COPIED" else "COPY",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isCopied) Color(0xFFC3E88D) else Color(0xFF9BA3B8)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Baris nomor + isi kode berwarna
                Row(modifier = Modifier.fillMaxWidth()) {
                    // Kolom nomor baris
                    Column(
                        modifier = Modifier.padding(end = 12.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        for (line in 1..lineCount) {
                            Text(
                                text = line.toString(),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                lineHeight = 19.sp,
                                color = Color(0xFF4B5368)
                            )
                        }
                    }

                    // Kolom kode dengan scroll horizontal agar baris panjang tidak berantakan
                    Box(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        Text(
                            text = highlightedCode,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            lineHeight = 19.sp
                        )
                    }
                }

                // Ruang ekstra bawah agar baris terakhir tidak tertutup tombol FAB Play
                Spacer(modifier = Modifier.height(64.dp))
            }
        }
    }
}

// HELPER SYNTAX HIGHLIGHTERE
private fun highlightKotlinSyntax(code: String): AnnotatedString = buildAnnotatedString {
    val baseColor = Color(0xFFD6DEEB)
    val keywordColor = Color(0xFFC792EA)
    val annotationColor = Color(0xFFFFCB6B)
    val typeColor = Color(0xFF82AAFF)
    val numberColor = Color(0xFFF78C6C)
    val stringColor = Color(0xFFC3E88D)
    val commentColor = Color(0xFF637777)

    append(code)
    addStyle(SpanStyle(color = baseColor), 0, code.length)

    // 1. Angka & Hex Color (contoh: 0xFF0051FF, 0.03f, 12)
    Regex("""\b(0x[0-9A-Fa-f]+|\d+(\.\d+)?f?)\b""").findAll(code).forEach { match ->
        addStyle(SpanStyle(color = numberColor), match.range.first, match.range.last + 1)
    }

    // 2. Tipe & Class PascalCase (contoh: Modifier, Canvas, Color, Offset, Float)
    Regex("""\b[A-Z][A-Za-z0-9_]*\b""").findAll(code).forEach { match ->
        addStyle(SpanStyle(color = typeColor), match.range.first, match.range.last + 1)
    }

    // 3. Keyword Kotlin
    val keywords = listOf(
        "fun", "val", "var", "if", "else", "for", "while", "do", "in",
        "return", "true", "false", "null", "by", "const", "private", "public"
    )
    Regex("""\b(${keywords.joinToString("|")})\b""").findAll(code).forEach { match ->
        addStyle(
            SpanStyle(color = keywordColor, fontWeight = FontWeight.SemiBold),
            match.range.first,
            match.range.last + 1
        )
    }

    // 4. Anotasi (contoh: @Composable, @Language)
    Regex("""@[A-Za-z0-9_]+""").findAll(code).forEach { match ->
        addStyle(SpanStyle(color = annotationColor), match.range.first, match.range.last + 1)
    }

    // 5. String literal ("...")
    Regex("""\"[^\"]*\"""").findAll(code).forEach { match ->
        addStyle(SpanStyle(color = stringColor), match.range.first, match.range.last + 1)
    }

    // 6. Komentar satu baris (// ...) - diterapkan terakhir agar menimpa warna di dalam komentar
    Regex("""//.*""").findAll(code).forEach { match ->
        addStyle(
            SpanStyle(color = commentColor, fontStyle = FontStyle.Italic),
            match.range.first,
            match.range.last + 1
        )
    }
}