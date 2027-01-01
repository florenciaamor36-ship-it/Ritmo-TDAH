package com.riyadmondol2006.taskfern.ui.education

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.RadioButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import androidx.core.net.toUri
import androidx.compose.ui.platform.LocalUriHandler
import com.riyadmondol2006.taskfern.R
import com.riyadmondol2006.taskfern.ui.navigation.AppNavigator

private data class LearningModule(val title: Int, val body: Int, val action: Int)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EducationScreen(nav: AppNavigator) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val modules = remember {
        listOf(
            LearningModule(R.string.learn_module_basics_title, R.string.learn_module_basics_body, R.string.learn_module_basics_action),
            LearningModule(R.string.learn_module_adults_title, R.string.learn_module_adults_body, R.string.learn_module_adults_action),
            LearningModule(R.string.learn_module_assessment_title, R.string.learn_module_assessment_body, R.string.learn_module_assessment_action),
            LearningModule(R.string.learn_module_daily_title, R.string.learn_module_daily_body, R.string.learn_module_daily_action),
            LearningModule(R.string.learn_module_overwhelm_title, R.string.learn_module_overwhelm_body, R.string.learn_module_overwhelm_action),
            LearningModule(R.string.learn_module_care_title, R.string.learn_module_care_body, R.string.learn_module_care_action),
        )
    }
    var expanded by remember { mutableIntStateOf(-1) }
    var activeTest by rememberSaveable { mutableStateOf("") }
    var quizIndex by rememberSaveable { mutableIntStateOf(0) }
    var resultTest by rememberSaveable { mutableStateOf("") }
    var resultScore by rememberSaveable { mutableIntStateOf(-1) }
    val answers = remember(activeTest) {
        mutableStateListOf<Int>().apply { repeat(if (activeTest == "ASRS") ASRS_ITEMS.size else WURS_ITEMS.size) { add(-1) } }
    }
    val prefs = remember(context) { context.getSharedPreferences("learning_practice", Context.MODE_PRIVATE) }
    val done = remember {
        mutableStateListOf<Boolean>().apply {
            repeat(3) { add(prefs.getBoolean("practice_$it", false)) }
        }
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.learn_title)) },
                navigationIcon = { IconButton(onClick = nav::back) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = stringResource(R.string.action_back)) } },
            )
        },
    ) { insets ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 16.dp, end = 16.dp, top = insets.calculateTopPadding() + 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (activeTest.isNotBlank()) {
                item {
                    val questions = if (activeTest == "ASRS") ASRS_ITEMS else WURS_ITEMS
                    QuestionnaireRunner(activeTest, quizIndex, questions, answers,
                        onPrevious = { quizIndex = (quizIndex - 1).coerceAtLeast(0) },
                        onNext = { quizIndex = (quizIndex + 1).coerceAtMost(questions.lastIndex) },
                        onCancel = { activeTest = "" },
                        onFinish = {
                            val score = if (activeTest == "ASRS") asrsPartAScore(answers) else answers.sum()
                            resultTest = activeTest
                            resultScore = score
                            prefs.edit {
                                putInt("score_$activeTest", score)
                                putLong("score_${activeTest}_at", System.currentTimeMillis())
                                putString("answers_$activeTest", answers.joinToString(","))
                            }
                            activeTest = ""
                        })
                }
            }
            if (activeTest.isBlank() && resultTest.isNotBlank() && resultScore >= 0) {
                item {
                    Card(shape = MaterialTheme.shapes.extraLarge, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Resultado orientativo", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(if (resultTest == "ASRS") "ASRS · Parte A: $resultScore de 6" else "WURS-25 · puntaje bruto: $resultScore de 100", style = MaterialTheme.typography.titleMedium)
                            Text(if (resultTest == "ASRS") "4 o más respuestas en rango sombreado: tamizaje positivo; amerita evaluación adicional, no es diagnóstico. Puntaje bruto Parte A: 0–6." else if (resultScore >= 32) "Alcanza el corte 32 del estudio español en una muestra clínica específica; no es un corte diagnóstico ni una norma argentina." else "Por debajo del corte 32 de ese estudio español específico; no descarta TDAH. Ningún puntaje diagnostica.", style = MaterialTheme.typography.bodyMedium)
                            TextButton(onClick = { resultTest = "" }) { Text("Cerrar") }
                        }
                    }
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer), shape = MaterialTheme.shapes.extraLarge) {
                    Column(Modifier.fillMaxWidth().padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Book, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
                            Text(stringResource(R.string.learn_intro_title), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 12.dp))
                        }
                        Text(stringResource(R.string.learn_intro_body), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 10.dp))
                        Text(stringResource(R.string.learn_offline_badge), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 12.dp))
                    }
                }
            }
            item {
                Text(stringResource(R.string.learn_modules_heading), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
            }
            itemsIndexed(modules) { index, module ->
                Card(
                    onClick = { expanded = if (expanded == index) -1 else index },
                    modifier = Modifier.fillMaxWidth().animateContentSize(animationSpec = spring()),
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                ) {
                    Column(Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Lightbulb, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(24.dp))
                            Text(stringResource(module.title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f).padding(horizontal = 12.dp))
                            Icon(Icons.Outlined.ExpandMore, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        AnimatedVisibility(visible = expanded == index) {
                            Column(Modifier.padding(top = 14.dp)) {
                                Text(stringResource(module.body), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(10.dp))
                                Text(stringResource(module.action), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }
            item {
                Text(stringResource(R.string.learn_practice_heading), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                Text(stringResource(R.string.learn_practice_disclaimer), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp, bottom = 8.dp))
            }
            itemsIndexed(listOf(R.string.learn_practice_one, R.string.learn_practice_two, R.string.learn_practice_three)) { index, label ->
                Card(
                    onClick = {
                        done[index] = !done[index]
                        prefs.edit { putBoolean("practice_$index", done[index]) }
                    },
                    modifier = Modifier.fillMaxWidth().animateContentSize(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                ) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (done[index]) Icons.Outlined.CheckCircle else Icons.Outlined.TaskAlt, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(stringResource(label), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(start = 12.dp).weight(1f))
                        AssistChip(onClick = { done[index] = !done[index]; prefs.edit { putBoolean("practice_$index", done[index]) } }, label = { Text(stringResource(if (done[index]) R.string.learn_done else R.string.learn_try)) })
                    }
                }
            }
            item {
                Text("Cuestionarios", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                Text("Son herramientas de tamizaje, no diagnostican ni indican un nivel de TDAH. Respuestas y puntajes se guardan solo en este teléfono.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            item { AssessmentLaunchCard("ASRS v1.1 · síntomas actuales", "18 preguntas · últimos seis meses", onClick = { activeTest = "ASRS"; quizIndex = 0; resultTest = "" }) }
            item { AssessmentLaunchCard("WURS-25 · recuerdos de infancia", "25 preguntas · total bruto 0–100", onClick = { activeTest = "WURS"; quizIndex = 0; resultTest = "" }) }
            item {
                Card(shape = MaterialTheme.shapes.extraLarge, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                    Column(Modifier.fillMaxWidth().padding(18.dp)) {
                        Text("ASRS v1.1 · síntomas actuales", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("La Parte A del ASRS v1.1 tiene 6 ítems; se cuentan las respuestas que caen en las casillas sombreadas (4 o más amerita evaluación adicional, no diagnóstico). Se muestra también el puntaje bruto 0–6. Versión española enlazada para cotejo.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
                        AssistChip(onClick = { uriHandler.openUri("https://www.fundacionquerer.org/wp-content/uploads/2025/10/AutoinformeTDAHAdultos.pdf") }, label = { Text("Formulario ASRS en español") }, leadingIcon = { Icon(Icons.Outlined.OpenInNew, contentDescription = null) })
                        AssistChip(onClick = { uriHandler.openUri("https://pubmed.ncbi.nlm.nih.gov/19396760/") }, label = { Text("Validación española") }, leadingIcon = { Icon(Icons.Outlined.OpenInNew, contentDescription = null) })
                    }
                }
            }
            item {
                Card(shape = MaterialTheme.shapes.extraLarge, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                    Column(Modifier.fillMaxWidth().padding(18.dp)) {
                        Text("WURS-25 · recuerdos de infancia", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("WURS-25 en castellano basada en la selección española de Rodríguez-Jiménez et al. (2001). Ese estudio eligió 25 ítems y obtuvo corte 32 en una muestra clínica española con conductas adictivas; se informa aparte y no es diagnóstico ni corte argentino.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
                        AssistChip(onClick = { uriHandler.openUri("https://adhdtreat.caddra.ca/wp-content/uploads/2025/02/Wender-Utah-Rating-Scale-25-WURS-25.pdf") }, label = { Text("Abrir formulario WURS") }, leadingIcon = { Icon(Icons.Outlined.OpenInNew, contentDescription = null) })
                        AssistChip(onClick = { uriHandler.openUri("https://pubmed.ncbi.nlm.nih.gov/33506485/") }, label = { Text("Validación argentina") }, leadingIcon = { Icon(Icons.Outlined.OpenInNew, contentDescription = null) })
                    }
                }
            }
            item {
                Card(shape = MaterialTheme.shapes.extraLarge, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
                    Column(Modifier.fillMaxWidth().padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.FavoriteBorder, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(stringResource(R.string.learn_visit_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 10.dp))
                        }
                        Text(stringResource(R.string.learn_visit_body), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 10.dp))
                        AssistChip(onClick = nav::openConsultationPrep, label = { Text(stringResource(R.string.learn_prep_visit_button)) }, leadingIcon = { Icon(Icons.Outlined.EditNote, contentDescription = null) })
                        AssistChip(onClick = { uriHandler.openUri("https://www.nice.org.uk/guidance/ng87") }, label = { Text(stringResource(R.string.learn_source_nice)) }, leadingIcon = { Icon(Icons.Outlined.OpenInNew, contentDescription = null) })
                        AssistChip(onClick = { uriHandler.openUri("https://pubmed.ncbi.nlm.nih.gov/33506485/") }, label = { Text(stringResource(R.string.learn_source_scandar)) }, leadingIcon = { Icon(Icons.Outlined.OpenInNew, contentDescription = null) })
                        AssistChip(onClick = { uriHandler.openUri("https://www.nimh.nih.gov/sites/default/files/documents/health/publications/adhd-in-adults-four-things-to-know.pdf") }, label = { Text(stringResource(R.string.learn_source_nimh)) }, leadingIcon = { Icon(Icons.Outlined.OpenInNew, contentDescription = null) })
                        Text(stringResource(R.string.learn_references_note), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
                    }
                }
            }
        }
    }
}


@Composable
private fun AssessmentLaunchCard(title: String, subtitle: String, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
        Column(Modifier.padding(18.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
            Text("Empezar", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 10.dp))
        }
    }
}

@Composable
private fun QuestionnaireRunner(test: String, index: Int, questions: List<String>, answers: MutableList<Int>,
    onPrevious: () -> Unit, onNext: () -> Unit, onCancel: () -> Unit, onFinish: () -> Unit) {
    val options = if (test == "ASRS") listOf("Nunca", "Raramente", "Algunas veces", "A menudo", "Muy a menudo")
        else listOf("Nada en absoluto o casi nada", "Un poco", "Moderadamente", "Bastante", "Mucho")
    val selected = answers[index]
    Card(shape = MaterialTheme.shapes.extraLarge, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(if (test == "ASRS") "ASRS v1.1" else "WURS-25", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(if (test == "ASRS") "Contestá según los últimos seis meses." else "Contestá recordando cómo eras de chico/a.", style = MaterialTheme.typography.bodyMedium)
            Text("Pregunta ${index + 1} de ${questions.size}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            LinearProgressIndicator(progress = { (index + 1).toFloat() / questions.size }, modifier = Modifier.fillMaxWidth())
            Text(questions[index], style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(vertical = 8.dp))
            options.forEachIndexed { answerIndex, label ->
                Card(onClick = { answers[index] = answerIndex }, modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = if (selected == answerIndex) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)) {
                    Row(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = selected == answerIndex, onClick = { answers[index] = answerIndex })
                        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(start = 8.dp))
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = onCancel) { Text("Salir") }
                if (index > 0) TextButton(onClick = onPrevious) { Text("Anterior") }
                if (index < questions.lastIndex) Button(onClick = onNext, enabled = selected >= 0) { Text("Siguiente") }
                else Button(onClick = onFinish, enabled = selected >= 0 && answers.all { it >= 0 }) { Text("Ver puntaje") }
            }
            Text("Tamizaje orientativo. No confirma ni descarta diagnóstico; revisalo con un profesional.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun asrsPartAScore(answers: List<Int>): Int {
    // Counts the six shaded screening responses on the published ASRS v1.1 form.
    val thresholds = listOf(2, 2, 2, 3, 3, 3)
    return answers.take(6).zip(thresholds).count { (answer, threshold) -> answer >= threshold }
}

private val ASRS_ITEMS = listOf(
    "¿Con qué frecuencia tiene dificultades para terminar los detalles finales de un proyecto, una vez que ya ha completado las partes más difíciles?",
    "¿Con qué frecuencia tiene dificultad para poner las cosas en orden cuando debe realizar una tarea que requiere organización?",
    "¿Con qué frecuencia tiene problemas para recordar citas u obligaciones?",
    "Cuando tiene una tarea que requiere mucho esfuerzo mental, ¿con qué frecuencia la evita o retrasa comenzarla?",
    "¿Con qué frecuencia se mueve o se inquieta con las manos o los pies cuando tiene que permanecer sentado durante mucho tiempo?",
    "¿Con qué frecuencia se siente excesivamente activo y con necesidad de hacer cosas, como si estuviera impulsado por un motor?",
    "¿Con qué frecuencia comete errores por descuido cuando trabaja en un proyecto aburrido o difícil?",
    "¿Con qué frecuencia tiene dificultad para mantener la atención cuando realiza un trabajo aburrido o repetitivo?",
    "¿Con qué frecuencia tiene dificultad para concentrarse en lo que las personas le dicen, incluso cuando le hablan directamente?",
    "¿Con qué frecuencia pierde cosas o tiene dificultad para encontrarlas en casa o en el trabajo?",
    "¿Con qué frecuencia se distrae por la actividad o el ruido de alrededor?",
    "¿Con qué frecuencia se levanta de su asiento en reuniones u otras situaciones en las que se espera que permanezca sentado?",
    "¿Con qué frecuencia se siente inquieto o nervioso?",
    "¿Con qué frecuencia tiene dificultad para relajarse y descansar cuando dispone de tiempo para sí mismo?",
    "¿Con qué frecuencia se encuentra hablando demasiado en situaciones sociales?",
    "En una conversación, ¿con qué frecuencia termina las frases de las personas con las que habla antes de que ellas mismas las terminen?",
    "¿Con qué frecuencia tiene dificultad para esperar su turno cuando se requiere?",
    "¿Con qué frecuencia interrumpe a otras personas cuando están ocupadas?",
)

private val WURS_ITEMS = listOf(
    "De pequeño/a, era activo/a y no paraba nunca.",
    "De pequeño/a, tenía problemas de concentración y me distraía con facilidad.",
    "De pequeño/a, era ansioso/a y me preocupaba.",
    "De pequeño/a, era nervioso/a e inquieto/a.",
    "De pequeño/a, era poco atento/a y estaba en las nubes.",
    "De pequeño/a, tenía mucho temperamento y saltaba con facilidad.",
    "De pequeño/a, tenía explosiones de genio o rabietas.",
    "De pequeño/a, tenía problemas para terminar las cosas que empezaba.",
    "De pequeño/a, era testarudo/a y cabezota.",
    "De pequeño/a, era imprudente, temerario/a o hacía travesuras.",
    "De pequeño/a, era desobediente con mis padres, rebelde o contestón/a.",
    "De pequeño/a, era irritable.",
    "De pequeño/a, era descuidado/a y me organizaba mal.",
    "De pequeño/a, tenía cambios de humor frecuentes.",
    "De pequeño/a, me enfadaba con facilidad.",
    "De pequeño/a, era impulsivo/a y hacía cosas sin pensar.",
    "De pequeño/a, tendía a ser inmaduro/a.",
    "De pequeño/a, tenía sentimientos de culpa y remordimientos.",
    "De pequeño/a, perdía el control de mí mismo/a.",
    "De pequeño/a, tendía a ser o actuar irracionalmente.",
    "De pequeño/a, me metía en peleas.",
    "De pequeño/a, molestaba a otros niños.",
    "De pequeño/a, me dejaba llevar demasiado por los demás.",
    "De pequeño/a, tenía dificultades para ponerme en el lugar de otras personas.",
    "De pequeño/a, tenía problemas con las autoridades o en la escuela, como visitas al jefe de estudios.",
)
