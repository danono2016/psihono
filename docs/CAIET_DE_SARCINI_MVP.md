# Psihono — caiet de sarcini pentru primul prototip

Acest document descrie prototipul inițial. [Structura actuală a produsului](STRUCTURA_PRODUS.md) descrie fluxul nominal Cabinet–Teste și ordinea propusă pentru următoarele versiuni de Psiho Studio.

Document de lucru. Detaliază [analiza funcțională](ANALIZA_FUNCTIONALA.md) pentru tableta indicată și propune criterii de acceptare. Specificația clinică și validarea pe dispozitiv urmează separat.

## Dispozitivul de referință

HONOR Pad X8b, model NDL2-W09, cu Snapdragon 680, 4 GB RAM fizic, 64 GB stocare, ecran 1920 × 1200 px, Android 16 și MagicOS 10. Datele sunt cele vizibile în fotografia tabletei. Dimensionăm aplicația pentru cei 4 GB RAM fizici. Spațiul liber observat în fotografie este de 26,92 GB. Aplicația trebuie să funcționeze și cu spațiu liber mai mic, iar filmoteca să ocupe pe disc cât decid utilizatorii să păstreze.

## Ce demonstrăm întâi

Primul APK trebuie să permită o ședință scurtă, anonimă și complet offline. Alegerea reflectă trei moduri de lucru din cabinet și reutilizează aceleași componente între ele.

| Flux | Ce face terapeutul și ce vede clientul | Criteriu de acceptare |
| --- | --- | --- |
| Check-in cu hartă corporală | Terapeutul lansează exercițiul. Clientul alege una sau mai multe emoții, indică intensitatea și, opțional, marchează senzații pe o siluetă originală. | Intensitatea 0 se distinge de un câmp necompletat. Marcajele se pot muta sau anula. După rotirea tabletei, rămân la poziția corectă pe siluetă. |
| Fișă de reflecție | Clientul poate completa câmpuri pentru situație, gând, emoție și răspuns. Terapeutul poate parcurge fișa împreună cu clientul. | O fișă declarativă folosește același renderer ca check-in-ul. Textul și selecțiile rămân disponibile în sesiunea curentă după rotire. Fișa păstrează răspunsurile în ordinea câmpurilor. |
| Filmotecă locală | Terapeutul alege un fișier local pe care îl poate folosi. Îl găsește după titlu, temă sau durată și pornește redarea pe tot ecranul. După film, poate deschide întrebările de discuție din catalog. | Un fișier MP4 de test, cu video H.264 și audio AAC, se redă în modul avion. Revenirea din player păstrează filtrul și poziția în catalog. Un fișier mutat sau indisponibil afișează „Alege din nou fișierul”. |

În aceeași etapă, după ce cele trei fluxuri trec probele, următoarele două activități reutilizează infrastructura deja construită: un temporizator vizual de respirație cu pauză și oprire, respectiv o galerie mică de carduri demonstrative originale. Textele folosite pentru demonstrație trebuie marcate ca atare. Revizuirea de către terapeut precedă distribuirea conținutului clinic.

Dosarul persistent, jurnalul longitudinal, exportul clinic, testele standardizate și modulele extinse intră în etape ulterioare. Dosarul rămâne parte din direcția aprobată. Îl introducem după ce fluxul de ședință și protecția datelor sunt verificate. Pentru testele standardizate se validează separat drepturile, versiunea, traducerea, normele și regulile de scor. Orice integrare cu Szondi sau MCMI-III are specificație proprie.

## Cum arată pe tabletă

