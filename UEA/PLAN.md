# Pametni paketnik · UEA, naloga 4

**Potrjeni prvotni načrt** · Ekipa DeltaForce, samostojni avtor Tomi Cigula. Izvedba in spremembe tehničnih odločitev so opisane v README.md in TESTING.md.

## Kaj bo uporabnik lahko naredil

V prijavljeni aplikaciji odpre zavihek **Poti**. Privzeto je izbranih vseh 126 naslovov. Izbere lahko podmnožico, cilj (kilometri ali čas vožnje) in parametre algoritma. Med iskanjem vidi napredek in izboljšave, po koncu pa oštevilčene postanke, povratni odsek, pot po cestah, kilometre in predvideni čas vožnje. Iskanje izvaja telefon. Priprava geografskih podatkov in obsežni šolski preizkusi potekajo na računalniku.

## Obseg po merilih naloge

| Sklop | Točke | Kako bo mogoče preveriti rezultat |
|---|---:|---|
| Evolucijski algoritem | 6 | Testi TSPLIB, veljavnosti poti, operatorjev, elitizma, semena in števila ovrednotenj |
| Testni problemi | 4 | Pet datotek po 30 rezultatov, skupaj 150 zagonov |
| Sprotni izris, dodatno | 2 | Pri vsakem novem najboljšem rezultatu se osveži prikaz poti |
| Realni problem | 5 | 126 naslovov, preverjene koordinate in dve usmerjeni matriki |
| Primerjava parametrov, dodatno | 2 | Ponovljivi poskusi in tabela rezultatov za oba cilja |
| Android | 6 | Izbira lokacij, parametri, izračun na telefonu in končna cestna pot z obema podatkoma |
| **Skupaj** | **25** | Oceno določi izvajalec predmeta |

## 1. Izhodišče in organizacija kode

- Pred prvim posegom ponovno preverim status, vejo, navodila in cilj za branje ter pisanje. Uporabim samo uporabnikov fork TomiCigulaa/pametni-paketnik. Preverim stanje njegovega main, posodobim ga le ob varnem premiku naprej in ustvarim vejo feature/uea-tsp. Lokalno mapo .idea/ pustim pri miru.
- Najprej zabeležim rezultat osnovne gradnje Androida, da ločim morebitne obstoječe težave. Na računalniku sta prisotna JDK 17 in Android SDK 36. Projekt PJ ima Gradle Wrapper 8.9, Kotlin, XML, ViewBinding, navigacijo s fragmenti in ciljno različico JVM 11.
- Predlagam modula PJ/tsp-core (Java, brez Androidovih odvisnosti) in PJ/tsp-tools (JVM, preizkusi in priprava podatkov). PJ/app uporablja isto jedro iz Kotlina. Razrede TSP, GA, RandomUtils in TSPTest iz priloženega arhiva ohranim in dopolnim. Vseh pet .tsp dam v src/main/resources orodja. Jedro omogoča tudi branje iz vhodnega toka in neposredno uporabo že pripravljene matrike.
- Za vsako fazo predvidim ločen, pregledan commit. Ob koncu preverim spremembe in cilj, nato po dogovorjenem postopku združim preverjeno vejo v uporabnikov main in jo pošljem na njegov GitHub. Oddaja v Arnes je ločen korak.

## 2. Branje TSPLIB in vrednotenje poti

- Preberem NAME, TYPE, DIMENSION, EDGE_WEIGHT_TYPE, EDGE_WEIGHT_FORMAT in ustrezne podatkovne razdelke. Upoštevam presledke okoli dvopičja, več komentarjev, različne konce vrstic in pravilen konec datoteke tudi brez oznake EOF pri pr1002.
- Pri EXPLICIT/FULL_MATRIX zahtevam d × d uteži, urejenih po vrsticah. V bays29 je 841 uteži. Koordinate iz DISPLAY_DATA_SECTION uporabim samo za izris. Pri EUC_2D preberem NODE_COORD_SECTION in vsako evklidsko razdaljo zaokrožim po TSPLIB z floor(razdalja + 0,5). Za večje poskuse uteži izračunam vnaprej.
- Zunanje ID-je preslikam v indekse. V a280 sta mesti 171 in 172 na koordinatah (80, 25) in morata ostati ločeni. Manjkajoče ali podvojene ID-je, nepopolne matrike in neveljavne uteži javim z razumljivo napako.
- Začetek je indeks 0. Naključno premešam preostalih d − 1 mest. Seštejem odhod, vse vmesne odseke in vrnitev. Pri podmnožici ohranim preslikavo v izvorne ID-je. Prva izbrana lokacija po vrstnem redu seznama bo privzeti začetek. Krožno pot lahko zavrtim brez obračanja smeri.
- Testi pokrijejo znane rezultate na majhnih primerih, različno ceno kroga v nasprotnih smereh, zaokroževanje posameznih povezav, vsa vhodna mesta natanko enkrat ter vse priložene datoteke.

