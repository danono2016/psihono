# Psihono — Analiză funcțională preliminară
**Versiune:** 0.1 · 26 decembrie 2026  
**Stadiu:** analiză de produs, înaintea caietului de sarcini și a implementării.

Aceasta este analiza inițială. Numele, fluxul nominal al ședinței și prioritățile propuse pentru produs sunt în [structura actuală](STRUCTURA_PRODUS.md).

## 1. Scop și metodă

Psihono va fi o aplicație Android originală, în limba română, pentru psihoterapeuți, gândită în primul rând pentru lucru colaborativ în cabinet, pe tabletă. Nu este un chatbot autonom, un instrument de diagnostic automat sau o simplă colecție de fișe statice. Aplicația trebuie să ajute terapeutul să aleagă un instrument adecvat, să îl utilizeze cu clientul, să discute rezultatul și, când este necesar, să îl păstreze în dosarul local protejat.

Analizăm 20 de produse selectate după complementaritatea funcțiilor. Constatările despre acestea provin din documentația și descrierile publice ale produselor; nu s-au efectuat instalări, teste hands-on, verificări ale tuturor funcțiilor cu abonament sau validări independente ale eficacității. Funcțiile propuse pentru Psihono sunt **decizii de proiectare**, nu descrieri ale funcțiilor originale. Ordinea nu este un clasament clinic.

Reguli:
- Preluăm idei funcționale generale, nu cod, texte, ilustrații, întrebări, scalări proprietare, baze de date, identitate vizuală ori interfețe copiate.
- Redactăm materiale originale în română, verificabile de psihoterapeut, cu surse și versiuni.
- Orice test psihologic standardizat intră doar după verificarea drepturilor, versiunii, traducerii, normelor și competenței de utilizare; nu inventăm formule sau praguri.
- Prioritatea P0 = fundație și MVP; P1 = versiunea clinică extinsă; P2 = extinderi ulterioare. Prioritizarea propusă urmează să fie confirmată.

## 2. Analiza celor 20 de aplicații

### 01. How We Feel — alfabetizare emoțională (P0)
Sursă: https://howwefeel.org/resources | https://play.google.com/store/apps/details?id=org.howwefeel.moodmeter

**Observat:** check-in emoțional, vocabular diferențiat, context, jurnal, senzații corporale și explorarea impulsurilor asociate emoțiilor.

**Psihono:** selector original de emoții organizat după valență și activare, cu căutare, definiții scurte, sinonime, intensitate 0–10, selecție multiplă, situație, gând, senzație corporală, nevoie și impuls de acțiune. Explorarea emoțiilor primare/secundare trebuie să fie o ipoteză colaborativă, nu clasificare rigidă. Harta corpului și istoricul vor fi reutilizabile de alte exerciții.

**Flux:** terapeutul lansează check-in → clientul selectează una sau mai multe emoții → discută diferențele → marchează corpul/intensitatea → alege dacă salvează.

**Limită:** fără interpretare automată a emoției, fără copierea matricei grafice sau a definițiilor aplicației originale.

### 02. DBT Coach — abilități și lanț comportamental (P1; nucleul emoțional P0)
Sursă: https://play.google.com/store/apps/details?id=co.swasth.dbtcoach

**Observat:** fișe de monitorizare, bibliotecă de abilități, exerciții interactive, materiale vizuale și progres; teme de mindfulness, reglare emoțională, toleranță la distres și eficiență interpersonală.

**Psihono:** analiză în lanț (context, vulnerabilități, declanșator, verigi interne/externe, comportament, consecințe, alternative), jurnal de abilități, carduri de reglare, exerciții originale de comunicare și tolerare a disconfortului. Terapeutul selectează abilitățile și poate documenta ce a funcționat.

**Flux:** alegere eveniment → completare verigi → puncte alternative de intervenție → plan practic.

**Limită:** nu copiem manualele DBT sau fișe comerciale; nu implementăm scor automat de risc, chatbot terapeutic sau recomandări clinice nesupravegheate.

### 03. MindShift CBT — gânduri, anxietate, experimente (P0/P1)
Sursă: https://mindshiftcbt.com/app | https://play.google.com/store/apps/details?id=com.bstro.MindShift

**Observat:** jurnal de gânduri, identificarea distorsiunilor, formulări alternative, carduri de coping, experimente comportamentale, trepte ale fricii și obiective.

