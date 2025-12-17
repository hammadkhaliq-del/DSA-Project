# 📊 DSA Project – Data Structures & Algorithms Visualizer (Java Swing)

A **GUI-based Data Structures & Algorithms Visualizer** built using **Java Swing**. This project is designed to help students and learners understand how core data structures and algorithms work internally through **interactive visual animations** rather than static code alone.

The application provides visual demonstrations of **sorting algorithms, linked lists, stacks, queues, graph representations, and path-finding algorithms** such as Dijkstra and A*.

---

## 🚀 Key Highlights

* Fully **GUI-based application** using **Java Swing**
* Step-by-step **visual animations** for algorithms
* Educational focus for **DSA learning and teaching**
* Modular and extensible project structure

---

## 🧠 Implemented Features

### 🔢 Sorting Algorithms (Array Based)

The visualizer includes **5 different sorting algorithms** operating on arrays:

* Bubble Sort
* Selection Sort
* Insertion Sort
* Merge Sort
* Quick Sort

Each algorithm visually displays:

* Comparisons
* Swaps
* Current active elements
* Final sorted output

---

### 🔗 Linked Lists

Visualization support for **three types of linked lists**:

* Singly Linked List
* Doubly Linked List
* Circular Linked List

Supported operations:

* Insertion
* Deletion
* Traversal
* Search

---

### 📦 Stack & Queue Visualizer

Interactive visualizers for:

* **Stack**

  * Push
  * Pop
  * Peek

* **Queue**

  * Enqueue
  * Dequeue
  * Front / Rear operations

Elements are displayed graphically to show real-time changes in structure.

---

### 🌐 Graph Representation

* Visual graph creation using nodes and edges
* Supports both **directed and undirected graphs**
* Adjacency visualization for better understanding

---

### 🧭 Path Finding Algorithms

Path-finding is visualized on a grid or graph using the following algorithms:

* Dijkstra’s Algorithm
* A* (A-Star)
* Breadth-First Search (BFS)
* Depth-First Search (DFS)

The visualization highlights:

* Visited nodes
* Frontier expansion
* Shortest path discovery
* Obstacles and traversal cost

---

## 🗂 Project Structure

```
├── .idea
    ├── .gitignore
    ├── vcs.xml
    ├── modules.xml
    ├── misc.xml
    └── material_theme_project_new.xml
├── Project.iml
├── src
    └── com
    │   └── dsa
    │       └── visualizer
    │           ├── core
    │               ├── CellState.java
    │               ├── Position.java
    │               ├── Stack.java
    │               ├── Queue.java
    │               ├── DFS.java
    │               ├── BFS.java
    │               ├── LinkedList.java
    │               ├── Dijkstra.java
    │               ├── AStar.java
    │               ├── MazeGen.java
    │               ├── Graph.java
    │               ├── Array.java
    │               ├── Grid.java
    │               └── AVLTree.java
    │           ├── util
    │               └── PathResult.java
    │           ├── visual
    │               ├── Colors.java
    │               ├── MenuPanel.java
    │               ├── GraphVisualizerPanel.java
    │               ├── PathVisualizerPanel.java
    │               ├── AnimationEngine.java
    │               ├── LinkedListVisualizerPanel.java
    │               ├── ArrayVisualizerPanel.java
    │               ├── TreeVisualizerPanel.java
    │               └── StackQueueVisualizerPanel.java
    │           └── Main.java
└── .gitignore
└── README.md
```

*(Exact package names may vary slightly depending on implementation.)*

---

## 🛠️ Technologies Used

* **Java** (Core language)
* **Java Swing** (GUI development)
* **AWT** (Graphics & rendering)
* **Object-Oriented Programming (OOP)** principles

---

## ⚙️ Requirements

* Java **JDK 8 or higher**
* Any Java IDE (Recommended: IntelliJ IDEA or Eclipse)
* Windows / Linux / macOS

---

## ▶️ How to Run the Project

### Option 1: Using an IDE (Recommended)

1. Clone the repository:

   ```bash
   git clone https://github.com/hammadkhaliq-del/DSA-Project.git
   ```
2. Open the project in **IntelliJ IDEA / Eclipse**
3. Locate the `Main` or launcher class
4. Run the application

### Option 2: Using Command Line

```bash
javac -d out src/com/dsa/visualizer/**/*.java
java -cp out com.dsa.visualizer.Main
```

*(Adjust the main class name if different.)*

---

## 🎯 Educational Use

This project is ideal for:

* Computer Science students
* DSA course projects
* Algorithm demonstrations
* Teaching and presentations

It allows users to **see** how algorithms behave rather than just reading theory.

---

## 🤝 Contribution Guidelines

Contributions are welcome!

1. Fork the repository
2. Create a new feature branch
3. Commit your changes
4. Open a Pull Request

---

## 📜 License

This project is created for **educational purposes**. 

---

## 👤 Author

**Hammad Khaliq**
GitHub: [https://github.com/hammadkhaliq-del](https://github.com/hammadkhaliq-del)

---

⭐ If you find this project helpful, consider giving it a star on GitHub!
