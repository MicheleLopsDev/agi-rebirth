package io.github.michelelopsdev.agirebirth.extractor

import io.github.michelelopsdev.agirebirth.content.StringCatalog
import io.github.michelelopsdev.agirebirth.content.loadQuickCommands
import io.github.michelelopsdev.agirebirth.content.loadSupportedGames
import io.github.michelelopsdev.agirebirth.content.readGameFolder
import io.github.michelelopsdev.agirebirth.content.translationFor
import io.github.michelelopsdev.agirebirth.engine.logic.DisassemblyNames
import io.github.michelelopsdev.agirebirth.engine.logic.GameState
import io.github.michelelopsdev.agirebirth.engine.logic.SaidTest
import io.github.michelelopsdev.agirebirth.engine.logic.disassembleLogic
import io.github.michelelopsdev.agirebirth.engine.logic.readLogicCode
import io.github.michelelopsdev.agirebirth.engine.resources.AgiResources
import io.github.michelelopsdev.agirebirth.engine.resources.ResourceType
import io.github.michelelopsdev.agirebirth.engine.text.Vocabulary
import io.github.michelelopsdev.agirebirth.engine.text.parseSentence
import io.github.michelelopsdev.agirebirth.engine.text.readVocabulary
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals

// I comandi in italiano contro quelli che le logiche di Larry si aspettano davvero.
// Serve agi.game.dir in local.properties.
class LarryCommandsTest {
    private val files = System.getProperty("agi.game.dir")?.let { readGameFolder(File(it)) }
    private val vocabulary = files?.read("words.tok")?.let { readVocabulary(it) } ?: Vocabulary(emptyList())
    private val game = loadSupportedGames().single { it.id == "lsl1" }
    private val commands = translationFor(game, StringCatalog(game.id, game.interpreter, "it", emptyList()))!!.commands

    // Tutte le frasi dei test said, come numeri di gruppo. Le logiche da 51 a 54 sono il debugger.
    private val expected: List<List<Int>> by lazy {
        val resources = AgiResources(files!!)
        val names = DisassemblyNames(wordOfGroup = { it.toString() })
        resources.numbers(ResourceType.LOGIC).filter { it !in 51..54 }
            .flatMap { disassembleLogic(readLogicCode(it, resources.logic(it)), names) }
            .flatMap { Regex("said\\(([^)]*)\\)").findAll(it).map { said -> said.groupValues[1] } }
            .map { said -> Regex("\\d+").findAll(said).map { it.value.toInt() }.toList() }
            .distinct()
    }

    private fun understood(sentence: String): Boolean {
        val parsed = parseSentence(commands.toEnglish(sentence).english, vocabulary)
        if (parsed.unknownWord != null) return false
        return expected.any { words ->
            // "Qualunque parola" e "il resto della riga" da sole accettano tutto: non provano niente.
            if (words.first() == Vocabulary.ANY_WORD_GROUP || words.first() == Vocabulary.REST_OF_LINE_GROUP) return@any false
            val state = GameState().apply {
                playerWords = parsed.words
                setFlag(GameState.PLAYER_COMMAND_FLAG, true)
            }
            SaidTest(state).matches(words)
        }
    }

    @Test
    fun `ogni parola che il gioco usa si può dire in italiano`() {
        if (files == null) return println("LarryCommandsTest saltato: manca agi.game.dir")
        val english = commands.englishWords
        val unknown = english.filter { parseSentence(it, vocabulary).unknownWord != null }
        assertEquals(emptyList(), unknown, "Parole inglesi che il gioco non conosce")

        val reachable = english.flatMap { parseSentence(it, vocabulary).words }.map { it.group }.toSet()
        val special = setOf(Vocabulary.IGNORED_GROUP, Vocabulary.ANY_WORD_GROUP, Vocabulary.REST_OF_LINE_GROUP)
        val missing = expected.flatten().toSet() - reachable - special
        assertEquals(emptyList(), missing.map { vocabulary.wordsOf(it).first() }, "Parole del gioco senza italiano")
    }

    @Test
    fun `il gioco conosce le parole pronte del telefono`() {
        if (files == null) return println("LarryCommandsTest saltato: manca agi.game.dir")
        val italian = loadQuickCommands("it")
        val english = loadQuickCommands(null)
        assertEquals(emptyList(), italian.whole.filterNot(::understood))
        val words = (italian.toFinish.map { commands.toEnglish(it).english } + english.whole + english.toFinish)
        assertEquals(emptyList(), words.filter { parseSentence(it, vocabulary).run { unknownWord != null || this.words.isEmpty() } })
    }

    @Test
    fun `le frasi che verrebbe da scrivere vanno bene`() {
        if (files == null) return println("LarryCommandsTest saltato: manca agi.game.dir")
        assertEquals(emptyList(), SENTENCES.trim().lines().map { it.trim() }.filterNot(::understood).map { "$it -> ${commands.toEnglish(it).english}" })
    }

    @Test
    fun `i comandi in inglese restano uguali`() {
        if (files == null) return println("LarryCommandsTest saltato: manca agi.game.dir")
        fun groups(sentence: String) = parseSentence(sentence, vocabulary).words.map { it.group }
        // Il parser toglie gli apostrofi, quindi "i'm" non si riconosce da solo nemmeno in inglese.
        val known = vocabulary.words.map { it.text }.filter { parseSentence(it, vocabulary).unknownWord == null }
        val changed = known.filter { groups(commands.toEnglish(it).english) != groups(it) }
        assertEquals(emptyList(), changed)
    }

