package com.example.data.seed

import com.example.data.model.Difficulty
import com.example.data.model.ExerciseCategory
import com.example.data.model.ExerciseEntity
import com.example.data.model.RoutineExerciseEntity
import com.example.data.model.WorkoutRoutineEntity
import com.example.data.model.encodeStringList

object ExerciseSeedData {

    private fun ex(
        id: String,
        name: String,
        category: ExerciseCategory,
        difficulty: Difficulty,
        equipment: String,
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
        equipment = equipment,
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
        // === PUSH-UP & VARIANTI ===
        ex(
            id = "pushup_classico",
            name = "Push-up Classico",
            category = ExerciseCategory.PUSH_UP,
            difficulty = Difficulty.PRINCIPIANTE,
            equipment = "Corpo libero",
            shortDescription = "Esercizio fondamentale di spinta orizzontale per petto, spalle e core.",
            tutorialSteps = listOf(
                "Posiziona le mani leggermente più larghe delle spalle con le dita aperte per stabilità.",
                "Allinea testa, spalle, bacino e talloni attivando glutei e addome in retroversione.",
                "Inspira e scendi controllato tenendo i gomiti a circa 45° dal busto.",
                "Sfiora il pavimento con il petto senza perdere la tensione del core.",
                "Espira e spingi il pavimento via fino a estendere le braccia protrando leggermente le scapole."
            ),
            commonMistakes = listOf(
                "Aprire i gomiti a 90° (stress eccessivo sulla cuffia dei rotatori).",
                "Lasciar cedere il bacino verso il basso inarcando la zona lombare.",
                "Fare ripetizioni parziali senza scendere con il petto né bloccare in alto."
            ),
            primaryMuscles = listOf("Pettorali", "Tricipiti"),
            secondaryMuscles = listOf("Deltoide anteriore", "Dentato anteriore", "Core"),
            benefits = listOf(
                "Aumenta la forza di spinta funzionale del busto.",
                "Rinforza la stabilità scapolare e del core in linea.",
                "Base indispensabile per tutte le varianti calisteniche avanzate."
            ),
            sets = 4, reps = "10-15", rest = 60
        ),
        ex(
            id = "pushup_diamante",
            name = "Push-up Diamante",
            category = ExerciseCategory.PUSH_UP,
            difficulty = Difficulty.INTERMEDIO,
            equipment = "Corpo libero",
            shortDescription = "Variante a presa stretta ad alta enfasi su tricipiti e petto interno.",
            tutorialSteps = listOf(
                "Avvicina pollici e indici sotto lo sterno formando un triangolo o diamante.",
                "Mantieni spalle basse (lontane dalle orecchie) e corpo rigido come un plank.",
                "Piega i gomiti indietro vicino alle costole scendendo in 2 secondi.",
                "Ferma la discesa a pochi centimetri dalle mani mantenendo tensione.",
                "Spingi con forza estendendo i tricipiti fino alla chiusura completa."
            ),
            commonMistakes = listOf(
                "Posizionare le mani troppo avanti rispetto al petto aumentando il carico sui polsi.",
                "Allargare i gomiti lateralmente invece di tenerli aderenti al tronco.",
                "Inclinare il collo verso il basso invece di guardare 30 cm davanti alle mani."
            ),
            primaryMuscles = listOf("Tricipiti", "Pettorali"),
            secondaryMuscles = listOf("Deltoide anteriore", "Core"),
            benefits = listOf(
                "Costruisce volume e forza di chiusura nei tricipiti.",
                "Incrementa la forza di spinta per dip e panca stretta.",
                "Migliora la stabilità di polsi e gomiti."
            ),
            sets = 3, reps = "8-12", rest = 75
        ),
        ex(
            id = "pushup_declinati",
            name = "Push-up Declinati (Piedi rialzati)",
            category = ExerciseCategory.PUSH_UP,
            difficulty = Difficulty.INTERMEDIO,
            equipment = "Panca o rialzo",
            shortDescription = "Aumenta il carico sulle spalle e sul fascio clavicolare del petto.",
            tutorialSteps = listOf(
                "Appoggia le punte dei piedi su una panca o gradino stabile alto 30-50 cm.",
                "Posiziona le mani a terra leggermente oltre la larghezza delle spalle.",
                "Contrai forte glutei e addome per evitare di inarcare la schiena.",
                "Scendi lentamente portando la parte alta del petto verso la linea delle mani.",
                "Spingi verso l'alto mantenendo la traiettoria stabile."
            ),
            commonMistakes = listOf(
                "Scegliere un rialzo troppo alto trasformando il movimento in pike push-up senza controllo.",
                "Lasciar scendere i fianchi verso terra a causa del core debole.",
                "Accorciare il range di movimento per paura di avvicinare il viso al suolo."
            ),
            primaryMuscles = listOf("Pettorale superiore", "Deltoide anteriore"),
            secondaryMuscles = listOf("Tricipiti", "Core"),
            benefits = listOf(
                "Sposta maggiore percentuale di peso corporeo sulle braccia.",
                "Sviluppa i fasci alti del petto e le spalle anteriori.",
                "Ottimo ponte verso il piegamento in verticale."
            ),
            sets = 4, reps = "8-12", rest = 75
        ),
        ex(
            id = "pushup_inclinati",
            name = "Push-up Inclinati (Mani rialzate)",
            category = ExerciseCategory.PUSH_UP,
            difficulty = Difficulty.PRINCIPIANTE,
            equipment = "Panca, box o sbarra bassa",
            shortDescription = "Variante scalata perfetta per costruire tecnica pulita e volume.",
            tutorialSteps = listOf(
                "Appoggia le mani su un supporto saldo (box, panca o bilanciere bloccato).",
                "Fai un passo indietro fino a ottenere una linea dritta dalla testa ai talloni.",
                "Scendi fino a toccare il supporto con la parte bassa dello sterno.",
                "Mantieni i gomiti stretti a 45° e spalle depresse.",
                "Spingi indietro con controllo fino all'estensione completa."
            ),
            commonMistakes = listOf(
                "Usare un supporto scivoloso o instabile.",
                "Spezzare la linea del bacino lasciando il sedere indietro.",
                "Rimbalzare sul bordo della panca con il petto."
            ),
            primaryMuscles = listOf("Pettorali", "Tricipiti"),
            secondaryMuscles = listOf("Deltoide anteriore", "Core"),
            benefits = listOf(
                "Permette di padroneggiare l'allineamento scapolare senza sovraccarico.",
                "Ideale per riscaldamento o serie metaboliche ad alte ripetizioni.",
                "Facilita la progressione graduale abbassando il rialzo."
            ),
            sets = 3, reps = "12-20", rest = 45
        ),
        ex(
            id = "pushup_arcieri",
            name = "Push-up Arcieri",
            category = ExerciseCategory.PUSH_UP,
            difficulty = Difficulty.AVANZATO,
            equipment = "Corpo libero",
            shortDescription = "Spinta asimmetrica unilaterale per forza estrema verso il one-arm push-up.",
            tutorialSteps = listOf(
                "Allarga molto la presa con le dita ruotate verso l'esterno di circa 45°.",
                "Sposta il peso sul braccio destro mentre il sinistro si estende lateralmente.",
                "Scendi con il petto vicino alla mano destra mantenendo le spalle squadrate.",
                "Spingi con il braccio piegato assistendoti minimamente con quello teso.",
                "Alterna lato a ogni ripetizione o completa tutte le reps da un lato."
            ),
            commonMistakes = listOf(
                "Ruotare eccessivamente il bacino aprendosi lateralmente.",
                "Piegare anche il braccio di supporto annullando lo stimolo unilaterale.",
                "Perdere la tensione del core durante il cambio lato."
            ),
            primaryMuscles = listOf("Pettorali", "Tricipiti", "Deltoide anteriore"),
            secondaryMuscles = listOf("Obliqui", "Core", "Bicipiti (stabilizzazione)"),
            benefits = listOf(
                "Raddoppia quasi il carico effettivo sul singolo braccio.",
                "Corregge squilibri di forza tra lato destro e sinistro.",
                "Prepara articolazioni e pettorali ai push-up a un braccio."
            ),
            sets = 3, reps = "6-8/lato", rest = 90
        ),
        ex(
            id = "pushup_pseudo_planche",
            name = "Pseudo Planche Push-up",
            category = ExerciseCategory.PUSH_UP,
            difficulty = Difficulty.AVANZATO,
            equipment = "Corpo libero o parallettes",
            shortDescription = "Sbilanciamento in avanti per forza di deltoidi e bicipiti stile planche.",
            tutorialSteps = listOf(
                "Ruota le mani leggermente verso l'esterno o all'indietro vicino al livello del bacino.",
                "Sbilancia le spalle molto avanti rispetto ai polsi tenendo scapole protratte.",
                "Blocca addome e glutei per mantenere la retroversione (hollow).",
                "Scendi controllando lo sbilanciamento senza tornare indietro con le spalle.",
                "Risali mantenendo l'inclinazione e chiudi in forte protrazione scapolare."
            ),
            commonMistakes = listOf(
                "Arretrare le spalle durante la risalita riducendo il leva.",
                "Inarcare la schiena bassa al punto più basso.",
                "Saltare il riscaldamento specifico dei polsi."
            ),
            primaryMuscles = listOf("Deltoide anteriore", "Pettorali"),
            secondaryMuscles = listOf("Tricipiti", "Bicipiti", "Dentato anteriore", "Core"),
            benefits = listOf(
                "Costruisce forza specifica per planche e spinte orizzontali avanzate.",
                "Sviluppa spalle tridimensionali e controllo scapolare d'élite.",
                "Condiziona tendine del bicipite e polsi."
            ),
            sets = 4, reps = "5-8", rest = 120
        ),
        ex(
            id = "pushup_esplosivi",
            name = "Push-up Esplosivi",
            category = ExerciseCategory.PUSH_UP,
            difficulty = Difficulty.INTERMEDIO,
            equipment = "Corpo libero",
            shortDescription = "Variante pliometrica per potenza elastica e rapidità di spinta.",
            tutorialSteps = listOf(
                "Parti dalla posizione di push-up classico con corpo compatto.",
                "Scendi rapidamente ma controllato caricando la tensione elastica nel petto.",
                "Inverti subito il movimento spingendo con massima esplosività verso l'alto.",
                "Stacca le mani dal suolo (opzionale battito rapido) mantenendo il corpo dritto.",
                "Atterra morbido sui palmi flettendo leggermente i gomiti per assorbire l'impatto."
            ),
            commonMistakes = listOf(
                "Atterrare a gomiti bloccati sovraccaricando polsi e articolazioni.",
                "Alzare solo il bacino e la testa senza reale spinta delle braccia.",
                "Eseguirli in stato di fatica estrema perdendo la tecnica."
            ),
            primaryMuscles = listOf("Pettorali", "Tricipiti"),
            secondaryMuscles = listOf("Deltoide anteriore", "Core"),
            benefits = listOf(
                "Migliora il reclutamento rapido delle fibre bianche.",
                "Ottimo transfert per sport da combattimento, basket e calisthenics dinamico.",
                "Aumenta la potenza di spinta massimale."
            ),
            sets = 4, reps = "5-8", rest = 90
        ),

        // === CORPO LIBERO / CALISTHENICS ===
        ex(
            id = "trazioni_sbarra",
            name = "Trazioni alla Sbarra (Pull-up)",
            category = ExerciseCategory.CORPO_LIBERO,
            difficulty = Difficulty.INTERMEDIO,
            equipment = "Sbarra trazioni",
            shortDescription = "Il re della tirata verticale per schiena ampia, presa forte e bicipiti.",
            tutorialSteps = listOf(
                "Afferra la sbarra in presa prona poco più larga delle spalle.",
                "Parti da dead hang attivo deprimendo e adducendo le scapole.",
                "Tira i gomiti verso il basso e i fianchi portando il petto verso la sbarra.",
                "Supera la sbarra con il mento mantenendo il collo neutro.",
                "Scendi lentamente in 2-3 secondi fino all'estensione controllata."
            ),
            commonMistakes = listOf(
                "Usare slancio di gambe (kipping) senza controllo in una serie di forza.",
                "Fermarsi a metà strada senza distendere le braccia in basso.",
                "Chiudere le spalle in avanti in alto perdendo l'attivazione del dorsale."
            ),
            primaryMuscles = listOf("Gran dorsale", "Grande rotondo"),
            secondaryMuscles = listOf("Bicipiti", "Avambracci", "Trapezio medio/basso", "Core"),
            benefits = listOf(
                "Costruisce larghezza della schiena (effetto V-taper).",
                "Rafforza in modo drastico presa, bicipiti e salute della spalla.",
                "Migliora la postura compensando le ore seduti."
            ),
            sets = 4, reps = "6-10", rest = 120
        ),
        ex(
            id = "dip_parallele",
            name = "Dip alle Parallele",
            category = ExerciseCategory.CORPO_LIBERO,
            difficulty = Difficulty.INTERMEDIO,
            equipment = "Parallele o anelli",
            shortDescription = "Spinta verticale pesante a corpo libero per pettorale basso e tricipiti.",
            tutorialSteps = listOf(
                "Sali in appoggio con gomiti estesi, spalle basse e petto leggermente in fuori.",
                "Inclina il busto in avanti di 15-20° per maggior focus sui pettorali.",
                "Scendi controllato finché la spalla è poco sotto o in linea con il gomito.",
                "Mantieni i gomiti stabili senza allargarli eccessivamente.",
                "Spingi con energia fino al blocco completo in alto."
            ),
            commonMistakes = listOf(
                "Scendere troppo velocemente rischiando irritazioni alla spalla anteriore.",
                "Inclinarsi con le spalle incassate vicino alle orecchie.",
                "Fare mezze ripetizioni senza scendere abbastanza."
            ),
            primaryMuscles = listOf("Pettorali inferiori", "Tricipiti"),
            secondaryMuscles = listOf("Deltoide anteriore", "Core", "Trapezio inferiore"),
            benefits = listOf(
                "Uno dei migliori costruttori di massa per braccia e petto.",
                "Sviluppa forza relativa e stabilità del cingolo scapolare.",
                "Facile da sovraccaricare con cintura e dischi."
            ),
            sets = 4, reps = "8-12", rest = 90
        ),
        ex(
            id = "australian_pullup",
            name = "Australian Pull-up (Row inverso)",
            category = ExerciseCategory.CORPO_LIBERO,
            difficulty = Difficulty.PRINCIPIANTE,
            equipment = "Sbarra bassa o TRX",
            shortDescription = "Tirata orizzontale scalabile ideale per schiena spessa e progressione trazioni.",
            tutorialSteps = listOf(
                "Posizionati sotto una sbarra bassa afferrandola con presa alla larghezza delle spalle.",
                "Mantieni il corpo dritto su talloni o piegato a 90° per facilitare.",
                "Tira la sbarra verso la parte bassa dello sterno stringendo le scapole.",
                "Pausa di 1 secondo in alto contraendo il centro della schiena.",
                "Scendi lentamente riaprendo completamente le scapole."
            ),
            commonMistakes = listOf(
                "Alzare o abbassare il bacino spezzando la linea del corpo.",
                "Tirare solo con i bicipiti senza chiudere le scapole.",
                "Allungare il collo per toccare la sbarra."
            ),
            primaryMuscles = listOf("Romboidi", "Trapezio medio", "Gran dorsale"),
            secondaryMuscles = listOf("Deltoide posteriore", "Bicipiti", "Core"),
            benefits = listOf(
                "Ottima propedeutica per le trazioni alla sbarra.",
                "Rinforza gli stabilizzatori scapolari e protegge le spalle.",
                "Intensità regolabile cambiando l'angolo del corpo."
            ),
            sets = 3, reps = "10-15", rest = 60
        ),
        ex(
            id = "squat_corpo_libero",
            name = "Squat a Corpo Libero",
            category = ExerciseCategory.CORPO_LIBERO,
            difficulty = Difficulty.PRINCIPIANTE,
            equipment = "Corpo libero",
            shortDescription = "Schema motorio essenziale per mobilità d'anca, cosce e glutei.",
            tutorialSteps = listOf(
                "Piedi alla larghezza delle spalle con punte ruotate leggermente in fuori (15-25°).",
                "Sposta il peso uniformemente sul treppiede del piede (alluce, mignolo, tallone).",
                "Scendi spingendo indietro le anche e aprendo le ginocchia verso le punte.",
                "Supera il parallelo mantenendo il petto aperto e la schiena neutra.",
                "Risali spingendo il pavimento verso l'esterno e chiudi con i glutei."
            ),
            commonMistakes = listOf(
                "Far collassare le ginocchia verso l'interno (valgismo).",
                "Sollevare i talloni da terra durante la discesa.",
                "Curvare la zona lombare in basso (butt wink eccessivo)."
            ),
            primaryMuscles = listOf("Quadricipiti", "Glutei"),
            secondaryMuscles = listOf("Femorali", "Adduttori", "Core"),
            benefits = listOf(
                "Migliora mobilità di caviglie, anche e salute delle ginocchia.",
                "Sviluppa resistenza muscolare e capacità aerobica.",
                "Perfetto per riscaldamento e basi atletiche."
            ),
            sets = 3, reps = "15-25", rest = 60
        ),
        ex(
            id = "affondi_bulgari",
            name = "Affondi Bulgari",
            category = ExerciseCategory.CORPO_LIBERO,
            difficulty = Difficulty.INTERMEDIO,
            equipment = "Panca (manubri opzionali)",
            shortDescription = "Esercizio unilaterale potentissimo per glutei, quadricipiti ed equilibrio.",
            tutorialSteps = listOf(
                "Appoggia il dorso del piede posteriore su una panca stabile.",
                "Fai un passo ampio avanti con l'altra gamba mantenendo il piede piatto.",
                "Scendi verticalmente portando il ginocchio posteriore verso il pavimento.",
                "Inclina leggermente il busto in avanti per coinvolgere di più il gluteo.",
                "Spingi dal tallone anteriore risalendo senza perdere l'allineamento."
            ),
            commonMistakes = listOf(
                "Appoggiare i piedi su una singola linea rendendo impossibile l'equilibrio.",
                "Caricare troppo peso sul piede posteriore sulla panca.",
                "Lasciare che il ginocchio anteriore cada verso l'interno."
            ),
            primaryMuscles = listOf("Glutei", "Quadricipiti"),
            secondaryMuscles = listOf("Femorali", "Adduttori", "Core"),
            benefits = listOf(
                "Elimina asimmetrie di forza tra gamba destra e sinistra.",
                "Enorme stimolo ipertrofico senza sovraccaricare la colonna.",
                "Potenzia propriocezione e stabilità dell'anca."
            ),
            sets = 3, reps = "10/gamba", rest = 75
        ),

        // === PESI / PALESTRA ===
        ex(
            id = "panca_piana",
            name = "Panca Piana Bilanciere",
            category = ExerciseCategory.PESI,
            difficulty = Difficulty.INTERMEDIO,
            equipment = "Bilanciere e panca",
            shortDescription = "Fondamentale di forza e ipertrofia per tutta la catena di spinta superiore.",
            tutorialSteps = listOf(
                "Sdraiati con gli occhi sotto il bilanciere e imposta un leggero arco fisiologico.",
                "Addurre e deprimere le scapole appoggiando bene le spalle sulla panca.",
                "Pianta saldamente i piedi a terra per generare stabilità (leg drive).",
                "Scendi controllato fino a sfiorare lo sterno basso con i gomiti a 45-60°.",
                "Spingi in alto e leggermente verso la testa mantenendo il controllo."
            ),
            commonMistakes = listOf(
                "Rimbalzare il bilanciere sul petto sfruttando l'inerzia.",
                "Perdere la compattezza scapolare spingendo con le spalle anteposte.",
                "Staccare i glutei dalla panca sotto carichi pesanti."
            ),
            primaryMuscles = listOf("Pettorali"),
            secondaryMuscles = listOf("Deltoide anteriore", "Tricipiti"),
            benefits = listOf(
                "Massimo potenziale di sovraccarico progressivo per la parte alta.",
                "Sviluppa spessore e forza massimale di petto e tricipiti.",
                "Parametro chiaro per monitorare i tuoi progressi nel tempo."
            ),
            sets = 4, reps = "6-8", rest = 120
        ),
        ex(
            id = "squat_bilanciere",
            name = "Squat con Bilanciere",
            category = ExerciseCategory.PESI,
            difficulty = Difficulty.INTERMEDIO,
            equipment = "Bilanciere e rack",
            shortDescription = "Esercizio regina della palestra per forza globale di gambe, glutei e core.",
            tutorialSteps = listOf(
                "Posiziona il bilanciere saldo sui trapezi e staccalo con postura compatta.",
                "Fai un respiro profondo diaframmatico (bracing) bloccando l'addome a 360°.",
                "Scendi controllato piegando contemporaneamente anca e ginocchia.",
                "Raggiungi il parallelo o scendi leggermente sotto mantenendo il bilanciere sopra il mesopiede.",
                "Risali con spinta decisa mantenendo petto alto e ginocchia allineate."
            ),
            commonMistakes = listOf(
                "Risalire prima con il bacino trasformando lo squat in un good morning.",
                "Guardare troppo in alto iperestendendo il collo.",
                "Non mantenere la pressione addominale durante il punto più basso."
            ),
            primaryMuscles = listOf("Quadricipiti", "Glutei"),
            secondaryMuscles = listOf("Femorali", "Erettori spinali", "Core"),
            benefits = listOf(
                "Sviluppa massa e forza sistemica in tutto il corpo.",
                "Incrementa densità ossea e stabilità della colonna.",
                "Ottimo per forza esplosiva e salto verticale."
            ),
            sets = 4, reps = "5-8", rest = 150
        ),
        ex(
            id = "stacco_rumeno",
            name = "Stacco Rumeno (RDL)",
            category = ExerciseCategory.PESI,
            difficulty = Difficulty.INTERMEDIO,
            equipment = "Bilanciere o manubri",
            shortDescription = "Cerniera d'anca mirata per femorali, glutei e catena posteriore.",
            tutorialSteps = listOf(
                "Impugna il bilanciere alla larghezza delle spalle con spalle basse e petto aperto.",
                "Mantieni le ginocchia leggermente flesse ma fisse durante tutto il movimento.",
                "Spingi il bacino indietro facendo scorrere il peso vicino alle cosce.",
                "Scendi finché senti forte allungamento ai femorali senza curvare la schiena.",
                "Spingi le anche in avanti contraendo i glutei per tornare verticale."
            ),
            commonMistakes = listOf(
                "Curvare la zona lombare cercando di scendere più in basso del proprio ROM.",
                "Allontanare il bilanciere dalle gambe sovraccaricando la schiena.",
                "Piegare eccessivamente le ginocchia trasformandolo in uno squat."
            ),
            primaryMuscles = listOf("Femorali", "Glutei"),
            secondaryMuscles = listOf("Erettori spinali", "Avambracci", "Gran dorsale"),
            benefits = listOf(
                "Costruisce forza eccentrica nei femorali riducendo il rischio infortuni.",
                "Migliora la postura e la potenza di estensione d'anca.",
                "Ottimo complemento a squat e sprint."
            ),
            sets = 3, reps = "8-10", rest = 90
        ),
        ex(
            id = "rematore_manubrio",
            name = "Rematore con Manubrio",
            category = ExerciseCategory.PESI,
            difficulty = Difficulty.PRINCIPIANTE,
            equipment = "Manubrio e panca",
            shortDescription = "Tirata unilaterale controllata per dorsali densi e correzione asimmetrie.",
            tutorialSteps = listOf(
                "Appoggia ginocchio e mano dello stesso lato sulla panca con schiena piatta.",
                "Lascia scendere il manubrio verso il basso ottenendo allungamento scapolare.",
                "Tira il manubrio descrivendo un arco verso il fianco e non verticalmente.",
                "Mantieni 1 secondo di contrazione senza ruotare il busto.",
                "Riporta il peso in basso lentamente."
            ),
            commonMistakes = listOf(
                "Ruotare eccessivamente il tronco per slanciare il carico.",
                "Tirare verso la spalla coinvolgendo solo trapezio alto e bicipite.",
                "Flettere la zona lombare."
            ),
            primaryMuscles = listOf("Gran dorsale", "Romboidi"),
            secondaryMuscles = listOf("Bicipiti", "Deltoide posteriore", "Core"),
            benefits = listOf(
                "Aumenta spessore della schiena e forza anti-rotazione.",
                "Riduce lo squilibrio muscolare tra lato destro e sinistro.",
                "Facile da percepire anche per chi inizia."
            ),
            sets = 3, reps = "10-12/lato", rest = 75
        ),
        ex(
            id = "military_press",
            name = "Military Press",
            category = ExerciseCategory.PESI,
            difficulty = Difficulty.INTERMEDIO,
            equipment = "Bilanciere o manubri",
            shortDescription = "Spinta verticale sopra la testa per spalle forti e stabilità del tronco.",
            tutorialSteps = listOf(
                "Posiziona i piedi alla larghezza delle anche e contrai glutei e addome.",
                "Avambracci verticali sotto i polsi, presa poco oltre le spalle.",
                "Arretra leggermente il mento e spingi il peso in linea dritta verso il soffitto.",
                "Quando supera la testa, porta leggermente in avanti il capo (finestra).",
                "Scendi con controllo fino a sfiorare la parte alta del petto."
            ),
            commonMistakes = listOf(
                "Inarcare molto la zona lombare per compensare mobilità ridotta delle spalle.",
                "Usare lo slancio delle ginocchia (quello è il push press).",
                "Allargare troppo i polsi piegandoli indietro."
            ),
            primaryMuscles = listOf("Deltoide anteriore", "Deltoide laterale"),
            secondaryMuscles = listOf("Tricipiti", "Trapezio", "Core"),
            benefits = listOf(
                "Costruisce spalle rotonde, potenti e stabili sopra la testa.",
                "Rinforza il core in postura eretta sotto carico verticale.",
                "Aumenta la stabilità anche nella panca piana."
            ),
            sets = 4, reps = "6-10", rest = 90
        ),
        ex(
            id = "alzate_laterali",
            name = "Alzate Laterali Manubri",
            category = ExerciseCategory.PESI,
            difficulty = Difficulty.PRINCIPIANTE,
            equipment = "Manubri",
            shortDescription = "Isolamento essenziale per la larghezza visiva del deltoide laterale.",
            tutorialSteps = listOf(
                "Stai dritto con leggera inclinazione del busto avanti e gomiti morbidi.",
                "Solleva i manubri sul piano scapolare (circa 20-30° davanti al corpo).",
                "Fermati all'altezza delle spalle con mignolo mai troppo sopra il pollice.",
                "Controlla la discesa in 2-3 secondi senza lasciar cadere le braccia."
            ),
            commonMistakes = listOf(
                "Usare carichi troppo pesanti slanciando la schiena.",
                "Scrollare le spalle verso le orecchie sovraccaricando il trapezio.",
                "Ruotare i pollici eccessivamente verso il basso irritando la spalla."
            ),
            primaryMuscles = listOf("Deltoide laterale"),
            secondaryMuscles = listOf("Trapezio", "Sovraspinato"),
            benefits = listOf(
                "Definisce la linea e la larghezza delle spalle.",
                "Richiede pesi contenuti ma genera grande tensione muscolare.",
                "Perfetto per volume ad alte ripetizioni."
            ),
            sets = 4, reps = "12-15", rest = 45
        ),
        ex(
            id = "curl_manubri",
            name = "Curl Alternato Manubri",
            category = ExerciseCategory.PESI,
            difficulty = Difficulty.PRINCIPIANTE,
            equipment = "Manubri",
            shortDescription = "Classico isolamento con supinazione per bicipiti pieni e controllati.",
            tutorialSteps = listOf(
                "Tieni i manubri lungo i fianchi con spalle basse e gomiti stabili vicino al busto.",
                "Fletti un gomito ruotando gradualmente il palmo verso l'alto (supinazione).",
                "Contrai forte il bicipite in cima senza spostare avanti il gomito.",
                "Scendi lentamente fino all'estensione quasi completa prima del lato opposto."
            ),
            commonMistakes = listOf(
                "Oscillare il busto avanti e indietro per alzare il peso.",
                "Portare i gomiti in avanti durante la salita rubando tensione al bicipite.",
                "Lasciar cadere il manubrio nella fase eccentrica."
            ),
            primaryMuscles = listOf("Bicipite brachiale"),
            secondaryMuscles = listOf("Brachiale", "Avambracci"),
            benefits = listOf(
                "Sviluppa picco e forza flessoria del braccio.",
                "Rafforza tendine del bicipite e supinazione dell'avambraccio.",
                "Ottimo complemento agli esercizi di tirata."
            ),
            sets = 3, reps = "10-12/lato", rest = 60
        ),

        // === CORE ===
        ex(
            id = "plank_classico",
            name = "Plank Iso-Core",
            category = ExerciseCategory.CORE,
            difficulty = Difficulty.PRINCIPIANTE,
            equipment = "Corpo libero / tappetino",
            shortDescription = "Tenuta isometrica fondamentale di anti-estensione per tutto il core.",
            tutorialSteps = listOf(
                "Appoggia gli avambracci con i gomiti esattamente sotto le spalle.",
                "Contrai al massimo glutei, quadricipiti e addome portando il bacino in retroversione.",
                "Immagina di tirare i gomiti verso le punte dei piedi per attivazione intensa.",
                "Respira regolarmente senza trattenere il fiato per tutta la durata."
            ),
            commonMistakes = listOf(
                "Alzare il bacino a piramide per alleviare la fatica addominale.",
                "Lasciare collassare le scapole verso il basso.",
                "Mantenere passivamente la posizione per minuti senza vera tensione."
            ),
            primaryMuscles = listOf("Retto addominale", "Trasverso dell'addome"),
            secondaryMuscles = listOf("Glutei", "Spalle", "Quadricipiti"),
            benefits = listOf(
                "Protegge la colonna vertebrale stabilizzandola sotto carico.",
                "Trasferisce direttamente forza a push-up, panca e squat.",
                "Aumenta la resistenza posturale senza stress cervicale."
            ),
            sets = 3, reps = "45-60s", rest = 45
        ),
        ex(
            id = "hollow_body_hold",
            name = "Hollow Body Hold",
            category = ExerciseCategory.CORE,
            difficulty = Difficulty.INTERMEDIO,
            equipment = "Corpo libero / tappetino",
            shortDescription = "Posizione ginnica chiave per calisthenics, trazioni pulite e verticali.",
            tutorialSteps = listOf(
                "Sdraiati supino e premi totalmente la zona lombare contro il pavimento.",
                "Solleva leggermente scapole e testa mantenendo il mento vicino al petto.",
                "Distendi le gambe unite in avanti abbassandole solo finché il lombare resta a terra.",
                "Estendi le braccia sopra la testa (o tienile sui fianchi per scalare)."
            ),
            commonMistakes = listOf(
                "Permettere che si formi uno spazio sotto la schiena bassa.",
                "Abbassare le gambe troppo presto perdendo la retroversione.",
                "Trattenere il respiro irrigidendo il collo."
            ),
            primaryMuscles = listOf("Retto addominale", "Trasverso", "Flessori anca"),
            secondaryMuscles = listOf("Obliqui", "Quadricipiti"),
            benefits = listOf(
                "Insegna la retroversione pelvica essenziale in ogni skill calistenico.",
                "Aumenta enormemente la stabilità in push-up e trazioni.",
                "Allena la catena anteriore in modo sicuro e profondo."
            ),
            sets = 3, reps = "30-45s", rest = 60
        )
    )

