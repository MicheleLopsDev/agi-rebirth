package io.github.michelelopsdev.agirebirth.extractor

import io.github.michelelopsdev.agirebirth.engine.logic.AgiKey
import kotlin.test.assertTrue

// La partita completa in italiano, un pezzo per funzione. I punti sono in docs/16-partita-completa.md.

fun LarryPlayer.fromStreetToBarInItalian() {
    walkTo(52..68, 132..135)
    type("apri la porta")
    waitUntil("il bar") { room == 15 }

    ask("guarda", "bar più squallido")
    walkTo(86..97, 130..136)
    type("siediti")
    ask("compra un whisky", "whisky della casa")
    waitUntil("il whisky") { messages.last().contains("Non bevi il whisky") }
    waitUntil("la fine dell'ordine") { variable(65) == 0 }
    type("alzati")
}

fun LarryPlayer.fromBarToStairsInItalian() {
    walkTo(30..48, 100..101)
    press(AgiKey.UP_RIGHT)
    waitUntil("il corridoio") { room == 14 }
    ask("guarda", "corridoio poco illuminato")
    walkTo(42..56, 115..133)
    type("prendi la rosa")
    walkTo(90..120, 126..149)
    type("dai il whisky all'ubriaco")
    waitUntil("il telecomando") { messages.last().contains("telecomando della TV") }
    walkTo(96..103, 111..126)
    type("aprire la porta")
    waitUntil("il bagno") { room == 13 }

    wait(40)
    repeat(3) { type("guarda il muro") }
    ask("leggi le scritte", "Ken sent me")
    walkTo(90..109, 130..150)
    ask("prendi l'anello di diamanti", "Preso!")
    walkTo(60..80, 124..130)
    ask("siediti sul water", "Journal")
    waitUntil("il sollievo") { messages.last().contains("sollievo") }
    type("alzati")
    walkTo(51..59, 133..139)
    type("apri la porta")
    waitUntil("il corridoio") { room == 14 }
    walkTo(0..150, 167..167)
    press(AgiKey.DOWN)
    waitUntil("il bar") { room == 15 }

    intoBackRoom()
    walkTo(80..100, 125..143)
    ask("usa il telecomando", "tasto di accensione")
    while (variable(82) != 21) {
        waitUntil("la fine del canale") { variable(200) == 0 }
        ask("cambia canale", "tasto dei canali")
    }
    waitUntil("il programma giusto") { messages.last().contains("livello culturale") }
    upstairs()
}

// Dal bar al retro, con la parola d'ordine.
private fun LarryPlayer.intoBackRoom() {
    walkTo(133..148, 138..153)
    ask("bussa alla porta", "finta pelle")
    waitUntil("la domanda") { messages.last().contains("parola d'ordine") }
    type("mi manda Ken")
    waitUntil("il retro") { room == 16 }
    wait(40)
}

private fun LarryPlayer.upstairs() {
    walkTo(0..159, 40..41)
    press(AgiKey.UP)
    waitUntil("il piano di sopra") { room == 17 }
}

// Dalle scale si entra nella camera solo passando a sinistra della ringhiera.
private fun LarryPlayer.intoBedroom() {
    walkTo(40..41, 114..116)
    press(AgiKey.DOWN)
    wait(6)
    walkTo(60..70, 140..150)
}

// Cioccolatini 2, martello 3.
fun LarryPlayer.fromStairsToStreetInItalian() {
    intoBedroom()
    walkTo(124..139, 138..155)
    type("prendi i cioccolatini")
    walkTo(116..137, 118..130)
    type("apri la finestra")
    wait(40)
    type("esci dalla finestra")
    waitUntil("la scala antincendio") { room == 12 }
    walkTo(53..54, 60..64)
    waitUntil("la caduta nel bidone") { variable(30) == 14 && variable(200) == 0 }
    ask("guarda nel bidone", "martello")
    type("prendi il martello")
    type("esci dal bidone")
    waitUntil("Larry in piedi") { variable(30) == 0 }
    walkTo(0..3, 135..167)
    press(AgiKey.LEFT)
    waitUntil("la strada") { room == 11 }
}

// Primo viaggio in taxi 1.
fun LarryPlayer.fromStreetToStoreInItalian() {
    byTaxi("al negozio", 22)
}

fun LarryPlayer.byTaxi(place: String, destination: Int) {
    // Davanti alla cappella il marciapiede è più in alto.
    walkTo(72..88, if (room == 33) 146..150 else 156..163)
    type("chiama un taxi")
    waitUntil("il taxi") { variable(64) == 4 }
    type("sali sul taxi")
    waitUntil("il viaggio") { room == 10 }
    wait(5)
    type(place)
    waitUntil("il conto") { variable(65) == 5 }
    type("paga")
    waitUntil("il resto") { variable(65) == 6 }
    type("scendi")
    waitUntil("la stanza $destination") { room == destination }
    waitUntil("la partenza del taxi") { variable(64) == 0 }
}

