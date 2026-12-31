# Viree 🏍️

Application Android pour organiser des sorties à moto en groupe, rester en contact pendant le trajet et alerter ses proches en cas de chute.

> Projet universitaire de développement mobile. Cette version est un prototype d'interface : les données sont fictives.

## Fonctionnalités

- **Compte et profil** : inscription, profil du motard, contacts d'urgence, amis
- **Planification** : destination, date, invitations et cinq modes de route (rapide, montagne, calme, sinueux, hors-piste)
- **Groupe** : rôles (leader, serre-file, membre), chat et signaux rapides
- **Avant le départ** : météo, batterie, carburant et équipement
- **Pendant la sortie** : carte du groupe, vitesse, heure d'arrivée et bouton SOS
- **Sécurité** : écran d'alerte de chute avec compte à rebours
- **Après la sortie** : historique, statistiques et note de la route

## Technologies

- Java 17 et layouts XML
- Android 8.0 minimum (API 26)
- AndroidX (AppCompat, ConstraintLayout)
- SharedPreferences pour les réglages
- Gradle (Kotlin DSL)

## Structure du code

| Package | Rôle |
|---|---|
| `activity` | Écrans de l'application |
| `adapter` | Adaptateurs des listes |
| `model` | Classes métier (sortie, membre, message...) |
| `data` | Données fictives |
| `receiver` | Réception de l'alarme de départ |
| `util` | Outils communs |
| `view` | Vues personnalisées |

## Installation

```bash
git clone https://github.com/SoulyMarket/Viree.git
```

1. Ouvrir le dossier dans une version récente d'Android Studio.
2. Attendre la synchronisation Gradle.
3. Lancer l'application sur un émulateur ou un téléphone.

## État du projet

La connexion, le GPS, la carte, les itinéraires, la météo, le chat, la détection de chute et l'envoi des SMS sont simulés.

**Prochaines étapes prévues :** Firebase, osmdroid, OpenRouteService, Open-Meteo et SmsManager.

## Équipe

- Ismail Ibourane
- Mohamed Reda Meskine
- Soulimane Toufiq
- Mhmed Bentoumia
