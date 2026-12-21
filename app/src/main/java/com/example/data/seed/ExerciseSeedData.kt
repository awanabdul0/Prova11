package com.example.data.seed

import com.example.data.model.Difficulty
import com.example.data.model.ExerciseCategory
import com.example.data.model.ExerciseEntity
import com.example.data.model.RoutineExerciseEntity
import com.example.data.model.WorkoutRoutineEntity
import com.example.data.model.encodeStringList

/**
 * Catalogo 100% casa senza attrezzi (solo corpo libero).
 */
object ExerciseSeedData {

    private fun ex(
        id: String,
        name: String,
        category: ExerciseCategory,
        difficulty: Difficulty,
        shortDescription: String,
        tutorialSteps: List<String>,
        commonMistakes: List<String>,
        primaryMuscles: List<String>,
        secondaryMuscles: List<String>,
        benefits: List<String>,
        sets: Int = 3,
        reps: String = "10-12",
        rest: Int = 60
    ) = ExerciseEntity(
        id = id,
        name = name,
        category = category.name,
        difficulty = difficulty.name,
        equipment = "Senza attrezzi",
        shortDescription = shortDescription,
        tutorialStepsJson = encodeStringList(tutorialSteps),
        commonMistakesJson = encodeStringList(commonMistakes),
        primaryMusclesJson = encodeStringList(primaryMuscles),
        secondaryMusclesJson = encodeStringList(secondaryMuscles),
        benefitsJson = encodeStringList(benefits),
        defaultSets = sets,
        defaultReps = reps,
        defaultRestSeconds = rest
    )

