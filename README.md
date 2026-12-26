# Psiho Studio

Aplicație Android în limba română pentru tabletă, cu modulele **Teste** pentru lucru cu clientul și **Cabinet** pentru activitatea psihologului.

- [Structura produsului și ordinea propusă de dezvoltare](docs/STRUCTURA_PRODUS.md)
- [Auditul celor 18 categorii din Teste și recomandările de extindere](docs/AUDIT_INSTRUMENTE.md)
- [Cele 15 clase, Filmoteca și temele pentru acasă](docs/CLASE_SI_RESURSE.md)
- [Cabinet — registre profesionale, ședințe și notițe](docs/CABINET.md)
- [Analiza funcțională inițială](docs/ANALIZA_FUNCTIONALA.md)
- [Caietul de sarcini al prototipului instalat](docs/CAIET_DE_SARCINI_MVP.md)

## Prototipul curent

Versiunea `0.1.0-alpha07` deschide Teste cu o grilă de 15 clase, pe 3 coloane și 5 rânduri în portret pe tabletă. Fiecare clasă oferă instrumente și trimiteri la filme și teme. Cabinet include Filmoteca importabilă și 150 de modele de teme originale. [Clase și resurse](docs/CLASE_SI_RESURSE.md)

Versiunea `0.1.0-alpha08` adaugă în Cabinet registrele de acte profesionale, contracte și corespondență, cu stocare criptată și export PDF de probă pe carte. [Ghidul Cabinetului](docs/CABINET.md)

Versiunea `0.1.0-alpha09` adaugă rectificări motivate, cu istoric păstrat în Cabinet, în backup și în PDF-ul de probă. [Ghidul Cabinetului](docs/CABINET.md)

Versiunea `0.1.0-alpha10` permite pregătirea unui act profesional dintr-o ședință salvată și accesul în ambele sensuri după confirmarea poziției. [Ghidul Cabinetului](docs/CABINET.md)

Versiunea `0.1.0-alpha11` oferă o probă separată pentru tipar, cu copertă, pagini numerotate și model pentru fila de certificare. [Ghidul Cabinetului](docs/CABINET.md)

Versiunea `0.1.0-alpha12` adaugă șapte fișe dedicate și intensități pentru emoțiile alese, incluse în rezumatul datat. [Auditul celor 15 clase](docs/AUDIT_INSTRUMENTE.md)

