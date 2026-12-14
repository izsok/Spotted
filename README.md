# Spotted – beltéri növények betegségeinek felismerése mélytanulással

Egyetemi projektmunka: egy telefonnal készített fényképből felismerjük, milyen szobanövényről van szó, és milyen állapotban van (egészséges, vagy milyen betegsége, kártevője van).

A projekt három részből áll:

- **Modellek:** két ImageNeten előtanított konvolúciós háló (ResNet50 és EfficientNet-B0) tanítása és összehasonlítása transfer learninggel.
- **Mobilalkalmazás:** a *Spotted* nevű Kotlin Multiplatform / Compose Multiplatform alkalmazás prototípusa (Android és iOS), amelyben a modell a készüléken fut.
- **Dokumentáció:** a projekt leírása (LaTeX) és a bemutató diák.

## Vizsgált növények (5 növény, 16 osztály)

| Növény | Osztályok |
|---|---|
| Aloe Vera | egészséges, napperzselés, rozsda, antraknózis, levélfoltosság |
| Kaktusz | egészséges, pajzstetű (*Dactylopius*) |
| Money Plant | egészséges, mangánmérgezés, bakteriális hervadás |
| Tigrislevél (Snake Plant) | egészséges, levélhervadás, antraknózis |
| Zöldike (Spider Plant) | egészséges, gombás levélfoltosság, levélcsúcs-elhalás |

## Adatbázisok

- [Indoor Plant Disease Detection Dataset (Kaggle)](https://www.kaggle.com/datasets/abdulahad0296/indoor-plant-disease-detection-dataset): 5 növény, 16 osztály
- [Mendeley Data – 7wbstnfpjy](https://data.mendeley.com/datasets/7wbstnfpjy/2): 3 növény, 9 osztály

Mindkettő előre fel van osztva train / validation / test részre. Az adat erősen kiegyensúlyozatlan: a képek kb. 72%-a aloe. Ezt osztálysúlyozással kezeljük, és az accuracy mellett a macro-F1-et is mérjük.

Az adatbázisok mérete miatt (kb. 4 GB) a képek nincsenek a repóban. Töltsd le őket, és csomagold ki a `DATA/` mappába:

```
DATA/
├── aloe_cactus_money_snake/{train,validation,test}/<osztály>/
└── money_snake_spider/{train,validation,test}/<osztály>/
```

## Eredmények

| Modell | Paraméterek | Test halmaz | Accuracy | Macro-F1 |
|---|---|---|---|---|
| ResNet50 v2 (finomhangolt) | 23,5 M | szűrt test, 1 107 kép | 97,9% | 0,976 |
| EfficientNet-B0 (továbbtanított) | 4,1 M | Kaggle test, 2 011 kép | 75,9% | 0,842 |
| EfficientNet-B0 (money_snake_spider) | 4,1 M | Mendeley test, 712 kép | 95,8% | 0,957 |

Közös, 853 képes test halmazon (11 nem-aloe osztály) a macro-F1: **ResNet50 0,984, EfficientNet-B0 0,929**.

- A ResNet50 pontosabb, az EfficientNet-B0 kb. 5,8× kisebb. TFLite-ban (float16) csak 8,1 MB, ezért ez kerül a mobilalkalmazásba.
- Az EfficientNet hibái szinte mind az aloe rozsda, levélfoltosság és napperzselés osztályai közötti tévesztések. Növényt egyszer sem tévesztett.

## Mappaszerkezet

```
├── training/              EfficientNet-B0 tanítás és kiértékelés (TensorFlow / Keras)
│   ├── common.py          adatbetöltés, augmentáció, osztálysúlyok, metrikák, TFLite export
│   ├── train_efficientnet.py
│   ├── eval_combined.py   kiértékelés a ResNet50-nel közös test halmazon
│   └── make_table.py      LaTeX eredménytábla generálása
├── PlantClassifiaction/   Spotted mobilalkalmazás (Kotlin Multiplatform, Compose)
├── docs/                  dokumentáció (thesis.tex), ábrák, bemutató
├── DATA/                  adatbázisok (nincs a repóban)
└── models/                betanított modellek és riportok (nincs a repóban)
```

## Modell tanítása

Python 3.9+ és TensorFlow 2.16 szükséges.

```bash
python3 -m venv .venv
.venv/bin/pip install -r training/requirements.txt
```

Gyors próbafutás (néhány batch, a pipeline ellenőrzésére):

```bash
.venv/bin/python training/train_efficientnet.py --smoke
```

Teljes tanítás egy adatbázison:

```bash
.venv/bin/python training/train_efficientnet.py --dataset aloe_cactus_money_snake
```

A tanítás két fázisból áll:
1. Fagyasztott alapháló mellett csak az új osztályozó fej tanul.
2. A felső rétegek finomhangolása kis tanulási rátával (`1e-5`).

Továbbtanítás a legjobb modellről:

```bash
.venv/bin/python training/train_efficientnet.py --dataset aloe_cactus_money_snake --resume --unfreeze 100 --epochs-finetune 15
```

A kimenet a `models/` mappába kerül: `best.keras`, `model.tflite`, `labels.txt`, `test_report.json`, `confusion_matrix.csv`, `history.csv`. Részletek: [training/README.md](training/README.md).

## Mobilalkalmazás

```bash
cd PlantClassifiaction
./gradlew :composeApp:installDebug
```

Androidon Android Studióból is futtatható. iOS-en az `iosApp/iosApp.xcodeproj` projektet kell megnyitni Xcode-ban.

Jelenlegi állapot: a felület és a navigáció elkészült (kezdőlap, növényválasztás, kamera, növénykatalógus). A kamera és a TFLite-modell bekötése folyamatban van. Részletek: [PlantClassifiaction/README.md](PlantClassifiaction/README.md).

## Technológiák

- Python, TensorFlow / Keras (EfficientNet-B0), PyTorch (ResNet50)
- TensorFlow Lite
- Kotlin Multiplatform, Compose Multiplatform
- LaTeX
