# Preverjanje izvedbe

## Jedro in viri

Gradle preverjanje `:tsp-core:check :tsp-tools:check` je uspešno. Zajema različne proračune, vključno s proračunom manjšim od populacije, elitizem, nespremenljivost vrnjenih poti, mejne verjetnosti, preklic, celoštevilsko zaokroževanje posameznih povezav, mesti z istimi koordinatami, asimetričen krog in zavračanje napačnih parametrov. Dodatno je preverjenih 10000 PMX potomcev. Vsaka pot je permutacija vseh mest in ima pravilen sklenjen seštevek.

Vseh pet priloženih TSPLIB instanc se uspešno prebere. Končanih je 150 predpisanih zagonov. Vsaka oddajna datoteka ima 30 končnih vrednosti. Ločen prikaz v evidence/live-tour.png je izrisan z istim Swing panelom, ki v interaktivnem načinu sprejema izboljšave med izvajanjem algoritma.

## Realni podatki

`python3 UEA/tools/verify_data.py` preveri vseh 126 naslovov in njihov vrstni red, obe matriki 126 × 126, ničelni diagonali, veljavnost vseh števil in vseh 31500 usmerjenih cestnih povezav. Uteži matrike se ujemajo z isto metriko cestne poti z največ 1,1 m oziroma s dovoljenega odstopanja zaradi številčne natančnosti API-ja. Druga prikazana metrika se izračuna na isti cestni poti.

Pri matriki razdalj je 7843 od 7875 parov različnih med smerema. Pri matriki časa jih je 7865. Tako je asimetričnost dejansko ohranjena in preizkušena.

Izvedenih je še 140 zagonov za primerjavo sedmih nastavitev pri obeh ciljih. Izvorne CSV datoteke in interpretacija so v experiments/.

## Android

Uspešni so gradnja debug APK, enotski testi aplikacije in instrumentirani testi na emulatorju Medium Phone z Androidom 16 (API 36). Obstoječi test aplikacijskega konteksta in novi test poti sta prestala preverjanje.

Novi test preveri začetno izbiro vseh lokacij, prazno izbiro, eno lokacijo, dva postanka, izračun vseh 126 postankov za oba cilja, veljavno permutacijo, prisotnost cestne geometrije in obeh metrik, ohranitev ViewModela in rezultata ob ponovnem ustvarjanju aktivnosti ter preklic. Zaslon za neposredni preizkus obstaja samo v debug gradnji. Produkcijska prijava ostaja obstoječa.

`verify_apk.py` dodatno odpre dejanski APK in preveri berljivost vseh 252 stisnjenih datotek cestnih odsekov. S tem je pokrita tudi pretvorba virov pri gradnji Androida.

Fizičnega telefona ni bilo priključenega. Kamera, prepoznava obraza in fizično odpiranje paketnika niso predmet novih instrumentiranih testov. Pri gradnji ostaja opozorilo obstoječe kombinacije AGP 8.7.1 in compileSdk 36.

## Oddajni paket

ZIP se preveri za poškodovane vnose, pet datotek rezultatov na vrhu arhiva ter odsotnost lokalnih konfiguracij in predpomnilnikov. Iz razpakirane kopije sta z JDK 17 prevedena jedro in izvajalnik. Testi jedra in vseh petih virov so uspešni tudi v tej kopiji.
