package construmax.util;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Proteção de senhas. O sistema NUNCA guarda a senha digitada: guarda apenas
 *   - um SAL (bytes aleatórios, diferente para cada funcionário) e
 *   - o HASH PBKDF2 (senha + sal, repetido 120.000 vezes).
 *
 * Por quê?
 *  - Quem abrir o arquivo funcionarios.dat não consegue ler as senhas.
 *  - O sal faz duas pessoas com a mesma senha terem hashes diferentes.
 *  - As 120.000 repetições deixam lento "adivinhar" senhas por força bruta.
 * Usa apenas a biblioteca padrão do Java (javax.crypto), sem dependências externas.
 */
public final class Senha {

    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final int ITERACOES = 120_000;
    private static final int BITS_DA_CHAVE = 256;
    private static final SecureRandom ALEATORIO = new SecureRandom();

    /** Tamanho mínimo aceito para uma senha nova. */
    public static final int TAMANHO_MINIMO = 6;

    private Senha() {
    }

    /** Gera um sal novo (16 bytes aleatórios) em Base64. */
    public static String novoSal() {
        byte[] sal = new byte[16];
        ALEATORIO.nextBytes(sal);
        return Base64.getEncoder().encodeToString(sal);
    }

    /** Calcula o hash PBKDF2 da senha com o sal informado (ambos em Base64). */
    public static String hash(String senha, String salBase64) {
        try {
            byte[] sal = Base64.getDecoder().decode(salBase64);
            PBEKeySpec spec = new PBEKeySpec(senha.toCharArray(), sal, ITERACOES, BITS_DA_CHAVE);
            byte[] derivado = SecretKeyFactory.getInstance(ALGORITMO).generateSecret(spec).getEncoded();
            spec.clearPassword();
            return Base64.getEncoder().encodeToString(derivado);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Algoritmo de senha indisponível: " + e.getMessage(), e);
        }
    }

    /** Compara a senha digitada com o hash guardado (comparação em tempo constante). */
    public static boolean confere(String senhaDigitada, String salBase64, String hashGuardado) {
        if (senhaDigitada == null || salBase64 == null || hashGuardado == null) {
            return false;
        }
        String calculado = hash(senhaDigitada, salBase64);
        return MessageDigest.isEqual(calculado.getBytes(StandardCharsets.UTF_8),
                hashGuardado.getBytes(StandardCharsets.UTF_8));
    }
}
