# Ajopäiväkirja – Euro Truck Simulator

Web-sovellus, johon kuljettaja lisää omat autonsa ja kirjaa ajamansa keikat (reitti, rahti, auto, matka, polttoaine, tulot, vauriot)
sekä näkee kulutuksen, tuoton ja tuottavimman reitin. Autolle tallennetaan omat tiedot: nimi, merkki, malli, rekisteri,
hevosvoimat, tankin koko, mittarilukema, ostohinta, väri ja muistiinpanot. Jokaiselle autolle lasketaan omat tilastot. Spring Boot 3, Java 17, Thymeleaf, Spring Security, JPA.

## Käynnistys (kehitys, H2-muistitietokanta)

```bash
mvn spring-boot:run
```

Avaa http://localhost:8080. Demotunnukset: `kuski` / `salasana123` (luodaan vain `dev`-profiilissa).
Testit: `mvn test`

## Projektin luominen Spring Initializrilla

Tehtävänannon mukaan projekti aloitetaan https://start.spring.io -palvelusta:

- Project: Maven, Language: Java 17, Spring Boot 3.3.x
- Group `fi.example`, Artifact `ajopaivakirja`
- Dependencies: Spring Web, Thymeleaf, Spring Data JPA, Spring Security, Validation,
  Spring Boot Actuator, H2 Database, PostgreSQL Driver

Pura generoitu projekti ja kopioi tämän projektin `src/`-kansio, `pom.xml`, `Dockerfile` ja
`docker-compose.yml` sen päälle. Lisää myös `thymeleaf-extras-springsecurity6` ja `spring-security-test`
(test-scope), jos pom.xml:ää ei kopioida sellaisenaan.

## Pakettirakenne

```
fi.example.ajopaivakirja
├── model        JPA-entiteetit (AppUser, Truck, Trip)
├── repository   Spring Data -rajapinnat
├── service      Liiketoimintalogiikka (TripService, TruckService, StatsService, CsvExportService, AppUserService)
├── controller   Selainsivut (MVC) ja REST-rajapinta
├── security     Spring Security -asetukset
├── dto          Lomake- ja tilasto-oliot (TripForm, TruckForm, RegisterForm, TripStats, ChartBar)
├── config       Kehitysdatan lataus
└── exception    Omat poikkeukset
```

## Arvosanan 5 vaatimukset

| Vaatimus | Toteutus |
|---|---|
| Laaja sisältö | Rekisteröinti, kirjautuminen, autojen ja keikkojen CRUD, auton valinta keikalle, tilastot, CSV-vienti, REST-rajapinta |
| Kirjautuminen | Spring Security, lomakekirjautuminen, BCrypt-salasanat, käyttäjä näkee vain omat keikkansa |
| PostgreSQL | `prod`-profiili (`application-prod.properties`), H2 kehityksessä ja testeissä |
| RESTful-palvelu | `/api/trips` ja `/api/trucks` (GET, POST, PUT, DELETE) sekä `/api/stats`, HTTP Basic -tunnistautuminen |
| Omat toiminnot | Tilastolaskenta ja tulos-kaavio (`StatsService`), autokohtaiset tilastot, CSV-vienti (`CsvExportService`) |
| Luennoilla käymättömiä | Bean Validation, Actuator (health), Spring-profiilit, ympäristömuuttujakonfiguraatio, Docker, MockMvc + Spring Security Test |
| Kommentoitu koodi | Suomenkieliset kommentit |
| Testit | `StatsServiceTest`, `CsvExportServiceTest`, `TripRepositoryTest`, `TripRestControllerTest`, `TruckRestControllerTest`, `WebPagesTest` |
| GitHub | Katso alla |
| Julkaisu | Katso alla |

## REST-rajapinta

```bash
curl -u kuski:salasana123 http://localhost:8080/api/trips
curl -u kuski:salasana123 http://localhost:8080/api/trucks
curl -u kuski:salasana123 http://localhost:8080/api/stats
curl -u kuski:salasana123 -X POST http://localhost:8080/api/trips \
  -H "Content-Type: application/json" \
  -d '{"tripDate":"2026-12-01","startCity":"Berliini","endCity":"Varsova","cargo":"Koneet","truckId":1,"distanceKm":575,"fuelLiters":190.5,"income":4200,"fuelCost":310,"damagePercent":2}'
```

## Ajo PostgreSQL:llä paikallisesti

```bash
docker compose up --build
```

## Julkaisu internetiin

Sovellus pakataan Dockerfilellä, joten sen voi julkaista esim. Renderissä, Railwayssä, Fly.iossa tai omalla VPS-palvelimella.
Tarvittavat ympäristömuuttujat:

```
SPRING_PROFILES_ACTIVE=prod
DB_URL=jdbc:postgresql://<host>:5432/<kanta>
DB_USER=<käyttäjä>
DB_PASSWORD=<salasana>
PORT=8080          (jos palvelu ei aseta sitä itse)
```

Huom: palvelun antama PostgreSQL-osoite on usein muotoa `postgres://...`. Muuta se JDBC-muotoon `jdbc:postgresql://...`.
Prod-profiilissa sessioeväste vaatii HTTPS:n, jonka pilvipalvelut tarjoavat oletuksena.

## GitHubiin

```bash
git init
git add .
git commit -m "Ajopäiväkirja"
git branch -M main
git remote add origin https://github.com/<kayttaja>/ajopaivakirja.git
git push -u origin main
```
