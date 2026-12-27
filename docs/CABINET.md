# Cabinet în Psiho Studio

## Fluxul pe tabletă

- **Cabinet** este spațiul protejat al psihologului. Lista de clienți oferă căutare după nume și acces la istoricul cronologic al ședințelor. Registrele profesionale au propriile liste și exporturi.
- **Teste** este modulul pentru lucru cu clientul. Psihologul pregătește ședința din Cabinet și predă tableta cu grila de exerciții deschisă. Revenirea în Cabinet cere deblocare. Grila urmează [conceptul vizual](design/concept.png).

## Evidența profesională pentru practica independentă

Articolele 2–4 din Hotărârea nr. 3/2013 reglementează registrele profesionale și formatul lor. Articolul 3, în forma modificată prin Hotărârea nr. 11/2019, prevede înscrierea activităților de consiliere și psihoterapie în registre, cu excepția prevăzută pentru psihologii clinicieni angajați în sistemul public de sănătate. [Hotărârea nr. 3/2013](https://www.legistm.ro/legislatie/acte-normative/HOTARARE-3-27-09-2013) · [Hotărârea nr. 11/2019](https://www.rauflorin.ro/legislatie/new/H_COPSI_11.2019.pdf)

| Model publicat de Colegiu | Date de acoperit în Cabinet |
| --- | --- |
| [Registrul actelor profesionale](https://copsi.ro/images/files/formulare/Registrul_de_evidenta_a_actelor_profesionale.pdf) | Număr de înregistrare, dată și oră, beneficiar, specialitate, actul profesional și concluzia sumară, datele timbrului și locul pentru semnătura beneficiarului. Modelul are o rubrică de identificare cu nume și CNP. Aplicabilitatea fiecărui câmp se stabilește pentru tipul de serviciu. |
| [Registrul contractelor](https://copsi.ro/images/files/formulare/Registrul_de_evidenta_a_contractelor_de_prestari_servicii_psihologice.pdf) | Număr și dată de înregistrare, beneficiar, referința din evidența beneficiarului persoană juridică, obiectul pe scurt și data contractului, observații. |
| [Registrul corespondenței](https://copsi.ro/images/files/formulare/Registrul_de_evidenta_a_corespondentei_profesionale.pdf) | Număr și dată, expeditor sau destinatar, referința documentului, obiectul și observațiile. |

Registrul actelor profesionale se ține electronic și pe hârtie. Pentru tipărire, Cabinet trebuie să pregătească formatul A4 orizontal, numerotarea și organizarea anuală pe cărți conform art. 2 și 4. Numerotarea fizică și formalitățile de semnare și securizare se fac potrivit aceleiași hotărâri. [Articolele 2 și 4](https://www.legistm.ro/legislatie/acte-normative/HOTARARE-3-27-09-2013)

## Idei și notițe

- **Notiță nouă** deschide un editor cu titlu opțional, salvare automată și căutare în titlu și text. Ideile generale pot fi regăsite după dată sau etichetă, fără să fie nevoie de alegerea unui client.
- **Notiță de ședință** se creează din detaliile unei ședințe încheiate. Sinteza rămâne editabilă, iar exporturile BOYA rămân accesibile alături de ea. Se poate căuta o notiță și fără a introduce diacritice.
- Transcrierile și notițele atașate ședințelor se păstrează în spațiul protejat, cu stocare locală criptată și copii de siguranță criptate care pot fi restaurate. Exportul registrelor cuprinde rubricile profesionale, iar includerea unei transcrieri într-un export cere o acțiune explicită.

### Integrarea BOYA Notra / Boya OS

În **Cabinet → Idei și notițe**, poți porni o notiță independentă prin **Importă text (.txt)**, **Importă transcrierea BOYA (.txt)** sau **Importă harta mentală BOYA (.md)**. Aceleași opțiuni sunt disponibile la **Fișiere și surse** într-o notiță existentă. După alegerea fișierului, deblochează Cabinetul, previzualizează și confirmă atașarea. Fișierul-sursă rămâne separat de textul editabil al notiței. Poți adăuga mai multe surse la aceeași idee.

1. În Boya OS, deschide înregistrarea. Exportă **transcrierea în TXT** sau **harta mentală în Markdown (.md)**, dacă opțiunea apare în versiunea BOYA folosită. Salvează fișierul local pe tabletă. [Formatele de export BOYA](https://boyaos.com/products/boya-notra-neo)
2. În Psiho Studio, deschide **Cabinet → client → Istoricul ședințelor → Deschide ședința**. Alege **Importă transcrierea BOYA (.txt)** sau **Importă harta mentală BOYA (.md)** și selectează fișierul.
3. La revenirea din selector, deblochează dacă ți se cere. Apasă **Previzualizează fișierul**, verifică numele clientului, data și conținutul și confirmă cu **Atașează la această ședință**. Același export importat din nou în aceeași ședință și la același tip rămâne o singură anexă.

Harta importată apare ca schiță Markdown cu ierarhia din sursă. Psihologul o poate consulta pentru a regăsi temele și o poate confrunta cu transcrierea. Imaginea JPEG și partajarea directă prin **Trimite către Psiho Studio** sunt extensii ulterioare.

Alegerea exportului local ține Cabinetul independent de contul BOYA și de sincronizarea cu servicii terțe. Boya OS poate procesa audio în cloud pentru funcții AI, inclusiv transcrierea. Fluxul de integrare se verifică pe un export fictiv de pe modelul folosit în cabinet. [Export și prelucrare în Boya OS](https://www.boyamic.com/support/faq/89) · [Ghidul BOYA Notra](https://boyaos.com/en-ie/products/boya-notra)

Formatul de import ales este **TXT în UTF-8**. Exemplarul furnizat confirmă că BOYA exportă diacritice, etichete pentru doi vorbitori și marcaje de timp. Fiecare intervenție începe cu eticheta vorbitorului și timpul pe aceeași linie, urmate de text. Previzualizarea afișează intervențiile în ordinea exportului și păstrează timpul și eticheta fiecăreia. Etichetele BOYA rămân generice până când psihologul le atribuie explicit un rol. Versiunea originală se păstrează separat de textul editabil.

Punctul 39 din Codul deontologic cere permisiunea clientului sau a reprezentantului legal înainte de înregistrarea audio/video. Punctele 40–42 și art. 47 din normele de aplicare ale Legii nr. 213/2004 cer protejarea datelor profesionale și păstrarea în condiții de siguranță a materialelor enumerate, inclusiv însemnările și înregistrările, cel puțin 10 ani de la încheierea relației profesionale, dacă legea nu prevede mai mult. [Codul deontologic, secțiunea E](https://spital-obregia.ro/documents/2025/06/cod%20deontologic%20psihologi.pdf#page=11) · [Normele metodologice, art. 47](https://legis.medleg.ro/legislatie/2005-norma-legii-exercitarea)

## Criterii de verificare

- În modul client nu sunt vizibile identitatea, istoricul, notițele, transcrierile sau exporturile Cabinetului.
- Testele pe HONOR folosesc clienți și conversații fictive. O transcriere în română trebuie să poată fi importată cu diacritice, regăsită în ședința corectă și păstrată la repornire. Restaurarea din backup se verifică înainte de introducerea datelor reale.
- Fluxul de înregistrare în registre și exporturile se verifică sub forma de practică aplicabilă și se compară cu formularele Colegiului înainte de utilizare profesională.

## Backup și restaurare

1. În **Cabinet → Backup și restaurare**, alege **Creează o copie criptată** și destinația fișierului. După întoarcerea din selectorul Android, deblochează Cabinetul dacă ți se cere.
2. Salvează cheia de recuperare separat, de exemplu în managerul de parole. Apasă **Am păstrat cheia. Salvează copia**. Consideră copia gata după mesajul de confirmare a scrierii și verificării.
3. Pe dispozitivul de destinație, configurează metoda de blocare a ecranului. Alege **Alege o copie de restaurat**, deschide fișierul, introdu cheia și confirmă. Datele noi se adaugă, intrările identice se recunosc, iar diferențele pentru același identificator opresc restaurarea completă, fără suprascriere.

Backupul din `0.1.0-alpha14` include pozițiile, rectificările și legăturile cu ședințele, temele și revizuirile, ședințele, clienții, jurnalele de somn, notițele cu sursele importate, anexele ședințelor și fișele. Catalogul de filme se păstrează local, separat de backup. Versiunea curentă poate deschide copiile create începând cu `0.1.0-alpha03`. Cheia necesară restaurării este generată separat pentru fiecare copie și nu este înscrisă în fișier. Importul verifică cheia și integritatea datelor înainte să modifice registrul local. Dacă două copii conțin rectificări divergente pentru aceeași poziție, restaurarea se oprește. Limita în prototip este de 8 MiB per copie și de 512 KiB per sursă TXT sau Markdown. [Selectorul Android](https://developer.android.com/training/data-storage/shared/documents-files) · [AES-256-GCM în Android](https://developer.android.com/privacy-and-security/cryptography#choose-a-recommended-algorithm)

## Lucrul cu registrele profesionale

1. În **Cabinet → Registre profesionale**, alege tipul, anul și numărul cărții. Apasă **Deschide cartea** după schimbarea anului sau a numărului.
2. Apasă **Adaugă poziție**. La prima poziție completezi și titularul și data deschiderii. Numărul propus pornește de la ultima poziție din carte și se poate ajusta înainte de salvare. Un număr poate apărea o singură dată în aceeași carte.
3. Pentru o corecție, apasă **Vezi poziția → Rectifică poziția**. Modifică datele necesare, completează motivul și salvează. Numărul rămâne același. Poziția inițială și rectificările datate se pot consulta în istoricul poziției.
4. Pentru exportul simplu, apasă **Alege destinația PDF**. După revenire și deblocare, apasă **Salvează PDF-ul de probă**. Fișierul A4 orizontal conține numai cartea aleasă, inclusiv istoricul rectificărilor. Protejează separat copia PDF, deoarece poate fi citită fără cheia Cabinetului.
5. Pentru a verifica aspectul pe hârtie, apasă **Probă pentru tipar**, alege destinația, apoi deblochează Cabinetul și apasă **Salvează proba pentru tipar**. PDF-ul are copertă, pagini numerotate continuu și o filă finală cu rubrici pentru numărul de pagini ale cărții legate, data numerotării, semnătură și parafă sau ștampilă. Numărul de pagini din PDF este indicat separat. Proba include paginile necesare pozițiilor exportate, fără să completeze automat cartea la 100 sau 200 de file. [Hotărârea nr. 3/2013, art. 2 și 4](https://www.legistm.ro/legislatie/acte-normative/HOTARARE-3-27-09-2013)

Dintr-o ședință salvată, alege **Pregătește act pentru ședință**, apoi cartea și **Adaugă act pentru ședință**. Formularul preia numele beneficiarului. Data și ora actului se verifică în câmpurile de înregistrare, separat de data ședinței afișată în antet. Completează rubricile profesionale și apasă **Salvează poziția**. Poți deschide ulterior cartea din ședință și ședința din poziția afișată în registrul general. Asocierea este disponibilă în Cabinet și în backupul criptat.

Înainte de utilizare profesională rămân de verificat aplicarea rectificărilor la evidența pe hârtie, formatul cărții tipărite și formalitățile de semnare și arhivare aplicabile formei de practică.

## Formulare pentru client

1. În **Cabinet**, selectează clientul și apasă **Formulare client**.
2. Alege contractul de psihoterapie sau acordul pentru înregistrare. Contractul include consimțământul pentru psihoterapie. Nota fixă de informare privind datele se comunică separat. Formularul preia numele din fișă. Poți salva datele cabinetului o singură dată pentru completarea formularelor viitoare. Profilul cabinetului se păstrează în registrul și backupul criptate.
3. Completează rubricile documentului. În acordul de înregistrare poți consemna separat permisiunea pentru înregistrare și pentru transcriere.
4. Apasă **Alege destinația PDF**. După revenire și deblocare, apasă **Salvează formularul PDF**, apoi deschide fișierul pentru tipărire. Protejează separat PDF-ul, deoarece poate fi citit fără cheia Cabinetului.

Formularele sunt modele editabile pentru clienți adulți. Verifică textul și datele înainte de semnare. [Modelul de referință din anexa nr. 2 la Hotărârea Colegiului nr. 1/2006](https://legis.medleg.ro/legislatie/2006-hotarare-cpr-1#:~:text=CONTRACT%20DE%20PREST%C4%82RI%20SERVICII%20PSIHOLOGICE)

## Fișa clientului și interviul inițial

În **Cabinet**, selectează un client și deschide **Fișa clientului**. În **Date de identificare** poți actualiza numele și păstra domiciliul, CNP-ul, actul de identitate și o dată de contact, după caz. Contractul preia numele, domiciliul, CNP-ul și actul de identitate din fișă.

În **Interviu inițial** poți consemna data, motivul prezentării, debutul și situațiile dificile, impactul cotidian, contextul, sprijinul și obiectivele. Întrebările sunt orientative și câmpurile de răspuns sunt opționale. Apasă **Salvează fișa** pentru a păstra completările. Fișa și interviul se stochează în registrul local și în backupul criptate. Textul interviului rămâne în fișă.

## Filmotecă

Deschide **Filmotecă** din Cabinet. Cele 15 clase apar direct în grila 3 × 5, în ordinea din Teste. Alege o clasă pentru filmele ei, apoi restrânge lista după instrument. Poți căuta direct după titlu sau temă, inclusiv fără diacritice. Asocierile după temă sunt etichetate separat de potrivirile din catalog.

În fișa filmului, **Deschide pagina filmului** deschide linkul sursă. Lista se poate consulta offline, iar paginile filmelor se deschid online. Catalogul privat se păstrează în datele locale ale aplicației.
