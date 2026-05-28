# LAB12 — Localisation Temps Réel via GPS, Envoi des Coordonnées vers un Serveur Distant et Affichage sur Google Maps

<p align="center">
  <strong>Programmation Mobile — Android avec Java</strong><br>
  Application Android de géolocalisation avec backend PHP/MySQL et visualisation cartographique
</p>

---

## Présentation

Ce projet a pour objectif de développer une application Android complète capable de :

- Détecter la position géographique d'un smartphone en temps réel
- Envoyer les coordonnées vers un serveur distant via HTTP POST
- Enregistrer les positions dans une base de données MySQL
- Afficher toutes les positions enregistrées sur une carte Google Maps
- Gérer les permissions Android et l'état du GPS

---

## Architecture du Projet

```text
LocalisationGPS/
│
├── app/                          → Application Android
│   ├── MainActivity.java         → GPS + Envoi serveur
│   └── MapsActivity.java         → Affichage Google Maps
│
├── localisation/                 → Backend PHP/MySQL
│   ├── classe/
│   │   └── Position.php          → Modèle Position
│   ├── connexion/
│   │   └── Connexion.php         → Connexion PDO MySQL
│   ├── dao/
│   │   └── IDao.php              → Interface CRUD
│   ├── service/
│   │   └── PositionService.php   → Logique métier
│   ├── createPosition.php        → API insertion
│   └── showPositions.php         → API lecture
│
├── demo_lab12.mp4                 → Vidéo démonstration
│
└── README.md
```

---

## ⚙Technologies Utilisées

### Partie Mobile (Android)

| Technologie | Version | Utilisation |
|---|---|---|
| Java | 11+ | Langage principal |
| Android Studio | Giraffe+ | IDE |
| Google Maps SDK | 18.2.0 | Affichage cartographique |
| Google Location Services | 21.0.1 | Géolocalisation |
| Volley | 1.2.1 | Requêtes HTTP |
| Material Design | 1.9.0 | Interface utilisateur |

### Partie Backend (Serveur)

| Technologie | Version | Utilisation |
|---|---|---|
| PHP | 7.4+ | Langage serveur |
| MySQL | 5.7+ | Base de données |
| PDO | - | Accès sécurisé à MySQL |
| Apache | 2.4+ | Serveur web |
| XAMPP | 8.x | Environnement local |

---

## Fonctionnalités

| # | Fonctionnalité | Description | Statut |
|---|---|---|-|
| 1 | Récupération GPS | Position en temps réel ||
| 2 | Affichage coordonnées | Latitude, longitude, altitude, précision ||
| 3 | Envoi HTTP POST | Transmission au serveur PHP | |
| 4 | Insertion MySQL | Stockage en base de données | |
| 5 | Google Maps | Affichage de toutes les positions ||
| 6 | Gestion permissions | Runtime permissions Android | |
| 7 | État GPS | Détection et dialogue d'activation | |

---

## Permissions — `AndroidManifest.xml`

```xml
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.READ_PHONE_STATE" />

<!-- Pour les requêtes HTTP en clair -->
<application android:usesCleartextTraffic="true" ...>
```

## 🖥Backend PHP

```text
localisation/
│
├── classe/
│   └── Position.php          → Modèle Position (getters/setters)
│
├── connexion/
│   └── Connexion.php         → Connexion PDO à MySQL
│
├── dao/
│   └── IDao.php              → Interface CRUD standard
│
├── service/
│   └── PositionService.php   → Implémentation CRUD
│
├── createPosition.php        → API d'insertion (POST)
│
└── showPositions.php         → API de lecture (GET/POST)
```



### 5. Lancement de l'application

- Connecter le téléphone au même Wi-Fi que le PC
- Activer le GPS sur le téléphone
- Accepter les permissions de localisation
- L'application envoie automatiquement les positions

---

## Concepts Utilisés

- Android GPS & LocationManager
- Runtime Permissions Android
- Volley HTTP
- Google Maps SDK
- PHP Orienté Objet & PDO
- MySQL
- Architecture Client/Serveur

---

## Auteure

**Chaimaa ELGADAOUI**  
Cours : Programmation Mobile — Android avec Java  
Laboratoire : TP12 — GPS, PHP/MySQL et Google Maps
