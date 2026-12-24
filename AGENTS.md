# dbBrowser instructions

- This is a JavaFX desktop app and a fork of `ersincebi/dbBrowser` under the MIT license. Keep the license and the upstream credit.
- The app connects to MySQL on `localhost:3306` and can change or delete rows. Use it only with a throwaway database.
- Start a sample database: set `MYSQL_ROOT_PASSWORD`, then run `docker compose -f externals/docker-compose.yml up db`.
- `sh scripts/test-model.sh` compiles the app and tests the database code. It does not open the window.
- Send values as SQL parameters. Quote table and column names with `quote` in `models/model.java`.
- The app treats the first column as the key of a row. Tables without a single-column key first are not safe to edit.
- `out/` contains old compiled classes. Do not update it by hand.
