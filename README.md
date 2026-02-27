Modul Detectie, Distanta si Orientare
Pe scurt, aplicatia face urmatoarele lucruri:

Cand atingi un obiect pe ecran, aplicatia il recunoaste si il urmareste.
Afiseaza pe ecran orientarea telefonului (unghiurile Pitch, Roll, Yaw) pentru a fi folosite la randarea 3D, plus o distanta estimata pana la obiect.
Daca obiectul iese din cadru, informatiile dispar de pe ecran. Cand revine in cadru, reapar (cand este redetectat)


Cum functioneaza pe scurt
Proiectul e impartit in 4 fisiere, fiecare cu o singura responsabilitate:

MainActivity.kt — punctul de intrare. Cere permisiuni, porneste camera si conecteaza toate modulele intre ele. Trimite atingerile ecranului catre analizator si actualizeaza interfata cu rezultatele primite.
ObjectDetectionAnalyzer.kt — analizeaza fiecare cadru video folosind ML Kit. Cand utilizatorul atinge un obiect, il blocheaza prin tracking ID si il urmareste. Calculeaza distanta estimata si pozitia obiectului pe ecran (Stanga / Centru / Dreapta).
OrientationSensor.kt — citeste orientarea fizica a telefonului prin senzorul de rotatie si o transforma in trei unghiuri: Pitch, Roll, Yaw.
OverlayView.kt — un strat transparent desenat peste camera, pe care apare chenarul verde in jurul obiectului urmarit.


Cum se scoate chenarul verde?
Pentru testare, aplicatia pune un patrat verde peste obiectul urmarit.

Pentru dezactivare (in fisierul 'OverlayView.kt'):
private val ENABLE_DRAWING = false;

Datele textuale vor continua sa apara normal.

De ce distanta e doar o estimare
Distanta afisata este calculata in functie de cati pixeli ocupa obiectul pe ecran. Pentru ca folosesc o camera 2D si nu stiu dinainte cat de mare este obiectul in viata reala (in centimetri), e imposibil sa calculez o distanta perfect exacta. Totusi, estimarea reactioneaza logic la miscare: numarul scade cand te apropii de obiect si creste cand te indepartezi de el.

Permisiuni necesare

CAMERA — pentru accesul la camera foto/video
