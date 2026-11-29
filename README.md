# RideCrew

Application Android pour organiser des sorties moto en groupe : invitations, alarme de départ, carte du groupe,
détection de chute.

> **Étape actuelle : TP1 (module Développement Mobile, Pr. Oussahi).** Ce TP est consacré aux **interfaces graphiques**.
> L'application est en **Java + XML (Empty Views Activity)** avec des **données fictives** codées en dur.
> La base de données, les traitements asynchrones et les API Android seront intégrés aux étapes suivantes.

## Ouvrir et lancer

1. Android Studio (version récente, le projet utilise AGP 9.5 et compileSdk 37.2) : **File > Open** et choisir ce dossier.
2. Laisser la synchronisation Gradle se terminer (Android Studio propose d'installer la plateforme SDK 37.2 si besoin).
3. Lancer sur un émulateur ou un téléphone (Android 8.0 minimum, `minSdk 26`).

En ligne de commande :

```bash
./gradlew assembleDebug        # app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest    # tests unitaires
./gradlew lintDebug            # analyse statique
```

`local.properties` (non versionné) doit contenir `sdk.dir=...`. Android Studio le crée tout seul.

## Où sont les éléments demandés par le TP1

| Exigence du TP1 | Où la trouver |
|---|---|
| Projet Empty Views Activity, Java, XML | `app/src/main/java/com/ridecrew/app/**`, `app/src/main/res/layout/` |
| Plusieurs activités | 18 activités dans `activity/` (voir la fiche de conception) |
| Composants : TextView, EditText, Button, ImageView, RadioButton, CheckBox, Spinner | `activity_auth` (ImageView), `activity_history` (RadioButton, RatingBar), `activity_pre_ride_check` (CheckBox), `activity_plan_ride` (Spinner, AutoCompleteTextView) |
| Conteneurs : LinearLayout, ConstraintLayout, FrameLayout, TableLayout | ConstraintLayout : `activity_alarm`. TableLayout : `activity_history`, `activity_pre_ride_check`, `activity_live_ride`. FrameLayout : `activity_live_ride`, `activity_map` |
| Données fictives dans le code Java | `data/FakeData.java` |
| ListView / Spinner + ArrayAdapter, sélection, rafraîchissement | `adapter/*`, `notifyDataSetChanged()` dans chaque activité (contacts, amis, sorties, membres, historique) |
| Navigation par `Intent` | Toutes les activités, clés dans `util/Extras.java` |
| `setOnClickListener()` et autres écouteurs | Partout ; `OnTouchListener` pour le SOS, `OnCheckedChangeListener`, `OnItemClickListener` |
| `putExtra()` / `getStringExtra()` | `PlanRideActivity` → `RoutePreviewActivity` (MODE, DESTINATION), retour par `setResult` ; `RIDE_ID` vers les écrans de sortie |
| Boutons de navigation et de retour | Flèche de la Toolbar (`BaseActivity`) et bouton retour du système |
| `strings.xml` et `colors.xml` | `res/values/strings.xml`, `res/values/colors.xml` (aucun texte en dur dans les layouts) |
| Ressources `drawable` et au moins une ressource shape | `res/drawable/bg_*.xml` (shape, selector, layer-list), `ic_logo.xml`, `ic_arrow_back.xml` |
| Thème cohérent | `Theme.RideCrew` dans `res/values/styles.xml` (sombre uniquement) |
| Toolbar avec le titre de l'écran | `view_toolbar.xml`, installée par `BaseActivity` |
| Menu d'options avec au moins 2 actions | `menu_home.xml` (3 actions), `menu_friends.xml`, `menu_chat.xml`, `menu_details.xml` |
| `PopupMenu` | Contacts, amis, membres d'une sortie (serre-file), signaux rapides |
| `AlertDialog` | Déconnexion, blocage, suppression d'un contact, annulation d'une sortie, fin de sortie... |
| `DatePickerDialog` et `TimePickerDialog` | `PlanRideActivity` et reprogrammation dans `RideDetailsActivity` |
| Cycle de vie (`onStart`, `onResume`, `onPause`, `onStop`, `onDestroy`) | `ChatActivity` : traces Logcat avec le filtre `RideCrewLifecycle` |
| Test de rotation | Voir ci-dessous |
| En-tête de commentaire dans chaque fichier Java et XML | Tous les fichiers, avec `Responsable(s)` à renseigner (voir ci-dessous) |

### Test du changement d'orientation (ChatActivity)

1. Ouvrir une conversation, taper un message **sans l'envoyer**, puis faire pivoter l'appareil.
2. Dans Logcat (filtre `RideCrewLifecycle`) on observe `onPause, onStop, onSaveInstanceState, onDestroy (changement de configuration=true)`
   puis `onCreate (recreation=true), onStart, onResume`.
3. Le brouillon est conservé (sauvegardé dans `onSaveInstanceState`) et la liste des messages réapparaît (données statiques).

## Renseigner les responsables

Chaque fichier Java et XML contient un en-tête avec `Nom Prénom` comme valeur provisoire. Pour le remplacer partout d'un coup,
utiliser **Edit > Find > Replace in Files** dans Android Studio (texte exact `- Nom Prénom`), en remplaçant par un ou plusieurs
noms, un par ligne si le fichier a plusieurs responsables.

## Démo rapide sans compte

Au premier lancement, l'écran de connexion accepte n'importe quel e-mail valide et un mot de passe non vide
(les données sont fictives). Dans **Profile > Privacy and maps** (build debug), la section *Debug* permet de
simuler un crash, de programmer une alarme dans 1 minute et de lancer une sortie simulée.

## Structure

```
app/src/main/java/com/ridecrew/app/
  activity/   18 activités + BaseActivity (design commun)
  adapter/    ArrayAdapter : contacts, amis, sorties, messages, membres, routes, historique
  data/       FakeData : données fictives
  model/      Ride, Member, Friend, EmergencyContact, ChatMessage, RouteOption, HistoryEntry
  receiver/   AlarmReceiver (alarme de départ)
  util/       Fmt, Prefs, Extras, Ui, BottomNav, AlertSound
  view/       SlideToConfirmView, RideMapView, GradientBackground, NonScrollListView
app/src/main/res/
  layout/ menu/ drawable/ values/ font/ mipmap-anydpi-v26/
```

## Design

Reproduit la maquette « Dark Crimson » : fond en dégradé à 160°, cartes `#150D10`, bordeaux `#641220`, rose poudre `#D4939E`,
polices Space Grotesk (titres) et Inter (texte), icônes Material Symbols (outlined), cibles tactiles d'au moins 48dp.
Tous les jetons sont dans `res/values/colors.xml` et `dimens.xml`. Voir `DECISIONS.md` pour les choix et les écarts.

## Étapes suivantes du projet (hors TP1)

Base de données Firebase (Auth + Firestore), traitements asynchrones (service de sortie, localisation toutes les 2 s),
API Android (SMS, capteurs pour la détection de chute, alarmes), routage OpenRouteService et météo Open-Meteo, carte osmdroid.
Une première version Kotlin + Compose de ces parties existe sur la branche git `compose-prototype`.
