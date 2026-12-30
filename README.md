# Bookkeeper and Vallterra Wiki

Two Spring Boot applications share the same PostgreSQL database and the services, repositories, jOOQ models
and Flyway migrations in [backend](backend). Each application has its own process, domain, login and session.

| Application | Run from the repository root | Local URL | Production domain |
| --- | --- | --- | --- |
| Bookkeeper, the Vaadin management interface | `./gradlew :bootRun` | [Port 9696](http://localhost:9696) | `bookkeeper.vallterra.wiki` |
| [Vallterra Wiki](wiki), the public site | `./gradlew :wiki:bootRun` | [Guide to Eldoor](http://localhost:9001/notes/vallterra/grendoor/eldoor/Guide.md) | [vallterra.wiki](https://vallterra.wiki) |

## Local development

Use JDK 25, Node.js 22 with npm, PostgreSQL 17 and Docker for the integration tests. On Windows, use
`.\gradlew.bat` in place of `./gradlew`. Import the root Gradle project in IntelliJ and enable annotation processing.
Use the separate BookkeeperApplication and WikiApplication run configurations.

**Compiling either app cleans the generation database.** Before running Gradle, verify that
`gen.db.url` points to a disposable database. It defaults to `jdbc:postgresql://127.0.0.1:5432/vallterra_gen`.
The build connects as `bookkeeper`. The [generation setup script](db-init/init_vallterra_gen.sql) drops and
recreates that database. Use it only in an isolated development PostgreSQL cluster.

```sh
./gradlew clean build
./gradlew test
./gradlew :bootJar :wiki:bootJar
```

For a separate local generation instance, pass the URL on each invocation, for example
`./gradlew "-Dgen.db.url=jdbc:postgresql://127.0.0.1:5433/vallterra_gen" test`.

The application database defaults to `vallterra` on port 5432. Use a development copy with its own roles,
wiki accounts, characters and access rules. Both apps apply migrations on startup in the default profile.
An empty database has no campaign data or public note permissions. The wiki uses the existing `Guest`
account and `casbin_rule` entries to decide which notes to show.

## Wiki content

- Edit [Markdown notes](wiki/src/main/resources/wiki/notes) and [FreeMarker templates](wiki/src/main/resources/wiki/templates)
  in this repository. Rebuild and restart the wiki to pick up packaged content changes.
- Edit the [HTMX frontend](wiki/frontend) in `wiki/frontend/src`. Gradle runs npm and webpack during
  `:wiki:processResources`. Full pages include the compiled CSS directly to save a round trip on mobile.
  HTMX fragments omit those styles. The script and icon font have content hashes in their URLs.
  The bundled [Material Symbols subset](https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:opsz,wght,FILL,GRAD@24,400,0,0&icon_names=auto_stories,bolt,comment,construction,double_arrow,edit,home,logout,menu,psychology,rewarded_ads,save,schedule,school,science,search,settings,shield,star,upload_file,visibility&display=block)
  contains only the icons used here. When adding an icon, update the sorted `icon_names` list, replace
  [the font](wiki/frontend/src/fonts/material-symbols.woff2) and retain the [license](wiki/src/main/resources/wiki/assets/static/material-symbols-LICENSE.txt).
- Portraits and adventure maps live under `uploads/` in the wiki working directory. Set `WIKI_UPLOADS` to
  use a different directory. Keep uploaded files and credentials out of Git.
- For a mobile Lighthouse comparison, open the Guide to Eldoor directly in a fresh guest session. Check
  performance, LCP, blocking time and layout shift. Open the map menu to check the deferred image load.

## Wiki login

Signing in keeps the browser signed in for 30 days after the last visit. Opening a page, including a
cached note, or submitting a form renews the session and its `WIKI_SESSION` cookie in the same response.
Background preloads and the navigation event stream do not extend the login. Signing out invalidates
the session immediately.

The wiki keeps sessions in memory and saves them on normal shutdown. Compose mounts the private
`wiki-sessions` volume at `/app/sessions` so the next wiki container can restore the selected character
and open tabs can keep using their CSRF tokens. Use one wiki instance per volume. A forced stop or
removing the volume can require a new login. Local runs use `~/.vallterra/wiki-sessions/<port>`.

## Wiki navigation

After the page loads, the browser preloads **Available links** to other notes. Hovering or focusing a
link moves it to the front of the queue. The wiki admits up to 20 concurrent preloads per account
(or per guest session) and 200 in total. Clicks and version checks use the interactive request limit.

The tab keeps note fragments in memory. It shows a cached note immediately, then posts its
`X-Wiki-Note-Version` to the same URL. A matching version returns an empty `204`. Otherwise the response
contains the current fragment, including the restricted view if access changed. Signing in, signing out
or switching characters clears the browser cache across open tabs.

Spring caches the viewer, permissions and rendered notes per account and selected character for up to
10 minutes. Bookkeeper applies V33 before the wiki starts. Each wiki instance uses one dedicated
PostgreSQL connection to listen for committed changes. It evicts affected entries and signals open tabs
through `/navigation/events`. Keep proxy buffering off for this stream. If the listener disconnects,
the wiki clears the cache and reads from the database until it reconnects.

## Switching from the Go wiki

PostgreSQL stays online. Bookkeeper applies V31 at startup to hash existing wiki passwords with BCrypt.
Users keep their passwords and sign in again with a new `WIKI_SESSION` cookie. Bookkeeper credentials
are separate. The Go login cannot use the migrated credentials. A pre-deployment dump is optional
and lets you recover the old credentials if you need to revert to Go.

1. Prepare `/etc/vallterra/vallterra.env` with `DB_URL`, `DB_USER` and `DB_PASSWORD` for Bookkeeper.
   Ensure the migration account can install or use PostgreSQL's `pgcrypto` extension.
2. Prepare `/etc/vallterra/wiki.env` with the same JDBC `DB_URL` and the password of the `wiki` role as
   `DB_PASSWORD`. Set a private password for this role on a new installation. Only Bookkeeper runs Flyway
   in production. V32 allows a wiki admin to add an existing character to a party by inserting a
   `character_adventure` link and using its ID sequence. The wiki cannot create characters.
3. Check that the existing Docker volume `vallterra_app-uploaded` contains the portraits and maps and is
   writable by UID 65532. Compose mounts it at `/app/uploads`. Keep the existing Nginx certificates and
   host mounts listed in [compose.yaml](compose.yaml).
4. Run `docker compose up -d --build`. The tests run first, then Bookkeeper migrates the database,
   then the wiki starts. Nginx routes each domain directly to its application, preserving public paths.
5. Verify the public guide and both login pages, then retire the Go container.
