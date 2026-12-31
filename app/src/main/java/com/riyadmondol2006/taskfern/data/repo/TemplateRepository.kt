package com.riyadmondol2006.taskfern.data.repo

import com.riyadmondol2006.taskfern.data.db.TaskfernDatabase
import com.riyadmondol2006.taskfern.data.db.TemplateEntity
import com.riyadmondol2006.taskfern.data.db.TemplateKind

/**
 * Editable templates that create a task list, a shopping list or a routine in one tap. The built-in set is added once on
 * first launch; after that they belong to the user (edit or delete freely).
 */
class TemplateRepository(
    private val db: TaskfernDatabase,
    private val tasks: TaskRepository,
    private val shopping: ShoppingRepository,
    private val routines: RoutineRepository,
) {
    private val dao = db.templateDao()

    fun observeAll() = dao.observeAll()
    suspend fun get(id: Long) = dao.get(id)

    suspend fun save(template: TemplateEntity): Long =
        if (template.id == 0L) dao.insert(template) else template.id.also { dao.update(template) }

    suspend fun delete(id: Long) = dao.delete(id)

    suspend fun seedBuiltins() {
        if (dao.getAll().isNotEmpty()) return
        dao.insertAll(BUILTINS)
    }

    /** Creates something from a template and returns the new object's id. */
    suspend fun apply(template: TemplateEntity): Long = when (template.kind) {
        TemplateKind.SHOPPING -> {
            val listId = shopping.createList(template.name)
            shopping.addAll(listId, template.itemLines)
            listId
        }
        TemplateKind.ROUTINE -> routines.create(
            RoutineDraft(
                name = template.name, emoji = template.emoji.ifEmpty { "🌿" },
                steps = template.itemLines.map { StepDraft(title = it) },
            ),
        )
        else -> {
            val listId = tasks.createList(template.name)
            template.itemLines.asReversed().forEach { tasks.create(TaskDraft(title = it, listId = listId)) }
            listId
        }
    }

    companion object {
        val BUILTINS = listOf(
            TemplateEntity(
                kind = TemplateKind.SHOPPING, name = "Compras semanales", emoji = "🛒", builtin = true, position = 0,
                items = "Leche\nHuevos\nPan\nBananas\nManzanas\nTomates\nCebollas\nArroz\nQueso\nCafé",
            ),
            TemplateEntity(
                kind = TemplateKind.TASKS, name = "Preparar el viaje", emoji = "🧳", builtin = true, position = 1,
                items = "Pasaporte o DNI\nCargador del teléfono\nCepillo y pasta de dientes\nMedicamentos\nRopa para cada día\n" +
                    "Ropa para dormir\nCampera impermeable\nAuriculares\nDocumentos del viaje\nAlgo para picar en el camino",
            ),
            TemplateEntity(
                kind = TemplateKind.TASKS, name = "Limpieza de casa", emoji = "🧽", builtin = true, position = 2,
                items = "Sacar el polvo\nAspirar los pisos\nPasar el trapo en cocina y baño\nLimpiar la pileta y el espejo del baño\n" +
                    "Cambiar las sábanas\nSacar los reciclables\nLimpiar la mesada\nRegar las plantas",
            ),
            TemplateEntity(
                kind = TemplateKind.TASKS, name = "Planificar la semana", emoji = "🗓️", builtin = true, position = 3,
                items = "Repasar la semana pasada\nMirar el calendario de la semana que viene\nElegir tres prioridades\n" +
                    "Planificar las comidas\nOrganizar los momentos para moverse\nVaciar la bandeja de tareas",
            ),
            TemplateEntity(
                kind = TemplateKind.TASKS, name = "Plan de estudio", emoji = "📚", builtin = true, position = 4,
                items = "Repasar los apuntes\nLeer el próximo capítulo\nResolver ejercicios\nHacer tarjetas de estudio\n" +
                    "Repasar las tarjetas\nPreparar preguntas para la clase",
            ),
            TemplateEntity(
                kind = TemplateKind.ROUTINE, name = "Rutina de la mañana", emoji = "☀️", builtin = true, position = 5,
                items = "Tomar un vaso de agua\nEstirar durante 5 minutos\nTender la cama\nMirar las tareas de hoy",
            ),
            TemplateEntity(
                kind = TemplateKind.ROUTINE, name = "Bajar un cambio a la noche", emoji = "🌙", builtin = true, position = 6,
                items = "Ordenar durante 10 minutos\nPreparar lo de mañana\nLeer un rato\nDejar las pantallas",
            ),
        )
    }
}