**Psihono:** fișă situație–gând–emoție–comportament; convingere înainte/după; dovezi pro/contra; alternativă realistă; carduri personalizabile; ierarhie de situații cu distres estimat și observat; plan și rezultat experiment. Separăm restructurarea de expunere, care rămâne sub controlul terapeutului.

**Flux:** situație → gând automat → consecință → reevaluare → experiment convenit → reflecție.

**Limită:** fără expunere prescrisă automat, fără forum/comunitate.

### 04. ACT Coach — valori și flexibilitate (P1)
Sursă: https://mobile.va.gov/app/act-coach

**Observat:** exerciții și jurnale pentru acceptare, mindfulness, identificarea valorilor și acțiunile care le susțin.

**Psihono:** carduri de valori sortabile, prioritizare, domenii de viață, diferența valoare–obiectiv, distanța percepută dintre valoare și acțiune, acțiuni mici convenite, exerciții de defuziune și acceptare cu texte originale.

**Flux:** selectare valori → clarificare → identificare obstacole → angajament concret → revizuire.

**Limită:** fără impunere a valorilor, fără scor moral sau presupunere că emoțiile neplăcute trebuie eliminate.

### 05. Medstein Therapies Companion — modularitate integrativă (P0/P1/P2)
Sursă: https://play.google.com/store/apps/details?id=com.medstein.therapycompanion

**Observat:** dezvoltatorul declară module ghidate, exerciții, jurnale și funcționare locală fără cont, inspirate din multiple orientări.

**Psihono:** un catalog unitar de instrumente filtrabile după problemă, obiectiv, orientare, public și etapă a terapiei. Fiecare instrument include indicații, precauții, text original, versiune, date de intrare și rezultat. Extinderi pentru lucrul cu părțile sinelui, mentalizare, compasiune, rușine, vinovăție și explorare psihodinamică.

**Flux:** căutare temă → selectare instrument → previzualizare terapeut → activitate client → reflecție.

**Limită:** numărul de orientări nu garantează validitate; conținutul trebuie revizuit clinic individual. Nu copiem modulele sau terminologia proprietară.

### 06. PTSD Coach — stabilizare și trauma (P1)
Sursă: https://mobile.va.gov/app/ptsd-coach | https://www.ptsd.va.gov/appvid/mobile/ptsdcoach_app.asp

**Observat:** psihoeducație, screening/monitorizare, strategii pentru simptomele de stres, acces la sprijin.

**Psihono:** instrumente de orientare în prezent, grounding senzorial, fereastră de toleranță interactivă, identificare declanșatori, semnale de hiper/hipoactivare, resurse de stabilizare, distres înainte/după; exerciții anulabile imediat.

**Flux:** acord explicit → verificare stare → alegere stabilizare → oprire la disconfort → debrief.

**Limită:** fără inducere traumatică, retraumatizare ghidată automat sau diagnostic PTSD. Screening numai cu instrumente autorizate și validate.

### 07. CBT-i Coach — somn (P1)
Sursă: https://mobile.va.gov/app/cbt-i-coach | https://www.ptsd.va.gov/appvid/mobile/cbticoach_app_pro.asp

**Observat:** jurnal configurabil cu ore de culcare/trezire și obiceiuri relevante, psihoeducație, feedback și remindere.

**Psihono:** jurnal zilnic al somnului, timp estimat până la adormire, treziri, trezire finală, timp petrecut în pat, somn estimat, somnolență percepută; grafice săptămânale și calcule transparente (eficiența somnului = somn estimat / timp în pat × 100, dacă datele sunt valide).

**Flux:** completare dimineața → vizualizare tendințe → discuție terapeut.

**Limită:** fără restricționarea automată a somnului, diagnostic sau prescriere. Datele incomplete nu se transformă în zero.

### 08. Paced Breathing — ghid respirație (P0)
Sursă: https://play.google.com/store/apps/details?id=com.apps.paced.breathing

**Observat:** ritm configurabil, faze, semnale vizuale/audio/vibrații.

**Psihono:** animație originală calmă, durată și faze configurabile (inspir/expir, pauze opționale), redare fără internet, sunet opțional, pornire/pauză/oprește, timp rămas. Setare de către terapeut; modul implicit fără retenție forțată.

**Flux:** alegere ritm tolerabil → previzualizare → practică → oprire oricând → autoevaluare opțională.

**Limită:** fără promisiuni medicale, fără HRV în MVP, fără intensificare automată; oprire dacă apare disconfort.

