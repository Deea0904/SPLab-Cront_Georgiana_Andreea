PROIECT: TriageTestLab - Manager de teste pentru triaj medical
====================================================================================

1. IDEEA PROIECTULUI
--------------------
O aplicatie web cu API RESTful pentru organizarea si evaluarea unor teste de
triaj medical. Testele sunt stocate sub forma unui arbore: o suita de teste
contine scenarii, iar fiecare scenariu contine cazuri de test. Un caz de test
retine descrierea unui pacient fictiv, nivelul corect de triaj, raspunsul unui
model LLM (introdus manual) si un scor.

Utilizatorul poate adauga noduri, poate vizualiza tot arborele si poate obtine
rezumate (scor mediu, acuratete) pentru orice nod.

Legatura cu lucrarea de licenta (LLM pentru triaj medical): aplicatia poate fi
folosita pentru a pastra si compara rezultatele modelului. Aplicatia NU este
conectata la un LLM; raspunsul modelului se introduce manual (copiat dintr-un
chat sau inventat pentru demo). Se folosesc exclusiv date fictive despre pacienti.

2. MODELUL DE DATE (arbore)
---------------------------
TestSuite -> Scenario -> TestCase -> [ Descriere pacient, Nivel triaj asteptat, Raspuns LLM, Scor ]

  TestSuite : id, name, description
  Scenario  : id, suite_id, name (ex. "Durere in piept", "Traumatisme usoare")
  TestCase  : id, scenario_id,
              patient_description  (text, pacient fictiv),
              expected_level       (1-5, nivelul corect de triaj),
              llm_output           (text, raspunsul modelului, introdus manual),
              llm_level            (1-5, nivelul dat de model),
              score                (0-10)

3. FUNCTIONALITATI
------------------
  <add>     - creare suita de teste, adaugare scenarii intr-o suita,
              adaugare cazuri de test intr-un scenariu
  <view>    - vizualizarea arborelui complet (suita -> scenarii -> cazuri) sau a
              unui singur nod, impreuna cu copiii lui
  <summary> - agregari pentru orice nod (scenariu, suita):
                * numarul de scenarii / cazuri de test
                * scorul mediu
                * acuratetea = procentul cazurilor in care llm_level == expected_level
                * cel mai bun si cel mai slab scenariu (dupa scorul mediu) pentru o suita

4. API REST (Spring Boot)
-------------------------
  POST /api/suites                        creare suita
  GET  /api/suites                        lista suitelor
  GET  /api/suites/{id}/tree              (view) arborele unei suite
  GET  /api/suites/{id}/summary           (summary) rezumat suita
  POST /api/suites/{id}/scenarios         adaugare scenariu
  GET  /api/scenarios/{id}/tree           (view) arborele unui scenariu
  GET  /api/scenarios/{id}/summary        (summary) rezumat scenariu
  POST /api/scenarios/{id}/cases          adaugare caz de test
  GET  /api/cases/{id}                    detalii caz de test

  Validari: nivelurile in [1, 5], scorul in [0, 10], numele nenule.
  Erori: 404 pentru noduri inexistente, 400 pentru date invalide.

5. TEHNOLOGII
-------------
  - Java 21, Spring Boot (Web, Data JPA, Validation), Maven
  - Baza de date: PostgreSQL in cloud (Supabase); H2 in memorie doar pentru teste
  - Testare: JUnit 5, Mockito, MockMvc
  - Straturi: Controller -> Service -> Repository, DTO-uri pentru arbore si rezumat
  - Design patterns: Composite + Visitor (arbore, view, summary), Command (add)
  - Interfata web (minimala): o singura pagina HTML + JavaScript simplu, servita
    de Spring Boot; afiseaza arborele, formulare mici de adaugare si un buton Summary

