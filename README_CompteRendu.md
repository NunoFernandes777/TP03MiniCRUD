## TP 03 JavaFX - Compte Rendu

### Architecture choisie

Le projet suit une architecture simple en couches :

- `SupportTicket` represente le modele metier d'un ticket de support.
- `DatabaseManager` centralise la connexion SQLite et l'initialisation de la base.
- `TicketDao` definit le contrat d'acces aux donnees.
- `SQLiteTicketDao` implemente ce contrat avec JDBC et SQLite.
- `TicketPersistenceService` sert de couche intermediaire entre l'interface et le DAO.
- `TicketPersistenceApp` contient l'interface JavaFX et les interactions utilisateur.
- `TicketExporter` gere l'export des tickets au format CSV.

Cette separation permet de distinguer clairement :

- la logique metier,
- la persistance des donnees,
- la logique d'interface,
- les utilitaires annexes comme l'export.

### Role du DAO

Le DAO (`Data Access Object`) a pour role d'isoler tout le code SQL du reste de l'application.

Dans ce projet, `SQLiteTicketDao` prend en charge :

- l'insertion d'un ticket,
- la lecture de tous les tickets,
- la recherche par identifiant,
- la recherche par mot-cle dans le titre ou le nom du client,
- la mise a jour,
- la suppression d'un ticket,
- la suppression complete de la table.

Grace a cette couche, l'interface JavaFX ne manipule pas directement SQL. Elle passe par `TicketPersistenceService`, qui utilise ensuite le DAO.

### Fonctionnement global du CRUD

Le fonctionnement du CRUD est le suivant :

#### Creation

- L'utilisateur remplit le formulaire dans l'interface.
- En cliquant sur `Add`, un objet `SupportTicket` est cree.
- Le service appelle `dao.insert(...)`.
- Le ticket est enregistre dans `tickets.db`.
- La liste observable est rechargee et le `TableView` se met a jour.

#### Lecture

- Au lancement, `DatabaseManager.initializeDatabase()` cree la base et la table si necessaire.
- `TicketPersistenceService` recharge les tickets avec `refresh()`.
- Le `TableView` affiche directement `service.getTickets()`.

#### Mise a jour

- L'utilisateur selectionne une ligne du tableau.
- Le formulaire est automatiquement rempli avec les valeurs du ticket.
- Apres modification, le bouton `Update` reconstruit un `SupportTicket` avec le meme `id`.
- Le DAO met a jour les colonnes correspondantes en base.
- La liste est rechargee.

#### Suppression

- L'utilisateur selectionne un ticket.
- Le bouton `Delete` appelle `service.deleteTicket(id)`.
- Le ticket est supprime de la base puis la table est rafraichie.

### Fonctionnalites realisees

Les fonctionnalites suivantes ont ete implementees :

- creation automatique de la base `tickets.db`,
- creation automatique de la table `support_tickets`,
- ajout d'un ticket via formulaire,
- affichage des tickets dans un `TableView`,
- persistance des tickets entre deux lancements,
- selection d'un ticket dans la table,
- remplissage automatique du formulaire depuis la selection,
- modification d'un ticket existant,
- suppression d'un ticket,
- suppression complete des tickets via le service,
- recherche par mot-cle sur le titre ou le nom du client,
- export des tickets vers `exports/tickets_export.csv`,
- chargement du fichier CSS `ticket-persistence.css`,
- tests simples pour le DAO,
- tests simples pour le service.

### Tests realises

Deux classes de test simples ont ete ajoutees :

- `TicketDaoTests`
- `TicketPersistenceServiceTests`

Ces tests verifient notamment :

- l'initialisation de la base,
- l'insertion d'un ticket,
- la generation d'identifiant,
- la lecture avec `findAll()`,
- la mise a jour,
- la suppression,
- le contenu de la liste observable du service,
- la recherche,
- `deleteAllTickets()`.

### Export CSV

L'export CSV est gere par `TicketExporter`.

Le fichier genere est :

- `exports/tickets_export.csv`

Le fichier contient :

- une ligne d'en-tete CSV,
- une ligne par ticket,
- les champs `id`, `title`, `customer_name`, `priority`, `created_at`, `description`, `urgent`, `status`.

### Difficultes rencontrees

Plusieurs points ont demande de l'attention :

- bien separer le role de l'application JavaFX, du service, et du DAO,
- convertir correctement les types entre Java et SQLite,
- gerer `LocalDate` en stockage texte dans SQLite,
- rafraichir la liste observable apres chaque operation CRUD,
- connecter correctement la recherche au `TableView`,
- harmoniser le nom du fichier exporte en `tickets_export.csv`.

### Ameliorations possibles

Le projet pourrait etre ameliore de plusieurs manieres :

- ajouter de vrais tests unitaires JUnit,
- utiliser `PropertyValueFactory` ou des proprietes JavaFX dediees,
- ajouter des boites de dialogue de confirmation avant suppression,
- gerer les erreurs utilisateur avec des alertes JavaFX,
- permettre le choix du chemin d'export CSV,
- ajouter un filtrage plus avance,
- utiliser FXML pour separer davantage la vue et le code,
- ajouter une validation de saisie plus complete.

### Livrables presents

Les elements suivants sont presents dans le projet :

- `src/main/java/com/example/tp3/SupportTicket.java`
- `src/main/java/com/example/tp3/DatabaseManager.java`
- `src/main/java/com/example/tp3/TicketDao.java`
- `src/main/java/com/example/tp3/SQLiteTicketDao.java`
- `src/main/java/com/example/tp3/TicketPersistenceService.java`
- `src/main/java/com/example/tp3/TicketExporter.java`
- `src/main/java/com/example/tp3/TicketPersistenceApp.java`
- `src/main/java/com/example/tp3/TicketDaoTests.java`
- `src/main/java/com/example/tp3/TicketPersistenceServiceTests.java`
- `src/main/resources/com/example/tp3/ticket-persistence.css`
- `tickets.db`
- `exports/tickets_export.csv`