## 3. Genetski algoritem

1. S priloženim RandomUtils generiram permutacije in ovrednotim začetno populacijo. Shranim kopijo najboljše rešitve.
2. V novo generacijo prenesem zaščiteno kopijo najboljšega posameznika. Pri izbiri staršev izvedem turnir dveh različnih kandidatov in izberem boljšega. Omejim ponovno izbiranje ob enakih poteh, da se postopek ne zatakne.
3. S predpisano verjetnostjo izvedem PMX z dvema rezoma in preslikavo konfliktov. Sicer kopiram starša. Pri mutaciji zamenjam dve različni mesti. Staršev in elite nikoli ne spreminjam na mestu.
4. Štejem dejanske izračune kriterija, vključno z začetno populacijo. Tudi pri zadnji nepopolni generaciji ostanem znotraj maxFes. Pri dveh lokacijah je smiseln neposreden izračun edinega kroga.
5. Ob vsaki izboljšavi pošljem nespremenljiv posnetek najboljše poti prikazu. Testiram veljavnost potomcev, ohranitev elite, ponovljivost, mejni verjetnosti 0 in 1, napredek in prekinitev.

## 4. Merjenje in sprotni izris

Za vsako instanco izvedem 30 ponovitev s populacijo 100, verjetnostjo PMX 0,8 in mutacije 0,1. Velikost d vključuje začetno mesto.

| Instanca | Vrsta | maxFes za en zagon |
|---|---|---:|
| bays29 | EXPLICIT / FULL_MATRIX | 29 000 |
| eil101 | EUC_2D | 101 000 |
| a280 | EUC_2D | 280 000 |
| pr1002 | EUC_2D | 1 002 000 |
| dca1389 | EUC_2D | 1 389 000 |

- Skupna zgornja meja je 84 030 000 ovrednotenj. Pred celotnim preizkusom izmerim hitrost na veliki instanci in preverim porabo pomnilnika. PMX naj uporablja tabelo preslikav, da se izognemo večkratnemu iskanju po celotni poti.
- Predlog za seme je 123 na začetku serije 30 ponovitev za posamezno instanco. Generator se med ponovitvami nadaljuje, da ne dobimo 30 kopij istega zagona. Ponovitev serije mora dati enake rezultate. Pri običajnem zagonu po testiranju ob začetku pokličem setSeedFromTime() in zabeležim seme.
- Namizni prikaz bo ob izboljšavah izrisal mesta in sklenjeno pot ter pokazal vrednost in število ovrednotenj. Pri množičnem merjenju ga bo mogoče izklopiti. Na telefonu bo med iskanjem mogoč poenostavljen predogled. Končni zemljevid je vedno cestni.
- V results/ bo pet datotek oblike <ImeEkipe>_bays29.txt z imenom brez šumnikov. Vsaka vsebuje natanko 30 veljavnih števil, eno na vrstico, z decimalno piko pri neceloštevilskih vrednostih. Brez glav, komentarjev, časov ali dodatnih statistik. Oblika sledi tretji vaji, število vrstic četrti.

## 5. Realni problem in cestni podatki

