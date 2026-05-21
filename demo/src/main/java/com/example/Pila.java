package com.example;

public class Pila {
    private NodoPila tope;
    private int tamano;

    private static class NodoPila {
        Node nodo1;
        Node nodo2;
        NodoPila siguiente;

        NodoPila(Node n1, Node n2) {
            this.nodo1 = n1;
            this.nodo2 = n2;
            this.siguiente = null;
        }
    }

    public Pila() {
        this.tope = null;
        this.tamano = 0;
    }

    public void push(Node n1, Node n2) {
        NodoPila nuevo = new NodoPila(n1, n2);
        nuevo.siguiente = tope;
        tope = nuevo;
        tamano++;
    }

    public Node[] pop() {
        if (isEmpty()) {
            return null;
        }
        Node[] movimiento = new Node[]{tope.nodo1, tope.nodo2};
        tope = tope.siguiente;
        tamano--;
        return movimiento;
    }

    public boolean isEmpty() {
        return tope == null;
    }

    public int deTamano() {
        return tamano;
    }

    public void limpiar() {
        tope = null;
        tamano = 0;
    }
}