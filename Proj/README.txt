PROIECT: TriageTestLab - Manager de teste pentru triaj medical (proiect individual)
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
  GET  /api/scenarios/{id}/summary        (summary) rezumat scenariu
  POST /api/scenarios/{id}/cases          adaugare caz de test
  GET  /api/cases/{id}                    detalii caz de test

  Validari: nivelurile in [1, 5], scorul in [0, 10], numele nenule.
  Erori: 404 pentru noduri inexistente, 400 pentru date invalide.

5. TEHNOLOGII
-------------
  - Java 21, Spring Boot (Web, Data JPA, Validation), Maven
  - Baza de date: H2 (mod fisier)
  - Straturi: Controller -> Service -> Repository, DTO-uri pentru arbore si rezumat
  - Interfata web (minimala): o singura pagina HTML + JavaScript simplu, servita
    de Spring Boot; afiseaza arborele, formulare mici de adaugare si un buton Summary

6. FLUX GIT (ca la book project: cate un branch per functionalitate)
---------------------------------------------------------------------
  main
   |- feature/project-setup       (schelet Spring Boot, configurare H2, README)
   |- feature/domain-model        (entitati + repository-uri)
   |- feature/add-nodes           (endpoint-uri <add>: suita, scenariu, caz de test)
   |- feature/view-tree           (endpoint <view> + DTO-uri pentru arbore)
   |- feature/summary             (agregari pentru <summary>)
   |- feature/web-ui              (interfata web simpla)
   |- feature/tests-and-docs      (cateva teste, README cu exemple de cereri)
  Fiecare branch: commit-uri mici si descriptive, apoi merge in main.

7. LIVRABILE
------------
  - Codul sursa in git, cu istoricul de branch-uri de mai sus
  - Acest fisier de descriere (project.txt)
  - README cu instructiuni de rulare si exemple de cereri