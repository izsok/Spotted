"""EfficientNet-B0 transfer learning növénybetegség-osztályozásra.

Két fázis:
  1. fagyasztott ImageNet backbone, csak a klasszifikáló fej tanul;
  2. fine-tuning: a backbone felső rétegei kiolvasztva, kis learning rate
     (a BatchNormalization rétegek fagyasztva maradnak).

Futtatás a projekt gyökeréből:
    python training/train_efficientnet.py --dataset aloe_cactus_money_snake
    python training/train_efficientnet.py --smoke      # gyors próbafutás
"""
from __future__ import annotations

import argparse
import json
import time

import tensorflow as tf
from tensorflow import keras
from tensorflow.keras import layers

import common


def build_model(num_classes: int, weights: str | None = "imagenet") -> tuple[keras.Model, keras.Model]:
    base = keras.applications.EfficientNetB0(
        include_top=False, weights=weights, input_shape=(*common.IMG_SIZE, 3))
    base.trainable = False

    inputs = keras.Input(shape=(*common.IMG_SIZE, 3))
    # Az augmentáció a common.load_splits pipeline-jában történik.
    # Az EfficientNet a 0–255 tartományt várja, a normalizálás a modellen belül
    # van, ezért itt NINCS 1/255-ös rescale (a ResNet50-nél ez más!).
    x = base(inputs, training=False)
    x = layers.GlobalAveragePooling2D()(x)
    x = layers.Dropout(0.3)(x)
    outputs = layers.Dense(num_classes, activation="softmax")(x)
    return keras.Model(inputs, outputs, name="efficientnet_b0_plants"), base


def unfreeze_top(base: keras.Model, n_layers: int) -> None:
    base.trainable = True
    for layer in base.layers[:-n_layers]:
        layer.trainable = False
    for layer in base.layers:
        if isinstance(layer, layers.BatchNormalization):
            layer.trainable = False


def main() -> None:
    p = argparse.ArgumentParser()
    p.add_argument("--dataset", default="aloe_cactus_money_snake",
                   choices=["aloe_cactus_money_snake", "money_snake_spider"])
    p.add_argument("--batch-size", type=int, default=32)
    p.add_argument("--epochs-head", type=int, default=10)
    p.add_argument("--epochs-finetune", type=int, default=10)
    p.add_argument("--unfreeze", type=int, default=40, help="kiolvasztott backbone-rétegek száma")
    p.add_argument("--no-tflite", action="store_true")
    p.add_argument("--resume", action="store_true",
                   help="folytatja a fine-tuningot a models/efficientnet_b0/<dataset>/best.keras modellből; "
                        "az eredmény a models/efficientnet_b0_ft/<dataset> mappába kerül")
    p.add_argument("--smoke", action="store_true",
                   help="gyors próba: 2 batch splitenként, 1+1 epoch, előtanított súlyok nélkül")
    args = p.parse_args()

    if args.smoke:
        args.epochs_head = args.epochs_finetune = 1
    if args.resume:
        args.epochs_head = 0
    run_name = "smoke" if args.smoke else ("efficientnet_b0_ft" if args.resume else "efficientnet_b0")
    out_dir = common.PROJECT_ROOT / "models" / run_name / args.dataset
    out_dir.mkdir(parents=True, exist_ok=True)
    keras.utils.set_random_seed(common.SEED)

    splits, class_names = common.load_splits(
        args.dataset, args.batch_size, max_batches=2 if args.smoke else None)
    cw = common.class_weights(args.dataset, class_names)
    if args.resume:
        src = common.PROJECT_ROOT / "models" / "efficientnet_b0" / args.dataset / "best.keras"
        model = keras.models.load_model(src)
        base = next(layer for layer in model.layers if isinstance(layer, keras.Model))
        print(f"Folytatás innen: {src}")
    else:
        model, base = build_model(len(class_names), weights=None if args.smoke else "imagenet")

    ckpt = out_dir / "best.keras"
    callbacks = [
        keras.callbacks.ModelCheckpoint(ckpt, monitor="val_accuracy", save_best_only=True),
        keras.callbacks.EarlyStopping(monitor="val_loss", patience=3, restore_best_weights=True),
        keras.callbacks.ReduceLROnPlateau(monitor="val_loss", factor=0.3, patience=2),
        keras.callbacks.CSVLogger(out_dir / "history.csv", append=True),
    ]
    (out_dir / "history.csv").unlink(missing_ok=True)

    t0 = time.time()
    if args.epochs_head > 0:
        print("\n=== 1. fázis: klasszifikáló fej ===")
        model.compile(optimizer=keras.optimizers.Adam(1e-3),
                      loss="categorical_crossentropy", metrics=["accuracy"])
        model.fit(splits["train"], validation_data=splits["val"], epochs=args.epochs_head,
                  class_weight=cw, callbacks=callbacks)

    print(f"\n=== 2. fázis: fine-tuning (felső {args.unfreeze} réteg) ===")
    unfreeze_top(base, args.unfreeze)
    model.compile(optimizer=keras.optimizers.Adam(1e-5),
                  loss="categorical_crossentropy", metrics=["accuracy"])
    model.fit(splits["train"], validation_data=splits["val"],
              initial_epoch=args.epochs_head, epochs=args.epochs_head + args.epochs_finetune,
              class_weight=cw, callbacks=callbacks)
    train_seconds = time.time() - t0

    model = keras.models.load_model(ckpt)
    report = common.evaluate(model, splits["test"], class_names, out_dir)
    report["train_seconds"] = round(train_seconds, 1)
    report["model"] = "EfficientNetB0"
    report["dataset"] = args.dataset
    (out_dir / "test_report.json").write_text(json.dumps(report, indent=2, ensure_ascii=False))

    if not args.no_tflite:
        tfl = common.export_tflite(model, class_names, out_dir)
        print(f"TFLite: {tfl} ({tfl.stat().st_size / 1e6:.1f} MB)")

    print(f"\nTest accuracy: {report['accuracy']:.4f} | macro-F1: {report['macro_f1']:.4f} "
          f"| paraméterek: {report['num_params']:,} | idő: {train_seconds / 60:.1f} perc")
    print(f"Eredmények: {out_dir}")


if __name__ == "__main__":
    main()
