# DeltaForce · Pametni paketnik · UEA

Avtor projekta je Tomi Cigula. Projekt izvaja samostojno pod imenom skupine DeltaForce.

## Zagon Android aplikacije

V Android Studiu odprite mapo `PJ`, uporabite JDK 17 in Android SDK 36 ter zaženite modul `app`. Obstoječa prijava in strežnik ostaneta del aplikacije. Po prijavi izberite peti zavihek **Poti**.

Privzeto je označenih vseh 126 naslovov. Najkrajšo ali najhitrejšo pot izberete neposredno nad seznamom lokacij. Gumb **Napredne nastavitve** odpre iskanje po kraju ali naslovu in parametre algoritma; z istim gumbom razdelek zaprete. Izberite vsaj dve lokaciji in pritisnite **Izračunaj pot**. Prva izbrana lokacija po vrstnem redu seznama je začetek. Pot se vrne na začetek in vsako izbrano lokacijo obišče enkrat. Več paketnikov na istem naslovu predstavlja en postanek.

Iskanje poteka na telefonu in ga lahko prekinete. Sivi predogled prikazuje trenutni vrstni red. Modra končna pot sledi cestam. Izpisana sta dolžina in ocenjeni čas vožnje iste poti. Čas ne vključuje postankov ali sprotnih prometnih razmer. Iskanje in cestna geometrija sta na voljo brez omrežja, zemljevid v ozadju uporablja spletne ploščice OpenStreetMap.

Parametri dovoljujejo populacijo 2–10000, verjetnosti 0–1 in največ 10000000 ovrednotenj. Večje vrednosti lahko podaljšajo iskanje. Po zasuku zaslona ostanejo izbrane lokacije, parametri in rezultat ohranjeni v ViewModelu. Običajen zagon nastavi seme iz časa in ga prikaže ob rezultatu.

## Zagon iz terminala

Ukaze izvajajte iz mape `PJ`.

```bash
./gradlew :tsp-core:check :tsp-tools:check
./gradlew :app:assembleDebug
./gradlew :app:connectedDebugAndroidTest
./gradlew :tsp-tools:run --args='benchmark ../../UEA/results'
./gradlew :tsp-tools:live -Pinstance=eil101.tsp
./gradlew :tsp-tools:experiments
```

Za Android teste potrebujete zagnan emulator ali priključen telefon. Izolirani zaslon za preizkuse je v izvornem sklopu `debug` in ni del izdaje `release`. Sprotni namizni izris potrebuje grafično okolje. Zaprtje okna ustavi iskanje.

## Algoritem

Jedro v `PJ/tsp-core` je v Javi in nima Androidovih odvisnosti. Android in namizna orodja uporabljajo isti razred GA. Za naključje se povsod uporablja priloženi `RandomUtils`. Posameznik vsebuje permutacijo indeksov mest, pri čemer ostaja indeks 0 na prvem mestu. Začetna populacija nastane z naključnim premešanjem ostalih mest.

Turnir izbere boljšega od dveh različnih kandidatov. PMX prenese izbran segment ter s preslikavo odpravi konflikte v preostanku poti. Swap mutacija zamenja dve mesti. Elitizem prenese kopijo najboljše rešitve brez mutacije. Fitness je vsota vseh usmerjenih povezav, vključno z vrnitvijo na začetek. Manjša vrednost je boljša. MaxFes vključuje začetno populacijo in vsako dejansko ovrednotenje potomca. Zadnja generacija se po potrebi zaključi predčasno.

Parser podpira `EXPLICIT/FULL_MATRIX` in `EUC_2D`. EUC_2D zaokroži vsako povezavo z `floor(sqrt(dx² + dy²) + 0.5)`. Različni mesti z enakimi koordinatami ostaneta različni. Datoteka se lahko pravilno konča tudi brez oznake EOF, kar velja za priloženi pr1002. Podatki za izris bays29 ne nadomestijo njegove matrike razdalj.

## Meritve

Mapa `results` vsebuje pet datotek z natanko 30 rezultati. Parametri so populacija 100, PMX 0,8, mutacija 0,1 in maxFes 1000 × d. Na začetku vsake serije je seme 123. Med 30 ponovitvami se generator nadaljuje. Ponovni zagon celotne serije vrne iste rezultate. Rezultati predstavljajo najboljše najdene rešitve, globalni optimum ni zagotovljen.

Primerjava realnega problema v `experiments/REPORT.md` uporablja sedem nastavitev, deset ponovitev za vsak cilj, semena 123–132 in enak proračun 126000 ovrednotenj. CSV datoteke vsebujejo surove rezultate in čase, JSON pa najboljši vrstni red indeksov lokacij.

## Ponovitev priprave podatkov

Celoten postopek je na voljo z `bash UEA/tools/reproduce_data.sh`. Podrobnosti posameznih korakov so spodaj.

