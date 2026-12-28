package dev.nebula.infrastructure.http;

import dev.nebula.infrastructure.ai.AssistenteVozService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.Base64;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/assistente")
public class AssistenteController {
    private final AssistenteVozService assistente;

    public AssistenteController(AssistenteVozService assistente) {
        this.assistente = assistente;
    }

    @PostMapping(value = "/audio", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, String>> receberAudio(
            @RequestPart("arquivo") MultipartFile arquivo) throws IOException {
        if (arquivo.isEmpty())
            return ResponseEntity.badRequest().body(Map.of("erro", "Envie um arquivo de áudio."));

        String nome = arquivo.getOriginalFilename() == null
                ? "comando.mp3" : arquivo.getOriginalFilename();

        var resultado = assistente.processarAudio(arquivo.getBytes(), nome);
        byte[] audio = assistente.gerarVoz(resultado.resposta());

        return ResponseEntity.ok(Map.of(
                "transcricao", resultado.transcricao(),
                "resposta", resultado.resposta(),
                "audioBase64", Base64.getEncoder().encodeToString(audio),
                "formatoAudio", "audio/wav"
        ));
    }

    @PostMapping(value = "/texto", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, String>> receberTexto(@RequestBody Map<String, String> corpo) {
        String mensagem = corpo.get("mensagem");
        if (mensagem == null || mensagem.isBlank())
            return ResponseEntity.badRequest().body(Map.of("erro", "O campo mensagem é obrigatório."));

        var resultado = assistente.processarTexto(mensagem);
        return ResponseEntity.ok(Map.of(
                "transcricao", resultado.transcricao(),
                "resposta", resultado.resposta()
        ));
    }
}
