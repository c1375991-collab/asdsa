# Vintage RPG Launcher (Minecraft 1.20.1, Forge 47.4.0)

## Как получить .jar
**Вариант А, на своём ПК (Windows).** Установите JDK 17 (Eclipse Temurin 17, с опцией JAVA_HOME),
распакуйте проект в путь без кириллицы и запустите `build.bat`. Первая сборка качает Gradle и Minecraft
и занимает заметное время. Linux/macOS: `sh build.sh`.

**Вариант Б, без установки Java.** Создайте репозиторий на GitHub и загрузите в его корень всё содержимое
проекта, включая папку `.github`. Откройте вкладку Actions, дождитесь «Build mod» и скачайте
артефакт `vintagerpg-jar`.

Готовый файл: `vintagerpg-forge-1.20.1-1.0.1.jar` (в `build/libs`).

## Установка
1. Установите Forge 1.20.1-47.4.0 или новее из ветки 47 (files.minecraftforge.net) и один раз запустите его.
2. Положите `.jar` в `.minecraft/mods`.
3. Запустите профиль Forge. В мультиплеере мод нужен и на сервере, и у игроков.

## Как пользоваться
- Предметы: вкладка «Бой» в творческом режиме, либо `/give @s vintagerpg:at_launcher` и `/give @s vintagerpg:rocket 16`.
- Зарядка: с пустым оружием удерживайте ПКМ 2,5 секунды. Расходуется 1 ракета (в творческом не расходуется).
- Выстрел: ЛКМ (оружие в основной руке).
- Справа внизу: заряд и запас ракет, при перезарядке полоса прогресса.
- Взрыв ранит всех рядом, включая стрелка. Не стреляйте в упор.

## Крафт
Ряды верстака сверху вниз, `_` = пусто.
- Гранатомёт: `_ _ редстоун` / `железо железо железо` / `дубовые_доски дубовые_доски _`
- Ракета (2 шт.): `_ железо _` / `железо порох железо` / `бумага порох бумага`

## Настройки: `config/vintagerpg-common.toml`
`destroyBlocks = false` (разрушение блоков), `explosionPower = 4.0`.


## Update notes

- The reload animation now has separate lower, insert, latch, and settle phases in first- and third-person views.
- The item model uses the existing `loaded` item property: the empty model has no rocket, while the loaded model includes it.
- Reload, insert, lock, shot, empty-click, and impact sound events are retained from the supplied source archive.
- Block destruction is enabled by default in the common server config. The server performs the explosion, so block changes are synchronized to connected players. Existing installations may need `destroyBlocks=true` in `config/vintagerpg-common.toml` because an existing config value can override the new default.