// Vino 1, rivista 1, profilattico 4, rivista letta 1.
fun LarryPlayer.atTheStoreInItalian() {
    walkTo(34..45, 113..116)
    press(AgiKey.UP)
    waitUntil("il negozio") { room == 21 }
    walkTo(55..85, 150..157)
    type("prendi la rivista")
    walkTo(50..81, 112..116)
    ask("prendi il vino", "vino")
    walkTo(15..40, 115..135)
    ask("compra un profilattico", "Liscio")
    for (answer in listOf("liscio", "colorato", "lubrificato", "a righe", "menta piperita")) type(answer)
    waitUntil("la consegna") { variable(65) == 110 }
    assertTrue(messages.last().contains("chiacchierone"), messages.last())
    ask("leggi la rivista", "articoli")
    walkTo(0..159, 167..167)
    press(AgiKey.DOWN)
    waitUntil("la strada del negozio") { room == 22 }
    // Continuerebbe a camminare fino in mezzo al traffico.
    press(AgiKey.STOP)
}

// Coltellino 5, numero sul telefono 1, sondaggio 2, risposta 5, Sierra 5.
fun LarryPlayer.atThePhoneInItalian() {
    waitUntil("il barbone") { variable(203) == 2 }
    ask("dai il vino al barbone", "coltellino")
    walkTo(52..69, 126..150)
    ask("guarda il telefono", "555-6969")
    answer("209 683-6858")
    type("usa il telefono")
    waitUntil("la Sierra") { messages.last().contains("Al Lowe") }
    waitUntil("la fine della telefonata") { variable(65) == 0 }
    answer("555-6969", "Eva", "sorriso", "ballare", "naso", "cappello")
    type("usa il telefono")
    waitUntil("la fine del sondaggio") { messages.last().contains("riattaccato") }

    // Il telefono squilla solo quando si torna in questa strada.
    walkTo(34..45, 113..116)
    press(AgiKey.UP)
    waitUntil("il negozio") { room == 21 }
    walkTo(0..159, 167..167)
    press(AgiKey.DOWN)
    waitUntil("la strada del negozio") { room == 22 }
    press(AgiKey.STOP)
    walkTo(52..69, 126..150)
    waitUntil("lo squillo") { messages.last().contains("Driin") }
    ask("rispondi al telefono", "Eva")
}

// Preservativo 10, la prostituta 11, preservativo buttato 1. Si torna in strada dalle scale.
fun LarryPlayer.backToTheBedroomInItalian() {
    byTaxi("al bar", 11)
    walkTo(52..68, 132..135)
    type("apri la porta")
    waitUntil("il bar") { room == 15 }
    intoBackRoom()
    upstairs()

    intoBedroom()
    walkTo(38..48, 145..151)
    type("spogliati")
    waitUntil("Larry pronto") { variable(30) == 26 }
    ask("mettiti il preservativo", "momento perfetto")
    type("sali sul letto")
    waitUntil("la fine") { messages.last().contains("Per fortuna") }
    ask("togliti il preservativo", "Buona idea")

    // Per scendere si ripassa a sinistra della ringhiera, verso l'alto.
    walkTo(40..41, 119..125)
    press(AgiKey.UP)
    wait(12)
    walkTo(53..54, 112..116)
    walkTo(66..70, 132..133)
    waitUntil("il retro") { room == 16 }
    walkTo(22..33, 124..136)
    type("apri la porta")
    waitUntil("il bar") { room == 15 }
    walkTo(0..159, 167..167)
    press(AgiKey.DOWN)
    waitUntil("la strada") { room == 11 }
    press(AgiKey.STOP)
}

// Tessera della discoteca 1, cabaret 1. I soldi si vincono al blackjack.
fun LarryPlayer.atTheCasinoInItalian() {
    byTaxi("al casinò", 32)
    intoCasino()

    walkTo(91..96, 129..132)
    type("usa la slot machine")
    waitUntil("la slot machine") { room == 37 }
    wait(5)
    repeat(3) {
        waitUntil("la macchina pronta") { game.state.flag(201) }
        press(AgiKey.function(8))
        waitUntil("i rulli") { !game.state.flag(201) }
    }
    waitUntil("la macchina pronta") { game.state.flag(201) }
    type("basta")
    waitUntil("il casinò") { room == 31 }

    winAtBlackjack(240)

    walkTo(0..159, 92..92)
    press(AgiKey.UP)
    waitUntil("l'atrio dell'hotel") { room == 35 }
    walkTo(62..87, 155..163)
    ask("guarda nel portacenere", "tessera")
    type("prendi la tessera")
    walkTo(131..132, 101..106)
    waitUntil("il cabaret") { room == 36 }
    walkTo(100..114, 145..163)
    type("siediti")
    waitUntil("il cuscino") { messages.any { it.contains("puzza") } }
    wait(200)
    type("alzati")
    walkTo(0..159, 167..167)
    press(AgiKey.DOWN)
    waitUntil("l'atrio dell'hotel") { room == 35 }
    walkTo(0..159, 167..167)
    press(AgiKey.DOWN)
    waitUntil("il casinò") { room == 31 }
    walkTo(0..159, 167..167)
    press(AgiKey.DOWN)
    waitUntil("la strada del casinò") { room == 32 }
    press(AgiKey.STOP)
}

