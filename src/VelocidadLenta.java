public class VelocidadLenta implements Velocidad {
    private final Velocidad base;
    private final long factor;

    public VelocidadLenta(Velocidad base, long factor) {
        this.base = base;
        this.factor = Math.max(1L, factor);
    }

    @Override
    public long pausa() {
        return base.pausa() * factor;
    }
}