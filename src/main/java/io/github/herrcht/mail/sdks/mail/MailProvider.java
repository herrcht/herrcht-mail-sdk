package io.github.herrcht.mail.sdks.mail;

/**
 * Contrato principal para provedores de entrega de e-mail do Herrcht Server.
 *
 * <p>Implementações externas devem ser empacotadas em um JAR contendo o arquivo
 * {@code META-INF/services/io.github.herrcht.mail.sdk.MailProvider} apontando para a classe
 * concreta e possuir um construtor público sem argumentos.</p>
 */
public interface MailProvider extends AutoCloseable {

    /**
     * Identificador único e em minúsculas do provedor (ex.: {@code "smtp"}, {@code "noop"}, {@code "resend"}).
     * Corresponde ao valor configurado em {@code HERRCHT_MAIL_PROVIDER}.
     */
    String providerId();

    /**
     * Inicializa o provedor com as propriedades configuradas na instância.
     *
     * @param config mapa tipado de configurações do remetente e do provedor
     * @throws MailDeliveryException se alguma configuração obrigatória estiver ausente ou inválida
     */
    void initialize(MailProviderConfig config) throws MailDeliveryException;

    /**
     * Indica se este provedor está apto a realizar envios reais de e-mail.
     * Provedores nulos/desabilitados (como {@code noop}) devem retornar {@code false}.
     */
    default boolean isEnabled() {
        return true;
    }

    /**
     * Verifica a conectividade ou validade das credenciais junto ao agente/API de entrega.
     */
    default MailProviderHealth healthCheck() {
        return MailProviderHealth.healthy(providerId(), "Provider ready");
    }

    /**
     * Entrega o e-mail ao agente responsável (MTA relay ou API transacional).
     *
     * <p>O retorno bem-sucedido indica que o agente externo aceitou a mensagem para processamento.
     * A entrega final até a caixa de entrada do destinatário é responsabilidade do agente.</p>
     *
     * @param email payload imutável com destinatário, assunto, corpos HTML/texto e metadados
     * @return resultado contendo o identificador atribuído pelo agente
     * @throws MailDeliveryException se ocorrer falha transitória (elegível para retry) ou permanente
     */
    MailDeliveryResult send(OutboundEmail email) throws MailDeliveryException;

    @Override
    default void close() throws Exception {
        // Implementação opcional para liberação de pools HTTP ou conexões SMTP.
    }
}