### Prérequis

Assurez-vous d'avoir les versions suivantes des logiciels installées sur votre système :

- git
- Maven
- MySQL 8.0 (https://quest-docs.aderivatives.com/books/migrating-from-mysql-57-to-mysql-80/page/upgrade-mysql-from-57-to-80)
- Oracle JDK 17 (sudo apt install openjdk-17-jdk)
- Node V18.20.6
- Angular V17.3.12 (npm install -g @angular/cli@17.3.12)

### Configuration de Spring Boot et MySQL

1. `(Optionel)` Ouvrez le fichier `.bashrc` en utilisant la commande suivante :
   sudo gedit ~/.bashrc
   Ensuite, ajoutez le contenu suivant à la fin du document :

   force_color_prompt=yes  
   color_prompt=yes  
   parse_git_branch() {  
   git branch 2> /dev/null | sed -e '/^[^*]/d' -e 's/* \(.*\)/(\1)/'  
   }  
   if [ "$color_prompt" = yes ];  
   then PS1='${debian_chroot:+($debian_chroot)}\[\033[01;32m\]\u@\h\[\033[00m\]:\[\033[01;34m\]\w\[\033[01;31m\]$(parse_git_branch)\  [\033[
   00m\]\$ '  
   else  
   PS1='${debian_chroot:+($debian_chroot)}\u@\h:\w$(parse_git_branch)\$ '  
   fi  
   unset color_prompt force_color_prompt

   Enregistrez et quittez le fichier.

2. Créez un `Personal Access Token` :

   GitLab > Edit Profile > Access Tokens

3. Clonez le projet :

   git clone <URL_du_projet>

4. Vérifiez que vous êtes sur la branche 'intégration' sinon :

   git checkout integration

5. Mettez à jour votre dépôt local avec les dernières modifications :

   git pull

6. Créez une base de données nommée `quest_si` dans MySQL.

7. Créez une base de données nommée `auditTest` dans MySQL.

`PS:` pour plus d'instructions sur l'activation de l'audit:
https://quest-docs.aderivatives.com/books/audit-guide/page/activating-audit-in-quest-with-a-new-database

8. Dans le dossier `installation`, exécutez le script suivant, en remplaçant "username" par votre nom d'utilisateur Ubuntu :

   mysql -u username -p quest_si < quest_si.sql

9. Copiez le fichier `application-dev.properties` depuis le dossier `installation` vers `src/main/resources`.

10. Remplacez les champs `username` par votre nom d'utilisateur Ubuntu et `your_pw` par votre mot de passe MySQL dans le fichier
    `application-dev.properties` :

    spring.datasource.username=your_username  
    spring.datasource.password=your_pw

11. Dans le répertoire `home`, créez le dossier `upload` :

    sudo mkdir /upload

12. Dans le répertoire `/var`, créez le dossier `africinvest_config` et attribuez les autorisations nécessaires :

    sudo mkdir /var/africinvest_config  
    sudo chmod 777 /var/africinvest_config

13. Créez les fichiers `affinity.properties`, `database.properties`, et `application.properties`, ainsi que le fichier `smtp.properties` :

    sudo touch /var/africinvest_config/affinity.properties  
    sudo touch /var/africinvest_config/database.properties  
    sudo touch /var/africinvest_config/application.properties  
    sudo touch /var/africinvest_config/smtp.properties

14. Modifiez le fichier `affinity.properties` :

    sudo nano /var/africinvest_config/affinity.properties

15. Copiez le contenu suivant dans le fichier et enregistrez les modifications :

    affinity.apiKey=sLsDH9Eah5zEW2r-lM2PMnn0Q4ZOYnHCiDvJy1CtXIQ  
    affinity.defaultUserLogin=affinityIntegration  
    affinity.webhookApplicationUrl=http://51.83.46.250:8088/affinity/tasks/

16. Créez le répertoire `quest` sous le répertoire `var/log` :

    sudo mkdir /var/log/quest  
    sudo chmod 777 /var/log/quest

17. Dans IntelliJ, cliquez sur "Project Structure" et régler SDK sur 17 puis cliquez sur "Run", "Edit Configuration". Tapez "dev" dans le
    champ "Active Profiles".

18. mvn clean install.

19. Lancez le projet.

### Configuration Angular

1. Installez les dépendances Node.js :

   npm install

2. Dans le dossier `quest-pe/src/main/ngfrontend/ngerp-v2`, exécutez les commandes suivantes :

   export NODE_OPTIONS=--max_old_space_size=8192  
   export NODE_ENV=iandp  
   npm run-script build

3. Exécutez les commandes suivantes pour lancer main app :

   export NODE_OPTIONS=--max_old_space_size=8192  
   ng serve

3. Exécutez les commandes suivantes lancer login app:  
   ng serve login-app
