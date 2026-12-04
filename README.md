# GOST-R-34.10-2018

![Version](https://img.shields.io/badge/version-1.0.0-blue)
![Java](https://img.shields.io/badge/Java-21-orange)
![JavaFX](https://img.shields.io/badge/JavaFX-21-blue)
![Maven](https://img.shields.io/badge/Maven-build-red)
![Tests](https://img.shields.io/badge/tests-24_passed-brightgreen)

Реализация электронной подписи **ГОСТ Р 34.10-2018** на Java:

## Возможности

- Подписание **текста** и **файлов**.
- Проверка подписи.
- Генерация ключевой пары (секретный `d`, открытый `Q = d·P`).
- Сохранение подписи (`.sig`) и открытого ключа (`.pub`) в файлы.
- 256-битная кривая ГОСТ.
  (`id-tc26-gost-3410-2012-256-paramSetA`, RFC 7836).
- Хеширование Стрибогом (ГОСТ Р 34.11-2018).

## Интерфейс

![Вкладка «Подписание»](docks/signing.png)

![Вкладка «Проверка»](docks/verify.png)

## Системные требования

- Java 21.
- Windows, Linux.

## Запуск

Скачайте JAR-файл для своей операционной системы из раздела
[Releases](../../releases) и запустите:

| Платформа | Файл |
|---|---|
| Windows x64 | `gost3410-signer-1.0.0-windows-x64.jar` |
| Linux x64 | `gost3410-signer-1.0.0-linux-x64.jar` |

Пример запуска для Windows:

```bash
java -jar gost3410-signer-1.0.0-windows-x64.jar
```

## Сборка из исходного кода

Для сборки необходимы JDK 21 и Maven 3.9+.

```bash
mvn test                                    # 24 теста
mvn clean package -Djavafx.target=windows   # jar для Windows
mvn package -Djavafx.target=linux           # jar для Linux
```

## Структура

```
src/main/java/dev/gost/
├── App.java           — JavaFX-интерфейс (вкладки «Подписание» и «Проверка»)
├── Launcher.java      — точка входа для java -jar (обход проверки лаунчера)
├── ModArith.java      — арифметика по модулю: остатки, обратный (Евклид), степень
├── ECPoint.java       — точка кривой (+ точка O), упаковка в hex
├── EllipticCurve.java — сложение, удвоение, скалярное умножение точек
├── GostSignature.java — подпись (r, s), упаковка в hex
├── GostSigner.java    — генерация ключей, подпись, проверка (ГОСТ 34.10-2018)
├── GostParams.java    — параметры кривой (RFC 7836)
├── GostKeyPair.java   — пара ключей
└── Streebog.java      — хеш Стрибог (BouncyCastle, порядок байт по стандарту)

src/test/java/dev/gost/ — 24 теста: таблица кратных P, полный цикл подписи,
                          кросс-проверка с эталонными значениями, векторы RFC
```

## Используемые технологии

- Java 21
- JavaFX
- Apache Maven
- BouncyCastle (только хеш Стрибог)

## О проекте

Учебный проект: процессы формирования и проверки электронной подписи
по ГОСТ Р 34.10-2018 реализованы с нуля — конечные поля, эллиптические
кривые, алгоритм подписи — без готовых криптографических реализаций
(из библиотек взяты только хеш Стрибог и JavaFX).
