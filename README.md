# Psiho Studio

Aplicație Android în limba română pentru tabletă, cu modulele **Teste** pentru lucru cu clientul și **Cabinet** pentru activitatea psihologului.

- [Structura produsului și ordinea propusă de dezvoltare](docs/STRUCTURA_PRODUS.md)
- [Auditul celor 18 categorii din Teste și recomandările de extindere](docs/AUDIT_INSTRUMENTE.md)
- [Cabinet — registre profesionale, ședințe și notițe](docs/CABINET.md)
- [Analiza funcțională inițială](docs/ANALIZA_FUNCTIONALA.md)
- [Caietul de sarcini al prototipului instalat](docs/CAIET_DE_SARCINI_MVP.md)

## Prototipul curent

Versiunea `0.1.0-alpha04` adaugă idei cu salvare automată, notițe asociate unei ședințe și import BOYA pentru transcrieri TXT și hărți mentale Markdown. Fiecare fișier este previzualizat înainte de atașare, iar conținutul original rămâne separat de notițele editabile. [Importul BOYA](docs/CABINET.md#integrarea-boya-notra--boya-os)

Fluxul Cabinet–Teste folosește check-in-ul Emoții. Psihologul alege clientul, pornește activitatea, iar la final decide dacă păstrează răspunsurile în istoricul ședinței. O ședință neîncheiată rămâne temporară. Modul demonstrativ se deschide separat.

Prototipul este pentru date fictive. Stocarea locală folosește o cheie legată de dispozitiv și de metoda de blocare. Backupul portabil include și notițele și fișierele BOYA importate. [Fluxul de backup](docs/CABINET.md#backup-și-restaurare)

## Compilare și testare locală

Configurează `JAVA_HOME` către JDK-ul Android Studio și `ANDROID_HOME` către SDK-ul Android. Proiectul se compilează cu platforma SDK 37 și vizează Android 16 (`targetSdk` 36).

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

APK-ul generat se găsește la `app/build/outputs/apk/debug/app-debug.apk`.

## Verificarea prototipului

- Versiunea `0.1.0-alpha04` a trecut 15 teste JVM și Android Lint. Pe emulator, offline, s-au verificat o notiță independentă salvată automat, căutarea, o notiță de ședință și atașarea unui dialog TXT cu două voci și a unei hărți Markdown fictive. După resetarea aplicației de test, copia criptată a restaurat notițele, ședința și cele două anexe.
- Șase teste JVM pentru selecție, intensitate, protejarea ședinței, deblocare și eliminarea răspunsurilor temporare. Android Lint a trecut.
- Versiunea `0.1.0-alpha03` a trecut patru teste JVM pentru backup, inclusiv cheie greșită, fișier alterat, import repetat și conflicte. Pe emulator s-a exportat o ședință fictivă prin selectorul Android, s-au resetat datele aplicației de test și s-a restaurat copia peste un Cabinet cu un alt client. Ședința și răspunsurile au reapărut, clientul existent a fost păstrat, iar repetarea importului a lăsat o singură ședință în istoric.
- Versiunea `0.1.0-alpha02` a trecut proba offline pe emulator cu doi clienți fictivi. S-au verificat alegerea clientului, izolarea modului Teste, rotirea, deblocarea pentru reflecție, salvarea opțională a răspunsurilor, relansarea cu istoric și blocarea Cabinetului după trecerea în fundal. Fișierul local nu conținea în clar numele sau emoția salvată în probă.
- Versiunea `0.1.0-alpha01` a fost verificată în mod avion pe emulatorul Android 17 pentru check-in, rotație, protecția la trecerea în fundal și relansare.
- Actualizările de dezvoltare se verifică local și pe emulator. Instalarea și măsurătorile pentru următoarea versiune de pe HONOR Pad X8b sunt rezervate unui flux complet de cabinet.
