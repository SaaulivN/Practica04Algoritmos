package com.example;

import java.util.ArrayList;
import java.util.Random;

public class GameModel {
    private ListaSimple allNodes;
    private int rows;
    private int columns;
    private int matchesFound;
    private Pila moveHistory;

    private static class Move {
        Node node1;
        Node node2;

        Move(Node n1, Node n2) {
            this.node1 = n1;
            this.node2 = n2;
        }
    }

    public GameModel(int rows, int columns) {
        this.rows = rows;
        this.columns = columns;
        this.matchesFound = 0;
        this.allNodes = new ListaSimple();
        this.moveHistory = new Pila();
        initializeBoard();
    }

    private void initializeBoard() {
        allNodes.limpiar();
        Random random = new Random();
        int totalNodes = rows * columns;

        for (int i = 0; i < totalNodes; i++) {
            allNodes.agregarAlFinal(new Node(random.nextInt(9) + 1));
        }

        rebuildLinks();
    }

    public void rebuildLinks() {
        int total = allNodes.deTamano();
        for (int i = 0; i < total; i++) {
            Node current = allNodes.obtener(i);
            int r = i / columns;
            int c = i % columns;

            current.setUp(r > 0 ? allNodes.obtener(i - columns) : null);
            current.setDown(r < rows - 1 ? allNodes.obtener(i + columns) : null);

            if (c < columns - 1) {
                current.setRight(allNodes.obtener(i + 1));
            } else if (i < total - 1) {
                current.setRight(allNodes.obtener(i + 1));
            } else {
                current.setRight(null);
            }

            if (c > 0) {
                current.setLeft(allNodes.obtener(i - 1));
            } else if (i > 0) {
                current.setLeft(allNodes.obtener(i - 1));
            } else {
                current.setLeft(null);
            }

            current.setUpLeft((r > 0 && c > 0) ? allNodes.obtener(i - columns - 1) : null);
            current.setUpRight((r > 0 && c < columns - 1) ? allNodes.obtener(i - columns + 1) : null);
            current.setDownLeft((r < rows - 1 && c > 0) ? allNodes.obtener(i + columns - 1) : null);
            current.setDownRight((r < rows - 1 && c < columns - 1) ? allNodes.obtener(i + columns + 1) : null);
        }
    }

    public boolean tryMatch(Node n1, Node n2) {
        if (n1 == null || n2 == null || n1 == n2) return false;
        if (!n1.isActive() || !n2.isActive()) return false;

        if (n1.isNeighbor(n2) && n1.isMatchValue(n2)) {
            n1.delete();
            n2.delete();
            
            moveHistory.push(n1, n2); 
            
            matchesFound++;
            return true;
        }
        return false;
    }

    public boolean undoLastMove() {
        if (moveHistory.isEmpty()) return false;

        Node[] lastMove = moveHistory.pop(); 
        
        lastMove[0].restore();
        lastMove[1].restore();
        
        matchesFound--;
        return true;
    }

    public Node[] getHint() {
        int total = allNodes.deTamano();
        for (int i = 0; i < total; i++) {
            Node node = allNodes.obtener(i);
            if (node.isActive()) {
                ArrayList<Node> activeNeighbors = node.getNeighbors();
                for (Node neighbor : activeNeighbors) {
                    if (node.isMatchValue(neighbor)) {
                        return new Node[]{node, neighbor};
                    }
                }
            }
        }
        return null;
    }

    public int getPendingMatchesCount() {
        int count = 0;
        ArrayList<String> countedPairs = new ArrayList<>();
        int total = allNodes.deTamano();

        for (int i = 0; i < total; i++) {
            Node node = allNodes.obtener(i);
            if (node.isActive()) {
                ArrayList<Node> activeNeighbors = node.getNeighbors();
                for (Node neighbor : activeNeighbors) {
                    if (node.isMatchValue(neighbor)) {
                        int idx1 = allNodes.obtenerIndice(node);
                        int idx2 = allNodes.obtenerIndice(neighbor);
                        String pairId = Math.min(idx1, idx2) + "-" + Math.max(idx1, idx2);

                        if (!countedPairs.contains(pairId)) {
                            countedPairs.add(pairId);
                            count++;
                        }
                    }
                }
            }
        }
        return count;
    }

    public void addMoreNumbers() {
        int totalOriginal = allNodes.deTamano();
        ArrayList<Integer> activeValues = new ArrayList<>();
        
        for (int i = 0; i < totalOriginal; i++) {
            Node node = allNodes.obtener(i);
            if (node.isActive()) {
                activeValues.add(node.getNumber());
            }
        }

        for (int value : activeValues) {
            allNodes.agregarAlFinal(new Node(value));
        }

        this.rows = (int) Math.ceil((double) allNodes.deTamano() / columns);
        rebuildLinks();
    }

    public boolean isGameOver() {
        boolean hasActive = false;
        int total = allNodes.deTamano();
        for (int i = 0; i < total; i++) {
            if (allNodes.obtener(i).isActive()) {
                hasActive = true;
                break;
            }
        }
        if (!hasActive) return true;

        return getPendingMatchesCount() == 0;
    }

    public ListaSimple getAllNodes() { return allNodes; }
    public int getRows() { return rows; }
    public int getColumns() { return columns; }
    public int getMatchesFound() { return matchesFound; }
}
