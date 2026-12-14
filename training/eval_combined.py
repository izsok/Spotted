"""A 16 osztályos modell kiértékelése a két adathalmaz egyesített test splitjén.

A ResNet50 szűrt test halmazában a nem-aloe osztályok supportja pontosan a két
test split összege (pl. Money_Plant_Healthy: 84 + 12 = 96), ezért ezen a 11
osztályon az eredmények közvetlenül összevethetők. Az aloe-osztályok szűrési
szabálya nem ismert, ezekre a teljes test splitet használjuk.

    python training/eval_combined.py models/efficientnet_b0_ft/aloe_cactus_money_snake
"""
from __future__ import annotations

import sys
from pathlib import Path

import numpy as np
import tensorflow as tf
from tensorflow import keras

import common

TEST_DIRS = [common.DATA_ROOT / "aloe_cactus_money_snake" / "test",
             common.DATA_ROOT / "money_snake_spider" / "test"]


def main() -> None:
    run_dir = Path(sys.argv[1])
    model = keras.models.load_model(run_dir / "best.keras")
    class_names = (run_dir / "labels.txt").read_text().split()

    files, labels = [], []
    for root in TEST_DIRS:
        for idx, c in enumerate(class_names):
            d = root / c
            if d.is_dir():
                for p in sorted(d.iterdir()):
                    if p.is_file() and not p.name.startswith("."):
                        files.append(str(p))
                        labels.append(idx)

    def load(path, label):
        img = tf.io.decode_image(tf.io.read_file(path), channels=3, expand_animations=False)
        img = tf.image.resize(img, common.IMG_SIZE)  # bilineáris, mint az image_dataset_from_directory
        return img, tf.one_hot(label, len(class_names))

    ds = (tf.data.Dataset.from_tensor_slices((files, labels))
          .map(load, num_parallel_calls=tf.data.AUTOTUNE).batch(32).prefetch(tf.data.AUTOTUNE))
    out_dir = run_dir / "combined_test"
    report = common.evaluate(model, ds, class_names, out_dir)
    print(f"{len(files)} kép | accuracy {report['accuracy']:.4f} | macro-F1 {report['macro_f1']:.4f}")
    print(f"Eredmények: {out_dir}")


if __name__ == "__main__":
    main()
