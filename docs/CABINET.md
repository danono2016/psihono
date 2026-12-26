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
- **Adaugă transcriere** inserează textul pregătit de psiholog prin lipire sau import de fișier `.txt`. Pentru o conversație din cabinet, psihologul alege ședința și confirmă asocierea. Transcrierea rămâne accesibilă din istoricul ședinței, lângă observațiile și ideile sale, cu textul importat păstrat ca sursă și un spațiu editabil pentru sinteză și idei de lucru. Funcția se limitează la preluarea textului.
- Transcrierile și notițele atașate ședințelor se păstrează în spațiul protejat, cu stocare locală criptată și copii de siguranță criptate care pot fi restaurate. Exportul registrelor cuprinde rubricile profesionale, iar includerea unei transcrieri într-un export cere o acțiune explicită.

### Integrarea BOYA Notra / Boya OS

Psihologul înregistrează și transcrie în Boya OS, apoi folosește **Partajează → Psiho Studio** când aplicația oferă partajare Android sau salvează exportul `.txt` și alege **Importă din BOYA** în Cabinet. După deblocare, vede o previzualizare, alege ședința și confirmă. Textul păstrează diacriticele și orice etichete de vorbitori prezente în export. Același fișier poate fi preluat de pe tabletă chiar dacă partajarea directă nu apare în Boya OS.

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

Fișierul din `0.1.0-alpha03` conține clienții și ședințele încheiate cu răspunsurile salvate. Cheia necesară restaurării este generată separat pentru fiecare copie și nu este înscrisă în fișier. Importul verifică cheia și integritatea datelor înainte să modifice registrul local. Limita în acest prototip este de 8 MiB per fișier. [Selectorul Android](https://developer.android.com/training/data-storage/shared/documents-files) · [AES-256-GCM în Android](https://developer.android.com/privacy-and-security/cryptography#choose-a-recommended-algorithm)
