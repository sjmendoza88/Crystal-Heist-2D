package modelo.mapa;

/**
 * Representa un fragmento de cristal generado por el Núcleo de Energía
 * o soltado por un jugador al ser eliminado.
 */
public class Cristal {

    private static int contadorId = 1;

    private final int id;
    private int x;
    private int y;
    private boolean enElSuelo;

    /**
     * Crea un nuevo cristal en las coordenadas indicadas, inicialmente en el suelo.
     *
     * @param x Coordenada de columna en la matriz del mapa.
     * @param y Coordenada de fila en la matriz del mapa.
     */
    public Cristal(int x, int y) {
        this.id = contadorId;
        contadorId++;
        this.x = x;
        this.y = y;
        this.enElSuelo = true;
    }

    public int getId() {
        return id;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    /**
     * Indica si el cristal está disponible en el suelo para ser recogido.
     *
     * @return true si está en el suelo, false si ya fue recogido.
     */
    public boolean estaEnElSuelo() {
        return enElSuelo;
    }

    /**
     * Indica si el cristal ya fue recogido por algún jugador.
     *
     * @return true si ya fue recogido, false si sigue en el suelo.
     */
    public boolean isRecogido() {
        return !enElSuelo;
    }

    /**
     * Marca el cristal como recogido (retirado del suelo).
     */
    public void recoger() {
        this.enElSuelo = false;
    }

    /**
     * Vuelve a colocar el cristal en el suelo en una nueva posición
     * (por ejemplo, cuando un jugador es eliminado y derrama su inventario).
     *
     * @param nuevaX Nueva columna en el mapa.
     * @param nuevaY Nueva fila en el mapa.
     */
    public void soltarEn(int nuevaX, int nuevaY) {
        this.x = nuevaX;
        this.y = nuevaY;
        this.enElSuelo = true;
    }

    @Override
    public String toString() {
        String estado = "Recogido";
        if (enElSuelo) {
            estado = "En el suelo";
        }
        return "Cristal{id=" + id + ", x=" + x + ", y=" + y + ", estado=" + estado + "}";
    }
}
