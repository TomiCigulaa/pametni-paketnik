# Pametni paketnik 📦

### Navodila za namestitev

1.  **Konfiguracija okoljskih spremenljivk:**

    - V direktorijema `RAIN/frontend` in `RAIN/backend`, kopirajte `.env.example` v `.env`:
    - V `RAIN/backend/.env` nastavite `MONGO_ROOT_USER`, naključno `MONGO_ROOT_PASSWORD` in naključno `JWT_SECRET`. Skrivnosti hranite samo lokalno; `.env` je izključen iz Gita in Docker gradnje.
    - V `RAIN/frontend/.env` za lokalni zagon pustite `VITE_API_URL=http://localhost:3000`.

2.  **Zagon Docker kontejnerjev (backend, podatkovna baza, frontend, api za 2FA):**

    - Zaženite Docker Desktop oziroma Docker servis. Potrebujete Docker Compose in `curl`.
    - Model `ORV/model/face_embedding_model_dim128.keras` mora biti prisoten.
    - Pojdite v mapo RAIN
    - Zaženite:

      ```bash
      bash start.sh
      ```

    - Skripta izrecno naloži obe `.env` datoteki, zgradi vsebnike in počaka na HTTP odzive storitev. Prva gradnja lahko traja več minut.
    - Odprite http://localhost:8080. Backend je na http://localhost:3000, API za obraze na http://localhost:5000. MongoDB je lokalno na `127.0.0.1` na vratih `DB_MONGO_PORT` iz `backend/.env` (privzeto `27018`).

### Preverjanje in ustavitev

Iz mape `RAIN` uporabljajte iste okoljske datoteke tudi pri ročnih ukazih:

```bash
docker compose --env-file backend/.env --env-file frontend/.env ps
docker compose --env-file backend/.env --env-file frontend/.env logs --tail=100
docker compose --env-file backend/.env --env-file frontend/.env down
```

`down` ohrani podatke v Docker volumnih. MongoDB uporabi začetno uporabniško ime in geslo samo pri ustvarjanju prazne baze; sprememba `.env` ne spremeni prijave v že obstoječi bazi.

---

### Prijava v Android aplikacijo

- Prijava z geslom prebere `user.faceRegistered` iz strežniškega odgovora. Registriran obraz vodi neposredno na preverjanje, neregistriran na registracijo in nato preverjanje obraza.
- Gumb **Prijava z obrazom** uporabi uporabniško ime in fotografijo brez gesla. `POST /face/login` izda prijavni žeton šele po uspešni preveritvi obraza. Če obraz še ni registriran, je potrebna prijava z geslom.
- Odjava počisti lokalno sejo. Obstoječa registracija obraza ostane na strežniku.
- Preverjanje uporablja fotografijo in ne vključuje zaznavanja živosti osebe.
- Izolirani testi prijave: v backendu zaženite `npx jest __tests__/face-login.test.js --runInBand`. Odzivi prepoznave in baze so v teh testih nadomeščeni. Dejanski potek s kamero preverite na telefonu.

### Optimizacija poti med paketniki · UEA

Android aplikacija ima zavihek **Poti** z izbiro 126 naslovov Direct4.me, nastavitvami genetskega algoritma ter optimizacijo kilometrov ali časa. Končna krožna pot je prikazana po cestah z obema metrikama. Izračun in cestni odseki delujejo lokalno na telefonu.

[Navodila UEA, zagon in priprava oddaje](UEA/README.md) · [Rezultati preverjanja](UEA/TESTING.md) · [Primerjava parametrov](UEA/experiments/REPORT.md)
