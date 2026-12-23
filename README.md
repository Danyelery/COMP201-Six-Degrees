# Six Degrees of Kevin Bacon

COMP 201 - Data Structures and Algorithms

This Java project compares DFS, BFS and bidirectional BFS on a network of actors connected by shared movies.

## Team

- Erdem - Graph representation and dataset loading
- Sena - DFS and user interface
- Rana - BFS and actor centrality analysis
- Danyel - Hash table, bidirectional BFS and performance experiments

## How to run

Java 11 or newer is needed. Run the commands in the project folder, because the programs read `data/credits_clean.tsv` from there.

Compile:

```
javac *.java
```

Start the program:

```
java Main
```

Other programs:

- `java BFSAnalysisTest` - tests for the queue, BFS, the heap and the centrality analysis
- `java DatasetTest` - dataset and graph tests (writes `graph_summary.csv`)
- `java HollywoodAnalysis` - center of Hollywood and Bacon numbers (writes `centrality_top10.csv`, `sample.csv` and `bacon_distribution.csv`)
- `java Benchmark` - DFS, BFS and bidirectional BFS experiments (writes `raw_results.csv` and `query_summary.csv`)