### 09. Insight Timer — exerciții audio (P1; player simplu P0)
Sursă: https://help.insighttimer.com/support/solutions/articles/67000664719-what-is-insight-timer-

**Observat:** temporizator personalizabil, semnale la intervale, audio ghidat și progres.

**Psihono:** bibliotecă de relaxare/mindfulness/imagerie dirijată, cronometru cu intervale, favorizare, import fișiere proprii sau licențiate, volum și oprire instantanee. Fișele exercițiilor vor avea durată, scop, precauții și recomandare de integrare în ședință.

**Limită:** fără copierea înregistrărilor, fără streaming obligatoriu ori conținut audio neautorizat.

### 10. Daylio — monitorizarea evoluției (P0)
Sursă: https://daylio.net/

**Observat:** jurnal rapid stare–activități, grafice, calendar, obiective, export PDF/CSV.

**Psihono:** motor comun de observații cu data/ora, intensitate, emoții, activități, context și note; vizualizări calendar/grafic; obiective și măsurători individuale; comparații în timp și export selectiv. Datele lipsă sunt distincte de scorul zero, iar asocierile nu implică cauzalitate.

**Flux:** check-in → salvare locală autorizată → selectare interval → vedere tendințe.

**Limită:** nu amestecăm date între clienți și nu folosim notificări care dezvăluie date sensibile.

### 11. Zen Cards — instrumente metaforice (P0)
Sursă: https://play.google.com/store/apps/details?id=app.dzencards

**Observat:** selectare intenționată sau aleatorie a unei imagini, reflecție și jurnal.

**Psihono:** pachete originale/licențiate, galerie, selecție liberă sau aleatorie, afișare mare a 1–3 carduri, comparație și reordonare, întrebări deschise, asocierea unei note la imagine. Colecții pe relații, identitate, resurse, frică, schimbare, doliu. În MVP, un set demonstrativ mic, revizuit înainte de extindere.

**Flux:** alegere mod → imagine → interpretarea clientului → discuție.

**Limită:** fără semnificație universală, scor sau concluzie diagnostică bazată pe alegere. Nu copiem cardurile, textele sau imaginile altor produse.

### 12. Concepts — suprafață interactivă (P0/P1)
Sursă: https://play.google.com/store/apps/details?id=com.tophatch.concepts

**Observat:** suprafață extensibilă pentru schițare, desen, notițe și hărți, cu trasări vectoriale editabile.

**Psihono:** o tablă 2D originală, cu trasare liberă prin atingere, text, forme, culori, conectori, selectare/mutare, undo/redo, zoom/pan, resetare, șabloane. Folosită pentru harta corpului, linia vieții, scaune, părți ale sinelui, psihoeducație. Export imagine/PDF selectiv.

**Limită:** nu construim un editor profesional complet de grafică, nu presupunem suport pentru stylus activ; funcționează cu degetul.

### 13. Mindomo — hărți, relații, conceptualizare (P1)
Sursă: https://play.google.com/store/apps/details?id=air.com.EXswap.Mindomo

**Observat:** reprezentare a ideilor prin hărți mentale și organizare vizuală.

**Psihono:** editor de noduri și legături reutilizat pentru hărți de probleme, relații cauzale ipotetice, genograme, sociograme, conflicte și resurse. Noduri și muchii cu etichete, legendă și relații editabile; utilitatea genogramelor este o funcție propusă pentru Psihono, nu o revendicare că Mindomo oferă instrument clinic specializat.

**Limită:** relațiile nu sunt inferate automat, iar datele despre terțe persoane se minimizează.

### 14. Xodo — fișe și documente (P0/P1)
Sursă: https://play.google.com/store/apps/details?id=com.xodo.pdf.reader

**Observat:** vizualizare, adnotare, editare și organizare PDF.

**Psihono:** mai întâi motor de formulare native, cu text, selecție, scală, zonă de desen, câmpuri repetabile; ulterior vizualizare PDF și adnotare locală, export al rezultatului în document. Import prin selectorul sistemului de fișiere. Șabloane curate și copii asociate doar unei sesiuni autorizate.

**Limită:** păstrăm originalul documentului importat; fără colectare/reutilizare a fișelor comerciale și fără upload extern.

### 15. Apart of Me — doliu și pierdere (P1)
Sursă: https://play.google.com/store/apps/details?id=com.bounceworks.apartofme

