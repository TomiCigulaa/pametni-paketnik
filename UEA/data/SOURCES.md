# Sledljivost podatkov

Seznam naslovov vsebuje 126 lokacij iz uporabnikove datoteke Direct4me-seznam lokacij.pdf. Izvorni seznam ostaja v locations-source.json. Identifikatorji so zaporedni in sledijo vrsticam na treh straneh.

Naslovni indeks in cestno omrežje izvirata iz izvlečka OpenStreetMap za Slovenijo, prenesenega z Geofabrika 29. decembra 2026. SHA-256 prenesene datoteke je v osm-source.sha256. Isti izvleček se uporablja za obe smeri in oba profila.

OSRM 5.27.1 uporablja avtomobilski profil z weight_name distance oziroma duration. Vse matrike in geometrije so pridobljene prek njegovih lokalnih HTTP API-jev. Cestne geometrije so poenostavljene polilinije OSRM, metriki pa izvirata iz celotne cestne poti. V metrih in sekundah ostanejo izvorne decimalne vrednosti API-ja.

© OpenStreetMap contributors. Podatki in izpeljane podatkovne zbirke so na voljo pod Open Database License (ODbL) 1.0, https://opendatacommons.org/licenses/odbl/1-0/ . Podatki ne zagotavljajo trenutne prisotnosti paketnika ali odprtosti posamezne ceste.

Naslovne koordinate za 125 lokacij so pridobljene iz lokalnega API-ja nad javnim registrom GURS, objavljenim v https://github.com/stefanb/gurs-rpe . Preneseni so NASLOVI_HS.csv, ULICE.csv in NASELJA.csv. Vir je Geodetska uprava Republike Slovenije, CC BY 4.0. SHA-256 datotek je v gurs-source.sha256. Koordinate WGS84 so že v stolpcih X/Y. Za Industrijsko cesto 9 v Novi Gorici je uporabljen lokalni indeks OSM, ker zadetka v prenesenem GURS ni bilo. V geocoding-overrides.json so razlogi za pet ročno pregledanih preslikav. Izvorni poštni naslovi ostajajo nespremenjeni.