- Iz treh strani seznama (45 + 40 + 41) pripravim 126 zapisov s stabilnimi ID-ji, krajem, naslovom, pošto, opisom in koordinatami. Vsak naslov je en postanek, tudi če je tam več paketnikov. Krajev z več naslovi ne združim.
- Za geokodiranje predlagam [Geoapify](https://apidocs.geoapify.com/docs/geocoding/forward-geocoding/) z lokalno nastavitvijo ključa. Preverim državo, hišno številko, ulico, kraj, nenavadna ujemanja in podvojene koordinate. Dvoumne zadetke razrešim pred izdelavo matrik. Ključa ne vključim v aplikacijo, Git, dnevnike ali ZIP.
- Za matriki predlagam lokalni [OSRM Table API](https://project-osrm.org/docs/v5.24.0/api/#table-service) s cestnimi podatki Slovenije. Po blokih pridobim vseh 15 750 usmerjenih povezav med različnimi naslovi. Diagonala je nič. Shranim ločeni datoteki FULL_MATRIX za metre in sekunde, obe 126 × 126, z enakim zaporedjem ID-jev. Manjkajoče povezave obravnavam kot napake. Preverim popolnost, smeri in izbrane povezave primerjam s potekom vožnje.
- Privzeti OSRM vrne razdaljo po časovno ugodni poti. Zato predlagam ločena [avtomobilska profila](https://github.com/Project-OSRM/osrm-backend/blob/master/profiles/car.lua) za razdaljo in čas. Za vsak cilj preverim ujemanje matrike in poti. Drugo prikazano metriko določim po dejansko prikazanih odsekih istega profila.
- Podatke za iskanje pripravim vnaprej. Za končno geometrijo predlagam [OSRM Route API](https://project-osrm.org/docs/v5.24.0/api/#route-service) na računalniku, dostopnem telefonu, s predpomnjenjem odsekov. Upoštevam vrstni red GA in vrnitev na začetek. Ob nedosegljivi storitvi ohranim izračun in ponudim ponoven prenos. Za svež izris je potrebna dosegljiva storitev in kartografska podlaga.
- Pred vključitvijo podatkov preverim pogoje njihove uporabe, navedbo virov in možnost hranjenja. Dodam navodila za ponovitev priprave podatkov. Plačljivih klicev ali naročnin ne vključim brez dogovora.

## 6. Primerjava nastavitev na realnem problemu

Predlagam po 10 ponovitev vsake vrstice za oba cilja na vseh naslovih. Uporabim isti seznam semen in enako mejo 126 000 ovrednotenj na zagon. V vsaki različici spremenim en parameter glede na osnovno nastavitev.

| Različica | Populacija | PMX | Mutacija |
|---|---:|---:|---:|
| Osnovna | 100 | 0,8 | 0,1 |
| Manjša populacija | 50 | 0,8 | 0,1 |
| Večja populacija | 200 | 0,8 | 0,1 |
| Redkejše križanje | 100 | 0,6 | 0,1 |
| Pogostejše križanje | 100 | 0,95 | 0,1 |
| Redkejša mutacija | 100 | 0,8 | 0,05 |
| Pogostejša mutacija | 100 | 0,8 | 0,2 |

Poročam o najboljši vrednosti, povprečju, razpršenosti in času izvajanja. Za vsak cilj posebej utemeljim priporočene nastavitve. Prikažem najboljšo najdeno rešitev brez trditve o dokazanem globalnem optimumu.

## 7. Android in prevzemni preizkus

- Kot peti zavihek dodam **Poti**. RecyclerView ima kljukice, mesto in naslov, iskanje, izberi vse, počisti in števec. Na začetku so označene vse lokacije. Za manj kot dve lokaciji pojasnim omejitev.
- Uporabnik nastavlja populacijo, verjetnosti križanja in mutacije, maxFes ter cilj. Preverim dovoljene vrednosti. ViewModel in korutine skrbijo za delo v ozadju, napredek, preklic in ohranitev stanja ob zasuku zaslona.
- Po koncu se odpre zemljevid, predvidoma MapLibre. Prikažem oštevilčene postanke, začetek in cilj, pot po cestah, oba seštevka in poudarjen izbrani kriterij. Prilagodim povečavo celotnemu krogu.
- Preverim 0, 1, 2, nekaj in vseh 126 lokacij, več naslovov istega kraja, oba cilja, neveljavne parametre, prekinitev, zasuk, nedosegljiv strežnik in ponovitev. Primerjam izpis s seštevkom odsekov ter preverim obstoječo prijavo, navigacijo in odpiranje paketnika.
- Izvedem teste JVM in gradnjo debug APK. Preizkus na emulatorju ali telefonu evidentiram posebej. Pri zagovoru pokažem najprej majhen preverljiv krog in nato vse lokacije.

## 8. Oddaja in odprta odločitev

Pripravim en ZIP z vso potrebno kodo, gradnjo, podatki za ponovitev, navodili v slovenščini, primerjavo in mapo results/. Izločim skrivnosti, lokalne nastavitve, predpomnilnike in odvečne gradbene datoteke. V ločeni začasni mapi preverim razpakiranje, gradnjo in vse rezultate.

Potrjeno ime ekipe je DeltaForce. Projekt izvaja Tomi Cigula samostojno. Končna izvedba uporablja lokalno geokodiranje GURS/OSM in v aplikacijo vgrajene cestne odseke. Stanje preverjanja je v TESTING.md.