**Observat:** experiență narativă adresată tinerilor și familiilor care traversează pierderea, cu explorarea emoțiilor, amintirilor și resurselor.

**Psihono:** exerciții originale pentru adulți și, ulterior, variante revizuite pentru tineri: povestea relației, amintiri, scrisoare simbolică, lucruri nespuse, resurse, semnificații, legături continue și adaptarea la viața schimbată. Alegere voluntară, posibilitate de pauză, fără secvență obligatorie.

**Limită:** nu refacem jocul, insula, personajele sau narațiunea sa. Nu impunem etape de doliu, calendar sau obiectiv de uitare.

### 16. Paired — relații și cuplu (P1)
Sursă: https://play.google.com/store/apps/details?id=com.getpaired.app

**Observat:** conversații ghidate, exerciții și întrebări pentru comunicare, apropiere și conflict.

**Psihono:** seturi originale de întrebări, exercițiu de ascultare/reflecție, nevoi și limite, ciclu conflictual, roluri, reparare și comunicare asertivă; răspuns individual urmat de dezvăluire voluntară către partener.

**Limită:** fără cont comun sau chat în MVP, fără afișarea răspunsurilor private fără consimțământ; în situații de violență/coerciție, terapeutul decide dacă activitatea de cuplu este adecvată.

### 17. Safety Plan — siguranță (P1, numai după revizuire profesională)
Sursă: https://mobile.va.gov/app/safety-plan

**Observat:** plan personalizat construit pe identificarea semnalelor de avertizare, strategii de coping, sprijin și siguranța mediului.

**Psihono:** formular colaborativ de plan de siguranță, individualizat și revizuibil, cu dată, contacte introduse voluntar, pași conveniți și resurse locale verificate. Export ales de terapeut/client. Instrucțiune clară privind limitele aplicației.

**Limită:** nu înlocuiește evaluarea clinică și intervenția în criză; nu prezice riscul, nu alertează automat persoane și nu ascunde nevoia de sprijin uman. Resursele România trebuie verificate înainte de lansare.

### 18. PsihoProfile — evaluare profesională (P1/P2)
Sursă: https://www.psihoprofile.ro/ | https://www.psihoprofile.ro/Public/Despre

**Observat:** platformă profesională românească de administrare a instrumentelor, analiză și rapoarte.

**Psihono:** infrastructură de instrumente versionate (ID, versiune, autor/sursă, drepturi, limbă, itemi autorizați, tip răspuns, reguli de scor documentate, lipsă răspuns, raport transparent). Separăm fișele exploratorii nescalate de testele standardizate. Posibilă monitorizare ORS/SRS și altele numai după verificarea drepturilor și a versiunilor.

**Limită:** nu copiem inventare, bareme, itemi sau rapoarte PsihoProfile. Szondi și MCMI-III rămân proiecte separate; evaluăm ulterior integrarea controlată cu versiunile existente, fără a reimplementa sau redistribui conținut licențiat.

### 19. Therapy Space — parcurs terapeutic (P0/P1)
Sursă: https://play.google.com/store/apps/details?id=io.mindbridge.app

**Observat:** aplicație românească cu jurnal, monitorizare afectivă, respirație, obiective și funcții de relaționare cu terapeutul; produs recent, fără test independent în această analiză.

**Psihono:** context de ședință, dosare pseudonimizate opționale, obiective, fișe efectuate, observații și teme practice exportabile. Mod de lucru anonim fără salvare, plus mod de lucru cu dosar local. Separare clară între notițe clinice și conținutul vizibil clientului.

**Limită:** fără mesagerie, cloud sau video-consultații în MVP, fără disponibilitate terapeutică permanentă promisă.

### 20. VLC — media și filmotecă (P0)
Sursă: https://play.google.com/store/apps/details?id=org.videolan.vlc

**Observat:** player audio-video pentru formate uzuale și surse locale.

**Psihono:** player integrat pentru fișiere autorizate local, import catalog cu titlu, durată, limbă, temă, descriere, sursă, avertizări, întrebări de discuție; căutare, filtre, favorite, redare pe tot ecranul, subtitrări când sunt disponibile; deschidere voluntară a linkurilor externe. Suport pentru catalogul existent de scurtmetraje, după inspectarea structurii sale. Proiecția prin mecanismul de partajare al dispozitivului trebuie testată fizic.

**Limită:** fără descărcarea neautorizată a materialelor protejate, fără includerea clipurilor comerciale în APK sau în GitHub, fără garanție de compatibilitate Miracast înainte de test.

