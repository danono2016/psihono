# Psiho Studio

Schiță de produs pentru aprobarea structurii și a ordinii de implementare. Dispozitivul de referință este tableta HONOR Pad X8b, cu 4 GB RAM fizic, ecran 1920 × 1200 și Android 16. Interfața și materialele sunt în română. Cabinetul și exercițiile locale funcționează offline. Înregistrarea și transcrierea în BOYA fac parte din fluxul extern controlat de psiholog.

## 1. Modulele Teste și Cabinet

**Cabinet** este spațiul protejat al psihologului. Ecranul de pornire oferă acces la clienți și ședințe, o notiță nouă și zona de lucru cu registrele. Numele clientului este vizibil aici când e necesar pentru a confirma asocierea.

**Teste** este modulul de lucru cu clientul pe tabletă. Include exerciții, fișe și instrumente de evaluare. Psihologul pornește o ședință asociată unui client și predă tableta cu grila de exerciții sau cu o activitate aleasă. Clientul vede doar materialul și răspunsurile sesiunii curente. „Gata” ascunde activitatea și oferă revenirea protejată la Cabinet. Demonstrațiile se deschid explicit și folosesc date fictive.

## 2. Harta Cabinetului

| Zonă | Conținut și acțiuni |
| --- | --- |
| Acasă | „Ședință nouă”, „Continuă ședința” când există una pornită, „Notiță nouă” și acces la celelalte zone. |
| Clienți | Căutare după nume. Pagina clientului reunește identificarea, istoricul cronologic, documentele și evoluția. Datele administrative se deschid separat în aceeași pagină. |
| Ședințe | Dată și oră, client, stare, activități folosite, rezultate confirmate, transcrieri, observații și pași conveniți. Traseul este „În lucru” → „De revizuit” → „Încheiată”. Corecturile ulterioare păstrează o urmă de modificare. |
| Idei și notițe | Editor cu salvare automată, căutare în titlu și text, etichete și dată. O idee poate rămâne independentă sau poate fi asociată explicit unei ședințe. |
| Registre | Acte profesionale, contracte și corespondență. Datele se completează sau se confirmă de psiholog. Exportul urmează modelele aplicabile, cu numerotare, an și datele de înregistrare cerute. [Modele și reguli](CABINET.md#evidența-profesională-pentru-practica-independentă) |
| Documente | Contracte, consimțăminte și documente asociate clientului sau ședinței. Originalul importat se păstrează împreună cu data și tipul documentului. |
| Bibliotecă | Instrumente, fișe, carduri, video și audio. Psihologul previzualizează ce va vedea clientul și gestionează fișierele locale. |
| Setări și securitate | Datele profesionale folosite în registre, accesul, blocarea, copiile de siguranță, restaurarea, exporturile și verificarea spațiului disponibil. |

## 3. Grila modulului Teste

Intrarea în Teste folosește [cele 15 clase de probleme](CLASE_SI_RESURSE.md), cu trei coloane și cinci rânduri pe tabletă. O clasă deschide instrumentele potrivite și resursele grupate după temă. Prin **Toate instrumentele** rămâne accesibilă grila de mai jos.

Pentru revizuirea priorităților și fișele suplimentare, vezi [auditul instrumentelor](AUDIT_INSTRUMENTE.md). Auditul propune o ordine de dezvoltare pe baza surselor și a rolului fiecărui instrument în ședință.

Antetul folosește numele **Psiho Studio** și eticheta **Teste**. Păstrăm subtitlul „Instrumentar psihoterapeutic”, cele trei coloane în portret și ordinea plăcilor din [conceptul vizual](design/concept.png). Pe ecran îngust sau cu text mărit, grila poate trece la două coloane. În peisaj, Cabinet poate afișa lista și detaliile alăturat. Disponibilitatea fiecărei plăci este vizibilă în buildurile de test, iar fiecare instrument se activează după ce trece proba etapei lui.

| Coloană 1 | Coloană 2 | Coloană 3 |
| --- | --- | --- |
| Emoții · check-in, intensitate, hartă corporală | Cogniții · situații, gânduri și reflecție | Valori personale · sortare, priorități și acțiuni |
| Traumă · orientare și stabilizare ghidată | Reglare emoțională · respirație și abilități | Somn · jurnal și tendințe |
| Carduri metaforice · alegere și reflecție | Tablă terapeutică · desen și hărți | Genograme · persoane și relații |
| Relații și cuplu · dialog și exerciții | Doliu · amintiri, resurse și reflecție | Fișe terapeutice · formulare și teme |
| Evaluare · instrumente aprobate | Plan de siguranță · plan redactat împreună cu psihologul | Evoluție · ce a ales psihologul să prezinte |
| Filmotecă · materiale video alese | Exerciții audio · materiale locale și temporizator | Ședințe · activitățile din ședința curentă |

Fișele cu text, selecții și scale folosesc aceleași componente. Tablă, hartă corporală și genograme refolosesc interacțiunile de desen și selecție unde se potrivesc. Filmoteca și exercițiile audio folosesc playerul local. Fiecare instrument are o versiune, materialul în română, publicul, indicațiile și precauțiile verificate de psiholog.

## 4. Fluxurile de lucru

1. **În timpul ședinței.** Deschizi Cabinet → cauți sau adaugi clientul → începi ședința → alegi o activitate → predai tableta → revii prin deblocare → revizuiești ce s-a completat.
2. **După ședință.** Confirmi ce salvezi în istoric, adaugi observații și pași conveniți, completezi evidența aplicabilă și închei ședința. O ședință poate fi documentată și fără exerciții pe tabletă.
3. **Cu BOYA.** Înregistrezi și transcrii în Boya OS → exporți TXT în UTF-8 → imporți în Cabinet → previzualizezi → confirmi clientul și ședința → scrii sinteza. Păstrăm textul importat, etichetele de vorbitori și marcajele de timp. Atribuirea rolurilor se face manual. Transcrierea poate fi adăugată și după încheierea ședinței, ca intrare datată în istoric. [Formatul verificat](CABINET.md#integrarea-boya-notra--boya-os)
4. **Cu o idee generală.** Deschizi rapid o notiță, scrii, îi adaugi opțional un titlu sau etichete și o regăsești prin căutare. O poți lega ulterior de o ședință alegând-o explicit.
5. **La schimbarea tabletei.** Creezi o copie de siguranță criptată, verifici că se poate restaura pe alt dispozitiv și confirmi că istoricul, documentele și registrele se deschid corect.

### Fluxul fișe–Evoluție

1. În **Teste → Cogniții** poți discuta o situație, gândul, emoția, reacția și o perspectivă alternativă. În **Teste → Fișe terapeutice** sunt **Activare comportamentală** și **Rezolvarea de probleme**. Câmpurile sunt opționale. În **Emoții → Ghidul emoțiilor**, clientul are 12 file cu explicații, exemple de zi cu zi și senzații posibile. Cu **Simt și eu asta** adaugă o emoție în selecție. Apoi poate indica intensitatea generală de la 0 la 10 și poate scrie în propriile cuvinte ce simte.
2. În **Reflecție**, după deblocare, bifezi fiecare fișă pe care vrei să o păstrezi. În **Cabinet → client → Evoluție** apar pașii formulați în fișele de activare și rezolvare de probleme salvate.
3. Alegi **Începe o ședință cu acest pas**. În Teste, placa **Evoluție** arată pasul ales și permite o reflecție și o autoevaluare opțională de la 0 la 10. Clientul vede doar pasul prezentat în ședința curentă. În Reflecție confirmi dacă revizuirea rămâne în istoric. Cabinet grupează revizuirile pentru același pas și afișează distinct valorile zero și cele necompletate.
4. La finalul check-in-ului, **Reflecție** generează în română un rezumat al emoțiilor alese și al intensității generale. Câmpul **Data observației** propune ziua curentă și poate fi editat. Dacă păstrezi răspunsurile, poți regăsi rezumatul în **Cabinet → client → Evoluție → Istoricul emoțiilor**, separat pentru fiecare client și filtrabil pe 30 de zile, 90 de zile sau toate datele.

Fișele și scala personală de progres sunt pentru discuție. Integrarea instrumentelor standardizate în română are propria etapă de verificare. Rezultatele salvate intră în backupul Cabinetului împreună cu legătura lor la ședință.

### Reglare emoțională, Valori și Somn

- **Reglare emoțională** oferă o pauză temporizată de 1–3 minute cu respirație în ritmul propriu sau orientare în jur. Cronometrul poate fi pus pe pauză sau oprit și se pune automat pe pauză când aplicația trece în fundal. Ghidul păstrează respirația confortabilă și opțională. [NHS](https://www.nhs.uk/mental-health/self-help/guides-tools-and-activities/breathing-exercises-for-stress/)
- **Valori personale** propune câteva exemple și câmpuri pentru o valoare personală, felul în care s-ar putea vedea într-o situație și un pas concret. Alegerea unei valori și formularea unui pas sunt două lucruri distincte. Un pas salvat poate fi revizuit la o ședință ulterioară prin **Evoluție**. [Reper din auditul instrumentelor](AUDIT_INSTRUMENTE.md#cele-18-plăci)
- **Somn** permite completarea mai multor dimineți într-o ședință, cu ora culcării, ora ultimei treziri, durata estimată și calitatea percepută. Câmpurile sunt opționale. Intervalul culcare–trezire este calculat după ceas, inclusiv peste miezul nopții. Durata somnului se notează separat, ca estimare proprie. În **Reflecție**, psihologul alege ce dimineți păstrează. [Consensus Sleep Diary](https://pubmed.ncbi.nlm.nih.gov/22294820/)
- **Cabinet → client → Evoluție → Jurnal de somn** afișează diminețile pe 7, 30 sau 90 de zile și pe întreaga perioadă. Dacă o dimineață apare în mai multe ședințe, jurnalul afișează cea mai recentă notare, iar istoricul fiecărei ședințe își păstrează intrarea. Media folosește numai duratele raportate, inclusiv valoarea zero dacă a fost introdusă explicit. Jurnalul este un suport de discuție.

## 5. Ce date leagă modulele

- **Client** are un identificator intern stabil. Numele sau alte date se pot actualiza fără a pierde istoricul. Legăturile dintre clienți, ședințe și documente folosesc identificatorul intern.
- **Ședință** aparține clientului și are dată, stare, activități, rezultate, transcrieri și observații. Salvarea explicită a rezultatelor le face disponibile în istoric și, unde se aplică, în Evoluție.
- **Idee sau notiță** este un text editabil, cu ultima modificare și o legătură opțională la ședință. **Transcrierea** păstrează textul-sursă și intervențiile detectate. Sinteza rămâne o notiță editabilă.
- **Activitate** folosește un instrument cu versiune fixată la lansare. Rezultatul păstrează referința la acea versiune, astfel încât editarea ulterioară a unui șablon să nu schimbe istoricul.
- **Înregistrare profesională** are registru, număr, dată și câmpurile anexei aplicabile. Ea poate face referire la client, ședință sau document. Exportul folosește rubricile registrului, iar transcrierile rămân accesibile prin acțiunea lor explicită de export.
- **Document sau material media** păstrează proveniența și starea disponibilității. Datele clinice și biblioteca editorială au fluxuri distincte de import, acces și export.

## 6. Ordinea propusă și criteriile de trecere

| Etapă | Construim | Considerăm etapa terminată când |
| --- | --- | --- |
| 1. Structura pe HONOR | Navigație Cabinet–Teste, grila după concept, blocare locală, flux demonstrativ și check-in existent. | Pe tabletă putem porni un exercițiu, preda tableta și reveni prin autentificare. Rotația, fundalul și ecranul Recente păstrează confidențialitatea. |
| 2. Client și ședință | Stocare locală criptată, client identificat, căutare, istoric, încheierea ședinței și backup/restaurare. | O ședință fictivă completă supraviețuiește unei reporniri și unei restaurări. Modul client nu lasă acces la lista sau istoricul Cabinetului. |
| 3. Cabinet utilizabil | Idei și notițe, documente, import BOYA, cele trei registre și exporturile pentru tipărire. Importul și registrele se pot dezvolta după stabilizarea modelului comun al ședinței. | Importăm dialogul de probă cu diacritice, vorbitori și timp în ședința aleasă. Testăm și importul repetat. Comparăm exporturile registrului cu modelele Colegiului și verificăm ce se aplică formei de practică. |
| 4. Instrumente de bază | Emoții, Cogniții, Fișe terapeutice și Reglare emoțională. Adăugăm Valori personale, Carduri metaforice, Filmotecă și Exerciții audio după verificarea componentelor comune. | Putem face o ședință cu mai multe activități, offline, cu rezultate salvate selectiv. Verificăm lizibilitatea și consumul pe HONOR, inclusiv redarea unui fișier video local. |
| 5. Instrumente extinse | Tablă terapeutică → Genograme. Somn și Evoluție folosesc istoricul existent. Continuăm cu Relații și cuplu, Doliu, Traumă și Plan de siguranță, pe baza materialelor revizuite. | Fiecare instrument trece o probă de cabinet, cu conținut aprobat, oprire, reluare unde se aplică și salvare selectivă. |
| 6. Evaluare și integrări | Administrarea și raportarea instrumentelor autorizate. Eventualele legături cu Szondi și MCMI-III au specificații separate. | Pentru fiecare instrument sunt verificate drepturile, versiunea românească, normele, logica de scor și rezultatele pe cazuri de referință. |

Prima versiune propusă pentru lucru cu date reale include etapele 1–3 și trece verificările de acces, backup/restaurare și evidență profesională. Până atunci, probele și APK-urile de dezvoltare folosesc date fictive. Conținutul exercițiilor poate fi pregătit în paralel, după ce structura unui instrument este stabilă.

## 7. Decizii de confirmat înainte de implementarea relevantă

| Decizie | Propunerea de lucru | Când o confirmăm |
| --- | --- | --- |
| Forma de practică și seriile de registru | Pornim de la cele trei modele publice pentru practică independentă și verificăm modelul, numerotarea și documentele pentru cazul concret. | Înainte de definitivarea registrelor. |
| Destinația copiilor de siguranță | Copie criptată, inițiată din Cabinet, cu cheie de recuperare păstrată separat și restaurare probată pe alt dispozitiv. | Înainte de date reale. |
| Primul set de exerciții | Emoții, Cogniții, Fișe și Reglare emoțională. | După proba grilei pe HONOR și înainte de pregătirea conținutului. |
| Traseul de partajare BOYA | Importul TXT din selectorul Android este fluxul de bază. Verificăm pe modelul BOYA și pe tabletă dacă exportul poate veni și prin meniul „Partajează”. | La proba importului. |

**Livrabilul fiecărei etape** este o versiune testabilă, cu rezultatele probelor și limitările cunoscute. Pentru etapele cu interfață, livrăm un APK pe HONOR. Descrierea probelor și codul merg în GitHub fără conversații, documente sau date ale clienților.
