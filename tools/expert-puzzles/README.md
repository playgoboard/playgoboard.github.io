# Expert puzzle maker (tool, not part of the site)

Finds the 6 to 10-move capture puzzles in `js/expert-puzzles.js`. Needs Node, Java 21+ and Python with onnxruntime.

1. `node selfplay.js 13 400 games.txt 0.9 a`: Dragon plays 400 games on 13x13 (size, games, file, randomness, name).
2. `javac *.java`, then `java -Xmx8g Scan games.txt found.txt 8 6 60000`: quick search for groups caught in 6+ moves with one right first move.
3. `java -Xmx10g Build found.txt b_games.txt 40000000`: the strict check. Tries every White move on the board and writes the whole answer.
4. `python select.py expert-puzzles.js`: picks the best from all `b_*.txt` files. Careful: the site numbers puzzles by place, so new ones must be added at the END of the list, not replace it.
5. `node tools/expert-puzzles/check.js`: plays every stored line with the site's own code.
