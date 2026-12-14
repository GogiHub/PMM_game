# Pravi majstor s mora (PMM)
Klasična Snake igra za Android. Plavo-bijeli morski pas raste jedući tamnosive magarčiće s crveno-plavim šalom. Nakon svakog zalogaja prikazuje se **KME!**. Udar u rub završava igru porukom **Bravo, najeo si se dovoljno!**. Rekord se sprema lokalno.

## Kako dobiti PMM.apk
1. Otvorite novi **javni ili privatni GitHub repository**.
2. Prenesite **sadržaj ove ZIP datoteke** u korijen repozitorija i napravite commit/push.
3. U GitHubu otvorite **Actions > Build PMM APK > Run workflow** (ili pričekajte automatski build nakon push-a).
4. Po završetku otvorite izvršavanje i preuzmite artifact **PMM**. U njemu je **PMM.apk**.
5. Instalirajte APK na Android uređaj (dopustite instalaciju iz tog izvora ako sustav zatraži).

Za lokalni build potreban je Android SDK 35, JDK 17 i Gradle 8.9: `gradle :app:assembleDebug`.

## Kontrole
Povucite prst gore/dolje/lijevo/desno. Dodirnite ekran za početak ili novu igru. Zvuk se uključuje/isključuje tipkom gore desno.

## Glazba
Uključena je **originalna jednostavna napeta instrumentalna melodija** generirana tonovima u aplikaciji, a ne zaštićena glazba iz filma *Ralje*.