    val starterRoutines: List<WorkoutRoutineEntity> = listOf(
        WorkoutRoutineEntity(
            id = "routine_pushup_calisthenics",
            name = "Push-up & Calisthenics",
            description = "Spinta, tirata e core a corpo libero con varianti progressive.",
            focusTag = "Calisthenics",
            estimatedMinutes = 40
        ),
        WorkoutRoutineEntity(
            id = "routine_upper_pesi",
            name = "Upper Body Pesi",
            description = "Forza e ipertrofia per petto, schiena, spalle e braccia.",
            focusTag = "Pesi",
            estimatedMinutes = 50
        ),
        WorkoutRoutineEntity(
            id = "routine_gambe_core",
            name = "Gambe & Core",
            description = "Squat, stacco rumeno, bulgari e stabilità addominale.",
            focusTag = "Lower + Core",
            estimatedMinutes = 45
        )
    )

    val starterRoutineExercises: List<RoutineExerciseEntity> = listOf(
        // Push-up & Calisthenics
        RoutineExerciseEntity("re_1", "routine_pushup_calisthenics", "pushup_classico", "Push-up Classico", 0, 4, "12", 60, "Gomiti a 45°, fermo 1s in basso"),
        RoutineExerciseEntity("re_2", "routine_pushup_calisthenics", "trazioni_sbarra", "Trazioni alla Sbarra (Pull-up)", 1, 4, "6-8", 120, "Controlla bene la discesa"),
        RoutineExerciseEntity("re_3", "routine_pushup_calisthenics", "pushup_diamante", "Push-up Diamante", 2, 3, "10", 75, "Focus tricipiti"),
        RoutineExerciseEntity("re_4", "routine_pushup_calisthenics", "dip_parallele", "Dip alle Parallele", 3, 3, "8-10", 90, "Spalle basse"),
        RoutineExerciseEntity("re_5", "routine_pushup_calisthenics", "hollow_body_hold", "Hollow Body Hold", 4, 3, "35s", 60, "Lombare incollato a terra"),

        // Upper Body Pesi
        RoutineExerciseEntity("re_6", "routine_upper_pesi", "panca_piana", "Panca Piana Bilanciere", 0, 4, "6-8", 120, "Scapole addotte"),
        RoutineExerciseEntity("re_7", "routine_upper_pesi", "rematore_manubrio", "Rematore con Manubrio", 1, 4, "10/lato", 75, "Tira verso il fianco"),
        RoutineExerciseEntity("re_8", "routine_upper_pesi", "military_press", "Military Press", 2, 3, "8", 90, "Addome contratto"),
        RoutineExerciseEntity("re_9", "routine_upper_pesi", "alzate_laterali", "Alzate Laterali Manubri", 3, 4, "15", 45, "Eccentrica lenta"),
        RoutineExerciseEntity("re_10", "routine_upper_pesi", "curl_manubri", "Curl Alternato Manubri", 4, 3, "12/lato", 60, "Supinazione completa"),

        // Gambe & Core
        RoutineExerciseEntity("re_11", "routine_gambe_core", "squat_bilanciere", "Squat con Bilanciere", 0, 4, "6-8", 150, "Bracing prima di scendere"),
        RoutineExerciseEntity("re_12", "routine_gambe_core", "stacco_rumeno", "Stacco Rumeno (RDL)", 1, 3, "8-10", 90, "Spingi le anche indietro"),
        RoutineExerciseEntity("re_13", "routine_gambe_core", "affondi_bulgari", "Affondi Bulgari", 2, 3, "10/gamba", 75, "Busto leggermente avanti"),
        RoutineExerciseEntity("re_14", "routine_gambe_core", "plank_classico", "Plank Iso-Core", 3, 3, "60s", 45, "Retroversione bacino")
    )
}
