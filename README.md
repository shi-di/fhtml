# HTML Fragmenter

Приложение для разделения HTML-текста на фрагменты с сохранением корректной структуры тегов.

## Описание задачи

API мессенджера имеет ограничение на длину сообщения (4096 символов). Данное приложение разбивает HTML-сообщения на фрагменты, не превышающие заданную длину, при этом:

- Сохраняет корректную структуру HTML в каждом фрагменте
- Закрывает блочные теги в конце фрагмента и открывает их заново в начале следующего
- Не разрывает неблочные теги (например, `<a>`, `<code>`, `<mention>`)

### Блочные теги (можно разрывать)

- `<p>`, `<b>`, `<strong>`, `<i>`, `<ul>`, `<ol>`, `<div>`, `<span>`

## Требования

- Java 11 или выше (для установки на macOS используйте `brew install openjdk@11` или скачайте с https://adoptium.net/)
- Maven 3.6.x или выше (опционально, проект включает Maven Wrapper)

Проект включает Maven Wrapper, поэтому установка Maven не требуется.

## Сборка проекта

```bash
./mvnw clean package
```

Или с установленным Maven:

```bash
mvn clean package
```

После сборки JAR-файл будет находиться в `target/split-all.jar`

## Использование

### Запуск приложения

### Параметры

- `--max-len=<длина>` - максимальная длина фрагмента в символах (по умолчанию 4096)
- `<путь_к_файлу>` - путь к HTML-файлу для обработки

### Примеры

```bash
# Разбить source.html с максимальной длиной фрагмента 3072 символа
java -jar target/split-all.jar --max-len=3072 ./sample/source.html

# Разбить source.html с максимальной длиной 4096 (значение по умолчанию)
java -jar target/split-all.jar --max-len=4096 ./sample/source.html

# Разбить source.html с максимальной длиной 4296
java -jar target/split-all.jar --max-len=4296 ./sample/source.html

# Разбить source.html с максимальной длиной 4396
java -jar target/split-all.jar --max-len=4396 ./sample/source.html
```

### Формат вывода

Вывод: фрагменты разделяются строкой `-- fragment #N: X chars --`

## Тесты

```bash
./mvnw test
```

## Примечания

- Если тег не помещается в max-len, будет выброшено исключение
- Логи записываются в `html-fragmenter.log`

## Структура проекта

```
.
├── pom.xml                  # Конфигурация Maven
├── mvnw / mvnw.cmd          # Maven Wrapper для всех ОС
├── .mvn/                    # Конфигурация Maven Wrapper
├── README.md                # Данный файл
├── ./sample/source.html     # Пример HTML для тестирования
└── src/
    ├── main/
    │   ├── java/com/htmlfragmenter/
    │   │   ├── Main.java                    # CLI приложение
    │   │   ├── HtmlFragmenter.java          # Основная логика фрагментации
    │   │   ├── HtmlParser.java              # Парсер HTML
    │   │   ├── HtmlToken.java               # Класс токена
    │   │   └── FragmentationException.java  # Исключение
    │   └── resources/
    │       └── logback.xml                  # Конфигурация логирования
    └── test/java/com/htmlfragmenter/
        └── HtmlFragmenterTest.java          # Unit-тесты
```

## Как работает

1. HTML парсится на токены
2. Токены добавляются в фрагмент пока помещаются
3. При достижении лимита - закрываем блочные теги, начинаем новый фрагмент
4. Неблочные теги (`<a>`, `<code>`) не разрываются

## Примеры разбиения source.html

### max-len=4396

Граница между фрагментами будет выглядеть так:

```html
...
<span>
	<p>test</p>
	<a href="https://mockdata.atlassian.net/browse/ABC-11872"><code>ABC-11872</code></a> Etiam cursus nisi eget tortor
	feugiat. <a href="https://mockdata.atlassian.net/browse/ABC-12129"><code>ABC-12129</code></a> Non congue tortor
	cursus.
	<div>
		<a href="https://mockdata.atlassian.net/browse/ABC-12354"><code>ABC-12354</code></a> Ut finibus urna sed lorem
		elementum.
	</div></span
>
-- fragment #2: 1370 chars --
<span
	><div>
		<a href="https://mockdata.atlassian.net/browse/ABC-12398"><code>ABC-12398</code></a> Eget tristique magna vulputate.
		...
	</div></span
>
```

### max-len=4296

Граница между фрагментами может выглядеть так:

```html
...
<span>
	<p>test</p>
	<a href="https://mockdata.atlassian.net/browse/ABC-11872"><code>ABC-11872</code></a> Etiam cursus nisi eget tortor
	feugiat. <a href="https://mockdata.atlassian.net/browse/ABC-12129"><code>ABC-12129</code></a> Non congue tortor
	cursus.
	<div></div
></span>
-- fragment #2: 1492 chars --
<span
	><div>
		<a href="https://mockdata.atlassian.net/browse/ABC-12354"><code>ABC-12354</code></a> Ut finibus urna sed lorem
		elementum. ...
	</div></span
>
```

