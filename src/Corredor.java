import java.awt.Color;
import java.util.concurrent.ThreadLocalRandom;

public class Corredor {
    public enum Forma {
        CUADRADO,
        CIRCULO,
        REDONDEADO
    }

    final String nombre;
    final Color color;
    int x;
    private Forma forma = Forma.CUADRADO;

    private final Velocidad normal = new VelocidadNormal();
    private Velocidad velocidad = normal;

    public Corredor(String nombre, int x, Color color) {
        this.nombre = nombre;
        this.x = x;
        this.color = color;
    }

    public int paso() {
        return ThreadLocalRandom.current().nextInt(3, 12);
    }

    public long pausa() {
        return velocidad.pausa();
    }

    public Forma getForma() {
        return forma;
    }

    public void setForma(Forma forma) {
        this.forma = forma;
    }

    public void alternarForma() {
        this.forma = switch (this.forma) {
            case CUADRADO -> Forma.CIRCULO;
            case CIRCULO -> Forma.REDONDEADO;
            case REDONDEADO -> Forma.CUADRADO;
        };
    }

    // Patron Prototype: clonación explícita sin Cloneable
    public Corredor copiar(String name) {
        Corredor copia = new Corredor(name, this.x, this.color);
        copia.forma = this.forma;
        return copia;
    }

    public void acelerar(boolean activo) {
        if (activo) {
            velocidad = new VelocidadRapida(normal);
            forma = Forma.CIRCULO; // v4.0.1: cambia de forma al acelerar
        } else if (velocidad instanceof VelocidadRapida) {
            velocidad = normal;
            forma = Forma.CUADRADO;
        }
    }

    public void disminuirVelocidad(boolean activo, long factor) {
        if (activo) {
            velocidad = new VelocidadLenta(normal, factor);
            forma = Forma.REDONDEADO; // v4.0.1 / v4.0.2: indicador visual de marcha lenta
        } else if (velocidad instanceof VelocidadLenta) {
            velocidad = normal;
            forma = Forma.CUADRADO;
        }
    }

    public void restaurarNormal() {
        velocidad = normal;
        forma = Forma.CUADRADO;
    }
}