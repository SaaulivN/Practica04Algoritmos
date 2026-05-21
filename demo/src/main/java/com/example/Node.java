package com.example;
import java.util.ArrayList;

/**
 * Clase Node
 * Models a node in an 8 way linked list
 * @author Cecilia M. Curlango Rosas
 * @version 01 2026
 */
public class Node implements Comparable<Node> {
   private int number; // INFO part
   private boolean active; // Indica si la casilla está activa o fue eliminada
   
   private Node up, down,
                left, right,
                downLeft, downRight,
                upLeft, upRight;

   public Node(int number) {
       this.number = number;
       this.active = true;
       up = null; down = null;
       left = null; right = null;
       downLeft = null; downRight = null;
       upLeft = null; upRight = null;
   }

   /**
    * Implementación de Comparable.
    * Definimos que retorna 0 si los nodos CONCUERDAN (iguales o suman 10).
    */
   @Override
   public int compareTo(Node o) {
       if (o == null) return -1;
       if (this.number == o.number || (this.number + o.number == 10)) {
           return 0; // Concuerdan
       }
       return -1; // No concuerdan
   }

   /**
    * Returns whether input node contains same value or adds up to 10.
    */
   public boolean isMatchValue(Node input) {
       return this.compareTo(input) == 0;
   }

   /**
    * Verifica si el nodo ingresado es un vecino activo directo
    * (viajando a través de los punteros ignorando los nodos eliminados/inactivos).
    */
   public boolean isNeighbor(Node input) {
       if (input == null || !input.isActive() || !this.active) return false;
       
       // Obtenemos todos los primeros vecinos activos en las 8 direcciones
       ArrayList<Node> activeNeighbors = getNeighbors();
       return activeNeighbors.contains(input);
   }

   /**
    * Returns an ArrayList containing all non-empty (active) neighboring nodes
    * en las 8 direcciones, saltando las casillas inactivas.
    */
   public ArrayList<Node> getNeighbors() {
       ArrayList<Node> neighbors = new ArrayList<>();
       
       // Evaluamos las 8 direcciones cardinales y diagonales
       // Usamos un método auxiliar que "camina" en una dirección hasta hallar un nodo activo
       addFirstActive(neighbors, up, "up");
       addFirstActive(neighbors, down, "down");
       addFirstActive(neighbors, left, "left");
       addFirstActive(neighbors, right, "right");
       addFirstActive(neighbors, upLeft, "upLeft");
       addFirstActive(neighbors, upRight, "upRight");
       addFirstActive(neighbors, downLeft, "downLeft");
       addFirstActive(neighbors, downRight, "downRight");
       
       return neighbors;
   }

   private void addFirstActive(ArrayList<Node> list, Node node, String direction) {
       Node current = node;
       while (current != null) {
           if (current.isActive()) {
               if (!list.contains(current)) {
                   list.add(current);
               }
               break;
           }
           // Avanzar en la misma dirección lineal conceptual
           switch (direction) {
               case "up": current = current.up; break;
               case "down": current = current.down; break;
               case "left": current = current.left; break;
               case "right": current = current.right; break;
               case "upLeft": current = current.upLeft; break;
               case "upRight": current = current.upRight; break;
               case "downLeft": current = current.downLeft; break;
               case "downRight": current = current.downRight; break;
               default: current = null;
           }
       }
   }

   /**
    * Cambia el estado a inactivo (eliminado lógico)
    */
   public void delete() {
       this.active = false;
   }
   
   public void restore() {
       this.active = true;
   }

   public boolean isActive() {
       return active;
   }

   // --- GETTERS Y SETTERS PROPORCIONADOS ---
   public Node getDown() { return down; }
   public void setDown(Node down) { this.down = down; }
   public Node getLeft() { return left; }
   public void setLeft(Node left) { this.left = left; }
   public Node getRight() { return right; }
   public void setRight(Node right) { this.right = right; }
   public Node getDownLeft() { return downLeft; }
   public void setDownLeft(Node downLeft) { this.downLeft = downLeft; }
   public Node getDownRight() { return downRight; }
   public void setDownRight(Node downRight) { this.downRight = downRight; }
   public Node getUpLeft() { return upLeft; }
   public void setUpLeft(Node upLeft) { this.upLeft = upLeft; }
   public Node getUpRight() { return upRight; }
   public void setUpRight(Node upRight) { this.upRight = upRight; }
   public Node getUp() { return up; }
   public void setUp(Node up) { this.up = up; }
   public int getNumber() { return number; }
   public void setNumber(int number) { this.number = number; }

   @Override
   public String toString() {
       return active ? String.valueOf(number) : "[X]";
   }
}
