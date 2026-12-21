# Doomed Mobs Compatibility

Forge-мод совместимости для **Minecraft 1.20.1 / Forge 47.3.0 / Doomed 0.4.7.3**: мобы из хоррор-модов наносят Doomed-раны по морфологии атаки (когти, зубы, режущее и колющее оружие), а не просто тупые удары.

## Сборка

Нужен JDK 17 и Gradle 8.8.

```bash
gradle build
```

Файл появится в `build/libs/doomedmobscompat-0.2.0.jar`. Ставить в `mods` и на клиент, и на сервер. Doomed 0.4.7.3 обязателен. Остальные моды необязательны: все записи в тегах помечены `required: false`.

## Как Doomed выбирает тип удара моба

Порядок (проверено по декомпиляции Doomed 0.4.7.3):

1. поле `attack_morphology` в профиле урона;
2. предмет в основной руке атакующего (теги `doomedmatu:attack/cutting_tools`, `piercing_tools`, `blunt_tools`);
3. тег типа сущности `doomedmatu:natural_attack/claw|bite|sting|blunt`;
4. запасной вариант: тупой удар.

Сила раны линейно зависит от урона. Поэтому слабых мобов усиливает множитель из конфига, а не подмена раны.

## Что сделано

### Psychopath (`psycho:murder_chase`)

Бензопила есть только в модели, а в руке моба пусто, поэтому раньше удар шёл по пункту 4. Теперь мобу при появлении выдаётся невидимое оружие: ножницы с меткой в основной руке. Их нет в рендере (у рендерера психопата нет слоя предмета в руке), шанс дропа 0, модификаторов атаки у ножниц нет, так что урон не меняется. Doomed видит `minecraft:shears` из `cutting_tools` и считает удар режущим. Запасной вариант (если отключить): `natural_attack/claw`.

Тот же приём применён к `nwmdmobs:flare` (нож) и `nwmdmobs:cursedsoul` (меч). Список правится в конфиге.

### Cave Dweller Overhaul

- `cave_dweller:cave_dweller` теперь `natural_attack/claw` (раньше blunt).
- `cave_dweller:dweller_attack` (удар с пробиванием брони): профиль с `attack_morphology: claw`.

### NWMD Mobs

- когти: `bael`, `mannequin`, `furfour`, `guest`, `cursedsoul`, `flare`;
- зубы: `sleazeball`;
- `nwmdmobs:sleazeball_bite`: профиль с `attack_morphology: bite`;
- `nwmdmobs:cursed_soul_pierce`: профиль с `attack_morphology: piercing_tool`.

Не тронуты: `cursed_arm`, `deadly_phantom`, `heart_blast`, `sleazeball_strangle` (специальные казни и взрывы), боссы и мобы без ближней атаки.

### Spider Overhaul

Без изменений: 11 пауков в `natural_attack/bite`, `cactus_spine` как снаряд.

### Оружие в руках

Мобы с настоящим предметом в основной руке уже работают через теги Doomed, ничего добавлять не нужно.

## Конфиг `config/doomedmobscompat-common.toml`

- `proxy_weapon.enabled` и `proxy_weapon.entities`: кому выдавать невидимое режущее оружие. Если убрать моба из списка, ножницы с него снимутся при следующем появлении.
- `damage_boost.enabled`, `only_for_active_doomed_players`, `multipliers`: формат `"модид:сущность=множитель"`. По умолчанию `psycho:murder_chase=1.5` и `nwmdmobs:furfour=2.0`. Множитель работает только для игроков с активным Doomed (проверка через рефлексию, зависимости на Doomed в коде нет).

## Что не охвачено

**Anomaly Rephased.** Его мобы наносят урон процедурами через `DamageSource` без атакующей сущности, поэтому ни теги, ни множитель по сущности их не затрагивают. Нужен отдельный разбор конкретных мобов.

**NWMD Dogwalker, Observer, Shadow, Pyrrha (ближний бой), боссы:** тип удара оставлен по умолчанию, так как по модели непонятно, чем они бьют.

## Что надо проверить в игре

1. Психопат: после удара пилой должны быть рваные раны и кровотечение, а не ушибы.
2. Cave Dweller и когтистые мобы NWMD: рваные раны.
3. Укус Sleazeball и колющая атака Cursed Soul.
4. Что в руке мобов ничего не видно, а на дроп ножницы не падают.

Java в этой версии проверялась только на синтаксис и типы с заглушками API (нет доступа к репозиториям Forge), поэтому первая сборка может выдать ошибку, её нужно прислать.
