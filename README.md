# Psiho Studio

Aplicație Android în limba română pentru tabletă, cu modulele **Teste** pentru lucru cu clientul și **Cabinet** pentru activitatea psihologului.

- [Structura produsului și ordinea propusă de dezvoltare](docs/STRUCTURA_PRODUS.md)
- [Cabinet — registre profesionale, ședințe și notițe](docs/CABINET.md)
- [Analiza funcțională inițială](docs/ANALIZA_FUNCTIONALA.md)
- [Caietul de sarcini al prototipului instalat](docs/CAIET_DE_SARCINI_MVP.md)

## Prototipul curent

Versiunea `0.1.0-alpha03` include backup și restaurare pentru clienți și ședințele încheiate. Din Cabinet, psihologul poate crea o copie criptată, păstra cheia de recuperare separat și folosi perechea pentru restaurare. La import, datele identice sunt recunoscute, cele noi sunt adăugate, iar conflictele opresc restaurarea. [Fluxul de backup](docs/CABINET.md#backup-și-restaurare)

Fluxul Cabinet–Teste folosește check-in-ul Emoții. Psihologul alege clientul, pornește activitatea, iar la final decide dacă păstrează răspunsurile în istoricul ședinței. O ședință neîncheiată rămâne temporară. Modul demonstrativ se deschide separat.

Prototipul este pentru date fictive. Stocarea locală folosește o cheie legată de dispozitiv și de metoda de blocare. Transcrierile BOYA, notițele, registrele profesionale și celelalte instrumente sunt etape ulterioare.

## Compilare și testare locală

Configurează `JAVA_HOME` către JDK-ul Android Studio și `ANDROID_HOME` către SDK-ul Android. Proiectul se compilează cu platforma SDK 37 și vizează Android 16 (`targetSdk` 36).

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

APK-ul generat se găsește la `app/build/outputs/apk/debug/app-debug.apk`.

## Verificarea prototipului

- Șase teste JVM pentru selecție, intensitate, protejarea ședinței, deblocare și eliminarea răspunsurilor temporare. Android Lint a trecut.
- Versiunea `0.1.0-alpha03` a trecut patru teste JVM pentru backup, inclusiv cheie greșită, fișier alterat, import repetat și conflicte. Pe emulator s-a exportat o ședință fictivă prin selectorul Android, s-au resetat datele aplicației de test și s-a restaurat copia peste un Cabinet cu un alt client. Ședința și răspunsurile au reapărut, clientul existent a fost păstrat, iar repetarea importului a lăsat o singură ședință în istoric.
- Versiunea `0.1.0-alpha02` a trecut proba offline pe emulator cu doi clienți fictivi. S-au verificat alegerea clientului, izolarea modului Teste, rotirea, deblocarea pentru reflecție, salvarea opțională a răspunsurilor, relansarea cu istoric și blocarea Cabinetului după trecerea în fundal. Fișierul local nu conținea în clar numele sau emoția salvată în probă.
- Versiunea `0.1.0-alpha01` a fost verificată în mod avion pe emulatorul Android 17 pentru check-in, rotație, protecția la trecerea în fundal și relansare.
- Actualizările de dezvoltare se verifică local și pe emulator. Instalarea și măsurătorile pentru următoarea versiune de pe HONOR Pad X8b sunt rezervate unui flux complet de cabinet.
