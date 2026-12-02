package br.com.contratos.comum.util;

import br.com.contratos.comum.exceptions.GenericException;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;

/**
 * Classe utilitária de strings
 *
 */
@Slf4j
public abstract class StringUtils {

    /**
     * Construtor privado para evitar instanciamento
     */
    private StringUtils() {
    }

    /**
     * Verifica se uma string é nula ou em branco
     *
     * @param str
     * @return
     */
    public static boolean isNullOrEmpty(String str) {
        return str == null || str.isEmpty();
    }

    /**
     * Mascara o Cpf informado
     *
     * @param cpf
     * @return
     * @throws GenericException  com 400 se o CPF for inválido
     */
    public static String maskCpf(String cpf) {
        if (Strings.isBlank(cpf)) {
            return null;
        }
        // Remove pontos e traços se existirem
        String cpfLimpo = cpf.replaceAll("[.-]", "");

        // Verifica se tem exatamente 11 dígitos
        if (cpfLimpo.length() != 11 || !cpfLimpo.matches("\\d{11}")) {
            return "CPF INVÁLIDO";
        }

        // Pega os primeiros 3 dígitos
        String primeiros = cpfLimpo.substring(0, 3);

        // Pega os últimos 2 dígitos
        String ultimos = cpfLimpo.substring(cpfLimpo.length() - 2);

        // Formata como 123.***.***-00
        return primeiros + ".***.***-" + ultimos;
    }
}
