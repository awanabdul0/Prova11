package com.example.ui.demo

import com.example.data.model.ExerciseCategory
import com.example.data.model.ExerciseEntity

enum class DemoMotionType {
    PUSH_UP_CLASSIC,
    PUSH_UP_DIAMOND,
    PUSH_UP_DECLINE,
    PUSH_UP_INCLINE,
    PUSH_UP_ARCHER,
    PUSH_UP_PSEUDO_PLANCHE,
    PUSH_UP_EXPLOSIVE,
    PULL_UP,
    DIPS,
    AUSTRALIAN_ROW,
    SQUAT_BW,
    SQUAT_BARBELL,
    BULGARIAN_SPLIT,
    BENCH_PRESS,
    RDL,
    DUMBBELL_ROW,
    MILITARY_PRESS,
    LATERAL_RAISE,
    BICEP_CURL,
    PLANK,
    HOLLOW_HOLD
}

enum class ActiveMuscleGroup {
    CHEST, TRICEPS, SHOULDERS, BACK, BICEPS, QUADS, GLUTES, HAMSTRINGS, CORE
}

data class DemoMotionSpec(
    val type: DemoMotionType,
    val label: String,
    val activeMuscles: List<ActiveMuscleGroup>,
    val eccentricCue: String,
    val pauseCue: String,
    val concentricCue: String,
    val eccentricBreath: String,
    val concentricBreath: String,
    val cycleDurationMs: Int = 3400,
    val isIsometric: Boolean = false
)

object ExerciseDemoResolver {

    fun resolve(exercise: ExerciseEntity): DemoMotionSpec = resolve(
        id = exercise.id,
        name = exercise.name,
        category = exercise.categoryEnum
    )

    fun resolve(id: String, name: String, category: ExerciseCategory = ExerciseCategory.IMPORTATI): DemoMotionSpec {
        val key = id.lowercase()
        val n = name.lowercase()

        val type = when {
            key == "pushup_diamante" || n.contains("diamante") || n.contains("diamond") -> DemoMotionType.PUSH_UP_DIAMOND
            key == "pushup_declinati" || n.contains("declinat") || n.contains("piedi rialz") -> DemoMotionType.PUSH_UP_DECLINE
            key == "pushup_inclinati" || key == "pushup_ginocchia" || n.contains("ginocch") || n.contains("inclinat") || n.contains("mani rialz") -> DemoMotionType.PUSH_UP_INCLINE
            key == "pushup_arcieri" || n.contains("arcier") || n.contains("archer") -> DemoMotionType.PUSH_UP_ARCHER
            key == "pushup_pseudo_planche" || n.contains("planche") -> DemoMotionType.PUSH_UP_PSEUDO_PLANCHE
            key == "pushup_esplosivi" || n.contains("esplosiv") || n.contains("clap") || n.contains("pliometr") -> DemoMotionType.PUSH_UP_EXPLOSIVE
            key == "pike_pushup" || n.contains("pike") -> DemoMotionType.MILITARY_PRESS
            key == "pushup_larghi" || key == "pushup_classico" || n.contains("push-up") || n.contains("push up") || n.contains("piegament") -> DemoMotionType.PUSH_UP_CLASSIC
            key == "superman_hold" || n.contains("superman") -> DemoMotionType.HOLLOW_HOLD
            key == "y_t_w_terra" || n.contains("y-t-w") || n.contains("ytw") -> DemoMotionType.LATERAL_RAISE
            key == "estensioni_tricipiti_terra" || n.contains("tricipit") -> DemoMotionType.PUSH_UP_DIAMOND
            key == "trazioni_sbarra" || n.contains("trazion") || n.contains("pull-up") || n.contains("pull up") || n.contains("chin") -> DemoMotionType.PULL_UP
            key == "dip_parallele" || n.contains("dip") -> DemoMotionType.DIPS
            key == "australian_pullup" || n.contains("australian") || n.contains("row invers") || n.contains("trx") -> DemoMotionType.AUSTRALIAN_ROW
            key == "affondi_indietro" || key == "affondi_bulgari" || n.contains("bulgar") || n.contains("affond") || n.contains("lunge") -> DemoMotionType.BULGARIAN_SPLIT
            key == "ponte_glutei" || n.contains("ponte") || n.contains("glute bridge") || n.contains("hip thrust") -> DemoMotionType.RDL
            key == "calf_raise_casa" || n.contains("polpacc") || n.contains("calf") -> DemoMotionType.SQUAT_BW
            key == "squat_corpo_libero" || n.contains("squat") -> DemoMotionType.SQUAT_BW
            key == "plank_classico" || n.contains("plank") -> DemoMotionType.PLANK
            key == "mountain_climber" || n.contains("climber") -> DemoMotionType.PUSH_UP_EXPLOSIVE
            key == "hollow_body_hold" || n.contains("hollow") || n.contains("addom") || n.contains("crunch") || n.contains("l-sit") -> DemoMotionType.HOLLOW_HOLD
            else -> when (category) {
                ExerciseCategory.PUSH_UP -> DemoMotionType.PUSH_UP_CLASSIC
                ExerciseCategory.CORPO_LIBERO -> DemoMotionType.MILITARY_PRESS
                ExerciseCategory.GAMBE -> DemoMotionType.SQUAT_BW
                ExerciseCategory.CORE -> DemoMotionType.PLANK
                ExerciseCategory.IMPORTATI -> DemoMotionType.PUSH_UP_CLASSIC
            }
        }

        return specFor(type)
    }

