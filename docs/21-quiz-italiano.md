# Il quiz iniziale in italiano

*Scritto il 12 dicembre 2026. Il maintainer ha scelto di cambiare solo le domande troppo americane.*

## Il problema

Il quiz controlla l'età con domande che solo un adulto americano del 1987 sapeva. Tradotte parola per parola non fanno ridere e un italiano non sa rispondere.

## Si può fare

Sì, cambiando solo la traduzione. Le domande sono 159 (logiche 2, 3 e 4, 53 ciascuna) e il gioco ne pesca cinque a caso. La lettera giusta è scritta nella logica del gioco, non nel testo: se al posto di una domanda ne mettiamo un'altra con **la stessa lettera giusta**, il gioco funziona uguale. In nove domande ogni risposta è buona.

In inglese resta il quiz originale.

## Le regole per le domande nuove

- La lettera giusta è quella della domanda sostituita; un controllo automatico la confronta con la logica del gioco.
- Italia degli anni '70 e '80: televisione, cinema, musica, calcio, costume.
- Nello spirito di Larry: una risposta giusta e tre sciocche, un po' maliziose.
- Si scherza su film, programmi e personaggi, non sulla vita privata di persone vere.
- Una riga al massimo per risposta, se si può: lo schermo ha 40 colonne.

## Quante ne cambiano

**85 su 159.** Restano quelle che fanno ridere anche da noi: il capo, i politici, la frase per rimorchiare, i programmatori e la lampadina. L'alternativa era rifarle tutte, perdendo anche le battute buone di Al Lowe.

Le domande qui sotto sono la fonte. Il test `LarryQuizTest` controlla che ogni freccia corrisponda alla risposta giusta nella logica del gioco e che la traduzione contenga proprio questi testi.

## Le domande

Tra parentesi quadre l'indirizzo della domanda sostituita, con la freccia le risposte giuste.