Priloženi naslovi v `data/locations-source.json` izvirata iz seznama Direct4.me, skupaj 126 vrstic. Za ponovno geokodiranje uporabljamo lokalni HTTP API nad javnim registrom GURS in dopolnilnim naslovnim indeksom OpenStreetMap. Ta nadomešča prvotno predlagani Geoapify in ne potrebuje ključa. V `data` hranimo končne koordinate in podatke za sledljivost.

```bash
python3 -m venv UEA/local/python
UEA/local/python/bin/pip install -r UEA/tools/requirements.txt
curl -fL https://download.geofabrik.de/europe/slovenia-latest.osm.pbf -o UEA/local/slovenia.osm.pbf
UEA/local/python/bin/python UEA/tools/extract_addresses.py UEA/local/slovenia.osm.pbf UEA/local/addresses.json
UEA/local/python/bin/python UEA/tools/geocoder.py UEA/local/addresses.json
```

API OSM posluša na `127.0.0.1:8091`. Za glavni GURS indeks prenesite javne datoteke NASLOVI_HS.csv, ULICE.csv in NASELJA.csv iz https://github.com/stefanb/gurs-rpe v `local/gurs-addresses.csv`, `local/gurs-streets.csv` in `local/gurs-settlements.csv`. Zaženite `python3 UEA/tools/import_gurs.py` in `UEA/local/python/bin/python UEA/tools/geocoder.py UEA/local/gurs-index.json --port 8092`. V drugem terminalu zaženite `GEOCODER_URL=http://127.0.0.1:8092 python3 UEA/tools/geocode_locations.py`, nato `python3 UEA/tools/approve_geocoding.py`. Rezultati in kandidati so v `local/geocoding-review.json`. Nejasne zadetke je treba preveriti pred zamenjavo končne datoteke `data/locations.json`. Izvorni poštni stolpec pomeni izročilno pošto in se lahko razlikuje od poštne številke naslova v OSM.

Za cestni matriki in geometrijo potrebujete Docker.

```bash
bash UEA/tools/prepare_osrm.sh
docker compose -f UEA/compose.yaml up -d
python3 UEA/tools/build_routes.py
python3 UEA/tools/verify_data.py
docker compose -f UEA/compose.yaml down
```

Profil distance uporablja dolžino, duration pa čas. Vsak profil posebej obravnava obe smeri povezav. Dve matriki FULL_MATRIX imata enak vrstni red lokacij. Za vsako od 31500 usmerjenih poti hranimo obe metriki in cestno geometrijo. Podatki za Android so stisnjeni in razdeljeni po začetni lokaciji, da aplikacija ne nalaga celotnega omrežja v pomnilnik.

Ponovitev z novejšim izvlečkom OSM lahko vrne drugačne rezultate. Izvleček je omejen na Slovenijo z robom, zato poti niso optimizirane po celotnem evropskem cestnem omrežju. Lokalne velike datoteke niso vključene v Git ali ZIP.

## Oddaja in zagovor

```bash
python3 UEA/tools/package_submission.py
```

Nastane `UEA/dist/DeltaForce_UEA.zip`, ki vsebuje kodo, vire, gradnjo in mapo `results` na vrhu arhiva. Gradnja APK uporablja običajne lokalne nastavitve Android SDK. ZIP ne vsebuje API-ključev, lokalnih nastavitev, gradbenih predpomnilnikov ali obsežnih OSM datotek.

Na zagovoru pokažite teste jedra, 30 rezultatov za vsako instanco, sprotni prikaz, dve usmerjeni matriki, primerjavo parametrov ter Android pot za dve lokaciji in vseh 126. Pojasnite PMX, zaščito elite, števec ovrednotenj, razliko med razdaljo in časom ter pomen vračanja na začetek.

## Viri in licence

- Navodila predmeta in začetni razredi iz uporabnikovega TSP.zip.
- Lokacije iz uporabnikovega seznama Direct4.me.
- [OpenStreetMap contributors](https://www.openstreetmap.org/copyright), podatki pod ODbL 1.0.
- [GURS register naslovov](https://github.com/stefanb/gurs-rpe), javni podatki Geodetske uprave Republike Slovenije pod CC BY 4.0.
- [Geofabrik Slovenija](https://download.geofabrik.de/europe/slovenia.html), izvleček naslovov in cest.
- [OSRM API](https://project-osrm.org/docs/v5.24.0/api/), lokalni Table in Route API.
- [MapLibre Android](https://maplibre.org/maplibre-native/android/examples/), SDK pod BSD-2-Clause.
- [Politika ploščic OpenStreetMap](https://operations.osmfoundation.org/policies/tiles/), interaktivni prikaz brez množičnega prenosa.

Podatkovni izdelki iz OSM ohranijo navedbo vira in licenco ODbL. Izvorna koda ohranja obstoječa pravila projekta.

Dodatna poročila so v [TESTING.md](TESTING.md), [BENCHMARKS.md](BENCHMARKS.md) in [experiments/INTERPRETATION.md](experiments/INTERPRETATION.md).
