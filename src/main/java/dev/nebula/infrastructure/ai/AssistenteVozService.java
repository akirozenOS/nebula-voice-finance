package dev.nebula.infrastructure.ai;

import dev.nebula.application.ai.FerramentasNebula;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
public class AssistenteVozService {
    private static final String INSTRUCOES = """
            Você é Nébula, um assistente financeiro em português brasileiro.
            Ajude a registrar despesas, receitas e consultar movimentações.
            Use as ferramentas disponíveis para qualquer ação que altere ou consulte dados.
            Nunca diga que registrou algo sem confirmação da ferramenta.
            Nunca invente valores, categorias ou descrições.
            Se faltar valor, descrição ou categoria, pergunte antes de registrar.
            Não trate uma consulta como autorização para criar um lançamento.
            Seja claro, breve e cordial. Formate valores em reais.
            """;

    private final ChatClient chatClient;
    private final FerramentasNebula ferramentas;
    private final RestClient audioClient;

    public AssistenteVozService(ChatClient.Builder builder,
                                FerramentasNebula ferramentas,
                                org.springframework.beans.factory.annotation.Value("${nebula.audio.base-url}") String audioUrl) {
        this.chatClient = builder.build();
        this.ferramentas = ferramentas;
        this.audioClient = RestClient.builder().baseUrl(audioUrl).build();
    }

    public Resultado processarTexto(String texto) {
        String resposta = chatClient.prompt()
                .system(INSTRUCOES)
                .user(texto)
                .tools(ferramentas)
                .call()
                .content();
        return new Resultado(texto, resposta);
    }

    public Resultado processarAudio(byte[] audio, String nomeArquivo) {
        ByteArrayResource arquivo = new ByteArrayResource(audio) {
            @Override public String getFilename() { return nomeArquivo; }
        };
        MultiValueMap<String, Object> partes = new LinkedMultiValueMap<>();
        partes.add("arquivo", arquivo);
        @SuppressWarnings("unchecked")
        Map<String, String> retorno = audioClient.post()
                .uri("/transcribe")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(partes)
                .retrieve()
                .body(Map.class);
        String texto = retorno == null ? null : retorno.get("texto");
        if (texto == null || texto.isBlank()) {
            throw new IllegalStateException("Não foi possível transcrever o áudio.");
        }
        return processarTexto(texto);
    }

    public byte[] gerarVoz(String texto) {
        return audioClient.post()
                .uri("/speak")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("texto", texto))
                .retrieve()
                .body(byte[].class);
    }

    public record Resultado(String transcricao, String resposta) {}
}
