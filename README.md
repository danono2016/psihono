# Psiho Studio

Aplicație Android în limba română pentru tabletă, cu modulele **Teste** pentru lucru cu clientul și **Cabinet** pentru activitatea psihologului.

- [Structura produsului și ordinea propusă de dezvoltare](docs/STRUCTURA_PRODUS.md)
- [Cabinet — registre profesionale, ședințe și notițe](docs/CABINET.md)
- [Analiza funcțională inițială](docs/ANALIZA_FUNCTIONALA.md)
- [Caietul de sarcini al prototipului instalat](docs/CAIET_DE_SARCINI_MVP.md)

## Primul prototip

Versiunea `0.1.0-alpha01` include ședința anonimă, modul demonstrativ și un check-in cu emoții selectabile și intensitate opțională. „Gata” ascunde răspunsurile. Deblocarea și revenirea la reflecție folosesc metoda de blocare a ecranului configurată pe tabletă. „Oprește activitatea” încheie ședința și elimină răspunsurile temporare.

În această etapă se folosesc date fictive. Harta corporală, fișa de reflecție structurată, filmoteca și dosarul persistent sunt etape ulterioare.

## Compilare și testare locală

Configurează `JAVA_HOME` către JDK-ul Android Studio și `ANDROID_HOME` către SDK-ul Android. Proiectul se compilează cu platforma SDK 37 și vizează Android 16 (`targetSdk` 36).

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

APK-ul generat se găsește la `app/build/outputs/apk/debug/app-debug.apk`.

## Verificarea prototipului

- Șase teste JVM pentru selecție, intensitate, protejarea ședinței, deblocare și eliminarea răspunsurilor temporare. Android Lint a trecut.
- Emulator Android 17 cu fereastră configurată la 1200 × 1920 px, apoi rotită în peisaj. În modul avion au fost verificate pornirea, check-in-ul, păstrarea răspunsurilor la rotire, ascunderea după trecerea în fundal, modul demonstrativ, închiderea și relansarea fără răspunsurile anterioare.
- Probele pe HONOR Pad X8b și deblocarea cu o metodă de blocare configurată pe dispozitiv rămân de făcut. Prototipul folosește un APK debug, iar măsurătorile de performanță din caietul de sarcini vizează un build release.
