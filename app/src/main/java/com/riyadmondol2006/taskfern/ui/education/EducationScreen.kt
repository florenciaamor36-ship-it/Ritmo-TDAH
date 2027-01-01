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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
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
                Text("Cuestionarios · material para revisión", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                Text(
                    "Dejo accesibles los formularios originales y los estudios de validación para que revises la versión, traducción y puntuación antes de habilitar cualquier prueba. En esta etapa no se responde ni se calcula un resultado dentro de la app.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            item {
                Card(shape = MaterialTheme.shapes.extraLarge, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                    Column(Modifier.fillMaxWidth().padding(18.dp)) {
                        Text("ASRS v1.1 · síntomas actuales", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("Formulario original en inglés; no lo traduzco ni puntúo todavía. El texto de APA indica uso gratuito sin permiso formal, pero la versión española/argentina y su corte deben confirmarse en revisión.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
                        AssistChip(onClick = { uriHandler.openUri("https://www.apaservices.org/practice/reimbursement/health-registry/self-reporting-sympton-scale.pdf") }, label = { Text("Abrir formulario ASRS") }, leadingIcon = { Icon(Icons.Outlined.OpenInNew, contentDescription = null) })
                        AssistChip(onClick = { uriHandler.openUri("https://pubmed.ncbi.nlm.nih.gov/19396760/") }, label = { Text("Validación española") }, leadingIcon = { Icon(Icons.Outlined.OpenInNew, contentDescription = null) })
                    }
                }
            }
            item {
                Card(shape = MaterialTheme.shapes.extraLarge, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                    Column(Modifier.fillMaxWidth().padding(18.dp)) {
                        Text("WURS-25 · recuerdos de infancia", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("Formulario original en inglés de CADDRA. Lo dejo como fuente externa para revisión, sin copiarlo ni administrarlo dentro de la app hasta confirmar el permiso de redistribución y la versión argentina.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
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