    val exercises: List<ExerciseEntity> = listOf(
        // === PUSH-UP (7) ===
        ex(
            id = "pushup_classico",
            name = "Push-up Classico",
            category = ExerciseCategory.PUSH_UP,
            difficulty = Difficulty.PRINCIPIANTE,
            shortDescription = "Spinta base per petto, tricipiti e core.",
            tutorialSteps = listOf(
                "Mani poco più larghe delle spalle.",
                "Corpo in linea dritta, glutei e addome tesi.",
                "Scendi controllato con gomiti a 45°.",
                "Spingi fino a braccia distese."
            ),
            commonMistakes = listOf(
                "Gomiti troppo larghi a 90°.",
                "Bacino che cede verso il basso."
            ),
            primaryMuscles = listOf("Pettorali", "Tricipiti"),
            secondaryMuscles = listOf("Spalle", "Addome"),
            benefits = listOf("Forza petto e braccia", "Stabilità del core"),
            sets = 4, reps = "10-15", rest = 60
        ),
        ex(
            id = "pushup_ginocchia",
            name = "Push-up Ginocchia",
            category = ExerciseCategory.PUSH_UP,
            difficulty = Difficulty.PRINCIPIANTE,
            shortDescription = "Versione facile per tecnica pulita e volume.",
            tutorialSteps = listOf(
                "Appoggia le ginocchia a terra e mani sotto le spalle.",
                "Mantieni linea dritta da testa a ginocchia.",
                "Scendi con il petto verso il pavimento.",
                "Spingi su controllato."
            ),
            commonMistakes = listOf(
                "Lasciare il sedere troppo indietro.",
                "Guardare in avanti inarcando il collo."
            ),
            primaryMuscles = listOf("Pettorali", "Tricipiti"),
            secondaryMuscles = listOf("Spalle", "Addome"),
            benefits = listOf("Costruisce la base per i push-up completi"),
            sets = 3, reps = "12-15", rest = 45
        ),
        ex(
            id = "pushup_diamante",
            name = "Push-up Diamante",
            category = ExerciseCategory.PUSH_UP,
            difficulty = Difficulty.INTERMEDIO,
            shortDescription = "Presa stretta mirata ai tricipiti.",
            tutorialSteps = listOf(
                "Pollici e indici uniti sotto lo sterno.",
                "Gomiti vicini al busto.",
                "Scendi sfiorando le mani con il petto.",
                "Estendi forte i tricipiti."
            ),
            commonMistakes = listOf(
                "Mani troppo avanti rispetto al petto.",
                "Allargare i gomiti in fuori."
            ),
            primaryMuscles = listOf("Tricipiti", "Pettorali"),
            secondaryMuscles = listOf("Spalle", "Addome"),
            benefits = listOf("Braccia più forti e definite"),
            sets = 3, reps = "8-12", rest = 60
        ),
        ex(
            id = "pushup_larghi",
            name = "Push-up Presa Larga",
            category = ExerciseCategory.PUSH_UP,
            difficulty = Difficulty.INTERMEDIO,
            shortDescription = "Maggiore apertura per stimolare i pettorali.",
            tutorialSteps = listOf(
                "Mani ben più larghe delle spalle.",
                "Scendi lento mantenendo le scapole stabili.",
                "Sfiora il pavimento e spingi su."
            ),
            commonMistakes = listOf(
                "Ridurre troppo l'escursione.",
                "Perdere la tensione addominale."
            ),
            primaryMuscles = listOf("Pettorali"),
            secondaryMuscles = listOf("Spalle", "Tricipiti"),
            benefits = listOf("Ampiezza e forza del petto"),
            sets = 3, reps = "10-12", rest = 60
        ),
        ex(
            id = "pushup_arcieri",
            name = "Push-up Arcieri",
            category = ExerciseCategory.PUSH_UP,
            difficulty = Difficulty.AVANZATO,
            shortDescription = "Spinta asimmetrica verso un braccio solo.",
            tutorialSteps = listOf(
                "Presa ampia con dita ruotate in fuori.",
                "Sposta il peso su un braccio tenendo l'altro teso.",
                "Spingi su e alterna lato."
            ),
            commonMistakes = listOf(
                "Ruotare il bacino di lato.",
                "Piegare anche il braccio teso."
            ),
            primaryMuscles = listOf("Pettorali", "Tricipiti"),
            secondaryMuscles = listOf("Spalle", "Obliqui", "Addome"),
            benefits = listOf("Forza unilaterale avanzata"),
            sets = 3, reps = "6/lato", rest = 75
        ),
        ex(
            id = "pushup_pseudo_planche",
            name = "Pseudo Planche",
            category = ExerciseCategory.PUSH_UP,
            difficulty = Difficulty.AVANZATO,
            shortDescription = "Spalle avanti per forza esplosiva anteriore.",
            tutorialSteps = listOf(
                "Mani verso il bacino con dita aperte.",
                "Sbilancia le spalle oltre i polsi.",
                "Scendi lento mantenendo la linea."
            ),
            commonMistakes = listOf(
                "Arretrare le spalle risalendo.",
                "Inarcare la bassa schiena."
            ),
            primaryMuscles = listOf("Spalle", "Pettorali"),
            secondaryMuscles = listOf("Tricipiti", "Bicipiti", "Addome"),
            benefits = listOf("Spalle forti stile calisthenics"),
            sets = 3, reps = "6-8", rest = 90
        ),
        ex(
            id = "pushup_esplosivi",
            name = "Push-up Esplosivi",
            category = ExerciseCategory.PUSH_UP,
            difficulty = Difficulty.INTERMEDIO,
            shortDescription = "Spinta rapida con stacco mani.",
            tutorialSteps = listOf(
                "Scendi controllato in 1 secondo.",
                "Spingi con massima potenza staccando le mani.",
                "Atterra morbido piegando i gomiti."
            ),
            commonMistakes = listOf(
                "Atterrare a braccia tese.",
                "Spezzare la linea del corpo."
            ),
            primaryMuscles = listOf("Pettorali", "Tricipiti"),
            secondaryMuscles = listOf("Spalle", "Addome"),
            benefits = listOf("Potenza e velocità di spinta"),
            sets = 3, reps = "6-8", rest = 75
        ),

        // === PARTE ALTA (SPALLE, SCHIENA, BRACCIA - SENZA ATTREZZI) ===
        ex(
            id = "pike_pushup",
            name = "Pike Push-up",
            category = ExerciseCategory.CORPO_LIBERO,
            difficulty = Difficulty.INTERMEDIO,
            shortDescription = "Spinta verticale a casa per le spalle.",
            tutorialSteps = listOf(
                "Forma una V rovesciata con il bacino alto.",
                "Piega i gomiti portando la fronte verso terra.",
                "Spingi forte estendendo spalle e braccia."
            ),
            commonMistakes = listOf(
                "Spostare il peso solo sulle gambe.",
                "Aprire troppo i gomiti."
            ),
            primaryMuscles = listOf("Spalle", "Tricipiti"),
            secondaryMuscles = listOf("Pettorali", "Trapezio"),
            benefits = listOf("Costruisce spalle tonde senza pesi"),
            sets = 3, reps = "8-10", rest = 60
        ),
        ex(
            id = "superman_hold",
            name = "Superman Hold",
            category = ExerciseCategory.CORPO_LIBERO,
            difficulty = Difficulty.PRINCIPIANTE,
            shortDescription = "Attiva schiena, lombari e glutei a terra.",
            tutorialSteps = listOf(
                "Sdraiati a pancia in giù con braccia avanti.",
                "Solleva petto, braccia e gambe insieme.",
                "Stringi schiena e glutei respirando calmo."
            ),
            commonMistakes = listOf(
                "Sollevare solo il collo guardando in alto.",
                "Slanciare bruscamente."
            ),
            primaryMuscles = listOf("Schiena", "Lombari", "Glutei"),
            secondaryMuscles = listOf("Spalle posteriori", "Femorali"),
            benefits = listOf("Postura migliore e schiena forte"),
            sets = 3, reps = "30-40s", rest = 45
        ),
        ex(
            id = "y_t_w_terra",
            name = "Alzate Y-T-W a Terra",
            category = ExerciseCategory.CORPO_LIBERO,
            difficulty = Difficulty.PRINCIPIANTE,
            shortDescription = "Scolpisce alta schiena, trapezio e spalle posteriori.",
            tutorialSteps = listOf(
                "Prono a terra, fronte neutra.",
                "Solleva le braccia formando una Y, poi T, poi W.",
                "Stringi le scapole per 1 secondo a ogni posizione."
            ),
            commonMistakes = listOf(
                "Scrollare le spalle verso le orecchie.",
                "Muoversi troppo velocemente."
            ),
            primaryMuscles = listOf("Trapezio", "Schiena alta", "Spalle posteriori"),
            secondaryMuscles = listOf("Lombari", "Dorsali"),
            benefits = listOf("Spalle sane e schiena definita"),
            sets = 3, reps = "10 cicli", rest = 45
        ),
        ex(
            id = "estensioni_tricipiti_terra",
            name = "Tricipiti a Terra",
            category = ExerciseCategory.CORPO_LIBERO,
            difficulty = Difficulty.INTERMEDIO,
            shortDescription = "Isola i tricipiti usando solo il peso del corpo.",
            tutorialSteps = listOf(
                "Parti in plank sugli avambracci.",
                "Spingi con i palmi sollevando i gomiti da terra.",
                "Riappoggia lento controllando la discesa."
            ),
            commonMistakes = listOf(
                "Allargare troppo i gomiti.",
                "Alzare il bacino."
            ),
            primaryMuscles = listOf("Tricipiti"),
            secondaryMuscles = listOf("Addome", "Spalle"),
            benefits = listOf("Tonifica e rinforza il retro braccio"),
            sets = 3, reps = "10-12", rest = 60
        ),

        // === GAMBE (SENZA ATTREZZI) ===
        ex(
            id = "squat_corpo_libero",
            name = "Squat",
            category = ExerciseCategory.GAMBE,
            difficulty = Difficulty.PRINCIPIANTE,
            shortDescription = "Fondamentale per cosce e glutei.",
            tutorialSteps = listOf(
                "Piedi larghezza spalle, punte leggermente aperte.",
                "Scendi spingendo indietro le anche.",
                "Risali forte contraendo i glutei."
            ),
            commonMistakes = listOf(
                "Ginocchia che cadono verso l'interno.",
                "Sollevare i talloni."
            ),
            primaryMuscles = listOf("Quadricipiti", "Glutei"),
            secondaryMuscles = listOf("Femorali", "Addome", "Polpacci"),
            benefits = listOf("Gambe potenti e glutei sodi"),
            sets = 4, reps = "15-20", rest = 60
        ),
        ex(
            id = "affondi_indietro",
            name = "Affondi Indietro",
            category = ExerciseCategory.GAMBE,
            difficulty = Difficulty.INTERMEDIO,
            shortDescription = "Equilibrio e spinta singola per gambe e glutei.",
            tutorialSteps = listOf(
                "Fai un passo ampio indietro.",
                "Sfiora il pavimento col ginocchio posteriore.",
                "Spingi dal tallone anteriore per tornare su."
            ),
            commonMistakes = listOf(
                "Passo troppo corto.",
                "Ginocchio avanti che cede all'interno."
            ),
            primaryMuscles = listOf("Glutei", "Quadricipiti"),
            secondaryMuscles = listOf("Femorali", "Polpacci", "Addome"),
            benefits = listOf("Corregge squilibri tra le gambe"),
            sets = 3, reps = "10/gamba", rest = 60
        ),
        ex(
            id = "ponte_glutei",
            name = "Ponte Glutei",
            category = ExerciseCategory.GAMBE,
            difficulty = Difficulty.PRINCIPIANTE,
            shortDescription = "Attivazione profonda di glutei e femorali.",
            tutorialSteps = listOf(
                "Sdraiati supino con ginocchia piegate e talloni vicini.",
                "Spingi dai talloni sollevando il bacino.",
                "Contrai i glutei per 1 secondo in alto."
            ),
            commonMistakes = listOf(
                "Inarcare troppo la schiena invece di stringere i glutei.",
                "Spingere dalle punte dei piedi."
            ),
            primaryMuscles = listOf("Glutei", "Femorali"),
            secondaryMuscles = listOf("Lombari", "Addome"),
            benefits = listOf("Glutei forti e meno fastidi lombari"),
            sets = 3, reps = "15-20", rest = 45
        ),
        ex(
            id = "calf_raise_casa",
            name = "Sollevamento Polpacci",
            category = ExerciseCategory.GAMBE,
            difficulty = Difficulty.PRINCIPIANTE,
            shortDescription = "Rinforza caviglie e polpacci ovunque.",
            tutorialSteps = listOf(
                "In piedi, spingi lentamente sulle punte.",
                "Mantieni 1 secondo in cima.",
                "Scendi piano senza rimbalzare."
            ),
            commonMistakes = listOf(
                "Rimbalzare veloce senza pausa.",
                "Piegare le ginocchia."
            ),
            primaryMuscles = listOf("Polpacci"),
            secondaryMuscles = listOf("Caviglie"),
            benefits = listOf("Polpacci definiti e caviglie stabili"),
            sets = 3, reps = "20-25", rest = 45
        ),

        // === CORE ===
        ex(
            id = "plank_classico",
            name = "Plank",
            category = ExerciseCategory.CORE,
            difficulty = Difficulty.PRINCIPIANTE,
            shortDescription = "Tenuta isometrica per addome e postura.",
            tutorialSteps = listOf(
                "Gomiti sotto le spalle, corpo in linea.",
                "Stringi addome e glutei.",
                "Respira regolare senza muoverti."
            ),
            commonMistakes = listOf(
                "Sedere troppo alto.",
                "Schiena curva verso terra."
            ),
            primaryMuscles = listOf("Addome"),
            secondaryMuscles = listOf("Obliqui", "Spalle", "Glutei"),
            benefits = listOf("Core stabile e schiena protetta"),
            sets = 3, reps = "40-60s", rest = 45
        ),
        ex(
            id = "hollow_body_hold",
            name = "Hollow Hold",
            category = ExerciseCategory.CORE,
            difficulty = Difficulty.INTERMEDIO,
            shortDescription = "Controllo profondo di tutto l'addome.",
            tutorialSteps = listOf(
                "Supino, premi la zona lombare a terra.",
                "Solleva leggermente spalle e gambe tese.",
                "Tieni tensione continua."
            ),
            commonMistakes = listOf(
                "Staccare la bassa schiena dal suolo.",
                "Trattenere il respiro."
            ),
            primaryMuscles = listOf("Addome", "Obliqui"),
            secondaryMuscles = listOf("Quadricipiti"),
            benefits = listOf("Addome scolpito e forza nei push-up"),
            sets = 3, reps = "30-45s", rest = 45
        ),
        ex(
            id = "mountain_climber",
            name = "Mountain Climber",
            category = ExerciseCategory.CORE,
            difficulty = Difficulty.INTERMEDIO,
            shortDescription = "Core dinamico e fiato rapido a casa.",
            tutorialSteps = listOf(
                "Parti in posizione push-up con braccia tese.",
                "Porta le ginocchia al petto alternate.",
                "Mantieni spalle ferme sopra i polsi."
            ),
            commonMistakes = listOf(
                "Alzare il bacino verso il soffitto.",
                "Rimbalzare sulle punte perdendo il core."
            ),
            primaryMuscles = listOf("Addome", "Obliqui"),
            secondaryMuscles = listOf("Spalle", "Quadricipiti"),
            benefits = listOf("Addome forte e cardio bruciagrassi"),
            sets = 3, reps = "30-40s", rest = 45
        )
    )

