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