Versiunea `0.1.0-alpha13` pune ghidul și scala 1–10 în tabul fiecărei emoții. Rezumatul păstrează laolaltă mai multe emoții, fiecare cu nota proprie. [Clasificarea emoțiilor](docs/AUDIT_INSTRUMENTE.md#clasificarea-emoțiilor-pentru-ghid)

Versiunea `0.1.0-alpha14` adaugă importul local de TXT, transcrieri BOYA și hărți mentale Markdown direct în Idei și notițe. [Ghidul Cabinetului](docs/CABINET.md)

Versiunea `0.1.0-alpha15` adaugă Tabla terapeutică pentru lucru împreună pe o situație, cu păstrare selectivă în ședință și revizuirea pasului convenit în Evoluție. [Clase și resurse](docs/CLASE_SI_RESURSE.md)

Versiunea `0.1.0-alpha16` separă în Tabla terapeutică emoțiile primare și secundare, reacțiile interne și comportamentele observabile. [Clase și resurse](docs/CLASE_SI_RESURSE.md)

Versiunea `0.1.0-alpha17` adaugă genograme pe trei generații, cu persoane editabile și legături de parteneriat și filiație. [Clase și resurse](docs/CLASE_SI_RESURSE.md)

Versiunea `0.1.0-alpha18` activează **Ședințe** în Teste, pentru a vedea și relua activitățile în lucru înainte de salvare. [Clase și resurse](docs/CLASE_SI_RESURSE.md)

Versiunea `0.1.0-alpha19` mută accesul la ședința curentă din grila de instrumente în butonul de navigare **Activitățile ședinței**. [Clase și resurse](docs/CLASE_SI_RESURSE.md)

Fluxul Cabinet–Teste folosește check-in-ul Emoții. Psihologul alege clientul, pornește activitatea, iar la final decide dacă păstrează răspunsurile în istoricul ședinței. O ședință neîncheiată rămâne temporară. Modul demonstrativ se deschide separat.

Prototipul este pentru date fictive. Stocarea locală folosește o cheie legată de dispozitiv și de metoda de blocare. Backupul portabil include și temele atribuite, jurnalele de somn, notițele, fișierele BOYA importate și fișele salvate cu revizuirile lor. [Importul BOYA și backupul](docs/CABINET.md)

## Compilare și testare locală

Configurează `JAVA_HOME` către JDK-ul Android Studio și `ANDROID_HOME` către SDK-ul Android. Proiectul se compilează cu platforma SDK 37 și vizează Android 16 (`targetSdk` 36).

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

APK-ul generat se găsește la `app/build/outputs/apk/debug/app-debug.apk`.

## Verificarea prototipului

- Versiunea `0.1.0-alpha07` a trecut 27 de teste JVM și Android Lint. Pe emulator am verificat geometria grilei cu 3 coloane și 5 rânduri, deblocarea și oprirea fișei ghidate, cele 10 modele dintr-o clasă, salvarea și păstrarea unei teme discutate după repornire și importul offline al catalogului cu 100 de filme.
- Versiunea `0.1.0-alpha06` a trecut 24 de teste JVM și Android Lint. Pe emulator, offline, s-au verificat pauza la trecerea în fundal și reluarea cronometrului după deblocare, salvarea unei fișe de valori și a două dimineți din aceeași ședință. După repornire, media jurnalului a folosit doar durata completată, inclusiv pentru o noapte care traversează miezul nopții, iar al doilea client nu a preluat intrările.
- Versiunea `0.1.0-alpha05` a trecut 20 de teste JVM și Android Lint. Pe emulator am verificat fișele separat, salvarea selectivă și revizuirea unui pas în a doua ședință, cu rezultat zero păstrat după repornire. Am verificat și filele ghidului Emoții, schimbarea datei din Reflecție și afișarea rezumatului salvat în istoricul ședinței și în Evoluție.
- Versiunea `0.1.0-alpha04` a trecut 15 teste JVM și Android Lint. Pe emulator, offline, s-au verificat o notiță independentă salvată automat, căutarea, o notiță de ședință și atașarea unui dialog TXT cu două voci și a unei hărți Markdown fictive. După resetarea aplicației de test, copia criptată a restaurat notițele, ședința și cele două anexe.
- Șase teste JVM pentru selecție, intensitate, protejarea ședinței, deblocare și eliminarea răspunsurilor temporare. Android Lint a trecut.
- Versiunea `0.1.0-alpha03` a trecut patru teste JVM pentru backup, inclusiv cheie greșită, fișier alterat, import repetat și conflicte. Pe emulator s-a exportat o ședință fictivă prin selectorul Android, s-au resetat datele aplicației de test și s-a restaurat copia peste un Cabinet cu un alt client. Ședința și răspunsurile au reapărut, clientul existent a fost păstrat, iar repetarea importului a lăsat o singură ședință în istoric.
- Versiunea `0.1.0-alpha02` a trecut proba offline pe emulator cu doi clienți fictivi. S-au verificat alegerea clientului, izolarea modului Teste, rotirea, deblocarea pentru reflecție, salvarea opțională a răspunsurilor, relansarea cu istoric și blocarea Cabinetului după trecerea în fundal. Fișierul local nu conținea în clar numele sau emoția salvată în probă.
- Versiunea `0.1.0-alpha01` a fost verificată în mod avion pe emulatorul Android 17 pentru check-in, rotație, protecția la trecerea în fundal și relansare.
- Actualizările de dezvoltare se verifică local și pe emulator. Instalarea și măsurătorile pentru următoarea versiune de pe HONOR Pad X8b sunt rezervate unui flux complet de cabinet.
