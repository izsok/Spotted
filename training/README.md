# Tanítás

## Telepítés (a projekt gyökeréből)
```bash
python3 -m venv .venv
.venv/bin/pip install -r training/requirements.txt
```

## EfficientNet-B0
```bash
.venv/bin/python training/train_efficientnet.py --dataset aloe_cactus_money_snake
.venv/bin/python training/train_efficientnet.py --dataset money_snake_spider
.venv/bin/python training/train_efficientnet.py --smoke   # gyors próba, csak a működést ellenőrzi
```
Kimenet: `models/efficientnet_b0/<dataset>/`
- `best.keras`: a legjobb modell (val_accuracy alapján)
- `test_report.json`: accuracy, macro-F1, osztályonkénti precision/recall/F1, paraméterszám, tanítási idő
- `confusion_matrix.csv`, `history.csv`
- `model.tflite` és `labels.txt`: a mobilapphoz (float16, bemenet: 1×224×224×3 float32, 0–255 tartomány)

## ResNet50 hozzáadása
A korrekt összehasonlításhoz a ResNet50 szkript is a `common.py`-t használja
(`load_splits`, `class_weights`, `evaluate`, `export_tflite`), így ugyanaz lesz a split,
az augmentáció és a metrikák. Egy különbség van: a ResNet50 elé
`keras.applications.resnet50.preprocess_input` kell, az EfficientNet elé viszont semmi.