    val starterRoutines: List<WorkoutRoutineEntity> = listOf(
        WorkoutRoutineEntity(
            id = "routine_pushup_casa",
            name = "Push-up & Petto",
            description = "Solo corpo libero",
            focusTag = "Upper",
            estimatedMinutes = 25
        ),
        WorkoutRoutineEntity(
            id = "routine_gambe_casa",
            name = "Gambe & Glutei",
            description = "Solo corpo libero",
            focusTag = "Lower",
            estimatedMinutes = 25
        ),
        WorkoutRoutineEntity(
            id = "routine_total_casa",
            name = "Total Body Casa",
            description = "Zero attrezzi",
            focusTag = "Full Body",
            estimatedMinutes = 30
        )
    )

    val starterRoutineExercises: List<RoutineExerciseEntity> = listOf(
        // Push-up & Petto
        RoutineExerciseEntity("re_h1", "routine_pushup_casa", "pushup_classico", "Push-up Classico", 0, 4, "12", 60, ""),
        RoutineExerciseEntity("re_h2", "routine_pushup_casa", "pushup_diamante", "Push-up Diamante", 1, 3, "10", 60, ""),
        RoutineExerciseEntity("re_h3", "routine_pushup_casa", "pike_pushup", "Pike Push-up", 2, 3, "8", 60, ""),
        RoutineExerciseEntity("re_h4", "routine_pushup_casa", "superman_hold", "Superman Hold", 3, 3, "35s", 45, ""),
        RoutineExerciseEntity("re_h5", "routine_pushup_casa", "plank_classico", "Plank", 4, 3, "45s", 45, ""),

        // Gambe & Glutei
        RoutineExerciseEntity("re_h6", "routine_gambe_casa", "squat_corpo_libero", "Squat", 0, 4, "18", 60, ""),
        RoutineExerciseEntity("re_h7", "routine_gambe_casa", "affondi_indietro", "Affondi Indietro", 1, 3, "10/gamba", 60, ""),
        RoutineExerciseEntity("re_h8", "routine_gambe_casa", "ponte_glutei", "Ponte Glutei", 2, 3, "18", 45, ""),
        RoutineExerciseEntity("re_h9", "routine_gambe_casa", "calf_raise_casa", "Sollevamento Polpacci", 3, 3, "22", 45, ""),
        RoutineExerciseEntity("re_h10", "routine_gambe_casa", "hollow_body_hold", "Hollow Hold", 4, 3, "30s", 45, ""),

        // Total Body Casa
        RoutineExerciseEntity("re_h11", "routine_total_casa", "pushup_classico", "Push-up Classico", 0, 3, "12", 60, ""),
        RoutineExerciseEntity("re_h12", "routine_total_casa", "squat_corpo_libero", "Squat", 1, 3, "15", 60, ""),
        RoutineExerciseEntity("re_h13", "routine_total_casa", "y_t_w_terra", "Alzate Y-T-W a Terra", 2, 3, "10 cicli", 45, ""),
        RoutineExerciseEntity("re_h14", "routine_total_casa", "ponte_glutei", "Ponte Glutei", 3, 3, "15", 45, ""),
        RoutineExerciseEntity("re_h15", "routine_total_casa", "mountain_climber", "Mountain Climber", 4, 3, "35s", 45, "")
    )
}
