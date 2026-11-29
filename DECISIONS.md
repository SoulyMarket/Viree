# Décisions

Choix faits sans poser de question, avec la raison. Les plus importants d'abord.

## Pile technique : le TP1 remplace le cahier des charges initial

- **Java + XML (vues), pas Kotlin + Compose.** Le sujet du TP1 impose *Empty Views Activity, Java, XML*, `ListView`/`ArrayAdapter`,
  `Intent`, etc. Le premier cahier des charges demandait Kotlin + Compose + Firebase ; le TP1 a priorité pour le projet rendu.
  Le travail Kotlin/Compose (thème, composants, authentification Firebase, contacts, amis, permissions, dépôts de sorties) est conservé
  dans la branche git **`compose-prototype`** et dans l'historique.
- **Interfaces seulement, données fictives.** Le TP1 écarte base de données, asynchrone et API Android. `data/FakeData.java` simule tout.
  Les parties réelles (Firebase, service de localisation, détection de chute, SMS, ORS, Open-Meteo, osmdroid) viendront aux étapes suivantes
  et se brancheront derrière les mêmes écrans.
- **Quelques API Android sont déjà là** parce qu'elles sont peu coûteuses et utiles pour la démo : sonnerie et vibration sur le flux alarme,
  `AlarmManager.setAlarmClock`, écran par-dessus le verrouillage, niveau de batterie réel, sélecteur de contacts, partage de texte.
  Aucune n'est requise par le TP1 ; elles peuvent être retirées sans effet sur le reste.

## Nombre d'activités

- **18 activités** (+ `BaseActivity` abstraite). Connexion et inscription partagent `AuthActivity` (le cahier des charges parle d'un
  seul écran « Sign up / Log in »). Le détail d'une sortie passée est un panneau de `HistoryActivity`, pas une activité séparée.

## Design

- Les jetons de couleur viennent de la maquette **et** de la liste du cahier des charges ; en cas d'écart (par exemple la bordure
  `#3D222A` de la maquette), la liste du cahier des charges gagne. Aucune couleur en dur dans les layouts.
- **Polices :** Inter en trois fichiers statiques (400, 500, 600) et Space Grotesk Bold statique (700) fonctionnent dès Android 8.
  Space Grotesk n'a pas de fichier statique 600 : sur Android 9+ les titres de section (`Text.Section17`, `values-v28`) utilisent la
  police variable au poids exact 600 ; sur Android 8 ils s'affichent en 700. `fontVariationSettings` n'existe qu'à partir de l'API 28.
- **Icônes :** police *Material Symbols Outlined* (≈ 10 Mo) affichée par ligature (`TextView`, style `Text.Symbol`). Choisie pour avoir
  les vraies icônes « Symbols » sans dépendance. Pour alléger l'APK, on peut la remplacer par un sous-ensemble.
- **Cibles tactiles ≥ 48dp** partout (boutons, puces, lignes de liste, interrupteurs). Les boutons secondaires de la maquette font 44px :
  ils sont passés à 48dp.
- **Toolbar :** son titre (26sp, Space Grotesk) remplace le grand titre de la maquette, ce qui satisfait le TP1 sans doublon.
- **Carte :** `RideMapView` dessine une carte stylisée en code (routes 7dp `#963849`, point utilisateur blanc avec anneau bordeaux).
  C'est un substitut visuel : osmdroid viendra plus tard. Le décor routier est identique à celui de la maquette.
- **Pas d'émoji.** Pas de thème clair (`Theme.RideCrew` est sombre uniquement).

## Comportements

- **« Share live location »** n'est activable que pendant une sortie : hors sortie l'interrupteur est désactivé et indique pourquoi.
- **Leader qui quitte :** le bouton devient « Cancel ride » (annule pour tout le groupe) au lieu de « Leave ride ».
- **« Start ride »** reste désactivé jusqu'à 15 minutes avant l'heure. Pour la démo, le menu d'options du détail contient
  *Demo: start in 10 minutes*.
- **Reprogrammer** remet les statuts `confirmed` et `missed` à `accepted` (chacun doit reconfirmer) et ajoute un message système.
- **Alarme :** sans réponse au bout de 10 minutes le statut devient `missed` et un message système est ajouté au chat.
- **Test d'alarme debug :** `AlarmManager.setAlarmClock` n'exige pas la permission « alarmes exactes ».
- **SMS :** le test d'alerte et l'alerte de crash sont *simulés* (boîte de dialogue) au TP1 ; l'envoi réel utilisera
  `SmsManager` quand les API Android seront au programme. Google Play exigerait une déclaration pour la permission SMS ; l'application est
  distribuée en APK pour un projet scolaire.
- **Sélecteur de contacts :** `Intent.ACTION_PICK` sur les numéros de téléphone. L'application ne reçoit qu'une seule ligne
  (nom et numéro) et n'a donc pas besoin de `READ_CONTACTS`. (`ActivityResultContracts.PickContact` est une classe finale ; on
  utilise directement l'intention équivalente pour choisir le numéro exact.)
- **Cartes hors ligne :** le téléchargement de régions n'est pas implémenté, les tuiles publiques d'OpenStreetMap l'interdisent.
  Il faudrait un fournisseur qui l'autorise (par exemple MapTiler). L'écran affiche une taille de cache fictive et un bouton pour l'effacer.
- **« Smart route » :** les routes affichées sont fictives. Le futur calcul sera une notation par règles (durée, dénivelé, virages,
  routes non revêtues, routes principales), pas de l'apprentissage automatique ; l'interface le dit.

## Environnement

- **SDK :** compileSdk 37.2 (dernière version stable, exigée par les bibliothèques récentes), targetSdk 37, minSdk 26.
- **Outils :** AGP 9.5.3, Gradle 9.9.3, JDK 21. Installés hors du projet dans `C:\Users\souly\devtools` (JDK, SDK Android, Gradle).
- **Android Studio :** utiliser une version récente compatible avec AGP 9.5.
- **Clés :** aucune clé dans le dépôt. `local.properties` et `google-services.json` sont ignorés par git. La clé OpenRouteService
  (`ORS_API_KEY`) sera lue depuis `local.properties` à l'étape du routage.
- **Responsables des fichiers :** les en-têtes contiennent `Nom Prénom` en attendant les vrais noms (voir README).
