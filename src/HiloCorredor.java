public class HiloCorredor extends Thread{

    private final Pista pista;
    private final Corredor corredor;

    public HiloCorredor(Pista pista,Corredor corredor){
        super(corredor.nombre);
        this.pista=pista;
        this.corredor=corredor;


    }
    //ALA SER UN HILO SOBREECRIBIR EL METODO RUN

    @Override
    public void run() {
        try {
            while (pista.avanzar(corredor)) {
                Thread.sleep(pista.pausa(corredor));
                
                
            }
            
        } catch (Exception e) {
            Thread.currentThread().interrupt();
            
        }
      
    }
}