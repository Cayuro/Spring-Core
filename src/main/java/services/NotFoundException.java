package services;

/**
 * Un recurso pedido por username o id no existe. Hereda de IllegalArgumentException para que el
 * código anterior (y sus tests) siga funcionando, pero permite a la capa REST responder 404 en
 * lugar de 400.
 */
public class NotFoundException extends IllegalArgumentException {
    public NotFoundException(String message) {
        super(message);
    }
}
