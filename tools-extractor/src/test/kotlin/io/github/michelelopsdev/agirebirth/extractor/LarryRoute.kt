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
    outOfTheWindow()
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

private fun LarryPlayer.outOfTheWindow() {
    walkTo(116..137, 118..130)
    type("apri la finestra")
    wait(40)
    type("esci dalla finestra")
    waitUntil("la scala antincendio") { room == 12 }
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
    fromStreetToBedroom()
    walkTo(38..48, 145..151)
    type("spogliati")
    waitUntil("Larry pronto") { variable(30) == 26 }
    ask("mettiti il preservativo", "momento perfetto")
    type("sali sul letto")
    waitUntil("la fine") { messages.last().contains("Per fortuna") }
    ask("togliti il preservativo", "Buona idea")

    fromBedroomToStreet()
}

private fun LarryPlayer.fromStreetToBedroom() {
    walkTo(52..68, 132..135)
    type("apri la porta")
    waitUntil("il bar") { room == 15 }
    intoBackRoom()
    upstairs()
    intoBedroom()
}

private fun LarryPlayer.fromBedroomToStreet() {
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

    // Il casinò non paga di più; con meno, dopo il matrimonio si resta quasi senza soldi.
    winAtBlackjack(goal = 250, bet = 20)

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

// Punta sempre la stessa somma finché non arriva alla somma che serve. Come una persona, salva prima di sedersi
// e riprende da lì se resta senza soldi.
private fun LarryPlayer.winAtBlackjack(goal: Int, bet: Int) {
    walkTo(20..45, 138..150)
    press(AgiKey.STOP)
    type("salva")
    var retries = 0
    while (variable(MONEY) < goal) {
        if (room == 31) {
            type("siediti")
            waitUntil("il tavolo") { room == 38 }
            wait(5)
            answer("$bet")
            type("cambia puntata")
        }
        if (variable(MONEY) < bet) {
            press(AgiKey.function(7))
            waitUntil("la partita ripresa") { room == 31 }
            check(retries++ < MOST_RETRIES) { "Al blackjack non si vince: si riparte sempre con ${variable(MONEY)} dollari" }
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
private const val MOST_RETRIES = 200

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

// Matrimonio 12.
fun LarryPlayer.atTheChapelInItalian() {
    type("alzati")
    walkTo(85..100, 140..150)
    walkTo(0..159, 167..167)
    press(AgiKey.DOWN)
    waitUntil("la strada della discoteca") { room == 23 }
    press(AgiKey.STOP)
    byTaxi("alla cappella", 33)
    walkTo(80..105, 115..120)
    type("apri la porta")
    waitUntil("la cappella") { room == 34 }
    walkTo(76..84, 122..130)
    type("sposa la ragazza")
    waitUntil("la fine della cerimonia") { game.state.flag(82) }
    walkTo(0..159, 167..167)
    press(AgiKey.DOWN)
    waitUntil("la strada della cappella") { room == 33 }
    press(AgiKey.STOP)
}

// Pubblicità alla radio 1, vino a domicilio 5, corda tagliata 10, corda presa 3.
fun LarryPlayer.atTheHoneymoonSuiteInItalian() {
    walkTo(0..4, 135..150)
    press(AgiKey.LEFT)
    waitUntil("la strada del casinò") { room == 32 }
    press(AgiKey.STOP)
    intoCasino()
    // Dopo la discoteca e il matrimonio non restano i soldi per i taxi.
    winAtBlackjack(goal = 100, bet = 10)
    fromCasinoToSuite()

    walkTo(50..60, 117..125)
    type("accendi la radio")
    waitUntil("la pubblicità") { messages.any { "555-8039" in it } }
    fromSuiteToStreet()

    byTaxi("al negozio", 22)
    walkTo(52..69, 126..150)
    answer("555-8039", "vino", "alla suite nuziale")
    type("usa il telefono")
    waitUntil("la consegna") { game.state.flag(80) }
    waitUntil("la fine della telefonata") { variable(65) == 0 }

    byTaxi("al casinò", 32)
    intoCasino()
    fromCasinoToSuite()
    walkTo(92..103, 117..126)
    ask("versa il vino", "due bicchieri")
    walkTo(54..98, 117..140)
    type("vai a letto con fawn")
    waitUntil("la luna di miele") { messages.any { "luna di miele" in it } }
    ask("taglia la corda con il coltellino", "Giusto!")
    walkTo(54..98, 117..140)
    ask("prendi la corda", "pezzo di corda")
    fromSuiteToStreet()
}

private fun LarryPlayer.fromCasinoToLift() {
    walkTo(0..159, 92..92)
    press(AgiKey.UP)
    waitUntil("l'atrio dell'hotel") { room == 35 }
    walkTo(70..83, 112..119)
}

private fun LarryPlayer.fromCasinoToSuite() {
    fromCasinoToLift()
    type("premi quattro")
    waitUntil("il quarto piano") { room == 40 && variable(30) == 0 }
    walkTo(6..15, 126..135)
    type("bussa alla porta")
    waitUntil("la suite") { room == 41 }
}

private fun LarryPlayer.fromSuiteToStreet() {
    walkTo(116..125, 129..136)
    type("apri la porta")
    waitUntil("il corridoio") { room == 40 }
    walkTo(73..83, 120..127)
    type("uno")
    waitUntil("l'atrio dell'hotel") { room == 35 && variable(30) == 0 }
    for ((place, next) in listOf("il casinò" to 31, "la strada del casinò" to 32)) {
        walkTo(0..159, 167..167)
        press(AgiKey.DOWN)
        waitUntil(place) { room == next }
    }
    press(AgiKey.STOP)
}

// Pillole 8.
fun LarryPlayer.atTheFireEscapeInItalian() {
    // Fawn ha lasciato 10 dollari.
    intoCasino()
    winAtBlackjack(goal = 100, bet = 10)
    walkTo(0..159, 167..167)
    press(AgiKey.DOWN)
    waitUntil("la strada del casinò") { room == 32 }
    press(AgiKey.STOP)

    byTaxi("al bar", 11)
    fromStreetToBedroom()
    outOfTheWindow()
    walkTo(84..94, 60..64)
    type("lega la corda alla scala antincendio")
    type("lega la corda alla vita")
    ask("prendi le pillole", "ringhiera")
    type("rompi la finestra con il martello")
    waitUntil("la finestra rotta") { game.state.flag(65) }
    ask("prendi le pillole", "Prese!")
    type("torna sulla scala antincendio")
    waitUntil("Larry sulla scala") { variable(30) == 0 }
    ask("sciogli la corda", "Sciogli")
    walkTo(61..79, 60..64)
    type("entra nella finestra")
    waitUntil("la camera") { room == 17 }
    fromBedroomToStreet()
}

// Pillole alla guardia 5, ascensore privato 5, bambola 5, gonfiata 5, usata 8.
fun LarryPlayer.atThePenthouseInItalian() {
    byTaxi("al casinò", 32)
    intoCasino()
    fromCasinoToLift()
    type("premi otto")
    waitUntil("l'ultimo piano") { room == 42 && variable(30) == 0 }
    walkTo(118..130, 140..156)
    type("guarda la ragazza")
    wait(5)
    ask("parla con la ragazza", "Credo di amarti")
    ask("dai le pillole alla ragazza", "adoro questa roba")
    waitUntil("la scrivania libera") { messages.any { "fedele al suo nome" in it } }
    ask("premi il pulsante", "si aprono")
    wait(20)
    walkTo(130..145, 121..126)
    wait(2)
    walkTo(146..148, 112..119)
    waitUntil("l'attico") { room == 44 }

    waitUntil("Larry fuori dall'ascensore") { variable(65) == 2 }
    wait(2)
    walkTo(100..115, 119..135)
    walkTo(113..114, 93..106)
    waitUntil("la camera da letto") { room == 45 }
    walkTo(105..111, 124..136)
    type("apri l'armadio")
    wait(30)
    walkTo(110..114, 125..130)
    press(AgiKey.RIGHT)
    waitUntil("Larry nell'armadio") { game.state.flag(203) && variable(38) >= 122 }
    press(AgiKey.STOP)
    ask("prendi la bambola", "Presa!")
    ask("gonfia la bambola", "Soffi e risoffi")
    ask("usa la bambola", "Dobbiamo proprio")
    ask("usa la bambola", "l'hai voluto due volte")
}

// Mela 15, finale 25: in tutto 222.
fun LarryPlayer.withEveInItalian() {
    waitUntil("la terrazza") { room == 43 }
    waitUntil("la bambola che vola via") { !game.state.flag(209) }
    type("entra nella vasca")
    waitUntil("Larry in acqua") { game.state.flag(200) && variable(65) == 0 }
    type("guarda la ragazza")
    wait(5)
    ask("guarda la ragazza", "Wow")
    type("dai la mela alla ragazza")
    waitUntil("la camera da letto") { room == 45 }
    waitUntil("il finale") { messages.any { "Ken Williams!" in it } }
    wait(60)
    photo("finale")
    waitUntil("la fine") { messages.any { "Ti voglio bene, piccola" in it } }
}