## 3. Funcții suplimentare aprobate conceptual

| Instrument | Ce trebuie să permită | Refolosește | Prioritate |
|---|---|---|---|
| Linia vieții | Evenimente, perioade, resurse, impact discutat, zoom cronologic | Tablă + noduri | P1 |
| Harta corporală | Marcaj pe siluete originale, intensitate, text, legendă | Tablă + emoții | P0 |
| Fereastra de toleranță | Benzi conceptuale, poziționare subiectivă, semnale și resurse | Scale + psihoeducație | P1 |
| Atașament | Harta relațiilor, experiențe, nevoi, ipoteze relaționale | Carduri + genogramă | P1 |
| Părțile sinelui | Poziționare și dialog între părți, rol protector, nevoi | Tablă + formulare | P1 |
| Mecanisme de apărare | Exemple situaționale și întrebări de reflecție, ipoteze | Bibliotecă + fișe | P2 |
| Scheme dezadaptative | Explorare de tipare și nevoi, fără inventare comerciale | Gânduri + fișe | P2 |
| Asertivitate | Simulare de răspuns, nevoi și limite, formulări originale | Relații + formulare | P1 |
| Rușine și vinovăție | Diferențiere între sine și comportament, context, compasiune și reparare | Emoții + CBT | P1 |
| Nevoi psihologice | Carduri sortabile și clarificarea nevoilor resimțite | Carduri + valori | P1 |
| Tehnica scaunelor | Reprezentare vizuală a pozițiilor, dialog ghidat de terapeut | Tablă | P1 |
| Resurse personale | Hartă cu abilități, oameni, activități, lucruri care ajută | Noduri + carduri | P0 |
| Alianță terapeutică | Feedback voluntar după ședință, spațiu pentru comentarii | Scale + evoluție | P1 |

## 4. Concluzia comparației: nu 20 de clone, ci motoare comune

### 4.1 Motor de exerciții/formulare
Componente standard: text scurt/lung, multi-select, alegere unică, scală vizuală 0–10, sortare de carduri, dată/oră, tabel repetabil, desen, instrucțiuni, confirmare și reflecție. Șabloanele declară câmpuri și etape; conținutul clinic se actualizează separat de codul fiecărui ecran.

### 4.2 Motor emoțional și observații
O singură taxonomie editabilă pentru emoții, senzații, nevoi și intensitate; un model comun de observații, utilizabil în CBT, DBT, doliu, monitorizare și harta corporală.

### 4.3 Motor vizual
Suprafață de desen, text, forme, carduri, noduri, relații, șabloane, undo/redo și export: baza pentru genograme, sociograme, hărți, timeline, părți ale sinelui și scaune.

### 4.4 Motor media
Audio/video local, cronometru, ghid vizual de respirație și catalog de resurse cu etichete. Fără copieri neautorizate, reclame ori dependență de servicii online.

### 4.5 Motor de ședință și de progres
Context explicit (anonim sau dosar local), istoric, obiective, teme, grafice, feedback, export selectiv. Ședința leagă exercițiile, nu dublează bazele de date.

### 4.6 Motor evaluare
Separat logic de explorare, cu reguli validate, versionare, proveniență și testare pe exemple de referință. Nu se activează scoring clinic fără aprobarea juridică și clinică pentru fiecare instrument.

## 5. Scenariile de cabinet care trebuie demonstrate înainte de specificația finală

1. **Check-in:** terapeutul pornește un exercițiu fără dosar → clientul alege emoții și intensitate → marchează corpul → terapeutul revine la meniu fără a lăsa rezultate vizibile următorului client.
2. **CBT:** selectează contextul unei ședințe → clientul răspunde la câmpurile fișei → terapeutul discută alternative → salvează numai cu alegere explicită → verifică istoricul.
3. **Proiectiv:** alege 3 imagini originale → clientul le ordonează → răspunsuri deschise → salvare opțională, fără etichetare diagnostică.
4. **Reglare:** pornește exercițiul de respirație de pe tabletă → pauză/oprește → încheie fără blocaj și fără solicitarea unui cont.
5. **Doliu:** alege o activitate narativă → poate refuza/întrerupe → explorează o amintire și o resursă → decide ce păstrează.
6. **Film:** găsește un scurtmetraj după temă și durată → afișează local pe tot ecranul → consultă întrebările după vizionare.
7. **Monitorizare:** două ședințe, același client pseudonimizat → comparație cronologică → distingerea datelor lipsă de zero → export selectiv.
8. **Confidențialitate:** modul client nu poate deschide dosarul clinic, alte ședințe sau setările; revenirea la terapeut necesită deblocare; finalizarea ședinței ascunde datele și golește starea temporară.

