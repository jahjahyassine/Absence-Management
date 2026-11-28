# STYLE_NOTES — conventions à copier de `reference/Spring-boot-the-complete-App`
1. Entités : `@Entity` + `@Table(name = "...")` + Lombok `@Getter @Setter @ToString @NoArgsConstructor @AllArgsConstructor` (jamais `@Data`), validation sur les champs (`@NotEmpty`, `@Size`, `@Min`...).
2. Injection : `@Autowired` sur un champ `private` typé par l'**interface**, nommé `xxxManager` (`@Autowired private ProduitService produitManager;`), dans les contrôleurs comme dans les managers.
3. Couche métier : interface `XService` + classe `XManager implements XService` annotée `@Service`, même package `service` (modèle `ProduitService` / `ProduitManager`).
4. Repositories : interface `extends JpaRepository<T, Long>` annotée `@Transactional` (`jakarta.transaction`), méthodes dérivées d'abord (`findByDesignationContains`), `Page<T>` + `Pageable` pour le paginé.
5. Formulaires : `@Valid` + `BindingResult` juste après ; si `bindingResult.hasErrors()` on renvoie la vue du formulaire, sinon on enregistre puis `return "redirect:..."` + message flash (Post/Redirect/Get).
6. Listes paginées : `Page<T>` + `PageRequest.of(page, taille)`, paramètres `page` (défaut 0), `taille` (défaut 6), `search` (défaut "").
7. Attributs de modèle : `items` (ou `listX`), `pages` (int[] rempli par une boucle `for`), `page`, `keyword` — et `form` / `item` / `stats` selon AGENTS §8.
8. Templates : Thymeleaf Layout Dialect, `layout:decorate="template"` + `<div layout:fragment="content">` dans chaque page, namespace `http://www.thymeleaf.org`.
9. Mise en page : Bootstrap `card` (header = navbar, body = contenu, footer = copyright), formulaire de recherche au-dessus du tableau, `ul.nav.nav-pills` avec `btn-primary` pour la page courante.
10. Assets : webjar `/webjars/bootstrap/5.3.3/css/bootstrap.min.css` et `/webjars/bootstrap/5.3.3/js/bootstrap.bundle.min.js`, aucun build front.
11. `application.properties` : `server.port=8090`, MySQL `jdbc:mysql://localhost:3306/<db>?createDatabaseIfNotExist=true`, `root` mot de passe vide, `spring.jpa.hibernate.ddl-auto=update`, `spring.thymeleaf.cache=false`.
12. Bugs à NE PAS copier : `findById(id).get()` suivi d'un test null inutile (→ `orElseThrow`), `System.out.println`, méthode morte `getByKeyword` retournant `null`.
13. Autres bugs à NE PAS copier : suppression en GET avec `onclick="confirm(...)"` (→ POST + `onclick="return confirm('...')"`), namespace `http://www.thymeleaf.com`, `spring.web.resources.static-locations=classpath:/templates`, `@Id Integer` (→ `Long`).
14. Contrôleur : reçoit la requête → appelle **une** méthode du service → remplit le `Model` → renvoie le nom de vue (aucune logique métier ni repository dans `web/`) ; UI : boutons-icônes SVG pour éditer/supprimer, mêmes tableaux et boutons partout, textes en français.