6. RULARE
---------
  1. Setati variabilele de mediu pentru baza de date (vezi sectiunea 8).
  2. Din folderul Proj:   .\mvnw.cmd spring-boot:run
     sau din IntelliJ:    Run pe ProjApplication
  3. Interfata web:       http://localhost:8081/
     API:                 http://localhost:8081/api/suites

  Exemple de cereri (PowerShell):
    Invoke-RestMethod -Method Post -Uri http://localhost:8081/api/suites `
      -ContentType "application/json" `
      -Body '{"name":"Teste durere","description":"Suita demo"}'

    Invoke-RestMethod -Method Post -Uri http://localhost:8081/api/suites/1/scenarios `
      -ContentType "application/json" -Body '{"name":"Durere in piept"}'

    Invoke-RestMethod -Method Post -Uri http://localhost:8081/api/scenarios/1/cases `
      -ContentType "application/json" `
      -Body '{"patientDescription":"Barbat, 60 ani, durere in piept","expectedLevel":1,"llmOutput":"Nivel 2","llmLevel":2,"score":5}'

    Invoke-RestMethod http://localhost:8081/api/suites/1/tree | ConvertTo-Json -Depth 10
    Invoke-RestMethod http://localhost:8081/api/suites/1/summary

7. FLUX GIT (cate un branch per functionalitate)
---------------------------------------------------------------------
  main
   |- feature/proj-setup              (schelet Spring Boot, configurare H2, README)
   |- feature/proj-domain-model       (entitati + repository-uri)
   |- feature/proj-add-nodes          (endpoint-uri <add>)
   |- feature/proj-view-tree          (endpoint-uri <view>)
   |- feature/proj-ignore-db          (fisierele bazei de date scoase din git)
   |- feature/proj-summary            (agregari pentru <summary>)
   |- feature/proj-web-ui             (interfata web simpla)
   |- feature/proj-docs               (documentatie)
   |- feature/proj-regression-tests   (teste de non-regresie, inainte de refactorizare)
   |- feature/proj-unit-tests         (teste unitare si de validare)
   |- feature/proj-remote-db          (baza de date mutata in cloud)

8. BAZA DE DATE IN CLOUD
------------------------
Baza de date ruleaza pe alta masina: PostgreSQL 17 in cloud (Supabase,
regiunea eu-west-1), conectare prin Session pooler.

Datele de conectare NU sunt in git. Aplicatia le citeste din variabile de mediu:
  DB_URL       jdbc:postgresql://<host>:5432/postgres?sslmode=require
  DB_USERNAME  utilizatorul bazei de date
  DB_PASSWORD  parola bazei de date
In IntelliJ: Run > Edit Configurations > ProjApplication > Environment variables.

Tabelele (test_suite, scenario, test_case) sunt create automat de Hibernate
(ddl-auto=update). Pe tabele este activat Row Level Security, deci nu pot fi
accesate prin API-ul public Supabase, doar prin aplicatie.

9. TESTARE AUTOMATA
-------------------
Framework: JUnit 5 (+ Mockito, MockMvc).
Rulare: .\mvnw.cmd test (din folderul Proj) sau din IntelliJ (Run 'All Tests').
Testele folosesc H2 in memorie (src/test/resources/application.properties),
deci nu au nevoie de conexiune la baza din cloud si nu modifica datele reale.

  - Teste de non-regresie (TreeApiRegressionTest, 6 teste): scrise inainte de
    mutarea bazei de date; verifica tot fluxul add -> view -> summary prin API.
  - Teste unitare (SummaryVisitorTest, TestTreeServiceTest, 7 teste): calculele
    din summary si logica din service, cu repository-uri simulate (Mockito).
  - Teste de validare (TreeControllerValidationTest, 10 teste): date invalide
    (nivel in afara 1-5, scor in afara 0-10, campuri goale) -> 400; valorile de
    la limita sunt acceptate.

Rezultat: 24 de teste trecute (inclusiv contextLoads), inainte si dupa mutarea
bazei de date in cloud. Verificare manuala dupa mutare: aceleasi rezumate ca pe
H2 (scenariu: 2 cazuri, scor 7.5, acuratete 50%; suita: 2 scenarii, 3 cazuri,
scor 8, acuratete 66.67%).

10. LIVRABILE
-------------
  - Codul sursa in git, cu istoricul de branch-uri de mai sus
  - Fisierul de descriere a proiectului (project.txt)
  - Acest README, cu instructiuni de rulare, exemple de cereri si descrierea testelor