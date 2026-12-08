# Lab 12: Загварт суурилсан тест ба мини model checker (бохь зарагч машин)

- Оюутан: О.Сайнзаяа
- Оюутны код: B252270209

## Орчин

    $ java -version
    openjdk version "25.0.2" 2026-01-20 LTS
    OpenJDK Runtime Environment Temurin-25.0.2+10 (build 25.0.2+10-LTS)
    OpenJDK 64-Bit Server VM Temurin-25.0.2+10 (build 25.0.2+10-LTS, mixed mode, sharing)

    $ mvn -version
    Apache Maven 3.9.9 (8e8579a9e76f7d015ee5ec7bfcdc97d260186937)
    Maven home: /Users/tselmuunzaya/tools/apache-maven-3.9.9
    Java version: 25.0.2, vendor: Eclipse Adoptium, runtime: /Library/Java/JavaVirtualMachines/temurin-25.jdk/Contents/Home
    Default locale: en_MN, platform encoding: UTF-8
    OS name: "mac os x", version: "26.5.2", arch: "aarch64", family: "mac"

## A: FSM (Mermaid)

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]
    IDLE --> READY : insertCoin / hasCoin = true (true)
    IDLE --> IDLE : ejectCoin / үл тоомсорлоно (false)
    IDLE --> IDLE : turnCrank / үл тоомсорлоно (false)
    IDLE --> IDLE : refill(n > 0) / gumballs += n (true)
    READY --> READY : insertCoin / илүү зоосыг буцаана (false)
    READY --> IDLE : ejectCoin / зоос буцааж hasCoin = false (true)
    READY --> IDLE : turnCrank [gumballs > 1] / бохь гаргана (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / бохь гаргана (true)
    READY --> READY : refill(n > 0) / gumballs += n (true)
    SOLD_OUT --> SOLD_OUT : insertCoin / зоосыг шууд буцаана (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / үл тоомсорлоно (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / үл тоомсорлоно (false)
    SOLD_OUT --> IDLE : refill(n > 0) / gumballs += n (true)
```

Шилжилтийн тоо: 13 (IDLE 4, READY 5, SOLD_OUT 4) + эхлэлийн 2. 3 төлөв x 4 event = 12, READY + turnCrank нь guard-аараа хоёр шилжилт ([gumballs > 1] -> IDLE, [gumballs == 1] -> SOLD_OUT) болохоор 13 болно. refill(n <= 0) нь бүх төлөвт өөрчлөлтгүй, false буцаана (диаграмд тусад нь зураагүй, хүснэгтэд нэг мөрөөр тэмдэглэнэ). Үл тоомсорлогдох шилжилтүүдийг (өөр рүүгээ буцах) бүгдийг нь зурсан.
## B: Шилжилт бүрийн тест

Тест файл: `src/test/java/mn/edu/must/sqat/GumballMachineTest.java`. Гаралт: `results/mvn-test-B.txt` (`Tests run: 19, Failures: 0, Errors: 0, Skipped: 0`).

| # | Шилжилт | Тест |
|---|---------|------|
| 0a | [*] → IDLE (n > 0) | `init_positiveGumballs_goesToIdle` |
| 0b | [*] → SOLD_OUT (n == 0) | `init_zeroGumballs_goesToSoldOut` |
| - | new GumballMachine(n < 0) → exception | `init_negativeGumballs_throws` |
| 1 | IDLE → READY : insertCoin | `idle_insertCoin_goesToReady` |
| 2 | IDLE → IDLE : ejectCoin | `idle_ejectCoin_isIgnored` |
| 3 | IDLE → IDLE : turnCrank | `idle_turnCrank_isIgnored` |
| 4 | IDLE → IDLE : refill(n > 0) | `idle_refill_addsGumballs_staysIdle` |
| 5 | READY → READY : insertCoin | `ready_insertCoin_isIgnored_extraCoinReturned` |
| 6 | READY → IDLE : ejectCoin | `ready_ejectCoin_goesToIdle` |
| 7 | READY → IDLE : turnCrank [gumballs > 1] | `ready_turnCrank_withMoreThanOneGumball_goesToIdle` |
| 8 | READY → SOLD_OUT : turnCrank [gumballs == 1] | `ready_turnCrank_withExactlyOneGumball_goesToSoldOut` |
| 9 | READY → READY : refill(n > 0) | `ready_refill_addsGumballs_staysReady` |
| 10 | SOLD_OUT → SOLD_OUT : insertCoin | `soldOut_insertCoin_isIgnored_coinReturned` |
| 11 | SOLD_OUT → SOLD_OUT : ejectCoin | `soldOut_ejectCoin_isIgnored` |
| 12 | SOLD_OUT → SOLD_OUT : turnCrank | `soldOut_turnCrank_isIgnored` |
| 13 | SOLD_OUT → IDLE : refill(n > 0) | `soldOut_refill_goesToIdle` |
| - | refill(n <= 0) IDLE / READY / SOLD_OUT | `idle_refillNonPositive_isIgnored`, `ready_refillNonPositive_isIgnored`, `soldOut_refillNonPositive_isIgnored` |

13 шилжилт + 2 эхлэл + 1 exception + 3 refill(n <= 0) = 19 тест.

**Юу батлав:** диаграмм дээрх шилжилт бүр дор хаяж нэг тестээр хэмжигдсэн, тест бүр төлөв, буцаах утга, бохийн тоо, dispensed-ийг шалгасан. **Юу батлаж чадахгүй:** тест нь зөвхөн сонгосон нэг замыг шалгана. Олон үйлдлийн дараалал (жишээ нь сүүлийн бохь гарсны дараах төлөв) болон төлөв бүрт үргэлж биелэх invariant-ыг энэ 19 тест нотлохгүй.

## C: Мини model checker

Файл: `src/test/java/mn/edu/must/sqat/ExplorerTest.java`. Гаралт: `results/checker-bug.txt`.

**Хэрхэн ажилладаг:** event 4 (`insertCoin`, `ejectCoin`, `turnCrank`, `refill(2)`), эхний бохь 0, 1, 3, дарааллын гүн 0..5. Гүнийг нэмэгдүүлэн (iterative deepening) тухайн гүний бүх 4^d дарааллыг шинэ машин дээр дахин тоглуулж, event бүрийн дараа 3 invariant шалгана:

- I1: `gumballs >= 0`
- I2: `state == SOLD_OUT <=> gumballs == 0`
- I3: `hasCoin <=> state == READY`

Гүн нэмэгдэж явдаг тул тухайн эхний утгад олдсон эхний эсрэг жишээ нь хамгийн богино нь байна.

**Үр дүн** (`results/checker-bug.txt`): нийт гүйцэтгэл 2751, эсрэг жишээ 2.

| Эхний бохь | Хамгийн богино эсрэг жишээ | Урт | Зөрчигдсөн |
|-----------|----------------------------|-----|------------|
| 0 | refill(2), insertCoin, turnCrank, insertCoin, turnCrank | 5 | I3 |
| 1 | insertCoin, turnCrank | 2 | I3 |
| 3 | олдсонгүй (гүн 5 хүртэл) | - | - |

Хамгийн богино нь `initial=1`, `[insertCoin, turnCrank]` (урт 2). Төгсгөлийн төлөв: `SOLD_OUT`, `hasCoin=true`, `gumballs=0`.

**Шалтгаан:** `turnCrank()` сүүлийн бохийг гаргахад `SOLD_OUT` салбарт `hasCoin` дахин `false` болдоггүй. Иймд машин `SOLD_OUT` төлөвт байхдаа зоос хүлээж авсан гэж тэмдэглэнэ (I3 зөрчигдөнө).

**B-ийн 19 тест яагаад үүнийг олсонгүй:** `ready_turnCrank_withExactlyOneGumball_goesToSoldOut` тест төлөв, бохийн тоо, dispensed-ийг шалгасан боловч `hasCoin`-ийг шалгаагүй. Шилжилт бүр "хамрагдсан" ч assert дутуу байсан тул coverage өндөр ч алдаа үлдсэн.

**Хязгаар:** `initial=3` дээр гүн 5 хүртэл эсрэг жишээ олдсонгүй. Гэхдээ энэ нь алдаа байхгүй гэсэн үг биш. Тэнд алдаа гарахад 3 удаа зоос хийж эргүүлэх буюу 6 event хэрэгтэй, гүн 5 түүнд хүрэхгүй. Хязгаартай шалгалт нь зөвхөн хязгаарынхаа дотор баталгаа өгнө.

## D: Regression тест ба засвар

### D1: Алдааг барьдаг тест (засахаас өмнө, улаан)

`GumballMachineTest`-д `regression_lastGumball_leavesNoCoinInSoldOut` тест нэмсэн. Сүүлийн бохийг гаргасны дараа `SOLD_OUT` төлөвт `hasCoin == false` байхыг шалгана (C-ийн эсрэг жишээ `[insertCoin, turnCrank]` (initial=1)-тэй ижил).

Энэ commit-д `src/main` өөрчлөгдөөгүй. Гаралт: `results/mvn-test-regression-red.txt`: `Tests run: 21, Failures: 2` (regression тест ба `ExplorerTest.exploreAllSequences`), `BUILD FAILURE`.

### D2: Засвар (ногоон)

Засвар: `GumballMachine.turnCrank()`-ийн `else` (сүүлийн бохь) салбарт `hasCoin = false;` нэг мөр нэмсэн. Өөр `src/main` өөрчлөлт байхгүй.

| Шалгалт | Өмнө (улаан) | Дараа (ногоон) |
|---------|-------------|----------------|
| Бүх тест | `Tests run: 21, Failures: 2` (`results/mvn-test-regression-red.txt`) | `Tests run: 21, Failures: 0` (`results/mvn-test-final.txt`) |
| Model checker | `total executions=2751, counterexamples=2` (`results/checker-bug.txt`) | `total executions=4095, counterexamples=0` (`results/checker-clean.txt`) |

Засварын дараа checker 3 эхний утга × гүн 0..5 нийт 4095 гүйцэтгэлийн аль нэгэд ч invariant зөрчөөгүй. Хэрэв засвар 4095-аас цөөн гүйцэтгэлд хүрвэл дарааллыг зогсоосон гэсэн үг, гэхдээ энд зогсоох эсрэг жишээ байхгүй тул бүгд явсан.

## Дүгнэлт

Загвараас гаргасан тест (B) нь диаграммын шилжилт бүрийг шалгадаг боловч assert-ийн чанараар хязгаарлагддаг: манай B-ийн тест `hasCoin`-ийг шалгаагүй тул бүх шилжилтийг "хамарсан" ч алдаа үлдсэн. Invariant шалгалт (C) нь тодорхой шилжилтийг бус, ямар ч дарааллын дараа үргэлж биелэх ёстой шинжийг шалгадаг тул тестэд хэн ч бичээгүй хослолыг олдог, мөн хамгийн богино эсрэг жишээгээр (`[insertCoin, turnCrank]`) алдааг тодорхой харуулдаг. Энэ нь хязгаартай шалгалт: `initial=3` дээр гүн 5 хүртэл алдаа олдоогүй боловч алдаа 6 event-д л гардаг байсан тул гүнээс хамаарч алдаа алдагдаж болно. Иймд ногоон үр дүн нь "заасан хязгаарт алдаа алга" гэж ойлгогдоно, бүхэл баталгаа биш. TLA+ нь кодыг бус загварыг (spec) шалгадаг, TLC нь төлөвийн орон зайг төгсгөлөг бол бүрэн туулж invariant болон temporal шинж (liveness) шалгаж чаддаг, харин манай checker жинхэнэ Java кодыг шууд ажиллуулдаг тул кодын алдааг олох давуу талтай ч бүрэн төлөвийн орон зайг баталгаажуулдаггүй. Практикт хоёр аргыг хослуулна: загвар/invariant-аас тест гаргаж, олдсон алдаа бүрийг regression тест болгон үлдээнэ (энд D1 тест улаан байснаас D2-д ногоон болсон шиг).