private fun LarryPlayer.intoCasino() {
    // Le porte si aprono da sole quando Larry è vicino.
    walkTo(74..76, 110..113)
    wait(15)
    press(AgiKey.UP)
    waitUntil("il casinò") { room == 31 }
}

// Punta 20 dollari finché non arriva alla somma che serve. Come una persona, salva prima di sedersi
// e riprende da lì se resta senza soldi.
private fun LarryPlayer.winAtBlackjack(goal: Int) {
    walkTo(20..45, 138..150)
    press(AgiKey.STOP)
    type("salva")
    while (variable(MONEY) < goal) {
        if (room == 31) {
            type("siediti")
            waitUntil("il tavolo") { room == 38 }
            wait(5)
            answer("20")
            type("cambia puntata")
        }
        if (variable(MONEY) < 20) {
            press(AgiKey.function(7))
            waitUntil("la partita ripresa") { room == 31 }
            continue
        }
        playHand()
    }
    if (room == 38) type("alzati dal tavolo")
    waitUntil("il casinò") { room == 31 }
}

private fun LarryPlayer.playHand() {
    press(AgiKey.function(4))
    waitUntil("le carte") { variable(236) == 1 }
    while (variable(236) != 0 && room == 38) {
        // 253: tocca al giocatore. 252: ha un asso, che può valere 11.
        if (game.state.flag(253) && variable(236) == 1) {
            val points = variable(223)
            val total = if (game.state.flag(252) && points < 12) points + 10 else points
            press(AgiKey.function(if (total < 17) 6 else 8))
        } else if (variable(65) == 6 && !game.inputs.enabled) {
            // L'assicurazione, quando il banco mostra un asso.
            press(AgiKey('n'.code))
        } else {
            wait(1)
        }
    }
}

private const val MONEY = 90

// Mela 3, uomo con l'impermeabile 1.
fun LarryPlayer.outsideTheCasinoInItalian() {
    // L'uomo con le mele arriva una volta su tre.
    while (true) {
        wait(160)
        if (game.state.flag(205)) break
        intoCasino()
        walkTo(0..159, 167..167)
        press(AgiKey.DOWN)
        waitUntil("la strada del casinò") { room == 32 }
        press(AgiKey.STOP)
    }
    waitUntil("l'uomo delle mele") { variable(200) == 3 }
    ask("compra una mela", "Grazie mille, signore")
    walkTo(150..159, 130..160)
    press(AgiKey.RIGHT)
    waitUntil("la cappella") { room == 33 }
    walkTo(120..142, 129..144)
    ask("parla con l'uomo", "Tappo")
}

// Tessera 5, ragazza 3, regali 15, ballo 5, soldi 7.
fun LarryPlayer.atTheDiscoInItalian() {
    byTaxi("in discoteca", 23)
    walkTo(65..91, 120..127)
    wait(20)
    ask("mostra la tessera al buttafuori", "Prego, entri")
    walkTo(74..80, 112..118)
    press(AgiKey.UP)
    waitUntil("la discoteca") { room == 24 }

    walkTo(112..122, 121..124)
    ask("siediti", "cadendo a pezzi")
    type("guarda la ragazza")
    waitUntil("la ragazza da vicino") { room == 25 }
    wait(5)
    ask("guarda la ragazza", "DEVE essere amore")
    ask("parla con la ragazza", "Sparisci")
    ask("dai la rosa alla ragazza", "le rose")
    ask("regalale i cioccolatini", "i cioccolatini")
    ask("dalle l'anello", "i diamanti")

    ask("balla con la ragazza", "ballare")
    waitUntil("la pista") { room == 24 }
    waitUntil("il turno di Larry") { variable(65) == 6 }
    type("alzati")
    // Giù dai gradini, poi verso la pista.
    walkTo(85..100, 140..150)
    walkTo(76..84, 112..117)
    press(AgiKey.LEFT)
    waitUntil("Larry sulla pista") { variable(65) >= 7 }
    waitUntil("l'ultimo passo") { variable(65) >= 17 }
    // Se Larry resta in mezzo, la ragazza non riesce a tornare al tavolo.
    walkTo(30..52, 105..135)
    waitUntil("la fine del ballo") { game.state.flag(74) }

    walkTo(112..122, 121..124)
    type("siediti")
    type("guarda la ragazza")
    waitUntil("la ragazza da vicino") { room == 25 }
    waitUntil("la proposta") { game.state.flag(97) }
    ask("dai cento dollari alla ragazza", "Cappella dei Matrimoni")
    waitUntil("la ragazza che esce") { messages.any { it.contains("In cosa ti sei cacciato") } }
}
