# Лабораторная работа № 5. Шаблоны проектирования на готовом коде

**Выполнил:** Унуковский Д. И., группа СИ-41

**Вариант:** 19 (вариант 1 по таблице: шаблоны для диаграммы — Singleton и Factory; класс для правки — `ReportPrinter`; добавить формат markdown)

## 1. Поиск шаблонов

### 1.1. Singleton (Одиночка) — класс `Config`

Фрагмент кода:

```java
private static Config instance;
private Config() { }
public static Config getInstance() {
    if (instance == null) instance = new Config();
    return instance;
}
```

**Признаки:** закрытый конструктор `private Config()`, статическое поле `instance`, статический метод `getInstance()`, который при первом обращении создаёт единственный экземпляр и затем всегда возвращает его.

**Зачем он здесь нужен:** общие настройки программы (название отделения дороги `divisionName`) должны быть доступны всем частям программы в единственном экземпляре. Тест `ConfigTest` проверяет, что `Config.getInstance()` возвращает один и тот же объект.

### 1.2. Factory (Фабрика) — класс `StationFactory`

Фрагмент кода:

```java
public static Station create(StationType type, String name) {
    switch (type) {
        case PASSENGER: return new Station(name, type, 4);
        case FREIGHT:   return new Station(name, type, 8);
        case SORTING:   return new Station(name, type, 20);
```

**Признаки:** статический метод `create(...)`, который по параметру `type` выбирает, какой объект создать и с какими параметрами; для неизвестного типа выбрасывается `IllegalArgumentException`.

**Зачем он здесь нужен:** скрывает от вызывающего кода детали создания станции — в частности, число путей по умолчанию (4, 8 и 20) и вызов конструктора `new Station(...)`. В `Main` и тестах станции создаются одной строкой: `StationFactory.create(StationType.FREIGHT, "Речица")`.

### 1.3. Observer (Наблюдатель) — `StationRegistry` и `StationListener`

Фрагмент кода:

```java
public void subscribe(StationListener listener) { listeners.add(listener); }
public void add(Station station) {
    stations.add(station);
    for (StationListener listener : listeners) listener.stationAdded(station);
}
```

**Признаки:** список подписчиков `listeners`, метод подписки `subscribe()`, цикл оповещения всех подписчиков при изменении состояния (`add`).

**Роли и зачем он нужен:** издатель — `StationRegistry` (реестр станций), подписчик — любая реализация интерфейса `StationListener` с методом `stationAdded(Station)`. В `Main` подписчиком является лямбда, печатающая сообщение о новой станции. Реестр не зависит от конкретных подписчиков: можно добавить сколько угодно новых, не меняя код реестра.

### 1.4. Strategy (Стратегия) — `TariffStrategy`, `TariffCalculator`, `StandardTariff`, `DiscountTariff`

Фрагмент кода:

```java
public interface TariffStrategy { double cost(int wagons); }
```

```java
public void setStrategy(TariffStrategy strategy) { this.strategy = strategy; }
public double calculate(int wagons) { return strategy.cost(wagons); }
```

**Признаки:** интерфейс с одним методом `cost(int wagons)` и несколько его реализаций (`StandardTariff` — ставка 10 за вагон, `DiscountTariff` — скидка 20 % при партии больше 10 вагонов); класс-контекст `TariffCalculator` хранит ссылку на стратегию и позволяет подменить её через `setStrategy`.

**Зачем он здесь нужен:** способ расчёта стоимости меняется во время работы программы без изменения кода калькулятора. Тест `strategyChangesCost` проверяет, что при 15 вагонах `StandardTariff` даёт 150,0, а `DiscountTariff` — 120,0.

## 2. Диаграмма классов

Диаграмма классов для шаблонов варианта (Singleton и Factory) сохранена в папке `docs/`:

- `docs/patterns.md` — исходник диаграммы Mermaid;
- `docs/patterns.png` — экспортированное изображение.

На диаграмме показаны классы `Config` (Одиночка: закрытый конструктор, статическое поле `instance`, статический метод `getInstance()`), `StationFactory` (Фабрика: статический метод `create`), `Station` (Продукт) и перечисление `StationType`; связи подписаны ролями: «создаёт» и «выбирает по типу».

## 3. Улучшение кода: замена цепочки `if` шаблоном Strategy

В исходном `ReportPrinter.print` формат выбирался длинной цепочкой `if / else if` по строкам `"text"`, `"csv"`, `"html"`. Цепочка заменена шаблоном Strategy:

- `ReportFormat` — интерфейс стратегии с единственным методом `String format(List<Station> stations)`;
- `TextFormat`, `CsvFormat`, `HtmlFormat` — классы-стратегии, в каждый перенесён код соответствующей ветки `if` без изменения вывода;
- `ReportPrinter` — контекст: в конструкторе заполняется таблица `Map<String, ReportFormat> formats`, а метод `print` выбирает стратегию по имени формата:

```java
ReportFormat formatter = formats.get(format);
if (formatter == null) {
    throw new IllegalArgumentException("Неизвестный формат: " + format);
}
return formatter.format(stations);
```

Проверка `formatter == null` нужна, чтобы для неизвестного формата (например, `"pdf"`) по-прежнему выбрасывалось `IllegalArgumentException`, как требует тест `unknownFormat`. Тесты `ReportPrinterTest` (4 шт.) не изменялись и остались зелёными; общее число тестов после рефакторинга — 11.

## 4. Расширение программы: новый формат markdown

Добавлен формат `markdown` — маркированный список, каждая строка вида `- Речица (8 путей)`. Для этого создан новый класс `MarkdownFormat`, реализующий `ReportFormat`, и в конструктор `ReportPrinter` добавлена одна строка регистрации:

```java
formats.put("markdown", new MarkdownFormat());
```

Код существующих форматов (`TextFormat`, `CsvFormat`, `HtmlFormat`) и типов станций не изменялся. Для нового формата написан тест `MarkdownFormatTest.markdownFormat`, проверяющий вывод для двух станций:

```java
List<Station> stations = List.of(
        new Station("Речица", StationType.FREIGHT, 8),
        new Station("Гомель-Пассажирский", StationType.PASSENGER, 4));
assertEquals("- Речица (8 путей)\n- Гомель-Пассажирский (4 путей)\n",
        new ReportPrinter().print(stations, "markdown"));
```

После добавления `mvn test` — 12 тестов, все проходят.

## 5. Вывод

Замена цепочки `if` шаблоном Strategy разделила один большой метод `print` на четыре небольших класса, каждый из которых отвечает за один формат отчёта. Новый формат markdown добавлен созданием класса `MarkdownFormat` и одной строкой регистрации в `Map`, при этом код уже существующих форматов и типов не менялся. Существующие тесты (`ReportPrinterTest`, `PatternsTest` и др.) прошли без правок, что подтверждает сохранение поведения после рефакторинга. Недостаток подхода — большее число файлов и классов, чем в исходной цепочке `if`, однако это окупается расширяемостью, читаемостью и независимым тестированием каждого формата.