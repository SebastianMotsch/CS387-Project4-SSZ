# CS 387 Project 4 - Team SSZ
# Sebastian Motsch, Steven Wu, Zhixian Li

Our level generator for the Mario AI Framework. The generated levels are in `levels/SSZ/` and our write-up is `Project4_Writeup.pdf`.

## Setup

```
javac -d bin (Get-ChildItem -Recurse src -Filter *.java).FullName
```

Run all commands from the repo folder so the `levels/` paths work.

## How to run the generator

Generate one level from a seed and watch the A* agent play it:

```
java -cp bin GenerateLevel 42
```

Add `human` at the end to play it yourself (arrow keys to move, S to jump, A to run):

```
java -cp bin GenerateLevel 42 human
```

Play or watch any level file:

```
java -cp bin PlayLevel levels/SSZ/curve/rising-1.txt
java -cp bin PlayLevel levels/SSZ/curve/rising-1.txt human
```

## How to reproduce our experiments

1. Chunk generator, 25 levels (about 30 seconds):
```
java -cp bin levelGenerators.ssz.BatchGenerate 25 1 levels/SSZ/chunk
```
This makes `levels/SSZ/chunk/lvl-1.txt` to `lvl-25.txt` and `results/chunk_batch.csv`.

2. Hill climbing generator, 5 levels for each of the 4 curves (about 1 minute):
```
java -cp bin levelGenerators.ssz.CurveExperiment 5 3000
```
This makes the 20 levels in `levels/SSZ/curve/` and the `results/curve_*.csv` files.

The levels come from fixed seeds, so you should get the same files we did. We ran both commands on a Linux computer and a Windows computer and got the same levels and results. The A* agent gets a fixed amount of real time per frame, so on a much slower computer it might play a level a little differently.

## Third-party code and libraries

**Mario AI Framework** from the course page (https://www.cs.drexel.edu/~eb452/teaching/cs387_611/Mario-AI-Framework-master.zip), originally from https://github.com/amidos2006/Mario-AI-Framework. We used its game engine, its example levels, and the Robin Baumgarten A* agent (`src/agents/robinBaumgarten`) to test our levels. We did not change any of them.