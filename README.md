### v4.0.1 - Cambio de forma del corredor
- Se incorporo el enum Corredor.Forma (CUADRADO, CIRCULO, REDONDEADO) y se incluyo en Pista.Estado.
- Ventana.dibujar(...) renderiza cada corredor segun su forma actual (fillRect, fillOval o fillRoundRect).
- La forma cambia automaticamente al acelerar o frenar, o manualmente mediante el boton Cambiar Forma (Pista.cambiarForma(...)).

### v4.0.2 - Disminuir la velocidad
- Se creo la clase VelocidadLenta (implementando Velocidad), que envuelve una Velocidad base y multiplica su tiempo de pausa (pausa() * factor), haciendo que el corredor avance mas lento.
- Se anadieron los metodos Corredor.disminuirVelocidad(...) y Pista.disminuirVelocidad(...), junto con los controles Frenar A/B y Vel. Normal en Ventana.

### v4.0.3 - Disminuir velocidad con una tecla
- Se configuraron atajos de teclado mediante KeyStroke y ActionMap (configurarAtajosTeclado() en Ventana):
  - 1 o Q: Disminuye la velocidad del corredor A.
  - 2 o W: Disminuye la velocidad del corredor B.
  - N: Restaura la velocidad normal de los corredores.