```
[2.1] Pippo Baudo è
  a. un tipo di pasta.
  b. il cugino di Pluto.
  c. un presentatore.   <--
  d. un passo di danza.

[2.3] Milano è
  a. la casa dell'Inter.   <--
  b. una nazione.
  c. una spiaggia.
  d. vicina a Palermo.

[2.5] Edwige Fenech è
  a. un'attrice.   <--
  b. un sogno proibito.   <--
  c. nata in Algeria.   <--
  d. tutte le precedenti.   <--

[2.7] "Azzurro" fu portata al successo da
  a. Orietta Berti.
  b. i Pooh.
  c. il Quartetto Cetra.
  d. Adriano Celentano.   <--

[2.10] Roby, Dodi, Red e
  a. Toby.
  b. Stefano.   <--
  c. Al Bano.
  d. io.

[2.12] Quale canzone non è di Lucio Battisti?
  a. "Emozioni"
  b. "Il tempo di morire"
  c. "Gelato al cioccolato"   <--
  d. "La canzone del sole"

[2.13] La Fiat Duna è
  a. una spiaggia di Rimini.
  b. un aereo.
  c. un'auto.   <--
  d. un ottimo investimento.

[2.15] Sandro Pertini è stato il _____ Presidente della Repubblica.
  a. ultimo
  b. più alto
  c. settimo   <--
  d. primo extraterrestre

[2.16] Il ragionier Ugo Fantozzi era
  a. Lino Banfi.
  b. Paolo Villaggio.   <--
  c. Renato Pozzetto.
  d. il mio capoufficio.

[2.17] "Il ragazzo della via Gluck" parla di
  a. un idraulico.
  b. un compositore tedesco.
  c. prati coperti di cemento.   <--
  d. 4 minuti di troppo.

[2.18] Nel 1980 il calcio italiano fu travolto dallo scandalo
  a. delle docce fredde.
  b. dei parrucchini.
  c. delle scommesse.   <--
  d. dei calzoncini corti.

[2.19] Negli anni '80 i ragazzi col piumino firmato davanti al fast food erano
  a. metronotte.
  b. paninari.   <--
  c. pasticceri.
  d. in fila per il bagno.

[2.20] "L'allenatore nel pallone" parla di
  a. mongolfiere.
  b. diete.
  c. un parto difficile.
  d. calcio.   <--

[2.21] Chi non è stato Presidente del Consiglio negli anni '80?
  a. Bettino Craxi
  b. Giovanni Spadolini
  c. Gianni Morandi   <--
  d. Amintore Fanfani

[2.22] "I vitelloni" di Fellini erano
  a. bistecche romagnole.
  b. una squadra di rugby.
  c. vitelli molto alti.
  d. giovanotti scansafatiche.   <--

[2.23] Nel 1973, con l'austerity, la domenica era vietato
  a. dormire.
  b. mangiare le lasagne.
  c. girare in auto.   <--
  d. parlare della suocera.

[2.25] Diego Armando Maradona è
  a. un ballerino di tango.
  b. un vino argentino.
  c. un santo del calendario.
  d. un campione del Napoli.   <--

[2.26] Raffaella Carrà fece scandalo in TV mostrando
  a. il passaporto.
  b. l'ombelico.   <--
  c. la pagella.
  d. lo scontrino.

[2.27] Il "compromesso storico" era
  a. un matrimonio riparatore.
  b. una multa dimezzata.
  c. metà pizza a testa.
  d. un'idea di Berlinguer.   <--

[2.28] Bud Spencer e Terence Hill risolvono tutto
  a. col dialogo.
  b. in tribunale.
  c. con un mazzo di fiori.
  d. a sganassoni.   <--

[2.29] Alberto Sordi è famoso per
  a. i maccheroni.   <--
  b. il vigile.   <--
  c. il Marchese del Grillo.   <--
  d. tutte le precedenti.   <--

[2.30] La SIP è
  a. un sorso piccolo.
  b. il verso del pulcino.
  c. la società dei telefoni.   <--
  d. un insetto.

[2.31] "Quelli della notte" di Arbore era
  a. un programma di varietà.
  b. in onda molto tardi.
  c. pieno di matti.
  d. tutte le precedenti.   <--

[2.32] Nilla Pizzi è
  a. una pizza al taglio.
  b. un pizzo da signora.
  c. una cantante.   <--
  d. un budino alla vaniglia.

[2.34] Il commissario Cattani de "La piovra" era
  a. Michele Placido.   <--
  b. il tenente Colombo.
  c. un polipo.
  d. Topo Gigio.

[2.35] Per Fantozzi "La corazzata Kotiomkin" è
  a. un capolavoro.
  b. una cagata pazzesca.   <--
  c. troppo corta.
  d. una nave da crociera.

[2.38] Enzo Ferrari costruiva
  a. automobili rosse.   <--
  b. ferrovie.
  c. il mio cancello.
  d. ferri da stiro.

[2.41] Chi non è un telecronista sportivo?
  a. Nando Martellini
  b. Bruno Pizzul
  c. Moana Pozzi   <--
  d. Paolo Rosi

[2.42] Quale non è un vino?
  a. Barolo
  b. Idrolitina   <--
  c. Lambrusco
  d. Frascati

[2.44] Ne "Il bisbetico domato" Adriano Celentano pigia l'uva
  a. ballando.   <--
  b. col trattore.
  c. in smoking.
  d. per sbaglio.

[2.45] Il cocktail "Negroni" contiene
  a. latte.
  b. gin.   <--
  c. succo di pera.
  d. acqua santa.

[2.46] In "Bingo Bongo" Celentano fa
  a. l'uomo scimmia.   <--
  b. il ragioniere.
  c. tombola.
  d. il dentista di Tarzan.

[2.47] "O così o Pomì" era la pubblicità
  a. di un divano letto.
  b. della salsa di pomodoro.   <--
  c. di un divorzista.
  d. di un partito.

[2.49] Nel 1976 Adriano Panatta vinse
  a. il Roland Garros.   <--
  b. la lotteria di Merano.
  c. Canzonissima.
  d. un prosciutto.

[2.50] Mike Bongiorno salutava il pubblico gridando
  a. "Condoglianze!"
  b. "Al ladro!"
  c. "Conto, prego!"
  d. "Allegria!"   <--

[2.51] Chi ha un figlio con la testa di legno?
  a. Fred Flintstone
  b. il Mago Zurlì
  c. Geppetto   <--
  d. Don Camillo

[2.52] A quale politico si attribuisce "Il potere logora chi non ce l'ha"?
  a. Giulio Cesare
  b. Peppone
  c. Pulcinella
  d. Giulio Andreotti   <--

[3.1] A "Colpo grosso" i concorrenti perdevano
  a. la memoria.
  b. l'autobus.
  c. i vestiti.   <--
  d. la pazienza.

[3.3] Chi NON c'era nel film "Amici miei"?
  a. Ugo Tognazzi
  b. Philippe Noiret
  c. Gastone Moschin
  d. Heidi   <--

[3.4] Sanremo è famosa per
  a. le piste da sci.
  b. il Palio.
  c. il Festival e il casinò.   <--
  d. il silenzio.

[3.5] Nelle commedie sexy italiane prima o poi arriva
  a. il messaggio sociale.
  b. la scena della doccia.   <--
  c. un drago.
  d. l'Oscar.

[3.11] Cochi e
  a. Zucca.
  b. Fagioli.
  c. Baci.
  d. Renato.   <--

[3.16] Don Camillo litigava sempre con
  a. il campanile.
  b. Peppone.   <--
  c. il barbiere.
  d. il Po.

[3.22] Il mio attore preferito è
  a. Topo Gigio.
  b. mio cognato.
  c. il cane di "Lassie".
  d. non è in questa lista.   <--

[3.24] Quando in Italia è mezzogiorno, a Londra sono
  a. tutti al pub.
  b. le 11.   <--
  c. le 17, ora del tè.
  d. sotto l'ombrello.

[3.26] "Drive In" in TV si guardava per
  a. le automobili.
  b. i popcorn.
  c. la trama.
  d. le ragazze Fast Food.   <--

[3.28] Il "Tuca tuca" è
  a. un ballo.   <--
  b. un liquore.
  c. un pappagallo.
  d. una malattia venerea.

[3.29] Sandra Mondaini è
  a. una marca di biscotti.
  b. un traghetto per Olbia.
  c. la signora Vianello.   <--
  d. mia cugina.

[3.30] Chi era al volante ne "Il sorpasso"?
  a. Alvaro Vitali
  b. Tazio Nuvolari
  c. Lassie
  d. Vittorio Gassman   <--

[3.36] Nel 1987 Cicciolina fu eletta
  a. Miss Italia.
  b. in Parlamento.   <--
  c. capoclasse.
  d. Papa.

[3.37] Licio Gelli era legato
  a. allo Zecchino d'Oro.
  b. a una gelateria.
  c. al palo della luce.
  d. alla loggia P2.   <--

[3.40] Chi cantava nei night con l'aria da duro?
  a. Topo Gigio
  b. Fred Buscaglione   <--
  c. Pinocchio
  d. il Coro dell'Antoniano

[3.41] Quale Papa non è mai esistito?
  a. Giovanni Paolo I
  b. Pio XII
  c. Pippo I   <--
  d. Paolo VI

[3.43] Quale non è una squadra di calcio?
  a. Sampdoria
  b. Atalanta
  c. Carbonara   <--
  d. Cremonese

[3.45] Dopo "Carosello" i bambini
  a. bevevano il caffè.
  b. andavano a letto.   <--
  c. uscivano a cena.
  d. accendevano un sigaro.

[3.46] Silvio Berlusconi ha fondato
  a. Roma.
  b. Canale 5.   <--
  c. i Ricchi e Poveri.
  d. il Club di Topolino.

[3.47] Il primo a vincere Giro e Tour nello stesso anno fu
  a. Don Camillo.
  b. Enzo Ferrari.
  c. Fausto Coppi.   <--
  d. il mio postino.

[3.48] Il primo italiano campione del mondo dei pesi massimi fu
  a. Primo Carnera.   <--
  b. Secondo Carnera.
  c. Gino Bramieri.
  d. Little Tony.

[3.49] Ne "La dolce vita" Anita Ekberg fa il bagno
  a. in un catino.
  b. nella Fontana di Trevi.   <--
  c. a Ostia, col salvagente.
  d. solo il sabato.

[3.50] Rita Pavone cantava "Viva la"
  a. nonna.
  b. mutua.
  c. pappa col pomodoro.   <--
  d. dieta.

[4.1] Nel 1982 l'Italia vinse il Mondiale di
  a. briscola.
  b. calcio.   <--
  c. doppia fila.
  d. pennichella.

[4.4] Dopo il Mondiale dell'82 Paolo Rossi era per tutti
  a. Paolone.
  b. il Ragioniere.
  c. Pablito.   <--
  d. Rossana.

[4.5] Via Veneto si trova
  a. a Venezia.
  b. in Veneto, no?
  c. a Las Vegas.
  d. a Roma.   <--

[4.6] Negli anni '80 il gettone serviva per
  a. telefonare dalla cabina.   <--
  b. lavare il cane.
  c. entrare in chiesa.
  d. pagare il commercialista.

[4.8] Fare tredici voleva dire
  a. portare sfortuna.
  b. arrivare in ritardo.
  c. saper contare.
  d. vincere al Totocalcio.   <--

[4.9] Franco Franchi e
  a. Franco Franchini
  b. Giuseppe Garibaldi
  c. Louis Pasteur
  d. Ciccio Ingrassia   <--

[4.10] Chi non è un cantante?
  a. Claudio Villa
  b. Massimo Ranieri
  c. Mino Reitano
  d. Dino Zoff   <--

[4.11] Quale è analcolico?
  a. grappa
  b. sambuca
  c. chinotto   <--
  d. nocino

[4.12] Chi non era un politico?
  a. Aldo Moro
  b. Alcide De Gasperi
  c. Totò   <--
  d. Palmiro Togliatti

[4.13] Il vero nome di Little Tony è
  a. Big Tony.
  b. Elvis.
  c. Antonio Ciacci.   <--
  d. Piccolo Antonio.

[4.14] "Nel blu dipinto di blu" è cantata da
  a. un imbianchino.
  b. i Puffi.
  c. Domenico Modugno.   <--
  d. un pilota dell'Alitalia.

[4.16] Di che colore era il cavallo bianco di Napoleone?
  a. nero
  b. verde
  c. a pois
  d. bianco   <--

[4.17] I giochi del Commodore 64 in Italia si compravano spesso
  a. in edicola, su cassetta.   <--
  b. in farmacia.
  c. dal benzinaio.
  d. con la ricetta.

[4.18] Trentatré trentini entrarono a Trento, tutti e trentatré
  a. in taxi.
  b. in mutande.
  c. trotterellando.   <--
  d. senza biglietto.

[4.25] Venezia è piena di
  a. autostrade.
  b. piste da sci.
  c. cammelli.
  d. nessuna delle precedenti.   <--

[4.31] Gino Bartali correva
  a. dietro alle ragazze.
  b. in bicicletta.   <--
  c. i cento metri.
  d. a prendere il tram.

[4.35] Chi non porta la divisa?
  a. il carabiniere
  b. il bersagliere
  c. l'alpino
  d. il nudista   <--

[4.38] I Cugini di _____ cantavano "Anima mia".
  a. Campagna   <--
  b. Città
  c. Mia suocera
  d. Primo grado

[4.39] Secondo mia nonna porta sfortuna
  a. un cornetto rosso.
  b. un gatto nero.   <--
  c. un quadrifoglio.
  d. un marito ricco.

[4.40] Nella pubblicità, dove c'è Barilla c'è
  a. la fila.
  b. la suocera.
  c. casa.   <--
  d. il bicarbonato.

[4.42] Chi non è mai stato ministro?
  a. Giulio Andreotti
  b. Gigi Riva   <--
  c. Francesco Cossiga
  d. Arnaldo Forlani

[4.44] Il Mago Zurlì presentava
  a. il telegiornale.
  b. la Domenica Sportiva.
  c. le previsioni del tempo.
  d. lo Zecchino d'Oro.   <--

[4.48] John Belushi era uno dei
  a. Fratelli Bandiera.
  b. Fratelli Grimm.
  c. Fratelli Karamazov.
  d. Blues Brothers.   <--

[4.50] Corto Maltese è
  a. un cagnolino.
  b. un marinaio dei fumetti.   <--
  c. un caffè ristretto.
  d. un maltese basso.

[4.53] Chi era Pierino nei film degli anni '80?
  a. Marcello Mastroianni
  b. Rudolf Nureyev
  c. Vittorio De Sica
  d. Alvaro Vitali   <--
```
