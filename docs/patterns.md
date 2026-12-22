# Диаграмма классов: Singleton и Factory (вариант 19)

```mermaid
classDiagram
    class Config {
        <<Одиночка / Singleton>>
        -static Config instance
        -String divisionName
        -Config()
        +static Config getInstance()
        +getDivisionName() String
    }
    class StationFactory {
        <<Фабрика / Factory>>
        +static Station create(StationType type, String name)
    }
    class Station {
        <<Продукт / Product>>
        -String name
        -StationType type
        -int tracks
        +getName() String
        +getType() StationType
        +getTracks() int
    }
    class StationType {
        <<enumeration>>
        PASSENGER
        FREIGHT
        SORTING
    }
    StationFactory ..> Station : создаёт
    StationFactory ..> StationType : выбирает по типу
    Station --> StationType
```