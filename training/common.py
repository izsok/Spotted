"""Közös adatbetöltés, augmentáció és kiértékelés.

A ResNet50 és az EfficientNet modell is ezt használja, így a két modell
ugyanazon a spliten, ugyanazzal az augmentációval és ugyanazzal a
metrikakészlettel hasonlítható össze.
"""
from __future__ import annotations

import json
from pathlib import Path

import numpy as np
import tensorflow as tf
from tensorflow import keras
from tensorflow.keras import layers

PROJECT_ROOT = Path(__file__).resolve().parent.parent
DATA_ROOT = PROJECT_ROOT / "DATA"
IMG_SIZE = (224, 224)
SEED = 42


def load_splits(dataset: str, batch_size: int = 32, max_batches: int | None = None):
    """Betölti a train/val/test mappákat. A képek 0–255 tartományban jönnek,
    a modellspecifikus előfeldolgozás a modellen belül történik."""
    root = DATA_ROOT / dataset
    splits = {}
    for name in ("train", "val", "test"):
        ds = keras.utils.image_dataset_from_directory(
            root / name,
            image_size=IMG_SIZE,
            batch_size=batch_size,
            label_mode="categorical",
            shuffle=(name == "train"),
            seed=SEED,
        )
        splits[name] = ds
    class_names = splits["train"].class_names
    for name, ds in splits.items():
        if ds.class_names != class_names:
            raise ValueError(f"A(z) {name} split osztályai eltérnek a train splittől.")
        if max_batches:
            ds = ds.take(max_batches)
        if name == "train":
            # Az augmentáció a pipeline-ban fut, nem a modellben: így a mentett
            # modell véletlenszám-műveletek nélkül exportálható TFLite-ba.
            aug = augmentation()
            ds = ds.map(lambda x, y: (aug(x, training=True), y),
                        num_parallel_calls=tf.data.AUTOTUNE)
        splits[name] = ds.prefetch(tf.data.AUTOTUNE)
    return splits, class_names


def class_weights(dataset: str, class_names: list[str]) -> dict[int, float]:
    """Kiegyensúlyozó súlyok a train split fájlszámai alapján (a DATA erősen
    kiegyensúlyozatlan: pl. Aloe_Healthy ~4300 kép, Money_Plant_* ~140)."""
    root = DATA_ROOT / dataset / "train"
    counts = np.array([
        sum(1 for p in (root / c).iterdir() if p.is_file() and not p.name.startswith("."))
        for c in class_names
    ], dtype=np.float64)
    weights = counts.sum() / (len(counts) * counts)
    return {i: float(w) for i, w in enumerate(weights)}


def augmentation() -> keras.Sequential:
    return keras.Sequential([
        layers.RandomFlip("horizontal_and_vertical"),
        layers.RandomRotation(0.15),
        layers.RandomZoom(0.15),
        layers.RandomContrast(0.15),
        layers.RandomBrightness(0.15, value_range=(0, 255)),
    ], name="augmentation")


def evaluate(model: keras.Model, test_ds, class_names: list[str], out_dir: Path) -> dict:
    """Test pontosság, macro-F1, osztályonkénti precision/recall/F1 és
    confusion matrix; mindent kiír JSON/CSV formában az out_dir-be."""
    y_true, y_pred = [], []
    for images, labels in test_ds:
        probs = model.predict_on_batch(images)
        y_true.append(np.argmax(labels.numpy(), axis=1))
        y_pred.append(np.argmax(probs, axis=1))
    y_true = np.concatenate(y_true)
    y_pred = np.concatenate(y_pred)

    n = len(class_names)
    cm = np.zeros((n, n), dtype=np.int64)
    np.add.at(cm, (y_true, y_pred), 1)

    tp = np.diag(cm).astype(np.float64)
    precision = np.divide(tp, cm.sum(axis=0), out=np.zeros(n), where=cm.sum(axis=0) > 0)
    recall = np.divide(tp, cm.sum(axis=1), out=np.zeros(n), where=cm.sum(axis=1) > 0)
    f1 = np.divide(2 * precision * recall, precision + recall,
                   out=np.zeros(n), where=(precision + recall) > 0)

    report = {
        "accuracy": float(tp.sum() / cm.sum()),
        "macro_f1": float(f1.mean()),
        "num_test_images": int(cm.sum()),
        "num_params": int(model.count_params()),
        "per_class": {
            c: {"precision": float(precision[i]), "recall": float(recall[i]),
                "f1": float(f1[i]), "support": int(cm[i].sum())}
            for i, c in enumerate(class_names)
        },
    }

    out_dir.mkdir(parents=True, exist_ok=True)
    (out_dir / "test_report.json").write_text(json.dumps(report, indent=2, ensure_ascii=False))
    header = "true\\pred," + ",".join(class_names)
    rows = [f"{c}," + ",".join(map(str, cm[i])) for i, c in enumerate(class_names)]
    (out_dir / "confusion_matrix.csv").write_text("\n".join([header, *rows]) + "\n")
    return report


def export_tflite(model: keras.Model, class_names: list[str], out_dir: Path) -> Path:
    """TFLite export a mobilapphoz (float16 kvantálás, labels.txt mellé)."""
    # Keras 3 alatt a from_keras_model nem működik, ezért SavedModelen át megy.
    saved = out_dir / "saved_model"
    model.export(saved)
    converter = tf.lite.TFLiteConverter.from_saved_model(str(saved))
    converter.optimizations = [tf.lite.Optimize.DEFAULT]
    converter.target_spec.supported_types = [tf.float16]
    path = out_dir / "model.tflite"
    path.write_bytes(converter.convert())
    (out_dir / "labels.txt").write_text("\n".join(class_names) + "\n")
    return path
