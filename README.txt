Text Editor with Word Statistics - Data Structures assignment
=============================================================

Open this folder in IntelliJ IDEA (File > Open, choose the folder).
If IntelliJ asks for a JDK: File > Project Structure > Project > SDK, choose any JDK 11 or newer.

Two run configurations are ready (top-right of the IntelliJ window):
  Editor (GUI)   the editor window (class gui.Main)
  Self Check     the automatic tests (class check.SelfCheck)

Packages
  stats     WordStats, WordCount, Words, WordTracker - given, do not change
            LiveWordStats - YOUR CLASS
  ds        DynamicArray, LinkedPositionalList, LinkedTree - complete, you may use them
  editor    the editor of the earlier assignment - complete
  history   the version history of the earlier assignment - complete
  gui       the window - given, do not change
  check     SelfCheck - given, do not change

Your task: write stats/LiveWordStats.java (design your own fields and classes).
Do not use java.util collections (ArrayList, HashMap, TreeMap, PriorityQueue, ...).
Until LiveWordStats works, the editor still works but the Words tab shows
"not implemented yet: ..." in red.
