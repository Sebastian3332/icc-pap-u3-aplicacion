import java.util.concurrent.ThreadLocalRandom;
import java.awt.Color;

public class Corredor {

    

    final String nombre;
    int x;
    final Color color;
    

    public Corredor(String nombre, int x, Color color) {
        this.nombre = nombre;
        this.x = x;
        this.color = color;
    }

    public int paso() {
        return ThreadLocalRandom.current().nextInt(3, 12);
    }

    public int pausa() {
        return ThreadLocalRandom.current().nextInt(60, 160);

    }

}