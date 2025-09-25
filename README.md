✅ Avancement du Projet
🔐 Module Sécurité (Backend) – Terminé et validé par toute l'équipe
*Fonctionnalités mises en place :
-Création automatique de l'administrateur

-Un compte admin est généré automatiquement à l'initialisation de l'application.

-L'admin peut se connecter directement à la plateforme.

*Gestion des instructeurs par l’admin

-L’administrateur peut créer des comptes instructeurs avec un email unique.

-Chaque instructeur peut ensuite se connecter avec son propre identifiant.

-Chiffrement des mots de passe

-Les mots de passe sont sécurisés à l’aide d’un algorithme de hachage (ex: BCrypt), garantissant qu’ils ne sont jamais stockés en clair dans la base de données.

*Gestion des Refresh Tokens

-Les refresh tokens sont stockés en base de données afin de permettre une gestion fine de l’authentification.

✅ Avantage : En cas de vol de token ou de déconnexion, il est possible d’invalider un token précis en le supprimant ou en le blacklistant. Cela améliore considérablement la sécurité par rapport à une gestion stateless uniquement côté client.

🧠 Module Quiz et Questions – Fonctionnel
-Chaque instructeur peut gérer ses propres quizzes via un système de CRUD (Create, Read, Update, Delete).

-Les questions associées à un quiz sont générées automatiquement à la création.