    private companion object {
        const val SENTENCES = """
            guarda
            guarda la porta
            apri la porta
            aprire la porta
            bussa alla porta
            siediti
            siediti al bancone
            siediti sullo sgabello
            alzati
            parla con il barista
            compra un whisky
            ordina una birra
            paga il barista
            dai il whisky all'uomo
            prendi la rosa
            prendi l'anello di diamanti
            prendi l'anello dal lavandino
            guarda nel lavandino
            guarda nello specchio
            guarda il muro
            leggi le scritte
            leggi il cartello sul palo
            usa il gabinetto
            usa il water
            siediti sul water
            tira lo sciacquone
            apri il rubinetto
            lavati le mani
            usa il telecomando
            cambia canale
            accendi la televisione
            spegni la tv
            premi il pulsante
            premi il pulsante due
            guarda sotto il letto
            sdraiati sul letto
            sali sul letto
            vai a letto
            sali sul cassonetto
            guarda nel bidone
            guarda fuori dalla finestra
            rompi la finestra con il martello
            rompi il vetro
            apri la finestra
            prendi le pillole
            lega la corda al balcone
            lega la corda alla vita
            slega la corda
            taglia la corda con il coltello
            scavalca la ringhiera
            scendi dalla scala
            scendi le scale
            chiama un taxi
            sali sul taxi
            scendi dal taxi
            scendi
            guarda nel portacenere
            alzati dal tavolo
            lascia il tavolo
            basta
            smetti di giocare
            regala la rosa alla ragazza
            regalale i cioccolatini
            dalle l'anello
            dalle cento dollari
            dagli i soldi
            mostragli la tessera
            parlale
            parlagli
            guardala
            sposati con la ragazza
            sposa fawn
            paga il prete
            bussa
            bussa alla porta
            premi il pulsante quattro
            premi 4
            4
            ascolta la radio
            spegni la radio
            versale il vino
            stappa il vino
            apri la bottiglia
            fai l'amore con fawn
            sdraiati sul letto
            usa il coltellino
            usa il coltellino per tagliare la corda
            taglia le corde con il coltello
            raccogli la corda
            del vino
            vorrei del vino
            alla suite nuziale
            nella suite nuziale del casinò
            suite nuziale
            lega la corda alla scala antincendio
            lega la corda alla ringhiera
            lega la corda alla vita
            legati la corda
            legati con la corda
            afferra le pillole
            prendi il flacone di pillole
            rompi la finestra
            spacca il vetro con il martello
            usa il martello per rompere la finestra
            torna sulla scala antincendio
            torna indietro
            rientra
            sciogli la corda
            slega la corda
            entra dalla finestra
            guarda le pillole
            premi otto
            premi 8
            8
            guarda la guardia
            parla con la guardia
            dai le pillole alla guardia
            dalle le pillole
            dalle la mela
            dalle una mela
            offri la mela alla ragazza
            dai la mela a eve
            premi il pulsante
            premi il bottone sulla scrivania
            apri l'ascensore
            apri l'armadio
            guarda nell'armadio
            prendi la bambola gonfiabile
            gonfia la bambola
            soffia nella bambola
            usa la bambola gonfiabile
            fai l'amore con la bambola
            entra nella vasca
            entra nella vasca idromassaggio
            entra in acqua
            tuffati nella vasca
            salta nella vasca
            esci dalla vasca
            accendi le bolle
            esci dal taxi
            paga il tassista
            compra i preservativi
            compra il vino
            compra la rivista
            guarda la rivista
            leggi il giornale
            rispondi al telefono
            componi un numero
            mostra la tessera al buttafuori
            dai la tessera al buttafuori
            dai la mela alla ragazza
            dai i cioccolatini alla ragazza
            dai l'anello a fawn
            balla
            balla con la ragazza
            vuoi ballare
            parla con la ragazza
            bacia la ragazza
            abbraccia la bambola
            strizza l'occhio alla ragazza
            sposa la ragazza
            vuoi sposarmi
            spogliati
            spoglia la ragazza
            togliti i vestiti
            vestiti
            indossa il preservativo
            mettiti il preservativo
            togli il preservativo usato
            gonfia la bambola
            entra nella vasca
            esci dalla vasca
            gioca alla slot machine
            gioca a blackjack
            cambia puntata
            basta
            carta
            raddoppia
            usa lo spray per l'alito
            spruzza lo spray
            guarda l'orologio
            guarda nel portafoglio
            accarezza il cane
            piscia sul cane
            prendi il martello
            ascolta la musica
            suona il juke box
            entra nel casinò
            entra
            esci
            salva
            salva la partita
            carica la partita
            ricomincia
            aiuto
            inventario
            quando stacchi
            ti piace ballare
            sali in cima al bidone
            dammi una birra
            come ti chiami
            ciao
            grazie
            vaffanculo
            ken sent me
            mi manda ken
            liscio
            a lighe
            colorato
            semplice
            lubrificato
            grezzo
            a righe
            scozzese
            menta piperita
            menta verde
            uno
            due
            look at the door
            open door
        """
    }
}