- **Terapeut.** Ecranul de pornire oferă „Ședință nouă”, „Instrumente” și „Filmotecă”. Dintr-o sesiune, terapeutul previzualizează instrumentul și apasă „Arată clientului”. El controlează ordinea activităților și închiderea sesiunii.
- **Client.** Vede activitatea curentă, cu text lizibil, acțiuni denumite clar și un buton „Oprește” vizibil. Revenirea la ecranul terapeutului trece printr-un ecran de protecție verificabil și printr-un mecanism de autentificare locală. În absența unui mecanism disponibil și verificat, sesiunea client poate fi închisă, iar datele ei temporare se elimină înainte de revenirea la meniul terapeutului.
- **Demonstrație.** Intrare explicită, cu etichetă vizibilă și date sintetice. Se poate parcurge cu altcineva fără a deschide o ședință clinică.
- **Peisaj.** Când fereastra permite, catalogul terapeutului afișează lista și previzualizarea în două panouri. În modul client, exercițiul folosește toată lățimea utilă. **Portret și ferestre înguste.** Fluxul devine o singură coloană cu derulare. Layout-ul depinde de lățimea ferestrei în `dp`, citită din Android. Proba include redimensionarea și setarea de text mărit. [Orientare și redimensionare în Android 16](https://developer.android.com/develop/adaptive-apps/guides/app-orientation-aspect-ratio-resizability)
- **Interacțiune.** Ținte tactile de minimum 48 dp, etichete text pentru acțiuni, contrast suficient, ordine de navigare verificată cu TalkBack. Culoarea are și etichetă în harta corporală. Verificăm cu degetul, plus tastatura virtuală în portret și peisaj.

## Alegeri tehnice pentru prototip

- Kotlin, Jetpack Compose, o singură aplicație și un singur modul Gradle la început. Separare pe pachete pentru ședință, formulare, desen și media. `ViewModel` păstrează ședința temporară în memorie peste reconfigurări. Identificatorii de navigație fără date clinice pot folosi mecanismul de refacere al Android.
- Prototipul nu cere cont, chei API sau permisiuni de rețea. Nu colectează telemetrie. Deschiderea unui link extern este o acțiune explicită care trece în browserul dispozitivului.
- Un model versionat pentru `ExerciseTemplate` și câmpurile fișelor. Primele câmpuri sunt text, alegere unică sau multiplă, scală și marcaj corporal. Conținutul demonstrativ este împachetat separat de componentele UI. Răspunsurile din cabinet sunt în memoria sesiunii curente.
- Un `Canvas` pentru siluetă și marcaje. Coordonate normalizate, dimensiuni recalculabile, istoric de anulare limitat. Imaginile se decodează la dimensiunea necesară. Listele afișează elementele la cerere. Evităm redecodarea imaginilor la fiecare gest și încărcarea simultană a întregii colecții.
- Media3 pentru un singur player activ la un moment dat. Prioritate pentru redarea locală MP4 H.264/AAC, fără transcodare în aplicație. Playerul eliberează resursele când se închide sau când se finalizează ședința. Suportul pentru alte formate se bazează pe probe reale pe tabletă. [Formate Media3](https://developer.android.com/media/media3/exoplayer/supported-formats)
- Selectorul de fișiere al Android pentru acces la fișiere alese explicit. Filmoteca păstrează metadate editoriale și referințe `content://` cu acces de citire persistent atunci când furnizorul îl permite. P0 nu copiază automat filmele. Un fișier oferit de un furnizor cloud poate necesita internet, așa că acceptarea offline se face cu fișiere prezente local. Catalogul existent se mapează după ce îi vedem structura, pornind de la titlu, durată, temă, limbă, sursă, avertizări și întrebări. [Accesarea fișierelor prin Android](https://developer.android.com/training/data-storage/shared/documents-files)

## Confidențialitate și proiecție

- **Sesiunea anonimă este implicită.** Răspunsurile rămân în memorie. Ieșirea din sesiune le elimină. O repornire a procesului începe cu o sesiune goală. Datele de răspuns nu intră în `SavedStateHandle`, preferințe, loguri, clipboard sau fișiere temporare. Catalogul editorial al filmotecii este stocat separat și nu poate conține note legate de clienți.
- **Când aplicația trece în fundal**, conținutul ședinței este acoperit înainte de a putea fi afișat din nou. Se verifică Recente, screen lock, schimbarea aplicației, split-screen, rotirea și închiderea procesului în ambele moduri. Pentru ecranele sensibile propunem `FLAG_SECURE` și verificarea efectului pe dispozitiv. Proiecția rămâne o probă separată cu media demonstrativă. Verificăm pe tabletă și receptor ce poate fi afișat, inclusiv că trecerea la alt ecran nu proiectează un răspuns sau un dosar. [Protecția capturilor pe Android](https://developer.android.com/privacy-and-security/risks/secure-flag)
- **Dosarul local vine după prototip.** Înainte de utilizarea cu date reale se revizuiesc autentificarea, recuperarea accesului, modelul de date pseudonimizat, criptarea în repaus cu soluții consacrate, excluderea din backup și transfer de dispozitiv, retenția și exportul explicit. Fiecare mecanism are probe, inclusiv pierderea accesului și restaurarea. [Configurarea backupului Android](https://developer.android.com/identity/data/autobackup)
- APK-ul de prototip folosește resurse de test proprii sau cu licență documentată. Repo-ul public, testele și capturile de lucru conțin numai date sintetice. Filmoteca utilizatorului rămâne pe dispozitiv.

## Praguri de performanță și probe pe HONOR

Țintele de mai jos sunt criterii propuse. Măsurăm pe tableta fizică, în modul avion, cu un APK de tip `release` pentru test local, fără depanator. Emulatorul verifică fluxul și configurațiile ecranului, iar rezultatul pe dispozitiv stabilește recepția.

| Probă | Țintă inițială și metodă |
| --- | --- |
| Instalare | APK ≤ 30 MB, fără colecția media. Măsurăm fișierul APK rezultat. |
| Pornire la rece | Cel mult 3 secunde la percentila 90, în 15 porniri după oprirea procesului. Ecranul principal este utilizabil. |
| Interacțiune | În fiecare orientare, 20 de marcaje pe siluetă, 10 anulări și 5 rotiri în timpul exercițiului. Starea rămâne corectă, comenzile sunt utilizabile, iar desenul nu blochează interfața. |
| Memorie | Țintă `TOTAL PSS` ≤ 180 MiB în exerciții și ≤ 300 MiB în timpul redării locale 1080p. Înregistrăm `dumpsys meminfo` după două minute în fiecare scenariu și după 10 cicluri de deschidere și închidere ale editorului și playerului. |
| Film local | Fișier de test 1080p, H.264/AAC, 30 fps. Primul cadru apare în cel mult 2 secunde la percentila 90, în 10 porniri locale. Verificăm 10 minute de redare, pauză, căutare în film și revenire la catalog. |
| Izolarea sesiunii | Sesiune anonimă cu text de test, apoi rotație, fundal, blocare, Recente, redimensionare, închidere și relansare. Următoarea sesiune începe goală. Rezultatul anterior lipsește din fișierele persistente și din loguri. |

## Ordinea implementării

1. Proiectul Android, navigația adaptivă, starea ședinței anonime și delimitarea modurilor. Probă offline pentru intrarea în ședință, rotație și revenirea din fundal.
2. Rendererul de formulare, check-in cu hartă corporală și fișa de reflecție. Probă completă de cabinet cu date sintetice.
3. Filmoteca locală și playerul. Măsurarea APK-ului, pornirii, memoriei și redării pe HONOR. Extinderea cu respirație și carduri demonstrative urmează după proba celor trei fluxuri.
4. Revizuirea utilizabilității și a conținutului cu terapeutul. Istoricul și dosarul persistent formează următoarea etapă, condiționată de recepția protecției datelor.

Livrabilele etapei tehnice sunt un APK de test local, un raport al probelor și lista de decizii deschise rezultate de pe tabletă. Caietul de sarcini nu consemnează rezultate de test fizic înainte ca acestea să existe.
