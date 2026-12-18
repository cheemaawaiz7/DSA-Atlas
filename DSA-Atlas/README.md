# DSA Atlas

DSA Atlas is a browser-based learning application for the Data Structures syllabus. The browser interface remains HTML/CSS/JavaScript, while the searching, sorting, tree, heap, graph, and hash-table operations run in Java through a small local HTTP server. This separation is normal for a web application: Java runs on the server and the browser renders the page.

## Run the Java web application

Requirements: JDK 17 or later. No external libraries are needed.

From this folder, compile the Java sources and start the server:

```sh
mkdir -p out
javac -d out $(find src/main/java -name '*.java')
java -cp out edu.dsaatlas.app.DsaAtlasServer
```

Then open <http://localhost:8000>. Stop the server with Ctrl+C.

## Run the console walkthrough

After compilation, run:

```sh
java -cp out edu.dsaatlas.app.Main
```

## Java source layout

```text
src/main/java/edu/dsaatlas/
  algorithms/       SearchAlgorithms, SortAlgorithms
  structures/tree/  BinarySearchTree, AvlTree, BinaryHeap
  structures/graph/ Graph
  structures/hash/  HashTable
  app/              Main, DsaAtlasServer
```

The web page files are `index.html`, `style.css`, `custom.css`, `app.js`, and `java-bridge.js`. JavaScript handles page interactions and drawings; `java-bridge.js` sends operation requests to the Java API.



this
java -cp out edu.dsaatlas.app.DsaAtlasServer