## 6. Priorități de dezvoltare propuse (de aprobat)

- **P0 / prototip tehnic:** fundația offline, navigație tabletă, ecran principal, mod terapeut/client, sesiune anonimă sau pseudonimizată, stocare locală securizată, motor formulare, editor vizual simplu, selector emoții/harta corporală, jurnal evoluție, fișă CBT, respirație, carduri metaforice, resurse personale, media locală și catalog.
- **P1 / instrumentar extins:** DBT, ACT, trauma/stabilizare, somn, doliu, relații și cuplu, linia vieții, genograme, fereastră de toleranță, tehnica scaunelor, părți ale sinelui, nevoi și limite, rușine și vinovăție, audio, fișe PDF, obiective/feedback, plan de siguranță după revizuire, infrastructura de evaluare.
- **P2 / extinderi:** integrarea legitimă a proiectelor Szondi și MCMI-III, instrumente standardizate autorizate, pachete de resurse suplimentare, modele psihodinamice și scheme, eventual export/import interoperabil. Nu se promit sincronizare cloud sau AI autonom.

Ordinea este o propunere; instrumentele clinice complexe pot fi implementate după fundația tehnică, cu validarea terapeutului.

## 7. Constrângeri inițiale

- Android, tablet-first, limbă română cu diacritice, mod portret și peisaj; optimizare pentru Snapdragon 680, 4 GB RAM fizic, 1920 × 1200, Android 16 pe dispozitivul țintă.
- Funcțiile esențiale offline, fără cont, reclame, tracking, chei API sau server obligatoriu. Linkurile externe sunt opționale și explicite.
- Nu se folosesc date reale de client în dezvoltare, teste, loguri, capturi, GitHub sau instrumente AI. Repo-ul este public.
- Separare strictă între mod terapeut, mod client și mod demonstrativ; protecție la reluarea aplicației, sesiuni temporare și stocare criptată pentru date clinice persistente. Verificarea excluderii datelor sensibile din backup/loguri este cerință, nu opțiune.
- Export controlat și confirmat; ștergerea și retenția configurabile; copie de siguranță criptată dacă se implementează.
- Fără diagnostic sau tratament automat; funcții de sprijin pentru profesionist. Revizuire clinică, juridică și a securității înainte de utilizare cu date reale.
- Aplicația nu trebuie să copieze interfața sau activele vreuneia dintre referințe. Designul și conținutul vizual sunt originale.
- Nu se adaugă marketing, monetizare sau obligația de publicare în Play Store fără o decizie separată.

## 8. Decizii rămase pentru caietul de sarcini

1. În ce moment se introduce dosarul persistent (recomandat numai după implementarea și verificarea securității); ce date minime sunt necesare?
2. Alegerea stack-ului Android și a strategiei de criptare după inspecția repository-ului și a mediului de dezvoltare Codex; fișele și datele să poată fi migrate.
3. Modelul de autorizare (PIN/biometrie de sistem), resetare/recuperare și protecție la părăsirea aplicației.
4. Lista exactă de exerciții originale și criterii de revizuire clinică; aprobarea conținutului înainte de distribuire.
5. Inventarul și licențele complete ale materialelor vizuale/audio/video și ale testelor; separarea materialelor locale private de codul public.
6. Ordinea efectivă a sprinturilor, criteriile de acceptare, testele automate/manuale și livrarea APK de test.
7. Integrările cu aplicațiile existente: versiunile, interfețele, permisiunile și drepturile asupra conținutului.
8. Test practic de utilizare pe tabletă, inclusiv touch, orientare, accesibilitate, performanță și proiecție externă.

## 9. Următorul pas

Acesta este **documentul de analiză**, nu ordinul de implementare. Urmează transformarea sa într-un caiet de sarcini distinct, cu ecrane, navigație, model de date, arhitectură tehnică, backlog pe module, cerințe verificabile, definiția MVP, teste și proceduri de livrare. Codex trebuie să citească ambele documente și să înceapă cu fundația, nu să genereze toate modulele simultan. Înainte de angajarea codării clinice, confirmați prioritățile și validați textele originale.
