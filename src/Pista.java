import java.awt.Color;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class Pista {
    public static final int LADO = 28;

    final int meta;
    private final List<Corredor> corredores;

    private String ganador;
    private boolean iniciada;

    private int secuencia;
    private final Set<HiloCorredor> procesos;

    public Pista(int meta) {
        this.meta = meta;
        this.corredores = new ArrayList<>();
        this.procesos = new LinkedHashSet<>();
    }

    public synchronized void agregar(Corredor c) {
        if (iniciada) {
            throw new IllegalStateException("Carrera iniciada, no se pueden agregar corredores");
        }
        corredores.add(c);
    }

    public synchronized void iniciar() {
        if (iniciada) {
            return;
        }
        iniciada = true;
        for (Corredor c : corredores) {
            HiloCorredor hilo = new HiloCorredor(this, c);
            procesos.add(hilo);
            hilo.start();
        }
    }

    public synchronized boolean avanzar(Corredor c) {
        if (ganador != null) {
            return false;
        }
        c.x = Math.min(meta - LADO, c.x + c.paso());

        if (c.x + LADO >= meta) {
            ganador = c.nombre;
        }
        return ganador == null;
    }

    public int meta() {
        return meta;
    }

    public synchronized long pausa(Corredor c) {
        return c.pausa();
    }

    public record Estado(String nombre, int x, Color color, Corredor.Forma forma) {
    }

    public record Vista(List<Estado> corredores, String ganador) {
    }

    public synchronized Vista vista() {
        return new Vista(
            corredores.stream()
                .map(c -> new Estado(c.nombre, c.x, c.color, c.getForma()))
                .toList(),
            ganador
        );
    }

    public synchronized void clonar(String nombre) {
        if (!iniciada || ganador != null) {
            return;
        }
        Corredor clon = null;
        for (Corredor c : corredores) {
            if (c.nombre.equals(nombre)) {
                clon = c.copiar(nombre + "-" + (++secuencia));
                break;
            }
        }
        if (clon != null) {
            corredores.add(clon);
            HiloCorredor hilo = new HiloCorredor(this, clon);
            procesos.add(hilo);
            hilo.start();
        }
    }

    public synchronized void reiniciar() {
        ganador = null;
        iniciada = false;
        secuencia = 0;
        corredores.clear();

        for (HiloCorredor proceso : procesos) {
            proceso.interrupt();
        }
        procesos.clear();

        corredores.add(new Corredor("A", 0, Color.RED));
        corredores.add(new Corredor("B", 0, Color.GREEN));

        iniciar();
    }

    public synchronized void acelerar(String nombre) {
        for (Corredor corredor : corredores) {
            corredor.acelerar(ganador == null && corredor.nombre.equals(nombre));
        }
    }

    // v4.0.2: disminuye velocidad del corredor indicado (o restablece si nombre es null)
    public synchronized void disminuirVelocidad(String nombre, long factor) {
        for (Corredor corredor : corredores) {
            corredor.disminuirVelocidad(ganador == null && corredor.nombre.equals(nombre), factor);
        }
    }

    // v4.0.1: alterna la forma del corredor indicado o de todos si nombre es null
    public synchronized void cambiarForma(String nombre) {
        for (Corredor corredor : corredores) {
            if (nombre == null || corredor.nombre.equals(nombre)) {
                corredor.alternarForma();
            }
        }
    }

    public synchronized void normalizarTodos() {
        for (Corredor corredor : corredores) {
            corredor.restaurarNormal();
        }
    }
}