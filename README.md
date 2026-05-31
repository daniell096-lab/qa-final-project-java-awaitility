# QA Final Project - Java + REST Assured + Awaitility

Proiect final de automatizare API pentru platforma **hapifyMe** (`https://test.hapifyme.com`).

## Tehnologii folosite

| Tehnologie | Rol |
|---|---|
| Java 11 | Limbajul de programare |
| Maven | Manager de dependente si build |
| REST Assured 5.3.0 | Trimitere cereri HTTP si validari API |
| TestNG 7.8.0 | Framework de rulare a testelor |
| Awaitility 4.2.0 | Asteptare inteligenta pentru procese asincrone |
| Jackson 2.15.2 | Serializare/deserializare JSON <-> POJO |

## Structura proiectului

```
src/test/java/com/hapifyme/api/
├── models/
│   ├── RegisterRequest.java      # POJO pentru cererea de inregistrare
│   └── UpdateProfileRequest.java # POJO pentru actualizarea profilului
├── utils/
│   ├── ApiPoller.java            # Polling asincron cu Awaitility
│   └── DataGenerator.java        # Generare date unice de test
└── tests/
    └── UserLifecycleTest.java    # Testul E2E principal (8 pasi)
```

## Fluxul de test (End-to-End)

```
Register (POST) 
    -> Awaitility: asteapta confirmation_token 
    -> Confirm Email (GET) 
    -> Login (POST) 
    -> Read Profile (GET) 
    -> Update Profile (PUT) 
    -> Delete (DELETE) 
    -> Negative Check (GET -> 401/404)
```

## Cum sa rulezi testele

### Prerequisite
- Java 11+
- Maven 3.6+

### Comanda
```bash
mvn test
```

### Sau cu testng.xml
```bash
mvn test -Dsurefire.suiteXmlFiles=testng.xml
```

## Criterii de evaluare acoperite (40p)

| Criteriu | Punctaj | Status |
|---|---|---|
| Configurare & Structura Maven | 5p | ✅ pom.xml cu toate dependentele, structura logica de pachete |
| POJO Mapping | 10p | ✅ RegisterRequest.java, UpdateProfileRequest.java |
| Flux CRUD Complet | 10p | ✅ Register -> Login -> Read -> Update -> Delete |
| Awaitility (Async) | 10p | ✅ ApiPoller.java cu untilAsserted, pollDelay, pollInterval |
| Validari (Asserts) | 5p | ✅ Status codes, campuri JSON, negative check |
