import controller.Controlador;

public class Main {
    public static void main(String[] args) {
        // Sin ventanas: solo se guardan PNG. Evita fallos de AWT en equipos sin pantalla.
        System.setProperty("java.awt.headless", "true");
        new Controlador().ejecutar();
    }
}
