package com.example;

public class ListaSimple {
    private Elemento inicio;
    private int tamano;

    private static class Elemento {
        Node nodoTablero;
        Elemento siguiente;

        Elemento(Node nodoTablero) {
            this.nodoTablero = nodoTablero;
            this.siguiente = null;
        }
    }

    public ListaSimple() {
        this.inicio = null;
        this.tamano = 0;
    }

    public void agregarAlFinal(Node nodo) {
        Elemento nuevo = new Elemento(nodo);
        if (inicio == null) {
            inicio = nuevo;
        } else {
            Elemento actual = inicio;
            while (actual.siguiente != null) {
                actual = actual.siguiente;
            }
            actual.siguiente = nuevo;
        }
        tamano++;
    }

    public Node obtener(int indice) {
        if (indice < 0 || indice >= tamano) {
            throw new IndexOutOfBoundsException("Índice fuera de rango: " + indice);
        }
        Elemento actual = inicio;
        for (int i = 0; i < indice; i++) {
            actual = actual.siguiente;
        }
        return actual.nodoTablero;
    }

    public int obtenerIndice(Node nodo) {
        Elemento actual = inicio;
        int indice = 0;
        while (actual != null) {
            if (actual.nodoTablero == nodo) {
                return indice;
            }
            actual = actual.siguiente;
            indice++;
        }
        return -1;
    }

    public void limpiar() {
        inicio = null;
        tamano = 0;
    }

    public int deTamano() {
        return tamano;
    }
}