    private fun specFor(type: DemoMotionType): DemoMotionSpec = when (type) {
        DemoMotionType.PUSH_UP_CLASSIC -> DemoMotionSpec(
            type = type,
            label = "Push-up Classico",
            activeMuscles = listOf(ActiveMuscleGroup.CHEST, ActiveMuscleGroup.TRICEPS, ActiveMuscleGroup.CORE),
            eccentricCue = "Discesa controllata, gomiti a 45°",
            pauseCue = "Petto sfiora il pavimento",
            concentricCue = "Spingi e protrae leggermente le scapole",
            eccentricBreath = "Inspira",
            concentricBreath = "Espira"
        )
        DemoMotionType.PUSH_UP_DIAMOND -> DemoMotionSpec(
            type = type,
            label = "Presa stretta • Tricipiti",
            activeMuscles = listOf(ActiveMuscleGroup.TRICEPS, ActiveMuscleGroup.CHEST),
            eccentricCue = "Gomiti stretti lungo il busto",
            pauseCue = "Sterno verso il diamante",
            concentricCue = "Estendi forte i tricipiti",
            eccentricBreath = "Inspira",
            concentricBreath = "Espira"
        )
        DemoMotionType.PUSH_UP_DECLINE -> DemoMotionSpec(
            type = type,
            label = "Piedi rialzati • Petto alto",
            activeMuscles = listOf(ActiveMuscleGroup.CHEST, ActiveMuscleGroup.SHOULDERS, ActiveMuscleGroup.TRICEPS),
            eccentricCue = "Core contratto, scendi con controllo",
            pauseCue = "Linea spalle-bacino-caviglie dritta",
            concentricCue = "Spingi verticale verso il soffitto",
            eccentricBreath = "Inspira",
            concentricBreath = "Espira"
        )
        DemoMotionType.PUSH_UP_INCLINE -> DemoMotionSpec(
            type = type,
            label = "Mani rialzate • Tecnica",
            activeMuscles = listOf(ActiveMuscleGroup.CHEST, ActiveMuscleGroup.TRICEPS),
            eccentricCue = "Porta lo sterno verso il bordo",
            pauseCue = "Stop stabile senza rimbalzare",
            concentricCue = "Estensione completa delle braccia",
            eccentricBreath = "Inspira",
            concentricBreath = "Espira"
        )
        DemoMotionType.PUSH_UP_ARCHER -> DemoMotionSpec(
            type = type,
            label = "Spinta asimmetrica",
            activeMuscles = listOf(ActiveMuscleGroup.CHEST, ActiveMuscleGroup.SHOULDERS, ActiveMuscleGroup.TRICEPS),
            eccentricCue = "Sposta il peso su un braccio",
            pauseCue = "Braccio opposto ben teso",
            concentricCue = "Spingi su e alterna lato",
            eccentricBreath = "Inspira",
            concentricBreath = "Espira",
            cycleDurationMs = 4000
        )
        DemoMotionType.PUSH_UP_PSEUDO_PLANCHE -> DemoMotionSpec(
            type = type,
            label = "Sbilanciamento planche",
            activeMuscles = listOf(ActiveMuscleGroup.SHOULDERS, ActiveMuscleGroup.CHEST, ActiveMuscleGroup.CORE),
            eccentricCue = "Spalle avanti oltre i polsi",
            pauseCue = "Mantieni lo sbilanciamento",
            concentricCue = "Risali in forte protrazione",
            eccentricBreath = "Inspira",
            concentricBreath = "Espira",
            cycleDurationMs = 3800
        )
        DemoMotionType.PUSH_UP_EXPLOSIVE -> DemoMotionSpec(
            type = type,
            label = "Spinta pliometrica",
            activeMuscles = listOf(ActiveMuscleGroup.CHEST, ActiveMuscleGroup.TRICEPS),
            eccentricCue = "Caricamento rapido controllato",
            pauseCue = "Inverti con esplosività",
            concentricCue = "Stacco mani e atterraggio morbido",
            eccentricBreath = "Inspira",
            concentricBreath = "Esplodi / Espira",
            cycleDurationMs = 2400
        )
        DemoMotionType.PULL_UP -> DemoMotionSpec(
            type = type,
            label = "Tirata verticale sbarra",
            activeMuscles = listOf(ActiveMuscleGroup.BACK, ActiveMuscleGroup.BICEPS),
            eccentricCue = "Discesa lenta fino a estensione",
            pauseCue = "Dead hang attivo con scapole giù",
            concentricCue = "Petto verso la sbarra, gomiti in basso",
            eccentricBreath = "Inspira",
            concentricBreath = "Espira",
            cycleDurationMs = 3600
        )
        DemoMotionType.DIPS -> DemoMotionSpec(
            type = type,
            label = "Spinta parallele",
            activeMuscles = listOf(ActiveMuscleGroup.CHEST, ActiveMuscleGroup.TRICEPS, ActiveMuscleGroup.SHOULDERS),
            eccentricCue = "Inclina il busto, gomiti a 90°",
            pauseCue = "Spalle basse, mai incassate",
            concentricCue = "Spingi fino a chiusura completa",
            eccentricBreath = "Inspira",
            concentricBreath = "Espira"
        )
        DemoMotionType.AUSTRALIAN_ROW -> DemoMotionSpec(
            type = type,
            label = "Tirata orizzontale",
            activeMuscles = listOf(ActiveMuscleGroup.BACK, ActiveMuscleGroup.BICEPS, ActiveMuscleGroup.CORE),
            eccentricCue = "Riapri le scapole con controllo",
            pauseCue = "Corpo teso in linea",
            concentricCue = "Sterno alla sbarra, stringi la schiena",
            eccentricBreath = "Inspira",
            concentricBreath = "Espira"
        )
        DemoMotionType.SQUAT_BW -> DemoMotionSpec(
            type = type,
            label = "Accosciata corpo libero",
            activeMuscles = listOf(ActiveMuscleGroup.QUADS, ActiveMuscleGroup.GLUTES),
            eccentricCue = "Anche indietro, petto aperto",
            pauseCue = "Scendi almeno al parallelo",
            concentricCue = "Spingi il pavimento e chiudi glutei",
            eccentricBreath = "Inspira",
            concentricBreath = "Espira"
        )
        DemoMotionType.SQUAT_BARBELL -> DemoMotionSpec(
            type = type,
            label = "Traiettoria verticale bilanciere",
            activeMuscles = listOf(ActiveMuscleGroup.QUADS, ActiveMuscleGroup.GLUTES, ActiveMuscleGroup.CORE),
            eccentricCue = "Bracing addominale e discesa dritta",
            pauseCue = "Bilanciere sopra il mesopiede",
            concentricCue = "Spingi forte con gambe e glutei",
            eccentricBreath = "Inspira (bracing)",
            concentricBreath = "Espira in alto",
            cycleDurationMs = 3800
        )
        DemoMotionType.BULGARIAN_SPLIT -> DemoMotionSpec(
            type = type,
            label = "Unilaterale su panca",
            activeMuscles = listOf(ActiveMuscleGroup.GLUTES, ActiveMuscleGroup.QUADS),
            eccentricCue = "Ginocchio posteriore scende verticale",
            pauseCue = "Peso sul piede anteriore",
            concentricCue = "Spingi dal tallone avanti",
            eccentricBreath = "Inspira",
            concentricBreath = "Espira"
        )
        DemoMotionType.BENCH_PRESS -> DemoMotionSpec(
            type = type,
            label = "Traiettoria su panca",
            activeMuscles = listOf(ActiveMuscleGroup.CHEST, ActiveMuscleGroup.TRICEPS, ActiveMuscleGroup.SHOULDERS),
            eccentricCue = "Scapole addotte, bilanciere allo sterno",
            pauseCue = "Sfiora il petto senza rimbalzo",
            concentricCue = "Spingi su e leggermente indietro",
            eccentricBreath = "Inspira",
            concentricBreath = "Espira"
        )
        DemoMotionType.RDL -> DemoMotionSpec(
            type = type,
            label = "Cerniera d'anca (RDL)",
            activeMuscles = listOf(ActiveMuscleGroup.HAMSTRINGS, ActiveMuscleGroup.GLUTES, ActiveMuscleGroup.BACK),
            eccentricCue = "Spingi il bacino indietro, barra vicina",
            pauseCue = "Schiena neutra, tensione femorali",
            concentricCue = "Estendi le anche stringendo i glutei",
            eccentricBreath = "Inspira",
            concentricBreath = "Espira",
            cycleDurationMs = 3800
        )
        DemoMotionType.DUMBBELL_ROW -> DemoMotionSpec(
            type = type,
            label = "Tirata unilaterale manubrio",
            activeMuscles = listOf(ActiveMuscleGroup.BACK, ActiveMuscleGroup.BICEPS),
            eccentricCue = "Allunga bene il dorsale in basso",
            pauseCue = "Busto fermo e schiena piatta",
            concentricCue = "Tira il gomito verso il fianco",
            eccentricBreath = "Inspira",
            concentricBreath = "Espira"
        )
        DemoMotionType.MILITARY_PRESS -> DemoMotionSpec(
            type = type,
            label = "Spinta verticale overhead",
            activeMuscles = listOf(ActiveMuscleGroup.SHOULDERS, ActiveMuscleGroup.TRICEPS, ActiveMuscleGroup.CORE),
            eccentricCue = "Scendi davanti al viso fino al petto",
            pauseCue = "Addome e glutei bloccati",
            concentricCue = "Spingi sopra la testa in linea",
            eccentricBreath = "Inspira",
            concentricBreath = "Espira"
        )
        DemoMotionType.LATERAL_RAISE -> DemoMotionSpec(
            type = type,
            label = "Isolamento deltoide laterale",
            activeMuscles = listOf(ActiveMuscleGroup.SHOULDERS),
            eccentricCue = "Discesa lenta in 2-3 secondi",
            pauseCue = "Altezza spalle, gomiti morbidi",
            concentricCue = "Solleva sul piano scapolare",
            eccentricBreath = "Inspira",
            concentricBreath = "Espira",
            cycleDurationMs = 3000
        )
        DemoMotionType.BICEP_CURL -> DemoMotionSpec(
            type = type,
            label = "Flessione gomito controllata",
            activeMuscles = listOf(ActiveMuscleGroup.BICEPS),
            eccentricCue = "Estensione lenta senza slanciare",
            pauseCue = "Contrazione di picco in alto",
            concentricCue = "Gomiti fermi lungo i fianchi",
            eccentricBreath = "Inspira",
            concentricBreath = "Espira",
            cycleDurationMs = 3000
        )
        DemoMotionType.PLANK -> DemoMotionSpec(
            type = type,
            label = "Tenuta isometrica core",
            activeMuscles = listOf(ActiveMuscleGroup.CORE, ActiveMuscleGroup.SHOULDERS),
            eccentricCue = "Mantieni la retroversione pelvica",
            pauseCue = "Spalle attive, linea dritta",
            concentricCue = "Respira calmo tenendo l'addome",
            eccentricBreath = "Respiro lento",
            concentricBreath = "Tieni attivo",
            cycleDurationMs = 3600,
            isIsometric = true
        )
        DemoMotionType.HOLLOW_HOLD -> DemoMotionSpec(
            type = type,
            label = "Tenuta ginnica Hollow",
            activeMuscles = listOf(ActiveMuscleGroup.CORE),
            eccentricCue = "Lombare sempre incollato a terra",
            pauseCue = "Scapole e talloni sollevati",
            concentricCue = "Controlla respiro e tensione",
            eccentricBreath = "Respiro corto",
            concentricBreath = "Tieni attivo",
            cycleDurationMs = 3600,
            isIsometric = true
        )
    }
}
