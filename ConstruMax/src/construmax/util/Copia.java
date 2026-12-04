package construmax.util;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

/**
 * Cópia PROFUNDA de objetos via serialização.
 *
 * Por que isso existe? Os DAOs mantêm os objetos em memória. Se a janela de edição
 * alterasse o objeto "original" e a validação falhasse, o objeto em memória ficaria
 * modificado sem ter sido salvo. Por isso as janelas editam uma CÓPIA; só se o serviço
 * aceitar (validar + gravar) é que a cópia substitui o original.
 */
public final class Copia {

    private Copia() {
    }

    @SuppressWarnings("unchecked")
    public static <T extends Serializable> T profunda(T original) {
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
                out.writeObject(original);
            }
            try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
                return (T) in.readObject();
            }
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Falha ao copiar objeto: " + e.getMessage(), e);
        }
    }
}
